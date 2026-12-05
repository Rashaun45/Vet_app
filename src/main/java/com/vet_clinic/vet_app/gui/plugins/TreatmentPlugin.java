package com.vet_clinic.vet_app.gui.plugins;

import com.vet_clinic.vet_app.gui.forms.TreatmentsFrame;
import java.awt.Color;
import java.awt.event.KeyEvent;

public class TreatmentPlugin extends FramePlugin {

    public TreatmentPlugin() {
        super("treatments", "Treatments", "Treatments given for a diagnosis", "Medical",
                KeyEvent.VK_T, KeyEvent.VK_8, new Color(0xA9D5C0), TreatmentsFrame::new);
    }
}