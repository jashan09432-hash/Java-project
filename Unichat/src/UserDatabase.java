import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages user accounts for the Unichat system.
 */
public class UserDatabase {
    private static final String DB_FILE = "users.dat";
    private Map<String, User> users; // username -> User
    
    public UserDatabase() {
        this.users = new ConcurrentHashMap<>();
        loadUsers();
    }
    
    /**
     * Register a new user.
     * @param user The user to register
     * @return true if registration was successful, false if username already exists
     */
    public synchronized boolean registerUser(User user) {
        if (users.containsKey(user.getUsername())) {
            return false; // Username already exists
        }
        
        users.put(user.getUsername(), user);
        saveUsers(); // Save changes to file
        return true;
    }
    
    /**
     * Authenticate a user by username and password.
     * @param username The username
     * @param password The password
     * @return The User object if authentication succeeds, null otherwise
     */
    public User authenticateUser(String username, String password) {
        User user = users.get(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }
    
    /**
     * Get a user by username.
     * @param username The username
     * @return The User object, or null if not found
     */
    public User getUser(String username) {
        return users.get(username);
    }
    
    /**
     * Save users to file.
     */
    public synchronized void saveUsers() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(DB_FILE))) {
            out.writeObject(new HashMap<>(users));
            System.out.println("Users saved to database");
        } catch (IOException e) {
            System.err.println("Error saving users: " + e.getMessage());
        }
    }
    
    /**
     * Load users from file.
     */
    @SuppressWarnings("unchecked")
    private void loadUsers() {
        File file = new File(DB_FILE);
        if (!file.exists()) {
            System.out.println("User database file not found. Starting with empty database.");
            // Add a default admin user
            User admin = new User("admin", "admin123", "admin@unichat.com", "ADMIN001", "Administrator");
            users.put(admin.getUsername(), admin);
            saveUsers();
            return;
        }
        
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            Map<String, User> loadedUsers = (Map<String, User>) in.readObject();
            users.putAll(loadedUsers);
            System.out.println("Loaded " + users.size() + " users from database");
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading users: " + e.getMessage());
            // If load fails, start with a fresh database
            users.clear();
            // Add a default admin user
            User admin = new User("admin", "admin123", "admin@unichat.com", "ADMIN001", "Administrator");
            users.put(admin.getUsername(), admin);
            saveUsers();
        }
    }
} 