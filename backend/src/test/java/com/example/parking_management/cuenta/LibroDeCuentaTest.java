package com.example.parking_management.cuenta;

import com.example.parking_management.cuenta.casosdeuso.LibroDeCuenta;
import com.example.parking_management.cuenta.dominio.Anulacion;
import com.example.parking_management.cuenta.dominio.Cargo;
import com.example.parking_management.cuenta.dominio.CargoNuevo;
import com.example.parking_management.cuenta.dominio.CargoRepetidoException;
import com.example.parking_management.cuenta.dominio.ClienteDelCuaderno;
import com.example.parking_management.cuenta.dominio.Concepto;
import com.example.parking_management.cuenta.dominio.FilasDePrecios;
import com.example.parking_management.cuenta.dominio.MotoACobrar;
import com.example.parking_management.cuenta.dominio.Pago;
import com.example.parking_management.cuenta.dominio.PagoNuevo;
import com.example.parking_management.cuenta.dominio.PagoRecibido;
import com.example.parking_management.cuenta.dominio.PlanDeMoto;
import com.example.parking_management.cuenta.dominio.Precio;
import com.example.parking_management.cuenta.dominio.RepositorioDeCargos;
import com.example.parking_management.cuenta.dominio.RepositorioDePagos;
import com.example.parking_management.cuenta.dominio.RepositorioDePrecios;
import com.example.parking_management.cuenta.dominio.TipoDeCargo;
import com.example.parking_management.exception.ConflictoException;
import com.example.parking_management.exception.NoEncontradoException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// El caso de uso de la cuenta y del cuaderno sobre repositorios en memoria, sin Spring ni base: genera lo omitido una
// sola vez y, si otra petición se le adelanta (RNF-25), relee y no duplica (CD-22). «Hoy» es el 12-nov-2026 de Bogotá.
class LibroDeCuentaTest {

    private final RelojAdelantable reloj = new RelojAdelantable("2026-11-12T10:00:00");

    private static class CargosEnMemoria implements RepositorioDeCargos {
        Optional<LocalDate> inicio = Optional.of(LocalDate.parse("2026-09-01"));
        final List<Cargo> guardados = new ArrayList<>();
        List<CargoNuevo> competencia = List.of();
        boolean otroAnula;
        int intentosDeGuardar;
        int umbral = 5;

        @Override
        public boolean existeElCliente(Long idCliente) {
            return idCliente == 1L;
        }

        @Override
        public Optional<LocalDate> cuentaDesde() {
            return inicio;
        }

        @Override
        public void ponerCuentaDesde(LocalDate fecha) {
            inicio = Optional.of(fecha);
        }

        @Override
        public List<MotoACobrar> motosDelCliente(Long idCliente) {
            return List.of(new MotoACobrar(7L, "ABC12D", "AKT negra",
                    List.of(new PlanDeMoto(LocalDate.parse("2026-01-09"), true)), null));
        }

        @Override
        public List<Cargo> cargosDelCliente(Long idCliente) {
            return List.copyOf(guardados);
        }

        @Override
        public int umbralDeAtraso() {
            return umbral;
        }

        @Override
        public void ponerUmbralDeAtraso(int dias) {
            umbral = dias;
        }

        @Override
        public List<ClienteDelCuaderno> clientesConSusCargos() {
            return List.of(new ClienteDelCuaderno(1L, "Hermanos Ruiz", null, motosDelCliente(1L),
                    List.copyOf(guardados), List.of()));
        }

        @Override
        public boolean hayCargosSinAnularDeLaMoto(Long idMoto, LocalDate desde, LocalDate hastaAntesDe) {
            return false;
        }

        @Override
        public boolean hayCargosSinAnularDeMensualidad(LocalDate desde, LocalDate hastaAntesDe) {
            return false;
        }

        // Si hay «competencia», otra petición guarda sus cargos justo antes que esta, y esta choca (RNF-25).
        @Override
        public void guardar(List<CargoNuevo> nuevos) {
            intentosDeGuardar++;
            if (!competencia.isEmpty()) {
                almacenar(competencia);
                competencia = List.of();
                throw new CargoRepetidoException("Otra petición ya guardó uno de estos cargos", null);
            }
            almacenar(nuevos);
        }

        // Con «otroAnula», otra petición anuló el cargo entre la lectura y este UPDATE, que ya no encuentra la fila sin
        // anular (RNF-25). Sin él, anular se prueba por la API (AnulacionesApiTest).
        @Override
        public boolean anular(Long id, String motivo) {
            if (!otroAnula) throw new UnsupportedOperationException();
            return false;
        }

        private void almacenar(List<CargoNuevo> nuevos) {
            nuevos.forEach(n -> guardados.add(new Cargo((long) guardados.size() + 1, n.idMoto(),
                    TipoDeCargo.MENSUALIDAD, n.fecha(), n.valor(), null)));
        }
    }

    // Sin pagos: estas pruebas miran la generación de cargos; los pagos y las anulaciones se prueban por la API
    // (PagosApiTest, AnulacionesApiTest).
    private static RepositorioDePagos sinPagos() {
        return new RepositorioDePagos() {
            @Override
            public List<Pago> pagosDelCliente(Long idCliente) {
                return List.of();
            }

            @Override
            public Map<Long, List<Pago>> pagosPorCliente() {
                return Map.of();
            }

            @Override
            public List<PagoRecibido> recibidosEn(YearMonth mes) {
                throw new UnsupportedOperationException();
            }

            @Override
            public Optional<Boolean> receptorActivo(Long idReceptor) {
                throw new UnsupportedOperationException();
            }

            @Override
            public Optional<Boolean> canalActivo(Long idCanal) {
                throw new UnsupportedOperationException();
            }

            @Override
            public void guardar(PagoNuevo pago) {
                throw new UnsupportedOperationException();
            }

            @Override
            public boolean anular(Long id, String motivo) {
                throw new UnsupportedOperationException();
            }
        };
    }

    private RepositorioDePrecios veinticincoMil() {
        return new RepositorioDePrecios() {
            @Override
            public FilasDePrecios deConcepto(Concepto concepto) {
                return new FilasDePrecios() {
                    @Override
                    public List<Precio> filas() {
                        return List.of(new Precio(1L, BigDecimal.valueOf(25000), LocalDate.parse("2026-01-01"), false));
                    }

                    @Override
                    public void agregar(BigDecimal valor, LocalDate desde) {
                        throw new UnsupportedOperationException();
                    }

                    @Override
                    public void anular(Long id) {
                        throw new UnsupportedOperationException();
                    }
                };
            }

            @Override
            public Optional<Concepto> conceptoDelPrecio(Long idPrecio) {
                return Optional.empty();
            }

            @Override
            public Optional<FilasDePrecios> deMoto(Long idMoto) {
                return Optional.empty();
            }

            @Override
            public boolean motoDeBaja(Long idMoto) {
                return false;
            }
        };
    }

    // CD-22: abrir la cuenta genera lo omitido y abrirla otra vez no genera nada más.
    @Test
    void generaLosOmitidosUnaSolaVez() {
        CargosEnMemoria cargos = new CargosEnMemoria();
        LibroDeCuenta libro = new LibroDeCuenta(cargos, veinticincoMil(), sinPagos(), reloj);

        LibroDeCuenta.Cuenta primera = libro.cuentaDe(1L);
        LibroDeCuenta.Cuenta segunda = libro.cuentaDe(1L);

        assertThat(primera.cargos()).hasSize(3);
        assertThat(primera.saldo()).isEqualByComparingTo("75000");
        assertThat(segunda.cargos()).hasSize(3);
        assertThat(cargos.intentosDeGuardar).isEqualTo(1);
    }

    // RNF-25, caso borde de la spec 04-anulaciones: si otro anuló la mensualidad después de leerla, el UPDATE no toca
    // nada y la respuesta es 409, no un segundo éxito.
    @Test
    void siOtroAnulaEntreLaLecturaYLaEscrituraDa409() {
        CargosEnMemoria cargos = new CargosEnMemoria();
        LibroDeCuenta libro = new LibroDeCuenta(cargos, veinticincoMil(), sinPagos(), reloj);
        Long idCargo = libro.cuentaDe(1L).cargos().get(0).cargo().id();
        cargos.otroAnula = true;

        assertThatThrownBy(() -> libro.anularMensualidad(1L, idCargo, "Se anotó dos veces"))
                .isInstanceOf(ConflictoException.class).hasMessage("Ya está anulado.");
    }

    // RNF-25: otra apertura guardó los mismos cargos entre la lectura y el guardado; se relee y no se duplica.
    @Test
    void siOtraPeticionSeAdelantaRelee() {
        CargosEnMemoria cargos = new CargosEnMemoria();
        cargos.competencia = List.of(
                new CargoNuevo(7L, LocalDate.parse("2026-09-09"), BigDecimal.valueOf(25000)),
                new CargoNuevo(7L, LocalDate.parse("2026-10-09"), BigDecimal.valueOf(25000)),
                new CargoNuevo(7L, LocalDate.parse("2026-11-09"), BigDecimal.valueOf(25000)));
        LibroDeCuenta libro = new LibroDeCuenta(cargos, veinticincoMil(), sinPagos(), reloj);

        LibroDeCuenta.Cuenta cuenta = libro.cuentaDe(1L);

        assertThat(cuenta.cargos()).hasSize(3);
        assertThat(cuenta.saldo()).isEqualByComparingTo("75000");
    }

    // CD-22, RNF-25: el cuaderno genera lo omitido de todos; si otra apertura guardó uno antes, relee y no duplica.
    @Test
    void elCuadernoGeneraLoOmitidoAunqueOtraPeticionSeAdelante() {
        CargosEnMemoria cargos = new CargosEnMemoria();
        cargos.competencia = List.of(new CargoNuevo(7L, LocalDate.parse("2026-09-09"), BigDecimal.valueOf(25000)));
        LibroDeCuenta libro = new LibroDeCuenta(cargos, veinticincoMil(), sinPagos(), reloj);

        LibroDeCuenta.CuadernoDigital digital = libro.cuaderno();

        assertThat(cargos.guardados).extracting(Cargo::fecha).extracting(LocalDate::toString)
                .containsExactlyInAnyOrder("2026-09-09", "2026-10-09", "2026-11-09");
        assertThat(cargos.intentosDeGuardar).isEqualTo(2);
        assertThat(digital.umbral()).isEqualTo(5);
        assertThat(digital.cuaderno().filas()).singleElement()
                .satisfies(fila -> assertThat(fila.saldo()).isEqualByComparingTo("75000"));
    }

    // CD-29: sin la fecha de inicio no se genera nada y la cuenta lo dice.
    @Test
    void sinFechaDeInicioLaCuentaVieneVacia() {
        CargosEnMemoria cargos = new CargosEnMemoria();
        cargos.inicio = Optional.empty();

        LibroDeCuenta.Cuenta cuenta = new LibroDeCuenta(cargos, veinticincoMil(), sinPagos(), reloj).cuentaDe(1L);

        assertThat(cuenta.cuentaDesde()).isEmpty();
        assertThat(cuenta.cargos()).isEmpty();
        assertThat(cuenta.saldo()).isEqualByComparingTo("0");
    }

    private static Cargo mensualidad(Long id, String fecha, Anulacion anulacion) {
        return new Cargo(id, 7L, TipoDeCargo.MENSUALIDAD, LocalDate.parse(fecha), BigDecimal.valueOf(25000), anulacion);
    }

    // CD-32, D58(1), D61(1): la mensualidad del 9-nov está anulada; abrir la cuenta el 12-nov y otra vez el 10-dic no
    // la vuelve a anotar y el saldo no la cuenta.
    @Test
    void cd32UnaMensualidadAnuladaNoSeVuelveAAnotar() {
        CargosEnMemoria cargos = new CargosEnMemoria();
        Anulacion anulacion = new Anulacion("Marta Ospina", LocalDateTime.parse("2026-11-10T09:15:00"),
                "Se cobró dos veces");
        cargos.guardados.add(mensualidad(1L, "2026-09-09", null));
        cargos.guardados.add(mensualidad(2L, "2026-10-09", null));
        cargos.guardados.add(mensualidad(3L, "2026-11-09", anulacion));
        LibroDeCuenta libro = new LibroDeCuenta(cargos, veinticincoMil(), sinPagos(), reloj);

        LibroDeCuenta.Cuenta el12 = libro.cuentaDe(1L);
        reloj.fijar("2026-12-10T10:00:00");
        LibroDeCuenta.Cuenta el10 = libro.cuentaDe(1L);

        assertThat(cargos.intentosDeGuardar).isEqualTo(1);
        assertThat(el12.saldo()).isEqualByComparingTo("50000");
        assertThat(el10.cargos()).extracting(c -> c.cargo().fecha().toString())
                .containsExactlyInAnyOrder("2026-09-09", "2026-10-09", "2026-12-09");
        assertThat(el10.saldo()).isEqualByComparingTo("75000");
    }

    @Test
    void unClienteQueNoExisteEsNoEncontrado() {
        LibroDeCuenta libro = new LibroDeCuenta(new CargosEnMemoria(), veinticincoMil(), sinPagos(), reloj);
        assertThatThrownBy(() -> libro.cuentaDe(99L))
                .isInstanceOf(NoEncontradoException.class);
    }
}
