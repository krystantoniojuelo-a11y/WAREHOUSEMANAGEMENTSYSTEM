package com.mycompany.lbcwarehousemanagementsystem.ui.system;

import java.awt.*;

public class AppSettings {

    public static boolean enableNotifications = true;
    public static boolean enableSoundAlerts = true;
    public static boolean autoRefreshTables = true;
    public static boolean showConfirmDialogs = true;
    public static boolean darkMode = false;
    public static String autoLogoutTimer = "Off";

    public static final Color themeBgLight = Color.WHITE;
    public static final Color themeTextLight = Color.BLACK;
    public static final Color themeBgDark = new Color(30, 41, 59);
    public static final Color themeTextDark = Color.WHITE;

    public static Color currentBg = themeBgLight;
    public static Color currentText = themeTextLight;
}
