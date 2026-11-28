package library.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Represents a borrowing transaction linking a Member and a LibraryItem.
 * Demonstrates Encapsulation and Object Association.
 */
public class IssueRecord {
    private final String recordId;
    private final String itemId;
    private final String itemTitle;
    private final String memberId;
    private final String memberName;
    private final LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private double fineAmount;

    public IssueRecord(String recordId, String itemId, String itemTitle,
                       String memberId, String memberName,
                       LocalDate issueDate, LocalDate dueDate) {
        this.recordId = recordId;
        this.itemId = itemId;
        this.itemTitle = itemTitle;
        this.memberId = memberId;
        this.memberName = memberName;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = null;
        this.fineAmount = 0.0;
    }

    public boolean isReturned() {
        return returnDate != null;
    }

    public boolean isOverdue() {
        LocalDate checkDate = (returnDate != null) ? returnDate : LocalDate.now();
        return checkDate.isAfter(dueDate);
    }

    public long getOverdueDays() {
        LocalDate checkDate = (returnDate != null) ? returnDate : LocalDate.now();
        if (!checkDate.isAfter(dueDate)) {
            return 0;
        }
        return ChronoUnit.DAYS.between(dueDate, checkDate);
    }

    public String getStatus() {
        if (isReturned()) {
            return "Returned";
        }
        return isOverdue() ? "Overdue" : "Issued";
    }

    public void markReturned(LocalDate returnDate, double finePerDay) {
        this.returnDate = returnDate;
        if (returnDate.isAfter(dueDate)) {
            long daysLate = ChronoUnit.DAYS.between(dueDate, returnDate);
            this.fineAmount = daysLate * finePerDay;
        } else {
            this.fineAmount = 0.0;
        }
    }

    public void extendDueDate(int extraDays) {
        if (isReturned()) {
            throw new IllegalStateException("Cannot renew an already returned item.");
        }
        if (extraDays < 1) {
            throw new IllegalArgumentException("Extension days must be positive.");
        }
        this.dueDate = this.dueDate.plusDays(extraDays);
    }

    // Used when loading saved records from disk
    public void restoreReturnState(LocalDate returnDate, double fineAmount) {
        this.returnDate = returnDate;
        this.fineAmount = fineAmount;
    }

    public String getRecordId() {
        return recordId;
    }

    public String getItemId() {
        return itemId;
    }

    public String getItemTitle() {
        return itemTitle;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getMemberName() {
        return memberName;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public String getReturnDateText() {
        return (returnDate == null) ? "-" : returnDate.toString();
    }

    public double getFineAmount() {
        return fineAmount;
    }

    public String getFineText() {
        return String.format("Rs. %.2f", fineAmount);
    }
}
