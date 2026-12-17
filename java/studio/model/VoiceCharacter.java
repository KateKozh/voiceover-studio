package studio.model;

/** Персонаж игры, которого нужно озвучить (имя Character занято в java.lang). */
public class VoiceCharacter implements Entity {
    private final int id;
    private final int orderId;
    private final String name;
    private final String description;

    public VoiceCharacter(int id, int orderId, String name, String description) {
        this.id = id;
        this.orderId = orderId;
        this.name = name;
        this.description = description;
    }

    @Override
    public int getId() { return id; }

    public int getOrderId() { return orderId; }

    public String getName() { return name; }

    public String getDescription() { return description; }
}
