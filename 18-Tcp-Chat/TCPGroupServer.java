import java.io.*;
import java.net.*;
import java.util.Scanner;

public class TCPGroupServer {
    // Array to hold the output streams of up to 10 clients
    static PrintWriter[] clientWriters = new PrintWriter[10];
    static int clientCounter = 1;

    public static void main(String[] args) throws Exception {
        ServerSocket serverSocket = new ServerSocket(5000);
        System.out.println("TCP Group Server Started! Waiting for clients...");

        // THREAD 1: Background thread for the Server Operator to manually type ACKs
        Thread manualAckThread = new Thread(new Runnable() {
            public void run() {
                Scanner serverScanner = new Scanner(System.in);
                while (true) {
                    int targetClientId = serverScanner.nextInt();
                    
                    if (targetClientId >= 0 && targetClientId < clientWriters.length && clientWriters[targetClientId] != null) {
                        clientWriters[targetClientId].println("SERVER_ACK");
                        System.out.println(">>> Server manually ACK'd Client " + targetClientId);
                    } else {
                        System.out.println("Client " + targetClientId + " does not exist.");
                    }
                }
            }
        });
        manualAckThread.start();

        // MAIN THREAD: Accept new clients and broadcast their messages
        while (true) {
            Socket socket = serverSocket.accept();
            int myId = clientCounter++;
            
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            
            clientWriters[myId] = out; // Save client to the array
            
            out.println("Welcome! You are Client " + myId);
            System.out.println("--- Client " + myId + " joined the server! ---");

            // THREAD 2: Listen to this specific client forever
            Thread clientListener = new Thread(new Runnable() {
                public void run() {
                    try {
                        while (true) {
                            String msg = in.readLine();
                            if (msg == null) break; 
                            
                            String formattedMessage = "Client " + myId + ": " + msg;
                            System.out.println("Broadcasting: " + formattedMessage);

                            // BROADCAST: Send this message to EVERY client EXCEPT the sender
                            for (int i = 1; i < clientWriters.length; i++) {
                                if (clientWriters[i] != null && i != myId) {
                                    clientWriters[i].println(formattedMessage);
                                }
                            }
                        }
                    } catch (Exception e) {}
                }
            });
            clientListener.start();
        }
    }
}