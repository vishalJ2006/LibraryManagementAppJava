package library;

import library.model.*;
import library.service.AuthService;
import library.service.Library;

import java.time.LocalDate;

/**
 * Standalone verification suite for OOP models, role-based authentication, and Library service logic.
 */
public class LibraryTest {
    public static void main(String[] args) {
        testInheritanceAndPolymorphism();
        testEncapsulationValidation();
        testAuthenticationAndRolePermissions();
        testLibraryCrudIssueRenewReturnAndFine();
        System.out.println("ALL TESTS PASSED!");
    }

    private static void testInheritanceAndPolymorphism() {
        LibraryItem book = new Book("B901", "Java Basics", "James Gosling", 2, "123-456", "Programming");
        LibraryItem mag = new Magazine("M901", "Tech Today", "TechPress", 1, "Vol 5", "Weekly");

        assertEqual("Book", book.getItemType(), "Book itemType");
        assertEqual("Magazine", mag.getItemType(), "Magazine itemType");
        assertTrue(book.matches("gosling"), "Book search by author");
        assertTrue(mag.matches("weekly"), "Magazine search by frequency");

        Member student = new StudentMember("S901", "Riya", "riya@bbau.ac.in", "CS", "BCA");
        Member faculty = new FacultyMember("F901", "Dr. Verma", "verma@bbau.ac.in", "CS", "Professor");

        assertEqual("Student", student.getRole(), "Student role");
        assertEqual("Faculty", faculty.getRole(), "Faculty role");
        assertEqual(3, student.getBorrowLimit(), "Student borrow limit");
        assertEqual(6, faculty.getBorrowLimit(), "Faculty borrow limit");
        assertEqual(14, student.getMaxBorrowDays(), "Student max days");
        assertEqual(30, faculty.getMaxBorrowDays(), "Faculty max days");
        assertEqual(5.0, student.getFinePerDay(), "Student fine per day");
        assertEqual(2.0, faculty.getFinePerDay(), "Faculty fine per day");
    }

    private static void testEncapsulationValidation() {
        boolean threw = false;
        try {
            new Book("B902", "", "Author", 1, "111", "Genre");
        } catch (IllegalArgumentException expected) {
            threw = true;
        }
        assertTrue(threw, "Blank title should throw IllegalArgumentException");

        threw = false;
        try {
            new Book("B903", "Valid", "Author", 0, "111", "Genre");
        } catch (IllegalArgumentException expected) {
            threw = true;
        }
        assertTrue(threw, "Zero copies should throw IllegalArgumentException");
    }

    private static void testAuthenticationAndRolePermissions() {
        Library library = new Library();
        library.resetSampleData();
        AuthService auth = new AuthService(library);

        Person admin = auth.authenticate("Admin", "admin", "Admin123");
        assertEqual("Admin", admin.getRole(), "Admin role");
        assertTrue(admin.canManageCatalog(), "Admin can manage catalog");
        assertTrue(admin.canManageMembers(), "Admin can manage members");
        assertTrue(admin.canResetSystem(), "Admin can reset system");

        Person librarian = auth.authenticate("Librarian", "librarian", "Lib123");
        assertEqual("Librarian", librarian.getRole(), "Librarian role");
        assertTrue(librarian.canManageCatalog(), "Librarian can manage catalog");
        assertTrue(librarian.canManageMembers(), "Librarian can manage members");
        assertTrue(!librarian.canResetSystem(), "Librarian cannot reset system");

        Person member = auth.authenticate("Member", "member", "Mem123");
        assertTrue(member instanceof Member, "Member login returns Member subclass");
        assertTrue(!member.canManageCatalog(), "Member cannot add/delete catalog");
        assertTrue(!member.canManageMembers(), "Member cannot manage members");

        Person specificMember = auth.authenticate("Member", "F101", "Mem123");
        assertEqual("F101", specificMember.getId(), "Member can sign in by ID");

        boolean failed = false;
        try {
            auth.authenticate("Admin", "admin", "wrong");
        } catch (IllegalArgumentException expected) {
            failed = true;
        }
        assertTrue(failed, "Wrong password should throw IllegalArgumentException");
    }

    private static void testLibraryCrudIssueRenewReturnAndFine() {
        Library library = new Library();
        library.resetSampleData();

        // Add & update & delete book
        library.addItem(new Book("B999", "Temp Book", "Author X", 2, "000-111", "Test"));
        assertTrue(library.findItemById("B999").isPresent(), "Added book exists");
        library.updateItem("B999", "Updated Book", "Author Y", 4, "000-222", "Science");
        assertEqual("Updated Book", library.findItemById("B999").orElseThrow().getTitle(), "Updated book title");
        assertEqual(4, library.findItemById("B999").orElseThrow().getTotalCopies(), "Updated copies");
        library.removeItem("B999");
        assertTrue(library.findItemById("B999").isEmpty(), "Deleted book removed");

        // Issue & Renew
        int initialAvail = library.findItemById("B103").orElseThrow().getAvailableCopies();
        IssueRecord rec = library.issueItem("B103", "F101");
        assertEqual("Issued", rec.getStatus(), "New record status");
        assertEqual(LocalDate.now().plusDays(30), rec.getDueDate(), "Faculty 30-day due date");
        assertEqual(initialAvail - 1, library.findItemById("B103").orElseThrow().getAvailableCopies(), "Copies decremented");

        library.renewItem(rec.getRecordId(), 7);
        assertEqual(LocalDate.now().plusDays(37), rec.getDueDate(), "Renewed due date +7 days");

        // Return seeded overdue record R1002 (4 days overdue for Student S102 -> 4 * 5 = Rs. 20)
        IssueRecord returnedOverdue = library.returnItem("R1002");
        assertEqual("Returned", returnedOverdue.getStatus(), "Returned status");
        assertEqual(20.0, returnedOverdue.getFineAmount(), "Overdue fine calculation");

        // Restore clean sample state after test
        library.resetSampleData();
    }

    private static void assertTrue(boolean condition, String label) {
        if (!condition) {
            throw new AssertionError("Assertion failed: " + label);
        }
    }

    private static void assertEqual(Object expected, Object actual, String label) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError("Assertion failed [" + label + "]: expected=" + expected + ", actual=" + actual);
        }
    }
}
