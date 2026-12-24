package com.example.parking_management.permiso;

import com.example.parking_management.model.user.enums.Role;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import static com.example.parking_management.permiso.Accion.ACTUALIZAR;
import static com.example.parking_management.permiso.Accion.CREAR;
import static com.example.parking_management.permiso.Accion.VER;

// Único punto donde se decide si un rol puede hacer una acción en un módulo (RN-20). Cada endpoint lo llama con
// @PreAuthorize("@permisos.puede(authentication, 'MODULO', 'ACCION')"). Hasta I9 lee la tabla fija de D48(1);
// en I9 leerá la matriz (RF-33) sin tocar los endpoints.
@Component("permisos")
public class Permisos {

    // D48(1): el OPERATOR registra motos y consulta tarifas y planes; no desactiva ni anula nada, y en usuarios
    // solo maneja su propio perfil, que no pasa por aquí. En configuración no tiene nada (D50(5)). En clientes ve,
    // crea y edita, porque el alta la hace quien recibe la moto; cambiar o anular un plan es del ADMIN (D53(2), D53(14)).
    // En cargos solo ve: no anula nada. Registra pagos y no los anula; quién recibe el dinero y los canales los lee
    // para el pago, sin cambiarlos (D58(9)).
    private static final Map<Modulo, Set<Accion>> OPERATOR = Map.of(
            Modulo.MOTOS, EnumSet.of(VER, CREAR, ACTUALIZAR),
            Modulo.CLIENTES, EnumSet.of(VER, CREAR, ACTUALIZAR),
            Modulo.TARIFAS, EnumSet.of(VER),
            Modulo.PLANES, EnumSet.of(VER),
            Modulo.CARGOS, EnumSet.of(VER),
            Modulo.RECEPTORES, EnumSet.of(VER),
            Modulo.METODOS_PAGO, EnumSet.of(VER),
            Modulo.PAGOS, EnumSet.of(VER, CREAR)
    );

    public boolean puede(Authentication authentication, Modulo modulo, Accion accion) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            String rol = authority.getAuthority();
            // RF-24: el ADMIN siempre puede todo.
            if (rol.equals("ROLE_" + Role.ADMIN.name())) {
                return true;
            }
            if (rol.equals("ROLE_" + Role.OPERATOR.name())
                    && OPERATOR.getOrDefault(modulo, Set.of()).contains(accion)) {
                return true;
            }
        }
        return false;
    }
}
