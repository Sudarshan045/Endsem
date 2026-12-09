import java.net.*;
import java.io.*;
import java.util.Scanner;

public class SenderSR {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        
        System.out.print("Enter number of bits for sequence number (r): ");
        int r = scanner.nextInt();
        
        int windowSize = (int) Math.pow(2, r - 1);
        int ASN = (int) Math.pow(2, r); 
        System.out.println("Calculated Selective Repeat Window Size: " + windowSize);
        
        System.out.print("Enter total number of frames to send: ");
        int totalFrames = scanner.nextInt();
        
        Socket socket = new Socket("localhost", 3333);
        socket.setSoTimeout(2000); 
        
        DataOutputStream out = new DataOutputStream(socket.getOutputStream());
        DataInputStream in = new DataInputStream(socket.getInputStream());

        int base = 0;
        int nextSeqNum = 0;
        boolean[] acked = new boolean[totalFrames];

        while (base < totalFrames) {
            while (nextSeqNum < base + windowSize && nextSeqNum < totalFrames) {
                int seqNo = nextSeqNum % ASN; 
                out.writeUTF("Frame:" + nextSeqNum + ":" + seqNo);
                System.out.println("Sent Frame " + nextSeqNum + " (SeqNo: " + seqNo + ")");
                nextSeqNum++;
            }

            try {
                String ack = in.readUTF(); 
                System.out.println("Received: " + ack);

                if (ack.startsWith("ACK:")) {
                    int ackNum = Integer.parseInt(ack.split(":")[1]); 
                    
                    if (ackNum >= base && ackNum < totalFrames) {
                        acked[ackNum] = true;
                    }
                    
                    while (base < totalFrames && acked[base]) {
                        base++;
                    }
                }
            } catch (SocketTimeoutException e) {
                System.out.println("Timeout! Selectively retransmitting unacknowledged frames...");
                for (int i = base; i < nextSeqNum; i++) {
                    if (!acked[i]) {
                        int seqNo = i % ASN;
                        out.writeUTF("Frame:" + i + ":" + seqNo);
                        System.out.println("Resent Frame " + i + " (SeqNo: " + seqNo + ")");
                    }
                }
            }
        }
        
        System.out.println("All frames sent successfully!");
        socket.close();
        scanner.close();
    }
}