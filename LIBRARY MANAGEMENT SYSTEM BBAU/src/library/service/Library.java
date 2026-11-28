package library.service;

import library.model.*;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Core service class managing the library catalog, members, and issue/return records.
 * Demonstrates Composition (Library "has-a" list of items, members, and records)
 * and Runtime Polymorphism (handling Books/Magazines as LibraryItem, Students/Faculty as Member).
 */
public class Library {
    private static final String DATA_DIR = "data";
    private static final Path ITEMS_FILE = Paths.get(DATA_DIR, "items.txt");
    private static final Path MEMBERS_FILE = Paths.get(DATA_DIR, "members.txt");
    private static final Path RECORDS_FILE = Paths.get(DATA_DIR, "records.txt");

    private final List<LibraryItem> items = new ArrayList<>();
    private final List<Member> members = new ArrayList<>();
    private final List<IssueRecord> records = new ArrayList<>();

    public Library() {
        loadData();
    }

    // -------------------- Catalog Operations --------------------

    public void addItem(LibraryItem item) {
        if (findItemById(item.getId()).isPresent()) {
            throw new IllegalArgumentException("An item with ID '" + item.getId() + "' already exists.");
        }
        items.add(item);
        saveData();
    }

    public void updateItem(String id, String title, String creator, int totalCopies, String extra1, String extra2) {
        LibraryItem item = findItemById(id)
                .orElseThrow(() -> new IllegalArgumentException("Item not found: " + id));
        item.setTitle(title);
        item.setCreator(creator);
        item.setTotalCopies(totalCopies);
        if (item instanceof Book b) {
            b.setIsbn(extra1);
            b.setGenre(extra2);
        } else if (item instanceof Magazine m) {
            m.setIssueNumber(extra1);
            m.setFrequency(extra2);
        }
        saveData();
    }

    public void removeItem(String itemId) {
        boolean hasActiveIssue = records.stream()
                .anyMatch(r -> !r.isReturned() && r.getItemId().equalsIgnoreCase(itemId));
        if (hasActiveIssue) {
            throw new IllegalStateException("Cannot delete item '" + itemId + "' because copies are currently issued.");
        }
        items.removeIf(item -> item.getId().equalsIgnoreCase(itemId));
        saveData();
    }

    public Optional<LibraryItem> findItemById(String id) {
        return items.stream().filter(i -> i.getId().equalsIgnoreCase(id)).findFirst();
    }

    public List<LibraryItem> searchItems(String keyword, String typeFilter) {
        return searchItems(keyword, typeFilter, false);
    }

    public List<LibraryItem> searchItems(String keyword, String typeFilter, boolean availableOnly) {
        return items.stream()
                .filter(item -> typeFilter == null || typeFilter.equals("All")
                        || item.getItemType().equalsIgnoreCase(typeFilter))
                .filter(item -> !availableOnly || item.isAvailable())
                .filter(item -> item.matches(keyword))
                .collect(Collectors.toList());
    }

    public List<LibraryItem> getAvailableItems() {
        return items.stream().filter(LibraryItem::isAvailable).collect(Collectors.toList());
    }

    // -------------------- Member Operations --------------------

    public void addMember(Member member) {
        if (findMemberById(member.getId()).isPresent()) {
            throw new IllegalArgumentException("A member with ID '" + member.getId() + "' already exists.");
        }
        members.add(member);
        saveData();
    }

    public void removeMember(String memberId) {
        if (getActiveBorrowCount(memberId) > 0) {
            throw new IllegalStateException("Cannot remove member '" + memberId + "' with unreturned items.");
        }
        members.removeIf(m -> m.getId().equalsIgnoreCase(memberId));
        saveData();
    }

    public Optional<Member> findMemberById(String id) {
        return members.stream().filter(m -> m.getId().equalsIgnoreCase(id)).findFirst();
    }

    public List<Member> searchMembers(String keyword) {
        return members.stream()
                .filter(member -> member.matches(keyword))
                .collect(Collectors.toList());
    }

    public int getActiveBorrowCount(String memberId) {
        return (int) records.stream()
                .filter(r -> !r.isReturned() && r.getMemberId().equalsIgnoreCase(memberId))
                .count();
    }

    // -------------------- Issue & Return Operations --------------------

    public IssueRecord issueItem(String itemId, String memberId) {
        LibraryItem item = findItemById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Item not found: " + itemId));
        Member member = findMemberById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found: " + memberId));

        if (!item.isAvailable()) {
            throw new IllegalStateException("No available copies of '" + item.getTitle() + "'.");
        }

        int currentBorrowed = getActiveBorrowCount(member.getId());
        if (currentBorrowed >= member.getBorrowLimit()) {
            throw new IllegalStateException(member.getName() + " (" + member.getRole() + ") has reached the borrow limit of "
                    + member.getBorrowLimit() + " items.");
        }

        boolean alreadyBorrowedSameItem = records.stream()
                .anyMatch(r -> !r.isReturned()
                        && r.getItemId().equalsIgnoreCase(item.getId())
                        && r.getMemberId().equalsIgnoreCase(member.getId()));
        if (alreadyBorrowedSameItem) {
            throw new IllegalStateException(member.getName() + " already has an active copy of '" + item.getTitle() + "'.");
        }

        if (!item.issueCopy()) {
            throw new IllegalStateException("Failed to issue copy.");
        }

        LocalDate today = LocalDate.now();
        // Polymorphism: getMaxBorrowDays() depends on StudentMember (14) vs FacultyMember (30)
        LocalDate dueDate = today.plusDays(member.getMaxBorrowDays());
        IssueRecord record = new IssueRecord(
                generateNextRecordId(),
                item.getId(),
                item.getTitle(),
                member.getId(),
                member.getName(),
                today,
                dueDate
        );
        records.add(0, record);
        saveData();
        return record;
    }

    public IssueRecord returnItem(String recordId) {
        IssueRecord record = records.stream()
                .filter(r -> r.getRecordId().equalsIgnoreCase(recordId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Record not found: " + recordId));

        if (record.isReturned()) {
            throw new IllegalStateException("This item has already been returned.");
        }

        findItemById(record.getItemId()).ifPresent(LibraryItem::returnCopy);

        double finePerDay = findMemberById(record.getMemberId())
                .map(Member::getFinePerDay) // Polymorphism: Student Rs.5/day, Faculty Rs.2/day
                .orElse(5.0);

        record.markReturned(LocalDate.now(), finePerDay);
        saveData();
        return record;
    }

    public IssueRecord renewItem(String recordId, int extraDays) {
        IssueRecord record = records.stream()
                .filter(r -> r.getRecordId().equalsIgnoreCase(recordId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Record not found: " + recordId));
        if (record.isReturned()) {
            throw new IllegalStateException("Cannot renew an already returned item.");
        }
        if (record.isOverdue()) {
            throw new IllegalStateException("Overdue items must be returned before renewing.");
        }
        record.extendDueDate(extraDays);
        saveData();
        return record;
    }

    public List<IssueRecord> getRecords(String statusFilter) {
        if (statusFilter == null || statusFilter.equals("All")) {
            return new ArrayList<>(records);
        }
        return records.stream()
                .filter(r -> r.getStatus().equalsIgnoreCase(statusFilter))
                .collect(Collectors.toList());
    }

    public List<IssueRecord> getRecordsForMember(String memberId, String statusFilter) {
        return records.stream()
                .filter(r -> r.getMemberId().equalsIgnoreCase(memberId))
                .filter(r -> statusFilter == null || statusFilter.equals("All")
                        || r.getStatus().equalsIgnoreCase(statusFilter))
                .collect(Collectors.toList());
    }

    // -------------------- ID Generators --------------------

    public String generateNextItemId(String type) {
        String prefix = "Magazine".equalsIgnoreCase(type) ? "M" : "B";
        int num = 101;
        while (findItemById(prefix + num).isPresent()) {
            num++;
        }
        return prefix + num;
    }

    public String generateNextMemberId(String role) {
        String prefix = "Faculty".equalsIgnoreCase(role) ? "F" : "S";
        int num = 101;
        while (findMemberById(prefix + num).isPresent()) {
            num++;
        }
        return prefix + num;
    }

    public String generateNextRecordId() {
        int num = 1001;
        while (true) {
            String candidate = "R" + num;
            boolean exists = records.stream().anyMatch(r -> r.getRecordId().equalsIgnoreCase(candidate));
            if (!exists) {
                return candidate;
            }
            num++;
        }
    }

    // -------------------- Dashboard Statistics --------------------

    public int getTotalTitles() {
        return items.size();
    }

    public int getTotalCopies() {
        return items.stream().mapToInt(LibraryItem::getTotalCopies).sum();
    }

    public int getAvailableCopies() {
        return items.stream().mapToInt(LibraryItem::getAvailableCopies).sum();
    }

    public int getTotalMembers() {
        return members.size();
    }

    public int getActiveIssuedCount() {
        return (int) records.stream().filter(r -> !r.isReturned()).count();
    }

    public int getOverdueCount() {
        return (int) records.stream().filter(r -> !r.isReturned() && r.isOverdue()).count();
    }

    public int getOverdueCountForMember(String memberId) {
        return (int) records.stream()
                .filter(r -> r.getMemberId().equalsIgnoreCase(memberId) && !r.isReturned() && r.isOverdue())
                .count();
    }

    public double getTotalFinesCollected() {
        return records.stream().mapToDouble(IssueRecord::getFineAmount).sum();
    }

    // -------------------- Persistence & Sample Data --------------------

    public void resetSampleData() {
        items.clear();
        members.clear();
        records.clear();
        seedSampleData();
        saveData();
    }

    private void seedSampleData() {
        items.add(new Book("B101", "Object-Oriented Programming in Java", "Herbert Schildt", 5, "978-0071808552", "Computer Science"));
        items.add(new Book("B102", "Clean Code", "Robert C. Martin", 3, "978-0132350884", "Software Engineering"));
        items.add(new Book("B103", "Effective Java", "Joshua Bloch", 4, "978-0134685991", "Programming"));
        items.add(new Book("B104", "Data Structures and Algorithms", "Narasimha Karumanchi", 4, "978-8193245279", "Computer Science"));
        items.add(new Magazine("M101", "IEEE Spectrum", "IEEE", 3, "Vol. 63 No. 10", "Monthly"));
        items.add(new Magazine("M102", "Science Reporter", "CSIR-NIScPR", 2, "Nov 2026", "Monthly"));

        members.add(new StudentMember("S101", "Aarav Sharma", "aarav@bbau.ac.in", "Computer Science", "B.Tech CSE"));
        members.add(new StudentMember("S102", "Priya Verma", "priya@bbau.ac.in", "Information Technology", "MCA"));
        members.add(new FacultyMember("F101", "Dr. Rajesh Kumar", "rajesh.k@bbau.ac.in", "Computer Science", "Associate Professor"));

        // Seed two realistic records: one active, one overdue (so users can test returning with fine)
        IssueRecord active = new IssueRecord("R1001", "B101", "Object-Oriented Programming in Java",
                "S101", "Aarav Sharma", LocalDate.now().minusDays(3), LocalDate.now().plusDays(11));
        findItemById("B101").ifPresent(LibraryItem::issueCopy);

        IssueRecord overdue = new IssueRecord("R1002", "B102", "Clean Code",
                "S102", "Priya Verma", LocalDate.now().minusDays(18), LocalDate.now().minusDays(4));
        findItemById("B102").ifPresent(LibraryItem::issueCopy);

        records.add(active);
        records.add(overdue);
    }

    private void loadData() {
        if (!Files.exists(ITEMS_FILE) && !Files.exists(MEMBERS_FILE) && !Files.exists(RECORDS_FILE)) {
            seedSampleData();
            saveData();
            return;
        }

        items.clear();
        members.clear();
        records.clear();

        if (Files.exists(ITEMS_FILE)) {
            try (BufferedReader reader = Files.newBufferedReader(ITEMS_FILE, StandardCharsets.UTF_8)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.isBlank()) continue;
                    String[] parts = line.split("\\|", -1);
                    if (parts.length < 8) continue;
                    String type = parts[0];
                    String id = parts[1];
                    String title = parts[2];
                    String creator = parts[3];
                    int total = Integer.parseInt(parts[4]);
                    int avail = Integer.parseInt(parts[5]);
                    String extra1 = parts[6];
                    String extra2 = parts[7];

                    LibraryItem item = "Magazine".equalsIgnoreCase(type)
                            ? new Magazine(id, title, creator, total, extra1, extra2)
                            : new Book(id, title, creator, total, extra1, extra2);
                    item.setAvailableCopies(Math.min(avail, total));
                    items.add(item);
                }
            } catch (Exception e) {
                System.err.println("Error loading items: " + e.getMessage());
            }
        }

        if (Files.exists(MEMBERS_FILE)) {
            try (BufferedReader reader = Files.newBufferedReader(MEMBERS_FILE, StandardCharsets.UTF_8)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.isBlank()) continue;
                    String[] parts = line.split("\\|", -1);
                    if (parts.length < 6) continue;
                    String role = parts[0];
                    String id = parts[1];
                    String name = parts[2];
                    String email = parts[3];
                    String dept = parts[4];
                    String detail = parts[5];

                    Member member = "Faculty".equalsIgnoreCase(role)
                            ? new FacultyMember(id, name, email, dept, detail)
                            : new StudentMember(id, name, email, dept, detail);
                    members.add(member);
                }
            } catch (Exception e) {
                System.err.println("Error loading members: " + e.getMessage());
            }
        }

        if (Files.exists(RECORDS_FILE)) {
            try (BufferedReader reader = Files.newBufferedReader(RECORDS_FILE, StandardCharsets.UTF_8)) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.isBlank()) continue;
                    String[] parts = line.split("\\|", -1);
                    if (parts.length < 9) continue;
                    String recId = parts[0];
                    String itemId = parts[1];
                    String itemTitle = parts[2];
                    String memId = parts[3];
                    String memName = parts[4];
                    LocalDate issueDate = LocalDate.parse(parts[5]);
                    LocalDate dueDate = LocalDate.parse(parts[6]);
                    String returnDateStr = parts[7];
                    double fine = Double.parseDouble(parts[8]);

                    IssueRecord record = new IssueRecord(recId, itemId, itemTitle, memId, memName, issueDate, dueDate);
                    if (!returnDateStr.isBlank()) {
                        record.restoreReturnState(LocalDate.parse(returnDateStr), fine);
                    }
                    records.add(record);
                }
            } catch (Exception e) {
                System.err.println("Error loading records: " + e.getMessage());
            }
        }
    }

    public void saveData() {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));

            try (BufferedWriter writer = Files.newBufferedWriter(ITEMS_FILE, StandardCharsets.UTF_8)) {
                for (LibraryItem item : items) {
                    String extra1 = "";
                    String extra2 = "";
                    if (item instanceof Book b) {
                        extra1 = b.getIsbn();
                        extra2 = b.getGenre();
                    } else if (item instanceof Magazine m) {
                        extra1 = m.getIssueNumber();
                        extra2 = m.getFrequency();
                    }
                    writer.write(String.join("|",
                            clean(item.getItemType()),
                            clean(item.getId()),
                            clean(item.getTitle()),
                            clean(item.getCreator()),
                            String.valueOf(item.getTotalCopies()),
                            String.valueOf(item.getAvailableCopies()),
                            clean(extra1),
                            clean(extra2)));
                    writer.newLine();
                }
            }

            try (BufferedWriter writer = Files.newBufferedWriter(MEMBERS_FILE, StandardCharsets.UTF_8)) {
                for (Member m : members) {
                    writer.write(String.join("|",
                            clean(m.getRole()),
                            clean(m.getId()),
                            clean(m.getName()),
                            clean(m.getEmail()),
                            clean(m.getDepartment()),
                            clean(m.getExtraDetail())));
                    writer.newLine();
                }
            }

            try (BufferedWriter writer = Files.newBufferedWriter(RECORDS_FILE, StandardCharsets.UTF_8)) {
                for (IssueRecord r : records) {
                    writer.write(String.join("|",
                            clean(r.getRecordId()),
                            clean(r.getItemId()),
                            clean(r.getItemTitle()),
                            clean(r.getMemberId()),
                            clean(r.getMemberName()),
                            r.getIssueDate().toString(),
                            r.getDueDate().toString(),
                            r.getReturnDate() == null ? "" : r.getReturnDate().toString(),
                            String.valueOf(r.getFineAmount())));
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving data: " + e.getMessage());
        }
    }

    private String clean(String value) {
        return value == null ? "" : value.replace("|", "/").replace("\n", " ").replace("\r", " ").trim();
    }
}
