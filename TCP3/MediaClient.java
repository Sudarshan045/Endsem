import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

public class MediaClient {
    private static final String SERVER_HOST = "127.0.0.1";
    private static final int PORT = 6000;

    public static void main(String[] args) {
        System.out.println("=== TCP Audio/Video Transfer Client ===");

        try (Socket socket = new Socket(SERVER_HOST, PORT);
             Scanner keyboard = new Scanner(System.in)) {
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            DataInputStream in = new DataInputStream(socket.getInputStream());

            System.out.println("Connected to server.");
            System.out.println("Enter the full path of an audio/video file.");
            System.out.println("Type done when you have sent all files.\n");

            while (true) {
                System.out.print("File path (or done): ");
                String filePathText = keyboard.nextLine().trim();

                if (filePathText.equalsIgnoreCase("done")) {
                    out.writeUTF("");
                    out.flush();
                    System.out.println("Server: " + in.readUTF());
                    break;
                }

                Path file = Path.of(filePathText);
                if (!Files.isRegularFile(file)) {
                    System.out.println("File not found. Enter a valid full path.\n");
                    continue;
                }

                long fileSize = Files.size(file);
                String fileName = file.getFileName().toString();
                out.writeUTF(fileName);
                out.writeLong(fileSize);

                try (InputStream fileIn = Files.newInputStream(file)) {
                    byte[] buffer = new byte[8192];
                    int bytesRead;
                    while ((bytesRead = fileIn.read(buffer)) != -1) {
                        out.write(buffer, 0, bytesRead);
                    }
                    out.flush();
                }

                System.out.println("Server: " + in.readUTF() + "\n");
            }
        } catch (IOException e) {
            System.out.println("Client error: " + e.getMessage());
            System.out.println("Make sure MediaServer is running first.");
        }
    }
}
