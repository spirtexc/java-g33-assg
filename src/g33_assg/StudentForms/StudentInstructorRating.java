/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package g33_assg.StudentForms;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import static g33_assg.StudentForms.LoadTables.fileAtt;
import static g33_assg.StudentForms.LoadTables.fileBooking;
import static g33_assg.StudentForms.LoadTables.fileClasses;
import javax.swing.JOptionPane;
import java.io.*;
import g33_assg.login;
import java.util.ArrayList;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
/**
 *
 * @author DELL
 */
public class StudentInstructorRating extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(StudentInstructorRating.class.getName());
    LoadTables tables = new LoadTables();
    private final String fullName, id;
    
    private final Map<String, String> attendanceIdByClassId = new HashMap<>();
    
    
    /**
     * Creates new form NewJFrame
     */
    public StudentInstructorRating(String fullName, String id) {
        initComponents();
        this.id = id;
        this.fullName = fullName;
        try
            {
                setTableModel(tables.loadRatingOwn(txtSearch.getText(), "All", id)); 
                loadAvailableRating();
            }
        catch (IOException e) {JOptionPane.showMessageDialog(this, e.getMessage(), "Could not load rating table", JOptionPane.ERROR_MESSAGE);}    
        

        txtSearch.getDocument().addDocumentListener(new DocumentListener() 
        {
            private void updateFilter() 
            {
                new LoadTables().applySearchFilter(txtSearch.getText(), tblRating);
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                updateFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateFilter();
                }
        });
        
    }
    
    private void setTableModel(TableModel model) 
    {
        tblRating.setModel(model);
        new LoadTables().applySearchFilter(txtSearch.getText(), tblRating);
    }
    
    public void loadAvailableRating() throws IOException
    { 
        cmbRate.removeAllItems();
        attendanceIdByClassId.clear();

        ObjectMapper mapper = new ObjectMapper();
        List<LoadTables.ClassBooked> bookings = mapper.readValue(
            fileBooking.toFile(),
            new TypeReference<List<LoadTables.ClassBooked>>() {}
        );
        List<LoadTables.AttendanceRecord> attendanceRecords = mapper.readValue(
            fileAtt.toFile(),
            new TypeReference<List<LoadTables.AttendanceRecord>>() {}
        );

        Map<String, LoadTables.ClassBooked> bookingById = new HashMap<>();
        for (LoadTables.ClassBooked booking : bookings) {
            bookingById.put(booking.bookingId(), booking);
        }

        for (LoadTables.AttendanceRecord attendance : attendanceRecords) {
            LoadTables.ClassBooked booking = bookingById.get(attendance.bookingId());

            if (booking == null || !id.equals(booking.studentId())) {
                continue;
            }

            String status = attendance.attendanceStatus();
            if (!status.equalsIgnoreCase("Present")
                    && !status.equalsIgnoreCase("Late")) {
                continue;
            }

            if (!attendanceIdByClassId.containsKey(booking.classId())) {
                cmbRate.addItem(booking.classId());
                attendanceIdByClassId.put(booking.classId(), attendance.attendanceId());
            }
        }
    }
    
    public void setCurrentRatingTable() throws IOException
    {
        String[] columnNames = 
        {
            "Class ID", "Instructor ID", "Discipline", "Date",
            "Start time", "Capacity", "Fee", "Status"
        };

        DefaultTableModel model = new DefaultTableModel(columnNames, 0) 
        {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        Object selected = cmbRate.getSelectedItem();

        if (selected != null && !selected.toString().isBlank()) 
        {
            String classId = selected.toString();

            ObjectMapper mapper = new ObjectMapper();
            List<LoadTables.Classes> classes = mapper.readValue(
                fileClasses.toFile(),
                new TypeReference<List<LoadTables.Classes>>() {}
            );

            for (LoadTables.Classes c : classes) 
            {
                if (c.classId().equals(classId)) 
                {
                    model.addRow(new Object[] 
                    {
                        c.classId(), c.instructorId(), c.discipline(),
                        c.scheduleDate(), c.startTime(), c.capacity(),
                        c.fee(), c.classStatus()
                    });
                    break;
                }
            }
        }

        tblCurrentRating.setModel(model);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel2 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblRating = new javax.swing.JTable();
        tbtnChangeState = new javax.swing.JToggleButton();
        jLabel3 = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        panelAddRating = new javax.swing.JPanel();
        cmbRate = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        txtComment = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        cmbScore = new javax.swing.JComboBox<>();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblCurrentRating = new javax.swing.JTable();
        btnConfirm = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();

        jLabel2.setText("jLabel2");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("Instructor Ratings");

        tblRating.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tblRating);

        tbtnChangeState.setText("See own");
        tbtnChangeState.addActionListener(this::tbtnChangeStateActionPerformed);

        jLabel3.setText("Search Ratings: ");

        txtSearch.setText("                         ");
        txtSearch.addActionListener(this::txtSearchActionPerformed);

        cmbRate.addActionListener(this::cmbRateActionPerformed);

        jLabel5.setText("Comment: ");

        txtComment.addActionListener(this::txtCommentActionPerformed);

        jLabel6.setText("Score: ");

        cmbScore.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "0", "1", "2", "3", "4", "5" }));

        tblCurrentRating.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane2.setViewportView(tblCurrentRating);

        btnConfirm.setText("Confirm");
        btnConfirm.addActionListener(this::btnConfirmActionPerformed);

        jLabel4.setText("Class to Rate: ");

        javax.swing.GroupLayout panelAddRatingLayout = new javax.swing.GroupLayout(panelAddRating);
        panelAddRating.setLayout(panelAddRatingLayout);
        panelAddRatingLayout.setHorizontalGroup(
            panelAddRatingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelAddRatingLayout.createSequentialGroup()
                .addGroup(panelAddRatingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelAddRatingLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnConfirm))
                    .addGroup(panelAddRatingLayout.createSequentialGroup()
                        .addGroup(panelAddRatingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panelAddRatingLayout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jLabel6)
                                .addGap(45, 45, 45)
                                .addComponent(cmbScore, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(panelAddRatingLayout.createSequentialGroup()
                                .addComponent(jLabel4)
                                .addGap(18, 18, 18)
                                .addComponent(cmbRate, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(panelAddRatingLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5)
                .addGap(18, 18, 18)
                .addComponent(txtComment, javax.swing.GroupLayout.PREFERRED_SIZE, 691, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(8, Short.MAX_VALUE))
        );
        panelAddRatingLayout.setVerticalGroup(
            panelAddRatingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelAddRatingLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelAddRatingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbRate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(panelAddRatingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(cmbScore, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(panelAddRatingLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txtComment, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(btnConfirm)
                .addContainerGap(182, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelAddRating, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel3)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(40, 40, 40)
                                .addComponent(tbtnChangeState)))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(tbtnChangeState))
                .addGap(18, 18, 18)
                .addComponent(panelAddRating, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(51, 51, 51))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void tbtnChangeStateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tbtnChangeStateActionPerformed
        // TODO add your handling code here:
        if (tbtnChangeState.isSelected())
        {
            try
            {
                setTableModel(tables.loadRatingOwn(txtSearch.getText(), "", id)); 
            }
            catch (IOException e) {}           
            tbtnChangeState.setText("See all");
        }
        else
        {
            try
            {
                setTableModel(tables.loadRatingOwn(txtSearch.getText(), "All", id)); 
            }
            catch (IOException e) 
            {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Could not load table", JOptionPane.ERROR_MESSAGE);
            }            
            tbtnChangeState.setText("See own");
        }       
    }//GEN-LAST:event_tbtnChangeStateActionPerformed

    private void txtSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSearchActionPerformed

    private void txtCommentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCommentActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCommentActionPerformed

    private void cmbRateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbRateActionPerformed
        // TODO add your handling code here:
        try {setCurrentRatingTable();} catch (IOException e) {}
    }//GEN-LAST:event_cmbRateActionPerformed

    private void btnConfirmActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConfirmActionPerformed
        // TODO add your handling code here:
        Object selected = cmbRate.getSelectedItem();
        if (selected == null) 
        {
            JOptionPane.showMessageDialog(this, "Select a class first.");
            return;
        }

        String classId = selected.toString();
        String comment = txtComment.getText().trim();

        try 
        {
            int score = Integer.parseInt(cmbScore.getSelectedItem().toString());
            ObjectMapper mapper = new ObjectMapper();

            List<LoadTables.ClassBooked> bookings = mapper.readValue(LoadTables.fileBooking.toFile(),new TypeReference<List<LoadTables.ClassBooked>>() {});
            List<LoadTables.AttendanceRecord> attendanceRecords = mapper.readValue(LoadTables.fileAtt.toFile(),new TypeReference<List<LoadTables.AttendanceRecord>>() {});
            List<LoadTables.Rating> ratings = mapper.readValue(LoadTables.fileRating.toFile(),new TypeReference<List<LoadTables.Rating>>() {});

            String attendanceId = null;

            for (LoadTables.AttendanceRecord attendance : attendanceRecords) 
            {
                for (LoadTables.ClassBooked booking : bookings) {
                    if (attendance.bookingId().equals(booking.bookingId()) && booking.studentId().equals(id) && booking.classId().equals(classId)) 
                    {
                        attendanceId = attendance.attendanceId();
                        break;
                    }
                }
                if (attendanceId != null) 
                {
                    break;
                }
            }

            if (attendanceId == null) 
            {
                JOptionPane.showMessageDialog(this, "Could not find attendance for this class.");
                return;
            }

            for (LoadTables.Rating rating : ratings) 
            {
                if (attendanceId.equals(rating.attendanceId())) 
                {
                    JOptionPane.showMessageDialog(this, "This class has already been rated.");
                    return;
                }
            }

            int nextNumber = 1;
            for (LoadTables.Rating rating : ratings) 
            {
                String existingId = rating.ratingId();
                if (existingId != null && existingId.startsWith("RAT")) 
                {
                    nextNumber = Math.max(
                        nextNumber,
                        Integer.parseInt(existingId.substring(3)) + 1
                    );
                }
            }

            String ratingId = String.format("RAT%03d", nextNumber);
            String ratingDate = java.time.LocalDate.now().toString();

            ratings.add(new LoadTables.Rating(ratingId, attendanceId, score, comment, ratingDate));

            mapper.writerWithDefaultPrettyPrinter().writeValue(LoadTables.fileRating.toFile(), ratings);

            setTableModel(LoadTables.loadRatingOwn("", "All", id));
            loadAvailableRating();

            JOptionPane.showMessageDialog(this, "Rating saved.");
        } 
        catch (IOException | NumberFormatException e) 
        {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Could not save rating", JOptionPane.ERROR_MESSAGE);
        }
        
    }//GEN-LAST:event_btnConfirmActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnConfirm;
    private javax.swing.JComboBox<String> cmbRate;
    private javax.swing.JComboBox<String> cmbScore;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JPanel panelAddRating;
    private javax.swing.JTable tblCurrentRating;
    private javax.swing.JTable tblRating;
    private javax.swing.JToggleButton tbtnChangeState;
    private javax.swing.JTextField txtComment;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
