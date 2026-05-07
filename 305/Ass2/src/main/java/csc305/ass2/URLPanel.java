package csc305.ass2;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * @author Christian Moran
 * @version 1.0
 * URLPanel class that extends JPanel and is used to display the URL input field and OK button.
 */
public final class URLPanel extends JPanel {
    public static final String PH = "GitHub repository URL";
    private final JTextField urlField = new JTextField(32);
    private final JButton ok = new JButton("OK");
    private final Font plain;
    private final Font hint;
    private boolean urlTouched;

    public URLPanel(Runnable onOk) {
        super(new BorderLayout(6, 0));
        setOpaque(false);
        plain = urlField.getFont().deriveFont(Font.PLAIN);
        hint = urlField.getFont().deriveFont(Font.ITALIC);
        setPlaceholder();
        urlField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (PH.equals(urlField.getText()) && !urlTouched) {
                    urlField.setText("");
                    urlTouched = true;
                    urlField.setFont(plain);
                    urlField.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (urlField.getText().isBlank()) {
                    urlTouched = false;
                    setPlaceholder();
                } else {
                    urlField.setForeground(Color.BLACK);
                }
            }
        });
        add(urlField, BorderLayout.CENTER);
        add(ok, BorderLayout.EAST);
        ok.addActionListener(e -> onOk.run());
        urlField.addActionListener(e -> onOk.run());
    }

    public String getUrlText() {
        return urlField.getText() == null ? "" : urlField.getText().trim();
    }

    public void setUrlText(String s) {
        urlTouched = true;
        urlField.setFont(plain);
        urlField.setText(s);
        urlField.setForeground(Color.BLACK);
    }

    private void setPlaceholder() {
        urlField.setText(PH);
        urlField.setFont(hint);
        urlTouched = false;
        urlField.setForeground(new Color(130, 130, 130));
    }
}
