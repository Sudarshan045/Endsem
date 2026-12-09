import java.io.*;
import java.net.*;
import java.util.Scanner;

public class GBNClient {
    public static void main(String[] args) {
        String hostname = "localhost";
        int port = 5000;

        try (Scanner sc = new Scanner(System.in)) {
            System.out.print("Enter number of frames: ");
            int frameCount = Integer.parseInt(sc.nextLine());

            System.out.print("Enter window size (at least 2): ");
            int windowSize = Integer.parseInt(sc.nextLine());

            if (frameCount <= 0 || windowSize < 2) {
                System.out.println("Use a positive frame count and window size of at least 2.");
                return;
            }

            System.out.print("Frame number to lose once (-1 for none): ");
            int lostFrame = Integer.parseInt(sc.nextLine());

            if (lostFrame < -1 || lostFrame >= frameCount) {
                System.out.println("Invalid frame number.");
                return;
            }

            String[] data = new String[frameCount];
            for (int i = 0; i < frameCount; i++) {
                System.out.print("Enter data for Frame_" + i + ": ");
                data[i] = sc.nextLine();
            }

            try (Socket socket = new Socket(hostname, port);
                 BufferedReader reader = new BufferedReader(
                         new InputStreamReader(socket.getInputStream()));
                 PrintWriter writer = new PrintWriter(
                         socket.getOutputStream(), true)) {

                System.out.println("\n=== Go-Back-N ARQ Client ===");
                System.out.println("Connected to server.");

                int base = 0;
                boolean lossInjected = false;
                socket.setSoTimeout(3000);

                while (base < frameCount) {
                    int windowEnd = Math.min(base + windowSize, frameCount);

                    System.out.println("\n[SENDER] Sending window: " +
                            base + " to " + (windowEnd - 1));

                    for (int seq = base; seq < windowEnd; seq++) {
                        if (seq == lostFrame && !lossInjected) {
                            System.out.println("[SENDER] Frame_" + seq +
                                    " intentionally lost.");
                            lossInjected = true;
                            continue;
                        }

                        String packet = seq + ":Frame_" + seq + ":" + data[seq];
                        System.out.println("[SENDER] Transmitting Frame_" + seq);
                        writer.println(packet);
                    }

                    while (base < windowEnd) {
                        try {
                            String ackText = reader.readLine();

                            if (ackText == null) {
                                System.out.println("[SENDER] Server disconnected.");
                                return;
                            }

                            int ack = Integer.parseInt(ackText.trim());
                            System.out.println("[SENDER] Received ACK " + ack);

                            if (ack >= base && ack < frameCount) {
                                base = ack + 1;
                                System.out.println(
                                        "[SENDER] Window base moves to " + base);
                            } else {
                                System.out.println(
                                        "[SENDER] Duplicate ACK; waiting for timeout.");
                            }
                        } catch (SocketTimeoutException e) {
                            System.out.println("[SENDER - TIMEOUT] Timer expired.");
                            break;
                        }
                    }

                    if (base < windowEnd) {
                        System.out.println(
                                "[SENDER] Go-Back-N: retransmitting outstanding frames from " +
                                base + ".");
                    }
                }

                System.out.println("\n[SENDER] All frames acknowledged.");
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Client Error: " + e.getMessage());
        }
    }
}