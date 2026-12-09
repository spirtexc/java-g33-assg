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
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class ClassSchedule {
    private String classId;
    private String instructorId;
    private String discipline;
    private String scheduleDate;
    private String startTime;
    private int capacity;
    private double fee;
    private String classStatus;
    
    public ClassSchedule(){    
    }
    public ClassSchedule(String classId, 
                         String instructorId, 
                         String discipline, 
                         String scheduleDate, 
                         String startTime, 
                         int capacity, 
                         double fee, 
                         String classStatus){
        this.classId = classId;
        this.instructorId = instructorId;
        this.discipline = discipline;
        this.scheduleDate = scheduleDate;
        this.startTime = startTime;
        this.capacity = capacity;
        this.fee = fee;
        this.classStatus = classStatus;
    }
    
    public LocalDateTime toDateTime(){
        return LocalDateTime.of(LocalDate.parse(scheduleDate), LocalTime.parse(startTime));
    }
    public boolean hasStarted() {
        return toDateTime().isBefore(LocalDateTime.now());
    }
    public boolean canEdit() {
        return "Available".equals(classStatus) && !hasStarted();
    }
    public String displayStatus(int booked){
        if ("Cancelled".equals(classStatus)){
            return "Cancelled";
        }
        if (hasStarted()){
            return "Completed";
        }
        if (booked >= capacity){
            return "Full";
        }
        return "Available";
    }
    
    public String getClassId() {
        return classId;
    }
    public void setClassId(String classId) {
        this.classId = classId;
    }
    public String getInstructorId() {
        return instructorId;
    }
    public void setInstructorId(String instructorId) {
        this.instructorId = instructorId;
    }
    public String getDiscipline() {
        return discipline;
    }
    public void setDiscipline(String discipline) {
        this.discipline = discipline;
    }
    public String getScheduleDate() {
        return scheduleDate;
    }
    public void setScheduleDate(String scheduleDate) {
        this.scheduleDate = scheduleDate;
    }
    public String getStartTime() {
        return startTime;
    }
    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }
    public int getCapacity() {
        return capacity;
    }
    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
    public double getFee() {
        return fee;
    }
    public void setFee(double fee) {
        this.fee = fee;
    }
    public String getClassStatus() {
        return classStatus;
    }
    public void setClassStatus(String classStatus) {
        this.classStatus = classStatus;
    }
    
    @Override
    public String toString(){
        return classId + " | " + discipline + " | " + scheduleDate + " | " + startTime + " | " + classStatus;
    }
    
    private static final String FilePath = "data/classes.json";
    
    private static final ObjectMapper mapper = new ObjectMapper()
        .enable(SerializationFeature.INDENT_OUTPUT)
        .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    
    public static List<ClassSchedule> readAll() throws IOException{
        File file = new File(FilePath);
        if (!file.exists() || file.length() == 0){
            return new ArrayList<>();
        }
        return mapper.readValue(file, new TypeReference<List<ClassSchedule>>(){});
    }

    public static void saveAll(List<ClassSchedule> list) throws IOException{
        File file = new File(FilePath);
        if (file.getParentFile() != null){
            file.getParentFile().mkdirs();
        }
        mapper.writeValue(file, list);
    }
    
    public static List<ClassSchedule> searchKeyword(String keyword) throws IOException{
        String key = keyword.toLowerCase();
        List<ClassSchedule> result = new ArrayList<>();
        for (ClassSchedule c : readAll()){
            if (c.getClassId().toLowerCase().contains(key)
                || c.getDiscipline().toLowerCase().contains(key)
                || c.getScheduleDate().toLowerCase().contains(key)
                || c.getClassStatus().toLowerCase().contains(key)){
                
                result.add(c);
            }
        }
        return result;
    }
    
    public static ClassSchedule findClassId(List<ClassSchedule> list, String classId){
        for (ClassSchedule c : list){
            if (c.getClassId().equals(classId)){
                return c;
            }
        }
        return null;
    }
    
    public static String generateId(List<ClassSchedule> list){
        int max = 0;
        for (ClassSchedule c : list){
            int number = Integer.parseInt(c.getClassId().substring(3));
            if (number > max){
                max = number;
            }
        }
        return String.format("CLS%03d", max + 1);
    }
    
    public static int countBookings(String classId, List<Booking> bookings){
        int count = 0;
        for (Booking b : bookings){
            if (b.getClassId().equals(classId) && !"Cancelled".equals(b.getBookingStatus())){
                count++;
            }
        }
        return count;
    }
    
    public static ClassSchedule checkClash(List<ClassSchedule> all, String instructorId, String date, String time, String ignoreClassId){
        for (ClassSchedule c : all){
            if (!c.getInstructorId().equals(instructorId)
                && "Cancelled".equals(c.getClassStatus())
                && !c.getClassId().equals(ignoreClassId)
                && c.getScheduleDate().equals(date)
                && c.getStartTime().equals(time)){
                
                return c;
            }
        }
        return null;
    }
    
    public static void cancelClass(String classId) throws IOException {
        List<Booking> bookings = Booking.load();
        List<Payment> payments = Payment.load();
        List<String> cancelBookingID = new ArrayList<>();
        
        for (Booking b : bookings){
            if (b.getClassId().equals(classId) && !"Cancelled".equals(b.getBookingStatus())){
                b.setBookingStatus("Cancelled");
                cancelBookingID.add(b.getBookingId());
            }
        }
        
        for (Payment p : payments){
            if (cancelBookingID.contains(p.getBookingId()) && "Paid".equals(p.getPaymentStatus())){
                p.setPaymentStatus("Refunded");
            }
        }
        
        List<ClassSchedule> all = readAll();
        ClassSchedule c = findClassId(all, classId);
        c.setClassStatus("Cancelled");
            
        Payment.save(payments);
        Booking.save(bookings);
        saveAll(all);
    }
}
