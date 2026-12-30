/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ui;

/**
 *
 * @author wajdie
 */

import dao.IdeKontenDAO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import model.IdeKonten;
import model.StatusProduksi;

public class ShootNowDialog extends JDialog {
    private final IdeKontenDAO dao;
    private final Consumer<String> onMutated;

    private final JLabel lblMeta = new JLabel();
    private final JTextArea txtVoice = new JTextArea();
    private final JLabel lblScene = new JLabel();
    private final JLabel lblFeedback = new JLabel(" ");
    private final JButton btnShooting = new JButton("Mulai Syuting");
    private final JButton btnDone = new JButton("Selesai");
    private final IdeKonten current;

    public ShootNowDialog(Frame owner, IdeKonten initial, IdeKontenDAO dao, Consumer<String> onMutated) {
        super(owner, "Mode Syuting", true);
        this.dao = dao;
        this.onMutated = onMutated;
        this.current = initial;

        setSize(700, 400);
        setLocationRelativeTo(owner);
        getContentPane().setBackground(StudioTheme.BG_APP);
        setLayout(new BorderLayout(14, 14));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setBorder(BorderFactory.createEmptyBorder(18, 22, 0, 22));
        lblMeta.setFont(StudioTheme.FONT_SECTION);
        lblMeta.setForeground(StudioTheme.ACCENT_AMBER);
        top.add(lblMeta, BorderLayout.WEST);
        add(top, BorderLayout.NORTH);

        JPanel center = StudioTheme.cardPanel(StudioTheme.BG_SURFACE, 16);
        center.setLayout(new BorderLayout(10, 10));
        center.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        txtVoice.setEditable(false);
        txtVoice.setLineWrap(true);
        txtVoice.setWrapStyleWord(true);
        txtVoice.setOpaque(false);
        txtVoice.setFont(new Font("SansSerif", Font.BOLD, 22));
        txtVoice.setForeground(StudioTheme.TEXT_PRIMARY);
        txtVoice.setBorder(null);

        JScrollPane scroll = new JScrollPane(txtVoice);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);

        lblScene.setFont(StudioTheme.FONT_BODY);
        lblScene.setForeground(StudioTheme.TEXT_MUTED);

        center.add(scroll, BorderLayout.CENTER);
        center.add(lblScene, BorderLayout.SOUTH);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(BorderFactory.createEmptyBorder(0, 22, 0, 22));
        wrap.add(center, BorderLayout.CENTER);
        add(wrap, BorderLayout.CENTER);

        JButton btnCopy = new JButton("Salin Hook");
        JButton btnClose = new JButton("Tutup");

        StudioTheme.styleSecondaryButton(btnCopy);
        StudioTheme.styleModeButton(btnShooting);
        StudioTheme.styleSuccessButton(btnDone);
        StudioTheme.styleSecondaryButton(btnClose);

        btnCopy.addActionListener(e -> copyVoice());
        btnShooting.addActionListener(e -> updateStatus(StatusProduksi.SYUTING, false, "Dipindah ke Syuting"));
        btnDone.addActionListener(e -> updateStatus(StatusProduksi.TAYANG, true, "Ditandai Tayang"));
        btnClose.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(btnCopy);
        buttons.add(btnShooting);
        buttons.add(btnDone);
        buttons.add(btnClose);

        lblFeedback.setFont(StudioTheme.FONT_SMALL);
        lblFeedback.setForeground(StudioTheme.TEXT_MUTED);

        JPanel bottom = new JPanel(new BorderLayout(12, 0));
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(4, 22, 18, 22));
        bottom.add(lblFeedback, BorderLayout.WEST);
        bottom.add(buttons, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        render();
    }

    private void render() {
        if (current == null) {
            lblMeta.setText("BELUM ADA IDE DIPILIH");
            lblMeta.setForeground(StudioTheme.TEXT_MUTED);
            txtVoice.setText("Pilih satu ide di meja kerja dulu sebelum masuk Mode Syuting.");
            lblScene.setText("");
            btnShooting.setEnabled(false);
            btnDone.setEnabled(false);
            return;
        }

        boolean sedangSyuting = current.getStatusProduksi() == StatusProduksi.SYUTING;
        boolean sudahTayang = current.getStatusProduksi() == StatusProduksi.TAYANG;

        String jadwal = current.getJadwalPosting() != null ? "  •  " + current.getJadwalPosting() : "";
        String prefix = sedangSyuting ? "● SEDANG SYUTING  •  " : sudahTayang ? "✓ TAYANG  •  " : "";

        lblMeta.setText(prefix
                + current.getPlatform().getLabel().toUpperCase()
                + "  •  " + current.getStatusProduksi().getLabel().toUpperCase()
                + jadwal
                + "  •  " + current.getJudul());
        lblMeta.setForeground(
                sudahTayang ? StudioTheme.ACCENT_MINT
                        : sedangSyuting ? StudioTheme.ACCENT_AMBER
                        : StudioTheme.TEXT_MUTED
        );

        txtVoice.setText("\"" + current.getHook() + "\"");
        String note = current.getCatatan();
        lblScene.setText((note == null || note.isBlank()) ? "Visual: belum dicatat" : "Visual: " + note);

        btnShooting.setEnabled(!sedangSyuting && !sudahTayang);
        btnShooting.setText(sedangSyuting ? "Sedang Syuting" : "Mulai Syuting");
        btnDone.setEnabled(!sudahTayang);
        btnDone.setText(sudahTayang ? "Sudah Tayang" : "Selesai");
    }

    private void copyVoice() {
        if (current == null) return;
        Toolkit.getDefaultToolkit().getSystemClipboard()
                .setContents(new StringSelection(current.getHook()), null);
        lblFeedback.setForeground(StudioTheme.TEXT_MUTED);
        lblFeedback.setText("Hook disalin");
        if (onMutated != null) {
            onMutated.accept("Hook disalin ke clipboard");
        }
    }

    private void updateStatus(StatusProduksi next, boolean isiTanggalHariIni, String labelAksi) {
        if (current == null || current.getId() <= 0) {
            JOptionPane.showMessageDialog(this, "Simpan ide terlebih dahulu sebelum mengubah tahap.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            current.setStatusProduksi(next);
            if (isiTanggalHariIni && current.getJadwalPosting() == null) {
                current.setJadwalPosting(LocalDate.now());
            }
            dao.ubah(current);
            render();
            lblFeedback.setForeground(next == StatusProduksi.TAYANG ? StudioTheme.ACCENT_MINT : StudioTheme.ACCENT_AMBER);
            lblFeedback.setText("Tersimpan: " + next.getLabel());
            if (onMutated != null) {
                onMutated.accept(labelAksi + ": " + current.getJudul());
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }
}