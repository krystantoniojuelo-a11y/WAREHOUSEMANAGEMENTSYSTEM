package com.mycompany.lbcwarehousemanagementsystem.ui.login;

/**
 * AdminLock prevents multiple instances of the Management Dashboard
 * Only one admin can access the dashboard at a time
 */
public class AdminLock {
    private static boolean inUse = false;

    public static boolean isInUse() {
        return inUse;
    }

    public static void setInUse(boolean value) {
        inUse = value;
    }

    public static void release() {
        inUse = false;
    }
}