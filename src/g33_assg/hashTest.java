/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package g33_assg;
/*

import com.password4j.Hash;
import com.password4j.Password;
public class PasswordSecurity {
    public static void main(String[] args) {
        String rawPassword = "MySecretPassword123!";

        // 1. Hash the password (automatically generates a random salt)
        Hash hash = Password.hash(rawPassword).withArgon2();
        String storedHash = hash.getResult();
        System.out.println("Stored Hash: " + storedHash);

        // 2. Verify a login attempt
        boolean isValid = Password.check("MySecretPassword123!", storedHash).withArgon2();
        System.out.println("Password matches: " + isValid);
    }
}
*/
/*
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.KeySpec;
import java.util.Base64;

public class hashTest {

    private static final int ITERATIONS = 310000;
    private static final int KEY_LENGTH = 256;
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";

    // 1. GENERATE: Creates a "salt:hash" string to store in your database/file
    public static String hashPassword(String plainPassword) {
        try {
            // Generate random 16-byte salt
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);

            // Hash the password with the salt
            byte[] hash = pbkdf2(plainPassword.toCharArray(), salt);

            // Convert both to Base64 text and join them with ":"
            String saltBase64 = Base64.getEncoder().encodeToString(salt);
            String hashBase64 = Base64.getEncoder().encodeToString(hash);

            return saltBase64 + ":" + hashBase64;
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("Error while hashing password", e);
        }
    }

    // 2. VERIFY: Checks if a login password matches the stored "salt:hash" string
    public static boolean verifyPassword(String plainPassword, String storedPassword) {
        try {
            // Split the stored string back into salt and hash
            String[] parts = storedPassword.split(":");
            if (parts.length != 2) {
                return false;
            }

            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[1]);

            // Hash the incoming login password using the SAME extracted salt
            byte[] actualHash = pbkdf2(plainPassword.toCharArray(), salt);

            // Securely compare both hashes (prevents timing attacks)
            return MessageDigest.isEqual(expectedHash, actualHash);
        } catch (Exception e) {
            return false;
        }
    }

    // Helper method that performs the actual PBKDF2 math
    private static byte[] pbkdf2(char[] password, byte[] salt)
            throws NoSuchAlgorithmException, InvalidKeySpecException {
        KeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_LENGTH);
        SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
        return factory.generateSecret(spec).getEncoded();
    }

    // --- TEST IT HERE ---
    public static void main(String[] args) {
        // Step 1: User registers -> Generate hash to save
        String userPassword = "MySecretPassword123";
        String savedInDatabase = hashPassword(userPassword);
        System.out.println("Save this string: " + savedInDatabase);

        // Step 2: User logs in -> Verify input against saved string
        boolean wrongLogin = verifyPassword("WrongPassword", savedInDatabase);
        boolean rightLogin = verifyPassword("MySecretPassword123", savedInDatabase);

        System.out.println("Wrong password check: " + wrongLogin); // false
        System.out.println("Right password check: " + rightLogin); // true
    }
}
*/
import java.security.MessageDigest;
import java.util.Base64;

public class hashTest {

    // 1. GENERATE
    public static String hash(String password) throws Exception {
        byte[] bytes = MessageDigest.getInstance("SHA-256").digest(password.getBytes());
        return Base64.getEncoder().encodeToString(bytes);
    }

    // 2. VERIFY
    public static boolean verify(String password, String storedHash) throws Exception {
        return hash(password).equals(storedHash);
    }

    public static void main(String[] args) throws Exception {
        String saved = hash("admin"); // Generate
        System.out.println(saved);

        System.out.println(verify("manager", saved)); // true
        System.out.println(verify("wrongPass", saved));   // false
    }
}