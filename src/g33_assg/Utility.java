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
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
/**
 *
 * @author cwz
 */
public class Utility {
    private static final String userData= "data/user.json";
    private static final ObjectMapper mapper = new ObjectMapper()
        .enable(SerializationFeature.INDENT_OUTPUT)
        .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    public static class Users{
    // initialize
    private String userId;
    private String username;
    private String passwordHash;
    private String role;
    private String fullName;
        // constructor 
        public Users() {}
        public void UserData(String userId, String username, String passwordHash, String role, String fullName) {
            this.userId = userId;
            this.username = username;
            this.passwordHash = passwordHash;
            this.role = role;
            this.fullName = fullName;
        }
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

        @Override
        public String toString() {
            return userId + " | " + username + " | " + role + " | " ;
        }   
    }
        // ===== Read User=====
        public static List<Users> load() throws IOException {
            File f = new File(userData);
            if (!f.exists() || f.length() == 0) {
                return new ArrayList<>();
            }
            return mapper.readValue(f, new TypeReference<List<Users>>() {});
        }

        // ===== Write User=====
        public static void save(List<Users> list) throws IOException {
            File f = new File(userData);
            if (f.getParentFile() != null) {
                f.getParentFile().mkdirs(); // create data/ if missing
            }
            mapper.writeValue(f, list);
        }

        //Helpers
        public static Users findByName(List<Users> list, String username) {
            for (Users u : list) {
                if (u.getUsername().equals(username)) return u;
            }
            return null;
        }
        public static String findUserHash(List<Users> list, String username) {
            for (Users u : list) {
                if (u.getUsername().equals(username)) return u.getPasswordHash();
            }
            return null;   
        }
        public static String findUserRole(List<Users> list, String username) {
            for (Users u : list) {
                if (u.getUsername().equals(username)) return u.getRole();
            }
            return null;   
        }
        public static Users printAllUsers (String title, List<Users> list){
            System.out.println("--- " + title + " (" + list.size() + ") ---");
            for (Users u : list) System.out.println(u);
            System.out.println();
            return null;
        }
    // hash verify
    public class hash {

        // 1. GENERATE
        public static String hash(String password) throws Exception {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(password.getBytes());
            return Base64.getEncoder().encodeToString(bytes);
        }

        // 2. VERIFY
        public static boolean verify(String password, String storedHash) throws Exception {
            return hash(password).equals(storedHash);
        }
        /*
        // 3. Generate
        public static void main(String[] args) throws Exception {
            String saved = hash("pass123");
            System.out.println(saved);

            System.out.println(verify("pass123", saved)); // true
            System.out.println(verify("wrongPass", saved));   // false
        }
        */
    }
        
    //  Test 
    public static void main(String[] args) throws IOException {
        System.out.println("File: " + new File(userData).getAbsolutePath() + "\n");
        List<Users> Users = load();
        printAllUsers("Loaded Users", Users);
        System.out.println(findByName(Users,"admin"));
        
        
    }
}

    