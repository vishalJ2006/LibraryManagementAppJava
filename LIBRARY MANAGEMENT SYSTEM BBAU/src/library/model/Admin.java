package library.model;

/**
 * Admin class extends Person (Inheritance & Polymorphism).
 * Has full permissions: catalog management (add/edit/delete), member management, issue/return, and system reset.
 */
public class Admin extends Person {
    private String employeeCode;

    public Admin(String id, String name, String email, String employeeCode) {
        super(id, name, email);
        this.employeeCode = (employeeCode == null || employeeCode.isBlank()) ? "ADM-01" : employeeCode.trim();
    }

    @Override
    public String getRole() {
        return "Admin";
    }

    @Override
    public boolean canManageCatalog() {
        return true;
    }

    @Override
    public boolean canManageMembers() {
        return true;
    }

    @Override
    public boolean canResetSystem() {
        return true;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }
}
