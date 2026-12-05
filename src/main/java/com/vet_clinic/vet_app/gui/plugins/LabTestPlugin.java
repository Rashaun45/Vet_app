package com.vet_clinic.vet_app.gui.plugins;

import com.vet_clinic.vet_app.gui.forms.LabTestsFrame;
import java.awt.Color;
import java.awt.event.KeyEvent;

public class LabTestPlugin extends FramePlugin {

    public LabTestPlugin() {
        super("labtests", "Lab Tests", "Tests ordered by vets and their results", "Medical",
                KeyEvent.VK_L, KeyEvent.VK_9, new Color(0xD5E8B0), LabTestsFrame::new);
    }
}