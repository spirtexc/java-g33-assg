package g33_assg;

import java.io.IOException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author dacon
 */
public class FacilitiesOfficerMenu extends javax.swing.JFrame {

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new FacilitiesOfficerMenu().setVisible(true));
    }

    public FacilitiesOfficerMenu() {
        this(null);
    }

    private Users.User currentUser;

    public FacilitiesOfficerMenu(Users.User user) {
        initComponents();
        currentUser = user;
        eqGrid.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        fpGrid.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        eqGrid.getSelectionModel().addListSelectionListener(new RowWatcher(true));
        fpGrid.getSelectionModel().addListSelectionListener(new RowWatcher(false));
        fillEqGrid("");
        blankEqForm();
        fillFpGrid();
        blankFpForm();
        fillStGrid();
    }

    private String cellOf(javax.swing.JTable table, int column) {
        int row = table.getSelectedRow();
        if (row < 0) {
            return null;
        }
        Object value = table.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    private void fillEqGrid(String keyword) {
        DefaultTableModel rows = (DefaultTableModel) eqGrid.getModel();
        rows.setRowCount(0);
        try {
            for (Equipment item : Equipment.fetchAll()) {
                if (item.containsText(keyword)) {
                    rows.addRow(new Object[]{item.getUnitId(), item.getEquipmentId(), item.getEquipmentName(),
                        item.getUnitCondition(), item.getAvailabilityStatus()});
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Equipment file could not be read: " + ex.getMessage(), "Facilities Officer", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void eqRowChosen() {
        String code = cellOf(eqGrid, 0);
        if (code == null) {
            return;
        }
        try {
            Equipment unit = Equipment.lookupUnit(Equipment.fetchAll(), code);
            if (unit == null) {
                JOptionPane.showMessageDialog(this, "That unit no longer exists.", "Facilities Officer", JOptionPane.WARNING_MESSAGE);
                return;
            }
            eqUnitInput.setText(unit.getUnitId());
            eqCodeInput.setText(unit.getEquipmentId());
            eqNameInput.setText(unit.getEquipmentName());
            eqConditionCombo.setSelectedItem(unit.getUnitCondition());
            eqStateCombo.setSelectedItem(unit.getAvailabilityStatus());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Equipment file could not be read: " + ex.getMessage(), "Facilities Officer", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void blankEqForm() {
        eqGrid.clearSelection();
        eqUnitInput.setText("");
        eqCodeInput.setText("");
        eqNameInput.setText("");
        eqConditionCombo.setSelectedIndex(0);
        eqStateCombo.setSelectedIndex(0);
    }

    private boolean eqNameOk(String name) {
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Equipment name cannot be blank.", "Facilities Officer", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (name.length() > 40) {
            JOptionPane.showMessageDialog(this, "Equipment name must be 40 characters or fewer.", "Facilities Officer", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void fillFpGrid() {
        DefaultTableModel rows = (DefaultTableModel) fpGrid.getModel();
        rows.setRowCount(0);
        String needle = fpFindInput.getText().trim().toLowerCase();
        try {
            for (FacilityProblem issue : FacilityProblem.readAll()) {
                String text = (issue.getIssueId() + " " + issue.getReportedByInstructorId() + " " + issue.getFacilityArea() + " "
                        + issue.getIssueDescription() + " " + issue.getReportedDate() + " " + issue.getOfficerRemarks()).toLowerCase();
                if (text.contains(needle)) {
                    rows.addRow(new Object[]{issue.getIssueId(), issue.getReportedByInstructorId(), issue.getFacilityArea(),
                        issue.getIssueDescription(), issue.getReportedDate(), issue.getIssueStatus(), issue.getOfficerRemarks()});
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Facility problem file could not be read: " + ex.getMessage(), "Facilities Officer", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void fpRowChosen() {
        String code = cellOf(fpGrid, 0);
        if (code == null) {
            return;
        }
        try {
            FacilityProblem issue = FacilityProblem.findIssueId(FacilityProblem.readAll(), code);
            if (issue == null) {
                JOptionPane.showMessageDialog(this, "That issue no longer exists.", "Facilities Officer", JOptionPane.WARNING_MESSAGE);
                return;
            }
            fpIdInput.setText(issue.getIssueId());
            fpReporterInput.setText(issue.getReportedByInstructorId());
            fpAreaInput.setText(issue.getFacilityArea());
            fpDetailArea.setText(issue.getIssueDescription());
            fpDetailArea.setCaretPosition(0);
            fpDateInput.setText(issue.getReportedDate());
            fpStatusCombo.setSelectedItem(issue.getIssueStatus());
            String note = issue.getOfficerRemarks();
            fpNoteArea.setText(note == null || note.equals("-") ? "" : note);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Facility problem file could not be read: " + ex.getMessage(), "Facilities Officer", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void blankFpForm() {
        fpGrid.clearSelection();
        fpIdInput.setText("");
        fpReporterInput.setText("");
        fpAreaInput.setText("");
        fpDetailArea.setText("");
        fpDateInput.setText("");
        fpStatusCombo.setSelectedIndex(0);
        fpNoteArea.setText("");
    }

    private void fillStGrid() {
        DefaultTableModel rows = (DefaultTableModel) stGrid.getModel();
        rows.setRowCount(0);
        String needle = stFindInput.getText().trim().toLowerCase();
        String mode = (String) stFilterCombo.getSelectedItem();
        try {
            List<Equipment> units = Equipment.fetchAll();
            for (String code : Equipment.distinctCodes(units)) {
                Equipment sample = null;
                for (Equipment item : units) {
                    if (code.equals(item.getEquipmentId())) {
                        sample = item;
                        break;
                    }
                }
                String name = sample == null ? "" : sample.getEquipmentName();
                int ready = Equipment.tally(units, code, "Available", null);
                if (!(code + " " + name).toLowerCase().contains(needle)
                        || ("In Stock".equals(mode) && ready == 0)
                        || ("Out of Stock".equals(mode) && ready > 0)) {
                    continue;
                }
                int total = Equipment.tally(units, code, null, null);
                int repair = Equipment.tally(units, code, "Under Repair", null);
                rows.addRow(new Object[]{code, name, total, ready,
                    Equipment.tally(units, code, "In Use", null), repair,
                    Equipment.tally(units, code, null, "Good"),
                    Equipment.tally(units, code, null, "Worn"),
                    Equipment.tally(units, code, null, "Damaged")});
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Equipment file could not be read: " + ex.getMessage(), "Facilities Officer", JOptionPane.WARNING_MESSAGE);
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
                headingTag.setText("Logged in as " + currentUser.getFullName());
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Cannot read user file");
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        headerWrap = new javax.swing.JPanel();
        headingTag = new javax.swing.JLabel();
        headerRightWrap = new javax.swing.JPanel();
        profileBtn = new javax.swing.JButton();
        signOutBtn = new javax.swing.JButton();
        tabStrip = new javax.swing.JTabbedPane();
        equipmentWrap = new javax.swing.JPanel();
        equipmentLeftWrap = new javax.swing.JPanel();
        equipmentSearchWrap = new javax.swing.JPanel();
        equipmentSearchTag = new javax.swing.JLabel();
        eqFindInput = new javax.swing.JTextField();
        eqFindBtn = new javax.swing.JButton();
        eqListAllBtn = new javax.swing.JButton();
        equipmentScroll = new javax.swing.JScrollPane();
        eqGrid = new javax.swing.JTable();
        equipmentFormWrap = new javax.swing.JPanel();
        equipmentFieldsWrap = new javax.swing.JPanel();
        unitIdTag = new javax.swing.JLabel();
        eqUnitInput = new javax.swing.JTextField();
        equipmentIdTag = new javax.swing.JLabel();
        eqCodeInput = new javax.swing.JTextField();
        equipmentNameTag = new javax.swing.JLabel();
        eqNameInput = new javax.swing.JTextField();
        conditionTag = new javax.swing.JLabel();
        eqConditionCombo = new javax.swing.JComboBox<>();
        availabilityTag = new javax.swing.JLabel();
        eqStateCombo = new javax.swing.JComboBox<>();
        equipmentButtonsWrap = new javax.swing.JPanel();
        eqAddBtn = new javax.swing.JButton();
        eqSaveBtn = new javax.swing.JButton();
        eqRemoveBtn = new javax.swing.JButton();
        eqResetBtn = new javax.swing.JButton();
        problemWrap = new javax.swing.JPanel();
        problemLeftWrap = new javax.swing.JPanel();
        problemSearchWrap = new javax.swing.JPanel();
        problemSearchTag = new javax.swing.JLabel();
        fpFindInput = new javax.swing.JTextField();
        fpFindBtn = new javax.swing.JButton();
        fpListAllBtn = new javax.swing.JButton();
        problemScroll = new javax.swing.JScrollPane();
        fpGrid = new javax.swing.JTable();
        problemFormWrap = new javax.swing.JPanel();
        problemFieldsWrap = new javax.swing.JPanel();
        issueIdTag = new javax.swing.JLabel();
        fpIdInput = new javax.swing.JTextField();
        reportedByTag = new javax.swing.JLabel();
        fpReporterInput = new javax.swing.JTextField();
        facilityAreaTag = new javax.swing.JLabel();
        fpAreaInput = new javax.swing.JTextField();
        descriptionTag = new javax.swing.JLabel();
        descriptionScroll = new javax.swing.JScrollPane();
        fpDetailArea = new javax.swing.JTextArea();
        reportedDateTag = new javax.swing.JLabel();
        fpDateInput = new javax.swing.JTextField();
        issueStatusTag = new javax.swing.JLabel();
        fpStatusCombo = new javax.swing.JComboBox<>();
        remarksTag = new javax.swing.JLabel();
        remarksScroll = new javax.swing.JScrollPane();
        fpNoteArea = new javax.swing.JTextArea();
        problemButtonsWrap = new javax.swing.JPanel();
        fpSaveBtn = new javax.swing.JButton();
        fpResetBtn = new javax.swing.JButton();
        stockWrap = new javax.swing.JPanel();
        stockFilterWrap = new javax.swing.JPanel();
        stockFilterTag = new javax.swing.JLabel();
        stFilterCombo = new javax.swing.JComboBox<>();
        stockSearchTag = new javax.swing.JLabel();
        stFindInput = new javax.swing.JTextField();
        stFindBtn = new javax.swing.JButton();
        stResetBtn = new javax.swing.JButton();
        stockScroll = new javax.swing.JScrollPane();
        stGrid = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Facilities Officer Dashboard");

        headerWrap.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 12, 10, 12));
        headerWrap.setLayout(new java.awt.BorderLayout());

        headingTag.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        headingTag.setText("Welcome, my fellow Facilities Officer.");
        headerWrap.add(headingTag, java.awt.BorderLayout.LINE_START);

        headerRightWrap.setOpaque(false);
        headerRightWrap.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));

        profileBtn.setText("Profile");
        profileBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                profileBtnActionPerformed(evt);
            }
        });
        headerRightWrap.add(profileBtn);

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

        equipmentWrap.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        equipmentWrap.setLayout(new java.awt.BorderLayout(10, 0));

        equipmentLeftWrap.setLayout(new java.awt.BorderLayout());

        equipmentSearchWrap.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        equipmentSearchTag.setText("Search:");
        equipmentSearchWrap.add(equipmentSearchTag);

        eqFindInput.setColumns(18);
        equipmentSearchWrap.add(eqFindInput);

        eqFindBtn.setText("Search");
        eqFindBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                eqFindBtnActionPerformed(evt);
            }
        });
        equipmentSearchWrap.add(eqFindBtn);

        eqListAllBtn.setText("All");
        eqListAllBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                eqListAllBtnActionPerformed(evt);
            }
        });
        equipmentSearchWrap.add(eqListAllBtn);

        equipmentLeftWrap.add(equipmentSearchWrap, java.awt.BorderLayout.PAGE_START);

        eqGrid.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Unit ID", "Equipment ID", "Equipment Name", "Condition", "Availability"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        equipmentScroll.setViewportView(eqGrid);

        equipmentLeftWrap.add(equipmentScroll, java.awt.BorderLayout.CENTER);

        equipmentWrap.add(equipmentLeftWrap, java.awt.BorderLayout.CENTER);

        equipmentFormWrap.setLayout(new java.awt.BorderLayout());

        equipmentFieldsWrap.setLayout(new java.awt.GridBagLayout());

        unitIdTag.setText("Unit ID");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        equipmentFieldsWrap.add(unitIdTag, gridBagConstraints);

        eqUnitInput.setEditable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        equipmentFieldsWrap.add(eqUnitInput, gridBagConstraints);

        equipmentIdTag.setText("Equipment ID");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        equipmentFieldsWrap.add(equipmentIdTag, gridBagConstraints);

        eqCodeInput.setEditable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        equipmentFieldsWrap.add(eqCodeInput, gridBagConstraints);

        equipmentNameTag.setText("Equipment Name *");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        equipmentFieldsWrap.add(equipmentNameTag, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        equipmentFieldsWrap.add(eqNameInput, gridBagConstraints);

        conditionTag.setText("Condition");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        equipmentFieldsWrap.add(conditionTag, gridBagConstraints);

        eqConditionCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Good", "Worn", "Damaged" }));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        equipmentFieldsWrap.add(eqConditionCombo, gridBagConstraints);

        availabilityTag.setText("Availability");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        equipmentFieldsWrap.add(availabilityTag, gridBagConstraints);

        eqStateCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Available", "In Use", "Under Repair" }));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        equipmentFieldsWrap.add(eqStateCombo, gridBagConstraints);

        equipmentButtonsWrap.setLayout(new java.awt.GridLayout(2, 2, 8, 8));

        eqAddBtn.setText("Add");
        eqAddBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                eqAddBtnActionPerformed(evt);
            }
        });
        equipmentButtonsWrap.add(eqAddBtn);

        eqSaveBtn.setText("Update");
        eqSaveBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                eqSaveBtnActionPerformed(evt);
            }
        });
        equipmentButtonsWrap.add(eqSaveBtn);

        eqRemoveBtn.setText("Delete");
        eqRemoveBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                eqRemoveBtnActionPerformed(evt);
            }
        });
        equipmentButtonsWrap.add(eqRemoveBtn);

        eqResetBtn.setText("Clear Selection");
        eqResetBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                eqResetBtnActionPerformed(evt);
            }
        });
        equipmentButtonsWrap.add(eqResetBtn);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(14, 6, 6, 6);
        equipmentFieldsWrap.add(equipmentButtonsWrap, gridBagConstraints);

        equipmentFormWrap.add(equipmentFieldsWrap, java.awt.BorderLayout.PAGE_START);
        equipmentFieldsWrap.getAccessibleContext().setAccessibleName("");

        equipmentWrap.add(equipmentFormWrap, java.awt.BorderLayout.PAGE_END);
        equipmentFormWrap.getAccessibleContext().setAccessibleName("Equipment Credentials");
        equipmentFormWrap.getAccessibleContext().setAccessibleDescription("Equipment Credentials");

        tabStrip.addTab("Equipment Inventory", equipmentWrap);

        problemWrap.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        problemWrap.setLayout(new java.awt.BorderLayout(10, 0));

        problemLeftWrap.setLayout(new java.awt.BorderLayout());

        problemSearchWrap.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        problemSearchTag.setText(" Search:");
        problemSearchWrap.add(problemSearchTag);

        fpFindInput.setColumns(14);
        problemSearchWrap.add(fpFindInput);

        fpFindBtn.setText("Search");
        fpFindBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                fpFindBtnActionPerformed(evt);
            }
        });
        problemSearchWrap.add(fpFindBtn);

        fpListAllBtn.setText("Reset");
        fpListAllBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                fpListAllBtnActionPerformed(evt);
            }
        });
        problemSearchWrap.add(fpListAllBtn);

        problemLeftWrap.add(problemSearchWrap, java.awt.BorderLayout.PAGE_START);

        fpGrid.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Issue ID", "Reported By", "Facility Area", "Description", "Reported Date", "Status", "Remarks"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        problemScroll.setViewportView(fpGrid);

        problemLeftWrap.add(problemScroll, java.awt.BorderLayout.CENTER);

        problemWrap.add(problemLeftWrap, java.awt.BorderLayout.CENTER);

        problemFormWrap.setLayout(new java.awt.BorderLayout());

        problemFieldsWrap.setLayout(new java.awt.GridBagLayout());

        issueIdTag.setText("Issue ID");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        problemFieldsWrap.add(issueIdTag, gridBagConstraints);

        fpIdInput.setEditable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        problemFieldsWrap.add(fpIdInput, gridBagConstraints);

        reportedByTag.setText("Reported By");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        problemFieldsWrap.add(reportedByTag, gridBagConstraints);

        fpReporterInput.setEditable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        problemFieldsWrap.add(fpReporterInput, gridBagConstraints);

        facilityAreaTag.setText("Facility Area");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        problemFieldsWrap.add(facilityAreaTag, gridBagConstraints);

        fpAreaInput.setEditable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        problemFieldsWrap.add(fpAreaInput, gridBagConstraints);

        descriptionTag.setText("Description");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        problemFieldsWrap.add(descriptionTag, gridBagConstraints);

        fpDetailArea.setEditable(false);
        fpDetailArea.setColumns(15);
        fpDetailArea.setLineWrap(true);
        fpDetailArea.setRows(3);
        fpDetailArea.setWrapStyleWord(true);
        descriptionScroll.setViewportView(fpDetailArea);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        problemFieldsWrap.add(descriptionScroll, gridBagConstraints);

        reportedDateTag.setText("Reported Date");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        problemFieldsWrap.add(reportedDateTag, gridBagConstraints);

        fpDateInput.setEditable(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        problemFieldsWrap.add(fpDateInput, gridBagConstraints);

        issueStatusTag.setText("Status *");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        problemFieldsWrap.add(issueStatusTag, gridBagConstraints);

        fpStatusCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Reported", "In Progress", "Resolved" }));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        problemFieldsWrap.add(fpStatusCombo, gridBagConstraints);

        remarksTag.setText("Officer Remarks");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        problemFieldsWrap.add(remarksTag, gridBagConstraints);

        fpNoteArea.setColumns(15);
        fpNoteArea.setLineWrap(true);
        fpNoteArea.setRows(3);
        fpNoteArea.setWrapStyleWord(true);
        remarksScroll.setViewportView(fpNoteArea);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 6, 4, 6);
        problemFieldsWrap.add(remarksScroll, gridBagConstraints);

        problemButtonsWrap.setLayout(new java.awt.GridLayout(1, 2, 8, 8));

        fpSaveBtn.setText("Update");
        fpSaveBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                fpSaveBtnActionPerformed(evt);
            }
        });
        problemButtonsWrap.add(fpSaveBtn);

        fpResetBtn.setText("Clear Selection");
        fpResetBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                fpResetBtnActionPerformed(evt);
            }
        });
        problemButtonsWrap.add(fpResetBtn);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(14, 6, 6, 6);
        problemFieldsWrap.add(problemButtonsWrap, gridBagConstraints);

        problemFormWrap.add(problemFieldsWrap, java.awt.BorderLayout.PAGE_START);

        problemWrap.add(problemFormWrap, java.awt.BorderLayout.PAGE_END);

        tabStrip.addTab("Facility Problems", problemWrap);

        stockWrap.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        stockWrap.setLayout(new java.awt.BorderLayout(0, 8));

        stockFilterWrap.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        stockFilterTag.setText("Stock:");
        stockFilterWrap.add(stockFilterTag);

        stFilterCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "In Stock", "Out of Stock" }));
        stFilterCombo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                stFilterComboActionPerformed(evt);
            }
        });
        stockFilterWrap.add(stFilterCombo);

        stockSearchTag.setText(" Search:");
        stockFilterWrap.add(stockSearchTag);

        stFindInput.setColumns(18);
        stockFilterWrap.add(stFindInput);

        stFindBtn.setText("Search");
        stFindBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                stFindBtnActionPerformed(evt);
            }
        });
        stockFilterWrap.add(stFindBtn);

        stResetBtn.setText("Reset");
        stResetBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                stResetBtnActionPerformed(evt);
            }
        });
        stockFilterWrap.add(stResetBtn);

        stockWrap.add(stockFilterWrap, java.awt.BorderLayout.PAGE_START);

        stGrid.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Equipment ID", "Equipment Name", "Total Units", "Available", "In Use", "Under Repair", "Good", "Worn", "Damaged"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        stockScroll.setViewportView(stGrid);

        stockWrap.add(stockScroll, java.awt.BorderLayout.CENTER);

        tabStrip.addTab("Stock Report", stockWrap);

        getContentPane().add(tabStrip, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void eqAddBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_eqAddBtnActionPerformed
        String name = eqNameInput.getText().trim();
        if (!eqNameOk(name)) {
            return;
        }
        try {
            List<Equipment> units = Equipment.fetchAll();
            Equipment sameKind = Equipment.lookupName(units, name);
            String code = sameKind == null ? Equipment.issueEquipmentCode(units) : sameKind.getEquipmentId();
            String label = sameKind == null ? name : sameKind.getEquipmentName();
            Equipment unit = new Equipment(Equipment.issueUnitCode(units, code), code, label,
                    (String) eqConditionCombo.getSelectedItem(), (String) eqStateCombo.getSelectedItem());
            units.add(unit);
            Equipment.persist(units);
            JOptionPane.showMessageDialog(this, "Added " + unit.getUnitId() + " (" + label + ").");
            blankEqForm();
            fillEqGrid(eqFindInput.getText());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Equipment could not be saved: " + ex.getMessage(), "Facilities Officer", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_eqAddBtnActionPerformed

    private void eqSaveBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_eqSaveBtnActionPerformed
        String code = eqUnitInput.getText();
        String name = eqNameInput.getText().trim();
        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Choose a unit in the table before updating.", "Facilities Officer", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!eqNameOk(name)) {
            return;
        }
        try {
            List<Equipment> units = Equipment.fetchAll();
            Equipment unit = Equipment.lookupUnit(units, code);
            if (unit == null) {
                JOptionPane.showMessageDialog(this, "That unit no longer exists.", "Facilities Officer", JOptionPane.WARNING_MESSAGE);
                blankEqForm();
                fillEqGrid("");
                return;
            }
            Equipment clash = Equipment.lookupName(units, name);
            if (clash != null && !clash.getEquipmentId().equals(unit.getEquipmentId())) {
                JOptionPane.showMessageDialog(this, "\"" + name + "\" already belongs to " + clash.getEquipmentId() + ".", "Facilities Officer", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String condition = (String) eqConditionCombo.getSelectedItem();
            String status = (String) eqStateCombo.getSelectedItem();
            if (name.equals(unit.getEquipmentName()) && condition.equals(unit.getUnitCondition()) && status.equals(unit.getAvailabilityStatus())) {
                JOptionPane.showMessageDialog(this, "No changes to save.");
                return;
            }
            for (Equipment item : units) {
                if (unit.getEquipmentId().equals(item.getEquipmentId())) {
                    item.setEquipmentName(name);
                }
            }
            unit.setUnitCondition(condition);
            unit.setAvailabilityStatus(status);
            Equipment.persist(units);
            JOptionPane.showMessageDialog(this, code + " saved.");
            blankEqForm();
            fillEqGrid(eqFindInput.getText());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Equipment could not be saved: " + ex.getMessage(), "Facilities Officer", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_eqSaveBtnActionPerformed

    private void eqRemoveBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_eqRemoveBtnActionPerformed
        String code = eqUnitInput.getText();
        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Choose a unit in the table before deleting.", "Facilities Officer", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this, "Remove " + code + " from the inventory?", "Delete unit", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            List<Equipment> units = Equipment.fetchAll();
            Equipment unit = Equipment.lookupUnit(units, code);
            if (unit == null) {
                JOptionPane.showMessageDialog(this, "That unit no longer exists.", "Facilities Officer", JOptionPane.WARNING_MESSAGE);
            } else if (unit.busy()) {
                JOptionPane.showMessageDialog(this, code + " is in use and cannot be removed.", "Facilities Officer", JOptionPane.WARNING_MESSAGE);
                return;
            } else {
                units.remove(unit);
                Equipment.persist(units);
                JOptionPane.showMessageDialog(this, code + " removed.");
            }
            blankEqForm();
            fillEqGrid(eqFindInput.getText());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Equipment could not be saved: " + ex.getMessage(), "Facilities Officer", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_eqRemoveBtnActionPerformed

    private void eqResetBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_eqResetBtnActionPerformed
        blankEqForm();
    }//GEN-LAST:event_eqResetBtnActionPerformed

    private void eqFindBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_eqFindBtnActionPerformed
        fillEqGrid(eqFindInput.getText());
        blankEqForm();
        if (eqGrid.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Nothing matches \"" + eqFindInput.getText().trim() + "\".");
        }
    }//GEN-LAST:event_eqFindBtnActionPerformed

    private void eqListAllBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_eqListAllBtnActionPerformed
        eqFindInput.setText("");
        fillEqGrid("");
        blankEqForm();
    }//GEN-LAST:event_eqListAllBtnActionPerformed

    private void fpSaveBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_fpSaveBtnActionPerformed
        String code = fpIdInput.getText();
        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Choose an issue in the table first.", "Facilities Officer", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String status = (String) fpStatusCombo.getSelectedItem();
        String note = fpNoteArea.getText().trim();
        if ("Resolved".equals(status) && note.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Write a remark explaining the fix before marking it Resolved.", "Facilities Officer", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (note.length() > 100) {
            JOptionPane.showMessageDialog(this, "Remarks must be 100 characters or fewer.", "Facilities Officer", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            List<FacilityProblem> issues = FacilityProblem.readAll();
            FacilityProblem issue = FacilityProblem.findIssueId(issues, code);
            if (issue == null) {
                JOptionPane.showMessageDialog(this, "That issue no longer exists.", "Facilities Officer", JOptionPane.WARNING_MESSAGE);
                blankFpForm();
                fillFpGrid();
                return;
            }
            issue.setIssueStatus(status);
            issue.setOfficerRemarks(note.isEmpty() ? "-" : note);
            FacilityProblem.saveAll(issues);
            JOptionPane.showMessageDialog(this, code + " is now " + status + ".");
            blankFpForm();
            fillFpGrid();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Facility problem could not be saved: " + ex.getMessage(), "Facilities Officer", JOptionPane.WARNING_MESSAGE);
        }
    }//GEN-LAST:event_fpSaveBtnActionPerformed

    private void fpResetBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_fpResetBtnActionPerformed
        blankFpForm();
    }//GEN-LAST:event_fpResetBtnActionPerformed

    private void fpFindBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_fpFindBtnActionPerformed
        fillFpGrid();
        blankFpForm();
    }//GEN-LAST:event_fpFindBtnActionPerformed

    private void fpListAllBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_fpListAllBtnActionPerformed
        fpFindInput.setText("");
        fillFpGrid();
        blankFpForm();
    }//GEN-LAST:event_fpListAllBtnActionPerformed

    private void stFilterComboActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_stFilterComboActionPerformed
        fillStGrid();
    }//GEN-LAST:event_stFilterComboActionPerformed

    private void stFindBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_stFindBtnActionPerformed
        fillStGrid();
    }//GEN-LAST:event_stFindBtnActionPerformed

    private void stResetBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_stResetBtnActionPerformed
        stFindInput.setText("");
        stFilterCombo.setSelectedIndex(0);
        fillStGrid();
    }//GEN-LAST:event_stResetBtnActionPerformed

    private void profileBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_profileBtnActionPerformed
        openProfile();
    }//GEN-LAST:event_profileBtnActionPerformed

    private void signOutBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_signOutBtnActionPerformed
        if (JOptionPane.showConfirmDialog(this, "Sign out now?", "Logout", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            dispose();
            new login().setVisible(true);
        }
    }//GEN-LAST:event_signOutBtnActionPerformed

    private void tabStripStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_tabStripStateChanged
        switch (tabStrip.getSelectedIndex()) {
            case 0:
                fillEqGrid(eqFindInput.getText());
                break;
            case 1:
                fillFpGrid();
                break;
            default:
                fillStGrid();
        }
    }//GEN-LAST:event_tabStripStateChanged

    private class RowWatcher implements javax.swing.event.ListSelectionListener {

        private final boolean equipmentSide;

        RowWatcher(boolean equipmentSide) {
            this.equipmentSide = equipmentSide;
        }

        @Override
        public void valueChanged(javax.swing.event.ListSelectionEvent e) {
            if (e.getValueIsAdjusting()) {
                return;
            }
            if (equipmentSide) {
                eqRowChosen();
            } else {
                fpRowChosen();
            }
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel availabilityTag;
    private javax.swing.JLabel conditionTag;
    private javax.swing.JScrollPane descriptionScroll;
    private javax.swing.JLabel descriptionTag;
    private javax.swing.JButton eqAddBtn;
    private javax.swing.JTextField eqCodeInput;
    private javax.swing.JComboBox<String> eqConditionCombo;
    private javax.swing.JButton eqFindBtn;
    private javax.swing.JTextField eqFindInput;
    private javax.swing.JTable eqGrid;
    private javax.swing.JButton eqListAllBtn;
    private javax.swing.JTextField eqNameInput;
    private javax.swing.JButton eqRemoveBtn;
    private javax.swing.JButton eqResetBtn;
    private javax.swing.JButton eqSaveBtn;
    private javax.swing.JComboBox<String> eqStateCombo;
    private javax.swing.JTextField eqUnitInput;
    private javax.swing.JPanel equipmentButtonsWrap;
    private javax.swing.JPanel equipmentFieldsWrap;
    private javax.swing.JPanel equipmentFormWrap;
    private javax.swing.JLabel equipmentIdTag;
    private javax.swing.JPanel equipmentLeftWrap;
    private javax.swing.JLabel equipmentNameTag;
    private javax.swing.JScrollPane equipmentScroll;
    private javax.swing.JLabel equipmentSearchTag;
    private javax.swing.JPanel equipmentSearchWrap;
    private javax.swing.JPanel equipmentWrap;
    private javax.swing.JLabel facilityAreaTag;
    private javax.swing.JTextField fpAreaInput;
    private javax.swing.JTextField fpDateInput;
    private javax.swing.JTextArea fpDetailArea;
    private javax.swing.JButton fpFindBtn;
    private javax.swing.JTextField fpFindInput;
    private javax.swing.JTable fpGrid;
    private javax.swing.JTextField fpIdInput;
    private javax.swing.JButton fpListAllBtn;
    private javax.swing.JTextArea fpNoteArea;
    private javax.swing.JTextField fpReporterInput;
    private javax.swing.JButton fpResetBtn;
    private javax.swing.JButton fpSaveBtn;
    private javax.swing.JComboBox<String> fpStatusCombo;
    private javax.swing.JPanel headerRightWrap;
    private javax.swing.JPanel headerWrap;
    private javax.swing.JLabel headingTag;
    private javax.swing.JLabel issueIdTag;
    private javax.swing.JLabel issueStatusTag;
    private javax.swing.JPanel problemButtonsWrap;
    private javax.swing.JPanel problemFieldsWrap;
    private javax.swing.JPanel problemFormWrap;
    private javax.swing.JPanel problemLeftWrap;
    private javax.swing.JScrollPane problemScroll;
    private javax.swing.JLabel problemSearchTag;
    private javax.swing.JPanel problemSearchWrap;
    private javax.swing.JPanel problemWrap;
    private javax.swing.JScrollPane remarksScroll;
    private javax.swing.JLabel remarksTag;
    private javax.swing.JLabel reportedByTag;
    private javax.swing.JLabel reportedDateTag;
    private javax.swing.JButton profileBtn;
    private javax.swing.JButton signOutBtn;
    private javax.swing.JComboBox<String> stFilterCombo;
    private javax.swing.JButton stFindBtn;
    private javax.swing.JTextField stFindInput;
    private javax.swing.JTable stGrid;
    private javax.swing.JButton stResetBtn;
    private javax.swing.JLabel stockFilterTag;
    private javax.swing.JPanel stockFilterWrap;
    private javax.swing.JScrollPane stockScroll;
    private javax.swing.JLabel stockSearchTag;
    private javax.swing.JPanel stockWrap;
    private javax.swing.JTabbedPane tabStrip;
    private javax.swing.JLabel unitIdTag;
    // End of variables declaration//GEN-END:variables
}
