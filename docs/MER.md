# MER – Inventario de bicicletas

Base de datos: **SQLite** (archivo `bicicletas.db`, se crea solo al ejecutar).
Script: [`src/main/resources/db/bicicletas.sql`](../src/main/resources/db/bicicletas.sql)

```mermaid
erDiagram
    TIPO_BICICLETA ||--o{ BICICLETA : "clasifica"

    TIPO_BICICLETA {
        INTEGER id PK
        TEXT nombre UK "Convencional | Electrica"
    }

    BICICLETA {
        INTEGER id PK "AUTOINCREMENT"
        TEXT codigo UK "NOT NULL"
        TEXT modelo "NOT NULL"
        TEXT fecha_ingreso "NOT NULL (yyyy-MM-dd)"
        INTEGER id_tipo FK "NOT NULL"
        INTEGER marchas "solo Convencional, > 0"
        INTEGER autonomia_km "solo Electrica, > 0"
    }
```

## Decisiones de diseño

| Decisión | Motivo |
|---|---|
| Una sola tabla `bicicleta` para ambos subtipos | Lo sugiere el caso: campos comunes + columna de tipo + campos específicos opcionales (herencia de "tabla única"). |
| Tabla catálogo `tipo_bicicleta` con FK | Evita repetir el texto del tipo en cada fila (normalización) y conserva el tipo para reconstruir la subclase en Java. |
| `codigo` con `UNIQUE` | No puede haber dos bicicletas con el mismo código. |
| `CHECK (> 0)` en marchas y autonomía | Regla de negocio "los números deben ser positivos" también en la BD. |
| La tarifa **no** se guarda en la BD | Es una regla de negocio de cada subclase (`getTarifaHora()`), así se demuestra el polimorfismo. |

## Mapeo tabla ↔ clases

| Columna | Clase Java |
|---|---|
| id, codigo, modelo, fecha_ingreso | `Bicicleta` (abstracta) |
| id_tipo → tipo_bicicleta.nombre | `getTipo()` decide si se crea `Convencional` o `Electrica` |
| marchas | `Convencional.marchas` |
| autonomia_km | `Electrica.autonomiaKm` |
