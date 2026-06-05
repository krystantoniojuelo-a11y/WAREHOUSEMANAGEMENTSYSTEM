/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.lbcwarehousemanagementsystem.ui.login;

import com.mycompany.lbcwarehousemanagementsystem.ui.dashboard.CourierDashboard;
import com.mycompany.lbcwarehousemanagementsystem.database.MySqlConnect;
import com.mycompany.lbcwarehousemanagementsystem.ui.dashboard.ManagementDashboard;
import javax.swing.*;
import java.awt.*;
import java.sql.*;  

public class ManagerLogin extends JFrame {


    public ManagerLogin() {
    initComponents();
    setLocationRelativeTo(null);
    setResizable(true);

    lblError.setText(" "); 
    lblError.setForeground(Color.RED);
    lblError.setPreferredSize(new Dimension(300, 20));
    lblError.setMaximumSize(new Dimension(300, 20));
    lblError.setMinimumSize(new Dimension(300, 20));
    lblError.setHorizontalAlignment(SwingConstants.LEFT);
}


    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new ManagerLogin().setVisible(true));
    
    }
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblUsername = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        lblPassword = new javax.swing.JLabel();
        txtPassword = new javax.swing.JPasswordField();
        BtnLogin = new javax.swing.JButton();
        lblError = new javax.swing.JLabel();
        Tglview = new javax.swing.JToggleButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblTitle.setFont(new java.awt.Font("SansSerif", 1, 18)); // NOI18N
        lblTitle.setText("LOGIN");

        lblUsername.setText("Username:");

        txtUsername.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtUsernameActionPerformed(evt);
            }
        });

        lblPassword.setText("Password:");

        BtnLogin.setText("Login");
        BtnLogin.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnLoginActionPerformed(evt);
            }
        });

        Tglview.setText("𓁹");
        Tglview.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                TglviewActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addGap(67, 67, 67)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addComponent(lblUsername)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, 193, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                            .addGap(44, 44, 44)
                                            .addComponent(lblTitle))))
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addComponent(lblPassword)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(txtPassword))))
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addGap(167, 167, 167)
                            .addComponent(BtnLogin)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(lblError)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Tglview, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(32, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblTitle)
                .addGap(49, 49, 49)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblUsername)
                    .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(28, 28, 28)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblPassword)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtPassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(Tglview, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(29, 29, 29)
                .addComponent(BtnLogin)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 41, Short.MAX_VALUE)
                .addComponent(lblError)
                .addGap(48, 48, 48))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtUsernameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtUsernameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtUsernameActionPerformed

    private void TglviewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TglviewActionPerformed
                                     
     if (Tglview.isSelected()) {
            txtPassword.setEchoChar((char) 0); 
            Tglview.setText("𓂀"); 
        } else {
            txtPassword.setEchoChar('•'); 
            Tglview.setText("𓁹");
     }                  
    }//GEN-LAST:event_TglviewActionPerformed

    private void BtnLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnLoginActionPerformed
                                   
    String username = txtUsername.getText();
    String password = new String(txtPassword.getPassword());

    try (Connection conn = MySqlConnect.getConnection()) {
        String sql = "SELECT id, role FROM members WHERE username = ? AND password = ?";
        PreparedStatement pst = conn.prepareStatement(sql);
        pst.setString(1, username);
        pst.setString(2, password);
        ResultSet rs = pst.executeQuery();

        if (rs.next()) {
            int userId = rs.getInt("id");
            String role = rs.getString("role");

            lblError.setText("Login successful!");
            lblError.setForeground(new Color(0, 128, 0));

            if (role.equals("admin")) {
                if (AdminLock.isInUse()) {
                    lblError.setText("Management Dashboard is already open.");
                    lblError.setForeground(Color.RED);
                } else {
                    AdminLock.setInUse(true);

                    JFrame dashboardFrame = new JFrame("Management Dashboard");
                    dashboardFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                    dashboardFrame.setSize(1200, 700);
                    dashboardFrame.setLocationRelativeTo(null);
                    dashboardFrame.setContentPane(new ManagementDashboard());
                    dashboardFrame.setVisible(true);

                    dispose();
                }
            } else {
                JFrame courierFrame = new JFrame("Courier Dashboard");
                courierFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                courierFrame.setSize(1200, 700);
                courierFrame.setLocationRelativeTo(null);
                courierFrame.setContentPane(new CourierDashboard(userId)); 
                courierFrame.setVisible(true);

                dispose();
            }

        } else {
            lblError.setText("Invalid username or password");
            lblError.setForeground(Color.RED);
        }

    } catch (SQLException e) {
        e.printStackTrace();

        JDialog errorDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Database Error", true);
        JLabel message = new JLabel("<html><center>Oops! Database error occurred.<br>Please try again later.</center></html>", SwingConstants.CENTER);
        message.setForeground(Color.RED);
        message.setFont(new Font("SansSerif", Font.BOLD, 14));
        errorDialog.add(message);
        errorDialog.setSize(300, 150);
        errorDialog.setLocationRelativeTo(this); 
        errorDialog.setVisible(true);
    }



        }//GEN-LAST:event_BtnLoginActionPerformed



    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BtnLogin;
    private javax.swing.JToggleButton Tglview;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JLabel lblError;
    private javax.swing.JLabel lblPassword;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblUsername;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables

}