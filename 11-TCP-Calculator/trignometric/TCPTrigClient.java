import java.io.*;
import java.net.*;
import java.util.Scanner;

public class TCPTrigClient {
    public static void main(String[] args) throws Exception {

        Scanner scanner = new Scanner(System.in);

        // Take inputs from user
        System.out.print("Enter trig function (sin, cos, tan): ");
        String function = scanner.nextLine();
    

        System.out.print("Enter angle in degrees: ");
        double angle = scanner.nextDouble();

        Socket socket = new Socket("localhost", 5000);

        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        // Send function and angle to the server
        out.println(function);
        out.println(angle);

        // Receive the final result from the server
        String result = in.readLine();
        System.out.println("Result from server: " + result);

        scanner.close();
        out.close();
        in.close();
        socket.close();
    }
}