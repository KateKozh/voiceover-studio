package studio.model;

import java.time.LocalDate;

/** Заказ на озвучивание игры. */
public class Order implements Entity {
    private final int id;
    private final int customerId;
    private final int producerId;
    private final String gameTitle;
    private final LocalDate requestDate;
    private final LocalDate deadline;
    private final double budget;
    private OrderStatus status;

    public Order(int id, int customerId, int producerId, String gameTitle,
                 LocalDate requestDate, LocalDate deadline, double budget, OrderStatus status) {
        if (deadline.isBefore(requestDate)) {
            throw new IllegalArgumentException("Срок сдачи раньше даты заявки");
        }
        if (budget < 0) {
            throw new IllegalArgumentException("Бюджет не может быть отрицательным");
        }
        this.id = id;
        this.customerId = customerId;
        this.producerId = producerId;
        this.gameTitle = gameTitle;
        this.requestDate = requestDate;
        this.deadline = deadline;
        this.budget = budget;
        this.status = status;
    }

    @Override
    public int getId() { return id; }

    public int getCustomerId() { return customerId; }

    public int getProducerId() { return producerId; }

    public String getGameTitle() { return gameTitle; }

    public LocalDate getRequestDate() { return requestDate; }

    public LocalDate getDeadline() { return deadline; }

    public double getBudget() { return budget; }

    public OrderStatus getStatus() { return status; }

    public void setStatus(OrderStatus status) { this.status = status; }

    /** Заказ просрочен, если он не завершён, а срок уже прошёл. */
    public boolean isOverdue(LocalDate today) {
        return status != OrderStatus.DONE && deadline.isBefore(today);
    }
}
