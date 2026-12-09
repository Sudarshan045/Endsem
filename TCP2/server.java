import java.io.*;
import java.net.*;
import java.util.Scanner;

public class server {

    public static void main(String[] args) {

        try {
            ServerSocket serverSocket = new ServerSocket(5000);

            System.out.println("Server started...");
            System.out.println("Waiting for client...");

            Socket socket = serverSocket.accept();

            System.out.println("Client connected!");

            DataInputStream in = new DataInputStream(socket.getInputStream());
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());

            while (true) {

                int choice = in.readInt();

                // ---------------- SAY HELLO ----------------
                if (choice == 1) {

                    String message = in.readUTF();

                    System.out.println("Client says: " + message);

                    // Server manually enters reply
                    Scanner sc = new Scanner(System.in);

                    System.out.print("Enter reply to Client: ");
                    String reply = sc.nextLine();

                    // Send reply to client
                    out.writeUTF(reply);
                    out.flush();
                }

                // ---------------- FILE TRANSFER ----------------
                else if (choice == 2) {

                    long fileSize = in.readLong();

                    FileOutputStream fileOut =
                            new FileOutputStream("received.txt");

                    byte[] buffer = new byte[1024];

                    long remaining = fileSize;

                    while (remaining > 0) {

                        int bytesRead = in.read(
                                buffer,
                                0,
                                (int) Math.min(buffer.length, remaining)
                        );

                        if (bytesRead == -1)
                            break;

                        fileOut.write(buffer, 0, bytesRead);

                        remaining -= bytesRead;
                    }

                    fileOut.close();

                    System.out.println("File received successfully.");
                    System.out.println("Saved as received.txt");

                    out.writeUTF("File received and saved as received.txt");
                    out.flush();
                }

                // ---------------- ARITHMETIC ----------------
                else if (choice == 3) {

                    String expression = in.readUTF();

                    System.out.println("Expression received: " + expression);

                    double result = calculate(expression);

                    out.writeDouble(result);
                    out.flush();
                }

                // ---------------- TRIGONOMETRIC ----------------
                else if (choice == 4) {

                    String function = in.readUTF();
                    double angle = in.readDouble();

                    double radians = Math.toRadians(angle);

                    double result = 0;

                    if (function.equalsIgnoreCase("sin")) {
                        result = Math.sin(radians);
                    }
                    else if (function.equalsIgnoreCase("cos")) {
                        result = Math.cos(radians);
                    }
                    else if (function.equalsIgnoreCase("tan")) {
                        result = Math.tan(radians);
                    }

                    System.out.println(
                            "Calculated: " + function + "(" + angle + ")"
                    );

                    out.writeDouble(result);
                    out.flush();
                }

                // ---------------- EXIT ----------------
                else if (choice == 5) {

                    System.out.println("Client disconnected.");
                    break;
                }
            }

            socket.close();
            serverSocket.close();

        }
        catch (Exception e) {
            System.out.println(e);
        }
    }


    // Function for arithmetic calculation
    public static double calculate(String expression) {

        expression = expression.replaceAll("\\s+", "");

        if (expression.contains("+")) {

            String[] parts = expression.split("\\+");

            return Double.parseDouble(parts[0])
                    + Double.parseDouble(parts[1]);
        }

        else if (expression.contains("-")) {

            String[] parts = expression.split("-");

            return Double.parseDouble(parts[0])
                    - Double.parseDouble(parts[1]);
        }

        else if (expression.contains("*")) {

            String[] parts = expression.split("\\*");

            return Double.parseDouble(parts[0])
                    * Double.parseDouble(parts[1]);
        }

        else if (expression.contains("/")) {

            String[] parts = expression.split("/");

            return Double.parseDouble(parts[0])
                    / Double.parseDouble(parts[1]);
        }

        return 0;
    }
}