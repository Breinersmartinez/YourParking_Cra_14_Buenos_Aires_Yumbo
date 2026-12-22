package com.example.parking_management.repository;

import com.example.parking_management.model.canal.CanalTransferencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CanalTransferenciaRepository extends JpaRepository<CanalTransferencia, Long> {

    List<CanalTransferencia> findAllByOrderByActivoDescNombreAsc();

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
