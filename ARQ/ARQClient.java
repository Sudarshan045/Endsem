import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ARQClient {
    public static void main(String[] args) {
        String hostname = "localhost";
        int port = 5000;
        int seqNum = 0;

        try (Scanner sc = new Scanner(System.in);
             Socket socket = new Socket(hostname, port)) {

            System.out.println("=== 1-Bit ARQ Client (Sender) ===");
            System.out.println("Connected to server.\n");

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
            PrintWriter writer = new PrintWriter(
                    socket.getOutputStream(), true);

            socket.setSoTimeout(5000);

            while (true) {
                System.out.print("\nEnter frame name (or 'exit'): ");
                String frame = sc.nextLine();

                if (frame.equalsIgnoreCase("exit")) {
                    break;
                }

                System.out.print("Enter data: ");
                String data = sc.nextLine();

                String packet = seqNum + ":" + frame + ":" + data;
                boolean acknowledged = false;

                while (!acknowledged) {
                    System.out.println("\n[SENDER] Sending " + frame);
                    System.out.println("[SENDER] Sequence number: " + seqNum);
                    writer.println(packet);

                    try {
                        String ackStr = reader.readLine();

                        if (ackStr == null) {
                            System.out.println("[SENDER] Server disconnected.");
                            return;
                        }

                        int ackNum = Integer.parseInt(ackStr.trim());
                        System.out.println("[SENDER] ACK received: " + ackNum);

                        if (ackNum == seqNum) {
                            System.out.println(
                                    "[SENDER] Transmission successful.");
                            seqNum = 1 - seqNum;
                            acknowledged = true;
                        } else {
                            System.out.println(
                                    "[SENDER] Wrong ACK. Retransmitting same frame.");
                        }
                    } catch (SocketTimeoutException e) {
                        System.out.println("[SENDER] Timeout!");
                        System.out.println(
                                "[SENDER] Retransmitting same frame...");
                    }
                }
            }

        } catch (IOException e) {
            System.err.println("Client Error: " + e.getMessage());
        }
    }
}