/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package g33_assg;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import g33_assg.ResetPassword.EmailSend;
import java.io.IOException;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author cwz
 */
public class Manager extends javax.swing.JFrame {

    private boolean loadingYears = false;
    private Users.User currentUser;

    public Manager() {
        initComponents();
        tblAdmin.getSelectionModel().addListSelectionListener(e -> {
        int row = tblAdmin.getSelectedRow();
        if (e.getValueIsAdjusting() || row == -1) return;
        txtUserId.setText(tblAdmin.getValueAt(row, 0).toString());
        txtUsername.setText(tblAdmin.getValueAt(row, 1).toString());
        txtFullName.setText(tblAdmin.getValueAt(row, 2).toString());
        txtPhone.setText(tblAdmin.getValueAt(row, 3).toString());
        txtEmail.setText(tblAdmin.getValueAt(row, 4).toString());
        String status = tblAdmin.getValueAt(row, 5).toString();
        for (int i = 0; i < cbStatus.getItemCount(); i++) {
            if (cbStatus.getItemAt(i).equalsIgnoreCase(status)) {
                cbStatus.setSelectedIndex(i);
            }
        }
        });
        adminSearch();
        loadYears();
    }

    public Manager(Users.User user) {
        this();
        currentUser = user;
        lblWelcome.setText("Logged in as " + user.getFullName());
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        pnlHeader = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        pnlHeaderRight = new javax.swing.JPanel();
        lblWelcome = new javax.swing.JLabel();
        btnProfile = new javax.swing.JButton();
        btnLogout = new javax.swing.JButton();
        tabMain = new javax.swing.JTabbedPane();
        pnlAdmin = new javax.swing.JPanel();
        pnlAdminLeft = new javax.swing.JPanel();
        pnlAdminSearch = new javax.swing.JPanel();
        lblAdminSearch = new javax.swing.JLabel();
        txtAdminSearch = new javax.swing.JTextField();
        btnAdminSearch = new javax.swing.JButton();
        btnAdminShowAll = new javax.swing.JButton();
        spAdmin = new javax.swing.JScrollPane();
        tblAdmin = new javax.swing.JTable();
        pnlAdminForm = new javax.swing.JPanel();
        pnlAdminFields = new javax.swing.JPanel();
        lblUserId = new javax.swing.JLabel();
        txtUserId = new javax.swing.JTextField();
        lblUsername = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        lblPassword = new javax.swing.JLabel();
        lblFullName = new javax.swing.JLabel();
        txtFullName = new javax.swing.JTextField();
        lblPhone = new javax.swing.JLabel();
        txtPhone = new javax.swing.JTextField();
        lblEmail = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        lblStatus = new javax.swing.JLabel();
        cbStatus = new javax.swing.JComboBox<>();
        pnlAdminButtons = new javax.swing.JPanel();
        btnAdd = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();
        btnClear = new javax.swing.JButton();
        btnResetPass = new javax.swing.JButton();
        pnlStaff = new javax.swing.JPanel();
        pnlStaffFilter = new javax.swing.JPanel();
        lblStaffRole = new javax.swing.JLabel();
        cbStaffRole = new javax.swing.JComboBox<>();
        lblStaffName = new javax.swing.JLabel();
        txtStaffName = new javax.swing.JTextField();
        btnStaffSearch = new javax.swing.JButton();
        btnStaffReset = new javax.swing.JButton();
        spStaff = new javax.swing.JScrollPane();
        tblStaff = new javax.swing.JTable();
        pnlStaffSummary = new javax.swing.JPanel();
        lblStaffSummary = new javax.swing.JLabel();
        pnlRevenue = new javax.swing.JPanel();
        pnlRevenueFilter = new javax.swing.JPanel();
        lblPeriod = new javax.swing.JLabel();
        cbPeriod = new javax.swing.JComboBox<>();
        lblYear = new javax.swing.JLabel();
        cbYear = new javax.swing.JComboBox<>();
        lblMonth = new javax.swing.JLabel();
        cbMonth = new javax.swing.JComboBox<>();
        btnRevenueRefresh = new javax.swing.JButton();
        spRevenue = new javax.swing.JScrollPane();
        tblRevenue = new javax.swing.JTable();
        pnlRevenueSouth = new javax.swing.JPanel();
        pnlRevenueCards = new javax.swing.JPanel();
        pnlCardRegistrations = new javax.swing.JPanel();
        lblRegistrations = new javax.swing.JLabel();
        pnlCardRevenue = new javax.swing.JPanel();
        lblRevenue = new javax.swing.JLabel();
        pnlCardRefunded = new javax.swing.JPanel();
        lblRefunded = new javax.swing.JLabel();
        lblRevenueNote = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle(" Manager");

        pnlHeader.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 12, 10, 12));
        pnlHeader.setLayout(new java.awt.BorderLayout());

        lblTitle.setText("Manager Dashboard");
        lblTitle.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        pnlHeader.add(lblTitle, java.awt.BorderLayout.LINE_START);

        pnlHeaderRight.setOpaque(false);
        pnlHeaderRight.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));

        lblWelcome.setText("Logged in as <UserName>");
        pnlHeaderRight.add(lblWelcome);

        btnProfile.setText("My Profile");
        btnProfile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProfileActionPerformed(evt);
            }
        });
        pnlHeaderRight.add(btnProfile);

        btnLogout.setText("Logout");
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });
        pnlHeaderRight.add(btnLogout);

        pnlHeader.add(pnlHeaderRight, java.awt.BorderLayout.LINE_END);

        getContentPane().add(pnlHeader, java.awt.BorderLayout.PAGE_START);

        tabMain.setPreferredSize(new java.awt.Dimension(960, 520));
        tabMain.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                tabMainStateChanged(evt);
            }
        });

        pnlAdmin.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        pnlAdmin.setLayout(new java.awt.BorderLayout(10, 0));

        pnlAdminLeft.setLayout(new java.awt.BorderLayout());

        pnlAdminSearch.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblAdminSearch.setText("Search :");
        pnlAdminSearch.add(lblAdminSearch);

        txtAdminSearch.setColumns(18);
        pnlAdminSearch.add(txtAdminSearch);

        btnAdminSearch.setText("Search");
        btnAdminSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAdminSearchActionPerformed(evt);
            }
        });
        pnlAdminSearch.add(btnAdminSearch);

        btnAdminShowAll.setText("Show All");
        btnAdminShowAll.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAdminShowAllActionPerformed(evt);
            }
        });
        pnlAdminSearch.add(btnAdminShowAll);

        pnlAdminLeft.add(pnlAdminSearch, java.awt.BorderLayout.PAGE_START);

        tblAdmin.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "User ID", "Username", "Full Name", "Phone", "Email", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        spAdmin.setViewportView(tblAdmin);

        pnlAdminLeft.add(spAdmin, java.awt.BorderLayout.CENTER);

        pnlAdmin.add(pnlAdminLeft, java.awt.BorderLayout.CENTER);

        pnlAdminForm.setBorder(javax.swing.BorderFactory.createTitledBorder("Administrator Details"));
        pnlAdminForm.setPreferredSize(new java.awt.Dimension(330, 10));
        pnlAdminForm.setLayout(new java.awt.BorderLayout());

        java.awt.GridBagLayout pnlAdminFieldsLayout = new java.awt.GridBagLayout();
        pnlAdminFieldsLayout.columnWidths = new int[] {0, 5, 0, 5, 0};
        pnlAdminFieldsLayout.rowHeights = new int[] {0, 5, 0, 5, 0, 5, 0, 5, 0, 5, 0, 5, 0, 5, 0};
        pnlAdminFields.setLayout(pnlAdminFieldsLayout);

        lblUserId.setText("User ID");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        pnlAdminFields.add(lblUserId, gridBagConstraints);

        txtUserId.setEditable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        pnlAdminFields.add(txtUserId, gridBagConstraints);

        lblUsername.setText("Username *");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        pnlAdminFields.add(lblUsername, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        pnlAdminFields.add(txtUsername, gridBagConstraints);

        lblPassword.setText("Password");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 12;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        pnlAdminFields.add(lblPassword, gridBagConstraints);

        lblFullName.setText("Full Name *");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        pnlAdminFields.add(lblFullName, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        pnlAdminFields.add(txtFullName, gridBagConstraints);

        lblPhone.setText("Phone *");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        pnlAdminFields.add(lblPhone, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        pnlAdminFields.add(txtPhone, gridBagConstraints);

        lblEmail.setText("Email *");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        pnlAdminFields.add(lblEmail, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        pnlAdminFields.add(txtEmail, gridBagConstraints);

        lblStatus.setText("Status");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 10;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        pnlAdminFields.add(lblStatus, gridBagConstraints);

        cbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Active", "Inactive" }));
        cbStatus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbStatusActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 10;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        pnlAdminFields.add(cbStatus, gridBagConstraints);

        pnlAdminButtons.setLayout(new java.awt.GridLayout(2, 2, 8, 8));

        btnAdd.setText("Add");
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });
        pnlAdminButtons.add(btnAdd);

        btnUpdate.setText("Update");
        btnUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateActionPerformed(evt);
            }
        });
        pnlAdminButtons.add(btnUpdate);

        btnDelete.setText("Delete");
        btnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteActionPerformed(evt);
            }
        });
        pnlAdminButtons.add(btnDelete);

        btnClear.setText("Clear");
        btnClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClearActionPerformed(evt);
            }
        });
        pnlAdminButtons.add(btnClear);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 14;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(14, 6, 6, 6);
        pnlAdminFields.add(pnlAdminButtons, gridBagConstraints);

        btnResetPass.setText("Reset Password");
        btnResetPass.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetPassActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 12;
        pnlAdminFields.add(btnResetPass, gridBagConstraints);

        pnlAdminForm.add(pnlAdminFields, java.awt.BorderLayout.PAGE_START);

        pnlAdmin.add(pnlAdminForm, java.awt.BorderLayout.LINE_END);

        tabMain.addTab("Manage Administrators", pnlAdmin);

        pnlStaff.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        pnlStaff.setLayout(new java.awt.BorderLayout(0, 6));

        pnlStaffFilter.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblStaffRole.setText("Role:");
        pnlStaffFilter.add(lblStaffRole);

        cbStaffRole.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Administrator", "Instructor", "FacilitiesOfficer" }));
        cbStaffRole.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbStaffRoleActionPerformed(evt);
            }
        });
        pnlStaffFilter.add(cbStaffRole);

        lblStaffName.setText(" Search:");
        pnlStaffFilter.add(lblStaffName);

        txtStaffName.setColumns(18);
        pnlStaffFilter.add(txtStaffName);

        btnStaffSearch.setText("Search");
        btnStaffSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnStaffSearchActionPerformed(evt);
            }
        });
        pnlStaffFilter.add(btnStaffSearch);

        btnStaffReset.setText("Reset");
        btnStaffReset.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnStaffResetActionPerformed(evt);
            }
        });
        pnlStaffFilter.add(btnStaffReset);

        pnlStaff.add(pnlStaffFilter, java.awt.BorderLayout.PAGE_START);

        tblStaff.setModel(new javax.swing.table.DefaultTableModel(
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
        spStaff.setViewportView(tblStaff);

        pnlStaff.add(spStaff, java.awt.BorderLayout.CENTER);

        pnlStaffSummary.setBorder(javax.swing.BorderFactory.createTitledBorder("Total per role"));
        pnlStaffSummary.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblStaffSummary.setText("Administrator: 0     Instructor: 0     FacilitiesOfficer: 0     |     Total: 0");
        lblStaffSummary.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        pnlStaffSummary.add(lblStaffSummary);

        pnlStaff.add(pnlStaffSummary, java.awt.BorderLayout.PAGE_END);

        tabMain.addTab("Staff Report", pnlStaff);

        pnlRevenue.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        pnlRevenue.setLayout(new java.awt.BorderLayout(0, 8));

        pnlRevenueFilter.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblPeriod.setText("Report:");
        pnlRevenueFilter.add(lblPeriod);

        cbPeriod.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Yearly", "Monthly" }));
        cbPeriod.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbPeriodActionPerformed(evt);
            }
        });
        pnlRevenueFilter.add(cbPeriod);

        lblYear.setText("     Year:");
        pnlRevenueFilter.add(lblYear);

        cbYear.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "2026" }));
        cbYear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbYearActionPerformed(evt);
            }
        });
        pnlRevenueFilter.add(cbYear);

        lblMonth.setText("     Month:");
        pnlRevenueFilter.add(lblMonth);

        cbMonth.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec" }));
        cbMonth.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbMonthActionPerformed(evt);
            }
        });
        pnlRevenueFilter.add(cbMonth);

        btnRevenueRefresh.setText("Refresh");
        btnRevenueRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRevenueRefreshActionPerformed(evt);
            }
        });
        pnlRevenueFilter.add(btnRevenueRefresh);

        pnlRevenue.add(pnlRevenueFilter, java.awt.BorderLayout.PAGE_START);

        tblRevenue.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Month", "Registrations", "Revenue (Paid)", "Refunded"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        spRevenue.setViewportView(tblRevenue);

        pnlRevenue.add(spRevenue, java.awt.BorderLayout.CENTER);

        pnlRevenueSouth.setLayout(new java.awt.BorderLayout(0, 4));

        pnlRevenueCards.setLayout(new java.awt.GridLayout(1, 3, 10, 0));

        pnlCardRegistrations.setBorder(javax.swing.BorderFactory.createTitledBorder("Registrations"));
        pnlCardRegistrations.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblRegistrations.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblRegistrations.setText("0");
        pnlCardRegistrations.add(lblRegistrations);

        pnlRevenueCards.add(pnlCardRegistrations);

        pnlCardRevenue.setBorder(javax.swing.BorderFactory.createTitledBorder("Revenue (Paid)"));
        pnlCardRevenue.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblRevenue.setText("RM 0.00");
        lblRevenue.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        pnlCardRevenue.add(lblRevenue);

        pnlRevenueCards.add(pnlCardRevenue);

        pnlCardRefunded.setBorder(javax.swing.BorderFactory.createTitledBorder("Refunded"));
        pnlCardRefunded.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblRefunded.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblRefunded.setText("RM 0.00");
        pnlCardRefunded.add(lblRefunded);

        pnlRevenueCards.add(pnlCardRefunded);

        pnlRevenueSouth.add(pnlRevenueCards, java.awt.BorderLayout.CENTER);

        lblRevenueNote.setFont(new java.awt.Font("Segoe UI", 2, 11)); // NOI18N
        lblRevenueNote.setText("Registrations are counted by booking date. Revenue is the sum of Paid payments by payment date.");
        pnlRevenueSouth.add(lblRevenueNote, java.awt.BorderLayout.PAGE_END);

        pnlRevenue.add(pnlRevenueSouth, java.awt.BorderLayout.PAGE_END);

        tabMain.addTab("Revenue Report", pnlRevenue);

        getContentPane().add(tabMain, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        int ok = JOptionPane.showConfirmDialog(this, "Log out?", "Logout", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            dispose();
            new login().setVisible(true);
        }
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void btnProfileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProfileActionPerformed
        openProfile();
    }//GEN-LAST:event_btnProfileActionPerformed

    private void cbStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbStatusActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cbStatusActionPerformed

    private void btnAdminSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdminSearchActionPerformed
        adminSearch();
    }//GEN-LAST:event_btnAdminSearchActionPerformed

    private void btnAdminShowAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdminShowAllActionPerformed
        txtAdminSearch.setText("");
        adminSearch();
    }//GEN-LAST:event_btnAdminShowAllActionPerformed

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        addAdmin();
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearActionPerformed
        clearForm();
    }//GEN-LAST:event_btnClearActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        updateAdmin();
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        deleteAdmin();
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void cbStaffRoleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbStaffRoleActionPerformed
        staffSearch();
    }//GEN-LAST:event_cbStaffRoleActionPerformed

    private void btnStaffSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffSearchActionPerformed
        staffSearch();
    }//GEN-LAST:event_btnStaffSearchActionPerformed

    private void btnStaffResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStaffResetActionPerformed
        txtStaffName.setText("");
        staffSearch();
    }//GEN-LAST:event_btnStaffResetActionPerformed

    private void tabMainStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_tabMainStateChanged
        int tab = tabMain.getSelectedIndex();
        if (tab == 0) {
            adminSearch();
        } else if (tab == 1) {
            staffSearch();
        } else if (tab == 2) {
            revenueSearch();
        }
    }//GEN-LAST:event_tabMainStateChanged

    private void cbPeriodActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbPeriodActionPerformed
        revenueSearch();
    }//GEN-LAST:event_cbPeriodActionPerformed

    private void cbYearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbYearActionPerformed
        revenueSearch();
    }//GEN-LAST:event_cbYearActionPerformed

    private void cbMonthActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbMonthActionPerformed
        revenueSearch();
    }//GEN-LAST:event_cbMonthActionPerformed

    private void btnRevenueRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRevenueRefreshActionPerformed
        revenueSearch();
    }//GEN-LAST:event_btnRevenueRefreshActionPerformed

    private void btnResetPassActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetPassActionPerformed
        resetPass();
       
    }//GEN-LAST:event_btnResetPassActionPerformed
    public void adminSearch(){ 
        try {
            List<Users.User> all = Users.load();
            List<Users.User> admins = Users.searchUsers(all, "role", "admin");
            List<Users.User> result = Users.searchUsers(admins, "all", txtAdminSearch.getText());
            DefaultTableModel model = (DefaultTableModel) tblAdmin.getModel();
            model.setRowCount(0);
            for (Users.User u : result) {
                model.addRow(new Object[]{u.getUserId(), u.getUsername(), u.getFullName(),u.getPhone(), u.getEmail(), u.getAccountStatus()});
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Cannot read user file");
        }
    }
    public void staffSearch(){ 
        try {
            String role = (String) cbStaffRole.getSelectedItem();
            List<Users.User> all = Users.load();
            List<Users.User> staffs = new ArrayList<>();
            for (Users.User u : all) {
                String r = u.getRole();
                if (r.equalsIgnoreCase("admin")) {
                    r = "Administrator";
                }
                boolean isStaff = r.equalsIgnoreCase("Administrator") || r.equalsIgnoreCase("Instructor") || r.equalsIgnoreCase("FacilitiesOfficer");
                if (isStaff && (role.equals("All") || r.equalsIgnoreCase(role))) {
                    staffs.add(u);
                }
            }
            List<Users.User> result = Users.searchUsers(staffs, "all", txtStaffName.getText());
            DefaultTableModel model = (DefaultTableModel) tblStaff.getModel();
            model.setRowCount(0);
            int admin = 0, instructor = 0, officer = 0;
            for (Users.User u : result) {
                String r = u.getRole().equalsIgnoreCase("admin") ? "Administrator" : u.getRole();
                model.addRow(new Object[]{u.getUserId(), u.getUsername(), u.getFullName(), r, u.getPhone(), u.getEmail(), u.getAccountStatus()});
                if (r.equalsIgnoreCase("Administrator")) admin++;
                else if (r.equalsIgnoreCase("Instructor")) instructor++;
                else officer++;
            }
            lblStaffSummary.setText("Administrator: " + admin + "     Instructor: " + instructor + "     FacilitiesOfficer: " + officer + "     |     Total: " + result.size());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Cannot read staff file");
        }
    }
    public void revenueSearch(){
        if (loadingYears) {
            return;
        }
        try {
            List<Booking> bookings = Booking.load();
            List<Payment> payments = Payment.load();
            String year = (String) cbYear.getSelectedItem();
            boolean yearly = "Yearly".equals(cbPeriod.getSelectedItem());
            cbMonth.setEnabled(!yearly);
            String period = yearly ? year : String.format("%s-%02d", year, cbMonth.getSelectedIndex() + 1);
            DefaultTableModel model = (DefaultTableModel) tblRevenue.getModel();
            model.setRowCount(0);
            if (yearly) {
                model.setColumnIdentifiers(new String[]{"Month", "Registrations", "Revenue (Paid)", "Refunded"});
                for (int m = 1; m <= 12; m++) {
                    String p = String.format("%s-%02d", year, m);
                    model.addRow(new Object[]{cbMonth.getItemAt(m - 1) + " " + year, countBookings(bookings, p), money(sumPayments(payments, p, true)), money(sumPayments(payments, p, false))});
                }
            } else {
                model.setColumnIdentifiers(new String[]{"Booking ID", "Student ID", "Class ID", "Booking Date", "Status", "Amount", "Payment"});
                for (Booking b : bookings) {
                    if (b.getBookingDate() == null || !b.getBookingDate().startsWith(period)) {
                        continue;
                    }
                    Payment pay = null;
                    for (Payment p : payments) {
                        if (b.getBookingId().equals(p.getBookingId())) {
                            pay = p;
                        }
                    }
                    model.addRow(new Object[]{b.getBookingId(), b.getStudentId(), b.getClassId(), b.getBookingDate(), b.getBookingStatus(), pay == null ? "-" : money(pay.getAmount()), pay == null ? "Unpaid" : pay.getPaymentStatus()});
                }
            }
            lblRegistrations.setText(String.valueOf(countBookings(bookings, period)));
            lblRevenue.setText(money(sumPayments(payments, period, true)));
            lblRefunded.setText(money(sumPayments(payments, period, false)));
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Cannot read booking or payment file");
        }
    }

    private int countBookings(List<Booking> bookings, String period) {
        int n = 0;
        for (Booking b : bookings) {
            if (b.getBookingDate() != null && b.getBookingDate().startsWith(period)) {
                n++;
            }
        }
        return n;
    }

    private double sumPayments(List<Payment> payments, String period, boolean paid) {
        double sum = 0;
        for (Payment p : payments) {
            if (p.getPaymentDate() != null && p.getPaymentDate().startsWith(period) && p.isPaid() == paid) {
                sum += p.getAmount();
            }
        }
        return sum;
    }

    private String money(double v) {
        return String.format("RM %,.2f", v);
    }
    
    private void addAdmin() {
        if (!txtUserId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "A record is selected. Press Clear first to add a new administrator.");
            return;
        }
        if (txtUsername.getText().trim().isEmpty() || txtFullName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and full name are required.");
            return;
        }
        if (!checkPhoneEmail()) {
            return;
        }
        try {
            if (Users.findByName(Users.load(), txtUsername.getText().trim()) != null) {
                JOptionPane.showMessageDialog(this, "Username already exists.");
                return;
            }
            String newPassword = EmailSend.generatePassword();
            try {
                EmailSend.sendNewPassword(currentUser.getRole(), txtEmail.getText().trim(), txtFullName.getText().trim(), newPassword, "create");
            } catch (Exception sendError) {
                JOptionPane.showMessageDialog(this,
                        "The email could not be sent, so the administrator was not added:\n" + sendError.getMessage(),
                        "Email failed", JOptionPane.ERROR_MESSAGE);
                return;
            }
            boolean ok = Users.add(txtUsername.getText().trim(), newPassword, "Administrator",txtFullName.getText().trim(), txtPhone.getText().trim(), txtEmail.getText().trim());
            if (!ok) {
                JOptionPane.showMessageDialog(this, "Username already exists.");
                return;
            }
            JOptionPane.showMessageDialog(this, "Administrator added. Password sent to " + txtEmail.getText().trim() + ".");
            clearForm();
            adminSearch();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateAdmin() {
        String id = txtUserId.getText();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select an administrator in the table first.");
            return;
        }
        if (txtUsername.getText().trim().isEmpty() || txtFullName.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username and full name are required.");
            return;
        }
        if (!checkPhoneEmail()) {
            return;
        }
        try {
            boolean ok = Users.update(id,
                    txtUsername.getText().trim(), "",txtFullName.getText().trim(), txtPhone.getText().trim(), txtEmail.getText().trim(), (String) cbStatus.getSelectedItem());
            if (!ok) {
                JOptionPane.showMessageDialog(this, "Administrator " + id + " not found.");
                return;
            }
            JOptionPane.showMessageDialog(this, "Administrator " + id + " updated.");
            clearForm();
            adminSearch();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    private boolean checkPhoneEmail() {
        if (!Utility.isValidPhone(txtPhone.getText().trim())) {
            JOptionPane.showMessageDialog(this, "Phone must look like 012-3456789.");
            return false;
        }
        if (!Utility.isValidEmail(txtEmail.getText().trim())) {
            JOptionPane.showMessageDialog(this, "Email is not valid.");
            return false;
        }
        return true;
    }

    private void deleteAdmin() {
        String id = txtUserId.getText();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select an administrator in the table first.");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "Delete administrator " + id + " (" + txtUsername.getText() + ")?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (!Users.delete(id)) {
                JOptionPane.showMessageDialog(this, "Administrator " + id + " not found.");
                return;
            }
            JOptionPane.showMessageDialog(this, "Administrator " + id + " deleted.");
            clearForm();
            adminSearch();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadYears() {
        try {
            List<String> years = new ArrayList<>();
            for (Booking b : Booking.load()) {
                if (b.getBookingDate() != null && !years.contains(b.getBookingDate().substring(0, 4))) {
                    years.add(b.getBookingDate().substring(0, 4));
                }
            }
            for (Payment p : Payment.load()) {
                if (p.getPaymentDate() != null && !years.contains(p.getPaymentDate().substring(0, 4))) {
                    years.add(p.getPaymentDate().substring(0, 4));
                }
            }
            if (years.isEmpty()) {
                years.add(String.valueOf(java.time.Year.now().getValue()));
            }
            years.sort(java.util.Collections.reverseOrder());
            loadingYears = true;
            cbYear.removeAllItems();
            for (String y : years) {
                cbYear.addItem(y);
            }
            cbMonth.setSelectedIndex(java.time.LocalDate.now().getMonthValue() - 1);
            loadingYears = false;
        } catch (IOException e) {
            loadingYears = false;
            JOptionPane.showMessageDialog(this, "Cannot read booking or payment file");
        }
    }
    public void resetPass(){
        //send email try if got time 
        String id = txtUserId.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select an administrator first.");
            return;
        }
        try {
            Users.User target = Users.findById(Users.load(), id);
            if (target == null) {
                JOptionPane.showMessageDialog(this, "Administrator " + id + " not found.");
                return;
            }
            int choice = JOptionPane.showConfirmDialog(this,
                    "Reset the password of " + target.getFullName() + " and send it to " + target.getEmail() + "?", "Reset Password", JOptionPane.YES_NO_OPTION);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
            String newPassword = EmailSend.generatePassword();
            try {         
                EmailSend.sendNewPassword(currentUser.getRole(),target.getEmail(), target.getFullName(), newPassword,"reset");
            } catch (Exception sendError) {
                JOptionPane.showMessageDialog(this,
                        "The email could not be sent, so the password was not changed:\n" + sendError.getMessage(), "Email failed", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Users.update(target.getUserId(), target.getUsername(), newPassword,
                    target.getFullName(), target.getPhone(), target.getEmail(), target.getAccountStatus());
            JOptionPane.showMessageDialog(this, "New password sent to " + target.getEmail() + ".");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    public void openProfile() {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, "No user is logged in.");
            return;
        }
        new ProfileDialog(this, currentUser).setVisible(true);
        try {
            Users.User updated = Users.findById(Users.load(), currentUser.getUserId());
            if (updated != null) {
                currentUser = updated;
                lblWelcome.setText("Logged in as " + currentUser.getFullName());
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Cannot read user file");
        }
    }

    private void clearForm() {
        tblAdmin.clearSelection();
        txtUserId.setText("");
        txtUsername.setText("");
        txtFullName.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        cbStatus.setSelectedIndex(0);
    }
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Manager().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnAdminSearch;
    private javax.swing.JButton btnAdminShowAll;
    private javax.swing.JButton btnClear;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnProfile;
    private javax.swing.JButton btnResetPass;
    private javax.swing.JButton btnRevenueRefresh;
    private javax.swing.JButton btnStaffReset;
    private javax.swing.JButton btnStaffSearch;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JComboBox<String> cbMonth;
    private javax.swing.JComboBox<String> cbPeriod;
    private javax.swing.JComboBox<String> cbStaffRole;
    private javax.swing.JComboBox<String> cbStatus;
    private javax.swing.JComboBox<String> cbYear;
    private javax.swing.JLabel lblAdminSearch;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblFullName;
    private javax.swing.JLabel lblMonth;
    private javax.swing.JLabel lblPassword;
    private javax.swing.JLabel lblPeriod;
    private javax.swing.JLabel lblPhone;
    private javax.swing.JLabel lblRefunded;
    private javax.swing.JLabel lblRegistrations;
    private javax.swing.JLabel lblRevenue;
    private javax.swing.JLabel lblRevenueNote;
    private javax.swing.JLabel lblStaffName;
    private javax.swing.JLabel lblStaffRole;
    private javax.swing.JLabel lblStaffSummary;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblUserId;
    private javax.swing.JLabel lblUsername;
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JLabel lblYear;
    private javax.swing.JPanel pnlAdmin;
    private javax.swing.JPanel pnlAdminButtons;
    private javax.swing.JPanel pnlAdminFields;
    private javax.swing.JPanel pnlAdminForm;
    private javax.swing.JPanel pnlAdminLeft;
    private javax.swing.JPanel pnlAdminSearch;
    private javax.swing.JPanel pnlCardRefunded;
    private javax.swing.JPanel pnlCardRegistrations;
    private javax.swing.JPanel pnlCardRevenue;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlHeaderRight;
    private javax.swing.JPanel pnlRevenue;
    private javax.swing.JPanel pnlRevenueCards;
    private javax.swing.JPanel pnlRevenueFilter;
    private javax.swing.JPanel pnlRevenueSouth;
    private javax.swing.JPanel pnlStaff;
    private javax.swing.JPanel pnlStaffFilter;
    private javax.swing.JPanel pnlStaffSummary;
    private javax.swing.JScrollPane spAdmin;
    private javax.swing.JScrollPane spRevenue;
    private javax.swing.JScrollPane spStaff;
    private javax.swing.JTabbedPane tabMain;
    private javax.swing.JTable tblAdmin;
    private javax.swing.JTable tblRevenue;
    private javax.swing.JTable tblStaff;
    private javax.swing.JTextField txtAdminSearch;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtFullName;
    private javax.swing.JTextField txtPhone;
    private javax.swing.JTextField txtStaffName;
    private javax.swing.JTextField txtUserId;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables






}


