import java.io.*;
import java.net.*;
import java.util.*;

public class Server {
    private static final int PORT = 9001;
    private static HashSet<PrintWriter> clientWriters = new HashSet<>();
    private static HashMap<String, String> activeUsers = new HashMap<>(); // username -> display name
    private static UserDatabase userDatabase = new UserDatabase();

    public static void main(String[] args) {
        System.out.println("Unichat Server starting...");
        System.out.println("Listening on port: " + PORT);
        
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                new ClientHandler(serverSocket.accept()).start();
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    private static class ClientHandler extends Thread {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private String username;
        private String displayName;
        private User currentUser;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                // Handle authentication
                while (true) {
                    out.println("AUTH_REQUIRED");
                    String authCommand = in.readLine();
                    
                    if (authCommand == null) {
                        return;
                    }
                    
                    if (authCommand.startsWith("LOGIN ")) {
                        // Format: LOGIN username password
                        String[] parts = authCommand.split(" ", 3);
                        if (parts.length < 3) {
                            out.println("AUTH_ERROR Invalid login format");
                            continue;
                        }
                        
                        String username = parts[1];
                        String password = parts[2];
                        
                        User user = userDatabase.authenticateUser(username, password);
                        if (user != null) {
                            // Check if user is already logged in
                            if (activeUsers.containsKey(username)) {
                                out.println("AUTH_ERROR User already logged in");
                                continue;
                            }
                            
                            this.username = username;
                            this.displayName = user.getDisplayName();
                            this.currentUser = user;
                            out.println("AUTH_SUCCESS " + user.getDisplayName());
                            break;
                        } else {
                            out.println("AUTH_ERROR Invalid username or password");
                        }
                    } else if (authCommand.startsWith("REGISTER ")) {
                        // Format: REGISTER username password email studentId displayName
                        String[] parts = authCommand.split(" ", 6);
                        if (parts.length < 6) {
                            out.println("AUTH_ERROR Invalid registration format");
                            continue;
                        }
                        
                        String username = parts[1];
                        String password = parts[2];
                        String email = parts[3];
                        String studentId = parts[4];
                        String displayName = parts[5];
                        
                        User newUser = new User(username, password, email, studentId, displayName);
                        if (userDatabase.registerUser(newUser)) {
                            this.username = username;
                            this.displayName = displayName;
                            this.currentUser = newUser;
                            out.println("AUTH_SUCCESS " + displayName);
                            break;
                        } else {
                            out.println("AUTH_ERROR Username already exists");
                        }
                    } else {
                        out.println("AUTH_ERROR Unknown command");
                    }
                }

                // User is now authenticated, add to active users and notify everyone
                synchronized (activeUsers) {
                    activeUsers.put(username, displayName);
                }
                
                synchronized (clientWriters) {
                    clientWriters.add(out);
                }
                
                // Send the list of active users to the new client
                synchronized (activeUsers) {
                    out.println("USERS_LIST " + String.join(",", activeUsers.values()));
                }
                
                broadcast("SERVER: " + displayName + " has joined the chat");

                // Process messages from this client
                String message;
                while ((message = in.readLine()) != null) {
                    if (message.equals("LOGOUT")) {
                        break;
                    }
                    broadcast(displayName + ": " + message);
                }
            } catch (IOException e) {
                System.err.println("Error handling client: " + e.getMessage());
            } finally {
                // Remove the client from the sets
                if (username != null) {
                    synchronized (activeUsers) {
                        activeUsers.remove(username);
                    }
                    broadcast("SERVER: " + displayName + " has left the chat");
                }
                if (out != null) {
                    synchronized (clientWriters) {
                        clientWriters.remove(out);
                    }
                }
                try {
                    socket.close();
                } catch (IOException e) {
                    // Ignore
                }
            }
        }

        // Broadcast message to all clients
        private void broadcast(String message) {
            synchronized (clientWriters) {
                for (PrintWriter writer : clientWriters) {
                    writer.println(message);
                }
            }
        }
    }
} 