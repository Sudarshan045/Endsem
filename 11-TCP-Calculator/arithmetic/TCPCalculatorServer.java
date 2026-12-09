    import java.io.*;
    import java.net.*;

    public class TCPCalculatorServer {
        public static void main(String[] args) throws Exception {

            ServerSocket serverSocket = new ServerSocket(5000);
            System.out.println("Calculator Server waiting for client...");

            Socket socket = serverSocket.accept();
            System.out.println("Client connected.");

            // Setup readers and writers to talk with client
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

            // Read two numbers and the operator from client
            double num1 = Double.parseDouble(in.readLine());
            char operator = in.readLine().charAt(0);
            double num2 = Double.parseDouble(in.readLine());

            double result = 0;

            // Perform calculation
            if (operator == '+') {
                result = num1 + num2;
            } else if (operator == '-') {
                result = num1 - num2;
            } else if (operator == '*') {
                result = num1 * num2;
            } else if (operator == '/') {
                result = num1 / num2;
            }

            // Send the result back to client
            out.println(result);
            System.out.println("Calculation done. Result sent: " + result);

            in.close();
            out.close();
            socket.close();
            serverSocket.close();
        }
    }