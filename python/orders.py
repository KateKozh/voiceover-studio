"""Функции для работы с заказчиками и заказами."""
from data import ORDER_STATUSES, find_by_id, next_id


def add_customer(db, name, contact, email):
    """Добавляет заказчика и возвращает созданную запись"""
    customer = {"id": next_id(db, "customers"), "name": name, "contact": contact, "email": email}
    db["customers"].append(customer)
    return customer


def add_order(db, customer_id, producer_id, game_title, request_date, deadline, budget):
    """Регистрирует заказ. Возвращает (запись, None) или (None, текст ошибки)."""
    if find_by_id(db, "customers", customer_id) is None:
        return None, "Заказчик с id=%s не найден" % customer_id
    if find_by_id(db, "employees", producer_id) is None:
        return None, "Сотрудник с id=%s не найден" % producer_id
    if deadline < request_date:
        return None, "Срок сдачи раньше даты заявки"
    if budget < 0:
        return None, "Бюджет не может быть отрицательным"
    order = {"id": next_id(db, "orders"), "customer_id": customer_id, "producer_id": producer_id,
             "game_title": game_title, "request_date": request_date, "deadline": deadline,
             "budget": float(budget), "status": "new"}
    db["orders"].append(order)
    return order, None


def set_order_status(db, order_id, status):
    """Меняет статус заказа. Возвращает True при успехе."""
    order = find_by_id(db, "orders", order_id)
    if order is None or status not in ORDER_STATUSES:
        return False
    order["status"] = status
    return True


def overdue_orders(db, today):
    """Возвращает незавершённые заказы с просроченным сроком, самые старые сначала.

    Даты в формате ГГГГ-ММ-ДД, поэтому строки сравниваются как даты.
    Сложность: фильтрация O(n) + сортировка O(n log n) = O(n log n).
    """
    result = [order for order in db["orders"]
              if order["status"] != "done" and order["deadline"] < today]
    result.sort(key=lambda order: order["deadline"])
    return result


def sorted_by_deadline(db):
    """Все заказы, отсортированные по сроку сдачи. O(n log n)."""
    return sorted(db["orders"], key=lambda order: order["deadline"])
