package UDP;
import java.io.FileInputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Scanner;

public class UDPClient {
    private static final int PORT = 6001;
    private static final int CHUNK_SIZE = 1024;
    private static final int MAX_RETRIES = 10;

    private static void sendAndWaitForAck(
            DatagramSocket socket, byte[] bytes, int sequence,
            InetAddress address
    ) throws Exception {
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            socket.send(new DatagramPacket(bytes, bytes.length, address, PORT));

            try {
                byte[] ackBuffer = new byte[4];
                DatagramPacket ackPacket =
                        new DatagramPacket(ackBuffer, ackBuffer.length);
                socket.receive(ackPacket);

                int ack = ByteBuffer.wrap(
                        ackPacket.getData(),
                        ackPacket.getOffset(),
                        ackPacket.getLength()
                ).getInt();

                if (ack == sequence) {
                    return;
                }
            } catch (SocketTimeoutException e) {
                System.out.println("ACK timeout; retrying sequence " + sequence);
            }
        }

        throw new RuntimeException("No ACK received for sequence " + sequence);
    }

    public static void main(String[] args) throws Exception {
        try (Scanner scanner = new Scanner(System.in);
             DatagramSocket socket = new DatagramSocket()) {

            socket.setSoTimeout(2000);
            InetAddress serverAddress = InetAddress.getByName("127.0.0.1");

            System.out.print("Enter audio/video file path: ");
            Path filePath = Path.of(scanner.nextLine().trim());

            if (!java.nio.file.Files.isRegularFile(filePath)) {
                System.out.println("File not found.");
                return;
            }

            byte[] name = filePath.getFileName().toString()
                    .getBytes(StandardCharsets.UTF_8);
            socket.send(new DatagramPacket(name, name.length, serverAddress, PORT));

            byte[] startAckBuffer = new byte[32];
            DatagramPacket startAck =
                    new DatagramPacket(startAckBuffer, startAckBuffer.length);
            socket.receive(startAck);

            String reply = new String(
                    startAck.getData(),
                    startAck.getOffset(),
                    startAck.getLength(),
                    StandardCharsets.UTF_8
            );

            if (!reply.equals("START_ACK")) {
                System.out.println("Server did not acknowledge the file name.");
                return;
            }

            int sequence = 0;
            byte[] chunk = new byte[CHUNK_SIZE];

            try (FileInputStream file = new FileInputStream(filePath.toFile())) {
                int bytesRead;

                while ((bytesRead = file.read(chunk)) != -1) {
                    ByteBuffer packetData = ByteBuffer.allocate(4 + bytesRead);
                    packetData.putInt(sequence);
                    packetData.put(chunk, 0, bytesRead);

                    sendAndWaitForAck(
                            socket, packetData.array(), sequence, serverAddress
                    );

                    System.out.println("Sent and acknowledged chunk " + sequence);
                    sequence++;
                }
            }

            byte[] endPacket = ByteBuffer.allocate(4).putInt(-1).array();
            sendAndWaitForAck(socket, endPacket, -1, serverAddress);

            System.out.println("File transfer completed.");
        }
    }
}