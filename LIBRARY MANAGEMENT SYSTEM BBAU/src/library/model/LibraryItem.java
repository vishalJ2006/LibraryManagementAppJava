package library.model;

import library.service.Searchable;

/**
 * Abstract base class representing a general item in the library.
 * Demonstrates Abstraction, Encapsulation, and serves as parent for Inheritance.
 */
public abstract class LibraryItem implements Searchable {
    // Encapsulation: private fields accessible only through validated getters/setters
    private String id;
    private String title;
    private String creator; // Author for books, Publisher for magazines
    private int totalCopies;
    private int availableCopies;

    public LibraryItem(String id, String title, String creator, int totalCopies) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Item ID cannot be empty.");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }
        if (creator == null || creator.isBlank()) {
            throw new IllegalArgumentException("Author/Publisher cannot be empty.");
        }
        if (totalCopies < 1) {
            throw new IllegalArgumentException("Total copies must be at least 1.");
        }
        this.id = id.trim();
        this.title = title.trim();
        this.creator = creator.trim();
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
    }

    // Abstract methods to be overridden by subclasses (Polymorphism)
    public abstract String getItemType();

    public abstract String getExtraInfo();

    // Encapsulated business methods for borrowing and returning copies
    public boolean isAvailable() {
        return availableCopies > 0;
    }

    public boolean issueCopy() {
        if (availableCopies > 0) {
            availableCopies--;
            return true;
        }
        return false;
    }

    public boolean returnCopy() {
        if (availableCopies < totalCopies) {
            availableCopies++;
            return true;
        }
        return false;
    }

    // Searchable interface implementation
    @Override
    public boolean matches(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return true;
        }
        String q = keyword.trim().toLowerCase();
        return id.toLowerCase().contains(q)
                || title.toLowerCase().contains(q)
                || creator.toLowerCase().contains(q)
                || getItemType().toLowerCase().contains(q)
                || getExtraInfo().toLowerCase().contains(q);
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }
        this.title = title.trim();
    }

    public String getCreator() {
        return creator;
    }

    public void setCreator(String creator) {
        if (creator == null || creator.isBlank()) {
            throw new IllegalArgumentException("Author/Publisher cannot be empty.");
        }
        this.creator = creator.trim();
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public void setTotalCopies(int totalCopies) {
        int issuedCount = this.totalCopies - this.availableCopies;
        if (totalCopies < issuedCount) {
            throw new IllegalArgumentException("Total copies cannot be less than currently issued copies (" + issuedCount + ").");
        }
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies - issuedCount;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public void setAvailableCopies(int availableCopies) {
        if (availableCopies < 0 || availableCopies > totalCopies) {
            throw new IllegalArgumentException("Available copies must be between 0 and " + totalCopies);
        }
        this.availableCopies = availableCopies;
    }

    public String getAvailabilityText() {
        return availableCopies + " / " + totalCopies;
    }

    @Override
    public String toString() {
        return "[" + id + "] " + title + " (" + getItemType() + " - " + availableCopies + " avail)";
    }
}
