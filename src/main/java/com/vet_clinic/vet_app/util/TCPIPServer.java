package com.vet_clinic.vet_app.util;

import java.net.ServerSocket;
import java.net.Socket;

public class TCPIPServer {

    // Must match SERVER_PORT in TCPIPClient
    private static final int SERVER_PORT = 5000;

    public static void main(String[] args) throws Exception {
        try (ServerSocket server = new ServerSocket(SERVER_PORT)) {
            System.out.println("=== Vet Clinic Server listening on port " + SERVER_PORT + " ===");

            while (true) {
                Socket client = server.accept();   // blocks only until a client connects
                System.out.println("Client connected: " + client.getRemoteSocketAddress());

                // One worker thread per client; the loop returns to accept() immediately
                Thread worker = new Thread(new ClientHandler(client));
                worker.start();
            }
        }
    }
}