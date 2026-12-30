/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

/**
 *
 * @author wajdie
 */
import config.KoneksiDB;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import model.IdeKonten;
import model.Platform;
import model.StatusProduksi;

public class IdeKontenDAO {

    public List<IdeKonten> ambilSemua(String keyword, Platform platformFilter, StatusProduksi statusFilter, boolean hanyaFavorit)
            throws SQLException {
        return ambilDenganJadwal(keyword, platformFilter, statusFilter, hanyaFavorit, JadwalBucket.ALL);
    }

    public int tambah(IdeKonten ide) throws SQLException {
        String sql = "INSERT INTO ide_konten "
                + "(judul, platform, hook, tipe_hook, status_produksi, favorit, jadwal_posting, catatan) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            bindFormFields(ps, ide);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int idBaru = keys.getInt(1);
                    ide.setId(idBaru);
                    return idBaru;
                }
            }
        }
        return -1;
    }

    public boolean ubah(IdeKonten ide) throws SQLException {
        String sql = "UPDATE ide_konten SET "
                + "judul = ?, platform = ?, hook = ?, tipe_hook = ?, "
                + "status_produksi = ?, favorit = ?, jadwal_posting = ?, catatan = ? "
                + "WHERE id = ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            bindFormFields(ps, ide);
            ps.setInt(9, ide.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hapus(int id) throws SQLException {
        String sql = "DELETE FROM ide_konten WHERE id = ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public Optional<IdeKonten> ambilIdeAcakUntukSyuting() throws SQLException {
        String sql = "SELECT id, judul, platform, hook, tipe_hook, status_produksi, favorit, jadwal_posting, catatan "
                + "FROM ide_konten "
                + "WHERE status_produksi IN ('Ide', 'Draft Script', 'Syuting') "
                + "ORDER BY RAND() LIMIT 1";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }

    private void bindFormFields(PreparedStatement ps, IdeKonten ide) throws SQLException {
        ps.setString(1, ide.getJudul());
        ps.setString(2, ide.getPlatform().getLabel());
        ps.setString(3, ide.getHook());
        ps.setString(4, ide.getTipeHook());
        ps.setString(5, ide.getStatusProduksi().getLabel());
        ps.setInt(6, ide.isFavorit() ? 1 : 0);

        if (ide.getJadwalPosting() != null) {
            ps.setDate(7, Date.valueOf(ide.getJadwalPosting()));
        } else {
            ps.setNull(7, Types.DATE);
        }
        ps.setString(8, ide.getCatatan());
    }

    private IdeKonten mapRow(ResultSet rs) throws SQLException {
        Date sqlDate = rs.getDate("jadwal_posting");
        IdeKonten ide = new IdeKonten(
                rs.getInt("id"),
                rs.getString("judul"),
                Platform.fromDb(rs.getString("platform")),
                rs.getString("hook"),
                rs.getString("tipe_hook"),
                StatusProduksi.fromDb(rs.getString("status_produksi")),
                rs.getInt("favorit") == 1,
                sqlDate != null ? sqlDate.toLocalDate() : null,
                rs.getString("catatan")
        );
        return ide;
    }
    
    public enum JadwalBucket {
        ALL,
        UNSCHEDULED,
        DUE_SOON,
        POSTED
    }

    public List<IdeKonten> ambilDenganJadwal(
            String keyword,
            Platform platformFilter,
            StatusProduksi statusFilter,
            boolean hanyaFavorit,
            JadwalBucket jadwalBucket
    ) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT id, judul, platform, hook, tipe_hook, status_produksi, favorit, jadwal_posting, catatan "
                + "FROM ide_konten WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND (LOWER(judul) LIKE ? OR LOWER(hook) LIKE ? OR LOWER(catatan) LIKE ?) ");
            String pattern = "%" + keyword.trim().toLowerCase() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        if (platformFilter != null) {
            sql.append("AND platform = ? ");
            params.add(platformFilter.getLabel());
        }
        if (statusFilter != null) {
            sql.append("AND status_produksi = ? ");
            params.add(statusFilter.getLabel());
        }
        if (hanyaFavorit) {
            sql.append("AND favorit = 1 ");
        }

        JadwalBucket bucket = (jadwalBucket != null) ? jadwalBucket : JadwalBucket.ALL;
        switch (bucket) {
            case UNSCHEDULED:
                sql.append("AND jadwal_posting IS NULL ");
                break;
            case DUE_SOON:
                sql.append("AND jadwal_posting IS NOT NULL ")
                   .append("AND jadwal_posting BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 7 DAY) ")
                   .append("AND status_produksi <> 'Tayang' ");
                break;
            case POSTED:
                sql.append("AND status_produksi = 'Tayang' ");
                break;
            case ALL:
            default:
                break;
        }

        sql.append("ORDER BY favorit DESC, jadwal_posting IS NULL ASC, jadwal_posting ASC, id DESC");

        List<IdeKonten> hasil = new ArrayList<>();
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapRow(rs));
                }
            }
        }
        return hasil;
    }

    public int duplikatSebagaiVarian(IdeKonten sumber, String hookBaru) throws SQLException {
        if (sumber == null) {
            throw new IllegalArgumentException("Sumber ide tidak boleh null.");
        }
        String hookFinal = (hookBaru == null || hookBaru.isBlank()) ? sumber.getHook() : hookBaru.trim();
        String judulVarian = sumber.getJudul() + " (Varian)";
        IdeKonten varian = new IdeKonten(
                0,
                judulVarian,
                sumber.getPlatform(),
                hookFinal,
                sumber.getTipeHook(),
                StatusProduksi.DRAFT_SCRIPT,
                false,
                null,
                sumber.getCatatan()
        );
        return tambah(varian);
    }
    
}