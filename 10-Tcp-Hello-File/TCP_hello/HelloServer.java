import java.io.*;
import java.net.*;
import java.util.Scanner;

public class HelloServer {
    public static void main(String[] args) throws Exception {
        ServerSocket serverSocket = new ServerSocket(5000);
        System.out.println("Server waiting on port 5000...");

        Socket socket = serverSocket.accept();
        System.out.println("Client connected!");

        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        Scanner scanner = new Scanner(System.in);

        String clientMsg = in.readLine();
        System.out.println("Client says: " + clientMsg);

        System.out.print("Enter reply to Client (e.g., Hello Client!): ");
        String serverMsg = scanner.nextLine();
        out.println(serverMsg);

        socket.close();
        serverSocket.close();
        scanner.close();
    }
}