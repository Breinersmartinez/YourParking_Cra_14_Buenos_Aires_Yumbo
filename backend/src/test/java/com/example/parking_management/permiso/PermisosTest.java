package com.example.parking_management.permiso;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

// Cada celda de la tabla de permisos: ADMIN puede todo y el OPERATOR solo lo de D48(1), D50(5), D53(2) y D58(9).
class PermisosTest {

    private final Permisos permisos = new Permisos();

    private static final Map<Modulo, Set<Accion>> OPERATOR_ESPERADO = Map.of(
            Modulo.USUARIOS, EnumSet.noneOf(Accion.class),
            Modulo.TARIFAS, EnumSet.of(Accion.VER),
            Modulo.MOTOS, EnumSet.of(Accion.VER, Accion.CREAR, Accion.ACTUALIZAR),
            Modulo.PLANES, EnumSet.of(Accion.VER),
            Modulo.CONFIGURACION, EnumSet.noneOf(Accion.class),
            Modulo.CLIENTES, EnumSet.of(Accion.VER, Accion.CREAR, Accion.ACTUALIZAR),
            Modulo.CARGOS, EnumSet.of(Accion.VER),
            Modulo.RECEPTORES, EnumSet.of(Accion.VER),
            Modulo.METODOS_PAGO, EnumSet.of(Accion.VER),
            Modulo.PAGOS, EnumSet.of(Accion.VER, Accion.CREAR)
    );

    private Authentication con(String rol) {
        return new UsernamePasswordAuthenticationToken("ana@ejemplo.test", null, AuthorityUtils.createAuthorityList(rol));
    }

    @Test
    void adminPuedeTodo() {
        for (Modulo modulo : Modulo.values()) {
            for (Accion accion : Accion.values()) {
                assertThat(permisos.puede(con("ROLE_ADMIN"), modulo, accion)).as("%s %s", modulo, accion).isTrue();
            }
        }
    }

    @Test
    void operatorSoloLoDeLaTabla() {
        for (Modulo modulo : Modulo.values()) {
            for (Accion accion : Accion.values()) {
                assertThat(permisos.puede(con("ROLE_OPERATOR"), modulo, accion)).as("%s %s", modulo, accion)
                        .isEqualTo(OPERATOR_ESPERADO.get(modulo).contains(accion));
            }
        }
    }

    @Test
    void sinSesionOConOtroRolNoPuedeNada() {
        Authentication anonimo = new AnonymousAuthenticationToken("clave", "anonimo",
                AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS"));
        for (Modulo modulo : Modulo.values()) {
            for (Accion accion : Accion.values()) {
                assertThat(permisos.puede(null, modulo, accion)).isFalse();
                assertThat(permisos.puede(anonimo, modulo, accion)).isFalse();
                assertThat(permisos.puede(con("ROLE_USER"), modulo, accion)).isFalse();
            }
        }
    }
}
