package studio;

import java.time.LocalDate;
import java.util.List;

import studio.model.LineStatus;
import studio.repo.Studio;
import studio.service.ActorService;
import studio.service.CostEstimator;
import studio.service.Estimate;
import studio.service.LineService;
import studio.service.OrderService;
import studio.service.ReadinessReport;
import studio.service.ReportService;
import studio.service.StudioException;

/** Те же 12 проверок, что и в Python-версии (JUnit будет на этапе тестирования). */
public class SmokeTest {
    private static boolean allOk = true;

    private static void check(String name, boolean condition) {
        System.out.println((condition ? "OK   " : "FAIL ") + name);
        allOk &= condition;
    }

    private static LocalDate d(String s) { return LocalDate.parse(s); }

    public static void main(String[] args) {
        Studio studio = DemoData.create();
        OrderService orders = new OrderService(studio);
        ActorService actors = new ActorService(studio);
        LineService lines = new LineService(studio);
        CostEstimator estimator = new CostEstimator(studio, 0.15);
        ReportService reports = new ReportService(studio);

        check("смета заказа 1 = 2990.00", estimator.estimate(1).total() == 2990.0);
        Estimate e2 = estimator.estimate(2);
        check("заказ 2: персонаж без актёра отмечен", e2.unassigned().equals(List.of("Садовник")));
        boolean thrown = false;
        try {
            estimator.estimate(99);
        } catch (StudioException ex) {
            thrown = true;
        }
        check("несуществующий заказ -> исключение", thrown);

        check("конфликт: актёр 1 занят 10-20 октября", actors.hasConflict(1, d("2026-10-10"), d("2026-10-20")));
        check("нет конфликта после окончания", !actors.hasConflict(1, d("2026-10-16"), d("2026-10-20")));
        thrown = false;
        try {
            actors.assignActor(3, 1, d("2026-10-10"), d("2026-10-12"));
        } catch (StudioException ex) {
            thrown = true;
        }
        check("назначение при конфликте отклонено", thrown);
        check("назначение в свободный период принято",
                actors.assignActor(3, 1, d("2026-11-01"), d("2026-11-10")) != null);

        check("реплик заказа 1 со статусом NEW = 2", lines.filterLines(1, null, LineStatus.NEW).size() == 2);
        check("просрочен только заказ 1",
                orders.overdueOrders(d("2026-11-01")).stream().map(o -> o.getId()).toList().equals(List.of(1)));

        ReadinessReport report = reports.readiness(1);
        check("готовность заказа 1 = 33.3%", report.acceptedPercent() == 33.3);

        check("вторая версия файла реплики 1", lines.addAudioFile(1, 1, "audio/new.wav", d("2026-10-30")).getVersion() == 2);
        lines.addRevision(2, "Изменить интонацию", d("2026-10-30"));
        check("правка переводит реплику в REVISION", studio.lines.findById(2).get().getStatus() == LineStatus.REVISION);

        System.out.println(allOk ? "Все проверки пройдены" : "Есть ошибки");
        if (!allOk) {
            System.exit(1);
        }
    }
}
