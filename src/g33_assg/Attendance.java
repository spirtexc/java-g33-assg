/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package g33_assg;

/**
 *
 * @author user
 */
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Attendance {
    private String attendanceId;
    private String bookingId;
    private String attendanceStatus;
    private String recordedDate;
    private String remarks;
    
    public Attendance(){
    }
  
    public String getAttendanceId() {
        return attendanceId;
    }
    public void setAttendanceId(String attendanceId) {
        this.attendanceId = attendanceId;
    }
    public String getBookingId() {
        return bookingId;
    }
    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }
    public String getAttendanceStatus() {
        return attendanceStatus;
    }
    public void setAttendanceStatus(String attendanceStatus) {
        this.attendanceStatus = attendanceStatus;
    }
    public String getRecordedDate() {
        return recordedDate;
    }
    public void setRecordedDate(String recordedDate) {
        this.recordedDate = recordedDate;
    }
    public String getRemarks() {
        return remarks;
    }
    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
    
    private static final String FilePath = "data/attendance.json";
    private static final ObjectMapper mapper =  new ObjectMapper().disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    
    public static List<Attendance> readAll() throws IOException{
        File file = new File(FilePath);
        if (!file.exists() || file.length() == 0){
            return new ArrayList<>();
        }
        return mapper.readValue(file, new TypeReference<List<Attendance>>(){});
    }
    public static Attendance findAttId(List<Attendance> list, String attendanceId){
        for (Attendance a : list){
            if (a.getAttendanceId().equals(attendanceId)){
                return a;
            }
        }
        return null;
    }
}
