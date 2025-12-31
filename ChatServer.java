import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * ChatServer
 * * A simple multi-threaded server that accepts connections from multiple clients.
 * It assigns a unique User ID to each client and broadcasts incoming messages
 * to all other connected clients.
 */
public class ChatServer {
    private static final int PORT = 12345;
    // Thread-safe list to hold all connected clients
    private static List<ClientHandler> clients = new CopyOnWriteArrayList<>();
    private static int userIdCounter = 1; // Counter to assign unique IDs

    public static void main(String[] args) {
        System.out.println(">>> Server started on port " + PORT + "...");
        
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                // Accept incoming client connection
                Socket clientSocket = serverSocket.accept();
                System.out.println(">>> New client connected: " + clientSocket);

                // Create a new handler for this client
                ClientHandler clientHandler = new ClientHandler(clientSocket, userIdCounter++);
                clients.add(clientHandler);

                // Start the client handler in a new thread
                new Thread(clientHandler).start();
            }
        } catch (IOException e) {
            System.err.println("Server Error: " + e.getMessage());
        }
    }

    /**
     * Broadcasts a message to all connected clients.
     * @param message The message string to send.
     * @param sender The client sending the message (so we can exclude them if needed, 
     * though currently we broadcast to all for consistency).
     */
    public static void broadcast(String message, ClientHandler sender) {
        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }

    /**
     * Removes a client from the active list when they disconnect.
     */
    public static void removeClient(ClientHandler client) {
        clients.remove(client);
        System.out.println(">>> Client User-" + client.getUserId() + " disconnected.");
        broadcast(">>> User-" + client.getUserId() + " has left the chat.", null);
    }

    /**
     * Inner class to handle individual client connections on separate threads.
     */
    private static class ClientHandler implements Runnable {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private int userId;

        public ClientHandler(Socket socket, int userId) {
            this.socket = socket;
            this.userId = userId;
        }

        public int getUserId() {
            return userId;
        }

        @Override
        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                // Welcome message to the specific user
                out.println("Welcome to the Chat! You are User-" + userId);
                
                // Notify others
                broadcast(">>> User-" + userId + " has joined the chat!", this);

                String incomingMessage;
                while ((incomingMessage = in.readLine()) != null) {
                    // Format: [User-ID]: Message
                    String formattedMessage = "[User-" + userId + "]: " + incomingMessage;
                    System.out.println(formattedMessage); // Log to server console
                    broadcast(formattedMessage, this);
                }
            } catch (IOException e) {
                // Client likely disconnected abruptly
            } finally {
                cleanup();
            }
        }

        public void sendMessage(String message) {
            if (out != null) {
                out.println(message);
            }
        }

        private void cleanup() {
            ChatServer.removeClient(this);
            try {
                if (socket != null) socket.close();
                if (in != null) in.close();
                if (out != null) out.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}