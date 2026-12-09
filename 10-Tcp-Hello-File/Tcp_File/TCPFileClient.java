import java.io.*;
import java.net.*;
import java.util.Scanner;

public class TCPFileClient {
    public static void main(String[] args) throws Exception {

        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter filename : ");
        String fileName = scanner.nextLine();

         
        Socket socket = new Socket("localhost", 5000);

         
        PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
        writer.println(fileName);

        FileInputStream fileIn = new FileInputStream(fileName);
        OutputStream out = socket.getOutputStream();

        byte[] buffer = new byte[1024];
        int n;

        while ((n = fileIn.read(buffer)) != -1) {
            out.write(buffer, 0, n);
        }

        System.out.println("File sent successfully.");

        fileIn.close();
        out.close();
        writer.close();
        socket.close();
        scanner.close();
    }
}