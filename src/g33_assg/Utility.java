/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package g33_assg;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.security.MessageDigest;
import java.util.Base64;

/**
 *
 * @author cwz
 */
public class Utility {
  


    
    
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
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && phone.matches("^0\\d{1,2}-?\\d{7,8}$");
    }

    public static boolean isValidEmail(String email) {
        return email != null && email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    }

}

    