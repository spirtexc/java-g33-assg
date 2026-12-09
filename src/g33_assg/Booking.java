/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package g33_assg;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import g33_assg.Users.User;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author cwz
 */
public class Booking {

    private String bookingId;
    private User userObj;
    private String classId;
    private String previousClassId;
    private String bookingDate;
    private String bookingStatus;
    private static final String bookingData = "data/bookings.json";
    private static final ObjectMapper mapper = new ObjectMapper().disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    private String studentId;
    public Booking() {}
    
    
    public User getUserObj()
    {
        return userObj;
    }

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getClassId() { return classId; }
    public void setClassId(String classId) { this.classId = classId; }

    public String getPreviousClassId() { return previousClassId; }
    public void setPreviousClassId(String previousClassId) { this.previousClassId = previousClassId; }

    public String getBookingDate() { return bookingDate; }
    public void setBookingDate(String bookingDate) { this.bookingDate = bookingDate; }

    public String getBookingStatus() { return bookingStatus; }
        public void setBookingStatus(String bookingStatus) { this.bookingStatus = bookingStatus; }

        public static List<Booking> load() throws IOException {
        File f = new File(bookingData);
        if (!f.exists() || f.length() == 0) {
            return new ArrayList<>();
        }
        return mapper.readValue(f, new TypeReference<List<Booking>>() {});
    }
        
    //For instructor
    public static void save(List<Booking> list) throws IOException {
        mapper.writerWithDefaultPrettyPrinter().writeValue(new File(bookingData), list);
    }
}
