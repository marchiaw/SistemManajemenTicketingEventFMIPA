# Manajemen Ticketing FMIPA — MVC, Jadwal, dan Penyimpanan TXT

Aplikasi desktop JavaFX untuk publikasi acara kampus, pendaftaran mahasiswa, dan pengelolaan peserta. Versi terminal dengan Scanner tetap tersedia. Model, View, dan Controller tetap terpisah.

## Menjalankan di NetBeans

1. Ekstrak ZIP. Buka folder `manajemen_ticketing` yang berisi `pom.xml` melalui File > Open Project.
2. Gunakan JDK 26 dan JavaFX 26, sesuai versi project sebelumnya. Maven perlu mengunduh dependensi jika belum tersedia.
3. Klik kanan project > Clean and Build, lalu Run Project (konfigurasi `javafx:run`).
4. ID panitia: `12345`. Password: `admin123`.
5. Untuk versi terminal, buka `MainTicketing.java` lalu Run File. Jangan menjalankan terminal dan GUI secara bersamaan pada file data yang sama.

## Data permanen

File dibuat otomatis setelah pertama kali mahasiswa masuk atau acara dipublikasikan:

- Windows: `%USERPROFILE%\TicketingFMIPA\data_ticketing.txt`
- Linux/macOS: `~/TicketingFMIPA/data_ticketing.txt`

Data awal kosong agar tidak ada acara contoh dengan jadwal palsu. Data versi lama (ArrayList) yang telah hilang saat aplikasi ditutup tidak dapat dipulihkan otomatis. Jangan mengedit file data secara manual. Untuk membuat cadangan, tutup aplikasi dan salin file TXT. Jika ingin memulai data kosong, tutup aplikasi dan pindahkan file tersebut ke folder cadangan; jangan menghapusnya jika data masih diperlukan. File menyimpan identitas mahasiswa dalam teks biasa, jadi jangan bagikan file data pribadi. Satu pengguna aplikasi pada satu waktu; versi ini bukan aplikasi server multiuser.

## Jadwal dan validasi

- Form panitia: nama, lokasi, tanggal, kuota, jam mulai dan selesai (HH:mm, 24 jam). Jadwal mulai harus di masa depan; satu acara berlangsung dalam satu hari.
- Acara dengan ruangan dan tanggal sama tidak boleh memiliki rentang waktu tumpang tindih. Jam akhir tepat sama dengan jam mulai acara berikutnya diizinkan. Acara berulang pada tanggal berbeda diperbolehkan.
- Dropdown lokasi bisa diisi nama baru dan menawarkan nama lokasi acara yang tersimpan. Sistem menormalkan kapital, spasi, tanda baca, GIK/Gedung Ilmu Komputer dan L/Lantai sebelum membandingkan. Tidak semua alias ruangan dapat dikenali; gunakan pilihan yang tersedia.
- Mahasiswa tidak bisa mendapat tiket ganda, mendaftar jika kuota penuh, mendaftar ke jadwal yang bentrok, atau mendaftar/membatalkan setelah acara dimulai. Riwayat tiket tetap tersimpan.
- Status acara dihitung saat tabel dimuat/diperbarui. Jika aplikasi dibiarkan terbuka sampai jadwal berubah, masuk kembali untuk memperbarui tampilan; validasi tindakan selalu memeriksa waktu saat ini.
- Akun dan data lokal untuk demonstrasi tugas, bukan autentikasi produksi.

## Struktur utama

- `model/`: Pengguna, Mahasiswa, Panitia, Acara, TicketingService, PenyimpananData.
- `view/TicketingView.java`: tampilan JavaFX.
- `controller/TicketingController.java`: event handling dan penghubung model dengan view.
- `MainGUI.java`: titik masuk GUI. `MainTicketing.java`: titik masuk terminal.
- `src/main/resources/style.css`: tema tampilan.
- `tests/UjiAlur.java`: pengujian model dengan file sementara, tidak mengubah data asli.

## Skenario uji di GUI

Pilih tanggal di masa depan, misalnya besok.

1. Panitia: buat Seminar Java, GIK L 1 C, pukul 09:00–11:00, kuota 2.
2. Buat acara kedua di Gedung Ilmu Komputer Lantai 1 C pada 10:00–12:00. Harus ditolak.
3. Buat acara ketiga di Aula FMIPA pada 10:00–12:00. Harus diterima.
4. Buat acara keempat di GIK L 1 C pada 11:00–13:00. Harus diterima.
5. Mahasiswa masuk dengan NPM dan identitas yang valid. Daftar Seminar Java, kemudian coba daftar acara ketiga. Harus ditolak karena jadwal bentrok.
6. Tutup aplikasi seluruhnya, jalankan lagi, lalu masuk menggunakan identitas yang sama. Tiket harus tersedia. Panitia juga harus melihat peserta dan kuota yang benar.
7. Batalkan tiket sebelum acara dimulai, tutup dan buka kembali. Tiket hilang dan kuota kembali.
8. Uji kolom kosong, kuota huruf, jam salah, dan tanggal lampau.

## Pengujian yang telah dilakukan

43 pemeriksaan model dengan JDK 21 berhasil (lihat `tests/hasil_uji.txt`). Versi terminal juga diuji dalam dua proses Java terpisah: acara dan pendaftaran yang dibuat pada proses pertama berhasil dibaca pada proses kedua. Konfigurasi project tetap JDK 26/JavaFX 26. GUI belum dapat dikompilasi atau dijalankan di lingkungan pengujian karena JDK 26 dan pustaka JavaFX tidak tersedia. Lakukan skenario GUI di atas pada NetBeans sebelum pengumpulan.
