import java.io.*;
import java.net.*;

public class GBNServer {
    public static void main(String[] args) {
        int port = 5000;

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("=== Go-Back-N ARQ Server ===");
            System.out.println("Waiting for client...\n");

            try (Socket socket = serverSocket.accept();
                 BufferedReader reader = new BufferedReader(
                         new InputStreamReader(socket.getInputStream()));
                 PrintWriter writer = new PrintWriter(
                         socket.getOutputStream(), true)) {

                System.out.println("Client connected!\n");
                int expectedSeq = 0;
                String packet;

                while ((packet = reader.readLine()) != null) {
                    String[] parts = packet.split(":", 3);

                    if (parts.length != 3) {
                        System.out.println("[RECEIVER] Invalid packet discarded.");
                        writer.println(expectedSeq - 1);
                        continue;
                    }

                    int seqNum = Integer.parseInt(parts[0]);
                    String frame = parts[1];
                    String data = parts[2];

                    System.out.println("\n[RECEIVER] Received: " + frame);
                    System.out.println("[RECEIVER] Sequence Number: " + seqNum);
                    System.out.println("[RECEIVER] Data: " + data);

                    if (seqNum == expectedSeq) {
                        System.out.println("[RECEIVER] Correct frame received.");
                        System.out.println("[RECEIVER] Delivering " + frame);
                        System.out.println("[RECEIVER] Sending ACK " + seqNum);

                        writer.println(seqNum);
                        expectedSeq++;
                    } else {
                        System.out.println("[RECEIVER] Out-of-order or duplicate frame.");
                        System.out.println("[RECEIVER] Discarding " + frame);
                        System.out.println(
                                "[RECEIVER] Sending duplicate ACK " +
                                (expectedSeq - 1));

                        writer.println(expectedSeq - 1);
                    }

                    System.out.println("--------------------------------------");
                }
            }
        } catch (IOException e) {
            System.err.println("Server Error: " + e.getMessage());
        }
    }
}