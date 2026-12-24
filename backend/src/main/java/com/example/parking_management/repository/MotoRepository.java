package com.example.parking_management.repository;

import com.example.parking_management.model.moto.Moto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MotoRepository extends JpaRepository<Moto, Long> {

    // D53(7): la placa solo se repite entre motos activas de clientes activos; la de una moto o un cliente de baja
    // se reutiliza.
    @Query("select m from Moto m join fetch m.cliente c"
            + " where m.placa = :placa and m.fechaBaja is null and c.fechaBaja is null")
    List<Moto> activasConPlaca(@Param("placa") String placa);

    // Las motos del cliente, también las de baja: la cuenta cobra sus ciclos hasta la baja (RF-04).
    @Query("select m from Moto m join fetch m.cliente where m.cliente.id = :idCliente")
    List<Moto> findByClienteId(@Param("idCliente") Long idCliente);

    // El cuaderno: todas las motos con su cliente y sus planes en una consulta, sin una más por moto (RNF-24).
    @Query("select distinct m from Moto m join fetch m.cliente left join fetch m.planes")
    List<Moto> todasConSusPlanes();
}
