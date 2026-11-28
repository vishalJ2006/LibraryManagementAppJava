package library.model;

/**
 * Librarian class extends Person (Inheritance & Polymorphism).
 * Can add, edit, and delete books/magazines, manage members, and handle issue/return transactions.
 */
public class Librarian extends Person {
    private String shift;

    public Librarian(String id, String name, String email, String shift) {
        super(id, name, email);
        this.shift = (shift == null || shift.isBlank()) ? "Day Shift" : shift.trim();
    }

    @Override
    public String getRole() {
        return "Librarian";
    }

    @Override
    public boolean canManageCatalog() {
        return true;
    }

    @Override
    public boolean canManageMembers() {
        return true;
    }

    public String getShift() {
        return shift;
    }
}
