package library.model;

/**
 * Book class extends LibraryItem.
 * Demonstrates Inheritance and Method Overriding (Polymorphism).
 */
public class Book extends LibraryItem {
    private String isbn;
    private String genre;

    public Book(String id, String title, String author, int totalCopies, String isbn, String genre) {
        super(id, title, author, totalCopies);
        this.isbn = (isbn == null || isbn.isBlank()) ? "N/A" : isbn.trim();
        this.genre = (genre == null || genre.isBlank()) ? "General" : genre.trim();
    }

    @Override
    public String getItemType() {
        return "Book";
    }

    @Override
    public String getExtraInfo() {
        return "ISBN: " + isbn + " | " + genre;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = (isbn == null || isbn.isBlank()) ? "N/A" : isbn.trim();
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = (genre == null || genre.isBlank()) ? "General" : genre.trim();
    }
}
