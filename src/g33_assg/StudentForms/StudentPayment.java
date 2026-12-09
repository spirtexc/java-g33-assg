/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package g33_assg.StudentForms;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import static g33_assg.StudentForms.LoadTables.fileBooking;
import static g33_assg.StudentForms.LoadTables.filePayment;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;


/**
 *
 * @author DELL
 */
public class StudentPayment extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(StudentPayment.class.getName());
    private final String fullName, id;
    LoadTables tables = new LoadTables();

    /**
     * Creates new form StudentPayment
     * @param name
     * @param id
     */
    public StudentPayment(String name, String id) 
    {
        initComponents();
        this.fullName = name;
        this.id = id;
        try
        {
            setTableModel(tables.loadPayment("All", id));
            loadAvailablePayments();
        }
        catch (IOException e)
        {
            JOptionPane.showMessageDialog(this, e.getMessage(), "COuld not load payment table", JOptionPane.ERROR_MESSAGE);
        }
        
        txtSearch.getDocument().addDocumentListener(new DocumentListener() 
        {
            private void updateFilter() 
            {
                new LoadTables().applySearchFilter(txtSearch.getText(), tblPayment);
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
    
    public void loadAvailablePayments() throws IOException
    {
        cmbPayment.removeAllItems();        
        ObjectMapper map = new ObjectMapper();

        List<LoadTables.Payments> payment = map.readValue(filePayment.toFile(), new TypeReference<List<LoadTables.Payments>>() {});
        List<LoadTables.ClassBooked> booked = map.readValue(fileBooking.toFile(), new TypeReference<List<LoadTables.ClassBooked>>() {});
         
        for (LoadTables.Payments p : payment)
        {
                for (LoadTables.ClassBooked b : booked)
                {
                    if (!p.paymentStatus().equals("Refunded") && !p.paymentStatus().equals("Paid"))
                    {
                        if (b.studentId().equals(id) && b.bookingId().equals(p.bookingId()) && !p.paymentStatus().equals("Refunded"))
                        {
                            cmbPayment.addItem(p.paymentId());
                        }
                    }
                }
            }
    }
    
    public void loadCurrentPayment() throws IOException
    {
        Object selected = cmbPayment.getSelectedItem();
        if (selected == null) 
        {
            clearCurrentPayment();
            return;
        }
        String paymentId = selected.toString();
        String[] columnNames = new String[] {"Payment ID", "Booking ID", "Amount", "Payment Date", "Payment Status"};
        
        ObjectMapper map = new ObjectMapper();
        List<LoadTables.Payments> payment = map.readValue(filePayment.toFile(), new TypeReference<List<LoadTables.Payments>>() {});
        List<LoadTables.ClassBooked> booked = map.readValue(fileBooking.toFile(), new TypeReference<List<LoadTables.ClassBooked>>() {});
            
            DefaultTableModel model = new DefaultTableModel(columnNames, 0)
            {
                @Override
                public boolean isCellEditable(int row, int column) 
                {
                    return false;
                }
            };
            
            for (LoadTables.Payments p : payment)
            {
                for (LoadTables.ClassBooked b : booked)
                {
                    if (b.studentId().equals(id) && b.bookingId().equals(p.bookingId()) && p.paymentId().equals(paymentId))
                    {
                        model.addRow( new Object[]
                        {
                            p.paymentId(), p.bookingId(), p.amount(), p.paymentDate(), p.paymentStatus()
                            
                        });
                        
                        if (p.paymentStatus().equals("Paid"))
                        {
                            btnMakePayment.setEnabled(false);
                            btnRefund.setEnabled(true);
                        }
                        else if (p.paymentStatus().equals("Unpaid"))
                        {
                            btnMakePayment.setEnabled(true);
                            btnRefund.setEnabled(false);
                        }
                        else
                        {
                            btnMakePayment.setEnabled(false);
                            btnRefund.setEnabled(false);
                        }
                        
                        lblAmount.setText("Total Amount: " + String.valueOf(p.amount()));
                    }
                }
            }
        
        tblCurrentPayment.setModel(model);
    }
    
    private void clearCurrentPayment() 
    {
        tblCurrentPayment.setModel(new DefaultTableModel(
            new Object[] 
            {
                "Payment ID", "Booking ID", "Amount", "Payment Date", "Payment Status"
            },
            0
        ));
        lblAmount.setText("Total Amount: ");
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPayment = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        cmbFilter = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        txtSearch = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        cmbPayment = new javax.swing.JComboBox<>();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblCurrentPayment = new javax.swing.JTable();
        lblAmount = new javax.swing.JLabel();
        btnMakePayment = new javax.swing.JButton();
        btnRefund = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(2000, 1000));

        jLabel1.setText("Payment");

        tblPayment.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tblPayment);

        jLabel2.setText("Filter: ");

        cmbFilter.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Paid", "Unpaid", "Refunded" }));
        cmbFilter.addActionListener(this::cmbFilterActionPerformed);

        jLabel3.setText("Search Payments: ");

        txtSearch.setText("                                    ");
        txtSearch.addActionListener(this::txtSearchActionPerformed);

        jLabel4.setText("Make Pay or Refund:");

        cmbPayment.addActionListener(this::cmbPaymentActionPerformed);

        tblCurrentPayment.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane2.setViewportView(tblCurrentPayment);

        lblAmount.setText("jLabel5");

        btnMakePayment.setText("Pay now");
        btnMakePayment.addActionListener(this::btnMakePaymentActionPerformed);

        btnRefund.setText("Refund");
        btnRefund.addActionListener(this::btnRefundActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 849, Short.MAX_VALUE)
                    .addComponent(jScrollPane2)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnRefund, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel3)
                                    .addComponent(jLabel2)
                                    .addComponent(jLabel4))
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(cmbFilter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtSearch)
                                    .addComponent(cmbPayment, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblAmount)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnMakePayment)))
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
                    .addComponent(jLabel2)
                    .addComponent(cmbFilter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(cmbPayment, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(27, 27, 27)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblAmount)
                    .addComponent(btnMakePayment))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnRefund)
                .addContainerGap(29, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cmbFilterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFilterActionPerformed
        // TODO add your handling code here:
        String sel = cmbFilter.getSelectedItem().toString();
        try
        {
            setTableModel(tables.loadPayment(sel, id)); 
        }
        catch (IOException e) 
        {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Something went wrong", JOptionPane.ERROR_MESSAGE);
        }
      
    }//GEN-LAST:event_cmbFilterActionPerformed

    private void txtSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSearchActionPerformed

    private void cmbPaymentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbPaymentActionPerformed
        // TODO add your handling code here:
        if (cmbPayment.getSelectedItem() == null) 
        {
            clearCurrentPayment();
            return;
        }

        try 
        {
            loadCurrentPayment();
        } 
        catch (IOException e) 
        {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Could not load payment", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_cmbPaymentActionPerformed

    private void btnMakePaymentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMakePaymentActionPerformed
        // TODO add your handling code here:
        Object selected = cmbPayment.getSelectedItem();
        if (selected == null) 
        {
            JOptionPane.showMessageDialog(this, "Select an unpaid payment first.");
            return;
        }
        String sel = selected.toString();
        
        try
        {
            ObjectMapper map = new ObjectMapper();
            List<LoadTables.Payments> payment = map.readValue(filePayment.toFile(), new TypeReference<List<LoadTables.Payments>>() {});
            
            List<LoadTables.Payments> updatedPayment = new ArrayList<>();
            
            for(LoadTables.Payments p : payment)
            {
                if (p.paymentId().equals(sel))
                {
                    updatedPayment.add(new LoadTables.Payments (
                            p.paymentId(), p.bookingId(), p.amount(), java.time.LocalDate.now().toString(), "Paid"
                    ));
                    JOptionPane.showMessageDialog(this, "Payment successful");
                }
                else
                {
                    updatedPayment.add(p);
                }
                    
            }
            
            map.writerWithDefaultPrettyPrinter().writeValue(filePayment.toFile(), updatedPayment);
            
            setTableModel(tables.loadPayment(cmbFilter.getSelectedItem().toString(), id));
            
            loadAvailablePayments();
            
        }
        catch (IOException e)
        {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Payment failed", JOptionPane.ERROR_MESSAGE);
        }
        
        if (cmbPayment.getItemCount() == 0)
        {
            tblCurrentPayment.setModel(new DefaultTableModel(
                new Object[] 
                {
                    "Payment ID", "Booking ID", "Amount", "Payment Date", "Payment Status"
                },
                0
            ));
            lblAmount.setText("Total Amount: ");
        }
    }//GEN-LAST:event_btnMakePaymentActionPerformed

    private void btnRefundActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefundActionPerformed
        // TODO add your handling code here:
        Object selected = cmbPayment.getSelectedItem();
        if (selected == null) 
        {
            JOptionPane.showMessageDialog(this, "Select an unpaid payment first.");
            return;
        }
        String sel = selected.toString();
        
        try
        {
            ObjectMapper map = new ObjectMapper();
            List<LoadTables.Payments> payment = map.readValue(filePayment.toFile(), new TypeReference<List<LoadTables.Payments>>() {});
            
            ArrayList<LoadTables.Payments> updatedPayment = new ArrayList<>();
            
            for(LoadTables.Payments p : payment)
            {
                if (p.paymentId().equals(sel))
                {
                    updatedPayment.add(new LoadTables.Payments (
                            p.paymentId(), p.bookingId(), p.amount(), java.time.LocalDate.now().toString(), "Refunded"
                    ));
                    JOptionPane.showMessageDialog(this, "Refund successful");
                }
                else
                {
                    updatedPayment.add(p);
                }
                    
            }
            
            map.writerWithDefaultPrettyPrinter().writeValue(filePayment.toFile(), updatedPayment);
            
            setTableModel(tables.loadPayment(cmbFilter.getSelectedItem().toString(), id));
            
            loadAvailablePayments();
            
        }
        catch (IOException e)
        {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Refund failed", JOptionPane.ERROR_MESSAGE);
        }
        
        if (cmbPayment.getItemCount() == 0)
        {
            tblCurrentPayment.setModel(new DefaultTableModel(
                new Object[] 
                {
                    "Payment ID", "Booking ID", "Amount", "Payment Date", "Payment Status"
                },
                0
            ));
            lblAmount.setText("Total Amount: ");
        }
    }//GEN-LAST:event_btnRefundActionPerformed
    
    public void setTableModel(TableModel model) 
    {
        tblPayment.setModel(model);
        new LoadTables().applySearchFilter(txtSearch.getText(), tblPayment);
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
    
   
    
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnMakePayment;
    private javax.swing.JButton btnRefund;
    private javax.swing.JComboBox<String> cmbFilter;
    private javax.swing.JComboBox<String> cmbPayment;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblAmount;
    private javax.swing.JTable tblCurrentPayment;
    private javax.swing.JTable tblPayment;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables
}
