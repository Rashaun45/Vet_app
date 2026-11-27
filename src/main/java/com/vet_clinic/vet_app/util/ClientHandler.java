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

public class ClientHandler implements Runnable {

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
        System.out.println("Active clients: " + activeClients.incrementAndGet());

        try (ObjectInputStream in = new ObjectInputStream(client.getInputStream())) {
            in.setObjectInputFilter(FILTER);

            // Keep reading until the client closes the connection (EOFException)
            while (true) {
                Object received = in.readObject();
                handle(received);
            }

        } catch (EOFException e) {
            // Normal: client finished sending and closed the socket

        } catch (IOException | ClassNotFoundException e) {
            // Network problem, bad data, or a class the filter rejected: this client only
            System.err.println("Client error (" + client.getRemoteSocketAddress() + "): " + e);

        } catch (Exception e) {
            // Part D: anything unexpected stays inside this thread; the server keeps running
            System.err.println("Unexpected error in " + Thread.currentThread().getName() + ": " + e);

        } finally {
            try { client.close(); } catch (IOException ignored) {}
            System.out.println("Client disconnected. Active clients: " + activeClients.decrementAndGet());
        }
    }

    private void handle(Object obj) {
        if (obj instanceof Owner owner) {
            System.out.println("Received Owner: " + owner);
            // TODO: save the owner (e.g. through your repository/service)
        } else if (obj instanceof AppointmentVisit visit) {
            System.out.println("Received AppointmentVisit: " + visit);
            // TODO: save the appointment
        } else if (obj instanceof Payment payment) {
            System.out.println("Received Payment: " + payment);
            // TODO: save the payment
        } else {
            System.err.println("Unknown object type: " + obj.getClass().getName());
        }
    }
}