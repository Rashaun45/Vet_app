package com.vet_clinic.vet_app.gui.plugins;

import com.vet_clinic.vet_app.gui.forms.PaymentsFrame;
import java.awt.Color;
import java.awt.event.KeyEvent;

public class PaymentPlugin extends FramePlugin {

    public PaymentPlugin() {
        super("payments", "Payments", "Payments made by owners", "Billing",
                KeyEvent.VK_M, KeyEvent.VK_0, new Color(0xB5DDA4), PaymentsFrame::new);
    }
}