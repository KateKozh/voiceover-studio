"""Функции для работы с персонажами, репликами, аудиофайлами и правками."""
from data import LINE_STATUSES, find_by_id, next_id


def add_character(db, order_id, name, description):
    """Добавляет персонажа в заказ. Возвращает (запись, None) или (None, ошибка)."""
    if find_by_id(db, "orders", order_id) is None:
        return None, "Заказ с id=%s не найден" % order_id
    character = {"id": next_id(db, "characters"), "order_id": order_id,
                 "name": name, "description": description}
    db["characters"].append(character)
    return character, None


def add_line(db, character_id, text, timecode):
    """Добавляет реплику персонажа со статусом 'new'."""
    if find_by_id(db, "characters", character_id) is None:
        return None, "Персонаж с id=%s не найден" % character_id
    if not text.strip():
        return None, "Текст реплики пустой"
    line = {"id": next_id(db, "lines"), "character_id": character_id,
            "text": text, "timecode": timecode, "status": "new"}
    db["lines"].append(line)
    return line, None


def set_line_status(db, line_id, status):
    """Меняет статус реплики. Возвращает True при успехе."""
    line = find_by_id(db, "lines", line_id)
    if line is None or status not in LINE_STATUSES:
        return False
    line["status"] = status
    return True


def filter_lines(db, order_id=None, character_id=None, status=None):
    """Отбирает реплики по заказу, персонажу и/или статусу.

    Множество персонажей заказа строится за O(k), затем один проход
    по репликам за O(n). Итого O(n + k).
    """
    character_ids = None
    if order_id is not None:
        character_ids = {c["id"] for c in db["characters"] if c["order_id"] == order_id}
    result = []
    for line in db["lines"]:
        if character_ids is not None and line["character_id"] not in character_ids:
            continue
        if character_id is not None and line["character_id"] != character_id:
            continue
        if status is not None and line["status"] != status:
            continue
        result.append(line)
    return result


def add_audio_file(db, line_id, actor_id, path, created):
    """Регистрирует новую версию аудиофайла реплики (версия = число прежних версий + 1)."""
    if find_by_id(db, "lines", line_id) is None:
        return None, "Реплика с id=%s не найдена" % line_id
    if find_by_id(db, "actors", actor_id) is None:
        return None, "Актёр с id=%s не найден" % actor_id
    version = 1 + sum(1 for audio in db["audio_files"] if audio["line_id"] == line_id)
    audio = {"id": next_id(db, "audio_files"), "line_id": line_id, "actor_id": actor_id,
             "path": path, "version": version, "created": created}
    db["audio_files"].append(audio)
    set_line_status(db, line_id, "recorded")
    return audio, None


def add_revision(db, line_id, comment, created):
    """Фиксирует правку заказчика и переводит реплику в статус 'revision'."""
    if find_by_id(db, "lines", line_id) is None:
        return None, "Реплика с id=%s не найдена" % line_id
    revision = {"id": next_id(db, "revisions"), "line_id": line_id,
                "comment": comment, "created": created, "status": "open"}
    db["revisions"].append(revision)
    set_line_status(db, line_id, "revision")
    return revision, None
