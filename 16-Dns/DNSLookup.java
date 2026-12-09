import java.net.InetAddress;
import java.util.Scanner;

public class DNSLookup {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        while (true) {
            System.out.println("\n--- DNS Lookup Tool ---");
            System.out.println("1. URL/Hostname to IP Address (Forward DNS)");
            System.out.println("2. IP Address to URL/Hostname (Reverse DNS)");
            System.out.println("3. Exit");
            System.out.print("Enter your choice (1, 2, or 3): ");
            
            int choice = scanner.nextInt();
            scanner.nextLine(); 
            if (choice == 3) {
                System.out.println("Exiting program...");
                break;  
            }

            try {
                if (choice == 1) {
                    System.out.print("Enter URL (e.g., google.com): ");
                    String url = scanner.nextLine();
                    InetAddress address = InetAddress.getByName(url);
                    System.out.println("Resolved IP Address: " + address.getHostAddress());
                } 
                else if (choice == 2) {
                    System.out.print("Enter IP Address (e.g., 8.8.8.8): ");
                    String ip = scanner.nextLine();
                    InetAddress address = InetAddress.getByName(ip);
                    System.out.println("Resolved URL/Host Name: " + address.getHostName());
                } 
                else {
                    System.out.println("Invalid choice! Please enter 1, 2, or 3.");
                }
            } catch (Exception e) {
                System.out.println("Error: Could not resolve the given address. Please check your spelling or internet connection.");
            }
        }
        
        scanner.close();
    }
}