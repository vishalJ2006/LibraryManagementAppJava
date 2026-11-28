package library.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import library.model.Person;
import library.service.AuthService;

import java.net.URL;
import java.util.function.Consumer;

/**
 * Login page supporting Admin, Librarian, and Member sign-in
 * with the Gautam Buddha Central Library hero background image.
 */
public class LoginView {
    private final AuthService authService;
    private final Consumer<Person> onLoginSuccess;

    public LoginView(AuthService authService, Consumer<Person> onLoginSuccess) {
        this.authService = authService;
        this.onLoginSuccess = onLoginSuccess;
    }

    public Parent createRoot() {
        HBox container = new HBox();

        // Left Hero Panel with Gautam Buddha Central Library photo
        Region heroPanel = createHeroPanel();
        HBox.setHgrow(heroPanel, Priority.ALWAYS);

        // Right Sign-In Panel
        VBox loginPanel = createLoginPanel();
        loginPanel.setMinWidth(350);
        loginPanel.setPrefWidth(370);
        loginPanel.setMaxWidth(390);

        container.getChildren().addAll(heroPanel, loginPanel);
        return container;
    }

    private Region createHeroPanel() {
        StackPane hero = new StackPane();
        hero.setStyle("-fx-background-color: #1f352e;");

        URL bgUrl = getClass().getResource("/library/ui/library_bg.jpg");
        if (bgUrl != null) {
            Image bgImage = new Image(bgUrl.toExternalForm());
            BackgroundSize size = new BackgroundSize(100, 100, true, true, false, true);
            BackgroundImage bg = new BackgroundImage(
                    bgImage,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundPosition.CENTER,
                    size
            );
            hero.setBackground(new Background(bg));
        }
        return hero;
    }

    private VBox createLoginPanel() {
        VBox panel = new VBox(12);
        panel.getStyleClass().add("login-panel");
        panel.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Sign in to your library");
        title.getStyleClass().add("login-title");

        Label subtitle = new Label("Choose an account type to continue.");
        subtitle.getStyleClass().add("login-subtitle");

        Label accountTypeLabel = createFieldLabel("Account type");
        ComboBox<String> accountTypeBox = new ComboBox<>(
                FXCollections.observableArrayList("Admin", "Librarian", "Member")
        );
        accountTypeBox.setValue("Admin");
        accountTypeBox.setMaxWidth(Double.MAX_VALUE);

        Label usernameLabel = createFieldLabel("Username");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter username (e.g. admin)");

        Label passwordLabel = createFieldLabel("Password");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("login-error");
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        // Unified "Sign In" button for Admin, Librarian, and Member
        Button signInBtn = new Button("Sign In");
        signInBtn.getStyleClass().add("btn-login");
        signInBtn.setMaxWidth(Double.MAX_VALUE);

        accountTypeBox.setOnAction(e -> {
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
            String type = accountTypeBox.getValue();
            switch (type) {
                case "Admin" -> usernameField.setPromptText("Enter admin username (admin)");
                case "Librarian" -> usernameField.setPromptText("Enter librarian username (librarian)");
                case "Member" -> usernameField.setPromptText("Enter 'member' or Member ID (e.g. S101)");
            }
        });

        Runnable attemptLogin = () -> {
            try {
                Person user = authService.authenticate(
                        accountTypeBox.getValue(),
                        usernameField.getText(),
                        passwordField.getText()
                );
                onLoginSuccess.accept(user);
            } catch (Exception ex) {
                errorLabel.setText(ex.getMessage());
                errorLabel.setVisible(true);
                errorLabel.setManaged(true);
            }
        };

        signInBtn.setOnAction(e -> attemptLogin.run());
        usernameField.setOnAction(e -> attemptLogin.run());
        passwordField.setOnAction(e -> attemptLogin.run());

        // Quick-fill demo buttons for convenient testing
        HBox demoChips = new HBox(8);
        demoChips.setAlignment(Pos.CENTER_LEFT);
        Button fillAdmin = createDemoChip("Demo Admin", () -> {
            accountTypeBox.setValue("Admin");
            usernameField.setText("admin");
            passwordField.setText("Admin123");
        });
        Button fillLibrarian = createDemoChip("Demo Librarian", () -> {
            accountTypeBox.setValue("Librarian");
            usernameField.setText("librarian");
            passwordField.setText("Lib123");
        });
        Button fillMember = createDemoChip("Demo Member", () -> {
            accountTypeBox.setValue("Member");
            usernameField.setText("member");
            passwordField.setText("Mem123");
        });
        demoChips.getChildren().addAll(fillAdmin, fillLibrarian, fillMember);

        Label demoHint = new Label("Demo: admin / Admin123  •  librarian / Lib123  •  member / Mem123");
        demoHint.getStyleClass().add("demo-hint");
        demoHint.setWrapText(true);

        Region topSpacer = new Region();
        VBox.setVgrow(topSpacer, Priority.ALWAYS);
        Region bottomSpacer = new Region();
        VBox.setVgrow(bottomSpacer, Priority.ALWAYS);

        panel.getChildren().addAll(
                topSpacer,
                title,
                subtitle,
                new Region(),
                accountTypeLabel, accountTypeBox,
                usernameLabel, usernameField,
                passwordLabel, passwordField,
                errorLabel,
                signInBtn,
                demoChips,
                demoHint,
                bottomSpacer
        );
        return panel;
    }

    private Button createDemoChip(String text, Runnable action) {
        Button btn = new Button(text);
        btn.getStyleClass().add("btn-chip");
        btn.setOnAction(e -> action.run());
        return btn;
    }

    private Label createFieldLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("field-label");
        return label;
    }
}
