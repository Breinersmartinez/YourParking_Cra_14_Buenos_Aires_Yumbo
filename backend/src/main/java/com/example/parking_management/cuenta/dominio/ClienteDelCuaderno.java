package com.example.parking_management.cuenta.dominio;

import java.time.LocalDate;
import java.util.List;

// Lo que el cuaderno necesita de un cliente: su alias, su baja (nula si está activo), sus motos con sus planes y sus
// cargos y pagos, anulados incluidos (RF-09). Lo arma el caso de uso con lecturas de una vez (RNF-24); aquí no se
// calcula nada.
public record ClienteDelCuaderno(Long idCliente, String alias, LocalDate baja, List<MotoACobrar> motos,
                                 List<Cargo> cargos, List<Pago> pagos) {
}
