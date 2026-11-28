# Gautam Buddha Central Library — Management System (Java + JavaFX)

A simple, beginner-friendly **Library Management System** built with **Java 25** and **JavaFX 25**, structured around core **Object-Oriented Programming (OOP)** principles and role-based access (`Admin`, `Librarian`, and `Member`).

## Login Accounts (Demo)

| Role | Account Type | Username / ID | Password | Permissions |
|---|---|---|---|---|
| **Admin** | `Admin` | `admin` | `Admin123` | Full access: add/edit/delete books & magazines, register/remove members, issue/renew/return items, reset sample data |
| **Librarian** | `Librarian` | `librarian` | `Lib123` | Staff access: add/edit/delete books & magazines, register/remove members, issue/renew/return items |
| **Member** | `Member` | `member` (or any Member ID e.g. `S101`, `F101`) | `Mem123` | Member access: browse/search catalog, borrow available items, view & renew/return own borrowed items |

## OOP Concepts Demonstrated

| OOP Concept | Where It Is Used |
|---|---|
| **Classes & Objects** | `Admin`, `Librarian`, `Book`, `Magazine`, `StudentMember`, `FacultyMember`, `IssueRecord`, `Library`, `AuthService` |
| **Encapsulation** | `private` fields with validated getters, setters, and business methods (`issueCopy()`, `returnCopy()`, `extendDueDate()`) |
| **Abstraction** | `abstract class LibraryItem`, `abstract class Person`, `abstract class Member`, and `interface Searchable` |
| **Inheritance** | `Book` and `Magazine` extend `LibraryItem`; `Admin`, `Librarian`, and `Member` extend `Person`; `StudentMember` & `FacultyMember` extend `Member` |
| **Polymorphism** | Role permissions (`canManageCatalog()`, `canManageMembers()`, `canResetSystem()`) and borrowing rules (`getBorrowLimit()`, `getMaxBorrowDays()`, `getFinePerDay()`) dispatched at runtime |
| **Composition** | `Library` manages collections of `LibraryItem`, `Member`, and `IssueRecord` objects and persists them to `data/` |

## How to Run

Double-click `run.bat` or run from terminal:

```bat
run.bat
```

Or compile only:

```bat
build.bat
```
