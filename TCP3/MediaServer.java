import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;

public class MediaServer {
    private static final int PORT = 6000;
    private static final Path OUTPUT_DIR = Path.of("received_media");

    public static void main(String[] args) {
        System.out.println("=== TCP Audio/Video Transfer Server ===");
        System.out.println("Listening on port " + PORT + "...");
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                try (Socket socket = serverSocket.accept()) {
                    System.out.println("Client connected: " + socket.getInetAddress());
                    receiveFiles(socket);
                    System.out.println("Transfer session ended. Waiting for client...\n");
                } catch (IOException e) {
                    System.out.println("Transfer failed: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Could not start server: " + e.getMessage());
        }
    }

    private static void receiveFiles(Socket socket) throws IOException {
        Files.createDirectories(OUTPUT_DIR);
        DataInputStream in = new DataInputStream(socket.getInputStream());
        DataOutputStream out = new DataOutputStream(socket.getOutputStream());

        while (true) {
            String fileName;
            try {
                fileName = in.readUTF();
            } catch (EOFException e) {
                return;
            }

            if (fileName.isEmpty()) {
                out.writeUTF("Transfer session finished.");
                out.flush();
                return;
            }

            long fileSize = in.readLong();
            if (fileSize < 0) throw new IOException("Invalid file size received.");

            Path outputPath = OUTPUT_DIR.resolve(Path.of(fileName).getFileName().toString());
            System.out.println("Receiving " + fileName + " (" + fileSize + " bytes)");

            try (OutputStream fileOut = Files.newOutputStream(outputPath)) {
                byte[] buffer = new byte[8192];
                long remaining = fileSize;
                while (remaining > 0) {
                    int bytesRead = in.read(buffer, 0, (int) Math.min(buffer.length, remaining));
                    if (bytesRead == -1) throw new EOFException("Connection ended before file completed.");
                    fileOut.write(buffer, 0, bytesRead);
                    remaining -= bytesRead;
                }
            }

            String message = "Received " + fileName + " successfully. Saved to " + outputPath;
            System.out.println(message);
            out.writeUTF(message);
            out.flush();
        }
    }
}
