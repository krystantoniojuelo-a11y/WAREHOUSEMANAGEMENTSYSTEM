package com.mycompany.lbcwarehousemanagementsystem.ui.dashboard;

import com.mycompany.lbcwarehousemanagementsystem.utils.LoggerUtil;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.print.*;
import java.io.FileOutputStream;
import java.sql.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.Locale;

public class DashboardPanel extends JPanel {

    private static final Color LBC_RED = new Color(220, 20, 60);
    private static final Color LBC_DARK_RED = new Color(180, 10, 40);
    private static final Color BG_DARK = new Color(20, 20, 30);
    private static final Color CARD_BG = new Color(40, 40, 50);
    private static final Color ACCENT_YELLOW = new Color(255, 193, 7);
    private static final Color ACCENT_GREEN = new Color(76, 175, 80);
    private static final Color ACCENT_BLUE = new Color(33, 150, 243);
    private static final Color ACCENT_ORANGE = new Color(255, 152, 0);
    private static final Color ACCENT_PINK = new Color(233, 30, 99);

    private static final String DB_URL = "jdbc:mysql://localhost:3306/WarehouseManagementSystem?useSSL=false";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    private DefaultTableModel courierTableModel;

    public DashboardPanel() {
        setLayout(null);
        setBackground(BG_DARK);

        JPanel headerPanel = createHeaderPanel();
        headerPanel.setBounds(0, 0, 1200, 80);
        add(headerPanel);

        int totalPackages = getCount("deliveries");
        int delivered = getDeliveredCount();
        int canceled = getCanceledCount();
        int pending = totalPackages - delivered - canceled;
        int couriers = getCount("members");

        createModernCard("Total Packages", totalPackages, ACCENT_YELLOW, "📦", 40, 100);
        createModernCard("Delivered", delivered, ACCENT_GREEN, "✓", 260, 100);
        createModernCard("Pending", pending, ACCENT_ORANGE, "⏱", 480, 100);
        createModernCard("Canceled", canceled, ACCENT_PINK, "✕", 700, 100);
        createModernCard("Active Couriers", couriers, ACCENT_BLUE, "👤", 920, 100);

        createTableSection("Courier Performance", 40, 250, 560, 280);
        createPendingSection("Pending Deliveries", 620, 250, 560, 280);
        
        createPOSSection("Point of Sale Summary", 40, 550, 1140, 200);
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
        panel.setLayout(null);

        JLabel lblLogo = new JLabel("WMS");
        lblLogo.setFont(new Font("Arial Black", Font.BOLD, 28));
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setBounds(40, 15, 300, 50);
        panel.add(lblLogo);

        JLabel lblSubtitle = new JLabel("Warehouse Dashboard");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblSubtitle.setForeground(new Color(255, 255, 255, 200));
        lblSubtitle.setBounds(350, 25, 250, 30);
        panel.add(lblSubtitle);

        return panel;
    }

    private void createModernCard(String title, int value, Color accent, String icon, int x, int y) {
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
        card.setBounds(x, y, 200, 120);
        card.setOpaque(false);
        add(card);

        JLabel lblIcon = new JLabel(icon);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        lblIcon.setForeground(accent);
        lblIcon.setBounds(15, 15, 50, 40);
        card.add(lblIcon);

        JLabel lblValue = new JLabel(String.valueOf(value));
        lblValue.setForeground(Color.WHITE);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 40));
        lblValue.setBounds(75, 10, 110, 50);
        card.add(lblValue);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setForeground(new Color(200, 200, 200));
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblTitle.setBounds(15, 70, 170, 30);
        card.add(lblTitle);
    }

    private void createTableSection(String title, int x, int y, int width, int height) {
        JPanel section = createSectionPanel(title, x, y, width, height);
        
        JTable table = new JTable();
        courierTableModel = new DefaultTableModel(new String[]{"Courier Name", "Delivered"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table.setModel(courierTableModel);
        styleLBCTable(table);
        
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(15, 50, width - 30, height - 65);
        scroll.setBackground(CARD_BG);
        scroll.getViewport().setBackground(CARD_BG);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        section.add(scroll);
        
        loadCourierData(courierTableModel);
    }

    private void loadCourierData(DefaultTableModel model) {
        model.setRowCount(0);
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT m.name, COUNT(d.id) as delivered_count " +
                     "FROM members m " +
                     "LEFT JOIN deliveries d ON m.id = d.courier_id AND d.status = 'Delivered' " +
                     "WHERE m.role != 'admin' OR m.role IS NULL " +
                     "GROUP BY m.id, m.name " +
                     "ORDER BY delivered_count DESC")) {
            
            while (rs.next()) {
                String name = rs.getString("name");
                int count = rs.getInt("delivered_count");
                model.addRow(new Object[]{name, count});
            }
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        }
    }

    private void createPendingSection(String title, int x, int y, int width, int height) {
        JPanel section = createSectionPanel(title, x, y, width, height);
        
        JTable table = new JTable();
        DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Receiver", "Courier", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table.setModel(model);
        styleLBCTable(table);
        
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(15, 50, width - 30, height - 130);
        scroll.setBackground(CARD_BG);
        scroll.getViewport().setBackground(CARD_BG);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        section.add(scroll);
        
        JButton btnQuickAssign = new JButton("👤 Quick Assign");
        btnQuickAssign.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnQuickAssign.setForeground(Color.WHITE);
        btnQuickAssign.setBackground(ACCENT_BLUE);
        btnQuickAssign.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btnQuickAssign.setFocusPainted(false);
        btnQuickAssign.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnQuickAssign.setBounds(15, height - 60, 160, 35);
        
        btnQuickAssign.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnQuickAssign.setBackground(new Color(23, 140, 233));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnQuickAssign.setBackground(ACCENT_BLUE);
            }
        });
        
        btnQuickAssign.addActionListener(e -> quickAssignCourier(table, model));
        section.add(btnQuickAssign);
        
        JButton btnChangeStatus = new JButton("📊 Change Status");
        btnChangeStatus.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnChangeStatus.setForeground(Color.WHITE);
        btnChangeStatus.setBackground(ACCENT_ORANGE);
        btnChangeStatus.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btnChangeStatus.setFocusPainted(false);
        btnChangeStatus.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnChangeStatus.setBounds(190, height - 60, 160, 35);
        
        btnChangeStatus.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnChangeStatus.setBackground(new Color(235, 142, 0));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnChangeStatus.setBackground(ACCENT_ORANGE);
            }
        });
        
        btnChangeStatus.addActionListener(e -> changeDeliveryStatus(table, model));
        section.add(btnChangeStatus);
        
        JButton btnRefresh = new JButton("🔄");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setBackground(new Color(100, 100, 120));
        btnRefresh.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btnRefresh.setFocusPainted(false);
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefresh.setBounds(365, height - 60, 50, 35);
        
        btnRefresh.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnRefresh.setBackground(new Color(80, 80, 100));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnRefresh.setBackground(new Color(100, 100, 120));
            }
        });
        
        btnRefresh.addActionListener(e -> {
            loadPendingDeliveries(model);
            refreshDashboard();
        });
        section.add(btnRefresh);
        
        loadPendingDeliveries(model);
    }

    private void loadPendingDeliveries(DefaultTableModel model) {
        model.setRowCount(0);
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT d.id, r.name as receiver, m.name as courier, d.status " +
                     "FROM deliveries d " +
                     "JOIN receivers r ON d.receiver_id = r.id " +
                     "LEFT JOIN members m ON d.courier_id = m.id " +
                     "WHERE d.status IN ('Pending', 'In Transit') " +
                     "ORDER BY d.id ASC")) {
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String receiver = rs.getString("receiver");
                String courier = rs.getString("courier");
                if (courier == null) courier = "Unassigned";
                String status = rs.getString("status");
                model.addRow(new Object[]{"#" + id, receiver, courier, status});
            }
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            showStyledMessage("Error loading pending deliveries: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshDashboard() {
        Component[] components = getComponents();
        for (Component comp : components) {
            if (comp instanceof JPanel) {
                remove(comp);
            }
        }
        
        JPanel headerPanel = createHeaderPanel();
        headerPanel.setBounds(0, 0, 1200, 80);
        add(headerPanel);

        int totalPackages = getCount("deliveries");
        int delivered = getDeliveredCount();
        int canceled = getCanceledCount();
        int pending = totalPackages - delivered - canceled;
        int couriers = getCount("members");

        createModernCard("Total Packages", totalPackages, ACCENT_YELLOW, "📦", 40, 100);
        createModernCard("Delivered", delivered, ACCENT_GREEN, "✓", 260, 100);
        createModernCard("Pending", pending, ACCENT_ORANGE, "⏱", 480, 100);
        createModernCard("Canceled", canceled, ACCENT_PINK, "✕", 700, 100);
        createModernCard("Active Couriers", couriers, ACCENT_BLUE, "👤", 920, 100);

        createTableSection("Courier Performance", 40, 250, 560, 280);
        createPendingSection("Pending Deliveries", 620, 250, 560, 280);
        
        createPOSSection("Point of Sale Summary", 40, 550, 1140, 200);
        
        revalidate();
        repaint();
    }

    private void quickAssignCourier(JTable table, DefaultTableModel model) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showStyledMessage("Please select a delivery to assign.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String idStr = (String) model.getValueAt(selectedRow, 0);
        int deliveryId = Integer.parseInt(idStr.replace("#", ""));
        String receiverName = (String) model.getValueAt(selectedRow, 1);
        
        List<String> courierList = new ArrayList<>();
        Map<String, Integer> courierMap = new HashMap<>();
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                 "SELECT id, name FROM members WHERE role != 'admin' OR role IS NULL ORDER BY name")) {
            
            while (rs.next()) {
                String courierName = rs.getString("name");
                int courierId = rs.getInt("id");
                courierList.add(courierName);
                courierMap.put(courierName, courierId);
            }
        } catch (SQLException ex) {
            showStyledMessage("Error loading couriers: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (courierList.isEmpty()) {
            showStyledMessage("No couriers available.", "No Couriers", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String selectedCourier = (String) JOptionPane.showInputDialog(
            this,
            "Assign courier for delivery to: " + receiverName,
            "Quick Assign Courier",
            JOptionPane.QUESTION_MESSAGE,
            null,
            courierList.toArray(),
            courierList.get(0)
        );
        
        if (selectedCourier != null) {
            int courierId = courierMap.get(selectedCourier);
            
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                 PreparedStatement ps = conn.prepareStatement(
                     "UPDATE deliveries SET courier_id = ?, status = 'In Transit' WHERE id = ?")) {
                
                ps.setInt(1, courierId);
                ps.setInt(2, deliveryId);
                ps.executeUpdate();
                
                LoggerUtil.logAssignCourier(selectedCourier, deliveryId);
                
                showStyledMessage(
                    "Courier " + selectedCourier + " assigned successfully!\nStatus changed to 'In Transit'.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                
                loadPendingDeliveries(model);
                loadCourierData(courierTableModel);
                refreshDashboard();
                
            } catch (SQLException ex) {
                showStyledMessage("Error assigning courier: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void changeDeliveryStatus(JTable table, DefaultTableModel model) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            showStyledMessage("Please select a delivery to update.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String idStr = (String) model.getValueAt(selectedRow, 0);
        int deliveryId = Integer.parseInt(idStr.replace("#", ""));
        String currentStatus = (String) model.getValueAt(selectedRow, 3);
        String receiverName = (String) model.getValueAt(selectedRow, 1);
        
        String[] statuses = {"Pending", "In Transit", "Delivered", "Canceled"};
        String newStatus = (String) JOptionPane.showInputDialog(
            this,
            "Change status for delivery to: " + receiverName,
            "Change Delivery Status",
            JOptionPane.QUESTION_MESSAGE,
            null,
            statuses,
            currentStatus
        );
        
        if (newStatus != null && !newStatus.equals(currentStatus)) {
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                 PreparedStatement ps = conn.prepareStatement(
                     "UPDATE deliveries SET status = ?, delivery_date = " +
                     "(CASE WHEN ? = 'Delivered' THEN NOW() ELSE delivery_date END) WHERE id = ?")) {
                
                ps.setString(1, newStatus);
                ps.setString(2, newStatus);
                ps.setInt(3, deliveryId);
                ps.executeUpdate();
                
                LoggerUtil.logChangeStatus(deliveryId, currentStatus, newStatus);
                
                showStyledMessage(
                    "Status updated successfully from '" + currentStatus + "' to '" + newStatus + "'.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                
                loadPendingDeliveries(model);
                loadCourierData(courierTableModel);
                refreshDashboard();
                
            } catch (SQLException ex) {
                showStyledMessage("Error updating status: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void createPOSSection(String title, int x, int y, int width, int height) {
        JPanel section = createSectionPanel(title, x, y, width, height);
        
        double todayRevenue = getRevenueForPeriod("TODAY");
        double weekRevenue = getRevenueForPeriod("WEEK");
        double monthRevenue = getRevenueForPeriod("MONTH");
        double yearRevenue = getRevenueForPeriod("YEAR");
        
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en", "PH"));
        
        createRevenueCard(section, "Today", todayRevenue, currencyFormat, ACCENT_GREEN, 15, 50, 260);
        createRevenueCard(section, "This Week", weekRevenue, currencyFormat, ACCENT_BLUE, 290, 50, 260);
        createRevenueCard(section, "This Month", monthRevenue, currencyFormat, ACCENT_YELLOW, 565, 50, 260);
        createRevenueCard(section, "This Year", yearRevenue, currencyFormat, ACCENT_ORANGE, 840, 50, 260);
        
        JButton btnExportExcel = new JButton("📊 Export Courier Report");
        btnExportExcel.setBounds(width / 2 - 250, height - 50, 220, 40);
        btnExportExcel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnExportExcel.setForeground(Color.WHITE);
        btnExportExcel.setBackground(ACCENT_GREEN);
        btnExportExcel.setBorder(BorderFactory.createEmptyBorder());
        btnExportExcel.setFocusPainted(false);
        btnExportExcel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btnExportExcel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnExportExcel.setBackground(new Color(56, 155, 60));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnExportExcel.setBackground(ACCENT_GREEN);
            }
        });
        
        btnExportExcel.addActionListener(e -> exportCourierReportToExcel());
        section.add(btnExportExcel);
        
        JButton btnPrint = new JButton("🖨 Print Revenue");
        btnPrint.setBounds(width / 2 + 30, height - 50, 180, 40);
        btnPrint.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnPrint.setForeground(Color.WHITE);
        btnPrint.setBackground(LBC_RED);
        btnPrint.setBorder(BorderFactory.createEmptyBorder());
        btnPrint.setFocusPainted(false);
        btnPrint.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btnPrint.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnPrint.setBackground(LBC_DARK_RED);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnPrint.setBackground(LBC_RED);
            }
        });
        
        btnPrint.addActionListener(e -> printPOSReport(todayRevenue, weekRevenue, monthRevenue, yearRevenue));
        section.add(btnPrint);
    }

    private void exportCourierReportToExcel() {
        try {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Save Courier Report");
            fileChooser.setSelectedFile(new java.io.File("LBC_Courier_Report_" + 
                LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + ".xlsx"));
            
            int userSelection = fileChooser.showSaveDialog(this);
            if (userSelection != JFileChooser.APPROVE_OPTION) {
                return;
            }
            
            String filePath = fileChooser.getSelectedFile().getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".xlsx")) {
                filePath += ".xlsx";
            }
            
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("Courier Report");
            
            org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 14);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            
            org.apache.poi.ss.usermodel.Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 18);
            
            CellStyle titleStyle = workbook.createCellStyle();
            titleStyle.setFont(titleFont);
            titleStyle.setAlignment(HorizontalAlignment.CENTER);
            
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.RED.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.MEDIUM);
            headerStyle.setBorderTop(BorderStyle.MEDIUM);
            headerStyle.setBorderLeft(BorderStyle.MEDIUM);
            headerStyle.setBorderRight(BorderStyle.MEDIUM);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);
            dataStyle.setAlignment(HorizontalAlignment.CENTER);
            
            CellStyle currencyStyle = workbook.createCellStyle();
            currencyStyle.cloneStyleFrom(dataStyle);
            currencyStyle.setDataFormat(workbook.createDataFormat().getFormat("₱#,##0.00"));
            
            CellStyle dateStyle = workbook.createCellStyle();
            dateStyle.cloneStyleFrom(dataStyle);
            dateStyle.setDataFormat(workbook.createDataFormat().getFormat("mmmm dd, yyyy"));
            
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("LBC EXPRESS - COURIER PERFORMANCE REPORT");
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 4));
            
            Row dateRow = sheet.createRow(1);
            Cell dateCell = dateRow.createCell(0);
            dateCell.setCellValue("Report Generated: " + 
                LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy")));
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 4));
            
            sheet.createRow(2);
            
            Row headerRow = sheet.createRow(3);
            String[] headers = {"Courier Name", "Member Since", "Canceled by Receiver", "Total Delivered", "Total Amount Collected"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            int rowNum = 4;
            NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en", "PH"));
            
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(
                     "SELECT " +
                     "m.name AS courier_name, " +
                     "m.created_at AS member_since, " +
                     "COUNT(CASE WHEN d.status = 'Canceled' THEN 1 END) AS canceled_count, " +
                     "COUNT(CASE WHEN d.status = 'Delivered' THEN 1 END) AS delivered_count, " +
                     "COALESCE(SUM(CASE WHEN d.status = 'Delivered' THEN d.amount ELSE 0 END), 0) AS total_amount " +
                     "FROM members m " +
                     "LEFT JOIN deliveries d ON m.id = d.courier_id " +
                     "WHERE m.role != 'admin' OR m.role IS NULL " +
                     "GROUP BY m.id, m.name, m.created_at " +
                     "ORDER BY delivered_count DESC, m.name ASC")) {
                
                while (rs.next()) {
                    Row row = sheet.createRow(rowNum++);
                    
                    Cell nameCell = row.createCell(0);
                    nameCell.setCellValue(rs.getString("courier_name"));
                    nameCell.setCellStyle(dataStyle);
                    
                    Cell dateCell2 = row.createCell(1);
                    java.sql.Date memberSince = rs.getDate("member_since");
                    if (memberSince != null) {
                        dateCell2.setCellValue(memberSince);
                        dateCell2.setCellStyle(dateStyle);
                    } else {
                        dateCell2.setCellValue("N/A");
                        dateCell2.setCellStyle(dataStyle);
                    }
                    
                    Cell canceledCell = row.createCell(2);
                    canceledCell.setCellValue(rs.getInt("canceled_count"));
                    canceledCell.setCellStyle(dataStyle);
                    
                    Cell deliveredCell = row.createCell(3);
                    deliveredCell.setCellValue(rs.getInt("delivered_count"));
                    deliveredCell.setCellStyle(dataStyle);
                    
                    Cell amountCell = row.createCell(4);
                    amountCell.setCellValue(rs.getDouble("total_amount"));
                    amountCell.setCellStyle(currencyStyle);
                }
            }
            
            Row totalRow = sheet.createRow(rowNum + 1);
            Cell totalLabelCell = totalRow.createCell(0);
            totalLabelCell.setCellValue("GRAND TOTAL");
            CellStyle totalLabelStyle = workbook.createCellStyle();
            totalLabelStyle.cloneStyleFrom(headerStyle);
            totalLabelStyle.setAlignment(HorizontalAlignment.RIGHT);
            totalLabelCell.setCellStyle(totalLabelStyle);
            sheet.addMergedRegion(new CellRangeAddress(rowNum + 1, rowNum + 1, 0, 3));
            
            Cell grandTotalCell = totalRow.createCell(4);
            grandTotalCell.setCellFormula("SUM(E5:E" + rowNum + ")");
            CellStyle grandTotalStyle = workbook.createCellStyle();
            grandTotalStyle.cloneStyleFrom(currencyStyle);
            grandTotalStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
            grandTotalStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            grandTotalStyle.setBorderBottom(BorderStyle.MEDIUM);
            grandTotalStyle.setBorderTop(BorderStyle.MEDIUM);
            grandTotalStyle.setBorderLeft(BorderStyle.MEDIUM);
            grandTotalStyle.setBorderRight(BorderStyle.MEDIUM);
            grandTotalCell.setCellStyle(grandTotalStyle);
            
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
                sheet.setColumnWidth(i, sheet.getColumnWidth(i) + 1000);
            }
            
            try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
                workbook.write(fileOut);
            }
            workbook.close();
            
            showStyledMessage(
                "Courier report exported successfully!\n\nFile saved to:\n" + filePath,
                "Export Successful",
                JOptionPane.INFORMATION_MESSAGE);
            
            int openFile = JOptionPane.showConfirmDialog(
                this,
                "Would you like to open the file now?",
                "Open File",
                JOptionPane.YES_NO_OPTION);
            
            if (openFile == JOptionPane.YES_OPTION) {
                Desktop.getDesktop().open(new java.io.File(filePath));
            }
            
        } catch (Exception e) {
            showStyledMessage(
                "Error exporting courier report:\n" + e.getMessage(),
                "Export Error",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void createRevenueCard(JPanel parent, String period, double amount, NumberFormat format, Color accent, int x, int y, int width) {
        JPanel card = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(30, 30, 40));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                
                g2d.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 40));
                g2d.fillRoundRect(0, 0, getWidth(), 4, 10, 10);
            }
        };
        card.setBounds(x, y, width, 80);
        card.setOpaque(false);
        parent.add(card);
        
        JLabel lblPeriod = new JLabel(period);
        lblPeriod.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblPeriod.setForeground(new Color(180, 180, 180));
        lblPeriod.setBounds(15, 10, 230, 20);
        card.add(lblPeriod);
        
        JLabel lblAmount = new JLabel(format.format(amount));
        lblAmount.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblAmount.setForeground(accent);
        lblAmount.setBounds(15, 35, 230, 35);
        card.add(lblAmount);
    }

    private JPanel createSectionPanel(String title, int x, int y, int width, int height) {
        JPanel panel = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(CARD_BG);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            }
        };
        panel.setBounds(x, y, width, height);
        panel.setOpaque(false);
        add(panel);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setBounds(15, 10, 400, 30);
        panel.add(lblTitle);

        return panel;
    }

    private void styleLBCTable(JTable table) {
        table.setRowHeight(35);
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
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setPreferredSize(new Dimension(header.getWidth(), 40));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        centerRenderer.setBackground(CARD_BG);
        centerRenderer.setForeground(Color.WHITE);
        
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    private int getCount(String table) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + table)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        }
        return 0;
    }

    private int getDeliveredCount() {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM deliveries WHERE status='Delivered'")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        }
        return 0;
    }

    private int getCanceledCount() {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM deliveries WHERE status='Canceled'")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        }
        return 0;
    }

    private double getRevenueForPeriod(String period) {
        String query = switch (period) {
            case "TODAY" -> "SELECT COALESCE(SUM(amount), 0) FROM deliveries WHERE DATE(delivery_date) = CURDATE() AND status='Delivered'";
            case "WEEK" -> "SELECT COALESCE(SUM(amount), 0) FROM deliveries WHERE YEARWEEK(delivery_date, 1) = YEARWEEK(CURDATE(), 1) AND status='Delivered'";
            case "MONTH" -> "SELECT COALESCE(SUM(amount), 0) FROM deliveries WHERE MONTH(delivery_date) = MONTH(CURDATE()) AND YEAR(delivery_date) = YEAR(CURDATE()) AND status='Delivered'";
            case "YEAR" -> "SELECT COALESCE(SUM(amount), 0) FROM deliveries WHERE YEAR(delivery_date) = YEAR(CURDATE()) AND status='Delivered'";
            default -> "SELECT 0";
        };
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        }
        return 0.0;
    }

    private void printPOSReport(double today, double week, double month, double year) {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable(new Printable() {
            public int print(Graphics g, PageFormat pf, int page) throws PrinterException {
                if (page > 0) return NO_SUCH_PAGE;
                
                Graphics2D g2d = (Graphics2D) g;
                g2d.translate(pf.getImageableX(), pf.getImageableY());
                
                NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en", "PH"));
                
                g2d.setColor(Color.BLACK);
                g2d.setFont(new Font("Arial", Font.BOLD, 18));
                g2d.drawString("LBC EXPRESS", 50, 50);
                g2d.setFont(new Font("Arial", Font.PLAIN, 12));
                g2d.drawString("Point of Sale Report", 50, 70);
                g2d.drawString("Generated: " + LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy")), 50, 85);
                
                g2d.drawLine(50, 95, 500, 95);
                
                int y = 120;
                g2d.setFont(new Font("Arial", Font.BOLD, 14));
                g2d.drawString("Revenue Summary", 50, y);
                y += 25;
                
                g2d.setFont(new Font("Arial", Font.PLAIN, 12));
                g2d.drawString("Today:", 70, y);
                g2d.drawString(currencyFormat.format(today), 300, y);
                y += 20;
                
                g2d.drawString("This Week:", 70, y);
                g2d.drawString(currencyFormat.format(week), 300, y);
                y += 20;
                
                g2d.drawString("This Month:", 70, y);
                g2d.drawString(currencyFormat.format(month), 300, y);
                y += 20;
                
                g2d.drawString("This Year:", 70, y);
                g2d.drawString(currencyFormat.format(year), 300, y);
                y += 30;
                
                g2d.drawLine(50, y, 500, y);
                y += 20;
                
                g2d.setFont(new Font("Arial", Font.BOLD, 14));
                g2d.drawString("Total Revenue (Year):", 70, y);
                g2d.drawString(currencyFormat.format(year), 300, y);
                
                return PAGE_EXISTS;
            }
        });
        
        boolean doPrint = job.printDialog();
        if (doPrint) {
            try {
                job.print();
                showStyledMessage("Report printed successfully!", "Print Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (PrinterException ex) {
                showStyledMessage("Error printing report: " + ex.getMessage(), "Print Error", JOptionPane.ERROR_MESSAGE);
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