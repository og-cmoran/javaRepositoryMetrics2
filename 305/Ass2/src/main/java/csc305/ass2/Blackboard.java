package csc305.ass2;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.CopyOnWriteArrayList;

import java.awt.Component;

import javiergs.tulip.github.GitHubHandler;

/**
 * @author Christian Moran
 * @version: 1.0
 * Blackboard class that is used to store the current URL string and the Square list.
 */
public final class Blackboard {
    private static final Blackboard INSTANCE = new Blackboard();

    private final GitHubHandler gitHubHandler;
    private final List<Runnable> onSquaresChanged = new CopyOnWriteArrayList<>();

    private volatile String repositoryUrl = "";
    private List<Square> squares = new ArrayList<>();
    private volatile int selectedIndex = -1;
    private Component dialogParent;
    private volatile boolean scanning;
    private volatile String selectedFileName = "text";

    public static Blackboard getInstance() {
        return INSTANCE;
    }

    public GitHubHandler getGitHubHandler() {
        return gitHubHandler;
    }

    public String getGithubToken() {
        return resolveGithubToken();
    }

    public void setDialogParent(Component parent) {
        this.dialogParent = parent;
    }

    public Component getDialogParent() {
        return dialogParent;
    }

    public String getRepositoryUrl() {
        return repositoryUrl;
    }

    public void setRepositoryUrl(String url) {
        this.repositoryUrl = url != null ? url : "";
    }

    public List<Square> getSquares() {
        return Collections.unmodifiableList(squares);
    }

    public void setSquares(List<Square> next) {
        this.squares = next == null ? new ArrayList<>() : new ArrayList<>(next);
        this.selectedIndex = -1;
        if (next == null || next.isEmpty()) {
            this.selectedFileName = "text";
        } else {
            this.selectedFileName = "—";
        }
        for (Runnable r : onSquaresChanged) {
            r.run();
        }
    }

    public void addSquaresChangedListener(Runnable onChange) {
        onSquaresChanged.add(onChange);
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public void setSelectedIndex(int index) {
        this.selectedIndex = index;
    }

    public String getSelectedFileName() {
        return selectedFileName;
    }

    public void setSelectedFileName(String name) {
        this.selectedFileName = name != null ? name : "";
    }

    public boolean isScanning() {
        return scanning;
    }

    public void setScanning(boolean scanning) {
        this.scanning = scanning;
    }

    private Blackboard() {
        this.gitHubHandler = new GitHubHandler(resolveGithubToken());
    }

    private static String resolveGithubToken() {
        String t = System.getenv("GITHUB_TOKEN");
        if (t != null && !t.isBlank()) {
            return t.trim();
        }
        try (InputStream in = Blackboard.class.getClassLoader().getResourceAsStream("tulip.properties")) {
            if (in != null) {
                Properties p = new Properties();
                p.load(in);
                t = p.getProperty("GITHUB_TOKEN");
                if (t != null && !t.isBlank()) {
                    return t.trim();
                }
            }
        } catch (IOException e) {
        }
        return "";
    }
}
