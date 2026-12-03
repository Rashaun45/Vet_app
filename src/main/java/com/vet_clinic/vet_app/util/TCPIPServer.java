package com.vet_clinic.vet_app.util;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TCPIPServer {

    // Must stay the FIRST thing in the class, before the LOGGER line.
    // The server is its own program, so it writes to logs/server.log
    // instead of sharing a file with the client or the GUI.
    static {
        System.setProperty("log.name", "server");
    }

    private static final Logger LOGGER = LogManager.getLogger(TCPIPServer.class);

    // Must match SERVER_PORT in TCPIPClient
    private static final int SERVER_PORT = 5000;

    // Used to give each worker thread a readable name: client-1, client-2, ...
    private static final AtomicInteger THREAD_COUNTER = new AtomicInteger(0);

    public static void main(String[] args) {
        try (ServerSocket server = new ServerSocket(SERVER_PORT)) {
            LOGGER.info("=== Vet Clinic Server listening on port {} ===", SERVER_PORT);

            while (true) {
                try {
                    Socket client = server.accept();   // blocks only until a client connects
                    LOGGER.info("Client connected: {}", client.getRemoteSocketAddress());

                    // One worker thread per client; the loop returns to accept() immediately
                    Thread worker = new Thread(new ClientHandler(client), "client-" + THREAD_COUNTER.incrementAndGet());
                    worker.start();
                    LOGGER.debug("Started worker thread {}", worker.getName());

                } catch (IOException e) {
                    // One failed accept must not stop the server for everyone else
                    LOGGER.error("Could not accept a client connection", e);
                }
            }

        } catch (IOException e) {
            // Usually: the port is already in use, or the server is already running
            LOGGER.fatal("The server could not start on port {}", SERVER_PORT, e);
        }
    }
}