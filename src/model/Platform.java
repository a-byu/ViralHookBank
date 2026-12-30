/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author wajdie
 */

public enum Platform {
    TIKTOK("TikTok"),
    REELS("Reels"),
    SHORTS("Shorts");

    private final String label;

    Platform(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static Platform fromDb(String value) {
        for (Platform p : values()) {
            if (p.label.equalsIgnoreCase(value)) {
                return p;
            }
        }
        return TIKTOK;
    }
}