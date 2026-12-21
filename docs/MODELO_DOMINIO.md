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

### 2. **CLIENTE**
- id_cliente (PK)
- alias
- teléfono (opcional)
- nota (opcional)
- fecha_baja

### 3. **MOTO**
- id_moto (PK)
- id_cliente (FK)
- placa (opcional)
- descripción
- fecha_baja

### 4. **PLAN_MOTO**
- id_plan_moto (PK)
- id_moto (FK)
- tipo (mensual, por días)
- desde
- anulación (fecha y usuario)

### 5. **PRECIO y PRECIO_PROPIO**
- concepto (en `PRECIO`) o id_moto (FK, en `PRECIO_PROPIO`)
- valor
- desde
- anulación (fecha y usuario)

### 6. **OPERADOR/EMPLEADO**
- id_operador (PK)
- nombre
- apellido
- usuario
- contraseña (hash)
- rol (administrador, operador, vigilancia)
- turno
- estado

## Relaciones principales

- **CLIENTE** → **MOTO** (1:N) - Un cliente puede tener varias motos
- **MOTO** → **PLAN_MOTO** (1:N) - Cada cambio de plan es una fila con su fecha
- **MOTO** → **PRECIO_PROPIO** (1:N) - Cada cambio de precio propio es una fila con su fecha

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

El cliente tiene relaciones con otras entidades como **Moto**.
Esto se maneja con **composición**, porque:

* Un cliente posee o está asociado a esos objetos, pero no es un tipo de ellos.
* Se cumple el principio de **composición sobre herencia**, es decir, preferir relaciones “tiene un” antes que “es un” cuando no hay jerarquía lógica.

**Ejemplo:**

```java
@OneToMany(mappedBy = "cliente")
private List<Moto> motos;
```

Esto representa que el cliente **tiene motos**, no que **hereda** de una clase moto.

En resumen:

* Usar **enums** para roles es ideal cuando las diferencias son de tipo lógico (no estructural).
* Usar **composición** para asociar objetos es ideal cuando las clases representan entidades distintas pero relacionadas.

---

## Conclusión

| Concepto                           | Aplicación                         | Justificación                                                          | Tipo de relación                 |
| ---------------------------------- | ---------------------------------- | ---------------------------------------------------------------------- | -------------------------------- |
| `Enums` (Role, IdentificationType) | En `User`                          | Los valores son fijos y no cambian. Simplifica validaciones.           | Enumeración (constantes)         |
| **Composición**                    | Entre `Cliente` y `Moto`          | Representa relaciones del tipo “tiene un”. Favorece bajo acoplamiento. | Asociación / dependencia         |

---

### Regla práctica

* Usar **enums** cuando las diferencias son lógicas o categóricas.
* Usar **composición** cuando una clase usa o contiene otra.
* Usar **herencia** cuando una clase extiende la funcionalidad de otra y comparten un mismo concepto base.

---

