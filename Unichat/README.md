# Unichat - Student Chat Application

Unichat is a simple Java-based chat application designed for students to communicate with each other in a group chat environment.

## Features

- Client-server architecture using Java sockets
- Simple user authentication with student ID/email validation
- User-friendly graphical interface built with Java Swing
- Group chat functionality
- Real-time message delivery

## Requirements

- Java Development Kit (JDK) 8 or higher

## Project Structure

```
Unichat/
├── bin/          # Compiled class files
├── src/          # Source code
│   ├── Server.java      # Server implementation
│   ├── ClientGUI.java   # Client interface
├── unichat.sh    # One-click run script for macOS/Linux
└── README.md     # This file
```

## How to Run

### Quick Start (macOS/Linux)

The easiest way to run Unichat is to use the all-in-one script:

```
cd /path/to/Unichat
./unichat.sh
```

This script will:
1. Compile the source code if needed
2. Start the server in the background
3. Launch the client application
4. Clean up processes when you exit (using Ctrl+C)

### Manual Compilation and Execution

If you prefer to run components separately:

#### Compile the Source Code

```
javac -d bin src/*.java
```

#### Start the Server

```
java -cp bin Server
```

#### Start the Client

```
java -cp bin ClientGUI
```

## Usage

1. When you start the client, you'll see a login screen
2. Enter your student ID or email and your name
3. Click "Login to Chat" to connect to the server
4. Once connected, you can send messages that will be visible to all connected users
5. To exit, click the "Exit Chat" button or press Ctrl+C in the terminal if using the all-in-one script

## Troubleshooting

- If the client cannot connect to the server, make sure the server is running
- Both the server and client must be on the same network or have proper network access
- The default server address is set to "localhost" - modify the `SERVER_ADDRESS` constant in `ClientGUI.java` if needed

## License

This project is available for educational purposes. 