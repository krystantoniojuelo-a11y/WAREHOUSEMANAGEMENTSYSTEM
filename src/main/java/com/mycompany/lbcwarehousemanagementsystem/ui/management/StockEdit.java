package com.mycompany.lbcwarehousemanagementsystem.ui.management;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.*;

public class StockEdit extends JDialog {

    private JTextField nameField, priceField, imageField;
    private JComboBox<String> receiverCombo, statusCombo;
    private Map<String, Integer> receiverMap = new HashMap<>();
    private int productId = -1;
    private EditStocksPanel parent;

    private static final String DB_URL = "jdbc:mysql://localhost:3306/WarehouseManagementSystem?useSSL=false";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    private static final Color LBC_RED = new Color(220, 20, 60);
    private static final Color BG_DARK = new Color(20, 20, 30);
    private static final Color CARD_BG = new Color(40, 40, 50);
    private static final Color ACCENT_GREEN = new Color(76, 175, 80);
    private static final Color ACCENT_BLUE = new Color(33, 150, 243);

    public StockEdit(EditStocksPanel parent) {
        this.parent = parent;
        this.productId = -1;
        initComponents("Add New Product");
        loadReceivers();
    }

    public StockEdit(int id, EditStocksPanel parent) {
        this.parent = parent;
        this.productId = id;
        initComponents("Edit Product");
        loadReceivers();
        loadProductData();
    }

    private void initComponents(String title) {
        setTitle(title);
        setSize(600, 550);
        setLocationRelativeTo(parent);
        setModal(true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(BG_DARK);

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(LBC_RED);
        headerPanel.setPreferredSize(new Dimension(0, 80));
        headerPanel.setLayout(new BorderLayout());

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        headerPanel.add(lblTitle, BorderLayout.CENTER);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBackground(CARD_BG);
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        int row = 0;

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.3;
        formPanel.add(createLabel("Product Name:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        nameField = createTextField();
        formPanel.add(nameField, gbc);

        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.3;
        formPanel.add(createLabel("Price (₱):"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        priceField = createTextField();
        formPanel.add(priceField, gbc);

        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.3;
        formPanel.add(createLabel("Image URL:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        imageField = createTextField();
        formPanel.add(imageField, gbc);

        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.3;
        formPanel.add(createLabel("Delivery To:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        receiverCombo = createStyledCombo();
        formPanel.add(receiverCombo, gbc);

        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.3;
        formPanel.add(createLabel("Delivery Status:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        statusCombo = createStyledCombo();
        statusCombo.addItem("Pending");
        statusCombo.addItem("In Transit");
        statusCombo.addItem("Delivered");
        statusCombo.addItem("Canceled");
        formPanel.add(statusCombo, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(BG_DARK);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 20));

        JButton saveBtn = createStyledButton("💾 Save", ACCENT_GREEN);
        JButton cancelBtn = createStyledButton("✕ Cancel", new Color(150, 150, 150));

        saveBtn.addActionListener(e -> saveProduct());
        cancelBtn.addActionListener(e -> dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(Color.WHITE);
        return label;
    }

    private JTextField createTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBackground(BG_DARK);
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 70), 2),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        return field;
    }

    private JComboBox<String> createStyledCombo() {
        JComboBox<String> combo = new JComboBox<>();
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        combo.setBackground(BG_DARK);
        combo.setForeground(Color.WHITE);
        combo.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 70), 2));
        
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, 
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBackground(isSelected ? ACCENT_BLUE : BG_DARK);
                setForeground(Color.WHITE);
                setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
                return this;
            }
        });
        
        return combo;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setBorder(BorderFactory.createEmptyBorder(12, 30, 12, 30));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        Color darkerBg = new Color(
            Math.max(0, bgColor.getRed() - 20),
            Math.max(0, bgColor.getGreen() - 20),
            Math.max(0, bgColor.getBlue() - 20)
        );

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(darkerBg);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private void loadReceivers() {
        receiverCombo.removeAllItems();
        receiverCombo.addItem("-- Select Receiver --");
        receiverMap.clear();

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, name, address FROM receivers ORDER BY name")) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String address = rs.getString("address");
                String display = name + " - " + address;
                receiverCombo.addItem(display);
                receiverMap.put(display, id);
            }

        } catch (SQLException e) {
            showMessage("Error loading receivers: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadProductData() {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT p.item_name, p.price, p.image_path, d.receiver_id, d.status " +
                 "FROM products p " +
                 "LEFT JOIN deliveries d ON p.id = d.product_id " +
                 "WHERE p.id = ?")) {

            ps.setInt(1, productId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                nameField.setText(rs.getString("item_name"));
                priceField.setText(String.valueOf(rs.getDouble("price")));
                imageField.setText(rs.getString("image_path"));

                int receiverId = rs.getInt("receiver_id");
                if (!rs.wasNull()) {
                    for (int i = 0; i < receiverCombo.getItemCount(); i++) {
                        String item = receiverCombo.getItemAt(i);
                        if (receiverMap.containsKey(item) && receiverMap.get(item) == receiverId) {
                            receiverCombo.setSelectedIndex(i);
                            break;
                        }
                    }
                }

                String status = rs.getString("status");
                if (status != null) {
                    statusCombo.setSelectedItem(status);
                }
            }

        } catch (SQLException e) {
            showMessage("Error loading product: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveProduct() {
        String name = nameField.getText().trim();
        String priceText = priceField.getText().trim();
        String imageUrl = imageField.getText().trim();
        String selectedReceiver = (String) receiverCombo.getSelectedItem();
        String status = (String) statusCombo.getSelectedItem();

        if (name.isEmpty() || priceText.isEmpty()) {
            showMessage("Please fill in Product Name and Price!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceText);
        } catch (NumberFormatException e) {
            showMessage("Invalid price format!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Integer receiverId = null;
        if (selectedReceiver != null && !selectedReceiver.equals("-- Select Receiver --")) {
            receiverId = receiverMap.get(selectedReceiver);
        }

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            
            if (productId == -1) {
                PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO products (item_name, price, image_path) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, name);
                ps.setDouble(2, price);
                ps.setString(3, imageUrl);
                ps.executeUpdate();

                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) {
                    productId = keys.getInt(1);
                }
            } else {
                PreparedStatement ps = conn.prepareStatement(
                    "UPDATE products SET item_name=?, price=?, image_path=? WHERE id=?");
                ps.setString(1, name);
                ps.setDouble(2, price);
                ps.setString(3, imageUrl);
                ps.setInt(4, productId);
                ps.executeUpdate();
            }

            if (receiverId != null) {
                PreparedStatement checkPs = conn.prepareStatement(
                    "SELECT id FROM deliveries WHERE product_id=?");
                checkPs.setInt(1, productId);
                ResultSet checkRs = checkPs.executeQuery();

                if (checkRs.next()) {
                    PreparedStatement updatePs = conn.prepareStatement(
                        "UPDATE deliveries SET receiver_id=?, status=? WHERE product_id=?");
                    updatePs.setInt(1, receiverId);
                    updatePs.setString(2, status);
                    updatePs.setInt(3, productId);
                    updatePs.executeUpdate();
                } else {
                    PreparedStatement insertPs = conn.prepareStatement(
                        "INSERT INTO deliveries (product_id, receiver_id, status, amount) VALUES (?, ?, ?, ?)");
                    insertPs.setInt(1, productId);
                    insertPs.setInt(2, receiverId);
                    insertPs.setString(3, status);
                    insertPs.setDouble(4, price);
                    insertPs.executeUpdate();
                }
            }

            showMessage("Product saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            parent.loadProducts();
            dispose();

        } catch (SQLException e) {
            showMessage("Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showMessage(String message, String title, int type) {
        UIManager.put("OptionPane.background", CARD_BG);
        UIManager.put("Panel.background", CARD_BG);
        UIManager.put("OptionPane.messageForeground", Color.WHITE);
        JOptionPane.showMessageDialog(this, message, title, type);
    }
}
