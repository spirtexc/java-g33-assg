package g33_assg;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author dacon
 */
public class AdminMenu extends javax.swing.JFrame {

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new AdminMenu().setVisible(true));
    }

    public AdminMenu() {
        this(null);
    }

    public AdminMenu(Users.User user) {
        initComponents();
        sfGrid.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        sdGrid.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        sfGrid.getSelectionModel().addListSelectionListener(new RowWatcher(true));
        sdGrid.getSelectionModel().addListSelectionListener(new RowWatcher(false));
        tabStrip.addTab("Payments", new AdminPayment().getContentPane());
        fillStaffGrid();
        blankStaffForm();
        fillStudentGrid();
        blankStudentForm();
    }

    private void popup(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    private void alertUser(String message) {
        JOptionPane.showMessageDialog(this, message, "Administrator", JOptionPane.WARNING_MESSAGE);
    }

    private boolean isStaffRole(String role) {
        return "Instructor".equalsIgnoreCase(role)
                || "FacilitiesOfficer".equalsIgnoreCase(role)
                || "AttendanceOfficer".equalsIgnoreCase(role);
    }

    private boolean isStudentRole(String role) {
        return "Student".equalsIgnoreCase(role);
    }

    private String cellOf(javax.swing.JTable grid) {
        int row = grid.getSelectedRow();
        if (row < 0) {
            return null;
        }
        Object value = grid.getValueAt(row, 0);
        return value == null ? null : value.toString();
    }

    private Users.User accountById(List<Users.User> accounts, String id) {
        for (Users.User account : accounts) {
            if (account.getUserId() != null && account.getUserId().equals(id)) {
                return account;
            }
        }
        return null;
    }

    private boolean detailsOk(String username, String fullName, String phone, String email) {
        if (username.isEmpty() || fullName.isEmpty()) {
            alertUser("Username and full name cannot be blank.");
            return false;
        }
        if (username.contains(" ")) {
            alertUser("Username cannot contain spaces.");
            return false;
        }
        if (!Utility.isValidPhone(phone)) {
            alertUser("Phone number should look like 012-3456789.");
            return false;
        }
        if (!Utility.isValidEmail(email)) {
            alertUser("Please enter a valid email address.");
            return false;
        }
        return true;
    }

    private void selectByText(javax.swing.JComboBox<String> box, String value) {
        for (int i = 0; i < box.getItemCount(); i++) {
            if (box.getItemAt(i).equalsIgnoreCase(value)) {
                box.setSelectedIndex(i);
                return;
            }
        }
    }

    private int bookingsOf(List<Booking> bookings, String studentId) {
        int total = 0;
        for (Booking b : bookings) {
            if (studentId.equals(b.getStudentId())) {
                total++;
            }
        }
        return total;
    }

    private void fillStaffGrid() {
        DefaultTableModel rows = (DefaultTableModel) sfGrid.getModel();
        rows.setRowCount(0);
        try {
            List<Users.User> staff = new ArrayList<>();
            for (Users.User account : Users.load()) {
                if (isStaffRole(account.getRole())) {
                    staff.add(account);
                }
            }
            for (Users.User account : Users.searchUsers(staff, "all", sfFindInput.getText())) {
                rows.addRow(new Object[]{account.getUserId(), account.getUsername(), account.getFullName(), account.getRole(),
                    account.getPhone(), account.getEmail(), account.getAccountStatus()});
            }
        } catch (IOException ex) {
            alertUser("User file could not be read: " + ex.getMessage());
        }
    }

    private void staffRowChosen() {
        String id = cellOf(sfGrid);
        if (id == null) {
            return;
        }
        try {
            Users.User account = accountById(Users.load(), id);
            if (account == null) {
                alertUser("That account no longer exists.");
                return;
            }
            sfIdInput.setText(account.getUserId());
            sfUsernameInput.setText(account.getUsername());
            sfPasswordInput.setText("");
            sfNameInput.setText(account.getFullName());
            sfPhoneInput.setText(account.getPhone());
            sfEmailInput.setText(account.getEmail());
            selectByText(sfRoleCombo, account.getRole());
            selectByText(sfStatusCombo, account.getAccountStatus());
        } catch (IOException ex) {
            alertUser("User file could not be read: " + ex.getMessage());
        }
    }

    private void blankStaffForm() {
        sfGrid.clearSelection();
        sfIdInput.setText("");
        sfUsernameInput.setText("");
        sfPasswordInput.setText("");
        sfNameInput.setText("");
        sfPhoneInput.setText("");
        sfEmailInput.setText("");
        sfRoleCombo.setSelectedIndex(0);
        sfStatusCombo.setSelectedIndex(0);
    }

    private void fillStudentGrid() {
        DefaultTableModel rows = (DefaultTableModel) sdGrid.getModel();
        rows.setRowCount(0);
        try {
            List<Booking> bookings = Booking.load();
            List<Users.User> students = new ArrayList<>();
            for (Users.User account : Users.load()) {
                if (isStudentRole(account.getRole())) {
                    students.add(account);
                }
            }
            for (Users.User account : Users.searchUsers(students, "all", sdFindInput.getText())) {
                rows.addRow(new Object[]{account.getUserId(), account.getUsername(), account.getFullName(), account.getPhone(),
                    account.getEmail(), account.getAccountStatus(), bookingsOf(bookings, account.getUserId())});
            }
        } catch (IOException ex) {
            alertUser("User or booking file could not be read: " + ex.getMessage());
        }
    }

    private void studentRowChosen() {
        String id = cellOf(sdGrid);
        if (id == null) {
            return;
        }
        try {
            Users.User account = accountById(Users.load(), id);
            if (account == null) {
                alertUser("That account no longer exists.");
                return;
            }
            sdIdInput.setText(account.getUserId());
            sdUsernameInput.setText(account.getUsername());
            sdPasswordInput.setText("");
            sdNameInput.setText(account.getFullName());
            sdPhoneInput.setText(account.getPhone());
            sdEmailInput.setText(account.getEmail());
            selectByText(sdStatusCombo, account.getAccountStatus());
        } catch (IOException ex) {
            alertUser("User file could not be read: " + ex.getMessage());
        }
    }

    private void blankStudentForm() {
        sdGrid.clearSelection();
        sdIdInput.setText("");
        sdUsernameInput.setText("");
        sdPasswordInput.setText("");
        sdNameInput.setText("");
        sdPhoneInput.setText("");
        sdEmailInput.setText("");
        sdStatusCombo.setSelectedIndex(0);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        headerWrap = new javax.swing.JPanel();
        headingTag = new javax.swing.JLabel();
        headerRightWrap = new javax.swing.JPanel();
        signOutBtn = new javax.swing.JButton();
        tabStrip = new javax.swing.JTabbedPane();
        staffWrap = new javax.swing.JPanel();
        staffLeftWrap = new javax.swing.JPanel();
        staffSearchWrap = new javax.swing.JPanel();
        sfFindTag = new javax.swing.JLabel();
        sfFindInput = new javax.swing.JTextField();
        sfFindBtn = new javax.swing.JButton();
        sfListAllBtn = new javax.swing.JButton();
        staffScroll = new javax.swing.JScrollPane();
        sfGrid = new javax.swing.JTable();
        staffFormWrap = new javax.swing.JPanel();
        staffFieldsWrap = new javax.swing.JPanel();
        sfIdTag = new javax.swing.JLabel();
        sfIdInput = new javax.swing.JTextField();
        sfUsernameTag = new javax.swing.JLabel();
        sfUsernameInput = new javax.swing.JTextField();
        sfPasswordTag = new javax.swing.JLabel();
        sfNameTag = new javax.swing.JLabel();
        sfNameInput = new javax.swing.JTextField();
        sfPhoneTag = new javax.swing.JLabel();
        sfPhoneInput = new javax.swing.JTextField();
        sfEmailTag = new javax.swing.JLabel();
        sfEmailInput = new javax.swing.JTextField();
        sfRoleTag = new javax.swing.JLabel();
        sfRoleCombo = new javax.swing.JComboBox<>();
        sfStatusTag = new javax.swing.JLabel();
        sfStatusCombo = new javax.swing.JComboBox<>();
        staffButtonsWrap = new javax.swing.JPanel();
        sfAddBtn = new javax.swing.JButton();
        sfSaveBtn = new javax.swing.JButton();
        sfRemoveBtn = new javax.swing.JButton();
        sfResetBtn = new javax.swing.JButton();
        sfPasswordInput = new javax.swing.JTextField();
        studentWrap = new javax.swing.JPanel();
        studentLeftWrap = new javax.swing.JPanel();
        studentSearchWrap = new javax.swing.JPanel();
        sdFindTag = new javax.swing.JLabel();
        sdFindInput = new javax.swing.JTextField();
        sdFindBtn = new javax.swing.JButton();
        sdListAllBtn = new javax.swing.JButton();
        studentScroll = new javax.swing.JScrollPane();
        sdGrid = new javax.swing.JTable();
        studentFormWrap = new javax.swing.JPanel();
        studentFieldsWrap = new javax.swing.JPanel();
        sdIdTag = new javax.swing.JLabel();
        sdIdInput = new javax.swing.JTextField();
        sdUsernameTag = new javax.swing.JLabel();
        sdUsernameInput = new javax.swing.JTextField();
        sdPasswordTag = new javax.swing.JLabel();
        sdNameTag = new javax.swing.JLabel();
        sdNameInput = new javax.swing.JTextField();
        sdPhoneTag = new javax.swing.JLabel();
        sdPhoneInput = new javax.swing.JTextField();
        sdEmailTag = new javax.swing.JLabel();
        sdEmailInput = new javax.swing.JTextField();
        sdStatusTag = new javax.swing.JLabel();
        sdStatusCombo = new javax.swing.JComboBox<>();
        studentButtonsWrap = new javax.swing.JPanel();
        sdAddBtn = new javax.swing.JButton();
        sdSaveBtn = new javax.swing.JButton();
        sdRemoveBtn = new javax.swing.JButton();
        sdResetBtn = new javax.swing.JButton();
        sdPasswordInput = new javax.swing.JTextField();

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Administrator Dashboard");

        headerWrap.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 12, 10, 12));
        headerWrap.setLayout(new java.awt.BorderLayout());

        headingTag.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        headingTag.setText("Welcome! To Admin Menu!");
        headerWrap.add(headingTag, java.awt.BorderLayout.LINE_START);

        headerRightWrap.setOpaque(false);
        headerRightWrap.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));

        signOutBtn.setText("Logout");
        signOutBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                signOutBtnActionPerformed(evt);
            }
        });
        headerRightWrap.add(signOutBtn);

        headerWrap.add(headerRightWrap, java.awt.BorderLayout.LINE_END);

        getContentPane().add(headerWrap, java.awt.BorderLayout.PAGE_START);

        tabStrip.setPreferredSize(new java.awt.Dimension(960, 760));
        tabStrip.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                tabStripStateChanged(evt);
            }
        });

        staffWrap.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        staffWrap.setLayout(new java.awt.BorderLayout(10, 0));

        staffLeftWrap.setLayout(new java.awt.BorderLayout());

        staffSearchWrap.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        sfFindTag.setText(" Search:");
        staffSearchWrap.add(sfFindTag);

        sfFindInput.setColumns(14);
        staffSearchWrap.add(sfFindInput);

        sfFindBtn.setText("Search");
        sfFindBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sfFindBtnActionPerformed(evt);
            }
        });
        staffSearchWrap.add(sfFindBtn);

        sfListAllBtn.setText("Show All");
        sfListAllBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sfListAllBtnActionPerformed(evt);
            }
        });
        staffSearchWrap.add(sfListAllBtn);

        staffLeftWrap.add(staffSearchWrap, java.awt.BorderLayout.PAGE_START);

        sfGrid.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "User ID", "Username", "Full Name", "Role", "Phone", "Email", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        staffScroll.setViewportView(sfGrid);

        staffLeftWrap.add(staffScroll, java.awt.BorderLayout.CENTER);

        staffWrap.add(staffLeftWrap, java.awt.BorderLayout.CENTER);

        staffFormWrap.setLayout(new java.awt.BorderLayout());

        staffFieldsWrap.setLayout(new java.awt.GridBagLayout());

        sfIdTag.setText("User ID");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        staffFieldsWrap.add(sfIdTag, gridBagConstraints);

        sfIdInput.setEditable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        staffFieldsWrap.add(sfIdInput, gridBagConstraints);

        sfUsernameTag.setText("Username *");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        staffFieldsWrap.add(sfUsernameTag, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        staffFieldsWrap.add(sfUsernameInput, gridBagConstraints);

        sfPasswordTag.setText("Password");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        staffFieldsWrap.add(sfPasswordTag, gridBagConstraints);

        sfNameTag.setText("Full Name *");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        staffFieldsWrap.add(sfNameTag, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        staffFieldsWrap.add(sfNameInput, gridBagConstraints);

        sfPhoneTag.setText("Phone *");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        staffFieldsWrap.add(sfPhoneTag, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        staffFieldsWrap.add(sfPhoneInput, gridBagConstraints);

        sfEmailTag.setText("Email *");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        staffFieldsWrap.add(sfEmailTag, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        staffFieldsWrap.add(sfEmailInput, gridBagConstraints);

        sfRoleTag.setText("Role *");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        staffFieldsWrap.add(sfRoleTag, gridBagConstraints);

        sfRoleCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Instructor", "FacilitiesOfficer", "AttendanceOfficer" }));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        staffFieldsWrap.add(sfRoleCombo, gridBagConstraints);

        sfStatusTag.setText("Status");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        staffFieldsWrap.add(sfStatusTag, gridBagConstraints);

        sfStatusCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Active", "Inactive" }));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        staffFieldsWrap.add(sfStatusCombo, gridBagConstraints);

        staffButtonsWrap.setLayout(new java.awt.GridLayout(2, 2, 8, 8));

        sfAddBtn.setText("Add");
        sfAddBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sfAddBtnActionPerformed(evt);
            }
        });
        staffButtonsWrap.add(sfAddBtn);

        sfSaveBtn.setText("Update");
        sfSaveBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sfSaveBtnActionPerformed(evt);
            }
        });
        staffButtonsWrap.add(sfSaveBtn);

        sfRemoveBtn.setText("Delete");
        sfRemoveBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sfRemoveBtnActionPerformed(evt);
            }
        });
        staffButtonsWrap.add(sfRemoveBtn);

        sfResetBtn.setText("Clear Selection");
        sfResetBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sfResetBtnActionPerformed(evt);
            }
        });
        staffButtonsWrap.add(sfResetBtn);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(14, 6, 6, 6);
        staffFieldsWrap.add(staffButtonsWrap, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 5, 4, 6);
        staffFieldsWrap.add(sfPasswordInput, gridBagConstraints);

        staffFormWrap.add(staffFieldsWrap, java.awt.BorderLayout.PAGE_START);

        staffWrap.add(staffFormWrap, java.awt.BorderLayout.PAGE_END);

        tabStrip.addTab("Manage Staff", staffWrap);

        studentWrap.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        studentWrap.setLayout(new java.awt.BorderLayout(10, 0));

        studentLeftWrap.setLayout(new java.awt.BorderLayout());

        studentSearchWrap.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        sdFindTag.setText(" Search:");
        studentSearchWrap.add(sdFindTag);

        sdFindInput.setColumns(14);
        studentSearchWrap.add(sdFindInput);

        sdFindBtn.setText("Search");
        sdFindBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sdFindBtnActionPerformed(evt);
            }
        });
        studentSearchWrap.add(sdFindBtn);

        sdListAllBtn.setText("Show All");
        sdListAllBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sdListAllBtnActionPerformed(evt);
            }
        });
        studentSearchWrap.add(sdListAllBtn);

        studentLeftWrap.add(studentSearchWrap, java.awt.BorderLayout.PAGE_START);

        sdGrid.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "User ID", "Username", "Full Name", "Phone", "Email", "Status", "Bookings"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        studentScroll.setViewportView(sdGrid);

        studentLeftWrap.add(studentScroll, java.awt.BorderLayout.CENTER);

        studentWrap.add(studentLeftWrap, java.awt.BorderLayout.CENTER);

        studentFormWrap.setLayout(new java.awt.BorderLayout());

        studentFieldsWrap.setLayout(new java.awt.GridBagLayout());

        sdIdTag.setText("User ID");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        studentFieldsWrap.add(sdIdTag, gridBagConstraints);

        sdIdInput.setEditable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        studentFieldsWrap.add(sdIdInput, gridBagConstraints);

        sdUsernameTag.setText("Username *");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        studentFieldsWrap.add(sdUsernameTag, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        studentFieldsWrap.add(sdUsernameInput, gridBagConstraints);

        sdPasswordTag.setText("Password");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        studentFieldsWrap.add(sdPasswordTag, gridBagConstraints);

        sdNameTag.setText("Full Name *");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        studentFieldsWrap.add(sdNameTag, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        studentFieldsWrap.add(sdNameInput, gridBagConstraints);

        sdPhoneTag.setText("Phone *");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        studentFieldsWrap.add(sdPhoneTag, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        studentFieldsWrap.add(sdPhoneInput, gridBagConstraints);

        sdEmailTag.setText("Email *");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        studentFieldsWrap.add(sdEmailTag, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        studentFieldsWrap.add(sdEmailInput, gridBagConstraints);

        sdStatusTag.setText("Status");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        studentFieldsWrap.add(sdStatusTag, gridBagConstraints);

        sdStatusCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Active", "Inactive" }));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        studentFieldsWrap.add(sdStatusCombo, gridBagConstraints);

        studentButtonsWrap.setLayout(new java.awt.GridLayout(2, 2, 8, 8));

        sdAddBtn.setText("Add");
        sdAddBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sdAddBtnActionPerformed(evt);
            }
        });
        studentButtonsWrap.add(sdAddBtn);

        sdSaveBtn.setText("Update");
        sdSaveBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sdSaveBtnActionPerformed(evt);
            }
        });
        studentButtonsWrap.add(sdSaveBtn);

        sdRemoveBtn.setText("Delete");
        sdRemoveBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sdRemoveBtnActionPerformed(evt);
            }
        });
        studentButtonsWrap.add(sdRemoveBtn);

        sdResetBtn.setText("Clear Selection");
        sdResetBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sdResetBtnActionPerformed(evt);
            }
        });
        studentButtonsWrap.add(sdResetBtn);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(14, 6, 6, 6);
        studentFieldsWrap.add(studentButtonsWrap, gridBagConstraints);

        sdPasswordInput.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sdPasswordInputActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        studentFieldsWrap.add(sdPasswordInput, gridBagConstraints);
        sdPasswordInput.getAccessibleContext().setAccessibleName("");

        studentFormWrap.add(studentFieldsWrap, java.awt.BorderLayout.PAGE_START);

        studentWrap.add(studentFormWrap, java.awt.BorderLayout.PAGE_END);

        tabStrip.addTab("Manage Students", studentWrap);

        getContentPane().add(tabStrip, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void sfAddBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sfAddBtnActionPerformed
        String username = sfUsernameInput.getText().trim();
        String password = sfPasswordInput.getText();
        String fullName = sfNameInput.getText().trim();
        String phone = sfPhoneInput.getText().trim();
        String email = sfEmailInput.getText().trim();
        if (!detailsOk(username, fullName, phone, email)) {
            return;
        }
        if (password.length() < 6) {
            alertUser("A new account needs a password of at least 6 characters.");
            return;
        }
        String role = (String) sfRoleCombo.getSelectedItem();
        try {
            if (!Users.add(username, password, role, fullName, phone, email)) {
                alertUser("The username \"" + username + "\" is already taken.");
                return;
            }
            if ("Inactive".equals(sfStatusCombo.getSelectedItem())) {
                List<Users.User> accounts = Users.load();
                Users.User created = Users.findByName(accounts, username);
                created.setAccountStatus("Inactive");
                Users.save(accounts);
            }
            popup(role + " account for " + fullName + " created.");
            blankStaffForm();
            fillStaffGrid();
        } catch (Exception ex) {
            alertUser("Account could not be saved: " + ex.getMessage());
        }
    }//GEN-LAST:event_sfAddBtnActionPerformed

    private void sfSaveBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sfSaveBtnActionPerformed
        String id = sfIdInput.getText();
        if (id.isEmpty()) {
            alertUser("Choose a staff member in the table before updating.");
            return;
        }
        String username = sfUsernameInput.getText().trim();
        String password = sfPasswordInput.getText();
        String fullName = sfNameInput.getText().trim();
        String phone = sfPhoneInput.getText().trim();
        String email = sfEmailInput.getText().trim();
        if (!detailsOk(username, fullName, phone, email)) {
            return;
        }
        if (!password.isEmpty() && password.length() < 6) {
            alertUser("A new password needs at least 6 characters (leave it blank to keep the old one).");
            return;
        }
        try {
            Users.User current = accountById(Users.load(), id);
            if (current == null) {
                alertUser("That account no longer exists.");
                blankStaffForm();
                fillStaffGrid();
                return;
            }
            if (!isStaffRole(current.getRole())) {
                alertUser("Manager and Administrator accounts cannot be edited here.");
                return;
            }
            Users.update(id, username, password, fullName, phone, email, (String) sfStatusCombo.getSelectedItem());
            String newRole = (String) sfRoleCombo.getSelectedItem();
            if (!newRole.equalsIgnoreCase(current.getRole())) {
                List<Users.User> accounts = Users.load();
                accountById(accounts, id).setRole(newRole);
                Users.save(accounts);
            }
            popup(id + " updated.");
            blankStaffForm();
            fillStaffGrid();
        } catch (Exception ex) {
            alertUser("Account could not be saved: " + ex.getMessage());
        }
    }//GEN-LAST:event_sfSaveBtnActionPerformed

    private void sfRemoveBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sfRemoveBtnActionPerformed
        String id = sfIdInput.getText();
        if (id.isEmpty()) {
            alertUser("Choose a staff member in the table before deleting.");
            return;
        }
        try {
            Users.User current = accountById(Users.load(), id);
            if (current == null) {
                alertUser("That account no longer exists.");
            } else if (!isStaffRole(current.getRole())) {
                alertUser("Manager and Administrator accounts cannot be deleted here.");
                return;
            } else {
                int choice = JOptionPane.showConfirmDialog(this, "Delete " + current.getRole() + " " + current.getFullName() + " (" + id + ")?",
                        "Delete staff", JOptionPane.YES_NO_OPTION);
                if (choice != JOptionPane.YES_OPTION) {
                    return;
                }
                Users.delete(id);
                popup(id + " deleted.");
            }
            blankStaffForm();
            fillStaffGrid();
        } catch (Exception ex) {
            alertUser("Account could not be deleted: " + ex.getMessage());
        }
    }//GEN-LAST:event_sfRemoveBtnActionPerformed

    private void sfResetBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sfResetBtnActionPerformed
        blankStaffForm();
    }//GEN-LAST:event_sfResetBtnActionPerformed

    private void sfFindBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sfFindBtnActionPerformed
        fillStaffGrid();
        blankStaffForm();
        if (sfGrid.getRowCount() == 0) {
            popup("No staff match \"" + sfFindInput.getText().trim() + "\".");
        }
    }//GEN-LAST:event_sfFindBtnActionPerformed

    private void sfListAllBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sfListAllBtnActionPerformed
        sfFindInput.setText("");
        fillStaffGrid();
        blankStaffForm();
    }//GEN-LAST:event_sfListAllBtnActionPerformed

    private void sdAddBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sdAddBtnActionPerformed
        String username = sdUsernameInput.getText().trim();
        String password = sdPasswordInput.getText();
        String fullName = sdNameInput.getText().trim();
        String phone = sdPhoneInput.getText().trim();
        String email = sdEmailInput.getText().trim();
        if (!detailsOk(username, fullName, phone, email)) {
            return;
        }
        if (password.length() < 6) {
            alertUser("A new account needs a password of at least 6 characters.");
            return;
        }
        try {
            if (!Users.add(username, password, "Student", fullName, phone, email)) {
                alertUser("The username \"" + username + "\" is already taken.");
                return;
            }
            if ("Inactive".equals(sdStatusCombo.getSelectedItem())) {
                List<Users.User> accounts = Users.load();
                Users.findByName(accounts, username).setAccountStatus("Inactive");
                Users.save(accounts);
            }
            popup("Student account for " + fullName + " created.");
            blankStudentForm();
            fillStudentGrid();
        } catch (Exception ex) {
            alertUser("Account could not be saved: " + ex.getMessage());
        }
    }//GEN-LAST:event_sdAddBtnActionPerformed

    private void sdSaveBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sdSaveBtnActionPerformed
        String id = sdIdInput.getText();
        if (id.isEmpty()) {
            alertUser("Choose a student in the table before updating.");
            return;
        }
        String username = sdUsernameInput.getText().trim();
        String password = sdPasswordInput.getText();
        String fullName = sdNameInput.getText().trim();
        String phone = sdPhoneInput.getText().trim();
        String email = sdEmailInput.getText().trim();
        if (!detailsOk(username, fullName, phone, email)) {
            return;
        }
        if (!password.isEmpty() && password.length() < 6) {
            alertUser("A new password needs at least 6 characters (leave it blank to keep the old one).");
            return;
        }
        try {
            Users.User current = accountById(Users.load(), id);
            if (current == null || !isStudentRole(current.getRole())) {
                alertUser("That student account no longer exists.");
                blankStudentForm();
                fillStudentGrid();
                return;
            }
            Users.update(id, username, password, fullName, phone, email, (String) sdStatusCombo.getSelectedItem());
            popup(id + " updated.");
            blankStudentForm();
            fillStudentGrid();
        } catch (Exception ex) {
            alertUser("Account could not be saved: " + ex.getMessage());
        }
    }//GEN-LAST:event_sdSaveBtnActionPerformed

    private void sdRemoveBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sdRemoveBtnActionPerformed
        String id = sdIdInput.getText();
        if (id.isEmpty()) {
            alertUser("Choose a student in the table before deleting.");
            return;
        }
        try {
            Users.User current = accountById(Users.load(), id);
            if (current == null || !isStudentRole(current.getRole())) {
                alertUser("That student account no longer exists.");
                blankStudentForm();
                fillStudentGrid();
                return;
            }
            int booked = bookingsOf(Booking.load(), id);
            if (booked > 0) {
                int choice = JOptionPane.showConfirmDialog(this, current.getFullName() + " has " + booked + " booking(s), so the account cannot be deleted.\n"
                        + "Set the account to Inactive instead?", "Student has bookings", JOptionPane.YES_NO_OPTION);
                if (choice == JOptionPane.YES_OPTION) {
                    Users.update(id, current.getUsername(), "", current.getFullName(), current.getPhone(), current.getEmail(), "Inactive");
                    popup(id + " is now Inactive.");
                } else {
                    return;
                }
            } else {
                int choice = JOptionPane.showConfirmDialog(this, "Delete student " + current.getFullName() + " (" + id + ")?",
                        "Delete student", JOptionPane.YES_NO_OPTION);
                if (choice != JOptionPane.YES_OPTION) {
                    return;
                }
                Users.delete(id);
                popup(id + " deleted.");
            }
            blankStudentForm();
            fillStudentGrid();
        } catch (Exception ex) {
            alertUser("Account could not be changed: " + ex.getMessage());
        }
    }//GEN-LAST:event_sdRemoveBtnActionPerformed

    private void sdResetBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sdResetBtnActionPerformed
        blankStudentForm();
    }//GEN-LAST:event_sdResetBtnActionPerformed

    private void sdFindBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sdFindBtnActionPerformed
        fillStudentGrid();
        blankStudentForm();
        if (sdGrid.getRowCount() == 0) {
            popup("No students match \"" + sdFindInput.getText().trim() + "\".");
        }
    }//GEN-LAST:event_sdFindBtnActionPerformed

    private void sdListAllBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sdListAllBtnActionPerformed
        sdFindInput.setText("");
        fillStudentGrid();
        blankStudentForm();
    }//GEN-LAST:event_sdListAllBtnActionPerformed

    private void signOutBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_signOutBtnActionPerformed
        if (JOptionPane.showConfirmDialog(this, "Sign out now?", "Logout", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            dispose();
            new login().setVisible(true);
        }
    }//GEN-LAST:event_signOutBtnActionPerformed

    private void tabStripStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_tabStripStateChanged
        switch (tabStrip.getSelectedIndex()) {
            case 0:
                fillStaffGrid();
                break;
            case 1:
                fillStudentGrid();
                break;
            default:
                break;
        }
    }//GEN-LAST:event_tabStripStateChanged

    private void sdPasswordInputActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sdPasswordInputActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_sdPasswordInputActionPerformed

    private class RowWatcher implements javax.swing.event.ListSelectionListener {

        private final boolean staffSide;

        RowWatcher(boolean staffSide) {
            this.staffSide = staffSide;
        }

        @Override
        public void valueChanged(javax.swing.event.ListSelectionEvent e) {
            if (e.getValueIsAdjusting()) {
                return;
            }
            if (staffSide) {
                staffRowChosen();
            } else {
                studentRowChosen();
            }
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel headerRightWrap;
    private javax.swing.JPanel headerWrap;
    private javax.swing.JLabel headingTag;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JButton sdAddBtn;
    private javax.swing.JTextField sdEmailInput;
    private javax.swing.JLabel sdEmailTag;
    private javax.swing.JButton sdFindBtn;
    private javax.swing.JTextField sdFindInput;
    private javax.swing.JLabel sdFindTag;
    private javax.swing.JTable sdGrid;
    private javax.swing.JTextField sdIdInput;
    private javax.swing.JLabel sdIdTag;
    private javax.swing.JButton sdListAllBtn;
    private javax.swing.JTextField sdNameInput;
    private javax.swing.JLabel sdNameTag;
    private javax.swing.JTextField sdPasswordInput;
    private javax.swing.JLabel sdPasswordTag;
    private javax.swing.JTextField sdPhoneInput;
    private javax.swing.JLabel sdPhoneTag;
    private javax.swing.JButton sdRemoveBtn;
    private javax.swing.JButton sdResetBtn;
    private javax.swing.JButton sdSaveBtn;
    private javax.swing.JComboBox<String> sdStatusCombo;
    private javax.swing.JLabel sdStatusTag;
    private javax.swing.JTextField sdUsernameInput;
    private javax.swing.JLabel sdUsernameTag;
    private javax.swing.JButton sfAddBtn;
    private javax.swing.JTextField sfEmailInput;
    private javax.swing.JLabel sfEmailTag;
    private javax.swing.JButton sfFindBtn;
    private javax.swing.JTextField sfFindInput;
    private javax.swing.JLabel sfFindTag;
    private javax.swing.JTable sfGrid;
    private javax.swing.JTextField sfIdInput;
    private javax.swing.JLabel sfIdTag;
    private javax.swing.JButton sfListAllBtn;
    private javax.swing.JTextField sfNameInput;
    private javax.swing.JLabel sfNameTag;
    private javax.swing.JTextField sfPasswordInput;
    private javax.swing.JLabel sfPasswordTag;
    private javax.swing.JTextField sfPhoneInput;
    private javax.swing.JLabel sfPhoneTag;
    private javax.swing.JButton sfRemoveBtn;
    private javax.swing.JButton sfResetBtn;
    private javax.swing.JComboBox<String> sfRoleCombo;
    private javax.swing.JLabel sfRoleTag;
    private javax.swing.JButton sfSaveBtn;
    private javax.swing.JComboBox<String> sfStatusCombo;
    private javax.swing.JLabel sfStatusTag;
    private javax.swing.JTextField sfUsernameInput;
    private javax.swing.JLabel sfUsernameTag;
    private javax.swing.JButton signOutBtn;
    private javax.swing.JPanel staffButtonsWrap;
    private javax.swing.JPanel staffFieldsWrap;
    private javax.swing.JPanel staffFormWrap;
    private javax.swing.JPanel staffLeftWrap;
    private javax.swing.JScrollPane staffScroll;
    private javax.swing.JPanel staffSearchWrap;
    private javax.swing.JPanel staffWrap;
    private javax.swing.JPanel studentButtonsWrap;
    private javax.swing.JPanel studentFieldsWrap;
    private javax.swing.JPanel studentFormWrap;
    private javax.swing.JPanel studentLeftWrap;
    private javax.swing.JScrollPane studentScroll;
    private javax.swing.JPanel studentSearchWrap;
    private javax.swing.JPanel studentWrap;
    private javax.swing.JTabbedPane tabStrip;
    // End of variables declaration//GEN-END:variables
}
