package com.example.parking_management.repository;

import com.example.parking_management.model.receptor.Receptor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReceptorRepository extends JpaRepository<Receptor, Long> {

    List<Receptor> findAllByOrderByActivoDescNombreAsc();

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
