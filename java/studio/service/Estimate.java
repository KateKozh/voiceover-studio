package studio.service;

import java.util.List;

/** Результат расчёта сметы. record - неизменяемый класс-контейнер, геттеры создаются автоматически. */
public record Estimate(double subtotal, double overhead, double total, List<String> unassigned) { }
