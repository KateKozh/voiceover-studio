package studio.model;

/** Реплика персонажа с таймкодом и статусом. */
public class DialogLine implements Entity {
    private final int id;
    private final int characterId;
    private final String text;
    private final String timecode;
    private LineStatus status;

    public DialogLine(int id, int characterId, String text, String timecode, LineStatus status) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Текст реплики пустой");
        }
        this.id = id;
        this.characterId = characterId;
        this.text = text;
        this.timecode = timecode;
        this.status = status;
    }

    @Override
    public int getId() { return id; }

    public int getCharacterId() { return characterId; }

    public String getText() { return text; }

    public String getTimecode() { return timecode; }

    public LineStatus getStatus() { return status; }

    public void setStatus(LineStatus status) { this.status = status; }
}
