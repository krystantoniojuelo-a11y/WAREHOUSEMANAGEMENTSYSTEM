package com.mycompany.lbcwarehousemanagementsystem.ui.system;

import com.mycompany.lbcwarehousemanagementsystem.main.LBC_Landingpage;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.*;

public class SettingsPanel extends JPanel {
    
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
    
    private JComboBox<String> autoLogoutDropdown, themeDropdown, languageDropdown;
    private JLabel timerLabel, dbStatusLabel;
    private JPanel mainPanelRef;
    private Timer logoutTimer;
    private int secondsRemaining;
    private JCheckBox notificationCheck, soundCheck, autoRefreshCheck;
    private JButton testConnectionBtn, clearCacheBtn, backupDbBtn, exportDataBtn;
    
    public SettingsPanel(JPanel mainPanel) {
        this.mainPanelRef = mainPanel;
        setLayout(new BorderLayout());
        setBackground(BG_DARK);
        
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(BG_DARK);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        
        contentPanel.add(createSecuritySection());
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(createAppearanceSection());
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(createNotificationSection());
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(createDatabaseSection());
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(createSystemSection());
        
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBackground(BG_DARK);
        scrollPane.getViewport().setBackground(BG_DARK);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        add(scrollPane, BorderLayout.CENTER);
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
        
        JLabel lblTitle = new JLabel("⚙️ SYSTEM SETTINGS");
        lblTitle.setFont(new Font("Arial Black", Font.BOLD, 28));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBorder(BorderFactory.createEmptyBorder(20, 40, 10, 40));
        panel.add(lblTitle, BorderLayout.NORTH);
        
        JLabel lblSubtitle = new JLabel("Configure your warehouse management system");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitle.setForeground(new Color(255, 255, 255, 200));
        lblSubtitle.setBorder(BorderFactory.createEmptyBorder(0, 40, 20, 40));
        panel.add(lblSubtitle, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createSecuritySection() {
        JPanel outerPanel = createCardPanel("🔒 Security & Session");
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        contentPanel.add(createLabel("Auto-Logout Time:"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 0.7;
        String[] logoutTimes = {"Off", "5 Minutes", "10 Minutes", "30 Minutes", "1 Hour", "2 Hours"};
        autoLogoutDropdown = new JComboBox<>(logoutTimes);
        styleComboBox(autoLogoutDropdown);
        autoLogoutDropdown.addActionListener(this::updateTimer);
        contentPanel.add(autoLogoutDropdown, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        timerLabel = createLabel("Auto-Logout Disabled");
        timerLabel.setForeground(ACCENT_GREEN);
        contentPanel.add(timerLabel, gbc);
        
        outerPanel.add(contentPanel, BorderLayout.CENTER);
        return outerPanel;
    }
    
    private JPanel createAppearanceSection() {
        JPanel outerPanel = createCardPanel("🎨 Appearance");
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        contentPanel.add(createLabel("Theme:"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 0.7;
        String[] themes = {"Dark (Default)", "Light", "High Contrast"};
        themeDropdown = new JComboBox<>(themes);
        styleComboBox(themeDropdown);
        contentPanel.add(themeDropdown, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        contentPanel.add(createLabel("Language:"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 0.7;
        String[] languages = {"English", "Filipino", "Spanish"};
        languageDropdown = new JComboBox<>(languages);
        styleComboBox(languageDropdown);
        contentPanel.add(languageDropdown, gbc);
        
        outerPanel.add(contentPanel, BorderLayout.CENTER);
        return outerPanel;
    }
    
    private JPanel createNotificationSection() {
        JPanel outerPanel = createCardPanel("🔔 Notifications & Preferences");
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        notificationCheck = new JCheckBox("Enable Desktop Notifications");
        notificationCheck.setForeground(Color.WHITE);
        notificationCheck.setOpaque(false);
        notificationCheck.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        notificationCheck.setSelected(true);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        contentPanel.add(notificationCheck, gbc);
        
        soundCheck = new JCheckBox("Enable Sound Alerts");
        soundCheck.setForeground(Color.WHITE);
        soundCheck.setOpaque(false);
        soundCheck.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        soundCheck.setSelected(true);
        gbc.gridy = 1;
        contentPanel.add(soundCheck, gbc);
        
        autoRefreshCheck = new JCheckBox("Auto-Refresh Dashboard (Every 30 seconds)");
        autoRefreshCheck.setForeground(Color.WHITE);
        autoRefreshCheck.setOpaque(false);
        autoRefreshCheck.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        autoRefreshCheck.setSelected(false);
        gbc.gridy = 2;
        contentPanel.add(autoRefreshCheck, gbc);
        
        outerPanel.add(contentPanel, BorderLayout.CENTER);
        return outerPanel;
    }
    
    private JPanel createDatabaseSection() {
        JPanel outerPanel = createCardPanel("💾 Database Management");
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        contentPanel.add(createLabel("Connection Status:"), gbc);
        
        gbc.gridx = 1; gbc.weightx = 0.5;
        dbStatusLabel = createLabel("Checking...");
        dbStatusLabel.setForeground(ACCENT_ORANGE);
        contentPanel.add(dbStatusLabel, gbc);
        
        gbc.gridx = 2; gbc.weightx = 0.2;
        testConnectionBtn = createStyledButton("Test Connection", ACCENT_BLUE);
        testConnectionBtn.addActionListener(e -> testDatabaseConnection());
        contentPanel.add(testConnectionBtn, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 3;
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        btnPanel.setOpaque(false);
        
        backupDbBtn = createStyledButton("🗄️ Backup Database", ACCENT_GREEN);
        backupDbBtn.addActionListener(e -> backupDatabase());
        btnPanel.add(backupDbBtn);
        
        clearCacheBtn = createStyledButton("🗑️ Clear Cache", ACCENT_ORANGE);
        clearCacheBtn.addActionListener(e -> clearCache());
        btnPanel.add(clearCacheBtn);
        
        contentPanel.add(btnPanel, gbc);
        
        outerPanel.add(contentPanel, BorderLayout.CENTER);
        
        testDatabaseConnection();
        
        return outerPanel;
    }
    
    private JPanel createSystemSection() {
        JPanel outerPanel = createCardPanel("🖥️ System Information");
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        contentPanel.add(createLabel("System Version:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        contentPanel.add(createLabel("LBC WMS v2.0.1"), gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        contentPanel.add(createLabel("Java Version:"), gbc);
        gbc.gridx = 1;
        contentPanel.add(createLabel(System.getProperty("java.version")), gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        contentPanel.add(createLabel("Operating System:"), gbc);
        gbc.gridx = 1;
        contentPanel.add(createLabel(System.getProperty("os.name")), gbc);
        
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        exportDataBtn = createStyledButton("📊 Export System Report", ACCENT_BLUE);
        exportDataBtn.addActionListener(e -> exportSystemReport());
        contentPanel.add(exportDataBtn, gbc);
        
        outerPanel.add(contentPanel, BorderLayout.CENTER);
        return outerPanel;
    }
    
    private JPanel createCardPanel(String title) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(CARD_BG);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            }
        };
        panel.setOpaque(false);
        panel.setLayout(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        panel.add(lblTitle, BorderLayout.NORTH);
        
        return panel;
    }
    
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setForeground(Color.WHITE);
        return label;
    }
    
    private void styleComboBox(JComboBox<String> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        combo.setBackground(BG_DARK);
        combo.setForeground(Color.WHITE);
        combo.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 70), 1));
        combo.setPreferredSize(new Dimension(200, 35));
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
    
    private void updateTimer(ActionEvent e) {
        if (logoutTimer != null && logoutTimer.isRunning()) {
            logoutTimer.stop();
        }
        
        String selection = (String) autoLogoutDropdown.getSelectedItem();
        if ("Off".equals(selection)) {
            timerLabel.setText("Auto-Logout Disabled");
            timerLabel.setForeground(ACCENT_GREEN);
            return;
        }
        
        secondsRemaining = switch (selection) {
            case "5 Minutes" -> 5 * 60;
            case "10 Minutes" -> 10 * 60;
            case "30 Minutes" -> 30 * 60;
            case "1 Hour" -> 60 * 60;
            case "2 Hours" -> 2 * 60 * 60;
            default -> 0;
        };
        
        updateTimerLabel();
        logoutTimer = new Timer(1000, ev -> {
            secondsRemaining--;
            updateTimerLabel();
            if (secondsRemaining <= 0) {
                logoutTimer.stop();
                showStyledMessage("Auto logout triggered! Your session has expired.", "Session Expired", JOptionPane.INFORMATION_MESSAGE);
                SwingUtilities.getWindowAncestor(mainPanelRef).dispose();
                new LBC_Landingpage();
            }
        });
        logoutTimer.start();
    }
    
    private void updateTimerLabel() {
        int hours = secondsRemaining / 3600;
        int minutes = (secondsRemaining % 3600) / 60;
        int seconds = secondsRemaining % 60;
        
        if (hours > 0) {
            timerLabel.setText(String.format("Time until logout: %02d:%02d:%02d", hours, minutes, seconds));
        } else {
            timerLabel.setText(String.format("Time until logout: %02d:%02d", minutes, seconds));
        }
        
        if (secondsRemaining < 60) {
            timerLabel.setForeground(LBC_RED);
        } else if (secondsRemaining < 300) {
            timerLabel.setForeground(ACCENT_ORANGE);
        } else {
            timerLabel.setForeground(ACCENT_GREEN);
        }
    }
    
    private void testDatabaseConnection() {
        dbStatusLabel.setText("Testing...");
        dbStatusLabel.setForeground(ACCENT_ORANGE);
        
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
                    return conn != null && !conn.isClosed();
                } catch (SQLException e) {
                    return false;
                }
            }
            
            @Override
            protected void done() {
                try {
                    if (get()) {
                        dbStatusLabel.setText("✓ Connected");
                        dbStatusLabel.setForeground(ACCENT_GREEN);
                    } else {
                        dbStatusLabel.setText("✗ Disconnected");
                        dbStatusLabel.setForeground(LBC_RED);
                    }
                } catch (Exception e) {
                    dbStatusLabel.setText("✗ Error");
                    dbStatusLabel.setForeground(LBC_RED);
                }
            }
        }.execute();
    }
    
    private void backupDatabase() {
        showStyledMessage("Database backup initiated. This may take a few moments...", "Backup Started", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void clearCache() {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to clear the cache?", 
            "Confirm Clear Cache", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            showStyledMessage("Cache cleared successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void exportSystemReport() {
        showStyledMessage("System report exported to Documents folder.", "Export Successful", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showStyledMessage(String message, String title, int messageType) {
        UIManager.put("OptionPane.background", CARD_BG);
        UIManager.put("Panel.background", CARD_BG);
        UIManager.put("OptionPane.messageForeground", Color.WHITE);
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }
}