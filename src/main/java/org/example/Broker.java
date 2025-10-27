package org.example;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Broker {
    public static void main(String[] args) {
        try {
            MongoDBConnector mongoDBConnector = new MongoDBConnector();
            MessageBroker broker = new MessageBroker(mongoDBConnector);
            ServerSocket serverSocket = new ServerSocket(6666);
            while (true) {
                Socket clientSocket = serverSocket.accept();
                Client client = new Client(clientSocket, clientSocket.getInputStream(), clientSocket.getOutputStream());
                new Thread(new ClientHandler(client, broker)).start();
            }
        } catch (IOException e) {
            System.out.println("Error opening client socket: " + e.getMessage());
        }
    }
}

