package com.example.parking_management.cuenta.dominio;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// Por dónde pide el caso de uso los pagos y si la persona o el canal del pago siguen activos, sin saber de JPA
// (RNF-23). Los pagos se guardan sin borrarse nunca (RN-10).
public interface RepositorioDePagos {

    // Los pagos del cliente, anulados incluidos, del más nuevo al más viejo.
    List<Pago> pagosDelCliente(Long idCliente);

    // Los de todos los clientes, anulados incluidos, por cliente y en una sola lectura (RNF-24).
    Map<Long, List<Pago>> pagosPorCliente();

    // RF-27: los pagos con fecha en ese mes, anulados incluidos, con quién recibió el dinero.
    List<PagoRecibido> recibidosEn(YearMonth mes);

    // Vacío si la persona no existe; falso si ya no recibe pagos (D59(2)).
    Optional<Boolean> receptorActivo(Long idReceptor);

    // Vacío si el canal no existe; falso si está desactivado.
    Optional<Boolean> canalActivo(Long idCanal);

    // RN-10: anota quién, cuándo y por qué solo si el pago sigue sin anular; falso si otra petición ya lo anuló
    // (RNF-25).
    boolean anular(Long idPago, String motivo);

    // Una sola transacción (RNF-25); quién lo registró lo pone la auditoría con el usuario de la sesión (RF-27).
    void guardar(PagoNuevo pago);
}
