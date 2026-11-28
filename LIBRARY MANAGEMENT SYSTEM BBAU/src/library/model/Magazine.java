package library.model;

/**
 * Magazine class extends LibraryItem.
 * Demonstrates Inheritance and Method Overriding (Polymorphism).
 */
public class Magazine extends LibraryItem {
    private String issueNumber;
    private String frequency;

    public Magazine(String id, String title, String publisher, int totalCopies, String issueNumber, String frequency) {
        super(id, title, publisher, totalCopies);
        this.issueNumber = (issueNumber == null || issueNumber.isBlank()) ? "1" : issueNumber.trim();
        this.frequency = (frequency == null || frequency.isBlank()) ? "Monthly" : frequency.trim();
    }

    @Override
    public String getItemType() {
        return "Magazine";
    }

    @Override
    public String getExtraInfo() {
        return "Issue #" + issueNumber + " | " + frequency;
    }

    public String getIssueNumber() {
        return issueNumber;
    }

    public void setIssueNumber(String issueNumber) {
        this.issueNumber = (issueNumber == null || issueNumber.isBlank()) ? "1" : issueNumber.trim();
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = (frequency == null || frequency.isBlank()) ? "Monthly" : frequency.trim();
    }
}
