package com.example.parking_management.cuenta.adaptadores;

import com.example.parking_management.cuenta.casosdeuso.LibroDeCuenta;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

// Cuenta del cliente y cuaderno con el módulo CARGOS, el pago y lo recaudado con PAGOS y la fecha de inicio con
// CONFIGURACION (D58(9), D58(11), D62(6)); anular pide ELIMINAR en CARGOS o en PAGOS (RN-10). La fecha no sale en la
// ruta pública del negocio (CS-11); la cuenta y el cuaderno la traen porque el OPERATOR no tiene CONFIGURACION y debe
// ver el aviso.
@RestController
public class CuentaController {

    private final LibroDeCuenta libro;

    public CuentaController(LibroDeCuenta libro) {
        this.libro = libro;
    }

    @GetMapping("/api/clientes/{id}/cuenta")
    @PreAuthorize("@permisos.puede(authentication, 'CARGOS', 'VER')")
    public ResponseEntity<CuentaResponse> ver(@PathVariable Long id) {
        return ResponseEntity.ok(CuentaResponse.de(libro.cuentaDe(id)));
    }

    // RF-06: responde la cuenta ya con el pago, para que la pantalla no la pida otra vez.
    @PostMapping("/api/clientes/{id}/pagos")
    @PreAuthorize("@permisos.puede(authentication, 'PAGOS', 'CREAR')")
    public ResponseEntity<CuentaResponse> registrarPago(@PathVariable Long id,
                                                        @Valid @RequestBody PagoRequest request) {
        LibroDeCuenta.Cuenta cuenta = libro.registrarPago(request.paraCliente(id));
        return ResponseEntity.status(HttpStatus.CREATED).body(CuentaResponse.de(cuenta));
    }

    @PostMapping("/api/clientes/{id}/cargos/{idCargo}/anulacion")
    @PreAuthorize("@permisos.puede(authentication, 'CARGOS', 'ELIMINAR')")
    public ResponseEntity<CuentaResponse> anularMensualidad(@PathVariable Long id, @PathVariable Long idCargo,
                                                            @Valid @RequestBody AnulacionRequest request) {
        return ResponseEntity.ok(CuentaResponse.de(libro.anularMensualidad(id, idCargo, request.getMotivo())));
    }

    @PostMapping("/api/clientes/{id}/pagos/{idPago}/anulacion")
    @PreAuthorize("@permisos.puede(authentication, 'PAGOS', 'ELIMINAR')")
    public ResponseEntity<CuentaResponse> anularPago(@PathVariable Long id, @PathVariable Long idPago,
                                                     @Valid @RequestBody AnulacionRequest request) {
        return ResponseEntity.ok(CuentaResponse.de(libro.anularPago(id, idPago, request.getMotivo())));
    }

    // RF-09: abrir el cuaderno genera lo omitido de todos los clientes (RF-05, CD-22).
    @GetMapping("/api/cuaderno")
    @PreAuthorize("@permisos.puede(authentication, 'CARGOS', 'VER')")
    public ResponseEntity<CuadernoResponse> cuaderno() {
        return ResponseEntity.ok(CuadernoResponse.de(libro.cuaderno()));
    }

    @GetMapping("/api/pagos/recaudado")
    @PreAuthorize("@permisos.puede(authentication, 'PAGOS', 'VER')")
    public ResponseEntity<RecaudadoResponse> recaudado(@Valid RecaudadoRequest request) {
        return ResponseEntity.ok(RecaudadoResponse.de(libro.recaudado(request.elMes())));
    }

    // D64(4): el alta la lee para mostrar «Primer pago» solo con la fecha puesta; quien ve el cuaderno ya la conoce.
    @GetMapping("/api/negocio/cuenta-desde")
    @PreAuthorize("@permisos.puede(authentication, 'CARGOS', 'VER')")
    public ResponseEntity<CuentaDesdeResponse> verFecha() {
        return ResponseEntity.ok(new CuentaDesdeResponse(libro.fechaDeInicio().orElse(null)));
    }

    @PutMapping("/api/negocio/cuenta-desde")
    @PreAuthorize("@permisos.puede(authentication, 'CONFIGURACION', 'ACTUALIZAR')")
    public ResponseEntity<CuentaDesdeResponse> ponerFecha(@Valid @RequestBody CuentaDesdeRequest request) {
        return ResponseEntity.ok(new CuentaDesdeResponse(libro.ponerFechaDeInicio(request.getCuentaDesde())));
    }

    @GetMapping("/api/negocio/umbral-atraso")
    @PreAuthorize("@permisos.puede(authentication, 'CONFIGURACION', 'VER')")
    public ResponseEntity<UmbralDeAtrasoResponse> verUmbral() {
        return ResponseEntity.ok(new UmbralDeAtrasoResponse(libro.umbralDeAtraso()));
    }

    @PutMapping("/api/negocio/umbral-atraso")
    @PreAuthorize("@permisos.puede(authentication, 'CONFIGURACION', 'ACTUALIZAR')")
    public ResponseEntity<UmbralDeAtrasoResponse> ponerUmbral(@Valid @RequestBody UmbralDeAtrasoRequest request) {
        return ResponseEntity.ok(new UmbralDeAtrasoResponse(libro.ponerUmbralDeAtraso(request.getUmbral())));
    }
}
