import java.io.*;
import java.net.*;
import java.util.Scanner;

public class TCPGroupClient {
    // Flag to prevent sending multiple messages before an ACK
    static boolean isWaiting = false; 

    public static void main(String[] args) throws Exception {
        Socket socket = new Socket("localhost", 5000);
        
        // THREAD 1 (Background): Listen for group messages AND Server ACKs
        Thread receiveThread = new Thread(new Runnable() {
            public void run() {
                try {
                    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                    while (true) {
                        String incomingMsg = in.readLine();
                        
                        if (incomingMsg != null && incomingMsg.equals("SERVER_ACK")) {
                            isWaiting = false; // Allow the user to send again
                            System.out.println("ACK received. Send msg:");
                        } else if (incomingMsg != null) {
                            // Print messages from other clients
                            System.out.println(incomingMsg);
                        }
                    }
                } catch (Exception e) {}
            }
        });
        receiveThread.start();

        // THREAD 2 (Main): Read keyboard and send messages
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        Scanner scanner = new Scanner(System.in);
        
        while (true) {
            String myMsg = scanner.nextLine();
            
            if (isWaiting) {
                System.out.println("Waiting for ACK...");
            } else {
                out.println(myMsg);
                isWaiting = true; 
                System.out.println("Waiting for ACK...");
            }
        }
    }
}