package com.vet_clinic.vet_app.util;

import com.vet_clinic.vet_app.model.AppointmentVisit;
import com.vet_clinic.vet_app.model.Owner;
import com.vet_clinic.vet_app.model.Payment;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ClientHandler implements Runnable {

    private static final Logger LOGGER = LogManager.getLogger(ClientHandler.class);

    // Shared by all handlers; AtomicInteger keeps the count thread-safe
    private static final AtomicInteger activeClients = new AtomicInteger(0);

    // Only allow your model classes plus the types they contain.
    // Anything else is rejected, which protects against malicious serialized data.
    private static final ObjectInputFilter FILTER = ObjectInputFilter.Config.createFilter(
            "com.vet_clinic.vet_app.model.*;java.sql.Timestamp;java.util.Date;java.lang.*;!*");

    private final Socket client;

    public ClientHandler(Socket client) {
        this.client = client;
    }

    @Override
    public void run() {
        String thread = Thread.currentThread().getName();
        LOGGER.info("[{}] Handling {} - active clients: {}",
                thread, client.getRemoteSocketAddress(), activeClients.incrementAndGet());

        try (ObjectInputStream in = new ObjectInputStream(client.getInputStream())) {
            in.setObjectInputFilter(FILTER);

            // Keep reading until the client closes the connection (EOFException)
            while (true) {
                Object received = in.readObject();
                handle(received);
            }

        } catch (EOFException e) {
            // Normal: client finished sending and closed the socket
            LOGGER.debug("[{}] The client finished sending", thread);

        } catch (IOException | ClassNotFoundException e) {
            // Network problem, bad data, or a class the filter rejected: this client only
            LOGGER.warn("[{}] Client error ({}): {}", thread, client.getRemoteSocketAddress(), e.toString(), e);

        } catch (Exception e) {
            // Part D: anything unexpected stays inside this thread; the server keeps running
            LOGGER.error("[{}] Unexpected error - this client is dropped but the server keeps running", thread, e);

        } finally {
            try {
                client.close();
            } catch (IOException e) {
                LOGGER.debug("[{}] Error while closing the client socket", thread, e);
            }
            LOGGER.info("[{}] Client disconnected - active clients: {}", thread, activeClients.decrementAndGet());
        }
    }

    private void handle(Object obj) {
        String thread = Thread.currentThread().getName();

        if (obj instanceof Owner owner) {
            LOGGER.info("[{}] Received Owner: {}", thread, owner);
            // TODO: save the owner (e.g. through your repository/service)
        } else if (obj instanceof AppointmentVisit visit) {
            LOGGER.info("[{}] Received AppointmentVisit: {}", thread, visit);
            // TODO: save the appointment
        } else if (obj instanceof Payment payment) {
            LOGGER.info("[{}] Received Payment: {}", thread, payment);
            // TODO: save the payment
        } else {
            LOGGER.warn("[{}] Unknown object type: {}", thread, obj.getClass().getName());
        }
    }
}