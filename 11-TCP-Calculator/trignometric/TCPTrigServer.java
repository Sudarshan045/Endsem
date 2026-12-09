import java.io.*;
import java.net.*;

public class TCPTrigServer {
    public static void main(String[] args) throws Exception {

        ServerSocket serverSocket = new ServerSocket(5000);
        System.out.println("Trig Server waiting for client...");

        Socket socket = serverSocket.accept();
        System.out.println("Client connected.");

        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

        // Read function name (sin, cos, tan) and angle from client
        String function = in.readLine();
        double angle = Double.parseDouble(in.readLine());

        double result = 0;
        double radians = Math.toRadians(angle); // Convert degrees to radians for Java Math functions

        // Perform trigonometric calculation
        if (function.equalsIgnoreCase("sin")) {
            result = Math.sin(radians);
        } else if (function.equalsIgnoreCase("cos")) {
            result = Math.cos(radians);
        } else if (function.equalsIgnoreCase("tan")) {
            result = Math.tan(radians);
        }

        // Send the result back to client
        out.println(result);
        System.out.println("Calculated " + function + "(" + angle + "°) = " + result);

        in.close();
        out.close();
        socket.close();
        serverSocket.close();
    }
}