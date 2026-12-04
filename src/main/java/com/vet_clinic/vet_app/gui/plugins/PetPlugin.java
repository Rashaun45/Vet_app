package com.vet_clinic.vet_app.gui.plugins;

import com.vet_clinic.vet_app.gui.forms.PetsFrame;
import java.awt.Color;
import java.awt.event.KeyEvent;

public class PetPlugin extends FramePlugin {

    public PetPlugin() {
        super("pets", "Pets", "Animals registered at the clinic", "Clients",
                KeyEvent.VK_P, KeyEvent.VK_2, new Color(0x3F7CAC), PetsFrame::new);
    }
}