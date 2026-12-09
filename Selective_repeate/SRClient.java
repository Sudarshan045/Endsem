import java.io.*;
import java.net.*;

public class SRClient {
    public static void main(String[] args) {
        String hostname = "localhost";
        int port = 5000;
        int windowSize = 4;
        int totalFrames = 6;

        String[] frameLabels = {
            "Frame_0", "Frame_1", "Frame_2",
            "Frame_3", "Frame_4", "Frame_5"
        };

        String[] payloads = {
            "Data_For_Frame_0", "Data_For_Frame_1",
            "Data_For_Frame_2", "Data_For_Frame_3",
            "Data_For_Frame_4", "Data_For_Frame_5"
        };

        boolean[] acknowledged = new boolean[totalFrames];
        boolean[] sent = new boolean[totalFrames];
        boolean frame2Dropped = false;

        try (Socket socket = new Socket(hostname, port);
             BufferedReader reader = new BufferedReader(
                 new InputStreamReader(socket.getInputStream()));
             PrintWriter writer = new PrintWriter(
                 socket.getOutputStream(), true)) {

            System.out.println(
                "=== Selective Repeat ARQ Client (Sender) Connected ===");

            int base = 0;

            while (base < totalFrames) {
                int windowEnd = Math.min(base + windowSize, totalFrames);

                System.out.println("\n[WINDOW] Base = " + base
                    + " | Window Size = " + windowSize);

                // Send each frame in the current window only once.
                for (int i = base; i < windowEnd; i++) {
                    if (acknowledged[i] || sent[i])
                        continue;

                    sent[i] = true;

                    String packet = i + ":" + frameLabels[i]
                        + ":" + payloads[i];

                    if (i == 2 && !frame2Dropped) {
                        System.out.println(
                            "[SENDER - CASE 3] Simulating loss of Frame_2.");
                        System.out.println("[SENDER] Frame_2 NOT sent.");
                        frame2Dropped = true;
                    } else {
                        System.out.println("[SENDER] Sending "
                            + frameLabels[i] + " | Sequence: " + i);
                        writer.println(packet);
                    }
                }

                socket.setSoTimeout(2000);

                try {
                    String ackStr = reader.readLine();

                    if (ackStr == null) {
                        System.out.println("[SENDER] Server disconnected.");
                        break;
                    }

                    int ackNum = Integer.parseInt(ackStr.trim());
                    System.out.println("[SENDER] Received ACK " + ackNum);

                    if (ackNum >= 0 && ackNum < totalFrames) {
                        acknowledged[ackNum] = true;
                        System.out.println("[SENDER] " + frameLabels[ackNum]
                            + " individually acknowledged.");
                    }

                    // Slide the window over consecutively acknowledged frames.
                    while (base < totalFrames && acknowledged[base])
                        base++;
                } catch (SocketTimeoutException e) {
                    System.out.println("[SENDER - TIMEOUT] Timer expired!");

                    // Selective Repeat: retransmit only the missing base frame.
                    if (base < totalFrames && !acknowledged[base]) {
                        String packet = base + ":" + frameLabels[base]
                            + ":" + payloads[base];

                        System.out.println(
                            "[SENDER] Selective Repeat: retransmitting only "
                            + frameLabels[base]);
                        writer.println(packet);
                    }
                }

                System.out.println("--------------------------------------------");
            }

            if (base == totalFrames) {
                System.out.println("\nAll frames transmitted successfully!");
                System.out.println("Selective Repeat ARQ completed.");
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Client Error: " + e.getMessage());
        }
    }
}