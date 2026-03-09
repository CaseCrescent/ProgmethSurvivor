package application;

/**
 * Entry point wrapper required for fat JAR execution.
 * <p>
 * JavaFX 11+ blocks direct execution of classes that extend
 * {@link javafx.application.Application} from within a fat JAR.
 * This class acts as a plain entry point that delegates to {@link Main}.
 * </p>
 */
public class Launcher {

    /** Private constructor — this class should not be instantiated. */
    private Launcher() {}

    /**
     * Main entry point for fat JAR execution.
     * @param args Command-line arguments passed through to {@link Main#main(String[])}.
     */
    public static void main(String[] args) {
        Main.main(args);
    }
}
