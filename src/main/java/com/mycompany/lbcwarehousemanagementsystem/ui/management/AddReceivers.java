package com.mycompany.lbcwarehousemanagementsystem.ui.management;

import com.mycompany.lbcwarehousemanagementsystem.ui.dashboard.DashboardPanel;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;

public class AddReceivers extends JFrame {

    private JTable table;
    private DefaultTableModel tableModel;
    private JButton addButton, deleteButton, editButton, updateButton, clearButton;
    private JTextField nameField, phoneField, addressField;
    private DashboardPanel dashboard;

    private static final String DB_URL = "jdbc:mysql://localhost:3306/WarehouseManagementSystem?useSSL=false";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    private static final Color LBC_RED = new Color(220, 20, 60);
    private static final Color LBC_DARK_RED = new Color(180, 10, 40);
    private static final Color BG_DARK = new Color(20, 20, 30);
    private static final Color CARD_BG = new Color(40, 40, 50);
    private static final Color ACCENT_GREEN = new Color(76, 175, 80);
    private static final Color ACCENT_BLUE = new Color(33, 150, 243);
    private static final Color ACCENT_YELLOW = new Color(255, 193, 7);

    public AddReceivers(DashboardPanel dashboard) {
        this.dashboard = dashboard;
        setTitle("Receiver Management");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_DARK);

        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(BG_DARK);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel inputPanel = createInputPanel();
        mainPanel.add(inputPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"ID", "Name", "Phone", "Address"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        styleTable(table);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBackground(CARD_BG);
        scrollPane.getViewport().setBackground(CARD_BG);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 70), 1));
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = createButtonPanel();
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);

        addButton.addActionListener(e -> addReceiver());
        deleteButton.addActionListener(e -> deleteReceiver());
        editButton.addActionListener(e -> editReceiver());
        updateButton.addActionListener(e -> updateReceiver());
        clearButton.addActionListener(e -> clearFields());

        loadReceivers();
        setVisible(true);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gradient = new GradientPaint(
                    0, 0, LBC_RED,
                    getWidth(), 0, LBC_DARK_RED
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        headerPanel.setPreferredSize(new Dimension(0, 100));
        headerPanel.setLayout(new BorderLayout());

        JLabel lblTitle = new JLabel("👥 RECEIVER MANAGEMENT");
        lblTitle.setFont(new Font("Arial Black", Font.BOLD, 28));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));
        headerPanel.add(lblTitle, BorderLayout.NORTH);

        JLabel lblSubtitle = new JLabel("Manage delivery receivers and their information");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitle.setForeground(new Color(255, 255, 255, 200));
        lblSubtitle.setBorder(BorderFactory.createEmptyBorder(0, 30, 20, 30));
        headerPanel.add(lblSubtitle, BorderLayout.CENTER);

        return headerPanel;
    }

    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 70), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        nameField = createStyledTextField();
        phoneField = createStyledTextField();
        addressField = createStyledTextField();

        addInputField(panel, "👤 Receiver Name:", nameField, gbc, 0);
        addInputField(panel, "📞 Phone Number:", phoneField, gbc, 1);
        addInputField(panel, "📍 Address:", addressField, gbc, 2);

        return panel;
    }

    private void addInputField(JPanel panel, String label, JTextField field, GridBagConstraints gbc, int row) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.3;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(Color.WHITE);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        panel.add(field, gbc);
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField(30);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBackground(BG_DARK);
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 70), 1),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        return field;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        panel.setBackground(BG_DARK);

        addButton = createStyledButton("➕ Add Receiver", ACCENT_GREEN);
        editButton = createStyledButton("✏️ Edit", ACCENT_BLUE);
        updateButton = createStyledButton("💾 Update", ACCENT_YELLOW);
        deleteButton = createStyledButton("🗑️ Delete", LBC_RED);
        clearButton = createStyledButton("🔄 Clear", new Color(100, 100, 120));

        panel.add(addButton);
        panel.add(editButton);
        panel.add(updateButton);
        panel.add(deleteButton);
        panel.add(clearButton);

        return panel;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        Color darkerBg = new Color(
            Math.max(0, bgColor.getRed() - 30),
            Math.max(0, bgColor.getGreen() - 30),
            Math.max(0, bgColor.getBlue() - 30)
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

    private void styleTable(JTable table) {
        table.setRowHeight(40);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setBackground(CARD_BG);
        table.setForeground(Color.WHITE);
        table.setGridColor(new Color(60, 60, 70));
        table.setSelectionBackground(new Color(LBC_RED.getRed(), LBC_RED.getGreen(), LBC_RED.getBlue(), 80));
        table.setSelectionForeground(Color.WHITE);
        table.setShowVerticalLines(true);
        table.setShowHorizontalLines(true);

        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(30, 30, 40));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setPreferredSize(new Dimension(header.getWidth(), 45));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, LBC_RED));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(JLabel.CENTER);
                setBackground(isSelected ? new Color(LBC_RED.getRed(), LBC_RED.getGreen(), LBC_RED.getBlue(), 80) : CARD_BG);
                setForeground(Color.WHITE);
                return this;
            }
        };

        DefaultTableCellRenderer leftRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(JLabel.LEFT);
                setBackground(isSelected ? new Color(LBC_RED.getRed(), LBC_RED.getGreen(), LBC_RED.getBlue(), 80) : CARD_BG);
                setForeground(Color.WHITE);
                return this;
            }
        };

        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(1).setCellRenderer(leftRenderer);
        table.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(leftRenderer);

        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(400);
    }

    private void loadReceivers() {
        tableModel.setRowCount(0);
        String query = "SELECT * FROM receivers ORDER BY id";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            int displayId = 1;
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        displayId++,
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("address")
                });
            }

        } catch (SQLException ex) {
            showStyledMessage("Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addReceiver() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();
        
        if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
            showStyledMessage("Please fill all fields", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO receivers (name, phone, address) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, address);
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            int receiverId = 0;
            if (keys.next()) receiverId = keys.getInt(1);

            PreparedStatement psDelivery = conn.prepareStatement(
                    "INSERT INTO deliveries (receiver_id, courier_id, status, package_details, delivery_date) " +
                            "VALUES (?, NULL, 'Pending', '', NOW())"
            );
            psDelivery.setInt(1, receiverId);
            psDelivery.executeUpdate();

            PreparedStatement psLog = conn.prepareStatement(
                    "INSERT INTO logs (action, details, timestamp) VALUES (?, ?, NOW())"
            );
            psLog.setString(1, "Add Receiver");
            psLog.setString(2, "Added receiver: " + name);
            psLog.executeUpdate();

            loadReceivers();
            clearFields();
            showStyledMessage("Receiver added successfully and delivery created!", "Success", JOptionPane.INFORMATION_MESSAGE);
            if (dashboard != null) dashboard.refreshDashboard();

        } catch (SQLException ex) {
            showStyledMessage("Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        nameField.setText("");
        phoneField.setText("");
        addressField.setText("");
    }

    private void deleteReceiver() {
        int row = table.getSelectedRow();
        if (row == -1) {
            showStyledMessage("Please select a receiver to delete", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = tableModel.getValueAt(row, 1).toString();
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete receiver: " + name + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        
        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            PreparedStatement psGetId = conn.prepareStatement("SELECT id FROM receivers WHERE name=?");
            psGetId.setString(1, name);
            ResultSet rs = psGetId.executeQuery();
            int dbId = -1;
            if (rs.next()) dbId = rs.getInt("id");
            if (dbId == -1) return;

            PreparedStatement ps1 = conn.prepareStatement("DELETE FROM deliveries WHERE receiver_id=?");
            ps1.setInt(1, dbId);
            ps1.executeUpdate();

            PreparedStatement ps2 = conn.prepareStatement("DELETE FROM receivers WHERE id=?");
            ps2.setInt(1, dbId);
            ps2.executeUpdate();

            PreparedStatement psLog = conn.prepareStatement(
                    "INSERT INTO logs (action, details, timestamp) VALUES (?, ?, NOW())"
            );
            psLog.setString(1, "Delete Receiver");
            psLog.setString(2, "Deleted receiver: " + name);
            psLog.executeUpdate();

            loadReceivers();
            showStyledMessage("Receiver deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            if (dashboard != null) dashboard.refreshDashboard();

        } catch (SQLException ex) {
            showStyledMessage("Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editReceiver() {
        int row = table.getSelectedRow();
        if (row == -1) {
            showStyledMessage("Please select a receiver to edit", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        nameField.setText(tableModel.getValueAt(row, 1).toString());
        phoneField.setText(tableModel.getValueAt(row, 2).toString());
        addressField.setText(tableModel.getValueAt(row, 3).toString());
    }

    private void updateReceiver() {
        int row = table.getSelectedRow();
        if (row == -1) {
            showStyledMessage("Please select a receiver to update", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String oldName = tableModel.getValueAt(row, 1).toString();

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            PreparedStatement psGetId = conn.prepareStatement("SELECT id FROM receivers WHERE name=?");
            psGetId.setString(1, oldName);
            ResultSet rs = psGetId.executeQuery();
            int dbId = -1;
            if (rs.next()) dbId = rs.getInt("id");
            if (dbId == -1) return;

            PreparedStatement ps = conn.prepareStatement(
                    "UPDATE receivers SET name=?, phone=?, address=? WHERE id=?"
            );
            ps.setString(1, nameField.getText().trim());
            ps.setString(2, phoneField.getText().trim());
            ps.setString(3, addressField.getText().trim());
            ps.setInt(4, dbId);
            ps.executeUpdate();

            PreparedStatement psLog = conn.prepareStatement(
                    "INSERT INTO logs (action, details, timestamp) VALUES (?, ?, NOW())"
            );
            psLog.setString(1, "Update Receiver");
            psLog.setString(2, "Updated receiver: " + oldName + " -> " + nameField.getText());
            psLog.executeUpdate();

            loadReceivers();
            clearFields();
            showStyledMessage("Receiver updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            if (dashboard != null) dashboard.refreshDashboard();

        } catch (SQLException ex) {
            showStyledMessage("Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showStyledMessage(String message, String title, int messageType) {
        UIManager.put("OptionPane.background", CARD_BG);
        UIManager.put("Panel.background", CARD_BG);
        UIManager.put("OptionPane.messageForeground", Color.WHITE);
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AddReceivers(null));
    }
}