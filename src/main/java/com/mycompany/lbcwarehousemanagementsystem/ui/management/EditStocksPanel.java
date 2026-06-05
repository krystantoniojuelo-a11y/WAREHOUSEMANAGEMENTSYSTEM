package com.mycompany.lbcwarehousemanagementsystem.ui.management;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.net.URL;
import java.sql.*;

public class EditStocksPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private JButton addBtn, editBtn, deleteBtn, refreshBtn;
    private JTextField searchField;

    private static final String DB_URL = "jdbc:mysql://localhost:3306/WarehouseManagementSystem?useSSL=false";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    private static final Color LBC_RED = new Color(220, 20, 60);
    private static final Color LBC_DARK_RED = new Color(180, 10, 40);
    private static final Color BG_DARK = new Color(20, 20, 30);
    private static final Color CARD_BG = new Color(40, 40, 50);
    private static final Color ACCENT_GREEN = new Color(76, 175, 80);
    private static final Color ACCENT_BLUE = new Color(33, 150, 243);

    public EditStocksPanel() {
        setLayout(new BorderLayout());
        setBackground(BG_DARK);

        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(BG_DARK);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        model = new DefaultTableModel(
                new Object[]{"ID", "Product Name", "Delivery To", "Address", "Price", "Image"}, 0
        ) {
            public boolean isCellEditable(int row, int col) { return false; }
            public Class<?> getColumnClass(int column) {
                if(column == 5) return ImageIcon.class; 
                return Object.class;
            }
        };

        table = new JTable(model);
        styleTable(table);
        
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                if (value instanceof ImageIcon) {
                    JLabel label = new JLabel((ImageIcon) value);
                    label.setHorizontalAlignment(JLabel.CENTER);
                    label.setOpaque(true);
                    label.setBackground(isSelected ? new Color(LBC_RED.getRed(), LBC_RED.getGreen(), LBC_RED.getBlue(), 80) : CARD_BG);
                    return label;
                } else {
                    JLabel label = new JLabel("No Image");
                    label.setHorizontalAlignment(JLabel.CENTER);
                    label.setOpaque(true);
                    label.setForeground(Color.GRAY);
                    label.setBackground(isSelected ? new Color(LBC_RED.getRed(), LBC_RED.getGreen(), LBC_RED.getBlue(), 80) : CARD_BG);
                    return label;
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBackground(CARD_BG);
        scrollPane.getViewport().setBackground(CARD_BG);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 70), 1));
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        addBtn.addActionListener(e -> new StockEdit(this).setVisible(true));
        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) { 
                showStyledMessage("Please select a product to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return; 
            }
            int id = (int)model.getValueAt(row, 0);
            new StockEdit(id, this).setVisible(true);
        });
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) { 
                showStyledMessage("Please select a product to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return; 
            }
            int id = (int)model.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this product?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                     PreparedStatement ps = conn.prepareStatement("DELETE FROM products WHERE id=?")) {
                    ps.setInt(1, id); 
                    ps.executeUpdate();
                    showStyledMessage("Product deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    loadProducts();
                } catch(Exception ex) { 
                    showStyledMessage("Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        refreshBtn.addActionListener(e -> {
            searchField.setText("");
            loadProducts();
        });

        loadProducts();
    }

    private JPanel createHeaderPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BG_DARK);

        JPanel gradientHeader = new JPanel() {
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
        gradientHeader.setLayout(new BorderLayout());
        gradientHeader.setPreferredSize(new Dimension(0, 100));

        JLabel lblTitle = new JLabel("📦 INVENTORY MANAGEMENT");
        lblTitle.setFont(new Font("Arial Black", Font.BOLD, 28));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBorder(BorderFactory.createEmptyBorder(20, 40, 10, 20));
        gradientHeader.add(lblTitle, BorderLayout.NORTH);

        JLabel lblSubtitle = new JLabel("Manage your warehouse products and deliveries");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitle.setForeground(new Color(255, 255, 255, 200));
        lblSubtitle.setBorder(BorderFactory.createEmptyBorder(0, 40, 20, 20));
        gradientHeader.add(lblSubtitle, BorderLayout.CENTER);

        mainPanel.add(gradientHeader, BorderLayout.NORTH);

        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 15, 15));
        controlPanel.setBackground(new Color(30, 30, 40));

        addBtn = createStyledButton("➕ Add Product", ACCENT_GREEN);
        editBtn = createStyledButton("✏️ Edit Product", ACCENT_BLUE);
        deleteBtn = createStyledButton("🗑️ Delete Product", LBC_RED);
        refreshBtn = createStyledButton("🔄 Refresh", new Color(100, 100, 120));

        searchField = new JTextField(20);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setBackground(CARD_BG);
        searchField.setForeground(Color.WHITE);
        searchField.setCaretColor(Color.WHITE);
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 70), 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        JButton searchBtn = createStyledButton("🔍 Search", new Color(33, 150, 243));
        searchBtn.addActionListener(e -> loadProducts(searchField.getText().trim()));

        searchField.addActionListener(e -> loadProducts(searchField.getText().trim()));

        controlPanel.add(addBtn);
        controlPanel.add(editBtn);
        controlPanel.add(deleteBtn);
        controlPanel.add(refreshBtn);
        controlPanel.add(Box.createHorizontalStrut(20));
        controlPanel.add(new JLabel("Search:") {{
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.PLAIN, 14));
        }});
        controlPanel.add(searchField);
        controlPanel.add(searchBtn);

        mainPanel.add(controlPanel, BorderLayout.CENTER);

        return mainPanel;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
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
        table.setRowHeight(70);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setBackground(CARD_BG);
        table.setForeground(Color.WHITE);
        table.setGridColor(new Color(60, 60, 70));
        table.setSelectionBackground(new Color(LBC_RED.getRed(), LBC_RED.getGreen(), LBC_RED.getBlue(), 80));
        table.setSelectionForeground(Color.WHITE);
        table.setShowVerticalLines(true);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(1, 1));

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
                setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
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
                setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                return this;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            if (i == 1 || i == 3) {
                table.getColumnModel().getColumn(i).setCellRenderer(leftRenderer);
            } else if (i != 5) {
                table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }

        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(250);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);
        table.getColumnModel().getColumn(5).setPreferredWidth(100);
    }

    private void showStyledMessage(String message, String title, int messageType) {
        UIManager.put("OptionPane.background", CARD_BG);
        UIManager.put("Panel.background", CARD_BG);
        UIManager.put("OptionPane.messageForeground", Color.WHITE);
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }

    public void loadProducts() { 
        loadProducts(""); 
    }

    public void loadProducts(String search) {
        model.setRowCount(0);
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement()) {

            String sql = "SELECT p.id, p.item_name, p.price, p.image_path, " +
                         "IFNULL(r.name,'N/A') AS receiver_name, " +
                         "IFNULL(r.address,'N/A') AS receiver_address " +
                         "FROM products p " +
                         "LEFT JOIN deliveries d ON p.id = d.product_id " +
                         "LEFT JOIN receivers r ON d.receiver_id = r.id";

            if (!search.isEmpty()) {
                sql += " WHERE p.item_name LIKE '%" + search + "%' OR r.name LIKE '%" + search + "%'";
            }

            ResultSet rs = stmt.executeQuery(sql);

            while(rs.next()) {
                String url = rs.getString("image_path");
                ImageIcon icon = null;
                if(url != null && !url.isEmpty()) {
                    try {
                        icon = new ImageIcon(new URL(url));
                        Image img = icon.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
                        icon = new ImageIcon(img);
                    } catch(Exception e) {
                        icon = null;
                    }
                }

                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("item_name"),
                        rs.getString("receiver_name"),
                        rs.getString("receiver_address"),
                        String.format("₱%.2f", rs.getDouble("price")),
                        icon
                });
            }

        } catch(Exception ex) { 
            showStyledMessage("Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}