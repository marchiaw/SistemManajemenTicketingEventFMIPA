package com.mycompany.manajemen_ticketing.model;

import java.util.ArrayList;
import java.util.Locale;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;

// Model: mengatur data, aturan jadwal, dan penyimpanan permanen.
public class TicketingService {
    private final ArrayList<Acara> daftarAcara = new ArrayList<>();
    private final ArrayList<Mahasiswa> daftarMahasiswa = new ArrayList<>();
    private final Panitia panitia = new Panitia("Marisyek", "12345", "Admin Pusat FMIPA");

    // Daftar pilihan awal; dapat disesuaikan dengan program studi yang dibutuhkan.
    private final String[] pilihanProdi = {"Matematika", "Fisika", "Kimia", "Biologi",
        "Ilmu Komputer", "Sistem Informasi", "Manajemen Informatika"};

    public String[] getPilihanProdi() { return pilihanProdi.clone(); }

    private final PenyimpananData penyimpanan;

    public TicketingService() {
        this(Path.of(System.getProperty("user.home"), "TicketingFMIPA", "data_ticketing.txt"));
    }

    // Lokasi terpisah bisa digunakan untuk pengujian tanpa mengubah data asli.
    public TicketingService(Path file) {
        penyimpanan = new PenyimpananData(file);
        penyimpanan.muat(daftarMahasiswa, daftarAcara);
    }

    private void simpan() { penyimpanan.simpan(daftarMahasiswa, daftarAcara); }

    public ArrayList<Acara> getDaftarAcara() {
        ArrayList<Acara> hasil = new ArrayList<>(daftarAcara);
        hasil.sort(Comparator.comparing(Acara::getTanggal).thenComparing(Acara::getJamMulai));
        return hasil;
    }
    public Panitia getPanitia() { return panitia; }
    public boolean loginPanitia(String id, String password) {
        return panitia.getId().equals(id.trim()) && "admin123".equals(password);
    }

    public Mahasiswa masukMahasiswa(String nama, String npm, String prodi) {
        nama = rapikan(nama);
        npm = rapikan(npm);
        prodi = rapikan(prodi);
        if (nama.isEmpty() || npm.isEmpty() || prodi.isEmpty()) {
            throw new IllegalArgumentException("Semua data mahasiswa harus diisi.");
        }
        if (!npm.matches("[0-9]+")) {
            throw new IllegalArgumentException("NPM harus berupa angka.");
        }
        boolean prodiValid = false;
        for (String pilihan : pilihanProdi) {
            if (pilihan.equalsIgnoreCase(prodi)) {
                prodi = pilihan;
                prodiValid = true;
                break;
            }
        }
        if (!prodiValid) throw new IllegalArgumentException("Pilih program studi yang tersedia.");
        for (Mahasiswa m : daftarMahasiswa) {
            if (m.getId().equals(npm)) {
                if (!m.getNama().equalsIgnoreCase(nama) || !m.getProgramStudi().equalsIgnoreCase(prodi)) {
                    throw new IllegalArgumentException("NPM sudah digunakan. Masukkan nama dan program studi sesuai registrasi awal.");
                }
                return m;
            }
        }
        Mahasiswa m = new Mahasiswa(nama, npm, prodi);
        daftarMahasiswa.add(m);
        try { simpan(); }
        catch (IllegalStateException ex) { daftarMahasiswa.remove(m); throw ex; }
        return m;
    }

    public Acara tambahAcara(String nama, String ruangan, int kuota,
            LocalDate tanggal, LocalTime mulai, LocalTime selesai) {
        ruangan = rapikan(ruangan);
        if (kunciRuangan(ruangan).isEmpty()) throw new IllegalArgumentException("Nama ruangan tidak valid.");
        // Pakai kembali nama ruangan yang sudah pernah digunakan.
        for (Acara a : daftarAcara) {
            if (kunciRuangan(a.getRuangan()).equals(kunciRuangan(ruangan))) {
                ruangan = a.getRuangan(); break;
            }
        }
        Acara baru = new Acara(rapikan(nama), ruangan, kuota, tanggal, mulai, selesai);
        if (baru.sudahMulai()) throw new IllegalArgumentException("Jadwal mulai harus berada di masa depan.");
        for (Acara acara : daftarAcara) {
            if (acara.bentrok(baru) && kunciRuangan(acara.getRuangan()).equals(kunciRuangan(baru.getRuangan()))) {
                throw new IllegalArgumentException("Ruangan sudah dipakai untuk " + acara.getNamaAcara()
                    + " pada " + acara.getJadwal() + ". Pilih ruangan atau waktu lain.");
            }
        }
        daftarAcara.add(baru);
        try { simpan(); }
        catch (IllegalStateException ex) { daftarAcara.remove(baru); throw ex; }
        return baru;
    }

    public LocalTime bacaJam(String teks) {
        String jam = rapikan(teks);
        if (!jam.matches("([01][0-9]|2[0-3]):[0-5][0-9]")) {
            throw new IllegalArgumentException("Gunakan format jam HH:mm (contoh 09:30).");
        }
        return LocalTime.parse(jam);
    }

    // Normalisasi sederhana; gunakan pilihan ruangan yang sama agar alias lain tidak lolos.
    private String kunciRuangan(String nama) {
        return rapikan(nama).toLowerCase(Locale.ROOT)
            .replaceAll("\\bgik\\b", "gedung ilmu komputer")
            .replaceAll("\\bl(?=\\s*\\d)", "lantai")
            .replaceAll("[^\\p{L}\\p{N}]", "");
    }

    public ArrayList<String> getPilihanRuangan() {
        ArrayList<String> hasil = new ArrayList<>();
        for (Acara a : daftarAcara) if (!hasil.contains(a.getRuangan())) hasil.add(a.getRuangan());
        return hasil;
    }

    public void daftarTiket(Acara acara, Mahasiswa m) {
        if (!daftarAcara.contains(acara) || !daftarMahasiswa.contains(m))
            throw new IllegalArgumentException("Acara atau mahasiswa tidak ditemukan.");
        if (acara.sudahTerdaftar(m.getId())) throw new IllegalArgumentException("Kamu sudah terdaftar.");
        if (acara.sudahMulai()) throw new IllegalArgumentException("Pendaftaran sudah ditutup.");
        if (acara.getSisaKuota() == 0) throw new IllegalArgumentException("Kuota acara sudah penuh.");
        for (Acara a : m.getTiketSaya(daftarAcara)) {
            if (a.bentrok(acara)) throw new IllegalArgumentException("Jadwal bentrok dengan tiket "
                + a.getNamaAcara() + " (" + a.getJadwal() + ").");
        }
        acara.daftar(m);
        try { simpan(); }
        catch (IllegalStateException ex) { acara.batalkan(m.getId()); throw ex; }
    }

    public void batalkanTiket(Acara acara, Mahasiswa m) {
        if (!daftarAcara.contains(acara) || !daftarMahasiswa.contains(m) || !acara.sudahTerdaftar(m.getId()))
            throw new IllegalArgumentException("Tiket tidak ditemukan.");
        if (acara.sudahMulai()) throw new IllegalArgumentException("Tiket tidak dapat dibatalkan setelah acara dimulai.");
        acara.batalkan(m.getId());
        try { simpan(); }
        catch (IllegalStateException ex) { acara.daftar(m); throw ex; }
    }

    public boolean hapusAcara(Acara acara) {
        if (acara == null || acara.getJumlahPeserta() != 0 || !daftarAcara.contains(acara)) return false;
        int posisi = daftarAcara.indexOf(acara);
        daftarAcara.remove(acara);
        try { simpan(); }
        catch (IllegalStateException ex) { daftarAcara.add(posisi, acara); throw ex; }
        return true;
    }

    public int totalPendaftaran() {
        int total = 0;
        for (Acara acara : daftarAcara) total += acara.getJumlahPeserta();
        return total;
    }

    public int jumlahAcaraTersedia() {
        int total = 0;
        for (Acara acara : daftarAcara) {
            if (!acara.sudahMulai() && acara.getSisaKuota() > 0) total++;
        }
        return total;
    }

    public long totalSisaKuota() {
        long total = 0;
        for (Acara acara : daftarAcara) total += acara.getSisaKuota();
        return total;
    }

    public ArrayList<Acara> cariAcara(String kata) {
        ArrayList<Acara> hasil = new ArrayList<>();
        String k = rapikan(kata).toLowerCase(Locale.ROOT);
        for (Acara acara : getDaftarAcara()) {
            String teks = acara.getNamaAcara() + " " + acara.getRuangan() + " " + acara.getJadwal();
            if (teks.toLowerCase(Locale.ROOT).contains(k)) hasil.add(acara);
        }
        return hasil;
    }

    public ArrayList<Mahasiswa> cariPeserta(Acara acara, String kata) {
        ArrayList<Mahasiswa> hasil = new ArrayList<>();
        String k = rapikan(kata).toLowerCase(Locale.ROOT);
        for (Mahasiswa m : acara.getDaftarPeserta()) {
            String teks = m.getNama() + " " + m.getId() + " " + m.getProgramStudi();
            if (teks.toLowerCase(Locale.ROOT).contains(k)) hasil.add(m);
        }
        return hasil;
    }

    private String rapikan(String teks) { return teks == null ? "" : teks.trim().replaceAll("\\s+", " "); }
}
