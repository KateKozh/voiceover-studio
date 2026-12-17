package studio.model;

import java.time.LocalDate;

/** Правка заказчика к реплике. */
public class Revision implements Entity {
    private final int id;
    private final int lineId;
    private final String comment;
    private final LocalDate created;
    private boolean open = true;

    public Revision(int id, int lineId, String comment, LocalDate created) {
        this.id = id;
        this.lineId = lineId;
        this.comment = comment;
        this.created = created;
    }

    @Override
    public int getId() { return id; }

    public int getLineId() { return lineId; }

    public String getComment() { return comment; }

    public LocalDate getCreated() { return created; }

    public boolean isOpen() { return open; }

    public void close() { this.open = false; }
}
