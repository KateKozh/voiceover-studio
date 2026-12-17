"""Функции для работы с актёрами и их назначением на персонажей."""
from data import find_by_id, next_id


def add_actor(db, full_name, gender, voice_age, rate, contact):
    """Добавляет актёра. rate - ставка за одну реплику."""
    if rate < 0:
        return None, "Ставка не может быть отрицательной"
    actor = {"id": next_id(db, "actors"), "full_name": full_name, "gender": gender,
             "voice_age": voice_age, "rate": float(rate), "contact": contact}
    db["actors"].append(actor)
    return actor, None


def has_conflict(db, actor_id, start_date, end_date):
    """Проверяет, занят ли актёр в период [start_date; end_date].

    Два периода пересекаются, если начало каждого не позже конца другого.
    Проход по назначениям: O(m), где m - число назначений.
    """
    for assignment in db["assignments"]:
        if assignment["actor_id"] != actor_id or assignment["status"] != "active":
            continue
        if assignment["start_date"] <= end_date and start_date <= assignment["end_date"]:
            return True
    return False


def assign_actor(db, character_id, actor_id, start_date, end_date):
    """Назначает актёра на персонажа, если актёр свободен в этот период."""
    if find_by_id(db, "characters", character_id) is None:
        return None, "Персонаж с id=%s не найден" % character_id
    if find_by_id(db, "actors", actor_id) is None:
        return None, "Актёр с id=%s не найден" % actor_id
    if end_date < start_date:
        return None, "Дата окончания раньше даты начала"
    if has_conflict(db, actor_id, start_date, end_date):
        return None, "Актёр занят в указанный период"
    assignment = {"id": next_id(db, "assignments"), "character_id": character_id,
                  "actor_id": actor_id, "start_date": start_date, "end_date": end_date,
                  "status": "active"}
    db["assignments"].append(assignment)
    return assignment, None
