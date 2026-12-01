package com.mycompany.manajemen_ticketing.model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

// Satu file teks berisi mahasiswa, acara, dan relasi pendaftaran.
// Seluruh data ditulis sekaligus agar peserta dan kuota tetap konsisten.
class PenyimpananData {
    private final Path file;
    PenyimpananData(Path file) { this.file = file.toAbsolutePath(); }

    void muat(ArrayList<Mahasiswa> mahasiswa, ArrayList<Acara> acara) {
        if (Files.notExists(file)) return;
        try {
            List<String> baris = Files.readAllLines(file, StandardCharsets.UTF_8);
            if (baris.isEmpty() || !baris.get(0).equals("TICKETING_FMIPA_V1")) {
                throw new IOException("Format file tidak dikenali.");
            }
            for (int i = 1; i < baris.size(); i++) {
                String[] d = baris.get(i).split("\t", -1);
                if (d[0].equals("M") && d.length == 4) {
                    if (cariMahasiswa(mahasiswa, d[1]) != null) throw new IOException("NPM duplikat.");
                    mahasiswa.add(new Mahasiswa(d[2], d[1], d[3]));
                } else if (d[0].equals("A") && d.length == 7) {
                    acara.add(new Acara(d[1], d[2], Integer.parseInt(d[3]),
                        LocalDate.parse(d[4]), LocalTime.parse(d[5]), LocalTime.parse(d[6])));
                } else if (d[0].equals("P") && d.length == 3) {
                    Mahasiswa m = cariMahasiswa(mahasiswa, d[2]);
                    if (m == null || !acara.get(Integer.parseInt(d[1])).daftar(m)) {
                        throw new IOException("Pendaftaran tidak valid.");
                    }
                } else throw new IOException("Baris data tidak valid: " + (i + 1));
            }
        } catch (IOException | RuntimeException ex) {
            throw new IllegalStateException("Data tidak dapat dibaca. File asli tidak diubah.\n" + file + "\n" + ex.getMessage(), ex);
        }
    }

    void simpan(ArrayList<Mahasiswa> mahasiswa, ArrayList<Acara> acara) {
        ArrayList<String> baris = new ArrayList<>();
        baris.add("TICKETING_FMIPA_V1");
        for (Mahasiswa m : mahasiswa) {
            baris.add(String.join("\t", "M", m.getId(), m.getNama(), m.getProgramStudi()));
        }
        for (Acara a : acara) {
            baris.add(String.join("\t", "A", a.getNamaAcara(), a.getRuangan(),
                String.valueOf(a.getKuotaMax()), a.getTanggal().toString(),
                a.getJamMulai().toString(), a.getJamSelesai().toString()));
        }
        for (int i = 0; i < acara.size(); i++) {
            for (Mahasiswa m : acara.get(i).getDaftarPeserta()) {
                baris.add("P\t" + i + "\t" + m.getId());
            }
        }
        Path sementara = null;
        try {
            Files.createDirectories(file.getParent());
            sementara = Files.createTempFile(file.getParent(), "ticketing-", ".tmp");
            Files.write(sementara, baris, StandardCharsets.UTF_8);
            try {
                Files.move(sementara, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(sementara, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException | SecurityException ex) {
            throw new IllegalStateException("Perubahan gagal disimpan. Periksa akses file:\n" + file, ex);
        } finally {
            if (sementara != null) try { Files.deleteIfExists(sementara); } catch (IOException ignored) { }
        }
    }

    private Mahasiswa cariMahasiswa(ArrayList<Mahasiswa> daftar, String npm) {
        for (Mahasiswa m : daftar) if (m.getId().equals(npm)) return m;
        return null;
    }
}
