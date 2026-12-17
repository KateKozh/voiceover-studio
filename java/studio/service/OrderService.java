package studio.service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import studio.model.Customer;
import studio.model.Order;
import studio.model.OrderStatus;
import studio.repo.Studio;

/** Заказчики и заказы. */
public class OrderService {
    private final Studio studio;

    public OrderService(Studio studio) {
        this.studio = studio;
    }

    public Customer addCustomer(String name, String contactPerson, String email) {
        return studio.customers.add(new Customer(studio.customers.nextId(), name, contactPerson, email));
    }

    public Order addOrder(int customerId, int producerId, String gameTitle,
                          LocalDate requestDate, LocalDate deadline, double budget) {
        if (!studio.customers.exists(customerId)) {
            throw new StudioException("Заказчик с id=" + customerId + " не найден");
        }
        if (!studio.employees.exists(producerId)) {
            throw new StudioException("Сотрудник с id=" + producerId + " не найден");
        }
        Order order = new Order(studio.orders.nextId(), customerId, producerId, gameTitle,
                requestDate, deadline, budget, OrderStatus.NEW);
        return studio.orders.add(order);
    }

    /** Просроченные заказы, самые старые сроки первыми. O(o log o). */
    public List<Order> overdueOrders(LocalDate today) {
        return studio.orders.all().stream()
                .filter(order -> order.isOverdue(today))
                .sorted(Comparator.comparing(Order::getDeadline))
                .toList();
    }

    /** Все заказы по возрастанию срока сдачи. O(o log o). */
    public List<Order> sortedByDeadline() {
        return studio.orders.all().stream()
                .sorted(Comparator.comparing(Order::getDeadline))
                .toList();
    }
}
