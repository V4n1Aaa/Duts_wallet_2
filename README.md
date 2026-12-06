# DUTS Wallet

Plataforma de Inclusión Financiera UTS — Proyecto de Programación Orientada a Objetos 2026 (Versión 2).

## Requisitos
- JDK 17 o superior (sin librerías externas)

## Ejecutar
- **NetBeans:** File > Open Project > carpeta `DUTS_Wallet` > Run (F6). Clase principal: `duts.Main`.
- **Windows:** `ejecutar.bat`
- **Linux/Mac:** `sh ejecutar.sh`

## Usuarios de demostración
| Rol | Código | Contraseña |
|---|---|---|
| Administrador | `admin` | `admin123` |
| Estudiantes | `1001` a `1008` | `uts2026` |

Los datos se guardan en `data/` (se crea al ejecutar). Para reiniciar, borra esa carpeta.

## Estructura
`duts.modelo` · `duts.persistencia` · `duts.servicio` · `duts.excepciones` · `duts.util` · `duts.gui`

Más detalles en [`LEEME.txt`](LEEME.txt) y diagramas en [`docs/`](docs/).
