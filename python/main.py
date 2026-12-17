"""Точка входа: консольное меню системы учёта заказов студии озвучивания игр."""
import datetime
import sys

import actors
import lines
import orders
import reports
from data import find_by_id, load_data, make_demo_data, save_data

DATA_FILE = "data/db.json"

MENU = """
=== Студия озвучивания: учёт заказов ===
1. Список заказов (по сроку)
2. Добавить заказ
3. Добавить персонажа
4. Добавить реплику
5. Реплики заказа (фильтр по статусу)
6. Назначить актёра на персонажа
7. Зарегистрировать аудиофайл
8. Зафиксировать правку заказчика
9. Смета заказа
10. Отчёт о готовности заказа
11. Просроченные заказы
0. Сохранить и выйти
"""


def read_int(prompt):
    """Читает целое число; при неверном вводе возвращает None."""
    try:
        return int(input(prompt).strip())
    except ValueError:
        print("Ошибка: нужно ввести целое число")
        return None


def read_float(prompt):
    """Читает вещественное число; при неверном вводе возвращает None."""
    try:
        return float(input(prompt).strip().replace(",", "."))
    except ValueError:
        print("Ошибка: нужно ввести число")
        return None


def read_date(prompt):
    """Читает дату ГГГГ-ММ-ДД; при неверном формате возвращает None."""
    text = input(prompt).strip()
    try:
        datetime.date.fromisoformat(text)
    except ValueError:
        print("Ошибка: дата должна быть в формате ГГГГ-ММ-ДД")
        return None
    return text


def show_result(result):
    """Печатает итог операции вида (запись, ошибка)."""
    record, error = result
    print("Готово: id=%s" % record["id"] if error is None else "Ошибка: " + error)


def print_orders(order_list):
    """Печатает таблицу заказов."""
    if not order_list:
        print("Заказов нет")
    for order in order_list:
        print("#%d %-15s срок %s статус %-12s бюджет %.2f" % (
            order["id"], order["game_title"], order["deadline"], order["status"], order["budget"]))


def action_add_order(db):
    """Пункт меню 2."""
    customer_id = read_int("id заказчика: ")
    producer_id = read_int("id продюсера: ")
    title = input("Название игры: ").strip()
    request_date = read_date("Дата заявки (ГГГГ-ММ-ДД): ")
    deadline = read_date("Срок сдачи (ГГГГ-ММ-ДД): ")
    budget = read_float("Бюджет: ")
    if None in (customer_id, producer_id, request_date, deadline, budget) or not title:
        print("Ввод прерван: не все данные корректны")
        return
    show_result(orders.add_order(db, customer_id, producer_id, title, request_date, deadline, budget))


def action_add_character(db):
    """Пункт меню 3."""
    order_id = read_int("id заказа: ")
    if order_id is None:
        return
    show_result(lines.add_character(db, order_id, input("Имя персонажа: ").strip(), input("Описание голоса: ").strip()))


def action_add_line(db):
    """Пункт меню 4."""
    character_id = read_int("id персонажа: ")
    if character_id is None:
        return
    show_result(lines.add_line(db, character_id, input("Текст реплики: "), input("Таймкод (ЧЧ:ММ:СС): ").strip()))


def action_show_lines(db):
    """Пункт меню 5."""
    order_id = read_int("id заказа: ")
    if order_id is None:
        return
    status = input("Статус (new/recorded/processed/accepted/revision, Enter - все): ").strip() or None
    for line in lines.filter_lines(db, order_id=order_id, status=status):
        print("#%d [%s] %s - %s" % (line["id"], line["status"], line["timecode"], line["text"]))


def action_assign(db):
    """Пункт меню 6."""
    character_id = read_int("id персонажа: ")
    actor_id = read_int("id актёра: ")
    start = read_date("Начало (ГГГГ-ММ-ДД): ")
    end = read_date("Конец (ГГГГ-ММ-ДД): ")
    if None in (character_id, actor_id, start, end):
        return
    show_result(actors.assign_actor(db, character_id, actor_id, start, end))


def action_audio(db):
    """Пункт меню 7."""
    line_id = read_int("id реплики: ")
    actor_id = read_int("id актёра: ")
    path = input("Путь к файлу: ").strip()
    if None in (line_id, actor_id) or not path:
        return
    show_result(lines.add_audio_file(db, line_id, actor_id, path, str(datetime.date.today())))


def action_revision(db):
    """Пункт меню 8."""
    line_id = read_int("id реплики: ")
    if line_id is None:
        return
    show_result(lines.add_revision(db, line_id, input("Комментарий заказчика: "), str(datetime.date.today())))


def action_estimate(db):
    """Пункт меню 9."""
    order_id = read_int("id заказа: ")
    if order_id is None:
        return
    result = reports.calculate_estimate(db, order_id)
    if result is None:
        print("Заказ не найден")
        return
    print("Сумма по репликам: %.2f" % result["subtotal"])
    print("Накладные расходы: %d%%" % round(result["overhead"] * 100))
    print("ИТОГО: %.2f" % result["total"])
    if result["unassigned"]:
        print("Не учтены (нет актёра): " + ", ".join(result["unassigned"]))
    order = find_by_id(db, "orders", order_id)
    if result["total"] > order["budget"]:
        print("Внимание: смета превышает бюджет %.2f" % order["budget"])


def action_readiness(db):
    """Пункт меню 10."""
    order_id = read_int("id заказа: ")
    if order_id is None:
        return
    result = reports.readiness_report(db, order_id)
    if result is None:
        print("Заказ не найден")
        return
    print("Всего реплик: %d, принято: %.1f%%" % (result["total"], result["accepted_percent"]))
    for status, count in result["by_status"].items():
        print("  %-10s %d" % (status, count))


def main():
    """Главный цикл меню."""
    db = make_demo_data() if "--demo" in sys.argv else load_data(DATA_FILE)
    actions = {"2": action_add_order, "3": action_add_character, "4": action_add_line,
               "5": action_show_lines, "6": action_assign, "7": action_audio,
               "8": action_revision, "9": action_estimate, "10": action_readiness}
    while True:
        print(MENU)
        choice = input("Пункт меню: ").strip()
        if choice == "0":
            save_data(db, DATA_FILE)
            print("Данные сохранены в " + DATA_FILE)
            break
        if choice == "1":
            print_orders(orders.sorted_by_deadline(db))
        elif choice == "11":
            print_orders(orders.overdue_orders(db, str(datetime.date.today())))
        elif choice in actions:
            actions[choice](db)
        else:
            print("Нет такого пункта меню")


if __name__ == "__main__":
    main()
