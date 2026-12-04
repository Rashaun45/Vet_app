/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.vet_clinic.vet_app.gui;
import com.vet_clinic.vet_app.ioc.PluginManager;
import com.vet_clinic.vet_app.ioc.ServiceContainer;
import com.vet_clinic.vet_app.ioc.VetPlugin;
import com.vet_clinic.vet_app.model.AppUser;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.beans.PropertyVetoException;
import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JInternalFrame;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MainWindow extends javax.swing.JFrame {
     private static final Logger LOGGER = LogManager.getLogger(MainWindow.class);

    private final ServiceContainer ioc;
    private final PluginManager plugins;
    private final AppUser user;
    private final Map<String, JInternalFrame> openFrames = new LinkedHashMap<>();

    public MainWindow(ServiceContainer ioc, PluginManager plugins, AppUser user) {
        this.ioc = ioc;
        this.plugins = plugins;
        this.user = user;
        initComponents();
        setupWindow();
    }

    /** Everything the Design tab does not do: shortcuts, mnemonics, tool-tips and the click handlers. */
    private void setupWindow() {
        setTitle("Vet Clinic Management System - signed in as " + user.getUsername());
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent e) { exit(); }
        });
        setMinimumSize(new Dimension(900, 600));
        setSize(1280, 800);
        setLocationRelativeTo(null);
        setIconImages(Logo.windowIcons());                         // clinic logo in the title bar and taskbar
        setExtendedState(MAXIMIZED_BOTH);

        // pale mint desktop with a faint clinic logo in the middle (drawn behind the open windows)
        desktop.setUI(new javax.swing.plaf.basic.BasicDesktopPaneUI() {
            @Override public void paint(Graphics g, JComponent c) {
                super.paint(g, c);
                int size = (int) (Math.min(c.getWidth(), c.getHeight()) * 0.5);
                if (size < 60) {
                    return;
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setComposite(AlphaComposite.SrcOver.derive(0.22f));
                g2.drawImage(Logo.image(size), (c.getWidth() - size) / 2, (c.getHeight() - size) / 2, null);
                g2.dispose();
            }
        });
        desktop.setOpaque(true);
        desktop.setBackground(new Color(0xE6F2E8));
        toolBar.setFloatable(false);

        // menu mnemonics (Alt+letter)
        menuFile.setMnemonic(KeyEvent.VK_F);
        menuRecords.setMnemonic(KeyEvent.VK_R);
        menuWindow.setMnemonic(KeyEvent.VK_W);
        menuPlugins.setMnemonic(KeyEvent.VK_P);
        menuHelp.setMnemonic(KeyEvent.VK_H);

        // menu items: mnemonic, keyboard shortcut, tool-tip and what happens on click
        int ctrl = InputEvent.CTRL_DOWN_MASK;
        configure(miLogout, KeyEvent.VK_O, KeyStroke.getKeyStroke(KeyEvent.VK_L, ctrl | InputEvent.SHIFT_DOWN_MASK),
                "Sign out and return to the sign-in window", e -> logout());
        configure(miExit, KeyEvent.VK_X, KeyStroke.getKeyStroke(KeyEvent.VK_Q, ctrl),
                "Close the application", e -> exit());
        configure(miCascade, KeyEvent.VK_C, null, "Stack the open windows", e -> cascade());
        configure(miTile, KeyEvent.VK_T, null, "Arrange the open windows side by side", e -> tile());
        configure(miCloseAll, KeyEvent.VK_A, KeyStroke.getKeyStroke(KeyEvent.VK_W, ctrl | InputEvent.SHIFT_DOWN_MASK),
                "Close every open window", e -> closeAll());
        configure(miLoadJar, KeyEvent.VK_L, KeyStroke.getKeyStroke(KeyEvent.VK_L, ctrl),
                "Choose a plug-in .jar file and load it while the program is running", e -> loadJar());
        configure(miReloadFolder, KeyEvent.VK_R, KeyStroke.getKeyStroke(KeyEvent.VK_R, ctrl),
                "Look in the plugins folder for new .jar files", e -> reloadFolder());
        configure(miInstalled, KeyEvent.VK_I, KeyStroke.getKeyStroke(KeyEvent.VK_I, ctrl),
                "Show every loaded plug-in", e -> showInstalled());
        configure(miShortcuts, KeyEvent.VK_K, KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0),
                "List the keyboard shortcuts", e -> showShortcuts());
        configure(miAbout, KeyEvent.VK_A, null, "About this application", e -> showAbout());

        rebuildPluginMenus();
        plugins.addListener(p -> rebuildPluginMenus());   // new plug-ins appear automatically
    }

    private static void configure(JMenuItem item, int mnemonic, KeyStroke accelerator, String tip,
                                  ActionListener action) {
        item.setMnemonic(mnemonic);
        if (accelerator != null) {
            item.setAccelerator(accelerator);
        }
        item.setToolTipText(tip);
        item.addActionListener(action);
    }

    /** Rebuilds the Records menu and the tool bar from whatever plug-ins are loaded right now. */
    private void rebuildPluginMenus() {
        menuRecords.removeAll();
        toolBar.removeAll();

        Map<String, List<VetPlugin>> groups = new LinkedHashMap<>();
        for (VetPlugin p : plugins.getPlugins()) {
            groups.computeIfAbsent(p.getGroup(), g -> new ArrayList<>()).add(p);
        }
        boolean first = true;
        for (List<VetPlugin> group : groups.values()) {
            if (!first) {
                menuRecords.addSeparator();
                toolBar.addSeparator();
            }
            first = false;
            for (VetPlugin p : group) {
                JMenuItem mi = new JMenuItem(p.getName());
                configure(mi, p.getMnemonic(),
                        p.getShortcut() == 0 ? null : KeyStroke.getKeyStroke(p.getShortcut(), InputEvent.CTRL_DOWN_MASK),
                        p.getDescription(), e -> open(p));
                mi.setIcon(Badge.icon(p.getName().charAt(0), p.getAccent(), 16));
                menuRecords.add(mi);

                JButton b = new JButton(p.getName(), Badge.icon(p.getName().charAt(0), p.getAccent(), 20));
                b.setToolTipText(p.getDescription() + (p.getShortcut() == 0 ? ""
                        : "  (Ctrl+" + KeyEvent.getKeyText(p.getShortcut()) + ")"));
                b.setFocusable(false);
                b.addActionListener(e -> open(p));
                toolBar.add(b);
            }
        }
        lblPlugins.setText("Signed in as " + user.getUsername() + "   |   "
                + plugins.getPlugins().size() + " plug-ins loaded ");
        toolBar.revalidate();
        toolBar.repaint();
    }

    // ---------- internal windows ----------
    private void open(VetPlugin plugin) {
        try {
            JInternalFrame frame = openFrames.get(plugin.getId());
            if (frame == null || frame.isClosed()) {
                frame = plugin.createFrame(ioc);
                final String id = plugin.getId();
                frame.addInternalFrameListener(new InternalFrameAdapter() {
                    @Override public void internalFrameClosed(InternalFrameEvent e) {
                        openFrames.remove(id);
                        LOGGER.debug("Closed the {} window", id);
                    }
                });
                int offset = 28 * (openFrames.size() % 8);
                int w = Math.max(700, Math.min(1050, desktop.getWidth() - 60));
                int h = Math.max(420, Math.min(600, desktop.getHeight() - 60));
                frame.setBounds(24 + offset, 20 + offset, w, h);
                desktop.add(frame);
                openFrames.put(id, frame);
                frame.setVisible(true);
                LOGGER.info("Opened the {} window", plugin.getName());
            }
            if (frame.isIcon()) {
                frame.setIcon(false);
            }
            frame.setSelected(true);
            frame.toFront();
            lblStatus.setText(" " + plugin.getName() + " - " + plugin.getDescription());
        } catch (PropertyVetoException e) {
            LOGGER.warn("A window refused to be selected", e);
        } catch (RuntimeException e) {
            LOGGER.error("Could not open the {} window", plugin.getName(), e);
            JOptionPane.showMessageDialog(this, "Could not open " + plugin.getName() + ":\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cascade() {
        int i = 0;
        for (JInternalFrame f : openFrames.values()) {
            f.setBounds(24 + 28 * i, 20 + 28 * i,
                    Math.min(1000, desktop.getWidth() - 60), Math.min(580, desktop.getHeight() - 60));
            i++;
        }
    }

    private void tile() {
        int n = openFrames.size();
        if (n == 0) {
            return;
        }
        int cols = (int) Math.ceil(Math.sqrt(n));
        int rows = (int) Math.ceil(n / (double) cols);
        int w = desktop.getWidth() / cols;
        int h = desktop.getHeight() / rows;
        int i = 0;
        for (JInternalFrame f : openFrames.values()) {
            f.setBounds((i % cols) * w, (i / cols) * h, w, h);
            i++;
        }
    }

    private void closeAll() {
        for (JInternalFrame f : new ArrayList<>(openFrames.values())) {
            f.dispose();
        }
        lblStatus.setText(" All windows closed");
    }

    // ---------- plug-in menu ----------
    private void loadJar() {
        JFileChooser chooser = new JFileChooser(new File("plugins").isDirectory() ? new File("plugins") : new File("."));
        chooser.setDialogTitle("Choose a plug-in JAR");
        chooser.setFileFilter(new FileNameExtensionFilter("Plug-in JAR files (*.jar)", "jar"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        int added = plugins.loadFromJar(chooser.getSelectedFile());
        reportLoaded(added, chooser.getSelectedFile().getName());
    }

    private void reloadFolder() {
        int added = plugins.loadFromFolder(new File("plugins"));
        reportLoaded(added, "the plugins folder");
    }

    private void reportLoaded(int added, String source) {
        String message = added > 0
                ? added + " new plug-in(s) loaded from " + source + ". Look in the Records menu."
                : "No new plug-ins were found in " + source + ".";
        lblStatus.setText(" " + message);
        JOptionPane.showMessageDialog(this, message, "Plug-ins", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showInstalled() {
        DefaultTableModel model = new DefaultTableModel(new Object[]{"Name", "Group", "Class"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (VetPlugin p : plugins.getPlugins()) {
            model.addRow(new Object[]{p.getName(), p.getGroup(), p.getClass().getName()});
        }
        JScrollPane pane = new JScrollPane(new JTable(model));
        pane.setPreferredSize(new Dimension(640, 280));
        JOptionPane.showMessageDialog(this, pane, "Installed plug-ins", JOptionPane.PLAIN_MESSAGE);
    }

    private void showShortcuts() {
        JOptionPane.showMessageDialog(this, """
                Main window
                  Ctrl+1 ... Ctrl+9, Ctrl+0   Open a table (see the Records menu)
                  Ctrl+L                      Load a plug-in JAR
                  Ctrl+R                      Reload the plugins folder
                  Ctrl+I                      Installed plug-ins
                  Ctrl+Shift+W                Close all windows
                  Ctrl+Shift+L                Log out
                  Ctrl+Q                      Exit

                Inside a table window
                  Ctrl+N    New record          F5       Refresh
                  Ctrl+F    Search              Alt+A    Add
                  Alt+U     Update              Alt+D    Delete
                """, "Keyboard shortcuts", JOptionPane.PLAIN_MESSAGE);
    }

    private void showAbout() {
        JOptionPane.showMessageDialog(this, "Vet Clinic Management System\nCS299 Advanced OOP - Module 4",
                "About", JOptionPane.INFORMATION_MESSAGE, Logo.icon(64));
    }

    private void logout() {
        int answer = JOptionPane.showConfirmDialog(this, "Sign out of the Vet Clinic Management System?",
                "Log out", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            LOGGER.info("User '{}' signed out", user.getUsername());
            VetApp.showLogin();      // open the sign-in window first
            dispose();               // then close this one
        }
    }

    private void exit() {
        int answer = JOptionPane.showConfirmDialog(this, "Close the Vet Clinic Management System?",
                "Exit", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            LOGGER.info("=== Vet Clinic GUI closed ===");
            dispose();
            System.exit(0);
        }
    }  
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        toolBar = new javax.swing.JToolBar();
        desktop = new javax.swing.JDesktopPane();
        jPanel1 = new javax.swing.JPanel();
        lblStatus = new javax.swing.JLabel();
        lblPlugins = new javax.swing.JLabel();
        jMenuBar1 = new javax.swing.JMenuBar();
        menuFile = new javax.swing.JMenu();
        miLogout = new javax.swing.JMenuItem();
        miExit = new javax.swing.JMenuItem();
        menuRecords = new javax.swing.JMenu();
        menuWindow = new javax.swing.JMenu();
        miCascade = new javax.swing.JMenuItem();
        miTile = new javax.swing.JMenuItem();
        miCloseAll = new javax.swing.JMenuItem();
        menuPlugins = new javax.swing.JMenu();
        miLoadJar = new javax.swing.JMenuItem();
        miReloadFolder = new javax.swing.JMenuItem();
        miInstalled = new javax.swing.JMenuItem();
        menuHelp = new javax.swing.JMenu();
        miShortcuts = new javax.swing.JMenuItem();
        miAbout = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        toolBar.setRollover(true);
        getContentPane().add(toolBar, java.awt.BorderLayout.PAGE_START);

        jPanel1.setLayout(new java.awt.BorderLayout());
        jPanel1.add(lblStatus, java.awt.BorderLayout.LINE_END);
        jPanel1.add(lblPlugins, java.awt.BorderLayout.LINE_START);

        desktop.setLayer(jPanel1, javax.swing.JLayeredPane.DEFAULT_LAYER);

        javax.swing.GroupLayout desktopLayout = new javax.swing.GroupLayout(desktop);
        desktop.setLayout(desktopLayout);
        desktopLayout.setHorizontalGroup(
            desktopLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        desktopLayout.setVerticalGroup(
            desktopLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, desktopLayout.createSequentialGroup()
                .addGap(0, 273, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        getContentPane().add(desktop, java.awt.BorderLayout.CENTER);

        menuFile.setText("File");

        miLogout.setText("Log out");
        miLogout.addActionListener(this::miLogoutActionPerformed);
        menuFile.add(miLogout);

        miExit.setText("Exit");
        menuFile.add(miExit);

        jMenuBar1.add(menuFile);

        menuRecords.setText("Records");
        jMenuBar1.add(menuRecords);

        menuWindow.setText("Window");

        miCascade.setText("Cascade");
        menuWindow.add(miCascade);

        miTile.setText("Tile");
        menuWindow.add(miTile);

        miCloseAll.setText("Close all");
        menuWindow.add(miCloseAll);

        jMenuBar1.add(menuWindow);

        menuPlugins.setText("Plug-ins");

        miLoadJar.setText("Load plug-in JAR..");
        menuPlugins.add(miLoadJar);

        miReloadFolder.setText("Reload plugins folder");
        menuPlugins.add(miReloadFolder);

        miInstalled.setText("Installed plug-ins");
        menuPlugins.add(miInstalled);

        jMenuBar1.add(menuPlugins);

        menuHelp.setText("Help");

        miShortcuts.setText("Keyboard shortcuts");
        menuHelp.add(miShortcuts);

        miAbout.setText("About");
        menuHelp.add(miAbout);

        jMenuBar1.add(menuHelp);

        setJMenuBar(jMenuBar1);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void miLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_miLogoutActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_miLogoutActionPerformed

    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JDesktopPane desktop;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JLabel lblPlugins;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JMenu menuFile;
    private javax.swing.JMenu menuHelp;
    private javax.swing.JMenu menuPlugins;
    private javax.swing.JMenu menuRecords;
    private javax.swing.JMenu menuWindow;
    private javax.swing.JMenuItem miAbout;
    private javax.swing.JMenuItem miCascade;
    private javax.swing.JMenuItem miCloseAll;
    private javax.swing.JMenuItem miExit;
    private javax.swing.JMenuItem miInstalled;
    private javax.swing.JMenuItem miLoadJar;
    private javax.swing.JMenuItem miLogout;
    private javax.swing.JMenuItem miReloadFolder;
    private javax.swing.JMenuItem miShortcuts;
    private javax.swing.JMenuItem miTile;
    private javax.swing.JToolBar toolBar;
    // End of variables declaration//GEN-END:variables
}
