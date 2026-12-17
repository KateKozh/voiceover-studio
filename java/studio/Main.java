package studio;

import java.time.LocalDate;

import studio.model.Order;
import studio.model.Person;
import studio.repo.Studio;
import studio.service.ActorService;
import studio.service.CostEstimator;
import studio.service.Estimate;
import studio.service.Estimator;
import studio.service.OrderService;
import studio.service.ReadinessReport;
import studio.service.ReportService;
import studio.service.StudioException;

/** Демонстрация Java-версии системы на тех же данных, что и в Python. */
public class Main {
    public static void main(String[] args) {
        Studio studio = DemoData.create();
        OrderService orders = new OrderService(studio);
        ActorService actors = new ActorService(studio);
        Estimator estimator = new CostEstimator(studio, 0.15);   // переменная типа интерфейса
        ReportService reports = new ReportService(studio);

        System.out.println("=== Заказы по сроку ===");
        for (Order o : orders.sortedByDeadline()) {
            System.out.printf("#%d %-12s срок %s статус %s%n", o.getId(), o.getGameTitle(), o.getDeadline(), o.getStatus());
        }

        System.out.println("\n=== Люди студии (полиморфизм: describe() у каждого свой) ===");
        for (Person p : studio.actors.all()) {
            System.out.println(p);
        }
        for (Person p : studio.employees.all()) {
            System.out.println(p);
        }

        System.out.println("\n=== Смета заказа 1 ===");
        Estimate e = estimator.estimate(1);
        System.out.printf("Сумма по репликам: %.2f, итого с накладными: %.2f%n", e.subtotal(), e.total());

        System.out.println("\n=== Готовность заказа 1 ===");
        ReadinessReport r = reports.readiness(1);
        System.out.printf("Всего реплик: %d, принято: %.1f%%%n", r.total(), r.acceptedPercent());
        r.byStatus().forEach((status, count) -> System.out.println("  " + status.getTitle() + ": " + count));

        System.out.println("\n=== Просроченные на 2026-11-01 ===");
        orders.overdueOrders(LocalDate.parse("2026-11-01"))
                .forEach(o -> System.out.println("#" + o.getId() + " " + o.getGameTitle()));

        System.out.println("\n=== Конфликт занятости ===");
        try {
            actors.assignActor(3, 1, LocalDate.parse("2026-10-10"), LocalDate.parse("2026-10-12"));
        } catch (StudioException ex) {
            System.out.println("Ошибка: " + ex.getMessage());
        }
    }
}
