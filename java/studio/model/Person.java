package studio.model;

/** Абстрактный человек: общий родитель для актёра и сотрудника. */
public abstract class Person implements Entity {
    private final int id;
    private final String fullName;
    private final String contact;

    protected Person(int id, String fullName, String contact) {
        this.id = id;
        this.fullName = fullName;
        this.contact = contact;
    }

    @Override
    public int getId() { return id; }

    public String getFullName() { return fullName; }

    public String getContact() { return contact; }

    /** Краткое описание. Каждый наследник описывает себя по-своему (полиморфизм). */
    public abstract String describe();

    @Override
    public String toString() { return describe(); }
}
