
package com.mycompany.lbcwarehousemanagementsystem.ui.management;

import com.mycompany.lbcwarehousemanagementsystem.ui.system.Signup;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;

public class MemberManagement extends JFrame {

    private JTable courierTable, adminTable;
    private DefaultTableModel courierTableModel, adminTableModel;
    private JTabbedPane tabbedPane;

    private static final String DB_URL = "jdbc:mysql://localhost:3306/WarehouseManagementSystem?useSSL=false";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    private static final Color LBC_RED = new Color(220, 20, 60);
    private static final Color LBC_DARK_RED = new Color(180, 10, 40);
    private static final Color BG_DARK = new Color(20, 20, 30);
    private static final Color CARD_BG = new Color(40, 40, 50);
    private static final Color ACCENT_GREEN = new Color(76, 175, 80);
    private static final Color ACCENT_BLUE = new Color(33, 150, 243);
    private static final Color ACCENT_PURPLE = new Color(156, 39, 176);

    public MemberManagement() {
        setTitle("LBC - Member Management System");
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_DARK);

        add(createLBCHeader(), BorderLayout.NORTH);

        tabbedPane = createStyledTabbedPane();
        add(tabbedPane, BorderLayout.CENTER);

        loadCouriers();
        loadAdmins();
        setVisible(true);
    }

    private JPanel createLBCHeader() {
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
                
                g2d.setColor(new Color(255, 255, 255, 30));
                g2d.fillOval(getWidth() - 100, -50, 150, 150);
                g2d.fillOval(getWidth() - 250, 20, 100, 100);
            }
        };
        headerPanel.setPreferredSize(new Dimension(0, 120));
        headerPanel.setLayout(null);

        JLabel lblLogo = new JLabel("WMS");
        lblLogo.setFont(new Font("Arial Black", Font.BOLD, 32));
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setBounds(40, 20, 350, 40);
        headerPanel.add(lblLogo);

        JLabel lblTitle = new JLabel("👥 MEMBER MANAGEMENT SYSTEM");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(new Color(255, 255, 255, 230));
        lblTitle.setBounds(40, 60, 500, 30);
        headerPanel.add(lblTitle);

        JLabel lblSubtitle = new JLabel("Manage couriers and system administrators");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitle.setForeground(new Color(255, 255, 255, 180));
        lblSubtitle.setBounds(40, 85, 400, 25);
        headerPanel.add(lblSubtitle);

        return headerPanel;
    }

    private JTabbedPane createStyledTabbedPane() {
        JTabbedPane pane = new JTabbedPane() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            }
        };
        
        pane.setBackground(BG_DARK);
        pane.setForeground(Color.WHITE);
        pane.setFont(new Font("Segoe UI", Font.BOLD, 15));
        pane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel courierPanel = createCourierPanel();
        pane.addTab("  👤 COURIERS  ", null, courierPanel, "Manage delivery couriers");
        pane.setBackgroundAt(0, CARD_BG);
        pane.setForegroundAt(0, Color.WHITE);

        JPanel adminPanel = createAdminPanel();
        pane.addTab("  🔐 ADMINISTRATORS  ", null, adminPanel, "Manage system administrators");
        pane.setBackgroundAt(1, CARD_BG);
        pane.setForegroundAt(1, Color.WHITE);

        return pane;
    }

    private JPanel createCourierPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(0, 15));
        mainPanel.setBackground(BG_DARK);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel infoBanner = createInfoBanner(
            "👤 COURIER MANAGEMENT", 
            "Manage delivery personnel and track their performance",
            ACCENT_BLUE
        );
        mainPanel.add(infoBanner, BorderLayout.NORTH);

        courierTableModel = new DefaultTableModel(
            new String[]{"#", "ID", "Name", "Username", "Email", "Phone", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        courierTable = new JTable(courierTableModel);
        courierTable.removeColumn(courierTable.getColumnModel().getColumn(1));
        styleLBCTable(courierTable);

        JScrollPane scrollPane = new JScrollPane(courierTable);
        scrollPane.setBackground(CARD_BG);
        scrollPane.getViewport().setBackground(CARD_BG);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 70), 2));
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = createButtonPanel(true);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        return mainPanel;
    }

    private JPanel createAdminPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(0, 15));
        mainPanel.setBackground(BG_DARK);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel infoBanner = createInfoBanner(
            "🔐 ADMINISTRATOR MANAGEMENT", 
            "⚠️ Handle with care - Administrators have full system access",
            ACCENT_PURPLE
        );
        mainPanel.add(infoBanner, BorderLayout.NORTH);

        adminTableModel = new DefaultTableModel(
            new String[]{"#", "ID", "Name", "Username", "Email", "Phone", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        adminTable = new JTable(adminTableModel);
        adminTable.removeColumn(adminTable.getColumnModel().getColumn(1));
        styleLBCTable(adminTable);

        JScrollPane scrollPane = new JScrollPane(adminTable);
        scrollPane.setBackground(CARD_BG);
        scrollPane.getViewport().setBackground(CARD_BG);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 70), 2));
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = createButtonPanel(false);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        return mainPanel;
    }

    private JPanel createInfoBanner(String title, String subtitle, Color accentColor) {
        JPanel banner = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 60),
                    getWidth(), 0, new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 20)
                );
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                
                g2d.setColor(new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 150));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
            }
        };
        banner.setPreferredSize(new Dimension(0, 70));
        banner.setOpaque(false);
        banner.setLayout(null);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBounds(20, 10, 500, 25);
        banner.add(lblTitle);

        JLabel lblSubtitle = new JLabel(subtitle);
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitle.setForeground(new Color(200, 200, 200));
        lblSubtitle.setBounds(20, 35, 700, 25);
        banner.add(lblSubtitle);

        return banner;
    }

    private JPanel createButtonPanel(boolean isCourier) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 15));
        panel.setBackground(BG_DARK);

        String memberType = isCourier ? "Courier" : "Admin";
        JTable targetTable = isCourier ? courierTable : adminTable;
        DefaultTableModel targetModel = isCourier ? courierTableModel : adminTableModel;

        JButton btnAdd = createModernButton("➕ Add " + memberType, ACCENT_GREEN, 160);
        JButton btnEdit = createModernButton("✏️ Edit", ACCENT_BLUE, 120);
        JButton btnDelete = createModernButton("🗑️ Delete", LBC_RED, 120);
        JButton btnRefresh = createModernButton("🔄 Refresh", new Color(100, 100, 120), 130);

        btnAdd.addActionListener(e -> openSignup(isCourier ? "courier" : "admin"));
        btnEdit.addActionListener(e -> editMember(targetTable, targetModel, memberType));
        btnDelete.addActionListener(e -> deleteMember(targetTable, targetModel, memberType));
        btnRefresh.addActionListener(e -> {
            if (isCourier) loadCouriers();
            else loadAdmins();
        });

        panel.add(btnAdd);
        panel.add(btnEdit);
        panel.add(btnDelete);
        panel.add(btnRefresh);

        return panel;
    }

    private JButton createModernButton(String text, Color bgColor, int width) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2d.setColor(bgColor.darker());
                } else if (getModel().isRollover()) {
                    g2d.setColor(bgColor.brighter());
                } else {
                    g2d.setColor(bgColor);
                }
                
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                
                g2d.setColor(Color.WHITE);
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2d.drawString(getText(), x, y);
            }
        };
        
        button.setPreferredSize(new Dimension(width, 45));
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private void styleLBCTable(JTable table) {
        table.setRowHeight(50);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setBackground(CARD_BG);
        table.setForeground(Color.WHITE);
        table.setGridColor(new Color(60, 60, 70));
        table.setSelectionBackground(new Color(LBC_RED.getRed(), LBC_RED.getGreen(), LBC_RED.getBlue(), 100));
        table.setSelectionForeground(Color.WHITE);
        table.setShowVerticalLines(true);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(1, 1));

        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(30, 30, 40));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setPreferredSize(new Dimension(header.getWidth(), 50));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 3, 0, LBC_RED));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(JLabel.CENTER);
                setBackground(isSelected ? 
                    new Color(LBC_RED.getRed(), LBC_RED.getGreen(), LBC_RED.getBlue(), 100) : CARD_BG);
                setForeground(Color.WHITE);
                setFont(new Font("Segoe UI", Font.PLAIN, 14));
                return this;
            }
        };

        DefaultTableCellRenderer leftRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(JLabel.LEFT);
                setBackground(isSelected ? 
                    new Color(LBC_RED.getRed(), LBC_RED.getGreen(), LBC_RED.getBlue(), 100) : CARD_BG);
                setForeground(Color.WHITE);
                setFont(new Font("Segoe UI", Font.PLAIN, 14));
                return this;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            if (i == 0 || i == 4 || i == 5) {
                table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            } else {
                table.getColumnModel().getColumn(i).setCellRenderer(leftRenderer);
            }
        }

        table.getColumnModel().getColumn(0).setPreferredWidth(60);  
        table.getColumnModel().getColumn(1).setPreferredWidth(200);  
        table.getColumnModel().getColumn(2).setPreferredWidth(150);  
        table.getColumnModel().getColumn(3).setPreferredWidth(230);  
        table.getColumnModel().getColumn(4).setPreferredWidth(140);  
        table.getColumnModel().getColumn(5).setPreferredWidth(100);  
    }

    private void openSignup(String role) {
        new Signup(this, role);
    }

    public void refreshTable() {
        loadCouriers();
        loadAdmins();
    }

    private void loadCouriers() {
        courierTableModel.setRowCount(0);
        String query = "SELECT * FROM members WHERE role != 'admin' OR role IS NULL ORDER BY id";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            int displayId = 1;
            while (rs.next()) {
                courierTableModel.addRow(new Object[]{
                    displayId++,
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("username"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    "🟢 Active"
                });
            }
        } catch (SQLException ex) {
            showStyledMessage("Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadAdmins() {
        adminTableModel.setRowCount(0);
        String query = "SELECT * FROM members WHERE role = 'admin' ORDER BY id";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            int displayId = 1;
            while (rs.next()) {
                adminTableModel.addRow(new Object[]{
                    displayId++,
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("username"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    "🔐 Admin"
                });
            }
        } catch (SQLException ex) {
            showStyledMessage("Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteMember(JTable table, DefaultTableModel model, String memberType) {
        int row = table.getSelectedRow();
        if (row == -1) {
            showStyledMessage("Please select a " + memberType.toLowerCase() + " to delete.", 
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int dbId = (int) model.getValueAt(row, 1);
        String memberName = (String) model.getValueAt(row, 2);

        String confirmMessage = memberType.equals("Admin") 
            ? "⚠️ CRITICAL WARNING ⚠️\n\nYou are about to delete an ADMINISTRATOR!\n\n" +
              "Name: " + memberName + "\n\nThis action CANNOT be undone.\n\nAre you ABSOLUTELY sure?"
            : "Are you sure you want to delete this " + memberType.toLowerCase() + "?\n\n" +
              "Name: " + memberName + "\n\nThis action cannot be undone.";

        int confirm = JOptionPane.showConfirmDialog(this, confirmMessage, 
            "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
                if (memberType.equals("Courier")) {
                    PreparedStatement psUpdate = conn.prepareStatement(
                        "UPDATE deliveries SET courier_id = NULL WHERE courier_id = ?");
                    psUpdate.setInt(1, dbId);
                    psUpdate.executeUpdate();
                }

                PreparedStatement ps = conn.prepareStatement("DELETE FROM members WHERE id=?");
                ps.setInt(1, dbId);
                ps.executeUpdate();

                logAction("Delete " + memberType, "Deleted " + memberType + ": " + memberName + " (ID: " + dbId + ")");
                showStyledMessage("✓ " + memberType + " deleted successfully!", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                
                if (memberType.equals("Courier")) loadCouriers();
                else loadAdmins();
                
            } catch (SQLException ex) {
                showStyledMessage("Database Error: " + ex.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editMember(JTable table, DefaultTableModel model, String memberType) {
        int row = table.getSelectedRow();
        if (row == -1) {
            showStyledMessage("Please select a " + memberType.toLowerCase() + " to edit.",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int dbId = (int) model.getValueAt(row, 1);
        String name = (String) model.getValueAt(row, 2);
        String username = (String) model.getValueAt(row, 3);
        String email = (String) model.getValueAt(row, 4);
        String phone = (String) model.getValueAt(row, 5);

        JTextField nameField = createStyledTextField(name);
        JTextField emailField = createStyledTextField(email);
        JTextField phoneField = createStyledTextField(phone);

        JPanel panel = new JPanel(new GridLayout(4, 2, 15, 15));
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        panel.add(createStyledLabel("Username:"));
        JLabel usernameLabel = new JLabel(username);
        usernameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        usernameLabel.setForeground(new Color(150, 150, 150));
        panel.add(usernameLabel);
        
        panel.add(createStyledLabel("Name:"));
        panel.add(nameField);
        panel.add(createStyledLabel("Email:"));
        panel.add(emailField);
        panel.add(createStyledLabel("Phone:"));
        panel.add(phoneField);

        int result = JOptionPane.showConfirmDialog(this, panel, 
            "✏️ Edit " + memberType + " - " + username, 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                 PreparedStatement ps = conn.prepareStatement(
                     "UPDATE members SET name=?, email=?, phone=? WHERE id=?")) {

                ps.setString(1, nameField.getText().trim());
                ps.setString(2, emailField.getText().trim());
                ps.setString(3, phoneField.getText().trim());
                ps.setInt(4, dbId);
                ps.executeUpdate();

                logAction("Update " + memberType, "Updated " + memberType + ": " + username);
                showStyledMessage("✓ " + memberType + " updated successfully!", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                
                if (memberType.equals("Courier")) loadCouriers();
                else loadAdmins();

            } catch (SQLException ex) {
                showStyledMessage("Database Error: " + ex.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JTextField createStyledTextField(String text) {
        JTextField field = new JTextField(text);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBackground(BG_DARK);
        field.setForeground(Color.WHITE);
        field.setCaretColor(LBC_RED);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 70), 2),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        return field;
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(Color.WHITE);
        return label;
    }

    private void logAction(String action, String details) {
        String sql = "INSERT INTO logs(action, details, timestamp) VALUES(?, ?, NOW())";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, action);
            ps.setString(2, details);
            ps.executeUpdate();
        } catch (SQLException ex) {
            System.err.println("Failed to log action: " + ex.getMessage());
        }
    }

    private void showStyledMessage(String message, String title, int messageType) {
        UIManager.put("OptionPane.background", CARD_BG);
        UIManager.put("Panel.background", CARD_BG);
        UIManager.put("OptionPane.messageForeground", Color.WHITE);
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MemberManagement::new);
    }
}