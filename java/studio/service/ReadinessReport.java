package studio.service;

import java.util.Map;

import studio.model.LineStatus;

/** Отчёт о готовности заказа: число реплик по статусам и доля принятых. */
public record ReadinessReport(int total, Map<LineStatus, Integer> byStatus, double acceptedPercent) { }
