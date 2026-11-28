package library.model;

/**
 * Abstract base class representing a Person in the system.
 * Demonstrates Abstraction and Encapsulation.
 */
public abstract class Person {
    private String id;
    private String name;
    private String email;

    public Person(String id, String name, String email) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID cannot be empty.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.email = (email == null || email.isBlank()) ? "N/A" : email.trim();
    }

    // Abstract method implemented differently by subclasses
    public abstract String getRole();

    // Polymorphic role permissions (overridden by Admin and Librarian)
    public boolean canManageCatalog() {
        return false;
    }

    public boolean canManageMembers() {
        return false;
    }

    public boolean canResetSystem() {
        return false;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        this.name = name.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = (email == null || email.isBlank()) ? "N/A" : email.trim();
    }
}
