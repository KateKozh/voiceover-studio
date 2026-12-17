package studio.model;

/** Заказчик: игровая студия или издатель. */
public class Customer implements Entity {
    private final int id;
    private final String name;
    private final String contactPerson;
    private final String email;

    public Customer(int id, String name, String contactPerson, String email) {
        this.id = id;
        this.name = name;
        this.contactPerson = contactPerson;
        this.email = email;
    }

    @Override
    public int getId() { return id; }

    public String getName() { return name; }

    public String getContactPerson() { return contactPerson; }

    public String getEmail() { return email; }
}
