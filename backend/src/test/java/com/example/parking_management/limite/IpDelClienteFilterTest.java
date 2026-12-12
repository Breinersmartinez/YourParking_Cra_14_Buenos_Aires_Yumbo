package com.example.parking_management.limite;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;

// RNF-13 y R16: la IP es la última entrada de X-Forwarded-For, la que agrega el router de Heroku.
class IpDelClienteFilterTest {

    private MockHttpServletRequest desde(String conexion, String reenviadoPor) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr(conexion);
        if (reenviadoPor != null) {
            request.addHeader("X-Forwarded-For", reenviadoPor);
        }
        return request;
    }

    @Test
    void sinCabeceraUsaLaConexion() {
        assertThat(IpDelClienteFilter.ipDe(desde("10.1.2.3", null))).isEqualTo("10.1.2.3");
    }

    @Test
    void conUnaEntradaUsaEsa() {
        assertThat(IpDelClienteFilter.ipDe(desde("10.1.2.3", "203.0.113.7"))).isEqualTo("203.0.113.7");
    }

    @Test
    void conVariasEntradasUsaLaUltima() {
        assertThat(IpDelClienteFilter.ipDe(desde("10.1.2.3", "1.1.1.1, 2.2.2.2,203.0.113.7"))).isEqualTo("203.0.113.7");
    }

    @Test
    void quitaLosEspacios() {
        assertThat(IpDelClienteFilter.ipDe(desde("10.1.2.3", "1.1.1.1 ,  203.0.113.7  "))).isEqualTo("203.0.113.7");
    }

    @Test
    void ultimaEntradaVaciaUsaLaConexion() {
        assertThat(IpDelClienteFilter.ipDe(desde("10.1.2.3", "1.1.1.1, "))).isEqualTo("10.1.2.3");
    }
}
