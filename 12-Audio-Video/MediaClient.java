import java.io.*;
import java.net.*;
import java.util.Scanner;

public class MediaClient {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("Select media category:");
        System.out.println("1. Audio");
        System.out.println("2. Video");
        System.out.print("Enter your choice (1 or 2): ");
        int choice = scanner.nextInt();
        scanner.nextLine();  

        String filename = "";

        if (choice == 1) {
            System.out.print("Enter audio filename (e.g., song.mp3): ");
            filename = scanner.nextLine().trim();
            
             
            if (!(filename.endsWith(".mp3") || filename.endsWith(".wav") || filename.endsWith(".aac"))) {
                System.out.println("[!] Error: Invalid audio format! Must be .mp3, .wav, or .aac");
                scanner.close();
                return;
            }
        } else if (choice == 2) {
            System.out.print("Enter video filename (e.g., movie.mp4): ");
            filename = scanner.nextLine().trim();
            
            
            if (!(filename.endsWith(".mp4") || filename.endsWith(".mkv") || filename.endsWith(".avi"))) {
                System.out.println("[!] Error: Invalid video format! Must be .mp4, .mkv, or .avi");
                scanner.close();
                return;
            }
        } else {
            System.out.println("[!] Error: Invalid selection choice! Please enter 1 or 2.");
            scanner.close();
            return;
        }

        Socket socket = new Socket("localhost", 5000);
        System.out.println("Connected to Server! Sending file details...");

        
        PrintWriter outText = new PrintWriter(socket.getOutputStream(), true);
        outText.println(filename);

        
        FileInputStream fileIn = new FileInputStream(filename);
        OutputStream out = socket.getOutputStream();

        byte[] buffer = new byte[8192];
        int bytesRead;

        /*
        20,000 bytes
        file ---> load --> buffer (default 8192 bytes)  20000-8192 = 11808

        file --> 8192 load bytes --> buffer 11808-8192 = 3616
        file --> 3616 load byte --> buffer 

        file -1= load 
        bytesRead = -1
        
        */
        while ((bytesRead = fileIn.read(buffer)) != -1) {
            out.write(buffer, 0, bytesRead);
        }

        System.out.println("Media file '" + filename + "' sent successfully!");

        fileIn.close();
        socket.close();
        scanner.close();
    }
}