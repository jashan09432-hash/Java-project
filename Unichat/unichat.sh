#!/bin/bash

# Unichat - Smart launcher script
# Detects if a server is already running and asks if user wants to start another client
# Otherwise starts both server and client

# Create bin directory if it doesn't exist
mkdir -p bin

# Colors for terminal output
GREEN='\033[0;32m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
RED='\033[0;31m'
YELLOW='\033[0;33m'
NC='\033[0m' # No Color

# Port configuration
SERVER_PORT=9001

echo -e "${BLUE}==================================================${NC}"
echo -e "${BLUE}          UNICHAT - Student Chat App              ${NC}"
echo -e "${BLUE}==================================================${NC}"

# Check if Java is installed
checkJava() {
    if ! [ -x "$(command -v java)" ]; then
        echo -e "${RED}Error: Java is not installed.${NC}"
        echo -e "${YELLOW}Please install Java Development Kit (JDK) 8 or higher.${NC}"
        exit 1
    fi
    
    JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}')
    echo -e "${GREEN}Java version: $JAVA_VERSION${NC}"
}

# Clean existing class files to ensure fresh UI changes are applied
clean() {
    echo -e "\n${CYAN}Cleaning previous builds...${NC}"
    rm -rf bin/*
    echo -e "${GREEN}Clean complete.${NC}"
}

# Compile the source files
compile() {
    echo -e "\n${CYAN}Compiling Unichat source files...${NC}"
    javac -d bin src/*.java
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}Compilation successful!${NC}"
        return 0
    else
        echo -e "${RED}Compilation failed!${NC}"
        return 1
    fi
}

# Check if server is already running on the specified port
is_server_running() {
    # Try different methods to check if port is in use
    if command -v nc &> /dev/null; then
        nc -z localhost $SERVER_PORT &> /dev/null
        return $?
    elif command -v lsof &> /dev/null; then
        lsof -i:$SERVER_PORT &> /dev/null
        return $?
    else
        # Fallback to a simple socket test
        {
            (echo > /dev/tcp/localhost/$SERVER_PORT) &> /dev/null
            return $?
        } 2>/dev/null
        return 1
    fi
}

# Ask user if they want to start another client
ask_for_new_client() {
    echo -e "${YELLOW}Unichat server is already running on port $SERVER_PORT.${NC}"
    echo -e "${CYAN}Do you want to:${NC}"
    echo -e "  ${GREEN}1)${NC} Start a new client"
    echo -e "  ${GREEN}2)${NC} Exit"
    
    read -p "Enter your choice [1-2]: " choice
    
    case $choice in
        1)
            return 0
            ;;
        2)
            echo -e "${CYAN}Exiting...${NC}"
            exit 0
            ;;
        *)
            echo -e "${RED}Invalid choice. Exiting...${NC}"
            exit 1
            ;;
    esac
}

# Start the server in the background
start_server() {
    echo -e "\n${CYAN}Starting Unichat server...${NC}"
    java -cp bin Server &
    SERVER_PID=$!
    echo -e "${GREEN}Server started with PID: $SERVER_PID${NC}"
    
    # Give the server a moment to start up
    sleep 2
    
    # Check if server is still running
    if kill -0 $SERVER_PID 2>/dev/null; then
        echo -e "${GREEN}Server is running successfully!${NC}"
        return 0
    else
        echo -e "${RED}Server failed to start properly.${NC}"
        return 1
    fi
}

# Start the client
start_client() {
    echo -e "\n${CYAN}Starting Unichat client...${NC}"
    java -cp bin ClientGUI &
    CLIENT_PID=$!
    echo -e "${GREEN}Client started with PID: $CLIENT_PID${NC}"
}

# Handle cleanup on exit
cleanup() {
    echo -e "\n${CYAN}Shutting down Unichat...${NC}"
    
    # Only kill the server if we started it in this session
    if [ ! -z "$SERVER_PID" ] && kill -0 $SERVER_PID 2>/dev/null; then
        kill $SERVER_PID
        echo -e "${GREEN}Server stopped.${NC}"
    fi
    
    # Kill any client processes we started
    if [ ! -z "$CLIENT_PID" ] && kill -0 $CLIENT_PID 2>/dev/null; then
        kill $CLIENT_PID
        echo -e "${GREEN}Client stopped.${NC}"
    fi
    
    echo -e "${GREEN}Unichat has been shut down.${NC}"
    exit 0
}

# Set up trap to handle Ctrl+C and proper cleanup
trap cleanup SIGINT SIGTERM

# Check Java and compile
checkJava
clean
compile
if [ $? -ne 0 ]; then
    echo -e "${RED}Cannot proceed due to compilation errors.${NC}"
    exit 1
fi

# Show admin credentials in case user needs them
echo -e "${YELLOW}Default admin credentials:${NC}"
echo -e "${YELLOW}Username: admin${NC}"
echo -e "${YELLOW}Password: admin123${NC}"

# Check if server is already running
if is_server_running; then
    ask_for_new_client
    if [ $? -eq 0 ]; then
        SERVER_RUNNING_ALREADY=true
        start_client
    fi
else
    echo -e "${CYAN}No Unichat server detected, starting a new server...${NC}"
    SERVER_RUNNING_ALREADY=false
    start_server
    if [ $? -eq 0 ]; then
        start_client
    else
        echo -e "${RED}Could not start the application due to server startup failure.${NC}"
        cleanup
        exit 1
    fi
fi

echo -e "\n${CYAN}Unichat is now running!${NC}"
echo -e "${CYAN}Press Ctrl+C to stop all Unichat processes${NC}"
if [ "$SERVER_RUNNING_ALREADY" = true ]; then
    echo -e "${YELLOW}Note: Since you connected to an existing server, closing this terminal will only close your client, not the server.${NC}"
fi

# Keep the script running until user presses Ctrl+C
while true; do
    sleep 1
done