# Seguridad

## Versiones soportadas

Solo la última versión publicada en `main` recibe correcciones de seguridad.

## Reportar una vulnerabilidad

No abras un issue público con detalles explotables. Usa un aviso privado de seguridad de GitHub:

1. Entra a la pestaña **Security** del repositorio.
2. Abre **Advisories** y elige **Report a vulnerability**.

Incluye el impacto, los pasos de reproducción, la versión o commit afectado y la evidencia mínima.
No incluyas datos reales de clientes ni credenciales.

## Manejo de secretos

- `.env`, `backend/.env` y `data/` están ignorados por git y nunca deben versionarse.
- No se aceptan credenciales, tokens, claves de firma JWT, contraseñas SMTP ni tokens de pago en
  código, pruebas, documentos, issues o capturas.
- Si una credencial se filtra, rótala de inmediato y revisa el historial antes de continuar.
- Usa variables de entorno o el gestor de secretos del proveedor de despliegue; nunca valores por
  defecto en producción.

## Controles del proyecto

- La autorización se valida en el backend contra la matriz de permisos; ocultar un botón no es un
  control de acceso.
- El backend usa contraseñas con BCrypt y JWT firmados con `TOKEN_JWT`.
- Dependabot propone las actualizaciones menores y de parche de las dependencias, y el código se
  analiza con Qodana en CI. Los saltos de versión mayor se deciden aparte, porque cambian el stack.
- Los datos de clientes son privados: usa nombres ficticios en pruebas y documentación.

## Alcance

Backend (Spring Boot), frontend (Angular), scripts de despliegue, configuración de infraestructura y
documentación del repositorio.
