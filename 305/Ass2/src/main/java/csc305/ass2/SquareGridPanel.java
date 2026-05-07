package csc305.ass2;

import java.awt.Dimension;

import javax.swing.JPanel;

/**
 * @author Christian Moran
 * @version 1.0
 * SquareGridPanel class that extends JPanel and is used to display the squares in the grid.
 */
public final class SquareGridPanel extends JPanel {
    public static final int COLS = 10;
    private static final int DEFAULT_CELL = 48;

    public SquareGridPanel() {
        setLayout(null);
        setOpaque(true);
    }

    @Override
    public void doLayout() {
        int count = getComponentCount();
        if (count == 0) {
            return;
        }
        int rows = count / COLS;
        if (rows < 1) {
            return;
        }
        int w = getWidth();
        int h = getHeight();
        int cell = Math.max(0, Math.min(w / COLS, h / rows));
        int totalW = cell * COLS;
        int x0 = (w - totalW) / 2;
        int y0 = 0;
        for (int i = 0; i < count; i++) {
            int r = i / COLS;
            int c = i % COLS;
            int x = x0 + c * cell;
            int y = y0 + r * cell;
            getComponent(i).setBounds(x, y, cell, cell);
        }
    }

    @Override
    public Dimension getPreferredSize() {
        int n = getComponentCount();
        if (n == 0) {
            return new Dimension(COLS * DEFAULT_CELL, DEFAULT_CELL);
        }
        int rows = n / COLS;
        if (rows < 1) {
            rows = 1;
        }
        return new Dimension(COLS * DEFAULT_CELL, Math.max(1, rows) * DEFAULT_CELL);
    }
}
