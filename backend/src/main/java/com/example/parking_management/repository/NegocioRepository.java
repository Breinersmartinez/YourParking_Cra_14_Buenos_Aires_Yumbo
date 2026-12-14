package com.example.parking_management.repository;

import com.example.parking_management.model.negocio.Negocio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NegocioRepository extends JpaRepository<Negocio, Integer> {
}
