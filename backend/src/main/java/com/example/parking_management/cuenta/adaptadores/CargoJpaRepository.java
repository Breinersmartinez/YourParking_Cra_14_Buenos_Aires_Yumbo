package com.example.parking_management.cuenta.adaptadores;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

interface CargoJpaRepository extends JpaRepository<CargoJpa, Long> {

    @Query("select c from CargoJpa c where c.idMoto in (select m.id from Moto m where m.cliente.id = :idCliente)"
            + " order by c.fecha desc, c.id desc")
    List<CargoJpa> delCliente(@Param("idCliente") Long idCliente);
}
