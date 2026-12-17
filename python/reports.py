"""Расчёт сметы и отчёты по заказу."""
from data import LINE_STATUSES, find_by_id


def calculate_estimate(db, order_id, overhead=0.15):
    """Считает смету заказа: сумма (число реплик x ставка актёра) + накладные расходы.

    Возвращает словарь с итогом и списком персонажей без назначенного актёра
    (для них стоимость не учтена). Сложность O(n + k + m + a):
    n - реплики, k - персонажи, m - назначения, a - актёры.
    """
    if find_by_id(db, "orders", order_id) is None:
        return None
    characters = [c for c in db["characters"] if c["order_id"] == order_id]
    rate_by_character = {}
    actor_rates = {actor["id"]: actor["rate"] for actor in db["actors"]}
    for assignment in db["assignments"]:
        if assignment["status"] == "active":
            rate_by_character[assignment["character_id"]] = actor_rates.get(assignment["actor_id"], 0.0)
    lines_count = {character["id"]: 0 for character in characters}
    for line in db["lines"]:
        if line["character_id"] in lines_count:
            lines_count[line["character_id"]] += 1
    subtotal = 0.0
    unassigned = []
    for character in characters:
        if character["id"] in rate_by_character:
            subtotal += lines_count[character["id"]] * rate_by_character[character["id"]]
        else:
            unassigned.append(character["name"])
    total = round(subtotal * (1 + overhead), 2)
    return {"subtotal": round(subtotal, 2), "overhead": overhead, "total": total,
            "unassigned": unassigned}


def readiness_report(db, order_id):
    """Считает число реплик заказа по статусам и долю принятых. Сложность O(n + k)."""
    if find_by_id(db, "orders", order_id) is None:
        return None
    character_ids = {c["id"] for c in db["characters"] if c["order_id"] == order_id}
    counts = {status: 0 for status in LINE_STATUSES}
    total = 0
    for line in db["lines"]:
        if line["character_id"] in character_ids:
            counts[line["status"]] += 1
            total += 1
    percent = round(100.0 * counts["accepted"] / total, 1) if total else 0.0
    return {"total": total, "by_status": counts, "accepted_percent": percent}
