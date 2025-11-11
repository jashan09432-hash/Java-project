import java.io.Serializable;
import java.util.Objects;

/**
 * Represents a user account in the Unichat system.
 */
public class User implements Serializable {
    private String username;
    private String password;
    private String email;
    private String studentId;
    private String displayName;
    
    public User(String username, String password, String email, String studentId, String displayName) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.studentId = studentId;
        this.displayName = displayName;
    }
    
    // Getters and setters
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getStudentId() {
        return studentId;
    }
    
    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(username, user.username);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(username);
    }
    
    @Override
    public String toString() {
        return "User{" +
                "username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", studentId='" + studentId + '\'' +
                ", displayName='" + displayName + '\'' +
                '}';
    }
} 