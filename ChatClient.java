import java.io.*;
import java.net.*;
import java.util.Scanner;

/**
 * ChatClient
 * * connects to the ChatServer and spawns a separate thread to listen for 
 * incoming messages while the main thread handles user input.
 */
public class ChatClient {
    private static final String SERVER_ADDRESS = "localhost";
    private static final int SERVER_PORT = 12345;

    public static void main(String[] args) {
        try (Socket socket = new Socket(SERVER_ADDRESS, SERVER_PORT)) {
            
            // Thread to listen for messages from the server
            ServerListener listener = new ServerListener(socket);
            new Thread(listener).start();

            // Main thread handles sending messages
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            Scanner scanner = new Scanner(System.in);

            System.out.println("Connected to the chat server!");
            System.out.println("Type a message and press Enter to send.");
            System.out.println("----------------------------------------");

            while (scanner.hasNextLine()) {
                String message = scanner.nextLine();
                out.println(message);
            }

        } catch (IOException e) {
            System.err.println("Could not connect to server: " + e.getMessage());
        }
    }

    /**
     * A runnable class that constantly reads input from the server 
     * and prints it to the console.
     */
    private static class ServerListener implements Runnable {
        private Socket socket;

        public ServerListener(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                String serverResponse;
                while ((serverResponse = in.readLine()) != null) {
                    System.out.println(serverResponse);
                }
            } catch (IOException e) {
                System.out.println(">>> Disconnected from server.");
                System.exit(0);
            }
        }
    }
}
