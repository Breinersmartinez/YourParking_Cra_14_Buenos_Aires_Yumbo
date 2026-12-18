package com.example.parking_management.cuenta.dominio;

import java.util.Optional;

// Por dónde piden los casos de uso las series de precios, sin saber de JPA: así los casos dorados corren sin Spring
// ni base (spec 03-precios-tarifas, 4.3). El precio propio es de la moto (D57(4)); de baja la moto o su cliente, no
// se toca (D54(2)).
public interface RepositorioDePrecios {

    FilasDePrecios deConcepto(Concepto concepto);

    Optional<Concepto> conceptoDelPrecio(Long idPrecio);

    Optional<FilasDePrecios> deMoto(Long idMoto);

    boolean motoDeBaja(Long idMoto);
}
