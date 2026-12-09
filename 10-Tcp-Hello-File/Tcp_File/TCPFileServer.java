import java.io.*;
import java.net.*;

public class TCPFileServer {
    public static void main(String[] args) throws Exception {

        ServerSocket serverSocket = new ServerSocket(5000);
        System.out.println("Server waiting for client...");

        Socket socket = serverSocket.accept();
        System.out.println("Client connected.");

       
        BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        String fileName = reader.readLine();

        
        System.out.println("Receiving file: " + fileName);
        InputStream in = socket.getInputStream();
        FileOutputStream fileOut = new FileOutputStream("received_" + fileName);

        byte[] buffer = new byte[1024];
        int n;
        boolean isEmpty = true;

        while ((n = in.read(buffer)) != -1) {
            fileOut.write(buffer, 0, n);
            isEmpty = false;
        }
 
        if (isEmpty) {
            System.out.println("No data received. The file is empty.");
        } else {
            System.out.println("File received successfully.");
        }

        fileOut.close();
        in.close();
        reader.close();
        socket.close();
        serverSocket.close();
    }
}