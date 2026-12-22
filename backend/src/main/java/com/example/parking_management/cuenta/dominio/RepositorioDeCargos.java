package com.example.parking_management.cuenta.dominio;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

// Por dónde piden los casos de uso los planes, la fecha de inicio y los cargos, sin saber de JPA: así los casos
// dorados corren sin Spring ni base, como con los precios (RNF-23, D32). Los cargos se guardan sin borrarse nunca
// (RN-10).
public interface RepositorioDeCargos {

    boolean existeElCliente(Long idCliente);

    // D58(8): «Usar la app desde el»; vacía mientras el ADMIN no la ponga.
    Optional<LocalDate> cuentaDesde();

    void ponerCuentaDesde(LocalDate fecha);

    // Todas las motos del cliente, también las de baja: sus ciclos hasta la baja se cobran (RF-04, CD-30).
    List<MotoACobrar> motosDelCliente(Long idCliente);

    // Los cargos de las motos del cliente, anulados incluidos.
    List<Cargo> cargosDelCliente(Long idCliente);

    // Todos o ninguno: si uno repite un cargo que ya hay, no se guarda ninguno y lanza CargoRepetidoException.
    void guardar(List<CargoNuevo> cargos);
}
