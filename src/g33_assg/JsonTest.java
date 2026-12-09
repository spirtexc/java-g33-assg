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
 * Jackson JSON read/write test.
 * Data file: data/jsontest.json (relative to the project folder G33_assg).
 *
 * Run: right-click this file in NetBeans -> Run File (Shift+F6).
 */
public class JsonTest {

    private static final String FILE_PATH = "data/jsontest.json";

    private static final ObjectMapper mapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    // ===== Model =====
    public static class TestUser {
        private String userId;
        private String username;
        private String role;
        private String accountStatus;

        public TestUser() {} // required by Jackson

        public TestUser(String userId, String username, String role, String accountStatus) {
            this.userId = userId;
            this.username = username;
            this.role = role;
            this.accountStatus = accountStatus;
        }

        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }

        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }

        public String getAccountStatus() { return accountStatus; }
        public void setAccountStatus(String accountStatus) { this.accountStatus = accountStatus; }

        @Override
        public String toString() {
            return userId + " | " + username + " | " + role + " | " + accountStatus;
        }
    }

    // ===== Read =====
    public static List<TestUser> load() throws IOException {
        File f = new File(FILE_PATH);
        if (!f.exists() || f.length() == 0) {
            return new ArrayList<>();
        }
        return mapper.readValue(f, new TypeReference<List<TestUser>>() {});
    }

    // ===== Write =====
    public static void save(List<TestUser> list) throws IOException {
        File f = new File(FILE_PATH);
        if (f.getParentFile() != null) {
            f.getParentFile().mkdirs(); // create data/ if missing
        }
        mapper.writeValue(f, list);
    }

    // ===== Helpers =====
    public static TestUser findById(List<TestUser> list, String id) {
        for (TestUser u : list) {
            if (u.getUserId().equals(id)) return u;
        }
        return null;
    }

    public static String nextId(List<TestUser> list) {
        int max = -1;
        for (TestUser u : list) {
            int n = Integer.parseInt(u.getUserId().substring(3)); // "USR001" -> 1
            if (n > max) max = n;
        }
        return String.format("USR%03d", max + 1);
    }

    private static void printAll(String title, List<TestUser> list) {
        System.out.println("--- " + title + " (" + list.size() + ") ---");
        for (TestUser u : list) System.out.println(u);
        System.out.println();
    }

    // ===== Test =====
    public static void main(String[] args) throws IOException {
        System.out.println("File: " + new File(FILE_PATH).getAbsolutePath() + "\n");

        // 1. Read (empty list if file doesn't exist yet)
        List<TestUser> users = load();
        printAll("Loaded", users);

        // 2. Create: add 2 users, save
        users.add(new TestUser(nextId(users), "ali", "trainer", "active"));
        users.add(new TestUser(nextId(users), "meiling", "student", "active"));
        save(users);
        printAll("After add + save", load());

        // 3. Update: change the first added user's status, save
        users = load();
        TestUser u = users.get(users.size() - 2);
        u.setAccountStatus("inactive");
        save(users);
        printAll("After update " + u.getUserId(), load());

        // 4. Delete: remove the last user, save
        users = load();
        String removedId = users.get(users.size() - 1).getUserId();
        users.removeIf(x -> x.getUserId().equals(removedId));
        save(users);
        printAll("After delete " + removedId, load());

        // 5. Search
        System.out.println("findById(\"" + u.getUserId() + "\") -> " + findById(load(), u.getUserId()));
    }
}
