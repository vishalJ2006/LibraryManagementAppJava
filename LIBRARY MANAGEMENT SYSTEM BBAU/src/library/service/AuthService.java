package library.service;

import library.model.Admin;
import library.model.Librarian;
import library.model.Member;
import library.model.Person;

import java.util.Optional;

/**
 * Handles role-based authentication for Admin, Librarian, and Member accounts.
 * Demonstrates Encapsulation and Polymorphism (returns a Person subclass based on login role).
 */
public class AuthService {
    private final Library library;

    public AuthService(Library library) {
        this.library = library;
    }

    /**
     * Authenticates a user based on account type, username/ID, and password.
     * Throws IllegalArgumentException if credentials are invalid.
     */
    public Person authenticate(String accountType, String username, String password) {
        if (accountType == null || accountType.isBlank()) {
            throw new IllegalArgumentException("Please select an account type.");
        }
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Please enter a username or Member ID.");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Please enter your password.");
        }

        String user = username.trim();
        String pass = password.trim();

        return switch (accountType.trim()) {
            case "Admin" -> {
                if ("admin".equalsIgnoreCase(user) && "Admin123".equals(pass)) {
                    yield new Admin("ADM101", "Library Administrator", "admin@bbau.ac.in", "ADM-01");
                }
                throw new IllegalArgumentException("Invalid Admin credentials. (Demo: admin / Admin123)");
            }
            case "Librarian" -> {
                if ("librarian".equalsIgnoreCase(user) && "Lib123".equals(pass)) {
                    yield new Librarian("LIB101", "Central Librarian", "librarian@bbau.ac.in", "Morning Shift");
                }
                throw new IllegalArgumentException("Invalid Librarian credentials. (Demo: librarian / Lib123)");
            }
            case "Member" -> {
                // Demo shortcut "member" maps to first registered member (e.g., S101)
                if ("member".equalsIgnoreCase(user) && "Mem123".equals(pass)) {
                    Optional<Member> defaultMember = library.findMemberById("S101")
                            .or(() -> library.searchMembers("").stream().findFirst());
                    yield defaultMember.orElseThrow(() ->
                            new IllegalStateException("No registered members found in library."));
                }
                // Any registered member can also sign in with their Member ID + Mem123 (or their ID)
                Optional<Member> found = library.findMemberById(user);
                if (found.isPresent() && ("Mem123".equals(pass) || found.get().getId().equalsIgnoreCase(pass))) {
                    yield found.get();
                }
                throw new IllegalArgumentException("Invalid Member credentials. (Demo: member / Mem123 or Member ID / Mem123)");
            }
            default -> throw new IllegalArgumentException("Unsupported account type: " + accountType);
        };
    }
}
