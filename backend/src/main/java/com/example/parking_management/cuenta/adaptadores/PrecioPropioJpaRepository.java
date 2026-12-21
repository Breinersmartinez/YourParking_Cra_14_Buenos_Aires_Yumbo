package com.example.parking_management.cuenta.adaptadores;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface PrecioPropioJpaRepository extends JpaRepository<PrecioPropioJpa, Long> {

    List<PrecioPropioJpa> findByIdMoto(Long idMoto);
}
