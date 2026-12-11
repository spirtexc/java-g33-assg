/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package g33_assg.StudentForms;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import static g33_assg.StudentForms.LoadTables.fileBooking;
import static g33_assg.StudentForms.LoadTables.fileClasses;
import static g33_assg.StudentForms.LoadTables.filePayment;
import java.io.*;
import javax.swing.JOptionPane;
import java.util.List;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableModel;
import javax.swing.table.DefaultTableModel;
import java.util.ArrayList;
/**
 *
 * @author DELL
 */
public class StudentBookClass extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(StudentBookClass.class.getName());
    private final String id;
    LoadTables tables = new LoadTables();
    private final ArrayList<String> bookedClassIds = new ArrayList<>();

    /**
     * Creates new form StudentBookClass
     * @param name
     * @param id
     */
    public StudentBookClass(String name, String id) 
    {
        initComponents();
        this.id = id;

        try
        {
            setClassesTableModel(tables.loadClass("All"));
            loadAvailableBooking();
        }
        catch (IOException e)
        {
            
        }
        
        txtSearch.getDocument().addDocumentListener(new DocumentListener() 
        {
            private void updateFilter() 
            {
                new LoadTables().applySearchFilter(txtSearch.getText(), tblClasses);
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
    
    public void loadAvailableBooking() throws IOException
    {
        cmbBook.removeAllItems();
        bookedClassIds.clear();

        String[] columnNames = new String[] {"Class ID", "Instructor ID", "Discipline", "Date", "Start time", "Capacity", "Fee", "Status"};
        ObjectMapper map = new ObjectMapper();
        List<LoadTables.Classes> classes = map.readValue(fileClasses.toFile(), new TypeReference<List<LoadTables.Classes>>() {});
        List<LoadTables.ClassBooked> booked = map.readValue(fileBooking.toFile(), new TypeReference<List<LoadTables.ClassBooked>>() {});

        DefaultTableModel model = new DefaultTableModel(columnNames,0)
        {
            @Override
            public boolean isCellEditable(int row, int column) 
            {
                return false;
            }
        };

        ArrayList<String> addedId = new ArrayList<>();
        
        for (LoadTables.ClassBooked c : booked) 
        {
            if (c.studentId().equals(id) && !"Cancelled".equals(c.bookingStatus()))
            {
                if (!addedId.contains(c.classId()))
                {
                    addedId.add(c.classId());
                    bookedClassIds.add(c.classId());
                }
            }
        }

        if (changeTable.isSelected())
        {
            for (String classId : bookedClassIds)
            {
                cmbBook.addItem(classId);
            }
        }
        else
        {
            for (LoadTables.Classes c : classes)
            {
                if (!c.classStatus().equals("Cancelled") && !addedId.contains(c.classId()))
                {
                    cmbBook.addItem(c.classId());
                }
            }
        }
    }
    
    public void loadCurrentBooking() throws IOException
    {
        Object selected = cmbBook.getSelectedItem();
        if (selected == null)
        {
            clearCurrentBooking();
            return;
        }
        
        String[] columnNames = new String[] {"Class ID", "Instructor ID", "Discipline", "Date", "Start time", "Capacity", "Fee", "Status"};
        ObjectMapper map = new ObjectMapper();
        List<LoadTables.Classes> classes = map.readValue(fileClasses.toFile(), new TypeReference<List<LoadTables.Classes>>() {});
        DefaultTableModel model = new DefaultTableModel(columnNames,0)
        {
            @Override
            public boolean isCellEditable(int row, int column) 
            {
                return false;
            }
        };
        
        for (LoadTables.Classes c : classes)
        {
            if (c.classId().equals(selected))
            {
                model.addRow(new Object[] 
                {
                    c.classId(), c.instructorId(), c.discipline(), c.scheduleDate(), c.startTime(), c.capacity(), c.fee(), c.classStatus()
                });
            }
        }
        tblCurrentBooking.setModel(model);
    }

    private void clearCurrentBooking() 
    {
        tblCurrentBooking.setModel(new DefaultTableModel(
            new Object[] 
            {
                "Class ID", "Instructor ID", "Discipline", "Date", "Start time", "Capacity", "Fee", "Status"
            },
            0
        ));
        
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblClasses = new javax.swing.JTable();
        changeTable = new javax.swing.JToggleButton();
        jLabel2 = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        cmbFilter = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        cmbBook = new javax.swing.JComboBox<>();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblCurrentBooking = new javax.swing.JTable();
        btnBook = new javax.swing.JButton();
        btnCancel = new javax.swing.JButton();
        btnReschedule = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(2000, 1000));

        jLabel1.setText("Book Class Page");

        tblClasses.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tblClasses);

        changeTable.setText("Your classes");
        changeTable.addActionListener(this::changeTableActionPerformed);

        jLabel2.setText("Search Classes: ");

        txtSearch.setText("                              ");
        txtSearch.addActionListener(this::txtSearchActionPerformed);

        cmbFilter.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Available", "Cancelled" }));
        cmbFilter.setToolTipText("");
        cmbFilter.addActionListener(this::cmbFilterActionPerformed);

        jLabel3.setText("FIlter: ");

        jLabel4.setText("Select Class: ");

        cmbBook.addActionListener(this::cmbBookActionPerformed);

        tblCurrentBooking.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane2.setViewportView(tblCurrentBooking);

        btnBook.setText("Confirm Booking");
        btnBook.addActionListener(this::btnBookActionPerformed);

        btnCancel.setText("Cancel Booking");
        btnCancel.setEnabled(false);
        btnCancel.addActionListener(this::btnCancelActionPerformed);

        btnReschedule.setText("Reschedule Booking");
        btnReschedule.setEnabled(false);
        btnReschedule.addActionListener(this::btnRescheduleActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 825, Short.MAX_VALUE)
                    .addComponent(jScrollPane2)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnBook))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnCancel)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnReschedule))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel4)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(cmbBook, javax.swing.GroupLayout.PREFERRED_SIZE, 127, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel2)
                                    .addComponent(jLabel3))
                                .addGap(41, 41, 41)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(cmbFilter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(35, 35, 35)
                                        .addComponent(changeTable)))))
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
                    .addComponent(cmbFilter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(changeTable))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(21, 21, 21)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(cmbBook, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnBook)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCancel)
                    .addComponent(btnReschedule))
                .addContainerGap(21, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//

    private void changeTableActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_changeTableActionPerformed
        // TODO add your handling code here:
        if (changeTable.isSelected())
        {
            try
            {
                setClassesTableModel(tables.loadBooking(id, txtSearch.getText()));  
            }
            catch (IOException e) {}
                 
            changeTable.setText("All classes");
        }
        else
        {
            try
            {
                setClassesTableModel(tables.loadClass(cmbFilter.getSelectedItem().toString()));  
            }
            catch (IOException e)
            {

            } 
            changeTable.setText("Your classes");
        }
        btnBook.setEnabled(!changeTable.isSelected());

        try
        {
            loadAvailableBooking();
        }
        catch (IOException e)
        {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Could not load bookings", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void txtSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchActionPerformed
        // TODO add your handling code here:
    }

    private void cmbFilterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFilterActionPerformed
        // TODO add your handling code here:
        try
            {
                setClassesTableModel(tables.loadClass(cmbFilter.getSelectedItem().toString()));  
            }
            catch (IOException e)
            {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Something went wrong", JOptionPane.ERROR_MESSAGE);
            } 
    }

    private void cmbBookActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbBookActionPerformed
        // TODO add your handling code here:
        Object selected = cmbBook.getSelectedItem();
        boolean isBookedClass = selected != null && bookedClassIds.contains(selected.toString());
        btnCancel.setEnabled(isBookedClass);
        btnReschedule.setEnabled(isBookedClass);

        if (selected == null)
        {
            clearCurrentBooking();
            return;
        }

        try 
        {
            loadCurrentBooking();
        } 
        catch (IOException e) 
        {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Could not load class", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btnBookActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBookActionPerformed
        // TODO add your handling code here:
        Object selected = cmbBook.getSelectedItem();
        if (selected == null) 
        {
            JOptionPane.showMessageDialog(this, "Select a class first.");
            return;
        }

        String sel = selected.toString();
        
        try
        {
            ObjectMapper map = new ObjectMapper();
            List<LoadTables.ClassBooked> booked = map.readValue(fileBooking.toFile(), new TypeReference<List<LoadTables.ClassBooked>>() {});
            List<LoadTables.Classes> classes = map.readValue(fileClasses.toFile(), new TypeReference<List<LoadTables.Classes>>() {});
            List<LoadTables.Payments> payment = map.readValue(filePayment.toFile(), new TypeReference<List<LoadTables.Payments>>() {});
            
            LoadTables.Classes selectedClass = null;
            for(LoadTables.Classes c : classes)
            {
                if (c.classId().equals(sel))
                {
                    selectedClass = c;
                }
            }
            
            String bookingId = nextId("BKG", booked.stream().map(LoadTables.ClassBooked::bookingId).toList());
            String paymentId = nextId("PAY", payment.stream().map(LoadTables.Payments::paymentId).toList());
            
            String date = java.time.LocalDate.now().toString();
            
            ArrayList<LoadTables.Payments> updatedPayment = new ArrayList<>();
            for(LoadTables.Payments p : payment)
            {
                updatedPayment.add(p);
            }
            updatedPayment.add(new LoadTables.Payments(
                paymentId, bookingId, selectedClass.fee(), date, "Unpaid"
            ));
            
            ArrayList<LoadTables.ClassBooked> updatedBooking = new ArrayList<>();
            for (LoadTables.ClassBooked cb : booked)
            {
                updatedBooking.add(cb);
            }
            updatedBooking.add(new LoadTables.ClassBooked(
            bookingId, id, sel, null, date, "Confirmed"
            ));
            
            map.writerWithDefaultPrettyPrinter().writeValue(fileBooking.toFile(), updatedBooking);
            map.writerWithDefaultPrettyPrinter().writeValue(LoadTables.filePayment.toFile(), updatedPayment);
            
            loadAvailableBooking();
            clearCurrentBooking();
            loadCurrentBooking();
            JOptionPane.showMessageDialog(this, "Class booked. Please make payment.");
        }
        catch (IOException e)
        {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Could not book class", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        Object selected = cmbBook.getSelectedItem();
        if (selected == null)
        {
            return;
        }

        int answer = JOptionPane.showConfirmDialog(this, "Cancel this booking?", "Cancel Booking", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION)
        {
            return;
        }

        try
        {
            String classId = selected.toString();
            ObjectMapper map = new ObjectMapper();
            List<LoadTables.ClassBooked> booked = map.readValue(fileBooking.toFile(), new TypeReference<List<LoadTables.ClassBooked>>() {});
            ArrayList<LoadTables.ClassBooked> updatedBooking = new ArrayList<>();
            String bookingId = null;
            boolean bookingUpdated = false;

            for (LoadTables.ClassBooked cb : booked)
            {
                if (!bookingUpdated && cb.studentId().equals(id) && cb.classId().equals(classId) && !"Cancelled".equals(cb.bookingStatus()))
                {
                    bookingId = cb.bookingId();
                    updatedBooking.add(new LoadTables.ClassBooked(
                        cb.bookingId(), cb.studentId(), cb.classId(), cb.previousClassId(), cb.bookingDate(), "Cancelled"
                    ));
                    bookingUpdated = true;
                }
                else
                {
                    updatedBooking.add(cb);
                }
            }

            if (bookingId == null)
            {
                JOptionPane.showMessageDialog(this, "Could not find this booking.", "Could not cancel booking", JOptionPane.ERROR_MESSAGE);
                return;
            }

            List<LoadTables.Payments> payment = map.readValue(filePayment.toFile(), new TypeReference<List<LoadTables.Payments>>() {});
            ArrayList<LoadTables.Payments> updatedPayment = new ArrayList<>();
            for (LoadTables.Payments p : payment)
            {
                if (p.bookingId().equals(bookingId) && "Paid".equals(p.paymentStatus()))
                {
                    updatedPayment.add(new LoadTables.Payments(
                        p.paymentId(), p.bookingId(), p.amount(), p.paymentDate(), "Refunded"
                    ));
                }
                else
                {
                    updatedPayment.add(p);
                }
            }

            map.writerWithDefaultPrettyPrinter().writeValue(fileBooking.toFile(), updatedBooking);
            map.writerWithDefaultPrettyPrinter().writeValue(filePayment.toFile(), updatedPayment);
            refreshBookingTable(null);
            JOptionPane.showMessageDialog(this, "Booking cancelled.");
        }
        catch (IOException e)
        {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Could not cancel booking", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btnRescheduleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRescheduleActionPerformed
        Object selected = cmbBook.getSelectedItem();
        if (selected == null)
        {
            return;
        }

        try
        {
            String classId = selected.toString();
            ObjectMapper map = new ObjectMapper();
            List<LoadTables.Classes> classes = map.readValue(fileClasses.toFile(), new TypeReference<List<LoadTables.Classes>>() {});
            ArrayList<String> availableClassIds = new ArrayList<>();

            for (LoadTables.Classes c : classes)
            {
                if ("Available".equals(c.classStatus()) && !c.classId().equals(classId) && !bookedClassIds.contains(c.classId()))
                {
                    availableClassIds.add(c.classId());
                }
            }

            if (availableClassIds.isEmpty())
            {
                JOptionPane.showMessageDialog(this, "There are no available classes to reschedule to.");
                return;
            }

            Object newClass = JOptionPane.showInputDialog(
                this, "Select a new class:", "Reschedule Booking", JOptionPane.QUESTION_MESSAGE,
                null, availableClassIds.toArray(), availableClassIds.get(0)
            );
            if (newClass == null)
            {
                return;
            }

            List<LoadTables.ClassBooked> booked = map.readValue(fileBooking.toFile(), new TypeReference<List<LoadTables.ClassBooked>>() {});
            ArrayList<LoadTables.ClassBooked> updatedBooking = new ArrayList<>();
            boolean bookingUpdated = false;

            for (LoadTables.ClassBooked cb : booked)
            {
                if (!bookingUpdated && cb.studentId().equals(id) && cb.classId().equals(classId) && !"Cancelled".equals(cb.bookingStatus()))
                {
                    updatedBooking.add(new LoadTables.ClassBooked(
                        cb.bookingId(), cb.studentId(), newClass.toString(), classId, cb.bookingDate(), cb.bookingStatus()
                    ));
                    bookingUpdated = true;
                }
                else
                {
                    updatedBooking.add(cb);
                }
            }

            if (!bookingUpdated)
            {
                JOptionPane.showMessageDialog(this, "Could not find this booking.", "Could not reschedule booking", JOptionPane.ERROR_MESSAGE);
                return;
            }

            map.writerWithDefaultPrettyPrinter().writeValue(fileBooking.toFile(), updatedBooking);
            refreshBookingTable(newClass.toString());
            JOptionPane.showMessageDialog(this, "Booking rescheduled.");
        }
        catch (IOException e)
        {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Could not reschedule booking", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnRescheduleActionPerformed

    private void refreshBookingTable(String classId) throws IOException
    {
        if (changeTable.isSelected())
        {
            setClassesTableModel(tables.loadBooking(id, txtSearch.getText()));
        }
        else
        {
            setClassesTableModel(tables.loadClass(cmbFilter.getSelectedItem().toString()));
        }

        loadAvailableBooking();
        if (classId != null)
        {
            cmbBook.setSelectedItem(classId);
        }
    }
    
    private String nextId(String prefix, List<String> existingIds) 
    {
        int highest = 0;

        for (String existingId : existingIds) {
            if (existingId != null && existingId.startsWith(prefix)) 
            {
                highest = Math.max(
                    highest,
                    Integer.parseInt(existingId.substring(prefix.length()))
                );
            }
        }
        return String.format("%s%03d", prefix, highest + 1);
    }
    
    private void setClassesTableModel(TableModel model) 
    {
        tblClasses.setModel(model);
        new LoadTables().applySearchFilter(txtSearch.getText(), tblClasses);
    }
    
    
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

    // Variables declaration - do not modify//
    private javax.swing.JButton btnBook;
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnReschedule;
    private javax.swing.JToggleButton changeTable;
    private javax.swing.JComboBox<String> cmbBook;
    private javax.swing.JComboBox<String> cmbFilter;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable tblClasses;
    private javax.swing.JTable tblCurrentBooking;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//
}
