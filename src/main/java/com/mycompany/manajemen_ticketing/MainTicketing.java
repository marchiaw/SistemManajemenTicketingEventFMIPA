package com.mycompany.manajemen_ticketing;

import com.mycompany.manajemen_ticketing.model.*;
import java.util.ArrayList;
import java.util.Scanner;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

// Versi terminal tetap tersedia, dengan logika yang sama seperti JavaFX.
public class MainTicketing {
    public static void main(String[] args) {
        TicketingService sistem;
        try { sistem = new TicketingService(); }
        catch (IllegalStateException ex) { System.out.println(ex.getMessage()); return; }
        try (Scanner input = new Scanner(System.in)) {
            while (true) {
                System.out.println("\n=== TICKETING FMIPA ===\n1. Mahasiswa\n2. Panitia\n3. Keluar");
                int role = angka(input, "Pilih: ");
                if (role == 3) break;
                try {
                    if (role == 1) {
                        Mahasiswa m = sistem.masukMahasiswa(teks(input, "Nama: "),
                            teks(input, "NPM: "), pilihProdi(input, sistem));
                        menuMahasiswa(input, sistem, m);
                    } else if (role == 2) {
                        if (sistem.loginPanitia(teks(input, "ID: "), teks(input, "Password: "))) {
                            menuPanitia(input, sistem);
                        } else System.out.println("ID atau password salah.");
                    }
                } catch (IllegalArgumentException | IllegalStateException ex) { System.out.println(ex.getMessage()); }
            }
        }
    }

    private static void menuMahasiswa(Scanner input, TicketingService sistem, Mahasiswa m) {
        while (true) {
            System.out.println("\n1. Daftar acara\n2. Tiket saya\n3. Batalkan tiket\n4. Profil\n5. Keluar");
            int menu = angka(input, "Pilih: ");
            if (menu == 5) return;
            if (menu == 1) {
                Acara a = pilihAcara(input, sistem.getDaftarAcara());
                if (a != null) {
                    try { sistem.daftarTiket(a, m); System.out.println("Tiket berhasil didaftarkan."); }
                    catch (IllegalArgumentException | IllegalStateException ex) { System.out.println(ex.getMessage()); }
                }
            } else if (menu == 2) lihatTiketSaya(m, sistem.getDaftarAcara());
            else if (menu == 3) {
                Acara a = pilihAcara(input, m.getTiketSaya(sistem.getDaftarAcara()));
                if (a != null) try { sistem.batalkanTiket(a, m); System.out.println("Tiket dibatalkan."); }
                catch (IllegalArgumentException | IllegalStateException ex) { System.out.println(ex.getMessage()); }
            } else if (menu == 4) System.out.println(m.tampilkanInfo());
        }
    }

    private static void menuPanitia(Scanner input, TicketingService sistem) {
        while (true) {
            System.out.println("\n1. Buat acara\n2. Lihat peserta\n3. Hapus acara kosong\n4. Profil\n5. Keluar");
            int menu = angka(input, "Pilih: ");
            if (menu == 5) return;
            try {
                if (menu == 1) {
                    sistem.tambahAcara(teks(input, "Nama: "), teks(input, "Lokasi: "), angka(input, "Kuota: "),
                        LocalDate.parse(teks(input, "Tanggal (YYYY-MM-DD): ").trim()),
                        sistem.bacaJam(teks(input, "Jam mulai (HH:mm): ")), sistem.bacaJam(teks(input, "Jam selesai (HH:mm): ")));
                    System.out.println("Acara berhasil dipublikasikan.");
                } else if (menu == 2) {
                    Acara a = pilihAcara(input, sistem.getDaftarAcara());
                    if (a != null) lihatDaftarPeserta(a);
                } else if (menu == 3) {
                    Acara a = pilihAcara(input, sistem.getDaftarAcara());
                    if (a != null) System.out.println(sistem.hapusAcara(a) ? "Acara dihapus." : "Acara masih memiliki peserta.");
                } else if (menu == 4) System.out.println(sistem.getPanitia().tampilkanInfo());
            } catch (DateTimeParseException ex) { System.out.println("Format tanggal tidak valid. Gunakan YYYY-MM-DD."); }
            catch (IllegalArgumentException | IllegalStateException ex) { System.out.println(ex.getMessage()); }
        }
    }

    private static String pilihProdi(Scanner input, TicketingService sistem) {
        String[] pilihan = sistem.getPilihanProdi();
        for (int i = 0; i < pilihan.length; i++) {
            System.out.println((i + 1) + ". " + pilihan[i]);
        }
        int nomor = angka(input, "Pilih program studi: ");
        if (nomor < 1 || nomor > pilihan.length) {
            throw new IllegalArgumentException("Pilihan program studi tidak valid.");
        }
        return pilihan[nomor - 1];
    }

    private static void lihatTiketSaya(Mahasiswa mahasiswa, ArrayList<Acara> daftarAcara) {
        System.out.println("\n=== TIKET SAYA ===");
        ArrayList<Acara> tiket = mahasiswa.getTiketSaya(daftarAcara);
        if (tiket.isEmpty()) System.out.println("Anda belum memiliki tiket.");
        for (Acara acara : tiket) {
            System.out.println(acara.getNamaAcara() + " | " + acara.getRuangan() + " | " + acara.getJadwal());
        }
    }

    private static void lihatDaftarPeserta(Acara acara) {
        System.out.println("\n=== DAFTAR PESERTA " + acara.getNamaAcara() + " ===");
        if (acara.getJumlahPeserta() == 0) System.out.println("Belum ada pendaftar.");
        for (Mahasiswa m : acara.getDaftarPeserta()) {
            System.out.println(m.getNama() + " (" + m.getId() + ") - " + m.getProgramStudi());
        }
        System.out.println("Total pendaftar: " + acara.getJumlahPeserta() + "/" + acara.getKuotaMax());
    }

    private static Acara pilihAcara(Scanner input, ArrayList<Acara> daftar) {
        if (daftar.isEmpty()) { System.out.println("Belum ada data."); return null; }
        for (int i = 0; i < daftar.size(); i++) {
            Acara a = daftar.get(i);
            System.out.println((i + 1) + ". " + a.getNamaAcara() + " | " + a.getRuangan() + " | " + a.getJadwal() + " | Sisa: " + a.getSisaKuota());
        }
        int n = angka(input, "Nomor acara (0 untuk kembali): ");
        return n > 0 && n <= daftar.size() ? daftar.get(n - 1) : null;
    }

    private static String teks(Scanner input, String pesan) {
        System.out.print(pesan);
        return input.nextLine();
    }
    private static int angka(Scanner input, String pesan) {
        try { return Integer.parseInt(teks(input, pesan).trim()); }
        catch (NumberFormatException ex) { return -1; }
    }
}
