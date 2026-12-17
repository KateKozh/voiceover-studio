package studio.service;

/** Интерфейс расчёта сметы. Позволяет подменить правило расчёта, не меняя остальной код. */
public interface Estimator {
    Estimate estimate(int orderId);
}
