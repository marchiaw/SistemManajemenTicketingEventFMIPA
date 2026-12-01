package com.mycompany.manajemen_ticketing.view;

import com.mycompany.manajemen_ticketing.model.*;
import java.util.function.Function;
import java.time.LocalDate;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

// View: membuat komponen dan layout, tanpa mengubah data model.
public class TicketingView {
    private final Stage stage;
    private Scene scene;
    private Button btnMahasiswa, btnPanitia, btnKembali, btnMasuk, btnLogin, btnKeluar, btnDaftar, btnDetail, btnBatal, btnPublikasi, btnPeserta, btnHapus;
    private TextField namaMahasiswa, npm, idPanitia, namaAcara, kuota, cariAcara, cariPeserta, jamMulai, jamSelesai;
    private ComboBox<String> lokasi;
    private DatePicker tanggal;
    private TabPane tabPanitia;
    private PasswordField password;
    private ComboBox<String> prodi;
    private TableView<Acara> tabelAcara, tabelTiket;
    private TableView<Mahasiswa> tabelPeserta;
    private Label jumlahTiket, jumlahAcara, jumlahTersedia, status, totalAcara, totalDaftar, totalSisa;
    private Dialog<ButtonType> dialogPeserta;

    public TicketingView(Stage stage) {
        this.stage = stage;
        stage.setTitle("Manajemen Ticketing FMIPA");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
    }

    public void tampilkanMenuUtama() {
        VBox pilihan = new VBox(12, label("Selamat datang", "judul"),
            label("Pilih akses sesuai peran kamu.", "muted"));
        btnMahasiswa = tombol("Masuk sebagai mahasiswa", "primary");
        btnPanitia = tombol("Masuk sebagai panitia", "secondary");
        btnMahasiswa.setMaxWidth(Double.MAX_VALUE);
        btnPanitia.setMaxWidth(Double.MAX_VALUE);
        pilihan.getChildren().addAll(label("MAHASISWA", "eyebrow"),
            label("Cari acara kampus dan kelola tiket yang sudah didaftarkan.", "muted"), btnMahasiswa,
            new Separator(), label("PANITIA", "eyebrow"),
            label("Publikasikan acara dan periksa daftar peserta.", "muted"), btnPanitia);
        tampilkanHalamanMasuk(pilihan);
    }

    public void tampilkanRegistrasi(String[] pilihanProdi) {
        namaMahasiswa = input("Nama lengkap");
        npm = input("Masukkan NPM");
        prodi = new ComboBox<>();
        prodi.getItems().addAll(pilihanProdi);
        prodi.setPromptText("Pilih program studi");
        prodi.setEditable(false);
        btnMasuk = tombol("Lanjut ke dashboard", "primary");
        btnMasuk.setMaxWidth(Double.MAX_VALUE);
        btnMasuk.setDefaultButton(true);
        btnKembali = tombolKembali();
        GridPane grid = formGrid();
        tambahKolom(grid, 0, "Nama lengkap", namaMahasiswa);
        tambahKolom(grid, 1, "NPM", npm);
        tambahKolom(grid, 2, "Program studi", prodi);
        VBox form = new VBox(13, label("Akses mahasiswa", "judul"),
            label("Isi identitas untuk mendaftar atau membuka kembali tiket kamu.", "muted"),
            grid, btnMasuk, btnKembali,
            label("Jika sudah pernah masuk, gunakan identitas yang sama.", "muted"));
        tampilkanHalamanMasuk(form);
    }

    public void tampilkanLoginPanitia() {
        idPanitia = input("Masukkan ID panitia");
        password = new PasswordField();
        password.setPromptText("Masukkan password");
        btnLogin = tombol("Masuk", "primary");
        btnLogin.setDefaultButton(true);
        btnLogin.setMaxWidth(Double.MAX_VALUE);
        btnKembali = tombolKembali();
        GridPane grid = formGrid();
        tambahKolom(grid, 0, "ID panitia", idPanitia);
        tambahKolom(grid, 1, "Password", password);
        VBox form = new VBox(14, label("Login panitia", "judul"),
            label("Gunakan akun panitia untuk mengelola acara.", "muted"), grid, btnLogin, btnKembali);
        tampilkanHalamanMasuk(form);
    }

    private Button tombolKembali() {
        Button b = tombol("Kembali", "secondary");
        b.setMaxWidth(Double.MAX_VALUE);
        return b;
    }
    private void tampilkanHalamanMasuk(VBox form) {
        VBox brand = new VBox(16, label("FMIPA  /  UNIVERSITAS LAMPUNG", "brand-kicker"),
            label("Manajemen\nTicketing", "brand-title"),
            label("Pendaftaran dan pengelolaan acara kampus dalam satu aplikasi.", "brand-copy"));
        Region ruang = new Region();
        VBox.setVgrow(ruang, Priority.ALWAYS);
        brand.getChildren().addAll(ruang, new Separator(), label("Sistem informasi acara FMIPA", "brand-copy"));
        brand.getStyleClass().add("brand-panel");
        brand.setPrefWidth(350);
        brand.setMinWidth(300);
        brand.setMaxWidth(380);
        form.setMaxWidth(430);
        form.setFillWidth(true);
        StackPane kanan = new StackPane(form);
        kanan.setPadding(new Insets(32));
        ScrollPane scroll = new ScrollPane(kanan);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        BorderPane root = new BorderPane(scroll);
        root.setLeft(brand);
        tampilkan(root);
    }

    public void tampilkanDashboardMahasiswa(Mahasiswa mahasiswa) {
        Label jumlahTiket = this.jumlahTiket = label("0", "stat-value");
        Label jumlahAcara = this.jumlahAcara = label("0", "stat-value");
        Label jumlahTersedia = this.jumlahTersedia = label("0", "stat-value");
        HBox statistik = new HBox(14, statistik("Acara dipublikasikan", jumlahAcara),
            statistik("Pendaftaran dibuka", jumlahTersedia), statistik("Tiket saya", jumlahTiket));
        TextField cari = this.cariAcara = input("Cari acara, lokasi atau tanggal (dd/mm/yyyy)...");
        TableView<Acara> tabel = this.tabelAcara = tabelAcara(false, mahasiswa);
        TableView<Acara> tiket = this.tabelTiket = tabelTiket();
        Label status = this.status = label("Pilih acara untuk melihat informasi pendaftaran.", "muted");
        Button daftar = this.btnDaftar = tombol("Daftar acara", "primary");
        Button detail = this.btnDetail = tombol("Detail tiket", "secondary");
        Button batal = this.btnBatal = tombol("Batalkan tiket", "danger");
        daftar.setDisable(true);
        detail.setDisable(true);
        batal.setDisable(true);
        VBox panelAcara = panel(label("Acara kampus", "section-title"),
            label("Pilih acara yang tersedia untuk mengikuti kegiatan.", "muted"), cari, tabel, baris(status, daftar));
        VBox.setVgrow(tabel, Priority.ALWAYS);
        VBox panelTiket = panel(label("Riwayat pendaftaran", "section-title"),
            label("Tiket yang terdaftar atas NPM kamu, termasuk acara yang sudah selesai.", "muted"), tiket, baris(detail, batal));
        VBox.setVgrow(tiket, Priority.ALWAYS);
        TabPane tabs = tabs(tab("Daftar acara", panelAcara), tab("Tiket saya", panelTiket));
        VBox isi = new VBox(18, label("Halo, " + mahasiswa.getNama(), "judul"),
            label("NPM " + mahasiswa.getId() + "  /  " + mahasiswa.getProgramStudi(), "muted"), statistik, tabs);
        VBox.setVgrow(tabs, Priority.ALWAYS);
        tampilkanDashboard("Mahasiswa", isi);
    }

    public void tampilkanDashboardPanitia(Panitia panitia, java.util.List<String> ruangan) {
        TextField nama = this.namaAcara = input("Contoh: Seminar Teknologi");
        lokasi = new ComboBox<>();
        lokasi.setEditable(true);
        lokasi.getItems().setAll(ruangan);
        lokasi.setPromptText("Pilih atau ketik ruangan baru");
        tanggal = new DatePicker(LocalDate.now().plusDays(1));
        tanggal.setEditable(false);
        java.time.format.DateTimeFormatter formatTanggal = java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu");
        tanggal.setConverter(new javafx.util.StringConverter<LocalDate>() {
            @Override public String toString(LocalDate nilai) { return nilai == null ? "" : nilai.format(formatTanggal); }
            @Override public LocalDate fromString(String teks) { return LocalDate.parse(teks, formatTanggal); }
        });
        jamMulai = input("09:00");
        jamSelesai = input("11:00");
        TextField kuota = this.kuota = input("Contoh: 50");
        Button publikasi = this.btnPublikasi = tombol("Publikasikan acara", "primary");
        publikasi.setMaxWidth(Double.MAX_VALUE);
        TextField cari = this.cariAcara = input("Cari acara, lokasi atau tanggal (dd/mm/yyyy)...");
        TableView<Acara> tabel = this.tabelAcara = tabelAcara(true, null);
        Button peserta = this.btnPeserta = tombol("Lihat peserta", "secondary");
        Button hapus = this.btnHapus = tombol("Hapus acara", "danger");
        peserta.setDisable(true);
        hapus.setDisable(true);
        Label totalAcara = this.totalAcara = label("0", "stat-value");
        Label totalDaftar = this.totalDaftar = label("0", "stat-value");
        Label totalSisa = this.totalSisa = label("0", "stat-value");
        HBox statistik = new HBox(14, statistik("Total acara", totalAcara),
            statistik("Total pendaftaran", totalDaftar), statistik("Total sisa kuota", totalSisa));
        VBox daftar = panel(label("Daftar acara", "section-title"), cari, tabel, baris(peserta, hapus),
            label("Acara hanya bisa dihapus jika tidak memiliki peserta.", "muted"));
        VBox.setVgrow(tabel, Priority.ALWAYS);
        GridPane grid = formGrid();
        ColumnConstraints kanan = new ColumnConstraints();
        kanan.setHgrow(Priority.ALWAYS);
        kanan.setFillWidth(true);
        grid.getColumnConstraints().add(kanan);
        grid.getColumnConstraints().get(0).setPercentWidth(50);
        kanan.setPercentWidth(50);
        grid.setHgap(18);
        tambahKolom(grid, 0, 0, "Nama acara", nama);
        tambahKolom(grid, 0, 1, "Ruangan", lokasi);
        tambahKolom(grid, 1, 0, "Tanggal acara", tanggal);
        tambahKolom(grid, 1, 1, "Kuota maksimal", kuota);
        tambahKolom(grid, 2, 0, "Jam mulai (HH:mm)", jamMulai);
        tambahKolom(grid, 2, 1, "Jam selesai (HH:mm)", jamSelesai);
        VBox form = panel(label("Buat acara baru", "section-title"),
            label("Lengkapi jadwal dan lokasi. Sistem akan memeriksa bentrok ruangan sebelum menyimpan.", "muted"),
            grid, label("Gunakan pilihan ruangan yang sudah ada agar nama lokasi konsisten.", "muted"), publikasi);
        form.setMaxWidth(760);
        VBox pembungkus = new VBox(form);
        pembungkus.setFillWidth(true);
        pembungkus.setAlignment(Pos.TOP_CENTER);
        pembungkus.setPadding(new Insets(12));
        ScrollPane scrollForm = new ScrollPane(pembungkus);
        scrollForm.setFitToWidth(true);
        tabPanitia = tabs(tab("Daftar acara", daftar), tab("Buat acara", scrollForm));
        VBox isi = new VBox(14, label("Dashboard panitia", "judul"),
            label(panitia.getNama() + "  /  Admin Pusat FMIPA  /  ID " + panitia.getId(), "muted"),
            statistik, tabPanitia);
        VBox.setVgrow(tabPanitia, Priority.ALWAYS);
        tampilkanDashboard("Panitia", isi);
    }

    public void siapkanDialogPeserta(Acara acara) {
        Dialog<ButtonType> dialog = dialogPeserta = new Dialog<>();
        dialog.initOwner(stage);
        dialog.setTitle("Daftar peserta");
        dialog.setHeaderText(acara.getNamaAcara() + " | " + acara.getRuangan() + "\n" + acara.getJadwal());
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        TableView<Mahasiswa> tabel = tabelPeserta = new TableView<>();
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        kolomTabel(tabel, "Nama mahasiswa", Mahasiswa::getNama);
        kolomTabel(tabel, "NPM", Mahasiswa::getId);
        kolomTabel(tabel, "Program studi", Mahasiswa::getProgramStudi);
        tabel.setPlaceholder(new Label("Belum ada peserta yang sesuai."));
        TextField cari = cariPeserta = input("Cari nama, NPM atau program studi...");
        VBox isi = new VBox(12, label("Terdaftar: " + acara.getJumlahPeserta() + " / " + acara.getKuotaMax(), "muted"), cari, tabel);
        isi.setPrefSize(590, 340);
        VBox.setVgrow(tabel, Priority.ALWAYS);
        dialog.getDialogPane().setContent(isi);
        dialog.getDialogPane().getStylesheets().add(css());
        dialog.setResizable(true);
    }

    // Komponen tampilan yang digunakan ulang.
    private void tampilkanDashboard(String role, VBox isi) {
        Label brand = label("FMIPA  /  Ticketing", "header-brand");
        Region ruang = new Region();
        HBox.setHgrow(ruang, Priority.ALWAYS);
        Button keluar = btnKeluar = tombol("Keluar", "header-button");
        HBox header = new HBox(18, brand, ruang, label("Data tersimpan otomatis", "saved-indicator"), label(role, "header-role"), keluar);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("header");
        isi.setPadding(new Insets(22, 28, 24, 28));
        isi.setMinHeight(570);
        ScrollPane scroll = new ScrollPane(isi);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        BorderPane root = new BorderPane(scroll);
        root.setTop(header);
        tampilkan(root);
    }

    private TableView<Acara> tabelAcara(boolean admin, Mahasiswa mahasiswa) {
        TableView<Acara> tabel = new TableView<>();
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabel.setPlaceholder(new Label("Tidak ada acara yang sesuai."));
        tabel.setMinHeight(180);
        kolomTabel(tabel, "Nama acara", Acara::getNamaAcara);
        kolomTabel(tabel, "Lokasi", Acara::getRuangan);
        kolomTabel(tabel, "Tanggal", Acara::getTanggalTampil);
        kolomTabel(tabel, "Waktu", Acara::getJamTampil);
        if (admin) kolomTabel(tabel, "Peserta", a -> a.getJumlahPeserta() + "/" + a.getKuotaMax());
        kolomTabel(tabel, "Sisa kuota", a -> String.valueOf(a.getSisaKuota()));
        kolomTabel(tabel, "Status", a -> a.getStatus(mahasiswa == null ? null : mahasiswa.getId()));
        return tabel;
    }

    private TableView<Acara> tabelTiket() {
        TableView<Acara> tabel = new TableView<>();
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabel.setMinHeight(180);
        tabel.setPlaceholder(new Label("Kamu belum memiliki tiket."));
        kolomTabel(tabel, "Nama acara", Acara::getNamaAcara);
        kolomTabel(tabel, "Lokasi", Acara::getRuangan);
        kolomTabel(tabel, "Tanggal", Acara::getTanggalTampil);
        kolomTabel(tabel, "Waktu", Acara::getJamTampil);
        kolomTabel(tabel, "Status tiket", a -> a.sudahSelesai() ? "Selesai" : a.sudahMulai() ? "Berlangsung" : "Terdaftar");
        return tabel;
    }

    private <T> void kolomTabel(TableView<T> tabel, String judul, Function<T, String> nilai) {
        TableColumn<T, String> kolom = new TableColumn<>(judul);
        kolom.setCellValueFactory(data -> new ReadOnlyStringWrapper(nilai.apply(data.getValue())));
        // Kolom nama dan lokasi mendapat ruang lebih besar dari kolom status/angka.
        kolom.setPrefWidth(judul.startsWith("Nama") ? 230 : judul.equals("Lokasi") ? 170 : judul.equals("Waktu") ? 115 : 90);
        kolom.setMinWidth(judul.startsWith("Nama") ? 160 : judul.equals("Lokasi") ? 110 : judul.equals("Waktu") ? 105 : 76);
        if (judul.startsWith("Status")) {
            kolom.setCellFactory(c -> new TableCell<T, String>() {
                @Override protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(null);
                    if (empty || item == null) { setGraphic(null); return; }
                    Label badge = label(item, "status-pill");
                    badge.getStyleClass().add(item.equals("Tersedia") || item.equals("Terdaftar")
                        ? "status-open" : item.equals("Penuh") ? "status-full" : "status-neutral");
                    setGraphic(badge);
                }
            });
        }
        tabel.getColumns().add(kolom);
    }
    private void tampilkan(BorderPane root) {
        if (scene == null) {
            scene = new Scene(root, 1120, 740);
            scene.getStylesheets().add(css());
            stage.setScene(scene);
        } else scene.setRoot(root);
    }

    private String css() { return getClass().getResource("/style.css").toExternalForm(); }
    private Label label(String teks, String style) {
        Label l = new Label(teks);
        l.getStyleClass().add(style);
        l.setWrapText(true);
        return l;
    }
    private Button tombol(String teks, String style) {
        Button b = new Button(teks);
        b.getStyleClass().add(style);
        return b;
    }
    private TextField input(String prompt) {
        TextField t = new TextField(); t.setPromptText(prompt); return t;
    }
    private GridPane formGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(6);
        ColumnConstraints kolom = new ColumnConstraints();
        kolom.setHgrow(Priority.ALWAYS);
        kolom.setFillWidth(true);
        grid.getColumnConstraints().add(kolom);
        return grid;
    }

    private void tambahKolom(GridPane grid, int baris, String teks, Control field) {
        tambahKolom(grid, baris, 0, teks, field);
    }
    private void tambahKolom(GridPane grid, int baris, int kolom, String teks, Control field) {
        Label l = label(teks, "field-label");
        l.setLabelFor(field);
        field.setMaxWidth(Double.MAX_VALUE);
        grid.add(l, kolom, baris * 2);
        grid.add(field, kolom, baris * 2 + 1);
        GridPane.setMargin(field, new Insets(0, 0, 7, 0));
    }
    private VBox panel(Node... nodes) {
        VBox b = new VBox(12, nodes); b.getStyleClass().add("panel"); return b;
    }
    private VBox statistik(String judul, Label nilai) {
        VBox b = new VBox(7, label(judul, "muted"), nilai);
        b.getStyleClass().add("stat"); b.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(b, Priority.ALWAYS); b.setPrefWidth(200); return b;
    }
    private HBox baris(Node... nodes) {
        HBox b = new HBox(10, nodes); b.setAlignment(Pos.CENTER_LEFT); return b;
    }
    private Tab tab(String nama, Node isi) { Tab t = new Tab(nama, isi); t.setClosable(false); return t; }
    private TabPane tabs(Tab... isi) { return new TabPane(isi); }
    public void peringatan(String isi) { pesan(Alert.AlertType.WARNING, "Perhatian", isi); }
    public void error(String isi) { pesan(Alert.AlertType.ERROR, "Kesalahan", isi); }
    public void info(String isi) { pesan(Alert.AlertType.INFORMATION, "Informasi", isi); }
    public void pesan(Alert.AlertType jenis, String judul, String isi) {
        Alert alert = new Alert(jenis); alert.initOwner(stage); alert.setTitle(judul);
        alert.setHeaderText(null); alert.setContentText(isi);
        alert.getDialogPane().getStylesheets().add(css()); alert.showAndWait();
    }
    public boolean konfirmasi(String judul, String isi) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, isi, ButtonType.OK, ButtonType.CANCEL);
        alert.initOwner(stage); alert.setTitle(judul); alert.setHeaderText(judul);
        alert.getDialogPane().getStylesheets().add(css());
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    // Getter: Controller mengakses kontrol untuk memasang event handling.
    public Button getBtnMahasiswa() { return btnMahasiswa; }
    public Button getBtnPanitia() { return btnPanitia; }
    public Button getBtnKembali() { return btnKembali; }
    public Button getBtnMasuk() { return btnMasuk; }
    public Button getBtnLogin() { return btnLogin; }
    public Button getBtnKeluar() { return btnKeluar; }
    public Button getBtnDaftar() { return btnDaftar; }
    public Button getBtnDetail() { return btnDetail; }
    public Button getBtnBatal() { return btnBatal; }
    public Button getBtnPublikasi() { return btnPublikasi; }
    public Button getBtnPeserta() { return btnPeserta; }
    public Button getBtnHapus() { return btnHapus; }
    public TextField getNamaMahasiswa() { return namaMahasiswa; }
    public TextField getNpm() { return npm; }
    public TextField getIdPanitia() { return idPanitia; }
    public TextField getNamaAcara() { return namaAcara; }
    public ComboBox<String> getLokasi() { return lokasi; }
    public DatePicker getTanggal() { return tanggal; }
    public TextField getJamMulai() { return jamMulai; }
    public TextField getJamSelesai() { return jamSelesai; }
    public void bukaTabDaftarAcara() { tabPanitia.getSelectionModel().select(0); }
    public TextField getKuota() { return kuota; }
    public TextField getCariAcara() { return cariAcara; }
    public TextField getCariPeserta() { return cariPeserta; }
    public PasswordField getPassword() { return password; }
    public ComboBox<String> getProdi() { return prodi; }
    public TableView<Acara> getTabelAcara() { return tabelAcara; }
    public TableView<Acara> getTabelTiket() { return tabelTiket; }
    public TableView<Mahasiswa> getTabelPeserta() { return tabelPeserta; }
    public Label getJumlahTiket() { return jumlahTiket; }
    public Label getJumlahAcara() { return jumlahAcara; }
    public Label getJumlahTersedia() { return jumlahTersedia; }
    public Label getStatus() { return status; }
    public Label getTotalAcara() { return totalAcara; }
    public Label getTotalDaftar() { return totalDaftar; }
    public Label getTotalSisa() { return totalSisa; }
    public Dialog<ButtonType> getDialogPeserta() { return dialogPeserta; }
}
