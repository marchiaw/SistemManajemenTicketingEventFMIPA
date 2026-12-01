package com.mycompany.manajemen_ticketing;

import com.mycompany.manajemen_ticketing.model.*;
import java.nio.file.*;
import java.time.*;
import java.util.Comparator;

// Uji model dan penyimpanan dengan file sementara (bukan data pengguna).
public class UjiAlur {
    private static int lulus;
    private static final LocalDate HARI = LocalDate.now().plusDays(3);
    private static LocalTime jam(String teks) { return LocalTime.parse(teks); }
    private static void cek(boolean kondisi, String pesan) {
        if (!kondisi) throw new AssertionError(pesan);
        System.out.println("LULUS " + (++lulus) + ": " + pesan);
    }
    private static boolean ditolak(Runnable aksi) {
        try { aksi.run(); return false; }
        catch (IllegalArgumentException ex) { return true; }
    }
    private static Acara buat(TicketingService s, String nama, String ruang, int kuota, LocalDate hari, String mulai, String selesai) {
        return s.tambahAcara(nama, ruang, kuota, hari, jam(mulai), jam(selesai));
    }
    public static void main(String[] args) throws Exception {
        Path folder = Files.createTempDirectory("uji-ticketing");
        try { uji(folder); }
        finally {
            try (var paths = Files.walk(folder)) {
                for (Path p : paths.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(p);
            }
        }
        System.out.println("Total lulus: " + lulus);
    }
    private static void uji(Path folder) throws Exception {
        Path file = folder.resolve("data.txt");
        TicketingService s = new TicketingService(file);
        cek(s.getDaftarAcara().isEmpty(), "Pertama kali dijalankan tanpa data contoh");
        Acara a = buat(s, "Seminar", "GIK L 1 C", 2, HARI, "09:00", "11:00");
        cek(Files.exists(file), "File dibuat otomatis setelah publikasi");
        cek(ditolak(() -> buat(s,"Bentrok", "Gedung Ilmu Komputer Lantai 1 C", 2,HARI,"10:00","12:00")), "Alias ruangan GIK terdeteksi bentrok");
        cek(ditolak(() -> buat(s,"Bentrok", "gik l1c", 2,HARI,"08:00","09:30")), "Overlap dari awal terdeteksi");
        cek(ditolak(() -> buat(s,"Bentrok", "GIK L 1 C", 2,HARI,"09:30","10:00")), "Jadwal di dalam jadwal terdeteksi");
        cek(ditolak(() -> buat(s,"Bentrok", "GIK L 1 C", 2,HARI,"08:00","12:00")), "Jadwal mencakup jadwal awal terdeteksi");
        cek(ditolak(() -> buat(s,"Bentrok", "GIK L 1 C", 2,HARI,"09:00","11:00")), "Waktu identik terdeteksi");
        Acara b = buat(s,"Diskusi", "Aula FMIPA", 3,HARI,"10:00","12:00");
        cek(s.getDaftarAcara().contains(b), "Ruangan berbeda pada waktu sama diizinkan");
        Acara c = buat(s,"Praktikum", "Gedung Ilmu Komputer Lantai 1 C", 3,HARI,"11:00","13:00");
        cek(c.getRuangan().equals(a.getRuangan()), "Jam berurutan di ruangan sama diizinkan, nama konsisten");
        Acara d = buat(s,"Seminar", "GIK L 1 C", 2,HARI.plusDays(1),"09:00","11:00");
        cek(s.getDaftarAcara().contains(d), "Tanggal berbeda diizinkan, termasuk acara berulang");
        cek(ditolak(() -> buat(s,"Salah", "Aula", 5,HARI,"13:00","12:00")), "Jam selesai sebelum mulai ditolak");
        cek(ditolak(() -> buat(s,"Salah", "Aula", 5,HARI,"13:00","13:00")), "Durasi nol ditolak");
        cek(ditolak(() -> buat(s,"Salah", "Aula", 0,HARI,"13:00","14:00")), "Kuota nol ditolak");
        cek(ditolak(() -> buat(s,"Salah", "Aula", 5,HARI.minusDays(5),"13:00","14:00")), "Jadwal lampau ditolak");
        cek(ditolak(() -> s.tambahAcara("Acara", "Aula", 5,null,jam("09:00"),jam("10:00"))), "Tanggal kosong ditolak");
        cek(ditolak(() -> s.bacaJam("25:00")) && ditolak(() -> s.bacaJam("9:00")) && ditolak(() -> s.bacaJam("09:70")), "Format jam invalid ditolak");
        cek(s.bacaJam("09:00").equals(jam("09:00")), "Format jam valid diterima");
        Mahasiswa m = s.masukMahasiswa("Andi", "001", "Ilmu Komputer");
        Mahasiswa n = s.masukMahasiswa("Budi", "002", "Matematika");
        Mahasiswa o = s.masukMahasiswa("Citra", "003", "Biologi");
        s.daftarTiket(a,m);
        cek(m.getTiketSaya(s.getDaftarAcara()).contains(a), "Tiket mahasiswa tersimpan");
        cek(ditolak(() -> s.daftarTiket(a,m)), "Tiket ganda ditolak");
        cek(ditolak(() -> s.daftarTiket(b,m)), "Bentrok jadwal mahasiswa walaupun ruangan berbeda ditolak");
        s.daftarTiket(c,m);
        cek(m.getTiketSaya(s.getDaftarAcara()).size()==2, "Mahasiswa dapat mendaftar acara berurutan");
        s.daftarTiket(d,m);
        cek(m.getTiketSaya(s.getDaftarAcara()).size()==3, "Mahasiswa dapat mendaftar di tanggal berbeda");
        cek(n.getTiketSaya(s.getDaftarAcara()).isEmpty(), "Tiket mahasiswa lain tidak tercampur");
        s.daftarTiket(a,n);
        cek(ditolak(() -> s.daftarTiket(a,o)) && a.getSisaKuota()==0, "Kuota penuh ditolak");
        cek(!s.hapusAcara(a), "Acara dengan peserta tidak dapat dihapus");
        cek(ditolak(() -> s.masukMahasiswa("Nama lain","001","Ilmu Komputer")), "NPM yang sama dan identitas berbeda ditolak");
        cek(ditolak(() -> s.masukMahasiswa("Andi","abc","Ilmu Komputer")), "NPM harus angka");
        cek(ditolak(() -> s.masukMahasiswa("Andi","004",null)), "Prodi kosong ditolak");
        cek(s.loginPanitia("12345","admin123") && !s.loginPanitia("12345","salah"), "Login panitia");
        cek(s.cariAcara(a.getTanggalTampil()).size()==3, "Pencarian tanggal");
        cek(s.cariPeserta(a,"ANDI").size()==1, "Pencarian peserta");
        TicketingService r = new TicketingService(file);
        Mahasiswa m2 = r.masukMahasiswa("andi","001","ilmu komputer");
        Acara a2 = r.getDaftarAcara().get(0);
        cek(r.getDaftarAcara().size()==4 && a2.getJadwal().equals(a.getJadwal()), "Acara dan jadwal tetap ada saat model dibuka ulang");
        cek(a2.getJumlahPeserta()==2 && a2.getSisaKuota()==0, "Daftar peserta dan kuota pulih");
        cek(m2.getTiketSaya(r.getDaftarAcara()).size()==3, "Tiket mahasiswa pulih setelah restart");
        cek(ditolak(() -> buat(r,"Bentrok lagi", "GIK L1 C", 2,HARI,"09:30","10:30")), "Bentrok ruangan tetap terdeteksi setelah restart");
        Acara b2 = r.cariAcara("Diskusi").get(0);
        cek(ditolak(() -> r.daftarTiket(b2,m2)), "Bentrok mahasiswa tetap terdeteksi setelah restart");
        r.batalkanTiket(a2,m2);
        cek(a2.getSisaKuota()==1 && !a2.sudahTerdaftar("001"), "Batal tiket mengembalikan kuota");
        cek(r.hapusAcara(b2), "Hapus acara kosong");
        TicketingService r2 = new TicketingService(file);
        cek(r2.getDaftarAcara().size()==3 && r2.getDaftarAcara().get(0).getSisaKuota()==1, "Pembatalan dan penghapusan tersimpan");
        cek(r2.masukMahasiswa("Andi","001","Ilmu Komputer").getTiketSaya(r2.getDaftarAcara()).size()==2, "Tiket tersisa benar setelah hapus acara (indeks data diperbarui)");
        Path rusak = folder.resolve("rusak.txt");
        Files.writeString(rusak,"BUKAN DATA");
        boolean gagal = false;
        try { new TicketingService(rusak); } catch (IllegalStateException ex) { gagal=true; }
        cek(gagal && Files.readString(rusak).equals("BUKAN DATA"), "Data rusak tidak ditimpa");
        Path direktori = folder.resolve("terblokir");
        TicketingService blokir = new TicketingService(direktori.resolve("data.txt"));
        Files.writeString(direktori,"menghalangi pembuatan folder");
        gagal=false;
        try { buat(blokir,"Acara", "Ruang", 10,HARI,"09:00","10:00"); } catch (IllegalStateException ex) { gagal=true; }
        cek(gagal && blokir.getDaftarAcara().isEmpty(), "Gagal simpan tidak meninggalkan acara palsu di memori");
        Pengguna pengguna = m2;
        cek(pengguna.tampilkanInfo().contains("NPM"), "Polymorphism tetap diterapkan");
    }
}
