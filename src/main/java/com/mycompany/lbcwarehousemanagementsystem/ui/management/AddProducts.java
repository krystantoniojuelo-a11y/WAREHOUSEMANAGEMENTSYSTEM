package com.mycompany.lbcwarehousemanagementsystem.ui.management;

import javax.swing.*;
import java.awt.*;

public class AddProducts extends JFrame {

    public AddProducts(JFrame parent) {
        setTitle("Add Products");
        setSize(500, 400);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel label = new JLabel("Add Products form goes here", SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 16));
        add(label, BorderLayout.CENTER);

        setVisible(true);
    }
}
