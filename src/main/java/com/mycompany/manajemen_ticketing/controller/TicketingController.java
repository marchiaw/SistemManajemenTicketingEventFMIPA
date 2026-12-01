package com.mycompany.manajemen_ticketing.controller;

import com.mycompany.manajemen_ticketing.model.*;
import com.mycompany.manajemen_ticketing.view.TicketingView;
import java.util.ArrayList;
import javafx.scene.control.*;

// Controller: menerima aksi pengguna, memanggil Model dan memperbarui View.
public class TicketingController {
    private final TicketingService sistem;
    private final TicketingView view;
    private Mahasiswa mhsAktif;

    public TicketingController(TicketingService sistem, TicketingView view) {
        this.sistem = sistem;
        this.view = view;
        tampilkanMenuUtama();
    }

    private void tampilkanMenuUtama() {
        mhsAktif = null;
        view.tampilkanMenuUtama();
        view.getBtnMahasiswa().setOnAction(e -> tampilkanRegistrasi());
        view.getBtnPanitia().setOnAction(e -> tampilkanLoginPanitia());
    }

    private void tampilkanRegistrasi() {
        view.tampilkanRegistrasi(sistem.getPilihanProdi());
        view.getBtnKembali().setOnAction(e -> tampilkanMenuUtama());
        view.getBtnMasuk().setOnAction(e -> {
            try {
                mhsAktif = sistem.masukMahasiswa(view.getNamaMahasiswa().getText(),
                    view.getNpm().getText(), view.getProdi().getValue());
                tampilkanDashboardMahasiswa();
            } catch (IllegalArgumentException ex) {
                view.peringatan(ex.getMessage());
            } catch (IllegalStateException ex) { view.error(ex.getMessage()); }
        });
    }

    private void tampilkanLoginPanitia() {
        view.tampilkanLoginPanitia();
        view.getBtnKembali().setOnAction(e -> tampilkanMenuUtama());
        TextField id = view.getIdPanitia();
        PasswordField password = view.getPassword();
        Button login = view.getBtnLogin();
        login.setOnAction(e -> {
            if (id.getText().isBlank() || password.getText().isBlank()) {
                view.peringatan("ID dan password harus diisi.");
            } else if (sistem.loginPanitia(id.getText(), password.getText())) {
                tampilkanDashboardPanitia();
            } else view.peringatan("ID panitia atau password salah.");
        });
    }

    private void tampilkanDashboardMahasiswa() {
        Mahasiswa mahasiswa = mhsAktif;
        view.tampilkanDashboardMahasiswa(mahasiswa);
        view.getBtnKeluar().setOnAction(e -> tampilkanMenuUtama());
        Label jumlahTiket = view.getJumlahTiket();
        Label jumlahAcara = view.getJumlahAcara();
        Label jumlahTersedia = view.getJumlahTersedia();
        TextField cari = view.getCariAcara();
        TableView<Acara> tabel = view.getTabelAcara();
        TableView<Acara> tiket = view.getTabelTiket();
        Label status = view.getStatus();
        Button daftar = view.getBtnDaftar();
        Button detail = view.getBtnDetail();
        Button batal = view.getBtnBatal();
        Runnable refresh = () -> {
            ArrayList<Acara> semua = sistem.getDaftarAcara();
            isiTabelAcara(tabel, cari.getText());
            tiket.getItems().setAll(mahasiswa.getTiketSaya(semua));
            jumlahAcara.setText(String.valueOf(semua.size()));
            jumlahTiket.setText(String.valueOf(tiket.getItems().size()));
            jumlahTersedia.setText(String.valueOf(sistem.jumlahAcaraTersedia()));
            tabel.getSelectionModel().clearSelection();
            tiket.getSelectionModel().clearSelection();
            daftar.setDisable(true);
            detail.setDisable(true);
            batal.setDisable(true);
            status.setText("Pilih acara untuk melihat informasi pendaftaran.");
        };
        cari.textProperty().addListener((obs, lama, baru) -> isiTabelAcara(tabel, baru));
        tabel.getSelectionModel().selectedItemProperty().addListener((obs, lama, a) -> {
            boolean terdaftar = a != null && a.sudahTerdaftar(mahasiswa.getId());
            daftar.setDisable(a == null || terdaftar || a.getSisaKuota() == 0 || a.sudahMulai());
            status.setText(a == null ? "Pilih acara untuk melihat informasi pendaftaran."
                : terdaftar ? "Kamu sudah terdaftar di acara ini."
                : a.sudahMulai() ? "Pendaftaran sudah ditutup."
                : a.getSisaKuota() == 0 ? "Kuota acara sudah penuh."
                : "Tersisa " + a.getSisaKuota() + " tempat untuk acara ini.");
        });
        tiket.getSelectionModel().selectedItemProperty().addListener((obs, lama, a) -> {
            detail.setDisable(a == null);
            batal.setDisable(a == null || a.sudahMulai());
        });
        daftar.setOnAction(e -> {
            Acara a = tabel.getSelectionModel().getSelectedItem();
            if (a == null) return;
            if (a.sudahTerdaftar(mahasiswa.getId())) { view.peringatan("Kamu sudah terdaftar."); return; }
            if (a.getSisaKuota() == 0) { view.peringatan("Kuota acara sudah penuh."); return; }
            if (view.konfirmasi("Daftar acara?", a.getNamaAcara() + "\nLokasi: " + a.getRuangan() + "\nJadwal: " + a.getJadwal())) {
                try {
                    sistem.daftarTiket(a, mahasiswa);
                    refresh.run(); view.info("Tiket berhasil didaftarkan dan disimpan. Buka tab Tiket saya untuk melihatnya.");
                } catch (IllegalArgumentException ex) { view.peringatan(ex.getMessage()); }
                catch (IllegalStateException ex) { view.error(ex.getMessage()); }
            }
        });
        detail.setOnAction(e -> {
            Acara a = tiket.getSelectionModel().getSelectedItem();
            if (a != null) view.pesan(Alert.AlertType.INFORMATION, "Detail tiket",
                a.getNamaAcara() + "\nLokasi: " + a.getRuangan() + "\nJadwal: " + a.getJadwal() + "\n\nNama: " + mahasiswa.getNama()
                + "\nNPM: " + mahasiswa.getId() + "\nProgram studi: " + mahasiswa.getProgramStudi()
                + "\nStatus: " + a.getStatus(mahasiswa.getId()));
        });
        batal.setOnAction(e -> {
            Acara a = tiket.getSelectionModel().getSelectedItem();
            if (a != null && view.konfirmasi("Batalkan tiket?", "Tiket untuk " + a.getNamaAcara() + " akan dibatalkan.")) {
                try { sistem.batalkanTiket(a, mahasiswa); refresh.run(); view.info("Tiket dibatalkan. Kuota acara telah dikembalikan."); }
                catch (IllegalArgumentException ex) { view.peringatan(ex.getMessage()); }
                catch (IllegalStateException ex) { view.error(ex.getMessage()); }
            }
        });
        refresh.run();
    }

    private void tampilkanDashboardPanitia() {
        view.tampilkanDashboardPanitia(sistem.getPanitia(), sistem.getPilihanRuangan());
        view.getBtnKeluar().setOnAction(e -> tampilkanMenuUtama());
        TextField nama = view.getNamaAcara();
        ComboBox<String> lokasi = view.getLokasi();
        TextField kuota = view.getKuota();
        Button publikasi = view.getBtnPublikasi();
        TextField cari = view.getCariAcara();
        TableView<Acara> tabel = view.getTabelAcara();
        Button peserta = view.getBtnPeserta();
        Button hapus = view.getBtnHapus();
        Label totalAcara = view.getTotalAcara();
        Label totalDaftar = view.getTotalDaftar();
        Label totalSisa = view.getTotalSisa();
        Runnable refresh = () -> {
            isiTabelAcara(tabel, cari.getText());
            ArrayList<Acara> semua = sistem.getDaftarAcara();
            totalAcara.setText(String.valueOf(semua.size()));
            totalDaftar.setText(String.valueOf(sistem.totalPendaftaran()));
            totalSisa.setText(String.valueOf(sistem.totalSisaKuota()));
        };
        cari.textProperty().addListener((obs, lama, baru) -> isiTabelAcara(tabel, baru));
        tabel.getSelectionModel().selectedItemProperty().addListener((obs, lama, a) -> {
            peserta.setDisable(a == null);
            hapus.setDisable(a == null || a.getJumlahPeserta() > 0);
        });
        publikasi.setOnAction(e -> {
            try {
                if (nama.getText().isBlank() || lokasi.getEditor().getText().isBlank() || kuota.getText().isBlank()) {
                    view.peringatan("Semua kolom acara harus diisi."); return;
                }
                sistem.tambahAcara(nama.getText(), lokasi.getEditor().getText(), Integer.parseInt(kuota.getText().trim()),
                    view.getTanggal().getValue(), sistem.bacaJam(view.getJamMulai().getText()), sistem.bacaJam(view.getJamSelesai().getText()));
                nama.clear(); lokasi.setValue(null); lokasi.getEditor().clear(); kuota.clear();
                view.getJamMulai().clear(); view.getJamSelesai().clear();
                lokasi.getItems().setAll(sistem.getPilihanRuangan());
                cari.clear(); refresh.run(); view.bukaTabDaftarAcara();
                view.info("Acara berhasil dipublikasikan.");
            } catch (NumberFormatException ex) { view.error("Kuota harus berupa bilangan bulat positif."); }
            catch (IllegalArgumentException ex) { view.peringatan(ex.getMessage()); }
            catch (IllegalStateException ex) { view.error(ex.getMessage()); }
        });
        peserta.setOnAction(e -> {
            Acara a = tabel.getSelectionModel().getSelectedItem();
            if (a != null) tampilkanPeserta(a);
        });
        hapus.setOnAction(e -> {
            Acara a = tabel.getSelectionModel().getSelectedItem();
            if (a != null && view.konfirmasi("Hapus acara?", a.getNamaAcara() + " akan dihapus dari daftar.")) {
                try {
                    if (sistem.hapusAcara(a)) { refresh.run(); lokasi.getItems().setAll(sistem.getPilihanRuangan()); view.info("Acara berhasil dihapus."); }
                    else view.peringatan("Acara yang masih memiliki peserta tidak dapat dihapus.");
                } catch (IllegalStateException ex) { view.error(ex.getMessage()); }
            }
        });
        refresh.run();
    }

    private void tampilkanPeserta(Acara acara) {
        view.siapkanDialogPeserta(acara);
        TableView<Mahasiswa> tabel = view.getTabelPeserta();
        tabel.getItems().setAll(acara.getDaftarPeserta());
        view.getCariPeserta().textProperty().addListener((obs, lama, baru) ->
            tabel.getItems().setAll(sistem.cariPeserta(acara, baru)));
        view.getDialogPeserta().showAndWait();
    }

    private void isiTabelAcara(TableView<Acara> tabel, String kata) {
        tabel.getSelectionModel().clearSelection();
        tabel.getItems().setAll(sistem.cariAcara(kata));
        tabel.refresh();
    }
}
