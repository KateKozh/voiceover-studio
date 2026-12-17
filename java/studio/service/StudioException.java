package studio.service;

/** Ошибка бизнес-логики: объект не найден, актёр занят и т. п. */
public class StudioException extends RuntimeException {
    public StudioException(String message) {
        super(message);
    }
}
