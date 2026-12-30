/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author wajdie
 */
import java.time.LocalDate;

public class IdeKonten {
    private int id;
    private String judul;
    private Platform platform;
    private String hook;
    private String tipeHook;
    private StatusProduksi statusProduksi;
    private boolean favorit;
    private LocalDate jadwalPosting;
    private String catatan;

    public IdeKonten() {
        this.platform = Platform.TIKTOK;
        this.statusProduksi = StatusProduksi.IDE;
        this.tipeHook = "Curiosity Gap";
    }

    public IdeKonten(int id, String judul, Platform platform, String hook, String tipeHook,
                     StatusProduksi statusProduksi, boolean favorit, LocalDate jadwalPosting, String catatan) {
        this.id = id;
        setJudul(judul);
        setPlatform(platform);
        setHook(hook);
        setTipeHook(tipeHook);
        setStatusProduksi(statusProduksi);
        this.favorit = favorit;
        this.jadwalPosting = jadwalPosting;
        this.catatan = catatan;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getJudul() { return judul; }
    public void setJudul(String judul) {
        if (judul == null || judul.isBlank()) {
            throw new IllegalArgumentException("Judul ide tidak boleh kosong.");
        }
        this.judul = judul.trim();
    }

    public Platform getPlatform() { return platform; }
    public void setPlatform(Platform platform) {
        this.platform = (platform != null) ? platform : Platform.TIKTOK;
    }

    public String getHook() { return hook; }
    public void setHook(String hook) {
        if (hook == null || hook.isBlank()) {
            throw new IllegalArgumentException("Hook 3 detik tidak boleh kosong.");
        }
        this.hook = hook.trim();
    }

    public String getTipeHook() { return tipeHook; }
    public void setTipeHook(String tipeHook) {
        this.tipeHook = (tipeHook == null || tipeHook.isBlank()) ? "Curiosity Gap" : tipeHook.trim();
    }

    public StatusProduksi getStatusProduksi() { return statusProduksi; }
    public void setStatusProduksi(StatusProduksi statusProduksi) {
        this.statusProduksi = (statusProduksi != null) ? statusProduksi : StatusProduksi.IDE;
    }

    public boolean isFavorit() { return favorit; }
    public void setFavorit(boolean favorit) { this.favorit = favorit; }

    public LocalDate getJadwalPosting() { return jadwalPosting; }
    public void setJadwalPosting(LocalDate jadwalPosting) { this.jadwalPosting = jadwalPosting; }

    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }

    /** Indikator kesiapan ringan untuk fitur "Hook Vault" di UI/GitHub. */
    public String getKesiapanHook() {
        boolean hookSiap = hook != null && hook.length() >= 25;
        boolean adaJadwal = jadwalPosting != null;
        if (hookSiap && adaJadwal) return "Siap Eksekusi";
        if (hookSiap) return "Hook Tajam";
        return "Perlu Diasah";
    }
}
