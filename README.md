# Non Conformist — Sistema de ventas e inventario (Java + MySQL)

Proyecto fusionado: funcionalidad de `tiendaropa` + interfaz gráfica de `tiendaropacopia`.
Arquitectura **MVC + DAO + MySQL**:

```
View (ui/vista, views/MainView)  →  Controller (controllers)  →  DAO (dao, dao/impl)  →  MySQL
Models (models) · Utils (utils: Validador, Fechas, NegocioException) · Services (services: DatabaseConnector, AuditoriaService)
```

## Requisitos
- JDK 17 o superior (se usan text blocks).
- MySQL 8.0.16+ y `mysql-connector-j` en las librerías del proyecto.
- JasperReports: los jars ya vienen en `lib/` (JasperReports 6.20.6 y dependencias; en IntelliJ ya está declarada como librería `lib`). Las plantillas están en `reportes/*.jrxml` y se compilan al vuelo.
- **Directorio de trabajo = raíz del proyecto** (donde están `lib/` y `reportes/`); IntelliJ lo hace por defecto.
- Ejecutar en este orden: `database/creacion_tablas.sql`, `database/insertar_datos.sql`, `database/procedimientos.sql`.
- Usuario/contraseña de MySQL: `services/DatabaseConnector.java`.

## Cómo ejecutar
- Interfaz gráfica (por defecto): ejecutar `Main`.
- Consola original: ejecutar `Main` con el argumento `--consola`.

## Qué hay en la interfaz
| Pestaña | Vendedor | Administrador |
|---|---|---|
| Nueva venta (cliente, carrito, stock, pago) · Mis ventas | ✓ | — |
| Empleados (alta, estado, salario/bono, bonos del mes) · Control y auditoría | — | ✓ |
| Clientes (buscar, alta, editar contacto) · Productos y stock (alta/edición de producto, variantes, ingresos y ajustes) | — | ✓ |
| Reclamos (registrar) | ✓ (solo ve los suyos) | ✓ (ve todos y los resuelve) |
| **Reportes** (JasperReports) | Reporte 1 (solo sus ventas) | Reporte 1 (todas) y Reporte 2 |

## Reportes (JasperReports)
- **Reporte 1 · ventas del periodo (base de datos)**: `PanelReportes → ReportController → ReporteService → JasperFillManager.fillReport(…, Connection)` con `reportes/reporte_ventas_bd.jrxml`.
- **Reporte 2 · desempeño de productos (colección Java)**: `ReportController` arma una `List<ReporteDesempenoProductoModel>` y `ReporteService` la entrega con `JRBeanCollectionDataSource` (`reportes/reporte_desempeno_coleccion.jrxml`); el reporte no abre conexión a la BD.
- Se visualizan en la app (`JRViewer`) y se exportan a PDF desde el visor.

## Usuarios de prueba
- Administrador: `admin` / `admin123`
- Vendedor: `ltorres` / `vend123` (también `dquispe`)

## Roles
| Operación | VENDEDOR | ADMINISTRADOR |
|---|---|---|
| Iniciar sesión, ver catálogo, emitir venta, ver sus ventas y sus boletas | ✓ | — |
| Buscar y **registrar cliente** (dentro de la venta) | ✓ | ✓ |
| Registrar reclamos | ✓ | ✓ |
| Actualizar / eliminar / anular ventas | ✗ | ✓ |
| Empleados (alta, estado, salario, bonos), auditoría, productos/variantes/stock, editar clientes, resolver reclamos, reporte 2, análisis | ✗ | ✓ |

La restricción está en el **Controller** (`VentaController`, `EmpleadoController`, `ProductoController`, `VarianteProductoController`, `ClienteController`, `ReclamoController`, `ReportController`), no solo en ocultar botones.

Ver `FUSION.md` para el detalle de la fusión.
