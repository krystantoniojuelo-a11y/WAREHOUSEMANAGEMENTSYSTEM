package com.mycompany.lbcwarehousemanagementsystem.ui.dashboard;

import com.mycompany.lbcwarehousemanagementsystem.ui.management.AddReceivers;
import com.mycompany.lbcwarehousemanagementsystem.ui.management.EditStocksPanel;
import com.mycompany.lbcwarehousemanagementsystem.ui.management.MemberManagement;
import com.mycompany.lbcwarehousemanagementsystem.ui.system.SettingsPanel;
import com.mycompany.lbcwarehousemanagementsystem.database.Stocks;
import com.mycompany.lbcwarehousemanagementsystem.ui.system.ViewLogs;
import com.mycompany.lbcwarehousemanagementsystem.main.LBC_Landingpage;
import com.mycompany.lbcwarehousemanagementsystem.ui.login.AdminLock;
import javax.swing.*;
import java.awt.*;

public class ManagementDashboard extends JPanel {
    
    private static final Color LBC_RED = new Color(220, 20, 60);
    private static final Color LBC_DARK_RED = new Color(180, 10, 40);
    private static final Color BG_DARK = new Color(20, 20, 30);
    private static final Color SIDEBAR_BG = new Color(30, 30, 40);
    
    private JPanel contentPanel;
    private JPanel sidebarPanel;
    private DashboardPanel dashboardPanel;
    
    public ManagementDashboard() {
        setLayout(new BorderLayout());
        setBackground(BG_DARK);
        
        sidebarPanel = createSidebar();
        add(sidebarPanel, BorderLayout.WEST);
        
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(BG_DARK);
        add(contentPanel, BorderLayout.CENTER);
        
        dashboardPanel = new DashboardPanel();
        showPanel(dashboardPanel);
    }
    
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 2, LBC_RED));
        
        JPanel logoPanel = new JPanel() {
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
        logoPanel.setPreferredSize(new Dimension(250, 120));
        logoPanel.setMaximumSize(new Dimension(250, 120));
        logoPanel.setLayout(new BorderLayout());
        
        JLabel lblLogo = new JLabel("WMS");
        lblLogo.setFont(new Font("Arial Black", Font.BOLD, 32));
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setHorizontalAlignment(SwingConstants.CENTER);
        logoPanel.add(lblLogo, BorderLayout.CENTER);
        
        JLabel lblSubtitle = new JLabel("Management");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitle.setForeground(new Color(255, 255, 255, 200));
        lblSubtitle.setHorizontalAlignment(SwingConstants.CENTER);
        lblSubtitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        logoPanel.add(lblSubtitle, BorderLayout.SOUTH);
        
        sidebar.add(logoPanel);
        sidebar.add(Box.createVerticalStrut(20));
        
        sidebar.add(createMenuButton("📊 Dashboard", () -> {
            dashboardPanel.refreshDashboard();
            showPanel(dashboardPanel);
        }));
        
        sidebar.add(createMenuButton("📦 Product Store", () -> {
            showPanel(new Stocks());
        }));
        
        sidebar.add(createMenuButton("📝 Manage Inventory", () -> {
            showPanel(new EditStocksPanel());
        }));
        
        sidebar.add(createMenuButton("👥 Manage Receivers", () -> {
            Window[] windows = Window.getWindows();
            for (Window w : windows) {
                if (w instanceof AddReceivers) {
                    w.dispose();
                }
            }
            new AddReceivers(dashboardPanel);
        }));
        
        sidebar.add(createMenuButton("👤 Manage Members", () -> {
            Window[] windows = Window.getWindows();
            for (Window w : windows) {
                if (w instanceof MemberManagement) {
                    w.dispose();
                }
            }
            new MemberManagement();
        }));
        
        sidebar.add(createMenuButton("📋 View Logs", () -> {
            showPanel(new ViewLogs());
        }));
        
        sidebar.add(createMenuButton("⚙️ Settings", () -> {
            showPanel(new SettingsPanel(this));
        }));
        
        sidebar.add(Box.createVerticalGlue());
        
        JButton btnLogout = createMenuButton("🚪 Logout", this::logout);
        btnLogout.setBackground(LBC_RED);
        sidebar.add(btnLogout);
        sidebar.add(Box.createVerticalStrut(20));
        
        return sidebar;
    }
    
    private JButton createMenuButton(String text, Runnable action) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(SIDEBAR_BG);
        button.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        button.setFocusPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(250, 50));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(50, 50, 60));
            }
            
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(SIDEBAR_BG);
            }
        });
        
        button.addActionListener(e -> action.run());
        
        return button;
    }
    
    private void showPanel(JPanel panel) {
        contentPanel.removeAll();
        contentPanel.add(panel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            AdminLock.release();
            
            Window window = SwingUtilities.getWindowAncestor(this);
            if (window != null) {
                window.dispose();
            }
            
            JFrame landingFrame = new JFrame("LBC Express");
            landingFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            landingFrame.setSize(1000, 700);
            landingFrame.setLocationRelativeTo(null);
            landingFrame.setContentPane(new LBC_Landingpage());
            landingFrame.setVisible(true);
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Warehouse Management System");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1400, 900);
            frame.setLocationRelativeTo(null);
            frame.setContentPane(new ManagementDashboard());
            frame.setVisible(true);
        });
    }
}