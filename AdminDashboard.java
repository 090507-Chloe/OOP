// LAYER: UI (layout unchanged) | PILLAR: Inheritance (extends DashboardPanel) + Polymorphism (UserRepository interface)
import abstraction.UserRepository;
import exception.DatabaseException;
import exception.ValidationException;
import model.User;
import service.PasswordHasher;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Admin: system overview, staff accounts, and reports. */
public class AdminDashboard extends DashboardPanel {

    private final DefaultTableModel userModel = Theme.model(
            new String[]{"Full name", "Username", "Role", "Status"},
            new Object[0][]);

    private final UserRepository users;
    private final String currentUsername;

    public AdminDashboard(String username, Runnable onLogout, UserRepository users) {
        super("Admin", username, onLogout);
        this.users = users;
        this.currentUsername = username;
        refreshUsers();
        addPage("Overview", overviewPage());
        addPage("Staff Accounts", usersPage());
        addPage("Reports", reportsPage());
    }

    /** Reloads the Staff Accounts table from the repository (archived users show "Archived"). */
    private void refreshUsers() {
        try {
            List<User> all = users.findAll();
            userModel.setRowCount(0);
            for (User u : all) {
                userModel.addRow(new Object[]{u.getFullName(), u.getUsername(), u.getRole(), u.getDisplayStatus()});
            }
        } catch (DatabaseException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private JComponent overviewPage() {
        JPanel stats = new JPanel(new GridLayout(1, 4, 18, 0));
        stats.setOpaque(false);
        stats.add(Theme.statBox("Patients", "1,284", "registered"));
        stats.add(Theme.statBox("Today", "86", "visits"));
        stats.add(Theme.statBox("Doctors", "12", "on duty"));
        stats.add(Theme.statBox("Staff", "27", "accounts"));

        JTable activity = Theme.table(Theme.model(
                new String[]{"Time", "User", "Action"},
                new Object[][]{
                    {"09:42 AM", "reception", "Registered patient Juan Dela Cruz"},
                    {"09:15 AM", "doctor",    "Saved consultation for Maria Lopez"},
                    {"08:58 AM", "admin",     "Created staff account lgarcia"},
                    {"08:30 AM", "reception", "Booked appointment for Pedro Ramos"},
                    {"08:05 AM", "doctor",    "Updated patient record #1021"}
                }));

        JPanel body = new JPanel(new BorderLayout(0, 24));
        body.setOpaque(false);
        body.add(stats, BorderLayout.NORTH);
        body.add(Theme.scrollPane(activity), BorderLayout.CENTER);

        return Theme.page("Overview", "Recent activity across the health center.", body);
    }

    private JComponent usersPage() {
        JTable table = Theme.table(userModel);
        Theme.HintField search = Theme.searchField("Search staff...");
        Theme.attachFilter(table, search);

        Theme.RoundedButton add = new Theme.RoundedButton("+ Add user");
        add.addActionListener(e -> addUser());

        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);
        body.add(Theme.toolbar(search, add), BorderLayout.NORTH);
        body.add(Theme.scrollPane(table), BorderLayout.CENTER);

        return Theme.page("Staff Accounts", "Manage who can access MediCord.", body);
    }

    private void addUser() {
        JTextField name = Theme.textField();
        JTextField uname = Theme.textField();
        JComboBox<String> role = Theme.comboBox("Admin", "Receptionist", "Doctor");

        JPanel form = Theme.formPanel(
                new String[]{"Full name", "Username", "Role"},
                new JComponent[]{name, uname, role});
        form.setPreferredSize(new Dimension(360, 280));

        int result = JOptionPane.showConfirmDialog(this, form, "Add user",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            if (name.getText().isBlank() || uname.getText().isBlank()) {
                JOptionPane.showMessageDialog(this, "Name and username are required.");
                return;
            }
            try {
                // New accounts get the default initial password (the form has no password field).
                User user = new User(name.getText(), uname.getText(), PasswordHasher.defaultPasswordHash(),
                        (String) role.getSelectedItem(), "Active", false);
                users.save(user);
                refreshUsers();
            } catch (ValidationException | DatabaseException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    /**
     * ARCHIVE FLOW (RULE 6) - soft delete, Admin only.
     * Deliberately NOT wired to any control, so the UI is unchanged (RULE 0).
     * It uses the same JOptionPane.showConfirmDialog pattern as "Add user".
     * To expose it later, call archiveUser("<username>") from any Admin-only action.
     */
    public void archiveUser(String targetUsername) {
        if (targetUsername == null || targetUsername.isBlank()) {
            return;
        }
        if (targetUsername.equalsIgnoreCase(currentUsername)) {
            JOptionPane.showMessageDialog(this, "You cannot archive your own account.");
            return;
        }
        int result = JOptionPane.showConfirmDialog(this,
                "Archive " + targetUsername + "? This account will no longer be able to log in.",
                "Archive user", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            try {
                users.archive(targetUsername);
                refreshUsers();
            } catch (DatabaseException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    private JComponent reportsPage() {
        JPanel stats = new JPanel(new GridLayout(1, 3, 18, 0));
        stats.setOpaque(false);
        stats.add(Theme.statBox("This month", "1,942", "visits"));
        stats.add(Theme.statBox("New patients", "138", "registered"));
        stats.add(Theme.statBox("Avg. wait", "14", "minutes"));

        JTable table = Theme.table(Theme.model(
                new String[]{"Month", "Visits", "New patients", "Follow-ups"},
                new Object[][]{
                    {"September", "1,742", "121", "604"},
                    {"October",   "1,865", "129", "655"},
                    {"November",  "1,942", "138", "702"}
                }));

        JPanel body = new JPanel(new BorderLayout(0, 24));
        body.setOpaque(false);
        body.add(stats, BorderLayout.NORTH);
        body.add(Theme.scrollPane(table), BorderLayout.CENTER);

        return Theme.page("Reports", "Monthly visit summary.", body);
    }
}
