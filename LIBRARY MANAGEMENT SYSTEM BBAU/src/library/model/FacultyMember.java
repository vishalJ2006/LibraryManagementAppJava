package library.model;

/**
 * FacultyMember demonstrates Multi-level Inheritance (Person -> Member -> FacultyMember)
 * and Polymorphism via faculty-specific borrowing rules.
 */
public class FacultyMember extends Member {
    private String designation;

    public FacultyMember(String id, String name, String email, String department, String designation) {
        super(id, name, email, department);
        this.designation = (designation == null || designation.isBlank()) ? "Professor" : designation.trim();
    }

    @Override
    public String getRole() {
        return "Faculty";
    }

    @Override
    public int getBorrowLimit() {
        return 6; // Faculty can borrow up to 6 items at a time
    }

    @Override
    public int getMaxBorrowDays() {
        return 30; // 30-day loan period
    }

    @Override
    public double getFinePerDay() {
        return 2.0; // Rs. 2 per overdue day
    }

    @Override
    public String getExtraDetail() {
        return designation;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = (designation == null || designation.isBlank()) ? "Professor" : designation.trim();
    }
}
