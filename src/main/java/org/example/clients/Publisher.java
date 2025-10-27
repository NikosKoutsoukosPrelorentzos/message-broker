package org.example.clients;

import java.io.OutputStream;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

public class Publisher {
    public static void main(String[] args) {
        try (Socket socket = new Socket("localhost", 6666);
             OutputStream outputStream = socket.getOutputStream()) {

            // CONNECT
            outputStream.write(0x01); // Command code for CONNECT
            byte[] clientId = "client123".getBytes(StandardCharsets.UTF_8);
            outputStream.write(clientId.length); // 1 byte length
            outputStream.write(clientId);        // client ID bytes
            outputStream.flush();

            // PUBLISH
            outputStream.write(0x02); // Command code for PUBLISH
            byte[] queueName = "myQueue121".getBytes(StandardCharsets.UTF_8);
            outputStream.write(queueName.length); // 1 byte length
            outputStream.write(queueName);        // queue name bytes

            byte[] message = "Hello from client! 64654654".getBytes(StandardCharsets.UTF_8);
            byte[] messageLength = ByteBuffer.allocate(4).putInt(message.length).array();
            outputStream.write(messageLength); // 4 bytes message length
            outputStream.write(message);       // message bytes
            outputStream.flush();

            System.out.println("Message published successfully.");

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
