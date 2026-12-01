package com.mycompany.manajemen_ticketing.model;

import java.util.ArrayList;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Acara {
    private final String namaAcara;
    private final String ruangan;
    private final int kuotaMax;
    private final LocalDate tanggal;
    private final LocalTime jamMulai, jamSelesai;
    private final ArrayList<Mahasiswa> daftarPeserta = new ArrayList<>();

    public Acara(String namaAcara, String ruangan, int kuotaMax, LocalDate tanggal, LocalTime jamMulai, LocalTime jamSelesai) {
        if (namaAcara == null || namaAcara.isBlank() || ruangan == null
                || ruangan.isBlank() || kuotaMax <= 0) {
            throw new IllegalArgumentException("Nama, lokasi dan kuota acara harus valid.");
        }
        this.namaAcara = namaAcara.trim();
        this.ruangan = ruangan.trim();
        if (tanggal == null || jamMulai == null || jamSelesai == null || !jamMulai.isBefore(jamSelesai)) {
            throw new IllegalArgumentException("Tanggal wajib dipilih dan jam selesai harus setelah jam mulai.");
        }
        this.kuotaMax = kuotaMax;
        this.tanggal = tanggal;
        this.jamMulai = jamMulai;
        this.jamSelesai = jamSelesai;
    }

    public String getNamaAcara() { return namaAcara; }
    public String getRuangan() { return ruangan; }
    public int getKuotaMax() { return kuotaMax; }
    public int getJumlahPeserta() { return daftarPeserta.size(); }
    public int getSisaKuota() { return kuotaMax - getJumlahPeserta(); }

    public LocalDate getTanggal() { return tanggal; }
    public LocalTime getJamMulai() { return jamMulai; }
    public LocalTime getJamSelesai() { return jamSelesai; }
    public String getTanggalTampil() { return tanggal.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")); }
    public String getJamTampil() { return jamMulai + " - " + jamSelesai; }
    public String getJadwal() { return getTanggalTampil() + " | " + getJamTampil(); }
    public boolean bentrok(Acara lain) {
        return tanggal.equals(lain.tanggal) && jamMulai.isBefore(lain.jamSelesai)
            && jamSelesai.isAfter(lain.jamMulai);
    }
    public boolean sudahMulai() { return !LocalDateTime.of(tanggal, jamMulai).isAfter(LocalDateTime.now()); }
    public boolean sudahSelesai() { return !LocalDateTime.of(tanggal, jamSelesai).isAfter(LocalDateTime.now()); }

    public String getStatus(String npm) {
        if (sudahSelesai()) return "Selesai";
        if (sudahMulai()) return "Berlangsung";
        if (npm != null && sudahTerdaftar(npm)) return "Terdaftar";
        if (getSisaKuota() > 0) return "Tersedia";
        return "Penuh";
    }

    public boolean sudahTerdaftar(String npm) {
        for (Mahasiswa peserta : daftarPeserta) {
            if (peserta.getId().equals(npm)) return true;
        }
        return false;
    }

    // Hasil pendaftaran dapat ditampilkan oleh GUI maupun terminal.
    boolean daftar(Mahasiswa mhs) {
        if (mhs == null || sudahTerdaftar(mhs.getId()) || getSisaKuota() == 0) {
            return false;
        }
        daftarPeserta.add(mhs);
        return true;
    }

    boolean batalkan(String npm) {
        for (int i = 0; i < daftarPeserta.size(); i++) {
            if (daftarPeserta.get(i).getId().equals(npm)) {
                daftarPeserta.remove(i);
                return true;
            }
        }
        return false;
    }

    public ArrayList<Mahasiswa> getDaftarPeserta() {
        return new ArrayList<>(daftarPeserta);
    }
}
