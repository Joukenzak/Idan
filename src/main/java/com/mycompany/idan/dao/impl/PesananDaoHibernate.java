package com.mycompany.idan.dao.impl;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.mycompany.idan.dao.PesananDao;
import com.mycompany.idan.model.Pelanggan;
import com.mycompany.idan.model.Pesanan;

@Repository
@Transactional
public class PesananDaoHibernate implements PesananDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    @Transactional(readOnly = true)
    public Pelanggan cariPelangganByAkunId(Long akunId) {
        List<Pelanggan> hasil = em.createQuery(
                "SELECT p FROM Pelanggan p WHERE p.akun.id = :akunId",
                Pelanggan.class)
                .setParameter("akunId", akunId)
                .setMaxResults(1)
                .getResultList();
        return hasil.isEmpty() ? null : hasil.get(0);
    }

    @Override
    public Pesanan simpanPesanan(Pesanan pesanan) {
        Pelanggan pelanggan = pesanan.getPelanggan();

        if (pelanggan.getId() == null) {
            em.persist(pelanggan);              // pelanggan baru
        } else {
            pelanggan = em.merge(pelanggan);    // perbarui data pelanggan lama
        }

        pesanan.setPelanggan(pelanggan);
        em.persist(pesanan);                    // layanan ikut tersimpan (cascade)
        return pesanan;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pesanan> cariPesananByAkunId(Long akunId) {
        return em.createQuery(
                "SELECT DISTINCT p FROM Pesanan p "
                + "JOIN FETCH p.pelanggan "
                + "LEFT JOIN FETCH p.daftarLayanan "
                + "WHERE p.pelanggan.akun.id = :akunId "
                + "ORDER BY p.id DESC",
                Pesanan.class)
                .setParameter("akunId", akunId)
                .getResultList();
    }
}
