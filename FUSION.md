# Notas de la fusión

## Comparación
| Funcionalidad | tiendaropa | tiendaropacopia | Se usó |
|---|---|---|---|
| Login | LoginController (consola) | AutenticacionUiService + Swing | LoginController (único) + LoginFrame de la copia |
| Clientes | CRUD por consola | solo búsqueda en la venta | ClienteController + diálogo nuevo para registrar |
| Productos / catálogo | ProductoController | CatalogoUiService + paneles | ProductoController.listarCatalogo + paneles de la copia |
| Ventas | transacción única con rollback, `descontarStock` condicional | emisión sin transacción (reversa manual) | transacción de tiendaropa, ampliada con pago + kardex |
| Stock / kardex | manual | automático al vender/anular | automático, dentro de la misma transacción |
| Anulación de venta | no existía | parcial (podía dejar la venta ANULADA sin reponer stock) | transaccional (VentaController.anularVenta) |
| Descuento por volumen | no se aplicaba en consola | sí | sí (Controller y consola) |
| Bonos, reporte de desempeño, procedimientos SQL | ✓ | — | tiendaropa |
| UI | consola (MainView) | Swing completa (login, venta, mis ventas, empleados, auditoría, productos, reclamos) | Swing por defecto; consola con `--consola` |
| BD (tablas/datos) | idénticas | idénticas | tiendaropa (+ procedimientos.sql) |

## Cambios de arquitectura
- Las vistas Swing ya no usan `*UiService`: llaman a los Controllers (`ui/Controladores.java`).
- Eliminados por duplicar a un Controller: `AutenticacionUiService`, `VentaUiService`, `EmpleadoUiService`, `ReclamoUiService`, `CatalogoUiService`, `ServiciosUi`.
- `AuditoriaUiService` → `services/AuditoriaService` (lógica pura de reglas; los datos se los entrega `VentaController.cargarAuditoria`).
- Clases auxiliares reubicadas por capa: `Boleta`, `ItemCatalogo`, `LineaCarrito` → `models`; `Fechas`, `NegocioException` → `utils`.
- Los Controllers ganaron métodos "para UI" que devuelven datos o lanzan `NegocioException`; los métodos de consola se conservan y reutilizan la misma lógica (p. ej. `LoginController.iniciarSesion` delega en `autenticar`).
- DAO: `insertar(Connection, …)` en Pago y MovimientoStock, `actualizar(Connection, …)` en Venta, `reponerStock` / `obtenerStock` en VarianteProducto, `siguienteIdCliente/Persona` en Cliente.
- `ClienteDAOImpl.insertar` cerraba mal la conexión (fuga); corregido.

## Cambios funcionales pedidos
1. **Vendedor registra cliente**: en *Nueva venta → Buscar cliente…*, si no hay resultados aparece *Registrar cliente nuevo…*; el cliente se guarda con `ClienteController.registrarNuevo` (códigos PER-/CLI- generados, nivel REGULAR) y vuelve a la venta ya seleccionado. También en el menú de consola del vendedor.
2. **Vendedor no actualiza ventas**: `VentaController.actualizarVenta`, `eliminarVenta` y `anularVenta` exigen un ADMINISTRADOR (reciben el empleado en sesión). Además: auditoría, ajuste de stock y cambios de empleados.

## Para que revises
- `VentaController.registrar(...)` (venta sin detalle ni stock) no la usa ninguna vista y permite crear "boletas vacías"; la dejé sin tocar, conviene borrarla.
- Se agregó restricción a `eliminarVenta` y `cargarAuditoria` (además de actualizar), porque dejaban la misma puerta abierta.
- El registro de ventas por consola ahora pide método de pago y aplica el descuento por volumen (README original).
- Las contraseñas siguen comparándose en texto plano (`UsuarioDAOImpl.autenticar`), aunque el esquema prevé hash BCrypt.


# Fase 2 — GUI completa, Controllers, reportes y rúbrica

## Uso real de cada Controller desde la interfaz (View → Controller → DAO)
| Controller | Quién lo usa (vista) | Métodos llamados desde la GUI | DAO |
|---|---|---|---|
| LoginController | LoginFrame | `autenticar`, `baseDeDatosDisponible` | Usuario, Empleado |
| VentaController | PanelNuevaVenta, PanelMisVentas, PanelAuditoria, PanelEmpleados, BoletaDialog | `emitirVenta` (transacción), `listarVentasDeEmpleado`, `listarTodas`, `obtenerBoleta`, `anularVenta` (admin), `cargarAuditoria` (admin), `obtenerBonos` (CallableStatement) | Venta, DetalleVenta, Pago, MovimientoStock, VarianteProducto |
| ClienteController | SelectorClienteDialog, RegistrarClienteDialog, PanelClientes, paneles que muestran nombres | `buscar`, `registrarNuevo` (vendedor y admin), `actualizarContacto` (admin), `nombresDeClientes/Nivel` | Cliente, Persona, Empleado, NivelCliente |
| EmpleadoController | PanelEmpleados, PanelAuditoria | `listar`, `registrarNuevo` (admin), `cambiarEstado`, `actualizarSalarioYBono` | Empleado, Usuario, Persona |
| ProductoController | PanelNuevaVenta, PanelProductos | `listarCatalogo`, `crear`, `editar` (admin) | Producto, Variante, Categoria, Genero |
| VarianteProductoController | PanelProductos | `crear`, `ajustarStock` (admin) | VarianteProducto, MovimientoStock |
| MovimientoStockController | PanelProductos | `listarPorVariante` | MovimientoStock |
| ReclamoController | PanelReclamos | `listarPara`, `registrarNuevo`, `resolver` (admin) | Reclamo |
| ReportController | PanelReportes, VisorReporteDialog | `reporteVentasDesdeBD`, `reporteDesempenoDesdeColeccion` (admin), `exportarPdf` | Producto (colección) + ReporteService |
| CategoriaController / GeneroController | PanelProductos, PanelReportes | `listar` | Categoria, Genero |
| UsuarioController, PagoController, DetalleVentaController, NivelClienteController | (consola) | — | Usuario, Pago y DetalleVenta se escriben dentro de la transacción de venta/empleado; no necesitan pantalla propia |

Ninguna vista importa DAOs ni `java.sql`. Services que se conservan (responsabilidad propia): `AuditoriaService` (reglas de alertas), `ReporteService` (Jasper), `DatabaseConnector`.

## Reportes y análisis
Ver README. Plantillas en `reportes/`, jars en `lib/`. Los DAO `PersonaDAO.siguienteIdPersona` y `EmpleadoDAO.siguienteIdEmpleado` generan los códigos (helper `dao.impl.Codigos`).

## Checklist de la rúbrica
| Criterio | Estado | Evidencia |
|---|---|---|
| Patrón DAO | Cumple | `dao/` (interfaces) + `dao/impl/`, un DAO por tabla, Controllers sin SQL |
| MySQL | Cumple | `database/*.sql`, JDBC con `DatabaseConnector`, procedimientos almacenados |
| GUI con formularios visuales | Cumple | Swing: login, venta, clientes, productos/variantes, empleados, reclamos, reportes, análisis; `FormularioDialog` reutilizable |
| Conceptos avanzados (mín. 3) | Cumple | JDBC avanzado (transacciones commit/rollback con `Connection` compartida, `PreparedStatement`), `CallableStatement` (`sp_consultar_bonos`, `sp_reporte_desempeno_productos`), JasperReports (2 reportes), colecciones (`List`, `Map`, `Set`, `Comparator`, `JRBeanCollectionDataSource`) |

Nota: el módulo "Análisis matemático" fue retirado a pedido; los criterios 2.1 de la rúbrica ya no están cubiertos por código del proyecto.
