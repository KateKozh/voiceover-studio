package studio.model;

import java.time.LocalDate;

/** Назначение актёра на персонажа на период. Связывает персонажей и актёров (M:N) */
public class Assignment implements Entity {
    private final int id;
    private final int characterId;
    private final int actorId;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private boolean active;

    public Assignment(int id, int characterId, int actorId, LocalDate startDate, LocalDate endDate) {
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Дата окончания раньше даты начала");
        }
        this.id = id;
        this.characterId = characterId;
        this.actorId = actorId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.active = true;
    }

    @Override
    public int getId() { return id; }

    public int getCharacterId() { return characterId; }

    public int getActorId() { return actorId; }

    public LocalDate getStartDate() { return startDate; }

    public LocalDate getEndDate() { return endDate; }

    public boolean isActive() { return active; }

    public void cancel() { this.active = false; }

    /** Периоды пересекаются, если начало каждого не позже конца другого. */
    public boolean overlaps(LocalDate start, LocalDate end) {
        return !startDate.isAfter(end) && !start.isAfter(endDate);
    }
}
