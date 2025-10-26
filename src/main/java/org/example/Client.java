package org.example;

import lombok.Data;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

@Data
public class Client {
    private final Socket socket;
    private final DataInputStream dataInputStream;
    private final DataOutputStream dataOutputStream;

    public Client(Socket socket, InputStream dataInputStream, OutputStream dataOutputStream) {
        this.socket = socket;
        this.dataInputStream = new DataInputStream(dataInputStream);
        this.dataOutputStream = new DataOutputStream(dataOutputStream);
    }

    public void sendMessageToClient(Message message) {
        try {
            byte[] messageBytes =
                    Objects.requireNonNull(MessageUtils.serializeToJson(message))
                            .getBytes(StandardCharsets.UTF_8);
            dataOutputStream.writeInt(messageBytes.length); // 4 bytes length
            dataOutputStream.write(messageBytes);           // message bytes
            dataOutputStream.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
