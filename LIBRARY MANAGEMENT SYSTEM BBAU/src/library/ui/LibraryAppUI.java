package library.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import library.model.*;
import library.service.Library;

import java.net.URL;
import java.util.List;
import java.util.Optional;

/**
 * Role-based JavaFX Home Screen for the Library Management System.
 * Uses the Gautam Buddha Central Library picture as the home screen background image.
 * - Admin & Librarian: Add, Edit, Delete books/magazines, manage members, issue/renew/return items.
 * - Member: Browse/search catalog, borrow available books, view & renew/return own borrowed items.
 */
public class LibraryAppUI {
    private final Library library;
    private final Person currentUser;
    private final Runnable onLogout;

    // Dashboard stat labels
    private final Label stat1Label = new Label();
    private final Label stat1Value = new Label("0");
    private final Label stat2Label = new Label();
    private final Label stat2Value = new Label("0");
    private final Label stat3Label = new Label();
    private final Label stat3Value = new Label("0");
    private final Label stat4Label = new Label();
    private final Label stat4Value = new Label("0");

    // Dashboard tab controls
    private final TabPane tabPane = new TabPane();
    private final ListView<String> recentActivityList = new ListView<>();

    // Catalog tab controls
    private final TableView<LibraryItem> itemTable = new TableView<>();
    private final TextField itemSearchField = new TextField();
    private final ComboBox<String> itemTypeFilter = new ComboBox<>();
    private final CheckBox availableOnlyCheck = new CheckBox("Available Only");

    // Members tab controls
    private final TableView<Member> memberTable = new TableView<>();
    private final TextField memberSearchField = new TextField();

    // Issue & Return tab controls
    private final TableView<IssueRecord> recordTable = new TableView<>();
    private final ComboBox<Member> issueMemberBox = new ComboBox<>();
    private final ComboBox<LibraryItem> issueItemBox = new ComboBox<>();
    private final ComboBox<String> recordStatusFilter = new ComboBox<>();
    private final Label issuePolicyLabel = new Label("Select a member to view borrowing limit and loan duration.");

    public LibraryAppUI(Library library, Person currentUser, Runnable onLogout) {
        this.library = library;
        this.currentUser = currentUser;
        this.onLogout = onLogout;
    }

    public Parent createRoot() {
        StackPane rootStack = new StackPane();

        // Background image layer (Gautam Buddha Central Library)
        Region bgLayer = new Region();
        URL bgUrl = getClass().getResource("/library/ui/library_bg.jpg");
        if (bgUrl != null) {
            Image bgImage = new Image(bgUrl.toExternalForm());
            BackgroundSize size = new BackgroundSize(100, 100, true, true, false, true);
            bgLayer.setBackground(new Background(new BackgroundImage(
                    bgImage,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundPosition.CENTER,
                    size
            )));
        }

        // Frosted translucent overlay so UI cards and tables remain crystal clear
        Region overlay = new Region();
        overlay.getStyleClass().add("home-overlay");

        BorderPane mainLayout = new BorderPane();
        mainLayout.setTop(buildTopSection());
        mainLayout.setCenter(buildTabs());

        rootStack.getChildren().addAll(bgLayer, overlay, mainLayout);
        refreshAll();
        return rootStack;
    }

    // -------------------- Header & Dashboard Stats --------------------

    private VBox buildTopSection() {
        HBox header = new HBox(10);
        header.getStyleClass().add("header-bar");
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleBox = new VBox(3);
        Label title = new Label("Gautam Buddha Central Library");
        title.getStyleClass().add("header-title");
        Label subtitle = new Label("Signed in as: " + currentUser.getName() + " (" + currentUser.getRole() + ")");
        subtitle.getStyleClass().add("header-subtitle");
        titleBox.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        header.getChildren().addAll(titleBox, spacer);

        if (currentUser.canResetSystem()) {
            Button resetBtn = new Button("Reset Sample Data");
            resetBtn.getStyleClass().add("btn-secondary");
            resetBtn.setOnAction(e -> handleResetSampleData());
            header.getChildren().add(resetBtn);
        }

        Button logoutBtn = new Button("Logout");
        logoutBtn.getStyleClass().add("btn-secondary");
        logoutBtn.setOnAction(e -> onLogout.run());
        header.getChildren().add(logoutBtn);

        HBox statsRow = new HBox(12);
        statsRow.setPadding(new Insets(14, 18, 10, 18));
        statsRow.getChildren().addAll(
                createStatCard(stat1Label, stat1Value, "stat-accent"),
                createStatCard(stat2Label, stat2Value, null),
                createStatCard(stat3Label, stat3Value, null),
                createStatCard(stat4Label, stat4Value, "stat-warning")
        );

        return new VBox(header, statsRow);
    }

    private VBox createStatCard(Label titleLabel, Label valueLabel, String extraClass) {
        VBox card = new VBox(4);
        card.getStyleClass().add("stat-card");
        HBox.setHgrow(card, Priority.ALWAYS);

        titleLabel.getStyleClass().add("stat-label");
        valueLabel.getStyleClass().add("stat-value");
        if (extraClass != null) {
            valueLabel.getStyleClass().add(extraClass);
        }

        card.getChildren().addAll(titleLabel, valueLabel);
        return card;
    }

    // -------------------- Main Tabs (Role-Based) --------------------

    private TabPane buildTabs() {
        tabPane.getTabs().clear();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.setPadding(new Insets(0, 18, 18, 18));

        Tab dashboardTab = new Tab("Dashboard", buildDashboardTab());
        Tab catalogTab = new Tab("Catalog (Books & Magazines)", buildCatalogTab());
        tabPane.getTabs().addAll(dashboardTab, catalogTab);

        if (currentUser.canManageMembers()) {
            Tab membersTab = new Tab("Members (Students & Faculty)", buildMembersTab());
            tabPane.getTabs().add(membersTab);
        }

        String issueTabTitle = currentUser.canManageCatalog() ? "Issue & Return" : "My Borrowed Items";
        Tab issueTab = new Tab(issueTabTitle, buildIssueReturnTab());
        tabPane.getTabs().add(issueTab);

        return tabPane;
    }

    // -------------------- Tab 0: Dashboard --------------------

    private VBox buildDashboardTab() {
        VBox dashboard = new VBox(12);
        dashboard.setPadding(new Insets(12, 0, 0, 0));

        // Hero Banner displaying the Gautam Buddha Central Library image directly in the Dashboard
        StackPane heroBanner = new StackPane();
        heroBanner.getStyleClass().add("dashboard-hero");
        heroBanner.setMinHeight(240);
        heroBanner.setPrefHeight(270);
        VBox.setVgrow(heroBanner, Priority.ALWAYS);

        URL bgUrl = getClass().getResource("/library/ui/library_bg.jpg");
        if (bgUrl != null) {
            Image bgImage = new Image(bgUrl.toExternalForm());
            BackgroundSize size = new BackgroundSize(100, 100, true, true, false, true);
            heroBanner.setBackground(new Background(new BackgroundImage(
                    bgImage,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundPosition.CENTER,
                    size
            )));
        }

        // Bottom cards: Quick Actions + Recent Activity
        HBox bottomRow = new HBox(12);
        bottomRow.setPrefHeight(210);

        VBox quickActionsCard = new VBox(10);
        quickActionsCard.getStyleClass().add("card-panel");
        quickActionsCard.setPrefWidth(360);

        Label qaTitle = new Label("Quick Actions (" + currentUser.getRole() + ")");
        qaTitle.getStyleClass().add("section-title");

        Button goCatalogBtn = new Button(currentUser.canManageCatalog() ? "Manage Books & Magazines" : "Browse & Borrow Books");
        goCatalogBtn.getStyleClass().add("btn-primary");
        goCatalogBtn.setMaxWidth(Double.MAX_VALUE);
        goCatalogBtn.setOnAction(e -> tabPane.getSelectionModel().select(1));

        quickActionsCard.getChildren().addAll(qaTitle, goCatalogBtn);

        if (currentUser.canManageMembers()) {
            Button goMembersBtn = new Button("Manage Members (Students & Faculty)");
            goMembersBtn.getStyleClass().add("btn-neutral");
            goMembersBtn.setMaxWidth(Double.MAX_VALUE);
            goMembersBtn.setOnAction(e -> tabPane.getSelectionModel().select(2));

            Button goIssueBtn = new Button("Issue, Renew & Return Items");
            goIssueBtn.getStyleClass().add("btn-success");
            goIssueBtn.setMaxWidth(Double.MAX_VALUE);
            goIssueBtn.setOnAction(e -> tabPane.getSelectionModel().select(3));

            quickActionsCard.getChildren().addAll(goMembersBtn, goIssueBtn);
        } else {
            Button goMyBooksBtn = new Button("View My Borrowed Items & Fines");
            goMyBooksBtn.getStyleClass().add("btn-success");
            goMyBooksBtn.setMaxWidth(Double.MAX_VALUE);
            goMyBooksBtn.setOnAction(e -> tabPane.getSelectionModel().select(2));
            quickActionsCard.getChildren().add(goMyBooksBtn);
        }

        VBox recentCard = new VBox(8);
        recentCard.getStyleClass().add("card-panel");
        HBox.setHgrow(recentCard, Priority.ALWAYS);

        Label recentTitle = new Label(currentUser.canManageCatalog() ? "Recent Library Activity" : "My Recent Activity");
        recentTitle.getStyleClass().add("section-title");
        VBox.setVgrow(recentActivityList, Priority.ALWAYS);
        recentCard.getChildren().addAll(recentTitle, recentActivityList);

        bottomRow.getChildren().addAll(quickActionsCard, recentCard);
        dashboard.getChildren().addAll(heroBanner, bottomRow);
        return dashboard;
    }

    // -------------------- Tab 1: Catalog --------------------

    private BorderPane buildCatalogTab() {
        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(12, 0, 0, 0));

        VBox leftBox = new VBox(10);
        leftBox.getStyleClass().add("card-panel");

        HBox searchBar = new HBox(10);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        itemSearchField.setPromptText("Search by ID, title, author, ISBN, genre...");
        HBox.setHgrow(itemSearchField, Priority.ALWAYS);
        itemSearchField.textProperty().addListener((obs, oldV, newV) -> refreshItemTable());

        itemTypeFilter.setItems(FXCollections.observableArrayList("All", "Book", "Magazine"));
        itemTypeFilter.setValue("All");
        itemTypeFilter.setOnAction(e -> refreshItemTable());

        availableOnlyCheck.setOnAction(e -> refreshItemTable());

        searchBar.getChildren().addAll(new Label("Search:"), itemSearchField, itemTypeFilter, availableOnlyCheck);

        if (currentUser.canManageCatalog()) {
            Button deleteBtn = new Button("Delete Selected");
            deleteBtn.getStyleClass().add("btn-danger");
            deleteBtn.setOnAction(e -> handleDeleteItem());
            searchBar.getChildren().add(deleteBtn);
        } else if (currentUser instanceof Member) {
            Button borrowBtn = new Button("Borrow Selected");
            borrowBtn.getStyleClass().add("btn-success");
            borrowBtn.setOnAction(e -> handleMemberBorrowSelected());
            searchBar.getChildren().add(borrowBtn);
        }

        setupItemTable();
        VBox.setVgrow(itemTable, Priority.ALWAYS);
        leftBox.getChildren().addAll(searchBar, itemTable);

        pane.setCenter(leftBox);

        if (currentUser.canManageCatalog()) {
            BorderPane.setMargin(leftBox, new Insets(0, 12, 0, 0));
            VBox formBox = buildManageItemForm();
            formBox.setPrefWidth(310);
            pane.setRight(formBox);
        }

        return pane;
    }

    private void setupItemTable() {
        itemTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        itemTable.setPlaceholder(new Label("No matching library items found."));

        TableColumn<LibraryItem, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));
        idCol.setMaxWidth(80);

        TableColumn<LibraryItem, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getItemType()));
        typeCol.setMaxWidth(95);

        TableColumn<LibraryItem, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitle()));

        TableColumn<LibraryItem, String> creatorCol = new TableColumn<>("Author / Publisher");
        creatorCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCreator()));

        TableColumn<LibraryItem, String> infoCol = new TableColumn<>("Details");
        infoCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getExtraInfo()));

        TableColumn<LibraryItem, String> availCol = new TableColumn<>("Available");
        availCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAvailabilityText()));
        availCol.setMaxWidth(95);

        itemTable.getColumns().setAll(List.of(idCol, typeCol, titleCol, creatorCol, infoCol, availCol));
    }

    private VBox buildManageItemForm() {
        VBox form = new VBox(7);
        form.getStyleClass().add("card-panel");

        Label heading = new Label("Add / Edit Book & Magazine");
        heading.getStyleClass().add("section-title");

        ComboBox<String> typeBox = new ComboBox<>(FXCollections.observableArrayList("Book", "Magazine"));
        typeBox.setValue("Book");
        typeBox.setMaxWidth(Double.MAX_VALUE);

        TextField idField = new TextField(library.generateNextItemId("Book"));
        TextField titleField = new TextField();
        titleField.setPromptText("Enter title");

        Label creatorLabel = createFieldLabel("Author");
        TextField creatorField = new TextField();
        creatorField.setPromptText("Enter author name");

        Spinner<Integer> copiesSpinner = new Spinner<>(1, 500, 1);
        copiesSpinner.setEditable(true);
        copiesSpinner.setMaxWidth(Double.MAX_VALUE);

        Label extra1Label = createFieldLabel("ISBN");
        TextField extra1Field = new TextField();
        extra1Field.setPromptText("e.g. 978-0134685991");

        Label extra2Label = createFieldLabel("Genre");
        TextField extra2Field = new TextField();
        extra2Field.setPromptText("e.g. Computer Science");

        Runnable syncLabels = () -> {
            boolean isMag = "Magazine".equals(typeBox.getValue());
            creatorLabel.setText(isMag ? "Publisher" : "Author");
            creatorField.setPromptText(isMag ? "Enter publisher name" : "Enter author name");
            extra1Label.setText(isMag ? "Issue Number" : "ISBN");
            extra1Field.setPromptText(isMag ? "e.g. Vol. 12 No. 4" : "e.g. 978-0134685991");
            extra2Label.setText(isMag ? "Frequency" : "Genre");
            extra2Field.setPromptText(isMag ? "e.g. Monthly / Weekly" : "e.g. Computer Science");
        };

        // Track whether we are adding a new item or editing an existing one
        final boolean[] editingMode = {false};

        Button saveBtn = new Button("Add to Catalog");
        saveBtn.getStyleClass().add("btn-primary");
        saveBtn.setMaxWidth(Double.MAX_VALUE);

        Button editSelectedBtn = new Button("Edit Selected");
        editSelectedBtn.getStyleClass().add("btn-neutral");
        editSelectedBtn.setMaxWidth(Double.MAX_VALUE);

        Button clearBtn = new Button("Clear / New");
        clearBtn.getStyleClass().add("btn-neutral");
        clearBtn.setMaxWidth(Double.MAX_VALUE);

        Runnable resetForm = () -> {
            editingMode[0] = false;
            typeBox.setDisable(false);
            idField.setDisable(false);
            idField.setText(library.generateNextItemId(typeBox.getValue()));
            titleField.clear();
            creatorField.clear();
            extra1Field.clear();
            extra2Field.clear();
            copiesSpinner.getValueFactory().setValue(1);
            saveBtn.setText("Add to Catalog");
        };

        typeBox.setOnAction(e -> {
            if (!editingMode[0]) {
                idField.setText(library.generateNextItemId(typeBox.getValue()));
            }
            syncLabels.run();
        });

        editSelectedBtn.setOnAction(e -> {
            LibraryItem selected = itemTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert(Alert.AlertType.WARNING, "No Selection", "Please select an item from the table to edit.");
                return;
            }
            editingMode[0] = true;
            typeBox.setValue(selected.getItemType());
            typeBox.setDisable(true);
            syncLabels.run();

            idField.setText(selected.getId());
            idField.setDisable(true);
            titleField.setText(selected.getTitle());
            creatorField.setText(selected.getCreator());
            copiesSpinner.getValueFactory().setValue(selected.getTotalCopies());

            if (selected instanceof Book b) {
                extra1Field.setText(b.getIsbn());
                extra2Field.setText(b.getGenre());
            } else if (selected instanceof Magazine m) {
                extra1Field.setText(m.getIssueNumber());
                extra2Field.setText(m.getFrequency());
            }
            saveBtn.setText("Save Changes");
        });

        clearBtn.setOnAction(e -> resetForm.run());

        saveBtn.setOnAction(e -> {
            try {
                String type = typeBox.getValue();
                String id = idField.getText().isBlank() ? library.generateNextItemId(type) : idField.getText();
                String title = titleField.getText();
                String creator = creatorField.getText();
                int copies = copiesSpinner.getValue();
                String extra1 = extra1Field.getText();
                String extra2 = extra2Field.getText();

                if (editingMode[0]) {
                    library.updateItem(id, title, creator, copies, extra1, extra2);
                    refreshAll();
                    resetForm.run();
                    showAlert(Alert.AlertType.INFORMATION, "Item Updated", "Updated item '" + title + "' successfully.");
                } else {
                    LibraryItem item = "Magazine".equals(type)
                            ? new Magazine(id, title, creator, copies, extra1, extra2)
                            : new Book(id, title, creator, copies, extra1, extra2);
                    library.addItem(item);
                    refreshAll();
                    resetForm.run();
                    showAlert(Alert.AlertType.INFORMATION, "Item Added", item.getItemType() + " '" + item.getTitle() + "' added successfully.");
                }
            } catch (Exception ex) {
                showAlert(Alert.AlertType.ERROR, "Invalid Input", ex.getMessage());
            }
        });

        HBox secondaryActions = new HBox(8, editSelectedBtn, clearBtn);
        HBox.setHgrow(editSelectedBtn, Priority.ALWAYS);
        HBox.setHgrow(clearBtn, Priority.ALWAYS);

        form.getChildren().addAll(
                heading,
                createFieldLabel("Item Type"), typeBox,
                createFieldLabel("Item ID"), idField,
                createFieldLabel("Title"), titleField,
                creatorLabel, creatorField,
                createFieldLabel("Total Copies"), copiesSpinner,
                extra1Label, extra1Field,
                extra2Label, extra2Field,
                saveBtn,
                secondaryActions
        );
        return form;
    }

    private void handleDeleteItem() {
        LibraryItem selected = itemTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a book or magazine from the table to delete.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete '" + selected.getTitle() + "' (" + selected.getId() + ") from the library catalog?",
                ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText(null);
        Optional<ButtonType> choice = confirm.showAndWait();
        if (choice.isPresent() && choice.get() == ButtonType.YES) {
            try {
                library.removeItem(selected.getId());
                refreshAll();
            } catch (Exception ex) {
                showAlert(Alert.AlertType.ERROR, "Cannot Delete", ex.getMessage());
            }
        }
    }

    private void handleMemberBorrowSelected() {
        if (!(currentUser instanceof Member member)) {
            return;
        }
        LibraryItem selected = itemTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select an available book or magazine to borrow.");
            return;
        }
        try {
            IssueRecord record = library.issueItem(selected.getId(), member.getId());
            refreshAll();
            showAlert(Alert.AlertType.INFORMATION, "Borrowed Successfully",
                    "You borrowed '" + record.getItemTitle() + "'.\nDue Date: " + record.getDueDate());
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Cannot Borrow Item", ex.getMessage());
        }
    }

    // -------------------- Tab 2: Members (Admin & Librarian) --------------------

    private BorderPane buildMembersTab() {
        BorderPane pane = new BorderPane();
        pane.setPadding(new Insets(12, 0, 0, 0));

        VBox leftBox = new VBox(10);
        leftBox.getStyleClass().add("card-panel");
        BorderPane.setMargin(leftBox, new Insets(0, 12, 0, 0));

        HBox searchBar = new HBox(10);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        memberSearchField.setPromptText("Search by ID, name, role, department...");
        HBox.setHgrow(memberSearchField, Priority.ALWAYS);
        memberSearchField.textProperty().addListener((obs, oldV, newV) -> refreshMemberTable());

        Button removeBtn = new Button("Remove Selected");
        removeBtn.getStyleClass().add("btn-danger");
        removeBtn.setOnAction(e -> handleRemoveMember());

        searchBar.getChildren().addAll(new Label("Search:"), memberSearchField, removeBtn);

        setupMemberTable();
        VBox.setVgrow(memberTable, Priority.ALWAYS);
        leftBox.getChildren().addAll(searchBar, memberTable);

        VBox formBox = buildAddMemberForm();
        formBox.setPrefWidth(300);

        pane.setCenter(leftBox);
        pane.setRight(formBox);
        return pane;
    }

    private void setupMemberTable() {
        memberTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        memberTable.setPlaceholder(new Label("No matching members found."));

        TableColumn<Member, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));
        idCol.setMaxWidth(80);

        TableColumn<Member, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRole()));
        roleCol.setMaxWidth(90);

        TableColumn<Member, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));

        TableColumn<Member, String> deptCol = new TableColumn<>("Department");
        deptCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDepartment()));

        TableColumn<Member, String> detailCol = new TableColumn<>("Course / Designation");
        detailCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getExtraDetail()));

        TableColumn<Member, String> borrowedCol = new TableColumn<>("Borrowed");
        borrowedCol.setCellValueFactory(c -> {
            Member m = c.getValue();
            int active = library.getActiveBorrowCount(m.getId());
            return new SimpleStringProperty(active + " / " + m.getBorrowLimit());
        });
        borrowedCol.setMaxWidth(95);

        TableColumn<Member, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));

        memberTable.getColumns().setAll(List.of(idCol, roleCol, nameCol, deptCol, detailCol, borrowedCol, emailCol));
    }

    private VBox buildAddMemberForm() {
        VBox form = new VBox(8);
        form.getStyleClass().add("card-panel");

        Label heading = new Label("Register Member");
        heading.getStyleClass().add("section-title");

        ComboBox<String> roleBox = new ComboBox<>(FXCollections.observableArrayList("Student", "Faculty"));
        roleBox.setValue("Student");
        roleBox.setMaxWidth(Double.MAX_VALUE);

        Label policyHint = new Label("Student Policy: Max 3 items • 14 days • Rs. 5/day fine\nLogin Password: Mem123 (or Member ID)");
        policyHint.getStyleClass().add("policy-hint");
        policyHint.setWrapText(true);

        TextField idField = new TextField(library.generateNextMemberId("Student"));
        TextField nameField = new TextField();
        nameField.setPromptText("Full name");

        TextField emailField = new TextField();
        emailField.setPromptText("e.g. name@bbau.ac.in");

        TextField deptField = new TextField();
        deptField.setPromptText("e.g. Computer Science");

        Label detailLabel = createFieldLabel("Course");
        TextField detailField = new TextField();
        detailField.setPromptText("e.g. B.Tech CSE / MCA");

        roleBox.setOnAction(e -> {
            boolean isFaculty = "Faculty".equals(roleBox.getValue());
            idField.setText(library.generateNextMemberId(roleBox.getValue()));
            detailLabel.setText(isFaculty ? "Designation" : "Course");
            detailField.setPromptText(isFaculty ? "e.g. Assistant Professor" : "e.g. B.Tech CSE / MCA");
            policyHint.setText(isFaculty
                    ? "Faculty Policy: Max 6 items • 30 days • Rs. 2/day fine\nLogin Password: Mem123 (or Member ID)"
                    : "Student Policy: Max 3 items • 14 days • Rs. 5/day fine\nLogin Password: Mem123 (or Member ID)");
        });

        Button addBtn = new Button("Register Member");
        addBtn.getStyleClass().add("btn-primary");
        addBtn.setMaxWidth(Double.MAX_VALUE);
        addBtn.setOnAction(e -> {
            try {
                String role = roleBox.getValue();
                String id = idField.getText().isBlank() ? library.generateNextMemberId(role) : idField.getText();
                Member member = "Faculty".equals(role)
                        ? new FacultyMember(id, nameField.getText(), emailField.getText(), deptField.getText(), detailField.getText())
                        : new StudentMember(id, nameField.getText(), emailField.getText(), deptField.getText(), detailField.getText());

                library.addMember(member);
                refreshAll();

                idField.setText(library.generateNextMemberId(role));
                nameField.clear();
                emailField.clear();
                deptField.clear();
                detailField.clear();

                showAlert(Alert.AlertType.INFORMATION, "Member Registered",
                        member.getRole() + " '" + member.getName() + "' registered.\nMember ID: " + member.getId());
            } catch (Exception ex) {
                showAlert(Alert.AlertType.ERROR, "Invalid Input", ex.getMessage());
            }
        });

        form.getChildren().addAll(
                heading,
                createFieldLabel("Member Type"), roleBox,
                policyHint,
                createFieldLabel("Member ID"), idField,
                createFieldLabel("Full Name"), nameField,
                createFieldLabel("Email"), emailField,
                createFieldLabel("Department"), deptField,
                detailLabel, detailField,
                addBtn
        );
        return form;
    }

    private void handleRemoveMember() {
        Member selected = memberTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a member to remove.");
            return;
        }
        try {
            library.removeMember(selected.getId());
            refreshAll();
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Cannot Remove", ex.getMessage());
        }
    }

    // -------------------- Tab 3: Issue & Return / My Borrowed Items --------------------

    private VBox buildIssueReturnTab() {
        VBox container = new VBox(12);
        container.setPadding(new Insets(12, 0, 0, 0));

        if (currentUser.canManageCatalog()) {
            // Admin & Librarian Issue Panel
            VBox issueCard = new VBox(10);
            issueCard.getStyleClass().add("card-panel");

            Label issueTitle = new Label("Issue an Item to a Member");
            issueTitle.getStyleClass().add("section-title");

            HBox controlsRow = new HBox(10);
            controlsRow.setAlignment(Pos.CENTER_LEFT);

            issueMemberBox.setPromptText("Select Member");
            issueMemberBox.setPrefWidth(260);
            issueMemberBox.setOnAction(e -> updateIssuePolicyPreview());

            issueItemBox.setPromptText("Select Available Book / Magazine");
            HBox.setHgrow(issueItemBox, Priority.ALWAYS);
            issueItemBox.setMaxWidth(Double.MAX_VALUE);

            Button issueBtn = new Button("Issue Item");
            issueBtn.getStyleClass().add("btn-success");
            issueBtn.setOnAction(e -> handleIssueItem());

            controlsRow.getChildren().addAll(
                    new Label("Member:"), issueMemberBox,
                    new Label("Item:"), issueItemBox,
                    issueBtn
            );

            issuePolicyLabel.getStyleClass().add("policy-hint");
            issueCard.getChildren().addAll(issueTitle, controlsRow, issuePolicyLabel);
            container.getChildren().add(issueCard);
        } else if (currentUser instanceof Member member) {
            // Member Borrowing Policy Banner
            VBox infoCard = new VBox(6);
            infoCard.getStyleClass().add("card-panel");
            Label title = new Label("My Library Account (" + member.getId() + ")");
            title.getStyleClass().add("section-title");
            Label hint = new Label(String.format(
                    "%s (%s • %s) — Max Borrow Limit: %d items • Loan Duration: %d days • Overdue Fine: Rs. %.0f/day",
                    member.getName(), member.getRole(), member.getDepartment(),
                    member.getBorrowLimit(), member.getMaxBorrowDays(), member.getFinePerDay()
            ));
            hint.getStyleClass().add("policy-hint");
            hint.setWrapText(true);
            infoCard.getChildren().addAll(title, hint);
            container.getChildren().add(infoCard);
        }

        // Records Table Panel
        VBox recordsCard = new VBox(10);
        recordsCard.getStyleClass().add("card-panel");
        VBox.setVgrow(recordsCard, Priority.ALWAYS);

        HBox filterBar = new HBox(10);
        filterBar.setAlignment(Pos.CENTER_LEFT);

        Label recordsTitle = new Label(currentUser.canManageCatalog() ? "Issue & Return Records" : "My Borrowing History");
        recordsTitle.getStyleClass().add("section-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        recordStatusFilter.setItems(FXCollections.observableArrayList("All", "Issued", "Overdue", "Returned"));
        recordStatusFilter.setValue("All");
        recordStatusFilter.setOnAction(e -> refreshRecordTable());

        Button renewBtn = new Button("Renew (+7 Days)");
        renewBtn.getStyleClass().add("btn-warning");
        renewBtn.setOnAction(e -> handleRenewItem());

        Button returnBtn = new Button("Return Selected Item");
        returnBtn.getStyleClass().add("btn-primary");
        returnBtn.setOnAction(e -> handleReturnItem());

        filterBar.getChildren().addAll(recordsTitle, spacer, new Label("Status:"), recordStatusFilter, renewBtn, returnBtn);

        setupRecordTable();
        VBox.setVgrow(recordTable, Priority.ALWAYS);
        recordsCard.getChildren().addAll(filterBar, recordTable);

        container.getChildren().add(recordsCard);
        return container;
    }

    private void setupRecordTable() {
        recordTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        recordTable.setPlaceholder(new Label("No issue records found."));

        TableColumn<IssueRecord, String> idCol = new TableColumn<>("Rec ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRecordId()));
        idCol.setMaxWidth(80);

        TableColumn<IssueRecord, String> itemCol = new TableColumn<>("Item Title");
        itemCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getItemTitle()));

        TableColumn<IssueRecord, String> memberCol = new TableColumn<>("Member");
        memberCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMemberName() + " (" + c.getValue().getMemberId() + ")"));

        TableColumn<IssueRecord, String> issueDateCol = new TableColumn<>("Issue Date");
        issueDateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getIssueDate().toString()));
        issueDateCol.setMaxWidth(105);

        TableColumn<IssueRecord, String> dueDateCol = new TableColumn<>("Due Date");
        dueDateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDueDate().toString()));
        dueDateCol.setMaxWidth(105);

        TableColumn<IssueRecord, String> returnDateCol = new TableColumn<>("Return Date");
        returnDateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getReturnDateText()));
        returnDateCol.setMaxWidth(105);

        TableColumn<IssueRecord, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        statusCol.setMaxWidth(95);
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    switch (status) {
                        case "Overdue" -> setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
                        case "Issued" -> setStyle("-fx-text-fill: #2563eb; -fx-font-weight: bold;");
                        case "Returned" -> setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold;");
                        default -> setStyle("");
                    }
                }
            }
        });

        TableColumn<IssueRecord, String> fineCol = new TableColumn<>("Fine");
        fineCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFineText()));
        fineCol.setMaxWidth(95);

        recordTable.getColumns().setAll(List.of(idCol, itemCol, memberCol, issueDateCol, dueDateCol, returnDateCol, statusCol, fineCol));
    }

    private void updateIssuePolicyPreview() {
        Member m = issueMemberBox.getValue();
        if (m == null) {
            issuePolicyLabel.setText("Select a member to view borrowing limit and loan duration.");
            return;
        }
        int active = library.getActiveBorrowCount(m.getId());
        issuePolicyLabel.setText(String.format(
                "%s (%s) — Borrowed: %d / %d • Loan Period: %d days • Overdue Fine: Rs. %.0f/day",
                m.getName(), m.getRole(), active, m.getBorrowLimit(), m.getMaxBorrowDays(), m.getFinePerDay()
        ));
    }

    private void handleIssueItem() {
        Member member = issueMemberBox.getValue();
        LibraryItem item = issueItemBox.getValue();
        if (member == null || item == null) {
            showAlert(Alert.AlertType.WARNING, "Selection Required", "Please select both a member and an available item.");
            return;
        }
        try {
            IssueRecord record = library.issueItem(item.getId(), member.getId());
            refreshAll();
            showAlert(Alert.AlertType.INFORMATION, "Item Issued",
                    "Issued '" + record.getItemTitle() + "' to " + record.getMemberName()
                            + ".\nDue Date: " + record.getDueDate());
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Cannot Issue Item", ex.getMessage());
        }
    }

    private void handleRenewItem() {
        IssueRecord selected = recordTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select an active issue record to renew.");
            return;
        }
        try {
            IssueRecord renewed = library.renewItem(selected.getRecordId(), 7);
            refreshAll();
            showAlert(Alert.AlertType.INFORMATION, "Item Renewed",
                    "Renewed '" + renewed.getItemTitle() + "' by 7 days.\nNew Due Date: " + renewed.getDueDate());
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Cannot Renew Item", ex.getMessage());
        }
    }

    private void handleReturnItem() {
        IssueRecord selected = recordTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select an issue record to return.");
            return;
        }
        try {
            IssueRecord returned = library.returnItem(selected.getRecordId());
            refreshAll();
            String fineMsg = returned.getFineAmount() > 0
                    ? String.format("\nOverdue Fine Charged: Rs. %.2f", returned.getFineAmount())
                    : "\nReturned on time. No fine!";
            showAlert(Alert.AlertType.INFORMATION, "Item Returned",
                    "Returned '" + returned.getItemTitle() + "' from " + returned.getMemberName() + "." + fineMsg);
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Cannot Return Item", ex.getMessage());
        }
    }

    private void handleResetSampleData() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "This will restore the default sample books, magazines, members, and records. Continue?",
                ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Reset Sample Data");
        confirm.setHeaderText(null);
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.YES) {
            library.resetSampleData();
            refreshAll();
        }
    }

    // -------------------- Refresh Helpers --------------------

    private void refreshAll() {
        refreshStats();
        refreshRecentActivity();
        refreshItemTable();
        if (currentUser.canManageMembers()) {
            refreshMemberTable();
            refreshComboBoxes();
            updateIssuePolicyPreview();
        }
        refreshRecordTable();
    }

    private void refreshRecentActivity() {
        List<IssueRecord> list = (currentUser instanceof Member member)
                ? library.getRecordsForMember(member.getId(), "All")
                : library.getRecords("All");
        List<String> lines = list.stream()
                .limit(6)
                .map(r -> String.format("[%s] %s — %s (%s • Due: %s)",
                        r.getStatus(), r.getItemTitle(), r.getMemberName(), r.getRecordId(), r.getDueDate()))
                .toList();
        if (lines.isEmpty()) {
            recentActivityList.setItems(FXCollections.observableArrayList("No recent activity yet."));
        } else {
            recentActivityList.setItems(FXCollections.observableArrayList(lines));
        }
    }

    private void refreshStats() {
        if (currentUser instanceof Member member) {
            int borrowed = library.getActiveBorrowCount(member.getId());
            int overdue = library.getOverdueCountForMember(member.getId());
            stat1Label.setText("My Borrowed");
            stat1Value.setText(borrowed + " / " + member.getBorrowLimit());
            stat2Label.setText("Loan Policy");
            stat2Value.setText(member.getMaxBorrowDays() + " days");
            stat3Label.setText("Available Books");
            stat3Value.setText(library.getAvailableCopies() + " / " + library.getTotalCopies());
            stat4Label.setText("My Overdue");
            stat4Value.setText(String.valueOf(overdue));
        } else {
            stat1Label.setText("Total Titles");
            stat1Value.setText(String.valueOf(library.getTotalTitles()));
            stat2Label.setText("Available Copies");
            stat2Value.setText(library.getAvailableCopies() + " / " + library.getTotalCopies());
            stat3Label.setText("Registered Members");
            stat3Value.setText(String.valueOf(library.getTotalMembers()));
            stat4Label.setText("Active / Overdue");
            stat4Value.setText(library.getActiveIssuedCount() + " (" + library.getOverdueCount() + " overdue)");
        }
    }

    private void refreshItemTable() {
        itemTable.setItems(FXCollections.observableArrayList(
                library.searchItems(itemSearchField.getText(), itemTypeFilter.getValue(), availableOnlyCheck.isSelected())
        ));
        itemTable.refresh();
    }

    private void refreshMemberTable() {
        memberTable.setItems(FXCollections.observableArrayList(
                library.searchMembers(memberSearchField.getText())
        ));
        memberTable.refresh();
    }

    private void refreshRecordTable() {
        List<IssueRecord> list = (currentUser instanceof Member member)
                ? library.getRecordsForMember(member.getId(), recordStatusFilter.getValue())
                : library.getRecords(recordStatusFilter.getValue());
        recordTable.setItems(FXCollections.observableArrayList(list));
        recordTable.refresh();
    }

    private void refreshComboBoxes() {
        Member prevMember = issueMemberBox.getValue();
        issueMemberBox.setItems(FXCollections.observableArrayList(library.searchMembers("")));
        if (prevMember != null) {
            library.findMemberById(prevMember.getId()).ifPresent(issueMemberBox::setValue);
        }

        issueItemBox.setItems(FXCollections.observableArrayList(library.getAvailableItems()));
    }

    private Label createFieldLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("field-label");
        return label;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
