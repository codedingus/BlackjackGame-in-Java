package blackjack;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

@SuppressWarnings({"serial", "this-escape"})
public class HistoryDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    public HistoryDialog(Frame parent, GameManager gameManager) {
        super(parent, "Session Hand History", true);
        setSize(680, 500);
        setResizable(false);
        setLocationRelativeTo(parent);
        getContentPane().setBackground(new Color(15, 20, 26));
        setLayout(new BorderLayout(15, 15));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 5, 20));

        JLabel titleLabel = new JLabel("SESSION HAND HISTORY");
        titleLabel.setForeground(new Color(245, 220, 120));
        titleLabel.setFont(new Font("Georgia", Font.BOLD, 18));

        int sessionProfit = gameManager != null ? gameManager.getSessionProfit() : 0;
        int handsCount = gameManager != null ? gameManager.getHandHistory().size() : 0;
        String profitStr = sessionProfit > 0 ? "+$" + sessionProfit : (sessionProfit < 0 ? "-$" + Math.abs(sessionProfit) : "$0");

        JLabel subLabel = new JLabel("Total Hands: " + handsCount + "  |  Net Session Profit: " + profitStr);
        subLabel.setForeground(sessionProfit >= 0 ? new Color(100, 220, 140) : new Color(240, 100, 100));
        subLabel.setFont(new Font("Arial", Font.BOLD, 13));

        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(subLabel, BorderLayout.SOUTH);

        // Table
        String[] columns = { "Hand #", "Outcome", "Bet", "Net P/L", "Player Total", "Dealer Total" };
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        if (gameManager != null) {
            List<HandHistoryRecord> history = gameManager.getHandHistory();
            for (int i = history.size() - 1; i >= 0; i--) { // latest hands first
                HandHistoryRecord r = history.get(i);
                String pnl = r.getNetProfit() > 0 ? "+$" + r.getNetProfit() : (r.getNetProfit() < 0 ? "-$" + Math.abs(r.getNetProfit()) : "$0");
                model.addRow(new Object[]{
                        "#" + r.getHandNumber(),
                        r.getOutcome(),
                        "$" + r.getBetAmount(),
                        pnl,
                        r.getPlayerScore(),
                        r.getDealerScore()
                });
            }
        }

        JTable table = new JTable(model);
        table.setBackground(new Color(22, 28, 38));
        table.setForeground(Color.WHITE);
        table.setGridColor(new Color(40, 48, 62));
        table.setRowHeight(28);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.getTableHeader().setBackground(new Color(30, 36, 48));
        table.getTableHeader().setForeground(new Color(212, 175, 55));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));

        // Center renderers with color coding
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);

        DefaultTableCellRenderer pnlRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                String str = value != null ? value.toString() : "";
                if (str.startsWith("+")) {
                    c.setForeground(new Color(110, 230, 140));
                } else if (str.startsWith("-")) {
                    c.setForeground(new Color(245, 100, 100));
                } else {
                    c.setForeground(new Color(200, 210, 220));
                }
                return c;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            if (i == 3) {
                table.getColumnModel().getColumn(i).setCellRenderer(pnlRenderer);
            } else {
                table.getColumnModel().getColumn(i).setCellRenderer(center);
            }
        }

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(5, 20, 5, 20),
                BorderFactory.createLineBorder(new Color(212, 175, 55, 140), 1)
        ));
        scrollPane.getViewport().setBackground(new Color(22, 28, 38));

        // Bottom
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 20));

        RoundedButton closeBtn = new RoundedButton("CLOSE", RoundedButton.ButtonTheme.DARK);
        closeBtn.setPreferredSize(new Dimension(100, 38));
        closeBtn.addActionListener(e -> dispose());
        bottomPanel.add(closeBtn);

        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }
}
