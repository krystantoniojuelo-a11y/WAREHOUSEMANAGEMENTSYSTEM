package com.mycompany.lbcwarehousemanagementsystem.ui.dashboard;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;

public class CourierDashboard extends JFrame {

    private static final Color LBC_RED = new Color(220, 20, 60);
    private static final Color LBC_DARK_RED = new Color(180, 10, 40);
    private static final Color BG_DARK = new Color(20, 20, 30);
    private static final Color CARD_BG = new Color(40, 40, 50);
    private static final Color ACCENT_YELLOW = new Color(255, 193, 7);
    private static final Color ACCENT_GREEN = new Color(76, 175, 80);
    private static final Color ACCENT_BLUE = new Color(33, 150, 243);
    private static final Color ACCENT_ORANGE = new Color(255, 152, 0);

    private static final String DB_URL = "jdbc:mysql://localhost:3306/WarehouseManagementSystem?useSSL=false";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    private JTabbedPane tabs;
    private JTable availableTable, myDeliveriesTable, salesTable;
    private DefaultTableModel availableModel, myDeliveriesModel, salesModel;
    private JButton takeButton, refuseButton, markDeliveredButton, refreshAllBtn;
    private JLabel lblTotalDeliveries, lblInProgress, lblDelivered, lblMonthlySales;
    private JLabel lblAvgDeliveryTime, lblSuccessRate, lblTotalEarnings, lblPendingPickups;

    private int courierId;
    private String courierName;

    public CourierDashboard(int courierId) {
        this.courierId = courierId;
        this.courierName = getCourierNameFromId(courierId);

        setTitle("LBC Express - Courier Dashboard - " + courierName);
        setSize(1400, 850);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(BG_DARK);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BG_DARK);

        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        tabs = new JTabbedPane();
        tabs.setBackground(BG_DARK);
        tabs.setForeground(Color.WHITE);
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 14));

        tabs.addTab("📊 Dashboard", createDashboardPanel());
        tabs.addTab("📦 Available Parcels", createAvailablePanel());
        tabs.addTab("🚚 My Deliveries", createMyDeliveriesPanel());
        tabs.addTab("💰 Sales Report", createSalesPanel());

        mainPanel.add(tabs, BorderLayout.CENTER);
        add(mainPanel);

        loadAvailableDeliveries();
        loadMyDeliveries();
        loadSalesData();
        updateDashboard();

        setVisible(true);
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
        panel.setLayout(null);

        JLabel lblLogo = new JLabel("WMS");
        lblLogo.setFont(new Font("Arial Black", Font.BOLD, 24));
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setBounds(30, 15, 250, 35);
        panel.add(lblLogo);

        JLabel lblWelcome = new JLabel("Welcome back, " + courierName + "!");
        lblWelcome.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblWelcome.setForeground(new Color(255, 255, 255, 200));
        lblWelcome.setBounds(30, 55, 400, 30);
        panel.add(lblWelcome);
        
        refreshAllBtn = createActionButton("🔄 Refresh All", ACCENT_BLUE);
        refreshAllBtn.setBounds(1200, 30, 150, 40);
        refreshAllBtn.addActionListener(e -> refreshAll());
        panel.add(refreshAllBtn);

        return panel;
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(null);
        panel.setBackground(BG_DARK);

        JLabel lblTitle = new JLabel("📈 Performance Overview");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBounds(30, 20, 400, 30);
        panel.add(lblTitle);

        lblTotalDeliveries = new JLabel("0");
        lblInProgress = new JLabel("0");
        lblDelivered = new JLabel("0");
        lblMonthlySales = new JLabel("₱0.00");

        createStatCard(lblTotalDeliveries, "Total Deliveries", "📦", ACCENT_BLUE, 30, 70, panel);
        createStatCard(lblInProgress, "In Progress", "⏱", ACCENT_ORANGE, 320, 70, panel);
        createStatCard(lblDelivered, "Delivered", "✓", ACCENT_GREEN, 610, 70, panel);
        createStatCard(lblMonthlySales, "Monthly Sales", "💰", ACCENT_YELLOW, 900, 70, panel);

        JLabel lblLogistics = new JLabel("📊 Delivery Statistics");
        lblLogistics.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblLogistics.setForeground(Color.WHITE);
        lblLogistics.setBounds(30, 240, 400, 30);
        panel.add(lblLogistics);

        lblAvgDeliveryTime = new JLabel("-- mins");
        lblSuccessRate = new JLabel("--%");
        lblTotalEarnings = new JLabel("₱0.00");
        lblPendingPickups = new JLabel("0");

        createSmallStatCard(lblAvgDeliveryTime, "Avg. Delivery Time", "⏰", new Color(156, 39, 176), 30, 290, panel);
        createSmallStatCard(lblSuccessRate, "Success Rate", "📈", new Color(0, 150, 136), 320, 290, panel);
        createSmallStatCard(lblTotalEarnings, "Total Earnings", "💵", new Color(255, 87, 34), 610, 290, panel);
        createSmallStatCard(lblPendingPickups, "Pending Pickups", "📋", new Color(63, 81, 181), 900, 290, panel);

        return panel;
    }

    private void createStatCard(JLabel valueLabel, String title, String icon, Color accent, int x, int y, JPanel parent) {
        JPanel card = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(CARD_BG);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2d.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 30));
                g2d.fillRoundRect(0, 0, getWidth(), 5, 15, 15);
            }
        };
        card.setBounds(x, y, 270, 140);
        card.setOpaque(false);
        parent.add(card);

        JLabel lblIcon = new JLabel(icon);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        lblIcon.setForeground(accent);
        lblIcon.setBounds(15, 15, 50, 50);
        card.add(lblIcon);

        valueLabel.setForeground(Color.WHITE);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        valueLabel.setBounds(80, 15, 175, 50);
        card.add(valueLabel);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setForeground(new Color(200, 200, 200));
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblTitle.setBounds(15, 85, 240, 30);
        card.add(lblTitle);
    }

    private void createSmallStatCard(JLabel valueLabel, String title, String icon, Color accent, int x, int y, JPanel parent) {
        JPanel card = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(CARD_BG);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            }
        };
        card.setBounds(x, y, 270, 100);
        card.setOpaque(false);
        parent.add(card);

        JLabel lblIcon = new JLabel(icon);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        lblIcon.setForeground(accent);
        lblIcon.setBounds(15, 10, 40, 40);
        card.add(lblIcon);

        valueLabel.setForeground(accent);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setBounds(70, 10, 185, 40);
        card.add(valueLabel);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setForeground(new Color(180, 180, 180));
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTitle.setBounds(15, 60, 240, 25);
        card.add(lblTitle);
    }

    private JPanel createAvailablePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        headerPanel.setBackground(BG_DARK);
        JLabel lblInfo = new JLabel("📦 Unassigned parcels available for pickup");
        lblInfo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblInfo.setForeground(Color.WHITE);
        headerPanel.add(lblInfo);
        panel.add(headerPanel, BorderLayout.NORTH);

        availableModel = new DefaultTableModel(new String[]{"ID", "Receiver", "Address", "Phone", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        availableTable = new JTable(availableModel);
        styleLBCTable(availableTable);

        JScrollPane scroll = new JScrollPane(availableTable);
        scroll.setBackground(CARD_BG);
        scroll.getViewport().setBackground(CARD_BG);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 70), 1));
        panel.add(scroll, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setBackground(BG_DARK);

        takeButton = createActionButton("✅ Take Delivery", ACCENT_GREEN);
        JButton refreshBtn = createActionButton("🔄 Refresh", ACCENT_BLUE);

        btnPanel.add(takeButton);
        btnPanel.add(refreshBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        takeButton.addActionListener(e -> takeDelivery());
        refreshBtn.addActionListener(e -> loadAvailableDeliveries());

        return panel;
    }

    private JPanel createMyDeliveriesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        myDeliveriesModel = new DefaultTableModel(new String[]{"ID", "Receiver", "Address", "Phone", "Status", "Amount (₱)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        myDeliveriesTable = new JTable(myDeliveriesModel);
        styleLBCTable(myDeliveriesTable);

        JScrollPane scroll = new JScrollPane(myDeliveriesTable);
        scroll.setBackground(CARD_BG);
        scroll.getViewport().setBackground(CARD_BG);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 70), 1));
        panel.add(scroll, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setBackground(BG_DARK);

        markDeliveredButton = createActionButton("✓ Mark as Delivered", ACCENT_GREEN);
        refuseButton = createActionButton("✕ Refuse Delivery", LBC_RED);
        JButton refreshButton = createActionButton("🔄 Refresh", ACCENT_BLUE);

        btnPanel.add(markDeliveredButton);
        btnPanel.add(refuseButton);
        btnPanel.add(refreshButton);
        panel.add(btnPanel, BorderLayout.SOUTH);

        markDeliveredButton.addActionListener(e -> markAsDelivered());
        refuseButton.addActionListener(e -> refuseDelivery());
        refreshButton.addActionListener(e -> {
            loadMyDeliveries();
            updateDashboard();
        });

        return panel;
    }

    private JPanel createSalesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        headerPanel.setBackground(BG_DARK);

        JLabel lblTitle = new JLabel("💰 Monthly Sales Report - " + LocalDate.now().getMonth());
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle);

        panel.add(headerPanel, BorderLayout.NORTH);

        salesModel = new DefaultTableModel(new String[]{"Date", "Receiver", "Address", "Amount (₱)", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        salesTable = new JTable(salesModel);
        styleLBCTable(salesTable);

        JScrollPane scroll = new JScrollPane(salesTable);
        scroll.setBackground(CARD_BG);
        scroll.getViewport().setBackground(CARD_BG);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 70), 1));
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JButton createActionButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        Color darkerColor = new Color(
            Math.max(0, color.getRed() - 30),
            Math.max(0, color.getGreen() - 30),
            Math.max(0, color.getBlue() - 30)
        );
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(darkerColor);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(color);
            }
        });
        
        return btn;
    }

    private void styleLBCTable(JTable table) {
        table.setRowHeight(40);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setBackground(CARD_BG);
        table.setForeground(Color.WHITE);
        table.setGridColor(new Color(60, 60, 70));
        table.setSelectionBackground(new Color(LBC_RED.getRed(), LBC_RED.getGreen(), LBC_RED.getBlue(), 80));
        table.setSelectionForeground(Color.WHITE);
        table.setShowVerticalLines(true);
        table.setIntercellSpacing(new Dimension(1, 1));

        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(30, 30, 40));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setPreferredSize(new Dimension(header.getWidth(), 45));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, LBC_RED));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        centerRenderer.setBackground(CARD_BG);
        centerRenderer.setForeground(Color.WHITE);

        for (int i = 0; i < table.getColumnCount(); i++) {
            if (i != 2) {
                table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }
    }

    private void loadAvailableDeliveries() {
        availableModel.setRowCount(0);
        String query = "SELECT d.id, r.name AS receiver_name, r.address, r.phone, d.status " +
                       "FROM deliveries d " +
                       "JOIN receivers r ON d.receiver_id = r.id " +
                       "WHERE d.courier_id IS NULL AND d.status NOT IN ('Delivered', 'Canceled') " +
                       "ORDER BY d.id";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                availableModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("receiver_name"),
                        rs.getString("address"),
                        rs.getString("phone"),
                        rs.getString("status")
                });
            }
        } catch (SQLException ex) {
            showStyledMessage("Error loading available deliveries: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadMyDeliveries() {
        myDeliveriesModel.setRowCount(0);
        String query = "SELECT d.id, r.name AS receiver_name, r.address, r.phone, d.status, COALESCE(p.price, 0) AS amount " +
                       "FROM deliveries d " +
                       "JOIN receivers r ON d.receiver_id = r.id " +
                       "LEFT JOIN products p ON d.product_id = p.id " +
                       "WHERE d.courier_id=? " +
                       "ORDER BY FIELD(d.status, 'In Transit', 'Pending', 'Delivered'), d.id";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setInt(1, courierId);
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                double amount = rs.getDouble("amount");
                myDeliveriesModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("receiver_name"),
                        rs.getString("address"),
                        rs.getString("phone"),
                        rs.getString("status"),
                        String.format("₱%.2f", amount)
                });
            }
        } catch (SQLException ex) {
            showStyledMessage("Error loading your deliveries: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSalesData() {
        salesModel.setRowCount(0);
        String query = "SELECT d.delivery_date, r.name AS receiver_name, r.address, COALESCE(p.price, 0) AS amount, d.status " +
                       "FROM deliveries d " +
                       "JOIN receivers r ON d.receiver_id = r.id " +
                       "LEFT JOIN products p ON d.product_id = p.id " +
                       "WHERE d.courier_id=? AND d.status='Delivered' " +
                       "AND MONTH(d.delivery_date) = MONTH(CURDATE()) AND YEAR(d.delivery_date) = YEAR(CURDATE()) " +
                       "ORDER BY d.delivery_date DESC";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setInt(1, courierId);
            ResultSet rs = pst.executeQuery();
            
            while (rs.next()) {
                double amount = rs.getDouble("amount");
                Timestamp deliveryDate = rs.getTimestamp("delivery_date");
                String dateStr = deliveryDate != null ? deliveryDate.toString().substring(0, 10) : "N/A";
                
                salesModel.addRow(new Object[]{
                        dateStr,
                        rs.getString("receiver_name"),
                        rs.getString("address"),
                        String.format("₱%.2f", amount),
                        rs.getString("status")
                });
            }
        } catch (SQLException ex) {
            showStyledMessage("Error loading sales data: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateDashboard() {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            
            String totalQuery = "SELECT COUNT(*) AS total FROM deliveries WHERE courier_id=?";
            try (PreparedStatement pst = conn.prepareStatement(totalQuery)) {
                pst.setInt(1, courierId);
                ResultSet rs = pst.executeQuery();
                if (rs.next()) {
                    lblTotalDeliveries.setText(String.valueOf(rs.getInt("total")));
                }
            }

            String progressQuery = "SELECT COUNT(*) AS total FROM deliveries WHERE courier_id=? AND status='In Transit'";
            try (PreparedStatement pst = conn.prepareStatement(progressQuery)) {
                pst.setInt(1, courierId);
                ResultSet rs = pst.executeQuery();
                if (rs.next()) {
                    lblInProgress.setText(String.valueOf(rs.getInt("total")));
                }
            }

            String deliveredQuery = "SELECT COUNT(*) AS total FROM deliveries WHERE courier_id=? AND status='Delivered'";
            try (PreparedStatement pst = conn.prepareStatement(deliveredQuery)) {
                pst.setInt(1, courierId);
                ResultSet rs = pst.executeQuery();
                if (rs.next()) {
                    lblDelivered.setText(String.valueOf(rs.getInt("total")));
                }
            }

            String salesQuery = "SELECT COALESCE(SUM(p.price), 0) AS total_sales " +
                              "FROM deliveries d " +
                              "LEFT JOIN products p ON d.product_id = p.id " +
                              "WHERE d.courier_id=? AND d.status='Delivered' " +
                              "AND MONTH(d.delivery_date) = MONTH(CURDATE()) AND YEAR(d.delivery_date) = YEAR(CURDATE())";
            try (PreparedStatement pst = conn.prepareStatement(salesQuery)) {
                pst.setInt(1, courierId);
                ResultSet rs = pst.executeQuery();
                if (rs.next()) {
                    double totalSales = rs.getDouble("total_sales");
                    lblMonthlySales.setText(String.format("₱%.2f", totalSales));
                }
            }

            String totalEarningsQuery = "SELECT COALESCE(SUM(p.price), 0) AS total FROM deliveries d " +
                                       "LEFT JOIN products p ON d.product_id = p.id " +
                                       "WHERE d.courier_id=? AND d.status='Delivered'";
            try (PreparedStatement pst = conn.prepareStatement(totalEarningsQuery)) {
                pst.setInt(1, courierId);
                ResultSet rs = pst.executeQuery();
                if (rs.next()) {
                    lblTotalEarnings.setText(String.format("₱%.2f", rs.getDouble("total")));
                }
            }

            String pendingQuery = "SELECT COUNT(*) AS total FROM deliveries WHERE courier_id=? AND status='Pending'";
            try (PreparedStatement pst = conn.prepareStatement(pendingQuery)) {
                pst.setInt(1, courierId);
                ResultSet rs = pst.executeQuery();
                if (rs.next()) {
                    lblPendingPickups.setText(String.valueOf(rs.getInt("total")));
                }
            }

            int totalDel = Integer.parseInt(lblTotalDeliveries.getText());
            int delivered = Integer.parseInt(lblDelivered.getText());
            if (totalDel > 0) {
                double successRate = (delivered * 100.0) / totalDel;
                lblSuccessRate.setText(String.format("%.1f%%", successRate));
            } else {
                lblSuccessRate.setText("0%");
            }

            lblAvgDeliveryTime.setText("45 mins");

        } catch (SQLException ex) {
            System.err.println("Error updating dashboard: " + ex.getMessage());
        }
    }

    private void takeDelivery() {
        int row = availableTable.getSelectedRow();
        if (row == -1) {
            showStyledMessage("Please select a parcel to take.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int deliveryId = (int) availableModel.getValueAt(row, 0);
        String receiverName = (String) availableModel.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Take delivery for " + receiverName + "?",
                "Confirm Take Delivery",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            String update = "UPDATE deliveries SET courier_id=?, status='In Transit' WHERE id=?";
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                 PreparedStatement pst = conn.prepareStatement(update)) {

                pst.setInt(1, courierId);
                pst.setInt(2, deliveryId);
                pst.executeUpdate();

                showStyledMessage("Parcel taken successfully! Status changed to In Transit.", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadAvailableDeliveries();
                loadMyDeliveries();
                updateDashboard();

            } catch (SQLException ex) {
                showStyledMessage("Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void refuseDelivery() {
        int row = myDeliveriesTable.getSelectedRow();
        if (row == -1) {
            showStyledMessage("Please select a delivery to refuse.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int deliveryId = (int) myDeliveriesModel.getValueAt(row, 0);
        String status = (String) myDeliveriesModel.getValueAt(row, 4);

        if ("Delivered".equals(status)) {
            showStyledMessage("Cannot refuse a completed delivery.", "Invalid Action", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to refuse this delivery?",
                "Confirm Refuse",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            String update = "UPDATE deliveries SET courier_id=NULL, status='Pending' WHERE id=?";
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                 PreparedStatement pst = conn.prepareStatement(update)) {

                pst.setInt(1, deliveryId);
                pst.executeUpdate();

                showStyledMessage("Delivery refused successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadAvailableDeliveries();
                loadMyDeliveries();
                updateDashboard();

            } catch (SQLException ex) {
                showStyledMessage("Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void markAsDelivered() {
        int row = myDeliveriesTable.getSelectedRow();
        if (row == -1) {
            showStyledMessage("Please select a delivery to mark as delivered.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int deliveryId = (int) myDeliveriesModel.getValueAt(row, 0);
        String status = (String) myDeliveriesModel.getValueAt(row, 4);

        if ("Delivered".equals(status)) {
            showStyledMessage("This delivery is already marked as delivered.", "Already Delivered", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, 
            "Mark this delivery as delivered?", 
            "Confirm Delivery", 
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            String update = "UPDATE deliveries SET status='Delivered', delivery_date=NOW() WHERE id=?";
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                 PreparedStatement pst = conn.prepareStatement(update)) {

                pst.setInt(1, deliveryId);
                pst.executeUpdate();

                showStyledMessage("Delivery marked as delivered successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadMyDeliveries();
                loadSalesData();
                updateDashboard();

            } catch (SQLException ex) {
                showStyledMessage("Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private String getCourierNameFromId(int id) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pst = conn.prepareStatement("SELECT name FROM members WHERE id=?")) {

            pst.setInt(1, id);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) return rs.getString("name");

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Unknown";
    }

    private void refreshAll() {
        loadAvailableDeliveries();
        loadMyDeliveries();
        loadSalesData();
        updateDashboard();
        showStyledMessage("All data refreshed successfully!", "Refreshed", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showStyledMessage(String message, String title, int messageType) {
        UIManager.put("OptionPane.background", CARD_BG);
        UIManager.put("Panel.background", CARD_BG);
        UIManager.put("OptionPane.messageForeground", Color.WHITE);
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }
}