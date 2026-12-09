import java.net.*;
import java.io.*;
import java.util.Random;

public class ReceiverSR {
    public static void main(String[] args) throws Exception {
        ServerSocket serverSocket = new ServerSocket(3333);
        System.out.println("Selective Repeat Receiver is running...");
        
        Socket socket = serverSocket.accept();
        DataInputStream in = new DataInputStream(socket.getInputStream());
        DataOutputStream out = new DataOutputStream(socket.getOutputStream());

        int base = 0; 
        boolean[] received = new boolean[1000]; 
        Random rand = new Random();

        while (true) {
            try {
                String data = in.readUTF(); 
                
                String[] parts = data.split(":");
                if (parts.length == 3 && parts[0].equals("Frame")) {
                    int receivedAbs = Integer.parseInt(parts[1].trim());
                    int receivedSeqNo = Integer.parseInt(parts[2].trim());
                    
                    System.out.println("\nArrived: Frame " + receivedAbs + " (SeqNo: " + receivedSeqNo + ")");

                    if (rand.nextInt(10) < 3) {
                        System.out.println("Simulated Drop for Frame " + receivedAbs + " (SeqNo: " + receivedSeqNo + ")");
                        continue;
                    }

                    String ackMsg = "ACK:" + receivedAbs + ":" + receivedSeqNo;
                    out.writeUTF(ackMsg);

                    if (receivedAbs >= base) {
                        received[receivedAbs] = true;
                        System.out.println("Accepted & Buffered Frame " + receivedAbs + ". Sent " + ackMsg);
                        
                        while (received[base]) {
                            System.out.println("--> Delivering Frame " + base + " to Application Layer.");
                            base++;
                        }
                    } else {
                        System.out.println("Duplicate/Old Frame " + receivedAbs + ". Resent " + ackMsg);
                    }
                }
            } catch (EOFException e) {
                System.out.println("\nSender disconnected. All frames received successfully!");
                break;
            }
        }
        
        socket.close();
        serverSocket.close();
    }
}