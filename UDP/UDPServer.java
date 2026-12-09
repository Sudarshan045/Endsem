package UDP;
import java.io.FileOutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public class UDPServer {
    private static final int PORT = 6001;
    private static final int BUFFER_SIZE = 2048;

    private static void sendAck(DatagramSocket socket, int sequence,
                                java.net.InetAddress address, int port)
            throws Exception {
        byte[] ack = ByteBuffer.allocate(4).putInt(sequence).array();
        socket.send(new DatagramPacket(ack, ack.length, address, port));
    }

    public static void main(String[] args) throws Exception {
        try (DatagramSocket socket = new DatagramSocket(PORT)) {
            System.out.println("=== UDP Media Transfer Server ===");
            System.out.println("Listening on port " + PORT + "...");

            byte[] startBuffer = new byte[BUFFER_SIZE];
            DatagramPacket startPacket =
                    new DatagramPacket(startBuffer, startBuffer.length);
            socket.receive(startPacket);

            String fileName = new String(
                    startPacket.getData(),
                    startPacket.getOffset(),
                    startPacket.getLength(),
                    StandardCharsets.UTF_8
            );

            Path outputPath = Path.of("received_udp", Path.of(fileName).getFileName().toString());
            java.nio.file.Files.createDirectories(outputPath.getParent());

            byte[] startAck = "START_ACK".getBytes(StandardCharsets.UTF_8);
            socket.send(new DatagramPacket(
                    startAck, startAck.length,
                    startPacket.getAddress(), startPacket.getPort()
            ));

            System.out.println("Client connected. Receiving: " + outputPath);

            int expectedSequence = 0;
            byte[] buffer = new byte[BUFFER_SIZE];

            try (FileOutputStream file = new FileOutputStream(outputPath.toFile())) {
                while (true) {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    socket.receive(packet);

                    ByteBuffer data = ByteBuffer.wrap(
                            packet.getData(), packet.getOffset(), packet.getLength()
                    );
                    int sequence = data.getInt();

                    if (sequence == -1) {
                        sendAck(socket, -1, packet.getAddress(), packet.getPort());
                        break;
                    }

                    if (sequence == expectedSequence) {
                        int dataLength = packet.getLength() - 4;
                        file.write(packet.getData(), packet.getOffset() + 4, dataLength);
                        expectedSequence++;
                    }

                    // Acknowledge the received chunk, including a duplicate.
                    sendAck(socket, sequence, packet.getAddress(), packet.getPort());
                }
            }

            System.out.println("File received successfully.");
            System.out.println("Saved as: " + outputPath);
        }
    }
}