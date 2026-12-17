package studio.model;

/** Сотрудник студии: продюсер, звукорежиссёр и т. д. */
public class Employee extends Person {
    private final String role;

    public Employee(int id, String fullName, String role, String contact) {
        super(id, fullName, contact);
        this.role = role;
    }

    public String getRole() { return role; }

    @Override
    public String describe() {
        return "Сотрудник " + getFullName() + " (" + role + ")";
    }
}
