package studio.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import studio.model.Actor;
import studio.model.Assignment;
import studio.model.DialogLine;
import studio.model.VoiceCharacter;
import studio.repo.Studio;

/**
 * Смета = сумма (число реплик персонажа x ставка назначенного актёра) + накладные расходы.
 * Сложность O(n + k + m): n - реплики, k - персонажи, m - назначения (поиск актёра по id - O(1)).
 */
public class CostEstimator implements Estimator {
    private final Studio studio;
    private final double overhead;

    public CostEstimator(Studio studio, double overhead) {
        this.studio = studio;
        this.overhead = overhead;
    }

    @Override
    public Estimate estimate(int orderId) {
        studio.orders.findById(orderId)
                .orElseThrow(() -> new StudioException("Заказ с id=" + orderId + " не найден"));

        List<VoiceCharacter> characters = new ArrayList<>();
        Map<Integer, Integer> lineCount = new HashMap<>();
        for (VoiceCharacter c : studio.characters.all()) {
            if (c.getOrderId() == orderId) {
                characters.add(c);
                lineCount.put(c.getId(), 0);
            }
        }
        Map<Integer, Double> rateByCharacter = new HashMap<>();
        for (Assignment a : studio.assignments.all()) {
            if (a.isActive()) {
                double rate = studio.actors.findById(a.getActorId()).map(Actor::getRate).orElse(0.0);
                rateByCharacter.put(a.getCharacterId(), rate);
            }
        }
        for (DialogLine line : studio.lines.all()) {
            lineCount.computeIfPresent(line.getCharacterId(), (id, count) -> count + 1);
        }

        double subtotal = 0.0;
        List<String> unassigned = new ArrayList<>();
        for (VoiceCharacter c : characters) {
            Double rate = rateByCharacter.get(c.getId());
            if (rate != null) {
                subtotal += lineCount.get(c.getId()) * rate;
            } else {
                unassigned.add(c.getName());
            }
        }
        return new Estimate(round2(subtotal), overhead, round2(subtotal * (1 + overhead)), unassigned);
    }

    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
