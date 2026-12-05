package com.vet_clinic.vet_app.gui.plugins;

import com.vet_clinic.vet_app.gui.forms.DiagnosesFrame;
import java.awt.Color;
import java.awt.event.KeyEvent;

public class DiagnosisPlugin extends FramePlugin {

    public DiagnosisPlugin() {
        super("diagnoses", "Diagnoses", "Diagnoses recorded by vets", "Medical",
                KeyEvent.VK_D, KeyEvent.VK_7, new Color(0xC9E3A5), DiagnosesFrame::new);
    }
}