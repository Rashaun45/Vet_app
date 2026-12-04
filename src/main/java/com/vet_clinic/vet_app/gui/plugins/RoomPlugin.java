package com.vet_clinic.vet_app.gui.plugins;

import com.vet_clinic.vet_app.gui.forms.RoomsFrame;
import java.awt.Color;
import java.awt.event.KeyEvent;

public class RoomPlugin extends FramePlugin {

    public RoomPlugin() {
        super("rooms", "Rooms", "Exam rooms and theatres", "Scheduling",
                KeyEvent.VK_R, KeyEvent.VK_4, new Color(0xD9E5A0), RoomsFrame::new);
    }
}