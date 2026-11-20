package blackjack;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * Custom Dark Casino-Themed Modal Dialog System.
 * Replaces standard OS JOptionPane dialogs with luxury gold-trimmed casino popups.
 */
@SuppressWarnings({"serial", "this-escape"})
public class CasinoDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private boolean confirmed = false;
    private String inputValue = null;

    private CasinoDialog(Window owner, String title) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        setResizable(false);
        setUndecorated(true);
    }

    /**
     * Displays a custom confirmation modal with two themed action buttons.
     */
    public static boolean showConfirm(Component parent, String title, String message, String confirmText, String cancelText) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        CasinoDialog dialog = new CasinoDialog(owner, title);

        JPanel content = dialog.createBasePanel(title);

        JLabel msgLabel = createMessageLabel(message);
        content.add(msgLabel, BorderLayout.CENTER);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        buttonBar.setOpaque(false);
        buttonBar.setBorder(new EmptyBorder(16, 0, 0, 0));

        RoundedButton cancelBtn = new RoundedButton(cancelText != null ? cancelText : "CANCEL", RoundedButton.ButtonTheme.DARK);
        cancelBtn.setPreferredSize(new Dimension(110, 40));
        cancelBtn.addActionListener(e -> {
            dialog.confirmed = false;
            dialog.dispose();
        });

        RoundedButton confirmBtn = new RoundedButton(confirmText != null ? confirmText : "CONFIRM", RoundedButton.ButtonTheme.GREEN);
        confirmBtn.setPreferredSize(new Dimension(125, 40));
        confirmBtn.addActionListener(e -> {
            dialog.confirmed = true;
            dialog.dispose();
        });

        buttonBar.add(cancelBtn);
        buttonBar.add(confirmBtn);
        content.add(buttonBar, BorderLayout.SOUTH);

        dialog.setupKeyNav(confirmBtn, cancelBtn);
        dialog.finishAndShow(content, 440, 200, owner);
        return dialog.confirmed;
    }

    /**
     * Displays a custom informative modal with a single acknowledgement button.
     */
    public static void showMessage(Component parent, String title, String message) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        CasinoDialog dialog = new CasinoDialog(owner, title);

        JPanel content = dialog.createBasePanel(title);

        JLabel msgLabel = createMessageLabel(message);
        content.add(msgLabel, BorderLayout.CENTER);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonBar.setOpaque(false);
        buttonBar.setBorder(new EmptyBorder(16, 0, 0, 0));

        RoundedButton okBtn = new RoundedButton("OK", RoundedButton.ButtonTheme.GREEN);
        okBtn.setPreferredSize(new Dimension(100, 40));
        okBtn.addActionListener(e -> dialog.dispose());

        buttonBar.add(okBtn);
        content.add(buttonBar, BorderLayout.SOUTH);

        dialog.setupKeyNav(okBtn, okBtn);
        dialog.finishAndShow(content, 420, 190, owner);
    }

    /**
     * Displays a custom input modal with a dark text field and gold accents.
     */
    public static String showInput(Component parent, String title, String prompt) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        CasinoDialog dialog = new CasinoDialog(owner, title);

        JPanel content = dialog.createBasePanel(title);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 8));
        centerPanel.setOpaque(false);

        JLabel promptLabel = createMessageLabel(prompt);

        JTextField textField = new JTextField();
        textField.setBackground(new Color(22, 30, 40));
        textField.setForeground(Color.WHITE);
        textField.setCaretColor(new Color(255, 220, 120));
        textField.setFont(new Font("Arial", Font.BOLD, 14));
        textField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(212, 175, 55, 180), 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        centerPanel.add(promptLabel, BorderLayout.NORTH);
        centerPanel.add(textField, BorderLayout.CENTER);
        content.add(centerPanel, BorderLayout.CENTER);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        buttonBar.setOpaque(false);
        buttonBar.setBorder(new EmptyBorder(16, 0, 0, 0));

        RoundedButton cancelBtn = new RoundedButton("CANCEL", RoundedButton.ButtonTheme.DARK);
        cancelBtn.setPreferredSize(new Dimension(100, 40));
        cancelBtn.addActionListener(e -> {
            dialog.inputValue = null;
            dialog.dispose();
        });

        RoundedButton confirmBtn = new RoundedButton("CONFIRM", RoundedButton.ButtonTheme.GREEN);
        confirmBtn.setPreferredSize(new Dimension(110, 40));
        confirmBtn.addActionListener(e -> {
            dialog.inputValue = textField.getText();
            dialog.dispose();
        });

        textField.addActionListener(e -> confirmBtn.doClick());

        buttonBar.add(cancelBtn);
        buttonBar.add(confirmBtn);
        content.add(buttonBar, BorderLayout.SOUTH);

        dialog.setupKeyNav(confirmBtn, cancelBtn);
        dialog.finishAndShow(content, 440, 220, owner);
        return dialog.inputValue;
    }

    /**
     * Displays a custom rich rules modal dialog.
     */
    public static void showRules(Component parent) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        CasinoDialog dialog = new CasinoDialog(owner, "Black Jack Rules");

        JPanel content = dialog.createBasePanel("BLACK JACK RULES");

        String rulesHtml = "<html><body style='width: 380px; font-family: Arial; font-size: 11px; color: #D8E2EC;'>"
                + "<p style='margin-bottom: 8px;'><b style='color: #F5DC78;'>Objective:</b> Beat the dealer total without exceeding 21.</p>"
                + "<ul style='margin-left: 14px; margin-top: 4px; padding-left: 0;'>"
                + "<li><b>Natural Blackjack:</b> Ace + 10-value card pays <b>3 to 2</b>.</li>"
                + "<li><b>Standard Win:</b> Higher total than dealer pays <b>1 to 1</b>.</li>"
                + "<li><b>Dealer Rule:</b> Dealer must draw to 16 and stand on all 17s.</li>"
                + "<li><b>Double Down:</b> Double wager on initial 2 cards for exactly 1 card.</li>"
                + "<li><b>Insurance:</b> Offered on Dealer Ace. Costs half bet, pays <b>2 to 1</b>.</li>"
                + "<li><b>Late Surrender:</b> Forfeit half wager on initial 2 cards.</li>"
                + "<li><b>Push:</b> Equal totals result in a tie and return your original bet.</li>"
                + "</ul></body></html>";

        JLabel rulesLabel = new JLabel(rulesHtml);
        content.add(rulesLabel, BorderLayout.CENTER);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonBar.setOpaque(false);
        buttonBar.setBorder(new EmptyBorder(14, 0, 0, 0));

        RoundedButton closeBtn = new RoundedButton("CLOSE", RoundedButton.ButtonTheme.DARK);
        closeBtn.setPreferredSize(new Dimension(100, 38));
        closeBtn.addActionListener(e -> dialog.dispose());

        buttonBar.add(closeBtn);
        content.add(buttonBar, BorderLayout.SOUTH);

        dialog.setupKeyNav(closeBtn, closeBtn);
        dialog.finishAndShow(content, 460, 320, owner);
    }

    private JPanel createBasePanel(String title) {
        JPanel panel = new JPanel(new BorderLayout(0, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Dark velvet radial/linear gradient
                GradientPaint bgGrad = new GradientPaint(
                        0, 0, new Color(20, 28, 36),
                        w, h, new Color(10, 14, 18)
                );
                g2.setPaint(bgGrad);
                g2.fillRect(0, 0, w, h);

                // Gold perimeter border
                g2.setColor(new Color(212, 175, 55));
                g2.setStroke(new BasicStroke(2.0f));
                g2.drawRect(1, 1, w - 3, h - 3);

                g2.setColor(new Color(212, 175, 55, 60));
                g2.setStroke(new BasicStroke(1.0f));
                g2.drawRect(4, 4, w - 9, h - 9);

                g2.dispose();
            }
        };
        panel.setBorder(new EmptyBorder(16, 20, 16, 20));

        // Top Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 10, 0));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Georgia", Font.BOLD, 17));
        titleLabel.setForeground(new Color(245, 220, 120));

        JLabel suitLabel = new JLabel("♠  ♥  ♦  ♣");
        suitLabel.setFont(new Font("Arial", Font.BOLD, 12));
        suitLabel.setForeground(new Color(212, 175, 55, 170));

        header.add(titleLabel, BorderLayout.WEST);
        header.add(suitLabel, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);

        return panel;
    }

    private static JLabel createMessageLabel(String message) {
        String html = "<html><body style='width: 360px; font-family: Arial; font-size: 13px; color: #E0E8F0;'>"
                + message.replace("\n", "<br>") + "</body></html>";
        return new JLabel(html);
    }

    private void setupKeyNav(RoundedButton confirmBtn, RoundedButton cancelBtn) {
        KeyAdapter ka = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER && confirmBtn != null) {
                    confirmBtn.doClick();
                } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE && cancelBtn != null) {
                    cancelBtn.doClick();
                }
            }
        };
        addKeyListener(ka);
    }

    private void finishAndShow(JPanel content, int width, int height, Window owner) {
        setContentPane(content);
        pack();
        setSize(Math.max(width, getWidth()), Math.max(height, getHeight()));
        if (owner != null) {
            setLocationRelativeTo(owner);
        } else {
            setLocationRelativeTo(null);
        }
        setVisible(true);
    }
}

