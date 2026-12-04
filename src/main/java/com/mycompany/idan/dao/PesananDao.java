package com.mycompany.idan.dao;

import java.util.List;

import com.mycompany.idan.model.Pelanggan;
import com.mycompany.idan.model.Pesanan;

public interface PesananDao {

    /** Data pelanggan milik akun tertentu, atau null kalau belum pernah memesan. */
    Pelanggan cariPelangganByAkunId(Long akunId);

    /**
     * Menyimpan pesanan beserta layanannya. Kalau pelanggannya belum
     * tersimpan, ikut disimpan; kalau sudah, datanya diperbarui.
     */
    Pesanan simpanPesanan(Pesanan pesanan);

    /** Semua pesanan milik akun tertentu, yang terbaru di atas. */
    List<Pesanan> cariPesananByAkunId(Long akunId);
}
