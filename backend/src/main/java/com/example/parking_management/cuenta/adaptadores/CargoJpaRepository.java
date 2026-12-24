package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.cuenta.dominio.TipoDeCargo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// Consultas de la tabla CARGO para RepositorioDeCargosJpa: los cargos del cliente, del más nuevo al más viejo, y si
// hay cargos sin anular en una vigencia, que es la guarda de corrección (D54(1), D57(2), D58(1)). El choque por un
// cargo repetido no se traduce aquí, sino en el adaptador (RNF-25). Anular es una sola sentencia que solo toca la
// fila sin anular: dos peticiones a la vez no reescriben quién ni cuándo.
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

    // Solo toca la fila sin anular: si dos anulan a la vez, el segundo recibe 0 (RN-10). La petición comparte la
    // sesión JPA (open-in-view), así que se limpia para que la cuenta que responde se lea ya con la anulación.
    @Modifying(clearAutomatically = true)
    @Query("update CargoJpa c set c.fechaAnulacion = :el, c.anuladoPor = :por, c.motivoAnulacion = :motivo"
            + " where c.id = :id and c.fechaAnulacion is null")
    int anular(@Param("id") Long id, @Param("el") LocalDateTime el, @Param("por") String por,
               @Param("motivo") String motivo);
}
