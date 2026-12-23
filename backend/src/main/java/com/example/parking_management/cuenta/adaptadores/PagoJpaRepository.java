package com.example.parking_management.cuenta.adaptadores;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Consultas de la tabla PAGO para RepositorioDePagosJpa: los pagos de un cliente, del más nuevo al más viejo, anulados
// incluidos; quien los usa decide qué cuenta (RN-10).
interface PagoJpaRepository extends JpaRepository<PagoJpa, Long> {

    List<PagoJpa> findByIdClienteOrderByFechaDescIdDesc(Long idCliente);
}
