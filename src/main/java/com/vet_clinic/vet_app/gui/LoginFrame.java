/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.vet_clinic.vet_app.gui;
import com.vet_clinic.vet_app.dao.UserDao;
import com.vet_clinic.vet_app.ioc.ServiceContainer;
import com.vet_clinic.vet_app.model.AppUser;
import com.vet_clinic.vet_app.util.ErrorHandler;
import com.vet_clinic.vet_app.util.PasswordUtil;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
/**
 *
 * @author britt
 */
public class LoginFrame extends javax.swing.JFrame {
         private static final Logger LOGGER = LogManager.getLogger(LoginFrame.class);

    private final ServiceContainer ioc;
    private final Consumer<AppUser> onSuccess;
    private final char defaultEcho;

    public LoginFrame(ServiceContainer ioc, Consumer<AppUser> onSuccess) {
        this.ioc = ioc;
        this.onSuccess = onSuccess;
        initComponents();
        defaultEcho = txtPassword.getEchoChar();
        setupLogin();
    }

    /** Everything the Design tab does not do: mnemonics, tool-tips, Enter/Esc keys and the click handlers. */
    private void setupLogin() {
        setTitle("Vet Clinic - Sign in");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);
        setIconImages(Logo.windowIcons());                         // clinic logo in the title bar and taskbar
        lblIcon.setText("");
        lblIcon.setIcon(Logo.icon(72));                            // big logo above "Sign in"
        lblIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        getRootPane().setDefaultButton(btnLogin);                  // Enter = Login

        // Esc = Close
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "close");
        getRootPane().getActionMap().put("close", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { closeApp(); }
        });

        // mnemonics (Alt+letter) and tool-tips
        lblUser.setDisplayedMnemonic(KeyEvent.VK_U);
        lblUser.setLabelFor(txtUser);
        lblPass.setDisplayedMnemonic(KeyEvent.VK_P);
        lblPass.setLabelFor(txtPassword);
        btnLogin.setMnemonic(KeyEvent.VK_L);
        btnClose.setMnemonic(KeyEvent.VK_C);
        chkShow.setMnemonic(KeyEvent.VK_S);
        txtUser.setToolTipText("Type your username");
        txtPassword.setToolTipText("Type your password");
        chkShow.setToolTipText("Show or hide the password while you type");
        btnLogin.setToolTipText("Sign in (Enter)");
        btnClose.setToolTipText("Close the application (Esc)");
        lblRegister.setToolTipText("Create a new account");

        lblMessage.setForeground(new Color(0xB3261E));
        lblMessage.setText(" ");

        lblRegister.setForeground(new Color(0x1A5F9E));
        lblRegister.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblRegister.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { openRegister(); }
        });

        chkShow.addActionListener(e -> txtPassword.setEchoChar(chkShow.isSelected() ? (char) 0 : defaultEcho));
        btnLogin.addActionListener(e -> login());
        btnClose.addActionListener(e -> closeApp());

        // the red message disappears as soon as the user starts typing again
        DocumentListener clear = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { lblMessage.setText(" "); }
            @Override public void removeUpdate(DocumentEvent e) { lblMessage.setText(" "); }
            @Override public void changedUpdate(DocumentEvent e) { lblMessage.setText(" "); }
        };
        txtUser.getDocument().addDocumentListener(clear);
        txtPassword.getDocument().addDocumentListener(clear);
    }

    private void login() {
        final String username = txtUser.getText().trim();
        char[] typed = txtPassword.getPassword();
        final String password = new String(typed);
        Arrays.fill(typed, '\0');

        if (username.isEmpty()) {
            showError("Enter your username.");
            txtUser.requestFocusInWindow();
            return;
        }
        if (password.isEmpty()) {
            showError("Enter your password.");
            txtPassword.requestFocusInWindow();
            return;
        }

        setBusy(true);
        new SwingWorker<AppUser, Void>() {
            @Override protected AppUser doInBackground() throws Exception {
                return ioc.get(UserDao.class).findByUsername(username);
            }

            @Override protected void done() {
                setBusy(false);
                try {
                    AppUser user = get();
                    if (user == null) {
                        LOGGER.warn("Failed sign-in: no user named '{}'", username);
                        showError("Username not recognized. Check the spelling or register.");
                        txtUser.requestFocusInWindow();
                        txtUser.selectAll();
                    } else if (!PasswordUtil.matches(user.getPasswordSalt(), password, user.getPasswordHash())) {
                        LOGGER.warn("Failed sign-in: wrong password for '{}'", username);
                        txtPassword.setText("");                        // clear the box first...
                        showError("Password is incorrect. Try again."); // ...because typing/clearing hides the message
                        txtPassword.requestFocusInWindow();
                    } else {
                        LOGGER.info("User '{}' signed in", user.getUsername());
                        onSuccess.accept(user);      // opens the main window
                        dispose();                   // closes this one
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    if (e.getCause() instanceof SQLException sql) {
                        ErrorHandler.handle("Signing in as " + username, sql);
                        showError("Can't reach the database. Check that MySQL is running in XAMPP.");
                    } else {
                        LOGGER.error("Unexpected error while signing in", e.getCause());
                        showError("Something went wrong. Details are in the log.");
                    }
                }
            }
        }.execute();
    }

    private void openRegister() {
        RegisterDialog dialog = new RegisterDialog(this, ioc);
        dialog.setVisible(true);                                   // waits here: the dialog is modal
        String created = dialog.getCreatedUsername();
        if (created != null) {
            txtUser.setText(created);
            txtPassword.setText("");
            lblMessage.setForeground(new Color(0x2E7D32));
            lblMessage.setText("Account created. Sign in with your new password.");
            txtPassword.requestFocusInWindow();
        }
    }

    private void showError(String message) {
        lblMessage.setForeground(new Color(0xB3261E));
        lblMessage.setText(message);
    }

    private void setBusy(boolean busy) {
        btnLogin.setEnabled(!busy);
        txtUser.setEnabled(!busy);
        txtPassword.setEnabled(!busy);
        btnLogin.setText(busy ? "Signing in..." : "Login");
    }

    private void closeApp() {
        LOGGER.info("Sign-in window closed - the application is exiting");
        dispose();
        System.exit(0);
    }
   
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblIcon = new javax.swing.JLabel();
        lblSignIn = new javax.swing.JLabel();
        lblUser = new javax.swing.JLabel();
        txtUser = new javax.swing.JTextField();
        lblPass = new javax.swing.JLabel();
        txtPassword = new javax.swing.JPasswordField();
        chkShow = new javax.swing.JCheckBox();
        btnLogin = new javax.swing.JButton();
        btnClose = new javax.swing.JButton();
        lblRegister = new javax.swing.JLabel();
        lblMessage = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblIcon.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        lblIcon.setText("Vet");

        lblSignIn.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblSignIn.setText("Sign in");

        lblUser.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblUser.setText("Username");

        txtUser.addActionListener(this::txtUserActionPerformed);

        lblPass.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblPass.setText("Password");

        chkShow.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        chkShow.setText("Show password");
        chkShow.addActionListener(this::chkShowActionPerformed);

        btnLogin.setText("Login");
        btnLogin.addActionListener(this::btnLoginActionPerformed);

        btnClose.setText("Close");

        lblRegister.setText("Not a user? Register");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(29, 29, 29)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(chkShow)
                            .addComponent(txtUser, javax.swing.GroupLayout.DEFAULT_SIZE, 290, Short.MAX_VALUE)
                            .addComponent(lblPass)
                            .addComponent(txtPassword)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(lblRegister, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(btnLogin)
                                        .addGap(129, 129, 129)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnClose))
                            .addComponent(lblMessage, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(29, 29, 29)
                        .addComponent(lblUser, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(45, 45, 45)
                        .addComponent(lblSignIn, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(15, 15, 15)
                        .addComponent(lblIcon, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(41, Short.MAX_VALUE))
        );

        layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {btnClose, btnLogin});

        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblIcon, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(1, 1, 1)
                .addComponent(lblSignIn)
                .addGap(28, 28, 28)
                .addComponent(lblUser)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtUser, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblPass)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtPassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(chkShow)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblMessage, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnLogin)
                    .addComponent(btnClose))
                .addGap(18, 18, 18)
                .addComponent(lblRegister)
                .addGap(0, 85, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtUserActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtUserActionPerformed

    private void chkShowActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkShowActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_chkShowActionPerformed

    private void btnLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoginActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnLoginActionPerformed

  

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnClose;
    private javax.swing.JButton btnLogin;
    private javax.swing.JCheckBox chkShow;
    private javax.swing.JLabel lblIcon;
    private javax.swing.JLabel lblMessage;
    private javax.swing.JLabel lblPass;
    private javax.swing.JLabel lblRegister;
    private javax.swing.JLabel lblSignIn;
    private javax.swing.JLabel lblUser;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JTextField txtUser;
    // End of variables declaration//GEN-END:variables
}
