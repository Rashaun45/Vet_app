/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package com.vet_clinic.vet_app.gui;
import com.vet_clinic.vet_app.dao.UserDao;
import com.vet_clinic.vet_app.ioc.ServiceContainer;
import com.vet_clinic.vet_app.model.AppUser;
import com.vet_clinic.vet_app.util.ErrorHandler;
import com.vet_clinic.vet_app.util.PasswordUtil;
import java.awt.Color;
import java.awt.Frame;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class RegisterDialog extends javax.swing.JDialog {
        private static final Logger LOGGER = LogManager.getLogger(RegisterDialog.class);

    private final ServiceContainer ioc;
    private String createdUsername;      // stays null unless an account was created

    public RegisterDialog(Frame parent, ServiceContainer ioc) {
        super(parent, true);             // true = modal: the sign-in window waits until this one closes
        this.ioc = ioc;
        initComponents();
        setupDialog();
    }

    /** The username of the account that was just created, or null if the user cancelled. */
    public String getCreatedUsername() {
        return createdUsername;
    }

    private void setupDialog() {
        setTitle("Create an account");
        setResizable(false);
        setLocationRelativeTo(getParent());
        getRootPane().setDefaultButton(btnCreate);                 // Enter = Create account

        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancel");
        getRootPane().getActionMap().put("cancel", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { dispose(); }
        });

        lblNewUserName.setDisplayedMnemonic(KeyEvent.VK_U);
        lblNewUserName.setLabelFor(txtNewUser);
        lblNewPass.setDisplayedMnemonic(KeyEvent.VK_P);
        lblNewPass.setLabelFor(txtNewPass);
        lblConfirm.setDisplayedMnemonic(KeyEvent.VK_O);
        lblConfirm.setLabelFor(txtConfirm);
        btnCreate.setMnemonic(KeyEvent.VK_A);
        btnCancel.setMnemonic(KeyEvent.VK_C);

        txtNewUser.setToolTipText("3 to 30 characters: letters, numbers, dot, dash or underscore");
        txtNewPass.setToolTipText("At least 6 characters");
        txtConfirm.setToolTipText("Type the same password again");
        btnCreate.setToolTipText("Create the account (Enter)");
        btnCancel.setToolTipText("Go back to the sign-in window (Esc)");

        lblNote.setForeground(new Color(0xB3261E));
        lblNote.setText(" ");

        btnCreate.addActionListener(e -> create());
        btnCancel.addActionListener(e -> dispose());
    }

    private void create() {
        String username = txtNewUser.getText().trim();
        char[] p1 = txtNewPass.getPassword();
        char[] p2 = txtConfirm.getPassword();
        String password = new String(p1);
        boolean same = Arrays.equals(p1, p2);
        Arrays.fill(p1, '\0');
        Arrays.fill(p2, '\0');

        // check what the user typed before touching the database
        if (!username.matches("[A-Za-z0-9._-]{3,30}")) {
            problem("Username must be 3 to 30 characters: letters, numbers, dot, dash or underscore.");
            txtNewUser.requestFocusInWindow();
            return;
        }
        if (password.length() < 6) {
            problem("Password must be at least 6 characters.");
            txtNewPass.requestFocusInWindow();
            return;
        }
        if (!same) {
            problem("The two passwords don't match.");
            txtConfirm.setText("");
            txtConfirm.requestFocusInWindow();
            return;
        }

        try {
            UserDao dao = ioc.get(UserDao.class);
            if (dao.findByUsername(username) != null) {
                problem("That username is already taken. Try another.");
                txtNewUser.requestFocusInWindow();
                txtNewUser.selectAll();
                return;
            }
            String salt = PasswordUtil.newSalt();
            dao.createUser(new AppUser(username, salt, PasswordUtil.hash(salt, password)));
            LOGGER.info("New account created for '{}'", username);
            createdUsername = username;
            dispose();
        } catch (SQLException e) {
            ErrorHandler.handle("Creating the account " + username, e);
            if (e.getErrorCode() == 1062) {                        // MySQL: duplicate entry
                problem("That username is already taken. Try another.");
            } else {
                problem("Can't reach the database. Check that MySQL is running in XAMPP.");
            }
        }
    }

    private void problem(String message) {
        LOGGER.warn("Registration problem: {}", message);
        lblNote.setText(message);
    }
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(RegisterDialog.class.getName());


   

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblNewUser = new javax.swing.JLabel();
        lblNewUserName = new javax.swing.JLabel();
        txtNewUser = new javax.swing.JTextField();
        lblNewPass = new javax.swing.JLabel();
        txtNewPass = new javax.swing.JPasswordField();
        lblConfirm = new javax.swing.JLabel();
        txtConfirm = new javax.swing.JPasswordField();
        lblNote = new javax.swing.JLabel();
        btnCreate = new javax.swing.JButton();
        btnCancel = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        lblNewUser.setText("New User");

        lblNewUserName.setText("Username");

        txtNewUser.addActionListener(this::txtNewUserActionPerformed);

        lblNewPass.setText("Password");

        txtNewPass.addActionListener(this::txtNewPassActionPerformed);

        lblConfirm.setText("Confirm password");

        btnCreate.setText("Create Account");
        btnCreate.addActionListener(this::btnCreateActionPerformed);

        btnCancel.setText("Cancel");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnCreate)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 68, Short.MAX_VALUE)
                        .addComponent(btnCancel))
                    .addComponent(lblNewUser, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 82, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(lblNewPass, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblNewUserName, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 71, Short.MAX_VALUE))
                    .addComponent(lblConfirm, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtNewUser, javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtNewPass, javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtConfirm, javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblNote, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(24, Short.MAX_VALUE))
        );

        layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {btnCancel, btnCreate});

        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addComponent(lblNewUser)
                .addGap(18, 18, 18)
                .addComponent(lblNewUserName)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtNewUser, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblNewPass)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtNewPass, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblConfirm)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtConfirm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblNote, javax.swing.GroupLayout.DEFAULT_SIZE, 23, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCreate, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCancel))
                .addGap(57, 57, 57))
        );

        layout.linkSize(javax.swing.SwingConstants.VERTICAL, new java.awt.Component[] {btnCancel, btnCreate});

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtNewPassActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNewPassActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNewPassActionPerformed

    private void btnCreateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCreateActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnCreateActionPerformed

    private void txtNewUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNewUserActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNewUserActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                RegisterDialog dialog = new RegisterDialog(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnCreate;
    private javax.swing.JLabel lblConfirm;
    private javax.swing.JLabel lblNewPass;
    private javax.swing.JLabel lblNewUser;
    private javax.swing.JLabel lblNewUserName;
    private javax.swing.JLabel lblNote;
    private javax.swing.JPasswordField txtConfirm;
    private javax.swing.JPasswordField txtNewPass;
    private javax.swing.JTextField txtNewUser;
    // End of variables declaration//GEN-END:variables
}
