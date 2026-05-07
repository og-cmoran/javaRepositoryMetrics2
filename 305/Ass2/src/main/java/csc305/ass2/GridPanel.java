package csc305.ass2;

import java.awt.BorderLayout;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/**
 * @author Christian Moran
 * @version 1.0
 * GridPanel class that extends JPanel and is used to display the squares.
 */
public final class GridPanel extends JPanel {
    public static final int COLS = SquareGridPanel.COLS;
    private final Blackboard blackboard;
    private final SquareGridPanel cellPanel;
    private final List<FileSquareCell> cells = new ArrayList<>();
    private final Consumer<String> onSelectedName;

    public GridPanel(Blackboard blackboard, Consumer<String> onSelectedName) {
        this.blackboard = blackboard;
        this.onSelectedName = onSelectedName;
        setLayout(new BorderLayout(0, 0));
        setBackground(Color.WHITE);
        cellPanel = new SquareGridPanel();
        cellPanel.setBackground(Color.WHITE);
        add(cellPanel, BorderLayout.CENTER);
        blackboard.addSquaresChangedListener(this::rebuild);
    }
    JScrollPane wrapInScroll() {
        JScrollPane sp = new JScrollPane(this);
        sp.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    private void rebuild() {
        for (FileSquareCell c : cells) {
            cellPanel.remove(c);
        }
        cells.clear();
        List<Square> squares = blackboard.getSquares();
        int n = squares.size();
        int rows = Math.max(1, (n + COLS - 1) / COLS);
        int total = rows * COLS;
        for (int i = 0; i < total; i++) {
            FileSquareCell cell = new FileSquareCell();
            if (i < n) {
                cell.setSquare(squares.get(i));
                int idx = i;
                cell.addClickHandler(() -> selectAt(idx));
            } else {
                cell.setSquare(null);
            }
            cells.add(cell);
            cellPanel.add(cell);
        }
        blackboard.setSelectedIndex(-1);
        cellPanel.revalidate();
        cellPanel.repaint();
    }

    private void selectAt(int index) {
        if (index < 0 || index >= blackboard.getSquares().size()) {
            return;
        }
        for (int j = 0; j < cells.size(); j++) {
            cells.get(j).setSelected(j == index);
        }
        blackboard.setSelectedIndex(index);
        String name = blackboard.getSquares().get(index).getFileName();
        blackboard.setSelectedFileName(name);
        onSelectedName.accept(name);
    }
}
