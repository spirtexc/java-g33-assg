/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package g33_assg;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
/**
 *
 * @author NITRO
 */
public class AttendanceService {
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    private static final Pattern ATTENDANCE_ID = Pattern.compile("ATT(\\d+)");
    private final Path dataDirectory;

    public AttendanceService(Path dataDirectory) {
        this.dataDirectory = dataDirectory;
    }

    public AttendanceRecord add(String bookingId, String status,
            String recordedDate, String remarks) throws IOException {
        String validBookingId = required("Booking ID", bookingId);
        Booking booking = bookingById().get(validBookingId);
        if (booking == null) {
            throw new IllegalArgumentException("Booking ID does not exist: " + validBookingId);
        }
        if ("Cancelled".equalsIgnoreCase(booking.getBookingStatus())) {
            throw new IllegalArgumentException("Cancelled bookings cannot have attendance records.");
        }

        List<AttendanceRecord> records = readAttendance();
        if (records.stream().anyMatch(r -> validBookingId.equalsIgnoreCase(r.getBookingId()))) {
            throw new IllegalArgumentException("This booking already has an attendance record.");
        }

        AttendanceRecord record = new AttendanceRecord(nextId(records), validBookingId,
                validStatus(status), validDate(recordedDate), normaliseRemarks(remarks));
        records.add(record);
        writeAttendance(records);
        return record;
    }

    /** Returns the raw records from attendance.json, ordered by date then ID. */
    public List<AttendanceRecord> viewAll() throws IOException {
        List<AttendanceRecord> records = readAttendance();
        records.sort(Comparator.comparing(AttendanceRecord::getRecordedDate)
                .thenComparing(AttendanceRecord::getAttendanceId));
        return records;
    }

    /** Searches attendance after joining booking, class and user data. */
    public List<AttendanceView> search(AttendanceSearch search) throws IOException {
        AttendanceSearch criteria = search == null ? new AttendanceSearch() : search;
        Map<String, Booking> bookings = bookingById();
        Map<String, ClassSchedule> classes = classById();
        Map<String, UserAccount> users = userById();

        return viewAll().stream()
                .map(record -> toView(record, bookings, classes, users))
                .filter(view -> matches(view.getStudentId(), criteria.getStudent())
                        || matches(view.getStudentName(), criteria.getStudent()))
                .filter(view -> matches(view.getClassId(), criteria.getClassId()))
                .filter(view -> matches(view.getInstructorId(), criteria.getInstructor())
                        || matches(view.getInstructorName(), criteria.getInstructor()))
                .filter(view -> matches(view.getDiscipline(), criteria.getDiscipline()))
                .filter(view -> matches(view.getRecordedDate(), criteria.getRecordedDate()))
                .filter(view -> matches(view.getAttendanceStatus(), criteria.getAttendanceStatus()))
                .collect(Collectors.toList());
    }

    /** Updates only fields that the Attendance Officer is allowed to correct. */
    public AttendanceRecord update(String attendanceId, String status,
            String recordedDate, String remarks) throws IOException {
        String validId = required("Attendance ID", attendanceId);
        List<AttendanceRecord> records = readAttendance();
        AttendanceRecord record = records.stream()
                .filter(r -> validId.equalsIgnoreCase(r.getAttendanceId()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Attendance ID not found: " + validId));

        record.setAttendanceStatus(validStatus(status));
        record.setRecordedDate(validDate(recordedDate));
        record.setRemarks(normaliseRemarks(remarks));
        writeAttendance(records);
        return record;
    }

    /** Shows the non-cancelled booking roster for one class, with any saved attendance. */
    public List<RosterItem> viewRoster(String classId) throws IOException {
        String validClassId = required("Class ID", classId);
        Map<String, UserAccount> users = userById();
        Map<String, AttendanceRecord> attendanceByBooking = readAttendance().stream()
                .collect(Collectors.toMap(AttendanceRecord::getBookingId, r -> r, (first, ignored) -> first));

        return readBookings().stream()
                .filter(b -> validClassId.equalsIgnoreCase(b.getClassId()))
                .filter(b -> !"Cancelled".equalsIgnoreCase(b.getBookingStatus()))
                .map(b -> new RosterItem(b, users.get(b.getStudentId()), attendanceByBooking.get(b.getBookingId())))
                .collect(Collectors.toList());
    }

    /** Attendance totals grouped by student. Present and Late both count as attended. */
    public List<AttendanceSummary> reportByStudent() throws IOException {
        Map<String, AttendanceSummary> grouped = new HashMap<>();
        for (AttendanceView view : search(new AttendanceSearch())) {
            String id = view.getStudentId();
            String name = view.getStudentName();
            grouped.computeIfAbsent(id, ignored -> new AttendanceSummary(id, name))
                    .addStatus(view.getAttendanceStatus());
        }
        return sortedSummaries(grouped);
    }

    /** Attendance totals grouped by class. */
    public List<AttendanceSummary> reportByClass() throws IOException {
        Map<String, AttendanceSummary> grouped = new HashMap<>();
        for (AttendanceView view : search(new AttendanceSearch())) {
            String id = view.getClassId();
            String name = view.getDiscipline();
            grouped.computeIfAbsent(id, ignored -> new AttendanceSummary(id, name))
                    .addStatus(view.getAttendanceStatus());
        }
        return sortedSummaries(grouped);
    }

    private List<AttendanceSummary> sortedSummaries(Map<String, AttendanceSummary> grouped) {
        return grouped.values().stream()
                .sorted(Comparator.comparing(AttendanceSummary::getGroupId))
                .collect(Collectors.toList());
    }

    private AttendanceView toView(AttendanceRecord record, Map<String, Booking> bookings,
            Map<String, ClassSchedule> classes, Map<String, UserAccount> users) {
        Booking booking = bookings.get(record.getBookingId());
        ClassSchedule schedule = booking == null ? null : classes.get(booking.getClassId());
        UserAccount student = booking == null ? null : users.get(booking.getStudentId());
        UserAccount instructor = schedule == null ? null : users.get(schedule.getInstructorId());
        return new AttendanceView(record, booking, schedule, student, instructor);
    }

    private Map<String, Booking> bookingById() throws IOException {
        return byId(readBookings(), Booking::getBookingId);
    }

    private Map<String, ClassSchedule> classById() throws IOException {
        return byId(readClasses(), ClassSchedule::getClassId);
    }

    private Map<String, UserAccount> userById() throws IOException {
        return byId(readUsers(), UserAccount::getUserId);
    }

    private <T> Map<String, T> byId(List<T> items, IdGetter<T> getter) {
        Map<String, T> result = new HashMap<>();
        for (T item : items) {
            result.put(getter.get(item), item);
        }
        return result;
    }

    private List<AttendanceRecord> readAttendance() throws IOException {
        return readList("attendance.json", new TypeReference<List<AttendanceRecord>>() { });
    }

    private List<Booking> readBookings() throws IOException {
        return readList(firstExisting("bookings.json", "booking.json"), new TypeReference<List<Booking>>() { });
    }

    private List<ClassSchedule> readClasses() throws IOException {
        return readList(firstExisting("classes.json", "class.json"), new TypeReference<List<ClassSchedule>>() { });
    }

    private List<UserAccount> readUsers() throws IOException {
        // The supplied team project already uses the singular user.json name.
        return readList(firstExisting("users.json", "user.json"), new TypeReference<List<UserAccount>>() { });
    }

    private String firstExisting(String preferred, String alternative) {
        return Files.exists(dataDirectory.resolve(preferred)) ? preferred : alternative;
    }

    private <T> List<T> readList(String filename, TypeReference<List<T>> type) throws IOException {
        Path file = dataDirectory.resolve(filename);
        if (!Files.exists(file) || Files.size(file) == 0) {
            return new ArrayList<>();
        }
        return MAPPER.readValue(file.toFile(), type);
    }

    private void writeAttendance(List<AttendanceRecord> records) throws IOException {
        Files.createDirectories(dataDirectory);
        MAPPER.writeValue(dataDirectory.resolve("attendance.json").toFile(), records);
    }

    private String nextId(List<AttendanceRecord> records) {
        int highest = 0;
        for (AttendanceRecord record : records) {
            Matcher matcher = ATTENDANCE_ID.matcher(record.getAttendanceId() == null ? "" : record.getAttendanceId());
            if (matcher.matches()) {
                highest = Math.max(highest, Integer.parseInt(matcher.group(1)));
            }
        }
        return String.format("ATT%03d", highest + 1);
    }

    private String validStatus(String status) {
        String value = required("Attendance status", status);
        if ("Present".equalsIgnoreCase(value)) return "Present";
        if ("Absent".equalsIgnoreCase(value)) return "Absent";
        if ("Late".equalsIgnoreCase(value)) return "Late";
        throw new IllegalArgumentException("Attendance status must be Present, Absent or Late.");
    }

    private String validDate(String date) {
        String value = required("Recorded date", date);
        try {
            return LocalDate.parse(value).toString();
        } catch (DateTimeParseException error) {
            throw new IllegalArgumentException("Recorded date must use yyyy-MM-dd.");
        }
    }

    private String normaliseRemarks(String remarks) {
        return remarks == null || remarks.trim().isEmpty() ? "-" : remarks.trim();
    }

    private String required(String label, String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        return value.trim();
    }

    private boolean matches(String value, String filter) {
        return filter == null || filter.trim().isEmpty()
                || (value != null && value.toLowerCase().contains(filter.trim().toLowerCase()));
    }

    @FunctionalInterface
    private interface IdGetter<T> { String get(T item); }

    // Read-only models matching the team JSON files.
    public static class Booking {
        private String bookingId, studentId, classId, previousClassId, bookingDate, bookingStatus;
        public Booking() { }
        public String getBookingId() { return bookingId; }
        public void setBookingId(String value) { bookingId = value; }
        public String getStudentId() { return studentId; }
        public void setStudentId(String value) { studentId = value; }
        public String getClassId() { return classId; }
        public void setClassId(String value) { classId = value; }
        public String getPreviousClassId() { return previousClassId; }
        public void setPreviousClassId(String value) { previousClassId = value; }
        public String getBookingDate() { return bookingDate; }
        public void setBookingDate(String value) { bookingDate = value; }
        public String getBookingStatus() { return bookingStatus; }
        public void setBookingStatus(String value) { bookingStatus = value; }
    }

    public static class ClassSchedule {
        private String classId, instructorId, discipline, scheduleDate, startTime, classStatus;
        private int capacity;
        private double fee;
        public ClassSchedule() { }
        public String getClassId() { return classId; }
        public void setClassId(String value) { classId = value; }
        public String getInstructorId() { return instructorId; }
        public void setInstructorId(String value) { instructorId = value; }
        public String getDiscipline() { return discipline; }
        public void setDiscipline(String value) { discipline = value; }
        public String getScheduleDate() { return scheduleDate; }
        public void setScheduleDate(String value) { scheduleDate = value; }
        public String getStartTime() { return startTime; }
        public void setStartTime(String value) { startTime = value; }
        public int getCapacity() { return capacity; }
        public void setCapacity(int value) { capacity = value; }
        public double getFee() { return fee; }
        public void setFee(double value) { fee = value; }
        public String getClassStatus() { return classStatus; }
        public void setClassStatus(String value) { classStatus = value; }
    }

    public static class UserAccount {
        private String userId, username, passwordHash, role, fullName, phone, email, accountStatus;
        public UserAccount() { }
        public String getUserId() { return userId; }
        public void setUserId(String value) { userId = value; }
        public String getUsername() { return username; }
        public void setUsername(String value) { username = value; }
        public String getPasswordHash() { return passwordHash; }
        public void setPasswordHash(String value) { passwordHash = value; }
        public String getRole() { return role; }
        public void setRole(String value) { role = value; }
        public String getFullName() { return fullName; }
        public void setFullName(String value) { fullName = value; }
        public String getPhone() { return phone; }
        public void setPhone(String value) { phone = value; }
        public String getEmail() { return email; }
        public void setEmail(String value) { email = value; }
        public String getAccountStatus() { return accountStatus; }
        public void setAccountStatus(String value) { accountStatus = value; }
    }

    public static class AttendanceView {
        private final AttendanceRecord record;
        private final String studentId, studentName, classId, instructorId, instructorName, discipline;

        AttendanceView(AttendanceRecord record, Booking booking, ClassSchedule schedule,
                UserAccount student, UserAccount instructor) {
            this.record = record;
            studentId = booking == null ? "" : safe(booking.getStudentId());
            studentName = student == null ? "Unknown student" : safe(student.getFullName());
            classId = schedule == null ? (booking == null ? "" : safe(booking.getClassId())) : safe(schedule.getClassId());
            instructorId = schedule == null ? "" : safe(schedule.getInstructorId());
            instructorName = instructor == null ? "Unknown instructor" : safe(instructor.getFullName());
            discipline = schedule == null ? "Unknown class" : safe(schedule.getDiscipline());
        }

        private static String safe(String value) { return value == null ? "" : value; }
        public String getAttendanceId() { return record.getAttendanceId(); }
        public String getBookingId() { return record.getBookingId(); }
        public String getAttendanceStatus() { return record.getAttendanceStatus(); }
        public String getRecordedDate() { return record.getRecordedDate(); }
        public String getRemarks() { return record.getRemarks(); }
        public String getStudentId() { return studentId; }
        public String getStudentName() { return studentName; }
        public String getClassId() { return classId; }
        public String getInstructorId() { return instructorId; }
        public String getInstructorName() { return instructorName; }
        public String getDiscipline() { return discipline; }
    }

    public static class RosterItem {
        private final String bookingId, studentId, studentName, attendanceId, attendanceStatus;
        RosterItem(Booking booking, UserAccount student, AttendanceRecord attendance) {
            bookingId = booking.getBookingId();
            studentId = booking.getStudentId();
            studentName = student == null ? "Unknown student" : student.getFullName();
            attendanceId = attendance == null ? "" : attendance.getAttendanceId();
            attendanceStatus = attendance == null ? "Not recorded" : attendance.getAttendanceStatus();
        }
        public String getBookingId() { return bookingId; }
        public String getStudentId() { return studentId; }
        public String getStudentName() { return studentName; }
        public String getAttendanceId() { return attendanceId; }
        public String getAttendanceStatus() { return attendanceStatus; }
    }

    /** A calculated report row; it is never saved as a separate JSON file. */
    public static class AttendanceSummary {
        private final String groupId;
        private final String groupName;
        private int present;
        private int absent;
        private int late;

        AttendanceSummary(String groupId, String groupName) {
            this.groupId = groupId;
            this.groupName = groupName;
        }

        private void addStatus(String status) {
            if ("Present".equalsIgnoreCase(status)) present++;
            else if ("Absent".equalsIgnoreCase(status)) absent++;
            else if ("Late".equalsIgnoreCase(status)) late++;
        }

        public String getGroupId() { return groupId; }
        public String getGroupName() { return groupName; }
        public int getPresent() { return present; }
        public int getAbsent() { return absent; }
        public int getLate() { return late; }
        public int getAttended() { return present + late; }
        public int getTotal() { return present + absent + late; }
    }
}
