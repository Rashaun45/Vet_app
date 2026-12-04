package com.vet_clinic.vet_app.gui.plugins;

import com.vet_clinic.vet_app.gui.forms.StaffFrame;
import java.awt.Color;
import java.awt.event.KeyEvent;

public class StaffPlugin extends FramePlugin {

    public StaffPlugin() {
        super("staff", "Staff", "Reception, nurses and other clinic staff", "People",
                KeyEvent.VK_S, KeyEvent.VK_6, new Color(0xEBDA8F), StaffFrame::new);
    }
}