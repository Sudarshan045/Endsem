import java.io.*;
import java.net.*;
import java.util.*;

public class client {

    public static void main(String[] args) {

        try {

            Socket socket = new Socket("localhost", 5000);

            System.out.println("Connected to server!");

            DataInputStream in =
                    new DataInputStream(socket.getInputStream());

            DataOutputStream out =
                    new DataOutputStream(socket.getOutputStream());

            Scanner sc = new Scanner(System.in);            while (true) {

                System.out.println("\n===== MENU =====");
                System.out.println("1. Say Hello");
                System.out.println("2. Transfer Text File");
                System.out.println("3. Arithmetic Calculation");
                System.out.println("4. Trigonometric Calculation");
                System.out.println("5. Exit");

                System.out.print("Enter your choice: ");

                int choice = sc.nextInt();
                sc.nextLine();

                out.writeInt(choice);
                out.flush();


                // ---------------- SAY HELLO ----------------
                if (choice == 1) {

                    System.out.print("Enter message: ");

                    String message = sc.nextLine();

                    out.writeUTF(message);
                    out.flush();

                    String reply = in.readUTF();

                    System.out.println("Server says: " + reply);
                }


                // ---------------- FILE TRANSFER ----------------
                else if (choice == 2) {

                    System.out.print("Enter text file name: ");

                    String fileName = sc.nextLine();

                    File file = new File(fileName);

                    if (!file.exists()) {

                        System.out.println("File not found!");

                        out.writeLong(0);
                        out.flush();

                        System.out.println(in.readUTF());

                        continue;
                    }

                    FileInputStream fileIn =
                            new FileInputStream(file);

                    out.writeLong(file.length());

                    byte[] buffer = new byte[1024];

                    int bytesRead;

                    while ((bytesRead = fileIn.read(buffer)) != -1) {

                        out.write(buffer, 0, bytesRead);
                    }

                    out.flush();

                    fileIn.close();

                    System.out.println(in.readUTF());
                }


                // ---------------- ARITHMETIC ----------------
                else if (choice == 3) {

                    System.out.print(
                            "Enter expression (example 3+4): "
                    );

                    String expression = sc.nextLine();

                    out.writeUTF(expression);
                    out.flush();

                    double result = in.readDouble();

                    System.out.println("Result = " + result);
                }


                // ---------------- TRIGONOMETRIC ----------------
                else if (choice == 4) {

                    System.out.print(
                            "Enter function (sin/cos/tan): "
                    );

                    String function = sc.nextLine();

                    System.out.print(
                            "Enter angle in degrees: "
                    );

                    double angle = sc.nextDouble();
                    sc.nextLine();

                    out.writeUTF(function);
                    out.writeDouble(angle);
                    out.flush();

                    double result = in.readDouble();

                    System.out.println(
                            function + "(" + angle + ") = " + result
                    );
                }


                // ---------------- EXIT ----------------
                else if (choice == 5) {

                    System.out.println("Disconnected from server.");

                    break;
                }

                else {

                    System.out.println("Invalid choice!");
                }
            }

            socket.close();
            sc.close();

        }
        catch (Exception e) {

            System.out.println(e);
        }
    }
}