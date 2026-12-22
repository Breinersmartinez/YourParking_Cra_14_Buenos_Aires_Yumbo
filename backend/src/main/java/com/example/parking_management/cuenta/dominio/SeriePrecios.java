package com.example.parking_management.cuenta.dominio;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

// Historia de los precios de un concepto o del precio propio de una moto, y las reglas de 4.2 de la spec
// 03-precios-tarifas: qué precio rige un día, y si se puede poner, anular o corregir otro. «Hoy» sale del reloj de
// America/Bogota (RN-14). No guarda nada ni conoce a las motos: eso es de los casos de uso y los adaptadores.
public final class SeriePrecios {

    private final List<Precio> todas;
    private final List<Precio> sinAnular;
    private final Clock reloj;

    public SeriePrecios(List<Precio> filas, Clock reloj) {
        this.todas = List.copyOf(filas);
        this.sinAnular = filas.stream().filter(f -> !f.anulado()).sorted(Comparator.comparing(Precio::desde)).toList();
        this.reloj = reloj;
    }

    public LocalDate hoy() {
        return LocalDate.now(reloj);
    }

    // RN-09: rige la fila sin anular de mayor DESDE que no pase de ese día; antes de la primera no hay valor.
    public Optional<Precio> vigenteEn(LocalDate dia) {
        return sinAnular.stream().filter(f -> !f.desde().isAfter(dia)).reduce((anterior, siguiente) -> siguiente);
    }

    public Optional<Precio> vigente() {
        return vigenteEn(hoy());
    }

    public List<Precio> programados() {
        LocalDate hoy = hoy();
        return sinAnular.stream().filter(f -> f.desde().isAfter(hoy)).toList();
    }

    public List<Precio> anteriores() {
        return vigente().map(v -> sinAnular.stream().filter(f -> f.desde().isBefore(v.desde())).toList())
                .orElse(List.of());
    }

    // Un precio rige hasta antes de que empiece el siguiente sin anular; el último, sin fin.
    public Optional<LocalDate> siguienteDesde(Precio fila) {
        return sinAnular.stream().map(Precio::desde).filter(d -> d.isAfter(fila.desde())).findFirst();
    }

    public Optional<Precio> fila(Long id) {
        return todas.stream().filter(f -> id.equals(f.id())).findFirst();
    }

    // D53(3): el primer precio puede empezar antes de hoy; los siguientes rigen desde hoy o después y no comparten
    // fecha con otro sin anular. D57(6): con un cambio programado sin anular no se pone otro, se anula y se pone el nuevo.
    public void validarAlta(LocalDate desde) {
        if (sinAnular.isEmpty()) {
            return;
        }
        if (!programados().isEmpty()) {
            throw new PrecioNoPermitidoException("Hay un cambio programado: anúlelo antes de poner otro precio.", "desde");
        }
        if (desde.isBefore(hoy())) {
            throw new PrecioNoPermitidoException("La fecha no puede ser anterior a hoy.", "desde");
        }
        if (sinAnular.stream().anyMatch(f -> f.desde().equals(desde))) {
            throw new PrecioNoPermitidoException("Ya hay un precio desde esa fecha.", "desde");
        }
    }

    // D57(2): solo se anula lo que todavía no rige; lo que ya rige se corrige.
    public void validarAnulacion(Precio fila) {
        if (fila.anulado()) {
            throw new PrecioNoPermitidoException("El precio ya está anulado.", null);
        }
        if (!fila.desde().isAfter(hoy())) {
            throw new PrecioNoPermitidoException("Un precio que ya rige no se anula: se corrige.", null);
        }
    }

    // D57(2), D54(1): corregir anula la fila y crea otra con la misma fecha, sin la regla de «hoy o después»; un
    // precio que no rige todavía se anula y se pone de nuevo.
    public void validarCorreccion(Precio fila) {
        if (fila.anulado()) {
            throw new PrecioNoPermitidoException("El precio ya está anulado.", null);
        }
        if (fila.desde().isAfter(hoy())) {
            throw new PrecioNoPermitidoException("Un precio que no rige todavía se anula y se pone de nuevo.", null);
        }
    }
}
