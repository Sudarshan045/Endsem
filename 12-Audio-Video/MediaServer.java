import java.io.*;
import java.net.*;

public class MediaServer {
    public static void main(String[] args) throws Exception {
        ServerSocket serverSocket = new ServerSocket(5000);
        System.out.println("Media Server waiting on port 5000...");

        Socket socket = serverSocket.accept();
        System.out.println("Client connected!");

         
        BufferedReader inText = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        String originalFilename = inText.readLine();
        System.out.println("Incoming file: " + originalFilename);

        
        String targetFilename = "";
        if (originalFilename.endsWith(".mp3") || originalFilename.endsWith(".wav") || originalFilename.endsWith(".aac")) {
            targetFilename = "received_" + originalFilename;
            System.out.println("[+] Valid Audio format accepted.");
        } else if (originalFilename.endsWith(".mp4") || originalFilename.endsWith(".mkv") || originalFilename.endsWith(".avi")) {
            targetFilename = "received_" + originalFilename;
            System.out.println("[+] Valid Video format accepted.");
        } else {
            System.out.println("[!] ERROR: Unsupported file type rejected!");
            socket.close();
            serverSocket.close();
            return;
        }

        FileOutputStream fileOut = new FileOutputStream(targetFilename);
        InputStream in = socket.getInputStream();

        byte[] buffer = new byte[8192];
        int bytesRead;

        while ((bytesRead = in.read(buffer)) != -1) {
            fileOut.write(buffer, 0, bytesRead);
        }

        System.out.println("File successfully received and saved as: " + targetFilename);

        fileOut.close();
        socket.close();
        serverSocket.close();
    }
}





/*


Client
filename msend

server read filename



client file--> buffer --> output pipeline write

server piplien read --> buffer --> target file wirte




*/






/*

serversocket 5000

socket . accept

bufferREadere inText = Buffereader(InputStreamReader(socket.getInputstream)


stirng original = intext.readline()

.mp3 .wav .aac
.mp4 .mkv .avi
valid -- accept


targetfilename = "received_" + originalfilename


FileOutputStream fileOut = new FileOutputStream(targetFilename)
inputstream in = socket.getInputStream()

buffer 8192

byteread


for(bytread (in)  !=-1)







*/