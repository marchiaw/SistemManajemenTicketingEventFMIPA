package com.mycompany.manajemen_ticketing.model;

import java.util.ArrayList;

// Mahasiswa mewarisi atribut dan method dari Pengguna.
public class Mahasiswa extends Pengguna {
    private final String programStudi;

    public Mahasiswa(String nama, String id, String programStudi) {
        super(nama, id);
        this.programStudi = programStudi;
    }

    public String getProgramStudi() { return programStudi; }

    // Tiket diambil dari daftar peserta acara, bukan disimpan dua kali.
    public ArrayList<Acara> getTiketSaya(ArrayList<Acara> daftarAcara) {
        ArrayList<Acara> tiket = new ArrayList<>();
        for (Acara acara : daftarAcara) {
            if (acara.sudahTerdaftar(getId())) tiket.add(acara);
        }
        return tiket;
    }

    @Override
    public String tampilkanInfo() {
        return "Nama Mahasiswa : " + getNama() + "\nNPM            : " + getId()
            + "\nProgram Studi  : " + programStudi;
    }
}
