package com.mycompany.lbcwarehousemanagementsystem.utils;

import com.mycompany.lbcwarehousemanagementsystem.database.MySqlConnect;
import java.sql.*;

public class LoggerUtil {
    
    public static void addLog(String action, String details) {
        String query = "INSERT INTO logs (action, details, timestamp) VALUES (?, ?, NOW())";
        try (Connection conn = MySqlConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, action);
            ps.setString(2, details);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error logging action: " + e.getMessage());
        }
    }
    
    public static void logAddMember(String memberName) {
        addLog("Add Member", "Added member: " + memberName);
    }
    
    public static void logDeleteMember(String memberName) {
        addLog("Delete Member", "Deleted member: " + memberName);
    }
    
    public static void logUpdateMember(String memberName) {
        addLog("Update Member", "Updated member: " + memberName);
    }
    
    public static void logAddReceiver(String receiverName) {
        addLog("Add Receiver", "Added receiver: " + receiverName);
    }
    
    public static void logDeleteReceiver(String receiverName) {
        addLog("Delete Receiver", "Deleted receiver: " + receiverName);
    }
    
    public static void logUpdateReceiver(String receiverName) {
        addLog("Update Receiver", "Updated receiver: " + receiverName);
    }
    
    public static void logAssignCourier(String courierName, int deliveryId) {
        addLog("Assign Courier", "Assigned " + courierName + " to delivery #" + deliveryId);
    }
    
    public static void logChangeStatus(int deliveryId, String oldStatus, String newStatus) {
        addLog("Change Delivery Status", "Changed delivery #" + deliveryId + " from " + oldStatus + " to " + newStatus);
    }
    
    public static void logCancelDelivery(int deliveryId, String receiverName) {
        addLog("Cancel Delivery", "Canceled delivery #" + deliveryId + " for receiver: " + receiverName);
    }
}