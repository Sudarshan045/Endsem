import java.io.*;
import java.net.*;
import java.util.Scanner;

public class TCPCalculatorClient {
    public static void main(String[] args) throws Exception {

        Scanner scanner = new Scanner(System.in);

        // Take inputs from user
        System.out.print("Enter first number: ");
        double num1 = scanner.nextDouble();

        System.out.print("Enter operator (+, -, *, /): ");
        char operator = scanner.next().charAt(0);

        System.out.print("Enter second number: ");
        double num2 = scanner.nextDouble();

        Socket socket = new Socket("localhost", 5000);

        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));



        /*
        ------------------------
C            out.println(num1);
        out.println(operator);
        out.println(num2)                       
        
        
                        calculayed 100                        S
        -------------------------
        
        
        */
        // Send numbers and operator to the server
        out.println(num1);
        out.println(operator);
        out.println(num2);

        // Receive the final result from the server
        String result = in.readLine();
        System.out.println("Result from server: " + result);

        scanner.close();
        out.close();
        in.close();
        socket.close();
    }
}