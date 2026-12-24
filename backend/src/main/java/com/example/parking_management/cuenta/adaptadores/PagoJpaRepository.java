package com.example.parking_management.cuenta.adaptadores;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// Consultas de la tabla PAGO para RepositorioDePagosJpa: los pagos de un cliente, del más nuevo al más viejo, y los de
// unas fechas, anulados incluidos; quien los usa decide qué cuenta (RN-10). Anular es una sola sentencia que solo toca
// la fila sin anular (RNF-25).
interface PagoJpaRepository extends JpaRepository<PagoJpa, Long> {

    List<PagoJpa> findByIdClienteOrderByFechaDescIdDesc(Long idCliente);

    List<PagoJpa> findByFechaBetween(LocalDate desde, LocalDate hasta);

    // Solo toca la fila sin anular: si dos anulan a la vez, el segundo recibe 0 (RN-10). La petición comparte la
    // sesión JPA (open-in-view), así que se limpia para que la cuenta que responde se lea ya con la anulación.
    @Modifying(clearAutomatically = true)
    @Query("update PagoJpa p set p.fechaAnulacion = :el, p.anuladoPor = :por, p.motivoAnulacion = :motivo"
            + " where p.id = :id and p.fechaAnulacion is null")
    int anular(@Param("id") Long id, @Param("el") LocalDateTime el, @Param("por") String por,
               @Param("motivo") String motivo);
}
