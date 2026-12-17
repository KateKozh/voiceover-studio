package studio.service;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import studio.model.DialogLine;
import studio.model.LineStatus;
import studio.model.VoiceCharacter;
import studio.repo.Studio;

/** Отчёты по заказу. */
public class ReportService {
    private final Studio studio;

    public ReportService(Studio studio) {
        this.studio = studio;
    }

    /** Число реплик заказа по статусам и доля принятых. O(n + k). */
    public ReadinessReport readiness(int orderId) {
        studio.orders.findById(orderId)
                .orElseThrow(() -> new StudioException("Заказ с id=" + orderId + " не найден"));
        Set<Integer> characterIds = new HashSet<>();
        for (VoiceCharacter c : studio.characters.all()) {
            if (c.getOrderId() == orderId) {
                characterIds.add(c.getId());
            }
        }
        Map<LineStatus, Integer> counts = new EnumMap<>(LineStatus.class);
        for (LineStatus s : LineStatus.values()) {
            counts.put(s, 0);
        }
        int total = 0;
        for (DialogLine line : studio.lines.all()) {
            if (characterIds.contains(line.getCharacterId())) {
                counts.merge(line.getStatus(), 1, Integer::sum);
                total++;
            }
        }
        double percent = total == 0 ? 0.0 : Math.round(1000.0 * counts.get(LineStatus.ACCEPTED) / total) / 10.0;
        return new ReadinessReport(total, counts, percent);
    }
}
