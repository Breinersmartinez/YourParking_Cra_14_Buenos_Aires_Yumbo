package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.cuenta.dominio.Concepto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface PrecioJpaRepository extends JpaRepository<PrecioJpa, Long> {

    List<PrecioJpa> findByConcepto(Concepto concepto);
}
