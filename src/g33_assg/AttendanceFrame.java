/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package g33_assg;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author NITRO
 */
public class AttendanceFrame extends JFrame{
    private final AttendanceService service = new AttendanceService(Paths.get("data"));
    private final JTextField bookingIdField = new JTextField(10);
    private final JComboBox<String> statusBox = new JComboBox<>(new String[]{"Present", "Absent", "Late"});
    private final JTextField recordedDateField = new JTextField(LocalDate.now().toString(), 10);
    private final JTextArea remarksArea = new JTextArea(2, 20);
    private final JTextField studentSearch = new JTextField(9);
    private final JTextField classSearch = new JTextField(8);
    private final JTextField instructorSearch = new JTextField(9);
    private final JTextField disciplineSearch = new JTextField(9);
    private final JTextField dateSearch = new JTextField(9);
    private final JComboBox<String> statusSearch = new JComboBox<>(new String[]{"", "Present", "Absent", "Late"});
    private final DefaultTableModel tableModel = new DefaultTableModel(new String[]{
        "Attendance ID", "Booking ID", "Student", "Class", "Instructor", "Discipline",
        "Status", "Recorded date", "Remarks"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private final JTextField reportFilterField = new JTextField(16);
    private final JLabel reportTitle = new JLabel("Choose a report option below.");
    private final DefaultTableModel reportModel = new DefaultTableModel(new String[]{
        "ID", "Student / Class", "Present", "Late", "Absent", "Attended", "Total"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable reportTable = new JTable(reportModel);
    private final JTextField rosterClassField = new JTextField(12);
    private final DefaultTableModel rosterModel = new DefaultTableModel(new String[]{
        "Booking ID", "Student ID", "Student name", "Attendance ID", "Status"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable rosterTable = new JTable(rosterModel);
    private final JTabbedPane tabs = new JTabbedPane();
    private String lastReport = "";
    private String lastRosterClass = "";
    private List<AttendanceService.AttendanceView> displayedRows;

    public AttendanceFrame() {
        super("Attendance Officer - Manage Class Attendance");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        tabs.addTab("Manage attendance", recordsPanel());
        tabs.addTab("Class roster", rosterPanel());
        tabs.addTab("Attendance report", reportPanel());
        tabs.addChangeListener(event -> {
            if (tabs.getSelectedIndex() == 1 && !lastRosterClass.isEmpty()) refreshRoster();
            if (tabs.getSelectedIndex() == 2) refreshReport();
        });
        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(event -> {
            new login().setVisible(true);
            dispose();
        });
        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        top.add(logoutButton);
        add(top, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(event -> loadSelectedRecord());
        setSize(1_120, 620);
        setLocationRelativeTo(null);
        refreshTable();
    }

    private JPanel rosterPanel() {
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(new JLabel("Class ID"));
        controls.add(rosterClassField);
        JButton viewButton = new JButton("View roster");
        viewButton.addActionListener(event -> {
            String classId = rosterClassField.getText().trim();
            if (classId.isEmpty()) {
                info("Enter a class ID first.");
                return;
            }
            lastRosterClass = classId;
            refreshRoster();
        });
        controls.add(viewButton);
        JLabel hint = new JLabel("Select an unrecorded booking to add attendance.");
        rosterTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        rosterTable.getSelectionModel().addListSelectionListener(event -> {
            if (event.getValueIsAdjusting()) return;
            int row = rosterTable.getSelectedRow();
            if (row < 0) return;
            String attendanceId = String.valueOf(rosterModel.getValueAt(row, 3));
            if (!attendanceId.isEmpty()) {
                hint.setText("Attendance already recorded: " + attendanceId + ". Update it on Manage attendance.");
                return;
            }
            clearForm();
            bookingIdField.setText(String.valueOf(rosterModel.getValueAt(row, 0)));
            hint.setText("Booking selected. Open Manage attendance to add its record.");
        });
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.add(controls, BorderLayout.NORTH);
        panel.add(new JScrollPane(rosterTable), BorderLayout.CENTER);
        panel.add(hint, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshRoster() {
        try {
            List<AttendanceService.RosterItem> rows = service.viewRoster(lastRosterClass);
            rosterModel.setRowCount(0);
            for (AttendanceService.RosterItem row : rows) {
                rosterModel.addRow(new Object[]{row.getBookingId(), row.getStudentId(),
                    row.getStudentName(), row.getAttendanceId(), row.getAttendanceStatus()});
            }
            if (rows.isEmpty()) info("No non-cancelled bookings found for this class ID.");
        } catch (IOException | IllegalArgumentException error) {
            error(error);
        }
    }

    private JPanel recordsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.add(recordPanel(), BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(searchPanel(), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel reportPanel() {
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.setBorder(BorderFactory.createTitledBorder("Attendance report"));
        JButton byStudentButton = new JButton("Report by student");
        JButton byClassButton = new JButton("Report by class");
        JButton refreshButton = new JButton("Refresh report");
        controls.add(new JLabel("Search student / class"));
        controls.add(reportFilterField);
        controls.add(byStudentButton);
        controls.add(byClassButton);
        controls.add(refreshButton);
        byStudentButton.addActionListener(event -> { lastReport = "student"; refreshReport(); });
        byClassButton.addActionListener(event -> { lastReport = "class"; refreshReport(); });
        refreshButton.addActionListener(event -> refreshReport());

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.add(controls, BorderLayout.NORTH);
        panel.add(new JScrollPane(reportTable), BorderLayout.CENTER);
        panel.add(reportTitle, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel recordPanel() {
        JPanel form = new JPanel(new GridLayout(2, 4, 6, 6));
        form.setBorder(BorderFactory.createTitledBorder("Add or update attendance"));
        form.add(new JLabel("Booking ID"));
        form.add(new JLabel("Status"));
        form.add(new JLabel("Recorded date (yyyy-MM-dd)"));
        form.add(new JLabel("Remarks"));
        form.add(bookingIdField);
        form.add(statusBox);
        form.add(recordedDateField);
        form.add(new JScrollPane(remarksArea));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add record");
        JButton updateButton = new JButton("Update selected");
        JButton clearButton = new JButton("Clear form");
        addButton.addActionListener(event -> addRecord());
        updateButton.addActionListener(event -> updateRecord());
        clearButton.addActionListener(event -> clearForm());
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(clearButton);

        JPanel container = new JPanel(new BorderLayout());
        container.add(form, BorderLayout.CENTER);
        container.add(buttons, BorderLayout.SOUTH);
        return container;
    }

    private JPanel searchPanel() {
        JPanel fields = new JPanel(new GridLayout(2, 6, 6, 4));
        fields.setBorder(BorderFactory.createTitledBorder("Search attendance records"));
        fields.add(new JLabel("Student (ID/name)"));
        fields.add(new JLabel("Class ID"));
        fields.add(new JLabel("Instructor (ID/name)"));
        fields.add(new JLabel("Discipline"));
        fields.add(new JLabel("Recorded date"));
        fields.add(new JLabel("Status"));
        fields.add(studentSearch);
        fields.add(classSearch);
        fields.add(instructorSearch);
        fields.add(disciplineSearch);
        fields.add(dateSearch);
        fields.add(statusSearch);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton searchButton = new JButton("Search");
        JButton viewAllButton = new JButton("View all");
        searchButton.addActionListener(event -> search());
        viewAllButton.addActionListener(event -> {
            clearSearch();
            refreshTable();
        });
        buttons.add(searchButton);
        buttons.add(viewAllButton);

        JPanel container = new JPanel(new BorderLayout());
        container.add(fields, BorderLayout.CENTER);
        container.add(buttons, BorderLayout.SOUTH);
        return container;
    }

    private void addRecord() {
        try {
            service.add(bookingIdField.getText(), (String) statusBox.getSelectedItem(),
                    recordedDateField.getText(), remarksArea.getText());
            clearForm();
            refreshTable();
            info("Attendance record added.");
        } catch (IOException | IllegalArgumentException error) {
            error(error);
        }
    }

    private void updateRecord() {
        AttendanceService.AttendanceView selected = selectedRow();
        if (selected == null) {
            info("Select an attendance record in the table first.");
            return;
        }
        try {
            service.update(selected.getAttendanceId(), (String) statusBox.getSelectedItem(),
                    recordedDateField.getText(), remarksArea.getText());
            refreshTable();
            info("Attendance record updated.");
        } catch (IOException | IllegalArgumentException error) {
            error(error);
        }
    }

    private void search() {
        AttendanceSearch criteria = new AttendanceSearch();
        criteria.setStudent(studentSearch.getText());
        criteria.setClassId(classSearch.getText());
        criteria.setInstructor(instructorSearch.getText());
        criteria.setDiscipline(disciplineSearch.getText());
        criteria.setRecordedDate(dateSearch.getText());
        criteria.setAttendanceStatus((String) statusSearch.getSelectedItem());
        try {
            showRows(service.search(criteria));
        } catch (IOException error) {
            error(error);
        }
    }

    private void refreshTable() {
        try {
            showRows(service.search(new AttendanceSearch()));
        } catch (IOException error) {
            error(error);
        }
    }

    private void showStudentReport() {
        try {
            reportModel.setColumnIdentifiers(new String[]{"Student ID", "Student Name",
                "Present", "Late", "Absent", "Attended", "Total"});
            showReportRows(service.reportByStudent(), "Attendance report by student");
        } catch (IOException error) {
            error(error);
        }
    }

    private void refreshReport() {
        if ("student".equals(lastReport)) showStudentReport();
        else if ("class".equals(lastReport)) showClassReport();
        else reportTitle.setText("Choose Report by student or Report by class.");
    }

    private void showClassReport() {
        try {
            reportModel.setColumnIdentifiers(new String[]{"Class ID", "Discipline",
                "Present", "Late", "Absent", "Attended", "Total"});
            showReportRows(service.reportByClass(), "Attendance report by class");
        } catch (IOException error) {
            error(error);
        }
    }

    private void showReportRows(List<AttendanceService.AttendanceSummary> summaries, String title) {
        String filter = reportFilterField.getText().trim().toLowerCase();
        reportModel.setRowCount(0);
        for (AttendanceService.AttendanceSummary summary : summaries) {
            String searchable = (summary.getGroupId() + " " + summary.getGroupName()).toLowerCase();
            if (!filter.isEmpty() && !searchable.contains(filter)) continue;
            reportModel.addRow(new Object[]{summary.getGroupId(), summary.getGroupName(),
                summary.getPresent(), summary.getLate(), summary.getAbsent(),
                summary.getAttended(), summary.getTotal()});
        }
        reportTitle.setText(title + " | Present + Late = Attended");
    }

    private void showRows(List<AttendanceService.AttendanceView> rows) {
        displayedRows = rows;
        tableModel.setRowCount(0);
        for (AttendanceService.AttendanceView row : rows) {
            tableModel.addRow(new Object[]{row.getAttendanceId(), row.getBookingId(),
                row.getStudentId() + " - " + row.getStudentName(), row.getClassId(),
                row.getInstructorId() + " - " + row.getInstructorName(), row.getDiscipline(),
                row.getAttendanceStatus(), row.getRecordedDate(), row.getRemarks()});
        }
    }

    private AttendanceService.AttendanceView selectedRow() {
        int row = table.getSelectedRow();
        return row < 0 || displayedRows == null ? null : displayedRows.get(row);
    }

    private void loadSelectedRecord() {
        if (table.getSelectionModel().getValueIsAdjusting()) return;
        AttendanceService.AttendanceView selected = selectedRow();
        if (selected == null) return;
        bookingIdField.setText(selected.getBookingId());
        bookingIdField.setEditable(false); // booking links must not be changed after creation
        statusBox.setSelectedItem(selected.getAttendanceStatus());
        recordedDateField.setText(selected.getRecordedDate());
        remarksArea.setText(selected.getRemarks());
    }

    private void clearForm() {
        table.clearSelection();
        bookingIdField.setText("");
        bookingIdField.setEditable(true);
        statusBox.setSelectedIndex(0);
        recordedDateField.setText(LocalDate.now().toString());
        remarksArea.setText("");
    }

    private void clearSearch() {
        studentSearch.setText("");
        classSearch.setText("");
        instructorSearch.setText("");
        disciplineSearch.setText("");
        dateSearch.setText("");
        statusSearch.setSelectedIndex(0);
    }

    private void info(String message) {
        JOptionPane.showMessageDialog(this, message, "Attendance", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(Exception error) {
        JOptionPane.showMessageDialog(this, error.getMessage(), "Attendance error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new AttendanceFrame().setVisible(true));
    }
}


