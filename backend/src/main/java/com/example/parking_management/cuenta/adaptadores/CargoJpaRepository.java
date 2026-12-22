package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.cuenta.dominio.TipoDeCargo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

interface CargoJpaRepository extends JpaRepository<CargoJpa, Long> {

    @Query("select c from CargoJpa c where c.idMoto in (select m.id from Moto m where m.cliente.id = :idCliente)"
            + " order by c.fecha desc, c.id desc")
    List<CargoJpa> delCliente(@Param("idCliente") Long idCliente);

    @Query("select count(c) > 0 from CargoJpa c where c.idMoto = :idMoto and c.fechaAnulacion is null"
            + " and c.fecha >= :desde and c.fecha < :hasta")
    boolean haySinAnularDeLaMoto(@Param("idMoto") Long idMoto, @Param("desde") LocalDate desde,
                                 @Param("hasta") LocalDate hasta);

    @Query("select count(c) > 0 from CargoJpa c where c.tipo = :tipo and c.fechaAnulacion is null"
            + " and c.fecha >= :desde and c.fecha < :hasta")
    boolean haySinAnularDeUnTipo(@Param("tipo") TipoDeCargo tipo, @Param("desde") LocalDate desde,
                                 @Param("hasta") LocalDate hasta);
}
