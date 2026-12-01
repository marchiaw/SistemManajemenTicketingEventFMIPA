package com.mycompany.manajemen_ticketing.model;

public class Panitia extends Pengguna {
    private String jabatanOrganisasi;

    public Panitia(String nama, String id, String jabatanOrganisasi) {
        super(nama, id);
        this.jabatanOrganisasi = jabatanOrganisasi;
    }

    @Override
    public String tampilkanInfo() {
        return "Nama Panitia : " + getNama() + "\nID Panitia   : " + getId()
            + "\nJabatan      : " + jabatanOrganisasi;
    }
}
