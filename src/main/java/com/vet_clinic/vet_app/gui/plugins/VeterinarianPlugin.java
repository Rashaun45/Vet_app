package com.vet_clinic.vet_app.gui.plugins;

import com.vet_clinic.vet_app.gui.forms.VetsFrame;
import java.awt.Color;
import java.awt.event.KeyEvent;

public class VeterinarianPlugin extends FramePlugin {

    public VeterinarianPlugin() {
        super("vets", "Vets", "Veterinarians working at the clinic", "People",
                KeyEvent.VK_V, KeyEvent.VK_5, new Color(0xA8D8B9), VetsFrame::new);
    }
}