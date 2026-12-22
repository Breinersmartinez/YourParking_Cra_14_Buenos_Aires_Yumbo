package com.example.parking_management.cuenta.casosdeuso;

import com.example.parking_management.cuenta.dominio.Concepto;
import com.example.parking_management.cuenta.dominio.FilasDePrecios;
import com.example.parking_management.cuenta.dominio.Precio;
import com.example.parking_management.cuenta.dominio.RepositorioDeCargos;
import com.example.parking_management.cuenta.dominio.RepositorioDePrecios;
import com.example.parking_management.cuenta.dominio.SeriePrecios;
import com.example.parking_management.exception.ConflictoException;
import com.example.parking_management.exception.NoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

// Ver, poner, anular y corregir precios de un concepto o de una moto (RF-16, RF-17), con las reglas de SeriePrecios.
// Corregir anula y crea en una sola transacción: o pasan las dos cosas o ninguna (D57(2), D54(1)). No sabe de HTTP ni
// de permisos, y no genera cargos (I4).
@Service
public class CambiosDePrecios {

    public record SerieDeConcepto(Concepto concepto, SeriePrecios serie) {
    }

    private final RepositorioDePrecios precios;
    private final RepositorioDeCargos cargos;
    private final Clock reloj;

    public CambiosDePrecios(RepositorioDePrecios precios, RepositorioDeCargos cargos, Clock reloj) {
        this.precios = precios;
        this.cargos = cargos;
        this.reloj = reloj;
    }

    @Transactional(readOnly = true)
    public List<SerieDeConcepto> verConceptos() {
        return Arrays.stream(Concepto.values()).map(c -> new SerieDeConcepto(c, serie(precios.deConcepto(c)))).toList();
    }

    @Transactional
    public SerieDeConcepto ponerEnConcepto(Concepto concepto, BigDecimal valor, LocalDate desde) {
        return new SerieDeConcepto(concepto, poner(precios.deConcepto(concepto), valor, desde));
    }

    @Transactional
    public SerieDeConcepto anularDeConcepto(Long idPrecio) {
        Concepto concepto = conceptoDelPrecio(idPrecio);
        return new SerieDeConcepto(concepto, anular(precios.deConcepto(concepto), idPrecio));
    }

    @Transactional
    public SerieDeConcepto corregirDeConcepto(Long idPrecio, BigDecimal valor) {
        Concepto concepto = conceptoDelPrecio(idPrecio);
        return new SerieDeConcepto(concepto,
                corregir(precios.deConcepto(concepto), idPrecio, valor, concepto == Concepto.MENSUALIDAD));
    }

    @Transactional(readOnly = true)
    public SeriePrecios verDeMoto(Long idMoto) {
        return serie(deMoto(idMoto));
    }

    @Transactional
    public SeriePrecios ponerEnMoto(Long idMoto, BigDecimal valor, LocalDate desde) {
        return poner(deMotoParaTocar(idMoto), valor, desde);
    }

    @Transactional
    public SeriePrecios anularDeMoto(Long idMoto, Long idPrecio) {
        return anular(deMotoParaTocar(idMoto), idPrecio);
    }

    @Transactional
    public SeriePrecios corregirDeMoto(Long idMoto, Long idPrecio, BigDecimal valor) {
        return corregir(deMotoParaTocar(idMoto), idPrecio, valor, false);
    }

    private SeriePrecios poner(FilasDePrecios filas, BigDecimal valor, LocalDate desde) {
        serie(filas).validarAlta(desde);
        filas.agregar(valor, desde);
        return serie(filas);
    }

    private SeriePrecios anular(FilasDePrecios filas, Long idPrecio) {
        SeriePrecios antes = serie(filas);
        antes.validarAnulacion(buscar(antes, idPrecio));
        filas.anular(idPrecio);
        return serie(filas);
    }

    // D54(1): la fila nueva conserva la fecha de la corregida y no pasa por la regla de «hoy o después». D58(1): una
    // mensualidad con cargos sin anular en su vigencia no se corrige (CD-31); el día de cliente y el precio propio
    // llegan con sus cargos en I7.
    private SeriePrecios corregir(FilasDePrecios filas, Long idPrecio, BigDecimal valor, boolean cobraCargos) {
        SeriePrecios antes = serie(filas);
        Precio fila = buscar(antes, idPrecio);
        antes.validarCorreccion(fila);
        if (cobraCargos && cargos.hayCargosSinAnularDeMensualidad(fila.desde(), antes.siguienteDesde(fila).orElse(null))) {
            throw new ConflictoException("Ya hay mensualidades anotadas con este precio: no se corrige. Ponga un precio nuevo.");
        }
        filas.anular(idPrecio);
        filas.agregar(valor, fila.desde());
        return serie(filas);
    }

    private static Precio buscar(SeriePrecios serie, Long idPrecio) {
        return serie.fila(idPrecio).orElseThrow(() -> new NoEncontradoException("No existe ese precio."));
    }

    private SeriePrecios serie(FilasDePrecios filas) {
        return new SeriePrecios(filas.filas(), reloj);
    }

    private Concepto conceptoDelPrecio(Long idPrecio) {
        return precios.conceptoDelPrecio(idPrecio).orElseThrow(() -> new NoEncontradoException("No existe ese precio."));
    }

    private FilasDePrecios deMoto(Long idMoto) {
        return precios.deMoto(idMoto).orElseThrow(() -> new NoEncontradoException("No existe esa moto."));
    }

    // D54(2): de baja la moto o su cliente, el precio propio queda como estaba.
    private FilasDePrecios deMotoParaTocar(Long idMoto) {
        FilasDePrecios filas = deMoto(idMoto);
        if (precios.motoDeBaja(idMoto)) {
            throw new ConflictoException("Está de baja: el precio propio no se cambia.");
        }
        return filas;
    }
}
