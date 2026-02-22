import java.io.*;
import java.net.*;
import java.util.Scanner;

/**
 * ChatClient
 * A single client instance that connects to the multi-threaded ChatServer.
 */
public class ChatClient {
    private static final String SERVER_ADDRESS = "localhost";
    private static final int PORT = 12345;

    public static void main(String[] args) {
        try (Socket socket = new Socket(SERVER_ADDRESS, PORT);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                Scanner scanner = new Scanner(System.in)) {

            System.out.print("Connected to server! \nEnter your username: ");
            String username = scanner.nextLine();

            // Setup a background thread for receiving messages asynchronously
            Thread readThread = new Thread(() -> {
                try {
                    String message;
                    while ((message = in.readLine()) != null) {
                        System.out.println(message);
                    }
                } catch (IOException e) {
                    System.out.println("Connection to server closed.");
                }
            });
            readThread.start();

            // Main loop to send messages from user to the server
            System.out.println("You can start chatting. (Type 'exit' to quit)");
            while (true) {
                String input = scanner.nextLine();
                if (input.equalsIgnoreCase("exit")) {
                    break;
                }
                out.println(username + ": " + input);
            }

            // Client initiates disconnect
            socket.close();

        } catch (IOException e) {
            System.err.println("Could not connect to Chat Server at " + SERVER_ADDRESS + ":" + PORT);
        }
    }
}
