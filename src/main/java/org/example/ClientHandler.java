package org.example;

import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ClientHandler implements Runnable {
    private final Socket clientSocket;

    public ClientHandler(Socket socket) {
        this.clientSocket = socket;
    }

    @Override
    public void run() {
        DataInputStream inputStream;
        try {
            inputStream = new DataInputStream(clientSocket.getInputStream());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        while (true) {
            try {
                byte commandCode = inputStream.readByte(); // 1 byte
                // Dispatch based on commandCode
                switch (commandCode) {
                    case 0x01: // CONNECT
                        int clientNameLength = inputStream.readUnsignedByte(); // 1 byte
                        byte[] clientNameBytes = new byte[clientNameLength];
                        inputStream.readFully(clientNameBytes);
                        String clientName = new String(clientNameBytes, StandardCharsets.UTF_8);
                        System.out.println("CONNECT: " + clientName);
                        break;
                    case 0x02: // PUBLISH
                        int queueNameLength = inputStream.readUnsignedByte(); // 1 byte
                        byte[] queueNameBytes = new byte[queueNameLength];
                        inputStream.readFully(queueNameBytes);
                        String queueName = new String(queueNameBytes, StandardCharsets.UTF_8);
                        int payloadLength = inputStream.readInt(); // 4 bytes
                        byte[] payloadBytes = new byte[payloadLength];
                        inputStream.readFully(payloadBytes);
                        String message = new String(payloadBytes, StandardCharsets.UTF_8);
                        System.out.println("PUBLISH : " + queueName + " MESSAGE: " + message);
                        MessageBroker.publish(queueName, message);
                        break;
                    case 0x03: // CONSUME
                        System.out.println("CONSUME");
                        int queueConsumeNameLength = inputStream.readUnsignedByte(); // 1 byte
                        byte[] queueConsumeNameBytes = new byte[queueConsumeNameLength];
                        inputStream.readFully(queueConsumeNameBytes);
                        String queueConsumeName = new String(queueConsumeNameBytes, StandardCharsets.UTF_8);
                        MessageBroker.consume(queueConsumeName, clientSocket);
                        break;
                    case 0x04: // ACKNOWLEDGE
                        System.out.println("ACKNOWLEDGE");
                        int idNameLength = inputStream.readUnsignedByte(); // 1 byte
                        byte[] idNameBytes = new byte[idNameLength];
                        inputStream.readFully(idNameBytes);
                        String idName = new String(idNameBytes, StandardCharsets.UTF_8);
                        MessageBroker.acknowledge(idName);
                        break;
                    default:
                        System.out.println("Unknown command: " + commandCode);
                }
            } catch (EOFException e) {
                System.out.println("Client disconnected.");
                break;
            } catch (IOException e) {
                System.out.println("Error reading from client: " + e.getMessage());
                break;
            }
        }
    }
}
