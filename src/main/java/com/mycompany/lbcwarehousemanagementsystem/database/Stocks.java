package com.mycompany.lbcwarehousemanagementsystem.database;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.awt.image.BufferedImage;
import java.net.URL;

public class Stocks extends JPanel {
    private JPanel gridPanel;
    private JScrollPane scrollPane;
    
    private static final String DB_URL = "jdbc:mysql://localhost:3306/WarehouseManagementSystem?useSSL=false";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";
    
    private static final Color LBC_RED = new Color(220, 20, 60);
    private static final Color LBC_DARK_RED = new Color(180, 10, 40);
    private static final Color BG_DARK = new Color(20, 20, 30);
    private static final Color CARD_BG = new Color(40, 40, 50);
    private static final Color ACCENT_YELLOW = new Color(255, 193, 7);
    private static final Color ACCENT_GREEN = new Color(76, 175, 80);

    public Stocks() {
        setLayout(new BorderLayout());
        setBackground(BG_DARK);

        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        gridPanel = new JPanel(new GridLayout(0, 4, 20, 20));
        gridPanel.setBackground(BG_DARK);
        gridPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        scrollPane = new JScrollPane(gridPanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBackground(BG_DARK);
        scrollPane.getViewport().setBackground(BG_DARK);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        
        add(scrollPane, BorderLayout.CENTER);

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

        JLabel lblTitle = new JLabel("🏪 PRODUCT STORE");
        lblTitle.setFont(new Font("Arial Black", Font.BOLD, 28));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBorder(BorderFactory.createEmptyBorder(20, 40, 10, 20));
        gradientHeader.add(lblTitle, BorderLayout.NORTH);

        JLabel lblSubtitle = new JLabel("Browse available products in the warehouse");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitle.setForeground(new Color(255, 255, 255, 200));
        lblSubtitle.setBorder(BorderFactory.createEmptyBorder(0, 40, 20, 20));
        gradientHeader.add(lblSubtitle, BorderLayout.CENTER);

        mainPanel.add(gradientHeader, BorderLayout.NORTH);

        return mainPanel;
    }

    public void loadProducts() {
        gridPanel.removeAll();
        
        String query = "SELECT p.id, p.item_name, p.price, p.image_path, " +
                       "IFNULL(r.name,'N/A') AS receiver_name, " +
                       "IFNULL(r.address,'N/A') AS receiver_address " +
                       "FROM products p " +
                       "LEFT JOIN deliveries d ON p.id = d.product_id " +
                       "LEFT JOIN receivers r ON d.receiver_id = r.id";
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                JPanel itemPanel = createProductCard(
                    rs.getInt("id"),
                    rs.getString("item_name"),
                    rs.getDouble("price"),
                    rs.getString("image_path"),
                    rs.getString("receiver_name"),
                    rs.getString("receiver_address")
                );
                gridPanel.add(itemPanel);
            }
            
        } catch (SQLException e) {
            showStyledMessage("Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        
        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private JPanel createProductCard(int id, String name, double price, String imgPath, String receiver, String address) {
        JPanel card = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(CARD_BG);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                
                g2d.setColor(new Color(LBC_RED.getRed(), LBC_RED.getGreen(), LBC_RED.getBlue(), 40));
                g2d.fillRoundRect(0, 0, getWidth(), 5, 15, 15);
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(250, 420));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel imageContainer = new JPanel(new BorderLayout());
        imageContainer.setBounds(15, 15, 220, 180);
        imageContainer.setOpaque(false);
        
        ImageIcon icon = null;
        if (imgPath != null && !imgPath.isEmpty()) {
            try {
                icon = new ImageIcon(new URL(imgPath));
                Image img = icon.getImage().getScaledInstance(220, 180, Image.SCALE_SMOOTH);
                icon = new ImageIcon(img);
            } catch (Exception e) {
                icon = createPlaceholderImage(220, 180);
            }
        } else {
            icon = createPlaceholderImage(220, 180);
        }
        
        JLabel imgLabel = new JLabel(icon);
        imgLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imgLabel.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 70), 1));
        imageContainer.add(imgLabel, BorderLayout.CENTER);
        card.add(imageContainer);

        JLabel lblName = new JLabel("<html><center><b>" + name + "</b></center></html>");
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblName.setForeground(Color.WHITE);
        lblName.setHorizontalAlignment(SwingConstants.CENTER);
        lblName.setBounds(15, 205, 220, 40);
        card.add(lblName);

        JLabel lblDeliveryLabel = new JLabel("Product delivery to:");
        lblDeliveryLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblDeliveryLabel.setForeground(new Color(150, 150, 150));
        lblDeliveryLabel.setHorizontalAlignment(SwingConstants.CENTER);
        lblDeliveryLabel.setBounds(15, 250, 220, 20);
        card.add(lblDeliveryLabel);

        JLabel lblReceiver = new JLabel(receiver);
        lblReceiver.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblReceiver.setForeground(ACCENT_GREEN);
        lblReceiver.setHorizontalAlignment(SwingConstants.CENTER);
        lblReceiver.setBounds(15, 270, 220, 25);
        card.add(lblReceiver);

        JLabel lblAddressLabel = new JLabel("Address of Delivery:");
        lblAddressLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblAddressLabel.setForeground(new Color(150, 150, 150));
        lblAddressLabel.setHorizontalAlignment(SwingConstants.CENTER);
        lblAddressLabel.setBounds(15, 300, 220, 20);
        card.add(lblAddressLabel);

        JLabel lblAddress = new JLabel("<html><center>" + address + "</center></html>");
        lblAddress.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblAddress.setForeground(new Color(200, 200, 200));
        lblAddress.setHorizontalAlignment(SwingConstants.CENTER);
        lblAddress.setBounds(15, 320, 220, 40);
        card.add(lblAddress);

        JLabel lblPrice = new JLabel("₱" + String.format("%.2f", price));
        lblPrice.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblPrice.setForeground(ACCENT_YELLOW);
        lblPrice.setHorizontalAlignment(SwingConstants.CENTER);
        lblPrice.setBounds(15, 370, 220, 35);
        card.add(lblPrice);

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                card.repaint();
            }
            
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                card.repaint();
            }
            
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                showProductDetails(id, name, price, receiver, address);
            }
        });

        return card;
    }

    private ImageIcon createPlaceholderImage(int width, int height) {
        BufferedImage placeholder = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = placeholder.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        g2d.setColor(new Color(60, 60, 70));
        g2d.fillRect(0, 0, width, height);
        
        g2d.setColor(new Color(100, 100, 110));
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 24));
        String text = "📦";
        FontMetrics fm = g2d.getFontMetrics();
        int x = (width - fm.stringWidth(text)) / 2;
        int y = ((height - fm.getHeight()) / 2) + fm.getAscent();
        g2d.drawString(text, x, y);
        
        g2d.dispose();
        return new ImageIcon(placeholder);
    }

    private void showProductDetails(int id, String name, double price, String receiver, String address) {
        String details = String.format(
            "Product ID: %d\n\n" +
            "Product Name: %s\n\n" +
            "Product delivery to: %s\n\n" +
            "Address of Delivery: %s\n\n" +
            "Price of product: ₱%.2f",
            id, name, receiver, address, price
        );
        
        showStyledMessage(details, "Product Details - " + name, JOptionPane.INFORMATION_MESSAGE);
    }

    private void showStyledMessage(String message, String title, int messageType) {
        UIManager.put("OptionPane.background", CARD_BG);
        UIManager.put("Panel.background", CARD_BG);
        UIManager.put("OptionPane.messageForeground", Color.WHITE);
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }
}