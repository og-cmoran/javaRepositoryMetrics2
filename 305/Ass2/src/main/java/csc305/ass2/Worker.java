package csc305.ass2;

import java.util.List;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import javiergs.tulip.github.GitHubHandler;

/**
 * @author Christian Moran
 * @version 1.0
 * Worker class that implements the Runnable interface and is used to scan the repository for .java files.
 */
public final class Worker implements Runnable {
    private static final String TITLE = "Assignment 02";
    private final Blackboard blackboard;

    public Worker(Blackboard blackboard) {
        this.blackboard = blackboard;
    }

    @Override
    public void run() {
        String scanUrl = blackboard.getRepositoryUrl();
        if (scanUrl == null || scanUrl.isBlank()) {
            finishOnEdt(List.of(), true);
            return;
        }
        try {
            GitHubHandler gh = blackboard.getGitHubHandler();
            List<SourceMetrics.FileText> files = GitHubLoad.fetchAllJava(gh, scanUrl);
            List<Square> squares = SourceMetrics.toSquares(files);
            finishOnEdt(squares, false);
        } catch (Throwable t) {
            String msg = t.getMessage() != null ? t.getMessage() : t.getClass().getSimpleName();
            SwingUtilities.invokeLater(() -> {
                resetWindowTitle();
                JOptionPane.showMessageDialog(
                        blackboard.getDialogParent(),
                        msg,
                        TITLE,
                        JOptionPane.ERROR_MESSAGE);
                blackboard.setScanning(false);
            });
        }
    }

    private void finishOnEdt(List<Square> squares, boolean skipEmptyInfo) {
        SwingUtilities.invokeLater(() -> {
            resetWindowTitle();
            blackboard.setSquares(squares);
            if (!skipEmptyInfo && squares.isEmpty()) {
                JOptionPane.showMessageDialog(
                        blackboard.getDialogParent(),
                        "No .java source files were found! Try a tree URL with .java files.",
                        TITLE,
                        JOptionPane.INFORMATION_MESSAGE);
            }
            blackboard.setScanning(false);
        });
    }

    private void resetWindowTitle() {
        if (blackboard.getDialogParent() instanceof JFrame) {
            ((JFrame) blackboard.getDialogParent()).setTitle(TITLE);
        }
    }
}
