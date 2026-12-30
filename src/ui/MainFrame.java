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
import dao.IdeKontenDAO.JadwalBucket;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.IdeKonten;
import model.Platform;
import model.StatusProduksi;

public class MainFrame extends JFrame {
    private final IdeKontenDAO dao = new IdeKontenDAO();
    private List<IdeKonten> dataSaatIni = new ArrayList<>();
    private IdeKonten ideAktif = null;

    private final JTextField txtCari = new JTextField(14);
    private final JComboBox<Object> cmbFilterPlatform = new JComboBox<>();
    private final JComboBox<String> cmbFilterJadwal = new JComboBox<>(new String[]{
        "Semua Jadwal", "Belum Dijadwalkan", "7 Hari Lagi", "Sudah Tayang"
    });
    private final JCheckBox chkFilterAndalan = new JCheckBox("Andalan ★");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Judul", "Platform", "Tahap", "Jadwal", "Fav"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(tableModel);

    private final JLabel lblModeEditor = new JLabel("IDE BARU");
    private final JTextArea txtHook = new JTextArea(4, 24);
    private final JTextArea txtVisual = new JTextArea(2, 24);
    private final JTextField txtJudul = new JTextField();
    private final JComboBox<Platform> cmbPlatform = new JComboBox<>(Platform.values());
    private final JComboBox<StatusProduksi> cmbStatus = new JComboBox<>(StatusProduksi.values());
    private final JComboBox<String> cmbTipeHook = new JComboBox<>(new String[]{
        "Curiosity Gap", "Contrarian", "Mistake", "POV", "Result First", "Story"
    });
    private final JTextField txtJadwal = new JTextField();
    private final JCheckBox chkAndalan = new JCheckBox("Simpan di Hook Andalan");

    private final JLabel lblStatusBar = new JLabel("Siap");

    public MainFrame() {
        setTitle("ViralHookBank");
        setSize(1220, 700);
        setMinimumSize(new Dimension(980, 580));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        getContentPane().setBackground(StudioTheme.BG_APP);
        setLayout(new BorderLayout(0, 0));

        JSplitPane split = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                buildZonaKiri(),
                buildZonaKanan()
        );
        split.setDividerLocation(640);
        split.setDividerSize(1);
        split.setBorder(BorderFactory.createEmptyBorder());
        split.setBackground(StudioTheme.BG_APP);
        split.putClientProperty("JSplitPane.supportsOneTouchButtons", false);
        split.setUI(new javax.swing.plaf.basic.BasicSplitPaneUI() {
            @Override
            public javax.swing.plaf.basic.BasicSplitPaneDivider createDefaultDivider() {
                return new javax.swing.plaf.basic.BasicSplitPaneDivider(this) {
                    @Override
                    public void paint(java.awt.Graphics g) {
                        g.setColor(StudioTheme.BORDER_SUBTLE);
                        g.fillRect(0, 0, getWidth(), getHeight());
                    }
                };
            }
        });

        add(split, BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        muatData();
        modeTambahBaru();
    }

    private JPanel buildZonaKiri() {
        JPanel kiri = new JPanel(new BorderLayout(0, 10));
        kiri.setBackground(StudioTheme.BG_APP);
        kiri.setBorder(BorderFactory.createEmptyBorder(14, 14, 10, 8));

        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setOpaque(false);

        JLabel title = new JLabel("VIRAL HOOK BANK");
        title.setFont(StudioTheme.FONT_TITLE);
        title.setForeground(StudioTheme.ACCENT_AMBER);

        JButton btnBaru = new JButton("+ Ide Baru");
        JButton btnShoot = new JButton("Mode Syuting");
        StudioTheme.styleSecondaryButton(btnBaru);
        StudioTheme.stylePrimaryButton(btnShoot);
        btnBaru.addActionListener(e -> modeTambahBaru());
        btnShoot.addActionListener(e -> bukaModeSyuting());

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnGroup.setOpaque(false);
        btnGroup.add(btnBaru);
        btnGroup.add(btnShoot);

        header.add(title, BorderLayout.WEST);
        header.add(btnGroup, BorderLayout.EAST);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filterBar.setOpaque(false);

        styleTextField(txtCari);
        txtCari.setToolTipText("Cari judul, hook, atau visual lalu tekan Enter...");
        txtCari.addActionListener(e -> muatData());

        cmbFilterPlatform.addItem("Semua Platform");
        for (Platform p : Platform.values()) cmbFilterPlatform.addItem(p);
        cmbFilterPlatform.addActionListener(e -> muatData());

        cmbFilterJadwal.addActionListener(e -> muatData());

        chkFilterAndalan.setOpaque(false);
        chkFilterAndalan.setForeground(StudioTheme.TEXT_PRIMARY);
        chkFilterAndalan.setFont(StudioTheme.FONT_BODY);
        chkFilterAndalan.addActionListener(e -> muatData());

        filterBar.add(txtCari);
        filterBar.add(cmbFilterPlatform);
        filterBar.add(cmbFilterJadwal);
        filterBar.add(chkFilterAndalan);

        JPanel topWrap = new JPanel();
        topWrap.setOpaque(false);
        topWrap.setLayout(new BoxLayout(topWrap, BoxLayout.Y_AXIS));
        topWrap.add(header);
        topWrap.add(Box.createVerticalStrut(8));
        topWrap.add(filterBar);

        kiri.add(topWrap, BorderLayout.NORTH);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowHeight(28);
        tabel.setBackground(StudioTheme.BG_SURFACE);
        tabel.setForeground(StudioTheme.TEXT_PRIMARY);
        tabel.setSelectionBackground(StudioTheme.BG_ACTIVE);
        tabel.setSelectionForeground(StudioTheme.ACCENT_AMBER);
        tabel.setGridColor(StudioTheme.BORDER_SUBTLE);
        tabel.setFont(StudioTheme.FONT_BODY);
        tabel.getTableHeader().setBackground(StudioTheme.BG_ELEVATED);
        tabel.getTableHeader().setForeground(StudioTheme.TEXT_PRIMARY);
        tabel.getTableHeader().setFont(StudioTheme.FONT_SECTION);

        tabel.getColumnModel().getColumn(0).setPreferredWidth(250);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(75);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(95);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(95);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(40);

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tabel.getSelectedRow();
                if (row >= 0 && row < dataSaatIni.size()) {
                    tampilkanDiEditor(dataSaatIni.get(row));
                }
            }
        });

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createLineBorder(StudioTheme.BORDER_SUBTLE, 1));
        scroll.getViewport().setBackground(StudioTheme.BG_SURFACE);
        scroll.setMinimumSize(new Dimension(200, 180));
        kiri.add(scroll, BorderLayout.CENTER);

        return kiri;
    }

    private JPanel buildZonaKanan() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(StudioTheme.BG_APP);
        outer.setBorder(BorderFactory.createEmptyBorder(14, 8, 10, 14));

        JPanel card = StudioTheme.cardPanel(StudioTheme.BG_SURFACE, 14);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        lblModeEditor.setFont(StudioTheme.FONT_SECTION);
        lblModeEditor.setForeground(StudioTheme.ACCENT_AMBER);
        card.add(lblModeEditor, BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        styleTextArea(txtHook, StudioTheme.FONT_VOICE);
        styleTextArea(txtVisual, StudioTheme.FONT_BODY);
        styleTextField(txtJudul);
        styleTextField(txtJadwal);
        txtJadwal.setToolTipText("YYYY-MM-DD (kosongkan jika belum dijadwalkan)");
        cmbTipeHook.setEditable(true);

        form.add(labeledArea("Hook 3 Detik Pertama", txtHook));
        form.add(Box.createVerticalStrut(10));
        form.add(labeledArea("Catatan Shot / Visual", txtVisual));
        form.add(Box.createVerticalStrut(10));
        form.add(labeled("Judul Singkat / Topik", txtJudul));
        form.add(Box.createVerticalStrut(10));

        JPanel grid = new JPanel(new GridLayout(2, 2, 10, 8));
        grid.setOpaque(false);
        grid.add(labeled("Platform", cmbPlatform));
        grid.add(labeled("Tahap", cmbStatus));
        grid.add(labeled("Tipe Hook", cmbTipeHook));
        grid.add(labeled("Tanggal Upload (YYYY-MM-DD)", txtJadwal));
        form.add(grid);
        form.add(Box.createVerticalStrut(8));

        chkAndalan.setOpaque(false);
        chkAndalan.setForeground(StudioTheme.TEXT_PRIMARY);
        chkAndalan.setFont(StudioTheme.FONT_BODY);
        form.add(chkAndalan);

        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setBorder(null);
        formScroll.getViewport().setBackground(StudioTheme.BG_SURFACE);
        card.add(formScroll, BorderLayout.CENTER);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        aksi.setOpaque(false);

        JButton btnSimpan = new JButton("Simpan");
        JButton btnTayang = new JButton("Sudah Tayang");
        JButton btnVarian = new JButton("Duplikat");
        JButton btnCopy = new JButton("Salin");
        JButton btnHapus = new JButton("Hapus");

        StudioTheme.stylePrimaryButton(btnSimpan);
        StudioTheme.styleSuccessButton(btnTayang);
        StudioTheme.styleSecondaryButton(btnVarian);
        StudioTheme.styleSecondaryButton(btnCopy);
        StudioTheme.styleDangerButton(btnHapus);

        btnSimpan.addActionListener(e -> simpanEditor());
        btnTayang.addActionListener(e -> tandaiTayang());
        btnVarian.addActionListener(e -> buatVarian());
        btnCopy.addActionListener(e -> salinHook());
        btnHapus.addActionListener(e -> hapusIde());

        aksi.add(btnSimpan);
        aksi.add(btnTayang);
        aksi.add(btnVarian);
        aksi.add(btnCopy);
        aksi.add(btnHapus);

        card.add(aksi, BorderLayout.SOUTH);
        outer.add(card, BorderLayout.CENTER);
        return outer;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(StudioTheme.BG_RAIL);
        bar.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
        lblStatusBar.setFont(StudioTheme.FONT_SMALL);
        lblStatusBar.setForeground(StudioTheme.TEXT_MUTED);
        bar.add(lblStatusBar, BorderLayout.WEST);
        return bar;
    }

    private JPanel labeledArea(String text, JTextArea area) {
        JScrollPane sp = new JScrollPane(area);
        sp.setBorder(BorderFactory.createLineBorder(StudioTheme.BORDER_SUBTLE, 1));
        sp.getViewport().setBackground(StudioTheme.BG_ELEVATED);
        return labeled(text, sp);
    }

    private JPanel labeled(String text, Component comp) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(text);
        l.setFont(StudioTheme.FONT_SMALL);
        l.setForeground(StudioTheme.TEXT_MUTED);
        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private void styleTextField(JTextField tf) {
        tf.setBackground(StudioTheme.BG_ELEVATED);
        tf.setForeground(StudioTheme.TEXT_PRIMARY);
        tf.setCaretColor(StudioTheme.ACCENT_SAVE);
        tf.setFont(StudioTheme.FONT_BODY);
        tf.setBorder(new StudioTheme.RoundedBorder(StudioTheme.BORDER_SUBTLE, 6));
    }

    private void styleTextArea(JTextArea ta, Font font) {
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setBackground(StudioTheme.BG_ELEVATED);
        ta.setForeground(StudioTheme.TEXT_PRIMARY);
        ta.setCaretColor(StudioTheme.ACCENT_SAVE);
        ta.setFont(font);
        ta.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
    }
    
    private JadwalBucket getBucketTerpilih() {
        return switch (cmbFilterJadwal.getSelectedIndex()) {
            case 1 -> JadwalBucket.UNSCHEDULED;
            case 2 -> JadwalBucket.DUE_SOON;
            case 3 -> JadwalBucket.POSTED;
            default -> JadwalBucket.ALL;
        };
    }

    private void muatData() {
        Platform pf = (cmbFilterPlatform.getSelectedItem() instanceof Platform p) ? p : null;
        try {
            dataSaatIni = dao.ambilDenganJadwal(
                    txtCari.getText(),
                    pf,
                    null,
                    chkFilterAndalan.isSelected(),
                    getBucketTerpilih()
            );
            tableModel.setRowCount(0);
            for (IdeKonten ide : dataSaatIni) {
                tableModel.addRow(new Object[]{
                    ide.getJudul(),
                    ide.getPlatform().getLabel(),
                    ide.getStatusProduksi().getLabel(),
                    ide.getJadwalPosting() != null ? ide.getJadwalPosting().toString() : "-",
                    ide.isFavorit() ? "★" : ""
                });
            }
            lblStatusBar.setText("Menampilkan " + dataSaatIni.size() + " ide");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void modeTambahBaru() {
        ideAktif = null;
        tabel.clearSelection();
        lblModeEditor.setText("IDE BARU");
        txtHook.setText("");
        txtVisual.setText("");
        txtJudul.setText("");
        cmbPlatform.setSelectedItem(Platform.TIKTOK);
        cmbStatus.setSelectedItem(StatusProduksi.IDE);
        cmbTipeHook.setSelectedIndex(0);
        txtJadwal.setText("");
        chkAndalan.setSelected(false);
        txtHook.requestFocusInWindow();
    }

    private void tampilkanDiEditor(IdeKonten ide) {
        ideAktif = ide;
        lblModeEditor.setText("EDIT IDE #" + ide.getId());
        txtHook.setText(ide.getHook());
        txtVisual.setText(ide.getCatatan() != null ? ide.getCatatan() : "");
        txtJudul.setText(ide.getJudul());
        cmbPlatform.setSelectedItem(ide.getPlatform());
        cmbStatus.setSelectedItem(ide.getStatusProduksi());
        cmbTipeHook.setSelectedItem(ide.getTipeHook());
        txtJadwal.setText(ide.getJadwalPosting() != null ? ide.getJadwalPosting().toString() : "");
        chkAndalan.setSelected(ide.isFavorit());
    }

    private void simpanEditor() {
        try {
            LocalDate jadwal = null;
            String teksJadwal = txtJadwal.getText().trim();
            if (!teksJadwal.isEmpty()) {
                jadwal = LocalDate.parse(teksJadwal);
            }

            String hook = txtHook.getText().trim();
            String judul = txtJudul.getText().trim();
            if (judul.isEmpty() && !hook.isEmpty()) {
                judul = hook.length() > 36 ? hook.substring(0, 36) + "..." : hook;
            }

            boolean baru = (ideAktif == null);
            IdeKonten target = baru ? new IdeKonten() : ideAktif;
            target.setJudul(judul);
            target.setHook(hook);
            target.setCatatan(txtVisual.getText().trim());
            target.setPlatform((Platform) cmbPlatform.getSelectedItem());
            target.setStatusProduksi((StatusProduksi) cmbStatus.getSelectedItem());
            Object tipe = cmbTipeHook.getSelectedItem();
            target.setTipeHook(tipe != null ? tipe.toString() : "Curiosity Gap");
            target.setJadwalPosting(jadwal);
            target.setFavorit(chkAndalan.isSelected());

            if (baru) {
                dao.tambah(target);
                lblStatusBar.setText("Ide baru tersimpan: " + target.getJudul());
            } else {
                dao.ubah(target);
                lblStatusBar.setText("Perubahan disimpan: " + target.getJudul());
            }
            muatData();
            if (baru) {
                tampilkanDiEditor(target);
            }
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus YYYY-MM-DD.", "Tanggal Salah", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cek Input", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tandaiTayang() {
        if (ideAktif == null || ideAktif.getId() <= 0) {
            JOptionPane.showMessageDialog(this, "Pilih atau simpan ide dulu sebelum ditandai tayang.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            ideAktif.setStatusProduksi(StatusProduksi.TAYANG);
            if (ideAktif.getJadwalPosting() == null) {
                ideAktif.setJadwalPosting(LocalDate.now());
            }
            dao.ubah(ideAktif);
            cmbStatus.setSelectedItem(StatusProduksi.TAYANG);
            txtJadwal.setText(ideAktif.getJadwalPosting().toString());
            lblStatusBar.setText("Ditandai Tayang: " + ideAktif.getJudul());
            muatData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buatVarian() {
        if (ideAktif == null) {
            JOptionPane.showMessageDialog(this, "Pilih satu ide di tabel dulu untuk dibuat variannya.", "Buat Varian", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String hookBaru = JOptionPane.showInputDialog(this, "Tulis kalimat hook alternatif:", ideAktif.getHook());
        if (hookBaru == null || hookBaru.isBlank()) {
            return;
        }
        try {
            int idBaru = dao.duplikatSebagaiVarian(ideAktif, hookBaru);
            lblStatusBar.setText("Varian tersimpan (#" + idBaru + ")");
            muatData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void salinHook() {
        String teks = txtHook.getText().trim();
        if (teks.isEmpty()) return;
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(teks), null);
        lblStatusBar.setText("Hook disalin ke clipboard");
    }

    private void hapusIde() {
        if (ideAktif == null) return;
        int ok = JOptionPane.showConfirmDialog(this, "Hapus ide \"" + ideAktif.getJudul() + "\"?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            dao.hapus(ideAktif.getId());
            lblStatusBar.setText("Ide dihapus");
            muatData();
            modeTambahBaru();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void bukaModeSyuting() {
        ShootNowDialog dlg = new ShootNowDialog(this, ideAktif, dao, msg -> {
            lblStatusBar.setText(msg);
            muatData();
            if (ideAktif != null) {
                tampilkanDiEditor(ideAktif);
            }
        });
        dlg.setVisible(true);
    }
}