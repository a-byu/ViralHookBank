/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ui;

/**
 *
 * @author wajdie
 */

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.border.AbstractBorder;

public final class StudioTheme {
    // Opsi A — Creator Desk Dark
    public static final Color BG_APP        = new Color(0x14, 0x16, 0x1A);
    public static final Color BG_RAIL       = new Color(0x19, 0x1C, 0x22);
    public static final Color BG_SURFACE    = new Color(0x1D, 0x20, 0x26);
    public static final Color BG_ELEVATED   = new Color(0x26, 0x2A, 0x33);
    public static final Color BG_ACTIVE     = new Color(0x32, 0x38, 0x45);
    public static final Color BORDER_SUBTLE = new Color(0x2E, 0x34, 0x40);

    public static final Color TEXT_PRIMARY  = new Color(0xF2, 0xF4, 0xF7);
    public static final Color TEXT_MUTED    = new Color(0x9A, 0xA3, 0xB2);

    public static final Color ACCENT_SAVE   = new Color(0x5B, 0x8D, 0xEF);
    public static final Color ACCENT_AMBER  = new Color(0xE5, 0xB5, 0x57);
    public static final Color ACCENT_MINT   = new Color(0x2E, 0xA8, 0x6F);
    public static final Color ACCENT_DANGER = new Color(0xEF, 0x76, 0x76);
    public static final Color BORDER_DANGER = new Color(0xB8, 0x4A, 0x4A);
    public static final Color BG_MODE_TINT  = new Color(0x26, 0x22, 0x19);

    public static final Font FONT_TITLE     = new Font("SansSerif", Font.BOLD, 18);
    public static final Font FONT_SECTION   = new Font("SansSerif", Font.BOLD, 12);
    public static final Font FONT_BODY      = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_VOICE     = new Font("SansSerif", Font.PLAIN, 16);
    public static final Font FONT_SMALL     = new Font("SansSerif", Font.PLAIN, 11);

    private StudioTheme() {}

    public static JPanel cardPanel(Color bg, int radius) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new RoundedBorder(BORDER_SUBTLE, radius));
        return panel;
    }

    public static void stylePrimaryButton(JButton btn) {
        paintButton(btn, ACCENT_SAVE, BG_APP, ACCENT_SAVE);
    }
    
    public static void styleModeButton(JButton btn) {
        paintButton(btn, BG_MODE_TINT, ACCENT_AMBER, ACCENT_AMBER);
    }

    public static void styleSecondaryButton(JButton btn) {
        paintButton(btn, BG_ELEVATED, TEXT_PRIMARY, BORDER_SUBTLE);
    }

    public static void styleSuccessButton(JButton btn) {
        paintButton(btn, ACCENT_MINT, BG_APP, ACCENT_MINT);
    }

    public static void styleDangerButton(JButton btn) {
        paintButton(btn, BG_SURFACE, ACCENT_DANGER, BORDER_DANGER);
    }

    private static void paintButton(JButton btn, Color bg, Color fg, Color border) {
        btn.setFocusPainted(false);
        btn.setFont(FONT_SECTION);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setBorder(new RoundedBorder(border, 10));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static void applyDarkTreeOrList(JComponent comp) {
        comp.setBackground(BG_SURFACE);
        comp.setForeground(TEXT_PRIMARY);
        comp.setFont(FONT_BODY);
    }

    public static final class RoundedBorder extends AbstractBorder {
        private final Color color;
        private final int radius;

        public RoundedBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(6, 10, 6, 10);
        }
    }
}