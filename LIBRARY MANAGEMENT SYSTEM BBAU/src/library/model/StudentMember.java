package library.model;

/**
 * StudentMember demonstrates Multi-level Inheritance (Person -> Member -> StudentMember)
 * and Polymorphism via student-specific borrowing rules.
 */
public class StudentMember extends Member {
    private String course;

    public StudentMember(String id, String name, String email, String department, String course) {
        super(id, name, email, department);
        this.course = (course == null || course.isBlank()) ? "B.Tech / B.Sc" : course.trim();
    }

    @Override
    public String getRole() {
        return "Student";
    }

    @Override
    public int getBorrowLimit() {
        return 3; // Students can borrow up to 3 items at a time
    }

    @Override
    public int getMaxBorrowDays() {
        return 14; // 14-day loan period
    }

    @Override
    public double getFinePerDay() {
        return 5.0; // Rs. 5 per overdue day
    }

    @Override
    public String getExtraDetail() {
        return course;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = (course == null || course.isBlank()) ? "B.Tech / B.Sc" : course.trim();
    }
}
