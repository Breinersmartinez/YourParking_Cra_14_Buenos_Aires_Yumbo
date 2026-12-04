# Modelo de dominio — YourParking

Documento conceptual de entidades, relaciones y decisiones de modelado. El esquema físico está en
[DICCIONARIO_DATOS.md](./DICCIONARIO_DATOS.md) y los scripts en [`db/`](../db/).

> **Estado:** vigente · **Audiencia:** backend y datos.

## Entidades principales

### 1. **USUARIO**
- id_usuario (PK)
- nombre
- apellido
- email
- teléfono
- tipo_documento
- numero_documento
- fecha_registro
- estado (activo/inactivo)

### 2. **VEHÍCULO**
- id_vehiculo (PK)
- id_usuario (FK)
- placa
- marca
- modelo
- color
- tipo_vehiculo (auto, moto, camioneta, etc.)
- año

### 3. **TARIFA**
- id_tarifa (PK)
- tipo_vehiculo
- precio_hora
- precio_fraccion
- precio_dia
- precio_mes
- fecha_vigencia_inicio
- fecha_vigencia_fin

### 4. **OPERADOR/EMPLEADO**
- id_operador (PK)
- nombre
- apellido
- usuario
- contraseña (hash)
- rol (administrador, operador, vigilancia)
- turno
- estado

### 5. **ABONO/MENSUALIDAD**
- id_abono (PK)
- id_usuario (FK)
- id_vehiculo (FK)
- tipo_abono (mensual, trimestral, anual)
- fecha_inicio
- fecha_fin
- monto
- estado (activo, vencido, cancelado)

## Relaciones principales

- **USUARIO** → **VEHÍCULO** (1:N) - Un usuario puede tener varios vehículos
- **USUARIO** → **ABONO** (1:N) - Un usuario puede tener varios abonos






## Decisiones de modelado

### Enums y composición en `User`

#### Por qué se usan enums en los usuarios

En el modelo `User`, se utilizan **enums** para definir valores como el **rol** (`ADMIN`, `USER`) y el **tipo de identificación** (`CC`, `TI`, `CE`, etc.).
Esto se hace porque:

* Los valores posibles son **limitados y fijos**, no cambian con frecuencia.
* Facilita la validación, ya que evita errores por escritura (por ejemplo, no se puede registrar un rol incorrecto).
* Mejora la legibilidad y el mantenimiento del código.

**Ejemplo:**

```java
public enum Role {
    ADMIN,
    USER
}
```

En lugar de crear una jerarquía de clases (por ejemplo, `Admin extends User` o `Cliente extends User`), el enum simplifica el diseño cuando la única diferencia entre los usuarios es el **rol o los permisos**, no el comportamiento ni los atributos.

Esto se alinea con el principio de **KISS (Keep It Simple, Stupid)**:

> “No usar herencia cuando un simple enum resuelve el problema de manera más clara y eficiente.”

---

#### Por qué se usa composición

El usuario tiene relaciones con otras entidades como **Vehicle**.
Esto se maneja con **composición**, porque:

* Un usuario posee o está asociado a esos objetos, pero no es un tipo de ellos.
* Se cumple el principio de **composición sobre herencia**, es decir, preferir relaciones “tiene un” antes que “es un” cuando no hay jerarquía lógica.

**Ejemplo:**

```java
@OneToMany(mappedBy = "user")
private List<Vehicle> vehicles;
```

Esto representa que el usuario **tiene vehículos**, no que **hereda** de una clase vehículo.

En resumen:

* Usar **enums** para roles es ideal cuando las diferencias son de tipo lógico (no estructural).
* Usar **composición** para asociar objetos es ideal cuando las clases representan entidades distintas pero relacionadas.

---

### Herencia en `Vehicle`

En el caso de los vehículos, sí tiene sentido usar herencia, porque existen tipos de vehículos con atributos o comportamientos diferentes.

**Ejemplo:**

```java
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Vehicle {
    @Id
    private String plate;
    private String brand;
}

@Entity
public class Car extends Vehicle {
    private int doors;
}

@Entity
public class Motorcycle extends Vehicle {
    private int cylinderCapacity;
}
```

#### Ventajas

* Permite reutilizar atributos comunes (placa, marca, color).
* Facilita el polimorfismo, es decir, manejar todos los tipos de vehículos con una misma interfaz (`List<Vehicle>`).
* Si en el futuro se agrega un nuevo tipo de vehículo (como `Truck`), no es necesario modificar la lógica general.

En resumen, se aplica herencia cuando una clase base comparte estructura y comportamiento con sus subclases, pero estas tienen características adicionales propias.

---

## Conclusión

| Concepto                           | Aplicación                         | Justificación                                                          | Tipo de relación                 |
| ---------------------------------- | ---------------------------------- | ---------------------------------------------------------------------- | -------------------------------- |
| `Enums` (Role, IdentificationType) | En `User`                          | Los valores son fijos y no cambian. Simplifica validaciones.           | Enumeración (constantes)         |
| **Composición**                    | Entre `User` y `Vehicle`          | Representa relaciones del tipo “tiene un”. Favorece bajo acoplamiento. | Asociación / dependencia         |
| **Herencia**                       | En `Vehicle`                       | Permite extender comportamiento común con variaciones específicas.     | Generalización / especialización |

---

### Regla práctica

* Usar **enums** cuando las diferencias son lógicas o categóricas.
* Usar **composición** cuando una clase usa o contiene otra.
* Usar **herencia** cuando una clase extiende la funcionalidad de otra y comparten un mismo concepto base.

---

