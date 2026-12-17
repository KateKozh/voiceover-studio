"""Работа с данными: загрузка и сохранение в JSON, генерация идентификаторов.
Данные хранятся в одном словаре db. Каждый ключ - это таблица логической модели,
значение - список словарей-записей 
"""
import json
import os

TABLES = [
    "customers",    # Заказчик
    "employees",    # Сотрудник
    "orders",       # Заказ
    "characters",   # Персонаж
    "lines",        # Реплика
    "actors",       # Актёр
    "assignments",  # Назначение актёра на персонажа
    "audio_files",  # Аудиофайл
    "revisions",    # Правка заказчика
]

LINE_STATUSES = ["new", "recorded", "processed", "accepted", "revision"]
ORDER_STATUSES = ["new", "in_progress", "review", "done"]


def empty_db():
    """Возвращает пустую базу: по пустому списку на каждую таблицу"""
    return {table: [] for table in TABLES}


def load_data(path):
    """Загружает базу из JSON-файла. Если файла нет, возвращает пустую базу"""
    if not os.path.exists(path):
        return empty_db()
    with open(path, encoding="utf-8") as file:
        db = json.load(file)
    for table in TABLES:
        db.setdefault(table, [])
    return db


def save_data(db, path):
    """Сохраняет базу в JSON-файл (создаёт папку, если её нет)"""
    folder = os.path.dirname(path)
    if folder:
        os.makedirs(folder, exist_ok=True)
    with open(path, "w", encoding="utf-8") as file:
        json.dump(db, file, ensure_ascii=False, indent=2)


def next_id(db, table):
    """Возвращает следующий свободный идентификатор в таблице"""
    return max((row["id"] for row in db[table]), default=0) + 1


def find_by_id(db, table, row_id):
    """Ищет запись по id линейным поиском"""
    for row in db[table]:
        if row["id"] == row_id:
            return row
    return None


def make_demo_data():
    """Создаёт небольшой набор демонстрационных данных для проверки"""
    db = empty_db()
    db["customers"] = [
        {"id": 1, "name": "Студия Super Games", "contact": "Иванов П.", "email": "super@games.example"},
    ]
    db["employees"] = [
        {"id": 1, "full_name": "Солис А.В.", "role": "продюсер"},
        {"id": 2, "full_name": "Скаво Д.С.", "role": "звукорежиссёр"},
    ]
    db["orders"] = [
        {"id": 1, "customer_id": 1, "producer_id": 1, "game_title": "Quis sum?",
         "request_date": "2026-10-01", "deadline": "2026-11-25", "budget": 150000.0, "status": "in_progress"},
        {"id": 2, "customer_id": 1, "producer_id": 1, "game_title": "Vampires",
         "request_date": "2026-10-20", "deadline": "2026-12-15", "budget": 90000.0, "status": "new"},
    ]
    db["characters"] = [
        {"id": 1, "order_id": 1, "name": "Главный герой", "description": "Низкий хриплый голос"},
        {"id": 2, "order_id": 1, "name": "Ассистент", "description": "Ровный синтетический голос"},
        {"id": 3, "order_id": 2, "name": "Неизвестная", "description": "Молодой холодный голос"},
    ]
    db["actors"] = [
        {"id": 1, "full_name": "Кожинова Е.А.", "gender": "Ж", "voice_age": "20-30", "rate": 450.0, "contact": "+7 900 000-00-01"},
        {"id": 2, "full_name": "Шаталов Е.М.", "gender": "М", "voice_age": "35-45", "rate": 400.0, "contact": "+7 900 000-00-02"},
    ]
    statuses = ["accepted", "accepted", "recorded", "revision", "new", "new"]
    lines = []
    for number, status in enumerate(statuses, start=1):
        character_id = 1 if number <= 4 else 2
        lines.append({"id": number, "character_id": character_id,
                      "text": "Реплика №%d" % number, "timecode": "00:00:%02d" % (number * 5),
                      "status": status})
    lines.append({"id": 7, "character_id": 3, "text": "Реплика №7", "timecode": "00:01:10", "status": "new"})
    db["lines"] = lines
    db["assignments"] = [
        {"id": 1, "character_id": 1, "actor_id": 1, "start_date": "2026-10-05", "end_date": "2026-10-15", "status": "active"},
        {"id": 2, "character_id": 2, "actor_id": 2, "start_date": "2026-10-05", "end_date": "2026-10-15", "status": "active"},
    ]
    db["audio_files"] = [
        {"id": 1, "line_id": 1, "actor_id": 1, "path": "audio/lost_signal/line1_v1.wav", "version": 1, "created": "2026-10-06"},
        {"id": 2, "line_id": 3, "actor_id": 1, "path": "audio/lost_signal/line3_v1.wav", "version": 1, "created": "2026-10-07"},
    ]
    db["revisions"] = [
        {"id": 1, "line_id": 4, "comment": "Слишком тихо, перезаписать", "created": "2026-10-09", "status": "open"},
    ]
    return db
