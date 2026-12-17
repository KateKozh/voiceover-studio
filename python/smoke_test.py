"""Быстрая проверка основных алгоритмов на демо-данных (полноценные тесты - на этапе 5)."""
import actors
import lines
import orders
import reports
from data import make_demo_data


def check(name, condition):
    """Печатает результат одной проверки и возвращает её исход."""
    print(("OK   " if condition else "FAIL ") + name)
    return condition


def run():
    """Запускает все проверки; возвращает True, если все прошли."""
    db = make_demo_data()
    results = []

    # Смета заказа 1: 4 реплики Рэя x 450 + 2 реплики ИИ x 400 = 2600; с накладными 15% = 2990
    estimate = reports.calculate_estimate(db, 1)
    results.append(check("смета заказа 1 = 2990.00", estimate["total"] == 2990.0))
    estimate2 = reports.calculate_estimate(db, 2)
    results.append(check("заказ 2: персонаж без актёра отмечен", estimate2["unassigned"] == ["Неизвестная"]))
    results.append(check("несуществующий заказ -> None", reports.calculate_estimate(db, 99) is None))

    # Конфликт занятости
    results.append(check("конфликт: актёр 1 занят 10-20 октября", actors.has_conflict(db, 1, "2026-10-10", "2026-10-20")))
    results.append(check("нет конфликта после окончания", not actors.has_conflict(db, 1, "2026-10-16", "2026-10-20")))
    record, error = actors.assign_actor(db, 3, 1, "2026-10-10", "2026-10-12")
    results.append(check("назначение при конфликте отклонено", record is None and error is not None))
    record, error = actors.assign_actor(db, 3, 1, "2026-11-01", "2026-11-10")
    results.append(check("назначение в свободный период принято", record is not None))

    # Фильтрация реплик
    results.append(check("реплик заказа 1 со статусом new = 2",
                         len(lines.filter_lines(db, order_id=1, status="new")) == 2))

    # Просроченные заказы
    overdue = orders.overdue_orders(db, "2026-12-01")
    results.append(check("просрочен только заказ 1", [o["id"] for o in overdue] == [1]))

    # Отчёт о готовности
    report = reports.readiness_report(db, 1)
    results.append(check("готовность заказа 1 = 33.3%", report["accepted_percent"] == 33.3))

    # Версии аудио и правки
    audio, _ = lines.add_audio_file(db, 1, 1, "audio/new.wav", "2026-10-30")
    results.append(check("вторая версия файла реплики 1", audio["version"] == 2))
    lines.add_revision(db, 2, "Изменить интонацию", "2026-10-30")
    results.append(check("правка переводит реплику в revision", lines.filter_lines(db, status="revision")[0]["id"] in (2, 4)))
    return all(results)


if __name__ == "__main__":
    print("Все проверки пройдены" if run() else "Есть ошибки")
