import java.io.*;
import java.net.*;
import java.util.Scanner;

public class HelloClient {
    public static void main(String[] args) throws Exception {
        Socket socket = new Socket("localhost", 5000);
        System.out.println("Connected to Server!");

        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter message to Server (e.g., Hello Server!): ");
        String clientMsg = scanner.nextLine();
        out.println(clientMsg);

        String serverMsg = in.readLine();
        System.out.println("Server says: " + serverMsg);

        socket.close();
        scanner.close();
    }
}