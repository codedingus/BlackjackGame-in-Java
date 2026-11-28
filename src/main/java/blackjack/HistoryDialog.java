package blackjack;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Full Lifetime Hand History Explorer.
 * Tracks every hand played by every user since installation,
 * featuring real-time profile filtering, all-time net profit/loss, and date timestamps.
 */
@SuppressWarnings({"serial", "this-escape"})
public class HistoryDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final GameManager gameManager;
    private final UserManager userManager;

    private JComboBox<String> profileSelector;
    private JRadioButton viewAllRadio;
    private JRadioButton viewSessionRadio;

    private JLabel summaryLabel;
    private JLabel winRateLabel;
    private DefaultTableModel tableModel;

    public HistoryDialog(Frame parent, GameManager gameManager) {
        super(parent, "Casino Hand History - Lifetime Archive", true);
        this.gameManager = gameManager;
        this.userManager = UserManager.getInstance();

        setSize(780, 560);
        setMinimumSize(new Dimension(720, 480));
        setResizable(true);
        setLocationRelativeTo(parent);
        getContentPane().setBackground(new Color(12, 16, 22));
        setLayout(new BorderLayout(12, 12));

        // 1. HEADER PANEL
        JPanel headerPanel = createHeaderPanel();

        // 2. TABLE ARCHIVE
        JScrollPane scrollPane = createTablePanel();

        // 3. FOOTER
        JPanel footerPanel = createFooterPanel();

        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(footerPanel, BorderLayout.SOUTH);

        // Load initial records
        refreshHistoryData();
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(10, 10));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(16, 22, 6, 22));

        // Title row
        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);

        JLabel titleLabel = new JLabel("LIFETIME HAND HISTORY ARCHIVE");
        titleLabel.setForeground(new Color(245, 220, 120));
        titleLabel.setFont(new Font("Georgia", Font.BOLD, 18));

        // Profile switcher dropdown
        JPanel profileBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        profileBox.setOpaque(false);
        JLabel userLbl = new JLabel("USER PROFILE:");
        userLbl.setForeground(new Color(180, 190, 205));
        userLbl.setFont(new Font("Arial", Font.BOLD, 11));

        List<Player> allPlayers = userManager.getPlayers();
        String[] playerNames = new String[allPlayers.size()];
        int selectedIdx = 0;
        Player active = (gameManager != null && gameManager.getPlayer() != null)
                ? gameManager.getPlayer()
                : userManager.getActivePlayer();

        for (int i = 0; i < allPlayers.size(); i++) {
            playerNames[i] = allPlayers.get(i).getName();
            if (active != null && playerNames[i].equalsIgnoreCase(active.getName())) {
                selectedIdx = i;
            }
        }

        profileSelector = new JComboBox<>(playerNames);
        if (playerNames.length > 0) {
            profileSelector.setSelectedIndex(selectedIdx);
        }
        profileSelector.setBackground(new Color(22, 28, 38));
        profileSelector.setForeground(Color.WHITE);
        profileSelector.setFont(new Font("Arial", Font.BOLD, 12));
        profileSelector.addActionListener(e -> refreshHistoryData());

        profileBox.add(userLbl);
        profileBox.add(profileSelector);

        titleRow.add(titleLabel, BorderLayout.WEST);
        titleRow.add(profileBox, BorderLayout.EAST);

        // Sub-bar: Filter Radios + Live Stats
        JPanel subRow = new JPanel(new BorderLayout(12, 0));
        subRow.setOpaque(false);
        subRow.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        JPanel filterBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filterBox.setOpaque(false);

        viewAllRadio = new JRadioButton("All Lifetime Hands", true);
        viewAllRadio.setOpaque(false);
        viewAllRadio.setForeground(new Color(230, 235, 245));
        viewAllRadio.setFont(new Font("Arial", Font.BOLD, 12));
        viewAllRadio.setFocusPainted(false);

        viewSessionRadio = new JRadioButton("Current Session Only", false);
        viewSessionRadio.setOpaque(false);
        viewSessionRadio.setForeground(new Color(180, 190, 205));
        viewSessionRadio.setFont(new Font("Arial", Font.BOLD, 12));
        viewSessionRadio.setFocusPainted(false);

        ButtonGroup filterGroup = new ButtonGroup();
        filterGroup.add(viewAllRadio);
        filterGroup.add(viewSessionRadio);

        viewAllRadio.addActionListener(e -> refreshHistoryData());
        viewSessionRadio.addActionListener(e -> refreshHistoryData());

        filterBox.add(viewAllRadio);
        filterBox.add(viewSessionRadio);

        // Live stats badges
        JPanel statsBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        statsBox.setOpaque(false);

        summaryLabel = new JLabel("Total Hands: 0  |  Net P/L: $0");
        summaryLabel.setFont(new Font("Arial", Font.BOLD, 12));
        summaryLabel.setForeground(new Color(212, 175, 55));

        winRateLabel = new JLabel("Win Rate: 0%");
        winRateLabel.setFont(new Font("Arial", Font.BOLD, 12));
        winRateLabel.setForeground(new Color(100, 220, 140));

        statsBox.add(summaryLabel);
        statsBox.add(winRateLabel);

        subRow.add(filterBox, BorderLayout.WEST);
        subRow.add(statsBox, BorderLayout.EAST);

        header.add(titleRow, BorderLayout.NORTH);
        header.add(subRow, BorderLayout.SOUTH);
        return header;
    }

    private JScrollPane createTablePanel() {
        String[] columns = { "Hand #", "Date & Time", "Outcome", "Wager", "Net P/L", "Player Cards", "Dealer Cards" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        table.setBackground(new Color(18, 24, 32));
        table.setForeground(new Color(235, 240, 248));
        table.setGridColor(new Color(32, 40, 52));
        table.setRowHeight(28);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.getTableHeader().setBackground(new Color(26, 32, 42));
        table.getTableHeader().setForeground(new Color(212, 175, 55));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        DefaultTableCellRenderer pnlRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                String str = val != null ? val.toString() : "";
                if (str.startsWith("+")) {
                    c.setForeground(new Color(52, 199, 89));
                } else if (str.startsWith("-")) {
                    c.setForeground(new Color(245, 80, 80));
                } else {
                    c.setForeground(new Color(180, 190, 205));
                }
                return c;
            }
        };

        DefaultTableCellRenderer outcomeRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                String str = val != null ? val.toString().toUpperCase() : "";
                if (str.contains("BLACKJACK")) {
                    c.setForeground(new Color(255, 215, 0));
                    setFont(getFont().deriveFont(Font.BOLD));
                } else if (str.contains("WIN") || str.contains("CHARLIE")) {
                    c.setForeground(new Color(52, 199, 89));
                    setFont(getFont().deriveFont(Font.BOLD));
                } else if (str.contains("BUST") || str.contains("LOSE") || str.contains("LOSS")) {
                    c.setForeground(new Color(245, 80, 80));
                } else {
                    c.setForeground(new Color(175, 185, 200));
                }
                return c;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            if (i == 4) {
                table.getColumnModel().getColumn(i).setCellRenderer(pnlRenderer);
            } else if (i == 2) {
                table.getColumnModel().getColumn(i).setCellRenderer(outcomeRenderer);
            } else {
                table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }

        // Set column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(65);
        table.getColumnModel().getColumn(1).setPreferredWidth(125);
        table.getColumnModel().getColumn(2).setPreferredWidth(110);
        table.getColumnModel().getColumn(3).setPreferredWidth(75);
        table.getColumnModel().getColumn(4).setPreferredWidth(85);
        table.getColumnModel().getColumn(5).setPreferredWidth(120);
        table.getColumnModel().getColumn(6).setPreferredWidth(120);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(4, 22, 4, 22),
                BorderFactory.createLineBorder(new Color(212, 175, 55, 140), 1)
        ));
        scrollPane.getViewport().setBackground(new Color(18, 24, 32));
        return scrollPane;
    }

    private JPanel createFooterPanel() {
        JPanel footer = new JPanel(new BorderLayout(10, 0));
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 22, 14, 22));

        JLabel watermark = new JLabel(WatermarkProtection.getLobbyCredit());
        watermark.setForeground(new Color(212, 175, 55, 140));
        watermark.setFont(new Font("Georgia", Font.ITALIC, 11));

        RoundedButton closeBtn = new RoundedButton("CLOSE", RoundedButton.ButtonTheme.DARK);
        closeBtn.setPreferredSize(new Dimension(110, 38));
        closeBtn.addActionListener(e -> dispose());

        footer.add(watermark, BorderLayout.WEST);
        footer.add(closeBtn, BorderLayout.EAST);
        return footer;
    }

    private void refreshHistoryData() {
        tableModel.setRowCount(0);

        String selectedName = (String) profileSelector.getSelectedItem();
        Player targetPlayer = null;
        if (selectedName != null) {
            for (Player p : userManager.getPlayers()) {
                if (p.getName().equalsIgnoreCase(selectedName)) {
                    targetPlayer = p;
                    break;
                }
            }
        }

        if (targetPlayer == null) {
            targetPlayer = userManager.getActivePlayer();
        }

        List<HandHistoryRecord> records;
        boolean isSessionOnly = viewSessionRadio != null && viewSessionRadio.isSelected();

        if (isSessionOnly) {
            records = gameManager != null ? gameManager.getHandHistory() : new ArrayList<>();
        } else {
            records = targetPlayer != null ? targetPlayer.getHandHistory() : new ArrayList<>();
        }

        int totalProfit = 0;
        int winCount = 0;

        // Display latest hands at top
        for (int i = records.size() - 1; i >= 0; i--) {
            HandHistoryRecord r = records.get(i);
            totalProfit += r.getNetProfit();
            if (r.getNetProfit() > 0) {
                winCount++;
            }

            String pnl = r.getNetProfit() > 0 ? "+$" + r.getNetProfit()
                    : (r.getNetProfit() < 0 ? "-$" + Math.abs(r.getNetProfit()) : "$0");

            tableModel.addRow(new Object[]{
                    "#" + r.getHandNumber(),
                    r.getTimestamp(),
                    r.getOutcome(),
                    "$" + r.getBetAmount(),
                    pnl,
                    r.getPlayerScore(),
                    r.getDealerScore()
            });
        }

        String profitText = totalProfit > 0 ? "+$" + totalProfit : (totalProfit < 0 ? "-$" + Math.abs(totalProfit) : "$0");
        summaryLabel.setText("Hands: " + records.size() + "  |  Net P/L: " + profitText);
        summaryLabel.setForeground(totalProfit >= 0 ? new Color(52, 199, 89) : new Color(245, 80, 80));

        double winRate = records.isEmpty() ? 0.0 : (winCount * 100.0) / records.size();
        winRateLabel.setText(String.format("Win Rate: %.1f%%", winRate));
    }
}
