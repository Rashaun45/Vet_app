package com.vet_clinic.vet_app.gui.plugins;

import com.vet_clinic.vet_app.gui.forms.AppointmentsFrame;
import java.awt.Color;
import java.awt.event.KeyEvent;

public class AppointmentPlugin extends FramePlugin {

    public AppointmentPlugin() {
        super("appointments", "Appointments", "Booked visits for pets", "Scheduling",
                KeyEvent.VK_A, KeyEvent.VK_3, new Color(0xF0D27A), AppointmentsFrame::new);
    }
}