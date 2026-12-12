# Inventario de bicicletas – DSY1102 EFT (Caso 02)

Aplicación de escritorio JavaFX para registrar, listar, editar y eliminar bicicletas
**Convencionales** ($2.000/h) y **Eléctricas** ($3.000/h), con persistencia en SQLite.

## Requisitos

- JDK 17 o superior
- Maven (IntelliJ IDEA ya lo trae incluido)
- No hay que instalar ningún motor de base de datos: SQLite crea el archivo `bicicletas.db` solo.

## Cómo ejecutar

Desde IntelliJ: abrir la carpeta del proyecto → panel **Maven** → `Plugins > javafx > javafx:run`.

Desde la terminal:

```bash
mvn clean javafx:run
```

Al iniciar, `ConexionBD.inicializarEsquema()` ejecuta `src/main/resources/db/bicicletas.sql`,
que crea las tablas (si no existen) y carga 3 bicicletas de ejemplo.

## Estructura (MVC + DAO/Repository)

```
src/main/java/
├── module-info.java                      → descriptor de módulo (requires / opens / exports)
└── cl/duoc/bicicletas/
    ├── App.java                          → clase de inicio JavaFX; arma DAO → Repository → Controlador
    ├── model/                            → MODELO (EA1)
    │   ├── Arrendable.java               → interfaz de comportamiento
    │   ├── Bicicleta.java                → clase abstracta (id, codigo, modelo, fechaIngreso)
    │   ├── Convencional.java             → + marchas, $2.000/h
    │   └── Electrica.java                → + autonomiaKm, $3.000/h
    ├── exception/                        → excepciones específicas
    ├── util/FormatoMoneda.java           → formato $2.000
    ├── dao/                              → PERSISTENCIA (EA3)
    │   ├── ConexionBD.java               → driver, URL, obtener/cerrar conexión
    │   ├── BicicletaDAO.java             → interfaz (contrato)
    │   └── BicicletaDAOSQLite.java       → implementación con PreparedStatement
    ├── repository/BicicletaRepository.java → colección + búsqueda + validación; usa BicicletaDAO
    └── controller/BicicletaController.java  → CONTROLADOR (EA2), solo habla con el Repository
src/main/resources/
├── cl/duoc/bicicletas/view/bicicletas-view.fxml → VISTA única (Scene Builder)
├── cl/duoc/bicicletas/view/estilos.css
└── db/bicicletas.sql                     → script de la base de datos
docs/MER.md                               → modelo entidad-relación
```

## Dónde se cumple cada punto de la pauta

| Indicador | Dónde |
|---|---|
| Clase abstracta, herencia, interfaz | `Bicicleta` (abstracta) implementa `Arrendable`; `Convencional` y `Electrica` heredan |
| Encapsulamiento | Atributos `private` con tipos explícitos, constructores y getters/setters |
| Polimorfismo | `getTarifaHora()`, `getTipo()`, `getDetalle()` y `validar()` se redefinen; la columna *Resultado* y `BicicletaRepository.resumen()` recorren una `List<Bicicleta>` con ambos subtipos |
| Sobrecarga | `BicicletaRepository.buscar(texto)` / `buscar(texto, tipo)` y `Bicicleta.calcularArriendo(horas)` / `calcularArriendo(horas, descuento)` |
| Condiciones y ciclos | `buscar`, `resumen`, `existeCodigo` (Iterator), `mapear` (switch) |
| Excepciones específicas | `ValidacionException`, `PersistenciaException`, `CodigoDuplicadoException`, `BicicletaNoEncontradaException`, `NumberFormatException` en el controlador |
| Colecciones | `ArrayList<Bicicleta>` en el Repository; `ObservableList<Bicicleta>` en la tabla |
| JavaFX + módulo | `pom.xml` (javafx-controls, javafx-fxml) y `module-info.java` |
| FXML único + @FXML | `bicicletas-view.fxml` con `fx:id` y `onAction` vinculados a `BicicletaController` |
| Filtrar al escribir | Listener en `txtBuscar.textProperty()` y en el combo de tipo |
| Mostrar campos según tipo | `mostrarCamposDelTipo()` muestra/oculta los paneles |
| Eliminar con confirmación en la misma vista | Panel `panelConfirmacion` (Sí / No) |
| Driver JDBC + conexión centralizada | `ConexionBD` (`Class.forName`, `obtenerConexion`, `cerrar`, try-with-resources) |
| DAO / Repository | `BicicletaDAO` (interfaz) → `BicicletaDAOSQLite`; el Repository recibe la interfaz por constructor |
| CRUD parametrizado + filas afectadas | `BicicletaDAOSQLite` usa `?` y revisa el resultado de `executeUpdate()` |

## Integrantes

| Integrante | Parte | Rama |
|---|---|---|
| Integrante 1 | Modelo POO (EA1) | `feature/modelo` |
| Integrante 2 | Persistencia SQLite + DAO/Repository (EA3) | `feature/persistencia` |
| Integrante 3 | Interfaz JavaFX + MVC (EA2) | `feature/interfaz` |
