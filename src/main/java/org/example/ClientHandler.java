package org.example;

import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class ClientHandler implements Runnable {
    private final Client client;
    private final MessageBroker messageBroker;

    public ClientHandler(Client client, MessageBroker messageBroker) {
        this.client = client;
        this.messageBroker = messageBroker;
    }

    @Override
    public void run() {
        DataInputStream inputStream = client.getDataInputStream();
        String queueConsumeName = null;
        try {
            while (true) {
                byte commandCode = inputStream.readByte(); // 1 byte
                // Dispatch based on commandCode
                switch (commandCode) {
                    case 0x01: // CONNECT
                        System.out.println("CONNECT");
                        String clientName = convertBytesToString(inputStream);
                        System.out.println("CONNECT: " + clientName);
                        break;
                    case 0x02: // PUBLISH
                        System.out.println("PUBLISH");
                        String queueName = convertBytesToString(inputStream);
                        String message = convertBytesToMessage(inputStream);
                        System.out.println("PUBLISH : " + queueName + " MESSAGE: " + message);
                        messageBroker.publish(queueName, message);
                        break;
                    case 0x03: // CONSUME
                        System.out.println("CONSUME");
                        queueConsumeName = convertBytesToString(inputStream);
                        messageBroker.consumeQueuedMessages(queueConsumeName, client);
                        break;
                    case 0x04: // ACKNOWLEDGE
                        System.out.println("ACKNOWLEDGE");
                        String idName = convertBytesToString(inputStream);
                        messageBroker.acknowledgeMessage(idName);
                        break;
                    default:
                        System.out.println("Unknown command: " + commandCode);
                }
            }
        } catch (EOFException e) {
            System.out.println("Client disconnected.");
            if (queueConsumeName != null && !queueConsumeName.isEmpty()) {
                messageBroker.removeConsumerFromQueue(queueConsumeName);
            }
        } catch (IOException e) {
            System.out.println("Error reading from client: " + e.getMessage());
        }
    }

    private String convertBytesToString(DataInputStream inputStream) throws IOException {
        int byteLength = inputStream.readUnsignedByte(); // 1 byte
        byte[] strBytes = new byte[byteLength];
        inputStream.readFully(strBytes);
        return new String(strBytes, StandardCharsets.UTF_8);
    }

    private String convertBytesToMessage(DataInputStream inputStream) throws IOException {
        int payloadLength = inputStream.readInt(); // 4 bytes
        byte[] payloadBytes = new byte[payloadLength];
        inputStream.readFully(payloadBytes);
        return new String(payloadBytes, StandardCharsets.UTF_8);
    }
}
