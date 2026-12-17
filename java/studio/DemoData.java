package studio;

import java.time.LocalDate;

import studio.model.Actor;
import studio.model.Assignment;
import studio.model.AudioFile;
import studio.model.Customer;
import studio.model.DialogLine;
import studio.model.Employee;
import studio.model.LineStatus;
import studio.model.Order;
import studio.model.OrderStatus;
import studio.model.Revision;
import studio.model.VoiceCharacter;
import studio.repo.Studio;

/** Демонстрационные данные: те же, что в Python-версии. */
public final class DemoData {
    private DemoData() { }


    public static Studio create() {
        Studio s = new Studio();
        s.customers.add(new Customer(1, "Студия Nova Games", "Иванов П.", "info@novagames.example"));
        s.employees.add(new Employee(1, "Смирнова А.В.", "продюсер", "-"));
        s.employees.add(new Employee(2, "Орлов Д.С.", "звукорежиссёр", "-"));
        s.orders.add(new Order(1, 1, 1, "Lost Signal", LocalDate.parse("2026-10-01"),
                LocalDate.parse("2026-10-25"), 150000.0, OrderStatus.IN_PROGRESS));
        s.orders.add(new Order(2, 1, 1, "Iron Garden", LocalDate.parse("2026-10-20"),
                LocalDate.parse("2026-12-15"), 90000.0, OrderStatus.NEW));
        s.characters.add(new VoiceCharacter(1, 1, "Капитан Рэй", "Низкий хриплый голос"));
        s.characters.add(new VoiceCharacter(2, 1, "Ассистент ИИ", "Ровный синтетический голос"));
        s.characters.add(new VoiceCharacter(3, 2, "Садовник", "Пожилой, спокойный"));
        s.actors.add(new Actor(1, "Крылов Н.И.", "М", "35-45", 450.0, "+7 900 000-00-01"));
        s.actors.add(new Actor(2, "Белова Е.М.", "Ж", "25-35", 400.0, "+7 900 000-00-02"));

        LineStatus[] statuses = {LineStatus.ACCEPTED, LineStatus.ACCEPTED, LineStatus.RECORDED,
                LineStatus.REVISION, LineStatus.NEW, LineStatus.NEW};
        for (int i = 1; i <= statuses.length; i++) {
            int characterId = i <= 4 ? 1 : 2;
            s.lines.add(new DialogLine(i, characterId, "Реплика №" + i, String.format("00:00:%02d", i * 5), statuses[i - 1]));
        }
        s.lines.add(new DialogLine(7, 3, "Реплика №7", "00:01:10", LineStatus.NEW));

        s.assignments.add(new Assignment(1, 1, 1, LocalDate.parse("2026-10-05"), LocalDate.parse("2026-10-15")));
        s.assignments.add(new Assignment(2, 2, 2, LocalDate.parse("2026-10-05"), LocalDate.parse("2026-10-15")));
        s.audioFiles.add(new AudioFile(1, 1, 1, "audio/lost_signal/line1_v1.wav", 1, LocalDate.parse("2026-10-06")));
        s.audioFiles.add(new AudioFile(2, 3, 1, "audio/lost_signal/line3_v1.wav", 1, LocalDate.parse("2026-10-07")));
        s.revisions.add(new Revision(1, 4, "Слишком тихо, перезаписать", LocalDate.parse("2026-10-09")));
        return s;
    }
}
