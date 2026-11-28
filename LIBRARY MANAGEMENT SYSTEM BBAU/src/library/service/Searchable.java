package library.service;

/**
 * Searchable interface demonstrates Abstraction and Polymorphism.
 * Any class that implements this interface can be searched uniformly by keyword.
 */
public interface Searchable {
    boolean matches(String keyword);
}
