package com.example.parking_management;

import com.example.parking_management.model.negocio.Negocio;
import com.example.parking_management.repository.NegocioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// La Configuración del negocio es una sola fila que crea V2 (spec 02-configuracion-negocio, 4.1; D50(4)).
@SpringBootTest
class NegocioTablaTest {

    @Autowired NegocioRepository negocioRepository;
    @Autowired JdbcTemplate jdbc;

    @Test
    void laMigracionDejaUnaSolaFilaConElNombrePublico() {
        assertThat(negocioRepository.count()).isEqualTo(1);
        Negocio negocio = negocioRepository.findById(Negocio.ID_UNICO).orElseThrow();
        assertThat(negocio.getNombre()).isEqualTo("YourParking_Cra_14_Buenos_Aires_Yumbo");
        assertThat(negocio.getWhatsapp()).isNull();
        assertThat(negocio.getDireccion()).isNull();
        assertThat(negocio.getLastModifiedBy()).isNull();
    }

    @Test
    void laBaseRechazaUnaSegundaFila() {
        assertThatThrownBy(() -> jdbc.update("INSERT INTO parqueadero.NEGOCIO (ID, NOMBRE) VALUES (2, 'Otro negocio')"))
                .isInstanceOf(DataIntegrityViolationException.class);
        assertThat(negocioRepository.count()).isEqualTo(1);
    }
}
