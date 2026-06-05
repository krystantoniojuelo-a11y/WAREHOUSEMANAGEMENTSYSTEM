package com.mycompany.lbcwarehousemanagementsystem.ui.system;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;

public class ViewLogs extends JPanel {
    
    private static final Color LBC_RED = new Color(220, 20, 60);
    private static final Color LBC_DARK_RED = new Color(180, 10, 40);
    private static final Color BG_DARK = new Color(20, 20, 30);
    private static final Color CARD_BG = new Color(40, 40, 50);
    private static final Color ACCENT_GREEN = new Color(76, 175, 80);
    private static final Color ACCENT_BLUE = new Color(33, 150, 243);
    private static final Color ACCENT_ORANGE = new Color(255, 152, 0);
    
    private static final String DB_URL = "jdbc:mysql://localhost:3306/WarehouseManagementSystem?useSSL=false";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";
    
    private JTable table;
    private DefaultTableModel model;
    private JComboBox<String> filterCombo;
    private JButton refreshBtn, clearBtn;
    
    public ViewLogs() {
        setLayout(new BorderLayout());
        setBackground(BG_DARK);
        
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);
        
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(BG_DARK);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JPanel filterPanel = createFilterPanel();
        mainPanel.add(filterPanel, BorderLayout.NORTH);
        
        model = new DefaultTableModel(new String[]{"#", "ID", "Action", "Details", "Timestamp"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        table = new JTable(model);
        table.removeColumn(table.getColumnModel().getColumn(1));
        styleTable(table);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBackground(CARD_BG);
        scrollPane.getViewport().setBackground(CARD_BG);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 70), 1));
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(mainPanel, BorderLayout.CENTER);
        
        loadLogs("All");
    }
    
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel() {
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
        panel.setPreferredSize(new Dimension(0, 100));
        panel.setLayout(new BorderLayout());
        
        JLabel lblTitle = new JLabel("📋 ACTIVITY LOGS");
        lblTitle.setFont(new Font("Arial Black", Font.BOLD, 28));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBorder(BorderFactory.createEmptyBorder(20, 40, 10, 40));
        panel.add(lblTitle, BorderLayout.NORTH);
        
        JLabel lblSubtitle = new JLabel("View system activity and audit trail");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitle.setForeground(new Color(255, 255, 255, 200));
        lblSubtitle.setBorder(BorderFactory.createEmptyBorder(0, 40, 20, 40));
        panel.add(lblSubtitle, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createFilterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 70), 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        JLabel lblFilter = new JLabel("Filter by Action:");
        lblFilter.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblFilter.setForeground(Color.WHITE);
        panel.add(lblFilter);
        
        String[] filters = {"All", "Add Member", "Delete Member", "Update Member", 
                           "Add Receiver", "Delete Receiver", "Update Receiver",
                           "Assign Courier", "Change Delivery Status", "Cancel Delivery"};
        filterCombo = new JComboBox<>(filters);
        filterCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        filterCombo.setBackground(BG_DARK);
        filterCombo.setForeground(Color.WHITE);
        filterCombo.setPreferredSize(new Dimension(200, 35));
        filterCombo.addActionListener(e -> loadLogs((String) filterCombo.getSelectedItem()));
        panel.add(filterCombo);
        
        refreshBtn = createStyledButton("🔄 Refresh", ACCENT_BLUE);
        refreshBtn.addActionListener(e -> loadLogs((String) filterCombo.getSelectedItem()));
        panel.add(refreshBtn);
        
        clearBtn = createStyledButton("🗑️ Clear All Logs", ACCENT_ORANGE);
        clearBtn.addActionListener(e -> clearLogs());
        panel.add(clearBtn);
        
        return panel;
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
        table.setRowHeight(45);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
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
            public Component getTableCellRendererComponent(JTable table, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(JLabel.CENTER);
                setBackground(isSelected ? new Color(LBC_RED.getRed(), LBC_RED.getGreen(), LBC_RED.getBlue(), 80) : CARD_BG);
                setForeground(Color.WHITE);
                return this;
            }
        };
        
        DefaultTableCellRenderer leftRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(JLabel.LEFT);
                setBackground(isSelected ? new Color(LBC_RED.getRed(), LBC_RED.getGreen(), LBC_RED.getBlue(), 80) : CARD_BG);
                setForeground(Color.WHITE);
                return this;
            }
        };
        
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(2).setCellRenderer(leftRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(400);
        table.getColumnModel().getColumn(3).setPreferredWidth(180);
    }
    
    private void loadLogs(String filter) {
        model.setRowCount(0);
        
        String query = "SELECT * FROM logs";
        if (!"All".equals(filter)) {
            query += " WHERE action = ?";
        }
        query += " ORDER BY timestamp DESC LIMIT 500";
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            if (!"All".equals(filter)) {
                ps.setString(1, filter);
            }
            
            ResultSet rs = ps.executeQuery();
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm:ss");
            
            int displayId = 1;
            while (rs.next()) {
                Timestamp timestamp = rs.getTimestamp("timestamp");
                String timeStr = timestamp != null ? sdf.format(timestamp) : "N/A";
                
                model.addRow(new Object[]{
                    displayId++,
                    rs.getInt("id"),
                    rs.getString("action"),
                    rs.getString("details"),
                    timeStr
                });
            }
            
        } catch (SQLException ex) {
            showStyledMessage("Error loading logs: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void clearLogs() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to clear ALL logs?\nThis action cannot be undone.",
            "Confirm Clear Logs",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                 Statement stmt = conn.createStatement()) {
                
                stmt.executeUpdate("DELETE FROM logs");
                showStyledMessage("All logs cleared successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadLogs("All");
                
            } catch (SQLException ex) {
                showStyledMessage("Error clearing logs: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void showStyledMessage(String message, String title, int messageType) {
        UIManager.put("OptionPane.background", CARD_BG);
        UIManager.put("Panel.background", CARD_BG);
        UIManager.put("OptionPane.messageForeground", Color.WHITE);
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }
}