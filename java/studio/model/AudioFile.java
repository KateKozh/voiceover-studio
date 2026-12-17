package studio.model;

import java.time.LocalDate;

/** Версия записи реплики. */
public class AudioFile implements Entity {
    private final int id;
    private final int lineId;
    private final int actorId;
    private final String path;
    private final int version;
    private final LocalDate created;

    public AudioFile(int id, int lineId, int actorId, String path, int version, LocalDate created) {
        this.id = id;
        this.lineId = lineId;
        this.actorId = actorId;
        this.path = path;
        this.version = version;
        this.created = created;
    }

    @Override
    public int getId() { return id; }

    public int getLineId() { return lineId; }

    public int getActorId() { return actorId; }

    public String getPath() { return path; }

    public int getVersion() { return version; }

    public LocalDate getCreated() { return created; }
}
