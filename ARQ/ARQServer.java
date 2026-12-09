import java.io.*;
import java.net.*;

public class ARQServer {
    public static void main(String[] args) {
        int port = 5000;

        try (ServerSocket serverSocket = new ServerSocket(port)) {

            System.out.println("=== 1-Bit ARQ Server (Receiver) ===");
            System.out.println("Waiting for client...\n");

            try (Socket socket = serverSocket.accept()) {

                System.out.println("Client connected!\n");

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));

                PrintWriter writer = new PrintWriter(
                        socket.getOutputStream(), true);

                int expectedSeq = 0;

                String packet;

                while ((packet = reader.readLine()) != null) {

                    String[] parts = packet.split(":", 3);

                    int seqNum = Integer.parseInt(parts[0]);
                    String frame = parts[1];
                    String data = parts[2];

                    System.out.println(
                            "\n[RECEIVER] Frame received: " + frame);

                    System.out.println(
                            "[RECEIVER] Sequence number: " + seqNum);

                    System.out.println(
                            "[RECEIVER] Data: " + data);

                    if (seqNum == expectedSeq) {

                        System.out.println(
                                "[RECEIVER] Correct frame received.");

                        System.out.println(
                                "[RECEIVER] Sending ACK " + seqNum);

                        writer.println(seqNum);

                        expectedSeq = 1 - expectedSeq;

                    } else {

                        System.out.println(
                                "[RECEIVER] Duplicate frame detected.");

                        System.out.println(
                                "[RECEIVER] Sending ACK " + (1 - expectedSeq));

                        writer.println(1 - expectedSeq);
                    }

                    System.out.println("--------------------------------------");
                }
            }

        } catch (IOException e) {
            System.err.println("Server Error: " + e.getMessage());
        }
    }
}