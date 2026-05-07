package csc305.ass2;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseListener;
import java.util.Locale;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * @author Christian Moran
 * @version 1.0
 * FileSquareCell class that extends JPanel and is used to display the squares in the grid.
 */
public final class FileSquareCell extends JPanel {
    private static final Color PAPER = Color.WHITE;
    private static final Color OUTLINE = Color.BLACK;
    private static final Color SELECTION = new Color(0x1a, 0x1a, 0xa0);
    private static final Color GREEN = new Color(0x00, 0xcc, 0x00);
    private static final Color YELLOW = new Color(0xee, 0xcc, 0x00);
    private static final Color RED = new Color(0xdd, 0x22, 0x22);

    private Square square;
    private boolean selected;

    public FileSquareCell() {
        setOpaque(true);
        setBackground(PAPER);
        setBorder(null);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText("");
    }

    public void setSquare(Square s) {
        this.square = s;
        if (s != null) {
            setToolTipText(String.format(
                Locale.US,
                "%s | LOC: %d | CC: %d | D: %d | I: %.2f | A: %d",
                s.getFileName(),
                s.getLineCount(),
                s.getControlFlowCount(),
                s.getDependencyCount(),
                s.getInstability(),
                s.getAbstractness()
        ));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        } else {
            setToolTipText("");
            setCursor(Cursor.getDefaultCursor());
        }
        repaint();
    }

    public Square getSquare() {
        return square;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
        repaint();
    }

    public void addClickHandler(Runnable onClick) {
        for (MouseListener m : getMouseListeners()) {
            removeMouseListener(m);
        }
        addMouseListener(new javax.swing.event.MouseInputAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    onClick.run();
                }
            }
        });
    }

    @Override
    public Dimension getMinimumSize() {
        return new Dimension(1, 1);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(1, 1);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g2.setColor(PAPER);
        g2.fillRect(0, 0, w, h);
        if (square == null) {
            g2.setColor(OUTLINE);
            g2.drawRect(0, 0, w - 1, h - 1);
            g2.dispose();
            return;
        }
        float a = square.getOpacity();
        if (a > 0.001f) {
            Color base = ccColor(square.getControlFlowCount());
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, a));
            g2.setColor(base);
            g2.fillRect(0, 0, w, h);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
        }
        g2.setColor(OUTLINE);
        g2.drawRect(0, 0, w - 1, h - 1);
        if (selected) {
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER));
            g2.setColor(SELECTION);
            g2.drawRect(2, 2, w - 5, h - 5);
        }
        g2.dispose();
    }

    private static Color ccColor(int cc) {
        if (cc == 10) {
            return RED;
        }
        if (cc == 5) {
            return YELLOW;
        }
        return GREEN;
    }
}
