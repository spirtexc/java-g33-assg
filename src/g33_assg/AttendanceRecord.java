/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package g33_assg;

/**
 *
 * @author NITRO
 */
public class AttendanceRecord {
    private String attendanceId;
    private String bookingId;
    private String attendanceStatus;
    private String recordedDate;
    private String remarks;

    public AttendanceRecord() {
        
    }

    public AttendanceRecord(String attendanceId, String bookingId,
            String attendanceStatus, String recordedDate, String remarks) {
        this.attendanceId = attendanceId;
        this.bookingId = bookingId;
        this.attendanceStatus = attendanceStatus;
        this.recordedDate = recordedDate;
        this.remarks = remarks;
    }
 
    public String getAttendanceId() { return attendanceId;}
    public String getBookingId() {return bookingId;}
    public String getAttendanceStatus() {return attendanceStatus;}
    public String getRecordedDate() { return recordedDate;}
    public String getRemarks() {return remarks; }
    
    public void setAttendanceId(String attendanceId) { this.attendanceId = attendanceId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId;}
    public void setAttendanceStatus(String attendanceStatus) { this.attendanceStatus = attendanceStatus;}
    public void setRecordedDate(String recordedDate) { this.recordedDate = recordedDate;}
    public void setRemarks(String remarks) { this.remarks = remarks;}

    
}
