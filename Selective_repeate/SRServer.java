import java.io.*;
import java.net.*;

public class SRServer {
    public static void main(String[] args) {
        int port = 5000;
        int totalFrames = 6;

        boolean[] received = new boolean[totalFrames];
        String[] frameNames = new String[totalFrames];
        String[] frameData = new String[totalFrames];

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("=== Selective Repeat ARQ Server (Receiver) ===");
            System.out.println("Waiting for client...\n");

            try (Socket socket = serverSocket.accept();
                 BufferedReader reader = new BufferedReader(
                     new InputStreamReader(socket.getInputStream()));
                 PrintWriter writer = new PrintWriter(
                     socket.getOutputStream(), true)) {

                System.out.println("Client connected!\n");

                int base = 0;
                String packet;

                while ((packet = reader.readLine()) != null) {
                    String[] parts = packet.split(":", 3);

                    if (parts.length != 3) {
                        System.out.println("[RECEIVER] Invalid packet.");
                        continue;
                    }

                    int seqNum = Integer.parseInt(parts[0]);

                    if (seqNum < 0 || seqNum >= totalFrames) {
                        System.out.println(
                            "[RECEIVER] Invalid sequence number.");
                        continue;
                    }

                    String frameName = parts[1];
                    String data = parts[2];

                    System.out.println("\n[RECEIVER] Received " + frameName
                        + " | Sequence: " + seqNum + " | Data: " + data);

                    if (!received[seqNum]) {
                        received[seqNum] = true;
                        frameNames[seqNum] = frameName;
                        frameData[seqNum] = data;

                        if (seqNum == base) {
                            System.out.println(
                                "[RECEIVER] In-order frame received.");
                        } else {
                            System.out.println(
                                "[RECEIVER] Out-of-order frame buffered.");
                        }
                    } else {
                        System.out.println(
                            "[RECEIVER] Duplicate frame received.");
                    }

                    // Acknowledge each frame individually.
                    System.out.println("[RECEIVER] Sending ACK " + seqNum);
                    writer.println(seqNum);

                    // Deliver buffered frames when the missing frame arrives.
                    while (base < totalFrames && received[base]) {
                        System.out.println("[RECEIVER] Delivering "
                            + frameNames[base] + " | Data: " + frameData[base]);
                        base++;
                    }

                    System.out.println("--------------------------------------------");
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Server Error: " + e.getMessage());
        }
    }
}