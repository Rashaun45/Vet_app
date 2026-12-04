package com.vet_clinic.vet_app.gui;

import com.vet_clinic.vet_app.ioc.PluginManager;
import com.vet_clinic.vet_app.ioc.ServiceContainer;
import java.awt.Color;
import java.io.File;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Start-up class for the graphical interface. Run this one. */
public class VetApp {

    // Must stay the FIRST thing in the class: the GUI writes to logs/gui.log
    static {
        System.setProperty("log.name", "gui");
    }

    private static final Logger LOGGER = LogManager.getLogger(VetApp.class);

    // Created once at start-up and shared by the sign-in window and the main window
    private static ServiceContainer ioc;
    private static PluginManager plugins;

    public static void main(String[] args) {
        LOGGER.info("=== Vet Clinic GUI starting ===");

        // Anything that goes wrong inside a button click ends up here instead of vanishing.
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            LOGGER.error("Uncaught exception in thread {}", thread.getName(), error);
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
                    "Something went wrong:\n" + error.getMessage() + "\n\nDetails are in logs/gui.log",
                    "Unexpected error", JOptionPane.ERROR_MESSAGE));
        });

        SwingUtilities.invokeLater(() -> {
            useNimbus();
            ioc = new ServiceContainer("ioc.properties");
            plugins = new PluginManager();
            plugins.loadFromConfig("plugins.properties");     // built-in plug-ins (class names)
            plugins.loadFromFolder(new File("plugins"));       // plug-in JARs found at start-up
            showLogin();
        });
    }

    /** Shows the sign-in window. When the user signs in successfully the main window opens. */
    static void showLogin() {
        new LoginFrame(ioc, user -> new MainWindow(ioc, plugins, user).setVisible(true)).setVisible(true);
    }

    private static void useNimbus() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
            Color ink = new Color(0x2E4A3A);                          // soft dark green for text
            UIManager.put("nimbusBase", new Color(0x8FBF9F));         // pastel green: buttons, headers, menus
            UIManager.put("control", new Color(0xFBF8E6));            // pastel yellow-cream: window backgrounds
            UIManager.put("nimbusLightBackground", new Color(0xFFFFFA)); // text boxes and tables
            UIManager.put("nimbusSelectionBackground", new Color(0xF7E08A)); // pastel yellow: selected row
            UIManager.put("nimbusSelectedText", ink);
            UIManager.put("text", ink);
        } catch (Exception e) {
            LOGGER.warn("Could not apply the Nimbus look and feel - using the default", e);
        }
    }
}