package library;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import library.model.Person;
import library.service.AuthService;
import library.service.Library;
import library.ui.LibraryAppUI;
import library.ui.LoginView;

import java.net.URL;

/**
 * Entry point for the Gautam Buddha Central Library Management System.
 */
public class Main extends Application {
    private Stage primaryStage;
    private Library library;
    private AuthService authService;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.library = new Library();
        this.authService = new AuthService(library);

        primaryStage.setTitle("Gautam Buddha Central Library");
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(580);
        showLoginScreen();
        primaryStage.show();
    }

    private void showLoginScreen() {
        LoginView loginView = new LoginView(authService, this::showHomeScreen);
        Scene scene = new Scene(loginView.createRoot(), 1080, 660);
        applyStylesheet(scene);
        primaryStage.setScene(scene);
    }

    private void showHomeScreen(Person loggedInUser) {
        LibraryAppUI ui = new LibraryAppUI(library, loggedInUser, this::showLoginScreen);
        Scene scene = new Scene(ui.createRoot(), 1100, 720);
        applyStylesheet(scene);
        primaryStage.setScene(scene);
    }

    private void applyStylesheet(Scene scene) {
        URL cssUrl = getClass().getResource("/library/ui/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
