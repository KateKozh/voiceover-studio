package studio.service;

import java.time.LocalDate;

import studio.model.Actor;
import studio.model.Assignment;
import studio.repo.Studio;

/** Актёры и их назначения на персонажей. */
public class ActorService {
    private final Studio studio;

    public ActorService(Studio studio) {
        this.studio = studio;
    }

    public Actor addActor(String fullName, String gender, String voiceAge, double rate, String contact) {
        return studio.actors.add(new Actor(studio.actors.nextId(), fullName, gender, voiceAge, rate, contact));
    }

    /** Занят ли актёр в период [start; end]. Один проход по назначениям: O(m). */
    public boolean hasConflict(int actorId, LocalDate start, LocalDate end) {
        for (Assignment a : studio.assignments.all()) {
            if (a.getActorId() == actorId && a.isActive() && a.overlaps(start, end)) {
                return true;
            }
        }
        return false;
    }

    /** Назначает актёра на персонажа, если он свободен. Иначе бросает StudioException. */
    public Assignment assignActor(int characterId, int actorId, LocalDate start, LocalDate end) {
        if (!studio.characters.exists(characterId)) {
            throw new StudioException("Персонаж с id=" + characterId + " не найден");
        }
        if (!studio.actors.exists(actorId)) {
            throw new StudioException("Актёр с id=" + actorId + " не найден");
        }
        if (hasConflict(actorId, start, end)) {
            throw new StudioException("Актёр занят в указанный период");
        }
        return studio.assignments.add(new Assignment(studio.assignments.nextId(), characterId, actorId, start, end));
    }
}
