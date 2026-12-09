/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package g33_assg.StudentForms;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import javax.swing.JOptionPane;
import java.util.Locale;

import javax.swing.table.TableRowSorter;
import java.util.regex.Pattern;
import javax.swing.table.TableModel;
import javax.swing.RowFilter;
import javax.swing.JTable;

/**
 *
 * @author DELL
 */
public class LoadTables
{    
    public static Path fileBooking = Path.of("src", "data", "ClassBookings.json");
    public static Path fileClasses = Path.of("src", "data", "Classes.json");
    public static Path filePayment = Path.of("src", "data", "Payments.json");
    public static Path fileRating = Path.of("src", "data", "InstructorRating.json");
    public static Path fileAtt = Path.of("src", "data", "AttendanceRecord.json");
    public static Path fileUser = Path.of("src", "data", "user.json");
    
    public static void applySearchFilter(String s, JTable t) 
    {
        TableRowSorter<TableModel> sorter = new TableRowSorter<>(t.getModel());
        
        String search = s == null ? "" : s.trim();

        if (!search.isEmpty()) 
        {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(search)));
        }

        t.setRowSorter(sorter);
    }
      
    public LoadTables()
    {
        
    }
    
    public record Classes
    (
        String classId,
        String instructorId,
        String discipline,
        String scheduleDate,
        String startTime,
        String classStatus,
        int capacity,
        double fee  
    ) {}
    
    public record Payments
    (
            String paymentId, 
            String bookingId, 
            double amount, 
            String paymentDate, 
            String paymentStatus
    ) {}
    
    public record ClassBooked
    (
        String bookingId, 
        String studentId,
        String classId,
        String previousClassId,
        String bookingDate,
        String bookingStatus
    ) {}
    
    public record Rating
    (
        String ratingId,
        String attendanceId,
        int score,
        String comment,
        String ratingDate
    ) {}
    
    public record AttendanceRecord
    (
        String attendanceId,
        String bookingId,
        String attendanceStatus,
        String recordedDate,
        String remarks
    ) {}
    
    public record User
    (
        String userId,
        String username,
        String passwordHash,
        String role,
        String fullName,
        String phone,
        String email,
        String accountStatus
    ) {}
    
    


    public static DefaultTableModel loadClass(String filter) throws IOException
    {
        String[] columnNames = new String[] {"Class ID", "Instructor ID", "Discipline", "Date", "Start time", "Capacity", "Fee", "Status"};
        
        ObjectMapper map = new ObjectMapper();
        List<Classes> classes = map.readValue(fileClasses.toFile(), new TypeReference<List<Classes>>() {});
                     
        DefaultTableModel model = new DefaultTableModel(columnNames,0)
        {
            @Override
            public boolean isCellEditable(int row, int column) 
            {
                return false;
            }
        };
            
        if(filter.equals("All"))
        {
            for (Classes c : classes) 
            {
                model.addRow(new Object[] 
                {
                    c.classId(), c.instructorId(), c.discipline(), c.scheduleDate(), c.startTime(), c.capacity(), c.fee(), c.classStatus()
                });
            }
        }
        else if (filter.equals("Available"))
        {
            for (Classes c : classes) 
            {
                if (c.classStatus.equals("Available"))
                {
                    model.addRow(new Object[] 
                    {
                        c.classId(), c.instructorId(), c.discipline(), c.scheduleDate(), c.startTime(), c.capacity(), c.fee(), c.classStatus()
                    });
                }
            }
        }
        else
        {
            for (Classes c : classes) 
            {
                if (c.classStatus.equals("Cancelled"))
                {
                model.addRow(new Object[] 
                    {
                        c.classId(), c.instructorId(), c.discipline(), c.scheduleDate(), c.startTime(), c.capacity(), c.fee(), c.classStatus()
                    });
                }
            }
        }
        return model;
    }

    public static DefaultTableModel loadBooking(String id, String search) throws IOException
    {
        String[] columnNames = new String[] {"Booking ID", "Student ID", "Class ID", "Previous Class ID", "Booking Date", "Booking Status"};
                
            ObjectMapper map = new ObjectMapper();
            List<ClassBooked> booked = map.readValue(fileBooking.toFile(), new TypeReference<List<ClassBooked>>() {});
            
            DefaultTableModel model = new DefaultTableModel(columnNames, 0)
            {
                @Override
                public boolean isCellEditable(int row, int column) 
                {
                    return false;
                }
            };
            
            String query = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
            
            for (ClassBooked c : booked) 
            {
                String rowText = (
                    c.bookingId() + " " +
                    c.studentId() + " " +
                    c.classId() + " " +
                    c.previousClassId() + " " +
                    c.bookingDate() + " " +
                    c.bookingStatus()
                ).toLowerCase(Locale.ROOT);

                if (c.studentId().equals(id) && rowText.contains(query)) {
                    model.addRow(new Object[] {
                        c.bookingId(),
                        c.studentId(),
                        c.classId(),
                        c.previousClassId(),
                        c.bookingDate(),
                        c.bookingStatus()
                    });
                }
            }  
            
        return model;

    }
    
    public static DefaultTableModel loadPayment(String filter, String id) throws IOException
    {
        String[] columnNames = new String[] {"Payment ID", "Booking ID", "Amount", "Payment Date", "Payment Status"};
        
            ObjectMapper map = new ObjectMapper();
            List<Payments> payment = map.readValue(filePayment.toFile(), new TypeReference<List<Payments>>() {});
            List<ClassBooked> booked = map.readValue(fileBooking.toFile(), new TypeReference<List<ClassBooked>>() {});
            
            DefaultTableModel model = new DefaultTableModel(columnNames, 0)
            {
                @Override
                public boolean isCellEditable(int row, int column) 
                {
                    return false;
                }
            };
            
            for (Payments p : payment)
            {
                for (ClassBooked b : booked)
                {
                    if (filter.equals("All"))
                    {
                        if (b.studentId().equals(id) && b.bookingId().equals(p.bookingId()))
                        {
                            model.addRow( new Object[]
                            {
                                p.paymentId(), p.bookingId(), p.amount(), p.paymentDate(), p.paymentStatus()
                            });  
                        }
                    }
                    if (filter.equals("Refunded"))
                    {
                        if (b.studentId().equals(id) && b.bookingId().equals(p.bookingId()) && p.paymentStatus().equals("Refunded"))
                        {
                            model.addRow( new Object[]
                            {
                                p.paymentId(), p.bookingId(), p.amount(), p.paymentDate(), p.paymentStatus()
                            });  
                        }
                    }
                    if (filter.equals("Paid"))
                    {
                        if (b.studentId().equals(id) && b.bookingId().equals(p.bookingId()) && p.paymentStatus().equals("Paid"))
                        {
                            model.addRow( new Object[]
                            {
                                p.paymentId(), p.bookingId(), p.amount(), p.paymentDate(), p.paymentStatus()
                            });  
                        }
                    } 
                    if (filter.equals("Unpaid"))
                    {
                        if (b.studentId().equals(id) && b.bookingId().equals(p.bookingId()) && p.paymentStatus().equals("Unpaid"))
                        {
                            model.addRow( new Object[]
                            {
                                p.paymentId(), p.bookingId(), p.amount(), p.paymentDate(), p.paymentStatus()
                            });  
                        }
                    }
                }
            }
            return model;
    }
    
    //intructor rating --> att records --> class bookings --> get student id
                                                      // --> classes --> get instructor id --> user --> get instructor name
    public static DefaultTableModel loadRatingOwn(String search, String state, String id) throws IOException
    {
        String[] columnNames = new String[] {"Rating ID", "Attendance ID", "Instructor Name", "Score", "Comment", "Rating Date"};
        
        ObjectMapper map = new ObjectMapper();
        List<Rating> rating = map.readValue(fileRating.toFile(), new TypeReference<List<Rating>>() {});
        List<AttendanceRecord> att = map.readValue(fileAtt.toFile(), new TypeReference<List<AttendanceRecord>>() {});
        List<ClassBooked> booked = map.readValue(fileBooking.toFile(), new TypeReference<List<ClassBooked>>() {});
        List<Classes> classes = map.readValue(fileClasses.toFile(), new TypeReference<List<Classes>>() {});
        List<User> user = map.readValue(fileUser.toFile(), new TypeReference<List<User>>() {});
        
        Map<String, AttendanceRecord> attMap = new HashMap<>();
        for (AttendanceRecord a : att)
        {
            attMap.put(a.attendanceId, a);
        }
        
        Map<String, ClassBooked> bookMap = new HashMap<>();
        for (ClassBooked b : booked)
        {
            bookMap.put(b.bookingId, b);
        }
        
        Map<String, Classes> classMap = new HashMap<>();
        for (Classes c : classes)
        {
            classMap.put(c.classId, c);
        }
        
        Map<String, User> userMap = new HashMap<>();
        for (User u : user)
        {
            userMap.put(u.userId, u);
        }

        DefaultTableModel model = new DefaultTableModel(columnNames, 0);

        for (Rating r : rating)
        {
            AttendanceRecord attr = attMap.get(r.attendanceId());
            ClassBooked cb = bookMap.get(attr.bookingId());
            
            if (state.equals("All"))
            {
                Classes cls = classMap.get(cb.classId());
                User instructor = userMap.get(cls.instructorId());
                String instName = instructor.fullName();
                
                model.addRow(new Object[] 
                {
                r.ratingId(),
                r.attendanceId(),
                instName,
                r.score(),
                r.comment(),
                r.ratingDate()
                });
            }
            else 
            {
                if (Objects.equals(cb.studentId(), id))
                {
                    Classes cls = classMap.get(cb.classId());
                    User instructor = userMap.get(cls.instructorId());
                    String instName = instructor.fullName();
                
                    model.addRow(new Object[] 
                    {
                    r.ratingId(),
                    r.attendanceId(),
                    instName,
                    r.score(),
                    r.comment(),
                    r.ratingDate()
                    });
                }
            }
            
        }
        
        return model;
    }
    
    public static DefaultTableModel loadAdminPayment(String filter) throws IOException 
    {
        String[] columnNames = 
        {
            "Payment ID", "Booking ID", "Student ID",
            "Amount", "Payment Date", "Payment Status"
        };

        ObjectMapper map = new ObjectMapper();
        List<Payments> payments = map.readValue(
            filePayment.toFile(), new TypeReference<List<Payments>>() {}
        );
        List<ClassBooked> bookings = map.readValue(
            fileBooking.toFile(), new TypeReference<List<ClassBooked>>() {}
        );

        Map<String, ClassBooked> bookingById = new HashMap<>();
        for (ClassBooked booking : bookings) {
            bookingById.put(booking.bookingId(), booking);
        }

        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Payments payment : payments) 
        {
            if (!"All".equalsIgnoreCase(filter)
                    && !payment.paymentStatus().equalsIgnoreCase(filter)) 
            {
                continue;
            }

            ClassBooked booking = bookingById.get(payment.bookingId());
            String studentId = booking == null ? "" : booking.studentId();

            model.addRow(new Object[] {
                payment.paymentId(),
                payment.bookingId(),
                studentId,
                payment.amount(),
                payment.paymentDate(),
                payment.paymentStatus()
            });
        }

        return model;
    }
}
