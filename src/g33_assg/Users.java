/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package g33_assg;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author cwz
 */
public class Users {
    private static final String userData= "data/user.json";
    private static final ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT).disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    public static class User{
    // initialize
    private String userId;
    private String username;
    private String passwordHash;
    private String role;
    private String fullName;
    private String phone;
    private String email;
    private String accountStatus;
        // constructor 
        public User() {}
        
        // setter getter
        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }

        public String getPasswordHash() { return passwordHash; }
        public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        
        public String getAccountStatus() { return accountStatus; }
        public void setAccountStatus(String accountStatus) { this.accountStatus = accountStatus; }
        
        @Override
        public String toString() {
            return userId + " | " + username + " | " + role + " | " ;
        }   
    }
    // ===== Read User=====
    public static List<User> load() throws IOException {
        File f = new File(userData);
        if (!f.exists() || f.length() == 0) {
            return new ArrayList<>();
        }
        return mapper.readValue(f, new TypeReference<List<User>>() {});
    }

    // ===== Write User=====
    public static void save(List<User> list) throws IOException {
        File f = new File(userData);
        if (f.getParentFile() != null) {
            f.getParentFile().mkdirs(); // create data/ if missing
        }
        mapper.writeValue(f, list);
    }

    //Helpers
    public static User findByName(List<User> list, String username) {
        for (User u : list) {
            if (u.getUsername().equals(username)) return u;
        }
        return null;
    }

    public static User findById(List<User> list, String userId) {
        for (User u : list) {
            if (u.getUserId().equals(userId)) return u;
        }
        return null;
    }

    public static String findUserRole(List<User> list, String username) {
        for (User u : list) {
            if (u.getUsername().equals(username)) return u.getRole();
        }
        return null;   
    }
    
    public static User printAllUsers (String title, List<User> list){
            System.out.println("--- " + title + " (" + list.size() + ") ---");
            for (User u : list) System.out.println(u);
            System.out.println();
            return null;
    }
    public static boolean add(String username, String password, String role, String fullName, String phone,String email) throws Exception {
        List<User> list = load();
        if (findByName(list, username) != null) {
            return false;
        }
        User u = new User ();
        u.userId = nextUserID(list);
        u.username = username;
        u.passwordHash = Utility.hash.hashPass(password);
        u.role = role;
        u.fullName = fullName;
        u.phone = phone;
        u.email = email;
        u.accountStatus = "Active";
        
        list.add(u);
        save(list);
        return true;
    }
    
    public static String nextUserID(List<User> list){
        int max = -1;
        for (User u : list) {
            int n = Integer.parseInt(u.getUserId().substring(3)); // "USR001" -> 1
            if (n > max) max = n;
        }
        return String.format("USR%03d", max + 1);// "USR001" -> 1+1 ->"USR002" 
    }
    
    public static List<User> searchUsers(List<User> list, String field, String keyword) {
        List<User> result = new ArrayList<>();
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        for (User u : list) {
            String value;
            switch (field) {
                case "userId":   value = u.getUserId();   break;
                case "username": value = u.getUsername(); break;
                case "role":     value = u.getRole();     break;
                case "fullName": value = u.getFullName(); break;
                case "phone":    value = u.getPhone();    break;
                case "email":    value = u.getEmail();    break;
                case "all":      value = u.getUserId() + " " + u.getUsername() + " " + u.getFullName() + " " + u.getEmail(); break;
                default: throw new IllegalArgumentException("Unknown field: " + field);
            }
            if (value != null && value.toLowerCase().contains(k)) result.add(u);
        }
        return result;
    }
    public static boolean update(String userId, String username, String newPassword, String fullName, String phone, String email, String status) throws Exception {
        List<User> list = load();
        User target = findById(list, userId);
        if (target == null) {
            return false;
        }
        User sameName = findByName(list, username);
        if (sameName != null && !sameName.getUserId().equals(userId)) {
            throw new Exception("Username already exists.");
        }
        target.username = username;
        if (newPassword != null && !newPassword.isEmpty()) {
            target.passwordHash = Utility.hash.hashPass(newPassword);
        }
        target.fullName = fullName;
        target.phone = phone;
        target.email = email;
        target.accountStatus = status;
        save(list);
        return true;
    }

    public static boolean delete(String userId) throws Exception {
        List<User> list = load();
        User target = findById(list, userId);
        if (target == null) {
            return false;
        }
        list.remove(target);
        save(list);
        return true;
    }
}
