package blackjack;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

@SuppressWarnings({"serial", "this-escape"})
public class UserDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final transient UserManager userManager;
    private final transient Runnable onUserChanged;

    private DefaultListModel<Player> listModel;
    private JList<Player> userList;
    private RoundedButton selectButton;
    private RoundedButton deleteButton;
    private RoundedButton resetButton;

    public UserDialog(Frame parent, Runnable onUserChanged) {
        super(parent, "User Profiles", true);
        this.userManager = UserManager.getInstance();
        this.onUserChanged = onUserChanged;

        initUI();
    }

    private void initUI() {
        setSize(560, 520);
        setResizable(false);
        setLocationRelativeTo(getParent());
        getContentPane().setBackground(new Color(15, 20, 26));
        setLayout(new BorderLayout(15, 15));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 5, 20));

        JLabel titleLabel = new JLabel("USER PROFILES");
        titleLabel.setForeground(new Color(245, 220, 120));
        titleLabel.setFont(new Font("Georgia", Font.BOLD, 18));

        JLabel subLabel = new JLabel("Select an existing profile or create a new user");
        subLabel.setForeground(new Color(180, 190, 205));
        subLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(subLabel, BorderLayout.SOUTH);

        // Center List
        listModel = new DefaultListModel<>();
        refreshListModel();

        userList = new JList<>(listModel);
        userList.setBackground(new Color(22, 28, 38));
        userList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userList.setCellRenderer(new UserListRenderer());
        selectActiveInList();

        userList.addListSelectionListener(e -> updateButtonStates());
        userList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && selectButton.isEnabled()) {
                    selectUser();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(userList);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(5, 20, 5, 20),
                BorderFactory.createLineBorder(new Color(212, 175, 55, 160), 1)
        ));
        scrollPane.getViewport().setBackground(new Color(22, 28, 38));

        // Bottom Controls
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 20, 15, 20));

        JPanel leftActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftActions.setOpaque(false);

        RoundedButton newButton = new RoundedButton("NEW USER", RoundedButton.ButtonTheme.GREEN);
        newButton.setPreferredSize(new Dimension(105, 36));
        newButton.addActionListener(e -> createNewUser());

        resetButton = new RoundedButton("RESET", RoundedButton.ButtonTheme.GOLD);
        resetButton.setPreferredSize(new Dimension(80, 36));
        resetButton.addActionListener(e -> resetSelectedUser());

        deleteButton = new RoundedButton("DELETE", RoundedButton.ButtonTheme.RED);
        deleteButton.setPreferredSize(new Dimension(85, 36));
        deleteButton.addActionListener(e -> deleteSelectedUser());

        leftActions.add(newButton);
        leftActions.add(resetButton);
        leftActions.add(deleteButton);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightActions.setOpaque(false);

        selectButton = new RoundedButton("SWITCH USER", RoundedButton.ButtonTheme.BLUE);
        selectButton.setPreferredSize(new Dimension(125, 36));
        selectButton.addActionListener(e -> selectUser());

        RoundedButton closeButton = new RoundedButton("CLOSE", RoundedButton.ButtonTheme.DARK);
        closeButton.setPreferredSize(new Dimension(85, 36));
        closeButton.addActionListener(e -> dispose());

        rightActions.add(selectButton);
        rightActions.add(closeButton);

        bottomPanel.add(leftActions, BorderLayout.WEST);
        bottomPanel.add(rightActions, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        updateButtonStates();
    }

    private void refreshListModel() {
        listModel.clear();
        List<Player> players = userManager.getPlayers();
        for (Player p : players) {
            listModel.addElement(p);
        }
    }

    private void selectActiveInList() {
        Player active = userManager.getActivePlayer();
        if (active != null) {
            for (int i = 0; i < listModel.size(); i++) {
                if (listModel.get(i).getName().equalsIgnoreCase(active.getName())) {
                    userList.setSelectedIndex(i);
                    userList.ensureIndexIsVisible(i);
                    return;
                }
            }
        }
        if (!listModel.isEmpty()) {
            userList.setSelectedIndex(0);
        }
    }

    private void updateButtonStates() {
        Player selected = userList.getSelectedValue();
        Player active = userManager.getActivePlayer();
        boolean hasSelection = selected != null;
        boolean isNotActive = hasSelection && active != null && !selected.getName().equalsIgnoreCase(active.getName());

        selectButton.setEnabled(isNotActive);
        deleteButton.setEnabled(hasSelection && listModel.size() > 1);
        resetButton.setEnabled(hasSelection);
    }

    private void selectUser() {
        Player selected = userList.getSelectedValue();
        if (selected != null) {
            userManager.setActivePlayer(selected.getName());
            if (onUserChanged != null) {
                onUserChanged.run();
            }
            dispose();
        }
    }

    private void createNewUser() {
        String name = CasinoDialog.showInput(this, "NEW PROFILE", "Enter username for new profile:");
        if (name == null) return;
        name = name.trim();

        if (name.isEmpty()) {
            CasinoDialog.showMessage(this, "INVALID NAME", "Username cannot be empty.");
            return;
        }

        if (name.length() > 20) {
            CasinoDialog.showMessage(this, "INVALID NAME", "Username must be 20 characters or fewer.");
            return;
        }

        if (userManager.playerExists(name)) {
            CasinoDialog.showMessage(this, "DUPLICATE PROFILE", "A profile with the name '" + name + "' already exists.");
            return;
        }

        Player created = userManager.createPlayer(name);
        if (created != null) {
            refreshListModel();
            selectActiveInList();
            updateButtonStates();
            if (onUserChanged != null) {
                onUserChanged.run();
            }
        }
    }

    private void resetSelectedUser() {
        Player selected = userList.getSelectedValue();
        if (selected == null) return;

        boolean confirm = CasinoDialog.showConfirm(this,
                "RESET STATS",
                "Reset balance to $1,000 and clear all statistics for '" + selected.getName() + "'?",
                "RESET", "CANCEL");

        if (confirm) {
            userManager.resetPlayer(selected.getName());
            refreshListModel();
            selectActiveInList();
            updateButtonStates();
            if (onUserChanged != null) {
                onUserChanged.run();
            }
        }
    }

    private void deleteSelectedUser() {
        Player selected = userList.getSelectedValue();
        if (selected == null) return;

        if (listModel.size() <= 1) {
            CasinoDialog.showMessage(this, "DELETE ERROR", "Cannot delete the only existing user profile.");
            return;
        }

        boolean confirm = CasinoDialog.showConfirm(this,
                "DELETE PROFILE",
                "Are you sure you want to delete profile '" + selected.getName() + "'?",
                "DELETE", "CANCEL");

        if (confirm) {
            userManager.deletePlayer(selected.getName());
            refreshListModel();
            selectActiveInList();
            updateButtonStates();
            if (onUserChanged != null) {
                onUserChanged.run();
            }
        }
    }

    private class UserListRenderer extends JPanel implements ListCellRenderer<Player> {
        private static final long serialVersionUID = 1L;

        private final JLabel nameLabel = new JLabel();
        private final JLabel chipsLabel = new JLabel();
        private final JLabel statsLabel = new JLabel();
        private final JLabel activeBadge = new JLabel();

        UserListRenderer() {
            setLayout(new BorderLayout(8, 4));
            setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
            setOpaque(true);

            JPanel topRow = new JPanel(new BorderLayout());
            topRow.setOpaque(false);

            nameLabel.setFont(new Font("Arial", Font.BOLD, 15));
            activeBadge.setFont(new Font("Arial", Font.BOLD, 11));
            activeBadge.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));

            JPanel nameContainer = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            nameContainer.setOpaque(false);
            nameContainer.add(nameLabel);
            nameContainer.add(activeBadge);

            chipsLabel.setFont(new Font("Arial", Font.BOLD, 14));
            chipsLabel.setHorizontalAlignment(SwingConstants.RIGHT);

            topRow.add(nameContainer, BorderLayout.WEST);
            topRow.add(chipsLabel, BorderLayout.EAST);

            statsLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            statsLabel.setForeground(new Color(180, 190, 205));

            add(topRow, BorderLayout.NORTH);
            add(statsLabel, BorderLayout.SOUTH);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Player> list, Player player,
                                                      int index, boolean isSelected, boolean cellHasFocus) {
            if (player == null) return this;

            Player active = userManager.getActivePlayer();
            boolean isActive = active != null && player.getName().equalsIgnoreCase(active.getName());

            nameLabel.setText(player.getName());
            chipsLabel.setText("$" + player.getTokens() + " Chips");
            statsLabel.setText(String.format("Record: %dW / %dL / %dP (%.1f%%) | Streak: %d | Trophies: %d/10",
                    player.getWins(), player.getLosses(), player.getPushes(), player.getWinRate(),
                    player.getWinStreak(), player.getAchievementCount()));

            if (isActive) {
                activeBadge.setText("[CURRENT]");
                activeBadge.setForeground(new Color(100, 220, 140));
            } else {
                activeBadge.setText("");
            }

            if (isSelected) {
                setBackground(new Color(35, 60, 90));
                nameLabel.setForeground(new Color(255, 230, 120));
                chipsLabel.setForeground(Color.WHITE);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(212, 175, 55), 1),
                        BorderFactory.createEmptyBorder(7, 11, 7, 11)
                ));
            } else {
                setBackground(index % 2 == 0 ? new Color(22, 28, 38) : new Color(26, 33, 45));
                nameLabel.setForeground(Color.WHITE);
                chipsLabel.setForeground(new Color(100, 220, 255));
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(40, 48, 62)),
                        BorderFactory.createEmptyBorder(7, 11, 7, 11)
                ));
            }

            return this;
        }
    }
}
