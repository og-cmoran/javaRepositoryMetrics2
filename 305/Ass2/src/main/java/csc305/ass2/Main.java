package csc305.ass2;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.io.IOException;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.util.List;

/**
 * @author Christian Moran
 * @version 1.0
 * Main class that extends JFrame and is used to display the main window.
 */
public class Main extends JFrame {
    public static void main(String[] args) {
        setLookAndFeel();
        SwingUtilities.invokeLater(() -> {
            new Main().setVisible(true);
        });
    }

    private static void setLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException
                 | IllegalAccessException | UnsupportedLookAndFeelException e) {
        }
    }

    private static final String TITLE = "Assignment 02";
    private static final Color MUTED = new Color(110, 110, 110);
    private final Blackboard blackboard = Blackboard.getInstance();
    private final URLPanel urlPanel;
    private final GridPanel gridPanel;
    private final JTextField selectedName = new JTextField(40);
    private final Font selectedPlain;
    private final Font selectedHint;

    public Main() {
        super(TITLE);
        blackboard.setDialogParent(this);
        selectedPlain = selectedName.getFont().deriveFont(Font.PLAIN);
        selectedHint = selectedName.getFont().deriveFont(Font.ITALIC);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setLayout(new BorderLayout(8, 8));
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(8, 8, 8, 8));
        getContentPane().setBackground(new Color(240, 240, 240));
        urlPanel = new URLPanel(this::startScan);
        getContentPane().add(urlPanel, BorderLayout.NORTH);
        gridPanel = new GridPanel(blackboard, this::onFileSelected);
        JScrollPane gridScroll = gridPanel.wrapInScroll();
        gridScroll.setPreferredSize(new Dimension(800, 360));
        getContentPane().add(gridScroll, BorderLayout.CENTER);
        getContentPane().add(buildSouth(), BorderLayout.SOUTH);
        setJMenuBar(buildMenuBar());
        blackboard.addSquaresChangedListener(this::syncSelectedFieldForNewSquares);
        pack();
        setMinimumSize(new Dimension(720, 480));
        setLocationByPlatform(true);
    }

    private void onFileSelected(String name) {
        selectedName.setFont(selectedPlain);
        selectedName.setForeground(Color.BLACK);
        selectedName.setText(name);
    }

    private void syncSelectedFieldForNewSquares() {
        if (blackboard.getSquares().isEmpty()) {
            selectedName.setText("text");
            selectedName.setFont(selectedHint);
            selectedName.setForeground(MUTED);
        } else {
            selectedName.setText("—");
            selectedName.setFont(selectedPlain);
            selectedName.setForeground(Color.BLACK);
        }
    }

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();
        JMenu file = new JMenu("File");
        JMenuItem open = new JMenuItem("Open from URL…");
        open.setAccelerator(javax.swing.KeyStroke.getKeyStroke("control O"));
        open.addActionListener(e -> doOpen());
        JMenuItem exit = new JMenuItem("Exit");
        exit.setAccelerator(javax.swing.KeyStroke.getKeyStroke("control Q"));
        exit.addActionListener(e -> doExit());
        file.add(open);
        file.addSeparator();
        file.add(exit);
        JMenu action = new JMenu("Action");
        JMenuItem reload = new JMenuItem("Reload");
        reload.setAccelerator(javax.swing.KeyStroke.getKeyStroke("control R"));
        reload.addActionListener(e -> doReload());
        JMenuItem clear = new JMenuItem("Clear");
        clear.setAccelerator(javax.swing.KeyStroke.getKeyStroke("control L"));
        clear.addActionListener(e -> doClear());
        action.add(reload);
        action.add(clear);
        JMenu help = new JMenu("Help");
        JMenuItem about = new JMenuItem("About");
        about.addActionListener(e -> doAbout());
        help.add(about);
        bar.add(file);
        bar.add(action);
        bar.add(help);
        return bar;
    }

    private void doExit() {
        dispose();
    }
    
    private void doReload() {
        if (blackboard.isScanning()) {
            JOptionPane.showMessageDialog(this, "Scan is already in progress.", TITLE, JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        startScan();
    }
    
    private void doClear() {
        if (blackboard.isScanning()) {
            JOptionPane.showMessageDialog(this, "Cannot clear while scan is in progress.", TITLE, JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        blackboard.setRepositoryUrl("");
        blackboard.setSquares(List.of());
        blackboard.setSelectedFileName("text");
        urlPanel.setUrlText("");
    }
    
    private void doAbout() {
        JOptionPane.showMessageDialog(this,
                "Assignment 02\nGitHub Java Metrics Visualizer",
                "About",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void doOpen() {
        JTextField owner = new JTextField(24);
        JTextField repository = new JTextField(24);
        JTextField branch = new JTextField(12);
        branch.setText("main");
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.PAGE_AXIS));
        form.add(urlFormRow("Owner", owner));
        form.add(Box.createVerticalStrut(4));
        form.add(urlFormRow("Repository", repository));
        form.add(Box.createVerticalStrut(4));
        form.add(urlFormRow("Branch (leave empty for default branch)", branch));
        if (JOptionPane.showConfirmDialog(
                this, form, "Select GitHub repository", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        ) != JOptionPane.OK_OPTION) {
            return;
        }
        String o = owner.getText().trim();
        String re = repository.getText().trim();
        String b = branch.getText().trim();
        if (o.isEmpty() || re.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Owner and repository required.", TITLE, JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (b.isEmpty()) {
            urlPanel.setUrlText("https://github.com/" + o + "/" + re);
        } else {
            urlPanel.setUrlText("https://github.com/" + o + "/" + re + "/tree/" + b);
        }
    }

    private static JPanel urlFormRow(String label, JTextField field) {
        JPanel p = new JPanel(new BorderLayout(4, 0));
        p.setOpaque(false);
        p.add(new JLabel(label), BorderLayout.NORTH);
        p.add(field, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildSouth() {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setOpaque(false);
        JLabel lab = new JLabel("Selected File Name: ");
        lab.setHorizontalAlignment(SwingConstants.TRAILING);
        p.add(lab, BorderLayout.WEST);
        selectedName.setEditable(false);
        selectedName.setText("text");
        selectedName.setFont(selectedHint);
        selectedName.setForeground(MUTED);
        p.add(selectedName, BorderLayout.CENTER);
        return p;
    }

    private void startScan() {
        if (blackboard.isScanning()) {
            JOptionPane.showMessageDialog(this,
                    "scan is already in progress.",
                    TITLE, JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String raw = urlPanel.getUrlText();
        if (raw.isEmpty() || URLPanel.PH.equals(raw)) {
            JOptionPane.showMessageDialog(this,
                    "Use File → Open, or paste a full GitHub URL.",
                    TITLE, JOptionPane.WARNING_MESSAGE);
            return;
        }
        String url;
        try {
            url = GitHubUrls.requireGitHubHttpUrl(raw);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), TITLE, JOptionPane.ERROR_MESSAGE);
            return;
        }
        String scanUrl;
        try {
            scanUrl = GitHubUrls.expandProfileToRepository(this, url, blackboard.getGithubToken());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), TITLE, JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (scanUrl == null) {
            return;
        }
        blackboard.setRepositoryUrl(scanUrl);
        blackboard.setScanning(true);
        setTitle(TITLE + " — working…");
        new Thread(new Worker(blackboard), "github-worker").start();
    }
}
