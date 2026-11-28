package library.model;

import library.service.Searchable;

/**
 * Abstract Member class extending Person (Inheritance).
 * Defines polymorphic borrowing rules overridden by StudentMember and FacultyMember.
 */
public abstract class Member extends Person implements Searchable {
    private String department;

    public Member(String id, String name, String email, String department) {
        super(id, name, email);
        this.department = (department == null || department.isBlank()) ? "General" : department.trim();
    }

    // Polymorphic borrowing policies
    public abstract int getBorrowLimit();

    public abstract int getMaxBorrowDays();

    public abstract double getFinePerDay();

    public abstract String getExtraDetail();

    @Override
    public boolean matches(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return true;
        }
        String q = keyword.trim().toLowerCase();
        return getId().toLowerCase().contains(q)
                || getName().toLowerCase().contains(q)
                || getEmail().toLowerCase().contains(q)
                || department.toLowerCase().contains(q)
                || getRole().toLowerCase().contains(q)
                || getExtraDetail().toLowerCase().contains(q);
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = (department == null || department.isBlank()) ? "General" : department.trim();
    }

    @Override
    public String toString() {
        return "[" + getId() + "] " + getName() + " (" + getRole() + ")";
    }
}
