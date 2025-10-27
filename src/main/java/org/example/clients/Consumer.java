package org.example.clients;

import org.example.Message;
import org.example.MessageUtils;

import java.io.DataInputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class Consumer {
    public static void main(String[] args) {
        try (Socket socket = new Socket("localhost", 6666);
             OutputStream outputStream = socket.getOutputStream();
             DataInputStream inputStream = new DataInputStream(socket.getInputStream())) {
            byte[] queueName = "myQueue121".getBytes(StandardCharsets.UTF_8);
            outputStream.write(0x03);
            outputStream.write(queueName.length); // 1 byte length
            outputStream.write(queueName);        // queue name bytes
            outputStream.flush();
            System.out.println("Message published successfully.");

            while (true) {
                int length = inputStream.readInt();
                if (length > 0) {
                    byte[] messageBytes = new byte[length];
                    inputStream.readFully(messageBytes);
                    String message = new String(messageBytes, StandardCharsets.UTF_8);
                    Message document = MessageUtils.deserializeFromString(message);
                    byte[] ackName = document.getId().getBytes(StandardCharsets.UTF_8);
                    outputStream.write(0x04);
                    outputStream.write(ackName.length); // 1 byte length
                    outputStream.write(ackName);        // queue name bytes
                    outputStream.flush();
                    System.out.println("Consumed message: " + document);
                } else {
                    System.out.println("No message available.");
                }
            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
