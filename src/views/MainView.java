package views;

import controllers.*;
import models.DetalleVentaModel;
import models.EmpleadoModel;
import models.ProductoVentaModel;
import services.DatabaseConnector;
import utils.Validador;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MainView {
    private static final Scanner scanner = new Scanner(System.in);
    private final VentaController ventaController = new VentaController();
    private final DetalleVentaController detalleVentaController = new DetalleVentaController();
    private final EmpleadoController empleadoController = new EmpleadoController();
    private final ClienteController clienteController = new ClienteController();
    private final NivelClienteController nivelClienteController = new NivelClienteController();
    private final ProductoController productoController = new ProductoController();
    private final LoginController loginController = new LoginController();
    private final VarianteProductoController varianteProductoController = new VarianteProductoController();
    private final UsuarioController usuarioController = new UsuarioController();
    private final GeneroController generoController = new GeneroController();
    private final CategoriaController categoriaController = new CategoriaController();
    private final PagoController pagoController = new PagoController();
    private final ReclamoController reclamoController = new ReclamoController();
    private final MovimientoStockController movimientoStockController = new MovimientoStockController();

    public void ejecutar() {
        System.out.println("==================================");
        System.out.println("     NONCONFORMIST - TIENDA");
        System.out.println("==================================");

        if (!DatabaseConnector.probarConexion()) {
            System.out.println("No hay conexion con la base de datos. Revise MySQL y DatabaseConnector");
            scanner.close();
            return;
        }

        System.out.println("Conexion a la base de datos: OK");

        EmpleadoModel empleado = null;
        boolean salir = false;

        while (!salir) {
            System.out.println("\n--- INICIO DE SESIÓN (escriba SALIR como usuario para terminar) ---");
            System.out.print("Usuario: ");
            String usuario = leerTextoNoVacio();

            if (usuario.equalsIgnoreCase("SALIR")) {
                salir = true;
                continue;
            }

            System.out.print("Contraseña: ");
            String contrasena = leerTextoNoVacio();

            empleado = loginController.iniciarSesion(usuario, contrasena);

            if (empleado != null) {
                System.out.println("\nBienvenido, " + empleado.getPrimerNombre() + " (" + empleado.getTipo() + ")");

                if (empleado.getTipo().equalsIgnoreCase("ADMINISTRADOR")) {
                    ejecutarMenuAdministrador(empleado);
                } else {
                    ejecutarMenuVendedor(empleado);
                }
            }
        }
        scanner.close();
    }

    private void mostrarMenuVendedor() {
        System.out.println("\n===== MENÚ VENDEDOR =====");
        System.out.println("1. Listar productos");
        System.out.println("2. Buscar producto");
        System.out.println("3. Registrar venta");
        System.out.println("4. Ver mis ventas");
        System.out.println("5. Ver mis bonos");
        System.out.println("6. Registrar cliente");
        System.out.println("7. Cerrar sesión");
    }

    private void ejecutarMenuVendedor(EmpleadoModel vendedor) {
        String idEmpleado = vendedor.getIdEmpleado();
        boolean sesionActiva = true;
        while (sesionActiva) {
            mostrarMenuVendedor();
            System.out.print("Seleccione una opcion: ");
            int opcion = leerEntero();

            switch (opcion) {
                case 1:
                    productoController.mostrarTodos();
                    break;
                case 2:
                    buscarProducto();
                    break;
                case 3:
                    registrarVenta(idEmpleado);
                    break;
                case 4:
                    ventaController.mostrarTodosEmpleado(idEmpleado);
                    break;
                case 5:
                    System.out.print("AÑO: ");
                    int anio = leerAnio();
                    System.out.print("MES (1-12): ");
                    int mes = leerMes();
                    ventaController.consultarBonos(idEmpleado, anio, mes);
                    break;
                case 6:
                    registrarCliente();
                    break;
                case 7:
                    sesionActiva = false;
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        }
        System.out.println("Sesión cerrada.");
    }

    private void mostrarMenuAdministrador() {
        System.out.println("\n===== MENÚ ADMINISTRADOR =====");
        System.out.println("--- PERSONAS, EMPLEADOS Y CLIENTES ---");
        System.out.println("1. Listar personas (empleados y clientes)");
        System.out.println("2. Registrar empleado");
        System.out.println("15. Buscar empleado");
        System.out.println("16. Modificar empleado");
        System.out.println("17. Eliminar empleado");
        System.out.println("18. Registrar cliente");
        System.out.println("19. Buscar cliente");
        System.out.println("20. Modificar cliente");
        System.out.println("21. Eliminar cliente");
        System.out.println("--- PRODUCTOS ---");
        System.out.println("3. Listar productos");
        System.out.println("4. Registrar producto");
        System.out.println("5. Buscar producto");
        System.out.println("6. Modificar producto");
        System.out.println("7. Eliminar producto");
        System.out.println("--- VENTAS Y DETALLE DE VENTAS ---");
        System.out.println("8. Listar ventas");
        System.out.println("9. Registrar venta");
        System.out.println("10. Listar ventas de un vendedor");
        System.out.println("24. Buscar venta por ID");
        System.out.println("25. Modificar venta");
        System.out.println("26. Eliminar venta");
        System.out.println("11. Listar detalle de las ventas");
        System.out.println("12. Registrar un detalle de una venta");
        System.out.println("27. Buscar detalle de venta");
        System.out.println("28. Modificar detalle de venta");
        System.out.println("29. Eliminar detalle de venta");
        System.out.println("--- NIVELES DE CLIENTE ---");
        System.out.println("13. Listar niveles");
        System.out.println("14. Registrar nivel");
        System.out.println("30. Buscar nivel");
        System.out.println("31. Modificar nivel");
        System.out.println("32. Eliminar nivel");
        System.out.println("--- USUARIOS ---");
        System.out.println("33. Listar usuarios");
        System.out.println("34. Registrar usuario");
        System.out.println("35. Buscar usuario");
        System.out.println("36. Modificar usuario");
        System.out.println("37. Eliminar usuario");
        System.out.println("--- GÉNEROS ---");
        System.out.println("38. Listar géneros");
        System.out.println("39. Registrar género");
        System.out.println("40. Buscar género");
        System.out.println("41. Modificar género");
        System.out.println("42. Eliminar género");
        System.out.println("--- CATEGORÍAS ---");
        System.out.println("43. Listar categorías");
        System.out.println("44. Registrar categoría");
        System.out.println("45. Buscar categoría");
        System.out.println("46. Modificar categoría");
        System.out.println("47. Eliminar categoría");
        System.out.println("--- VARIANTES DE PRODUCTO ---");
        System.out.println("48. Listar variantes de producto");
        System.out.println("49. Registrar variante de producto");
        System.out.println("50. Buscar variante de producto");
        System.out.println("51. Modificar variante de producto");
        System.out.println("52. Eliminar variante de producto");
        System.out.println("--- PAGOS ---");
        System.out.println("53. Listar pagos");
        System.out.println("54. Registrar pago");
        System.out.println("55. Buscar pago");
        System.out.println("56. Modificar pago");
        System.out.println("57. Eliminar pago");
        System.out.println("--- RECLAMOS ---");
        System.out.println("58. Listar reclamos");
        System.out.println("59. Registrar reclamo");
        System.out.println("60. Buscar reclamo");
        System.out.println("61. Modificar reclamo");
        System.out.println("62. Eliminar reclamo");
        System.out.println("--- MOVIMIENTOS DE STOCK (KARDEX) ---");
        System.out.println("63. Listar movimientos de stock");
        System.out.println("64. Registrar movimiento de stock");
        System.out.println("65. Buscar movimiento de stock");
        System.out.println("66. Modificar movimiento de stock");
        System.out.println("67. Eliminar movimiento de stock");
        System.out.println("--- REPORTES (STORED PROCEDURES) ---");
        System.out.println("22. Listar bonos de los vendedores (SP)");
        System.out.println("68. Reporte de desempeño e inventario de productos (SP)");
        System.out.println("23. Cerrar sesión");
    }

    private void ejecutarMenuAdministrador(EmpleadoModel administrador) {
        String idEmpleado = administrador.getIdEmpleado();
        boolean sesionActiva = true;
        while (sesionActiva) {
            mostrarMenuAdministrador();
            System.out.print("Seleccione una opcion: ");
            int opcion = leerEntero();

            switch (opcion) {
                case 1:
                    System.out.println("\n--- EMPLEADOS ---");
                    empleadoController.mostrarTodos();
                    System.out.println("\n--- CLIENTES ---");
                    clienteController.mostrarTodos();
                    break;
                case 2:
                    registrarEmpleado();
                    break;
                case 3:
                    productoController.mostrarTodos();
                    break;
                case 4:
                    registrarProducto();
                    break;
                case 5:
                    buscarProducto();
                    break;
                case 6:
                    modificarProducto();
                    break;
                case 7:
                    eliminarProducto();
                    break;
                case 8:
                    ventaController.mostrarTodos();
                    break;
                case 9:
                    registrarVenta(idEmpleado);
                    break;
                case 10:
                    empleadoController.mostrarTodos();
                    System.out.print("\nID Empleado a buscar sus ventas (EMP-0001): ");
                    String idEmpleadoBuscarVentas = leerIdEmpleado();
                    ventaController.mostrarTodosEmpleado(idEmpleadoBuscarVentas);
                    break;
                case 11:
                    detalleVentaController.mostrarTodos();
                    break;
                case 12:
                    registrarDetalleVenta();
                    break;
                case 13:
                    nivelClienteController.mostrarTodos();
                    break;
                case 14:
                    registrarNivel();
                    break;
                case 15:
                    buscarEmpleado();
                    break;
                case 16:
                    modificarEmpleado();
                    break;
                case 17:
                    eliminarEmpleado();
                    break;
                case 18:
                    registrarCliente();
                    break;
                case 19:
                    buscarCliente();
                    break;
                case 20:
                    modificarCliente();
                    break;
                case 21:
                    eliminarCliente();
                    break;
                case 22:
                    System.out.print("AÑO: ");
                    int anio = leerAnio();
                    System.out.print("MES (1-12): ");
                    int mes = leerMes();
                    ventaController.consultarBonos(null, anio, mes);
                    break;
                case 23:
                    sesionActiva = false;
                    break;
                case 24:
                    buscarVenta();
                    break;
                case 25:
                    modificarVenta(administrador);
                    break;
                case 26:
                    eliminarVenta(administrador);
                    break;
                case 27:
                    buscarDetalleVenta();
                    break;
                case 28:
                    modificarDetalleVenta();
                    break;
                case 29:
                    eliminarDetalleVenta();
                    break;
                case 30:
                    buscarNivel();
                    break;
                case 31:
                    modificarNivel();
                    break;
                case 32:
                    eliminarNivel();
                    break;
                case 33:
                    usuarioController.mostrarTodos();
                    break;
                case 34:
                    registrarUsuario();
                    break;
                case 35:
                    buscarUsuario();
                    break;
                case 36:
                    modificarUsuario();
                    break;
                case 37:
                    eliminarUsuario();
                    break;
                case 38:
                    generoController.mostrarTodos();
                    break;
                case 39:
                    registrarGenero();
                    break;
                case 40:
                    buscarGenero();
                    break;
                case 41:
                    modificarGenero();
                    break;
                case 42:
                    eliminarGenero();
                    break;
                case 43:
                    categoriaController.mostrarTodos();
                    break;
                case 44:
                    registrarCategoria();
                    break;
                case 45:
                    buscarCategoria();
                    break;
                case 46:
                    modificarCategoria();
                    break;
                case 47:
                    eliminarCategoria();
                    break;
                case 48:
                    varianteProductoController.mostrarTodos();
                    break;
                case 49:
                    registrarVarianteProducto();
                    break;
                case 50:
                    buscarVarianteProducto();
                    break;
                case 51:
                    modificarVarianteProducto();
                    break;
                case 52:
                    eliminarVarianteProducto();
                    break;
                case 53:
                    pagoController.mostrarTodos();
                    break;
                case 54:
                    registrarPago();
                    break;
                case 55:
                    buscarPago();
                    break;
                case 56:
                    modificarPago();
                    break;
                case 57:
                    eliminarPago();
                    break;
                case 58:
                    reclamoController.mostrarTodos();
                    break;
                case 59:
                    registrarReclamo();
                    break;
                case 60:
                    buscarReclamo();
                    break;
                case 61:
                    modificarReclamo();
                    break;
                case 62:
                    eliminarReclamo();
                    break;
                case 63:
                    movimientoStockController.mostrarTodos();
                    break;
                case 64:
                    registrarMovimientoStock();
                    break;
                case 65:
                    buscarMovimientoStock();
                    break;
                case 66:
                    modificarMovimientoStock();
                    break;
                case 67:
                    eliminarMovimientoStock();
                    break;
                case 68:
                    consultarReporteDesempenoProductos();
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        }
        System.out.println("Sesión cerrada.");
    }

    // =====================================================================
    //                      EMPLEADO
    // =====================================================================
    private void registrarEmpleado() {
        System.out.println("--- REGISTRAR EMPLEADO ---");
        System.out.print("idPersona (ej. PER-0009): ");
        String idPersona = leerIdPersona();
        System.out.print("DNI (8 dígitos): ");
        String dni = leerDni();
        System.out.print("Primer nombre: ");
        String primerNombre = leerSoloLetras();
        System.out.print("Segundo nombre (opcional): ");
        String segundoNombre = leerSoloLetrasOpcional();
        if (segundoNombre.isBlank()) segundoNombre = null;
        System.out.print("Apellido paterno: ");
        String apellidoPaterno = leerSoloLetras();
        System.out.print("Apellido materno: ");
        String apellidoMaterno = leerSoloLetras();
        System.out.print("Dirección: ");
        String direccion = leerTextoNoVacio();
        System.out.print("Distrito: ");
        String distrito = leerSoloLetras();
        System.out.print("Código postal (5 dígitos): ");
        String codigoPostal = leerCodigoPostal();
        System.out.print("Teléfono (9 dígitos, empieza con 9): ");
        String telefono = leerTelefono();
        System.out.print("Correo: ");
        String correo = leerCorreo();

        System.out.print("idEmpleado (ej. EMP-0006): ");
        String idEmpleado = leerIdEmpleado();
        System.out.print("idUsuario: ");
        int idUsuario = leerEnteroPositivo();
        System.out.print("Tipo (ADMINISTRADOR / VENDEDOR): ");
        String tipo = leerDeLista("ADMINISTRADOR", "VENDEDOR");
        System.out.print("Salario: ");
        double salario = leerDecimalPositivo();
        System.out.print("Bono: ");
        double bono = leerDecimal();
        System.out.print("Fecha de contratación (AAAA-MM-DD): ");
        LocalDate fechaContratacion = leerFecha();
        System.out.print("Estado (ACTIVO / SUSPENDIDO / DESPEDIDO): ");
        String estado = leerDeLista("ACTIVO", "SUSPENDIDO", "DESPEDIDO");

        LocalDate fechaDespedida = null;
        String motivo = null;

        if (estado.equals("SUSPENDIDO")) {
            System.out.print("Motivo de suspensión (obligatorio): ");
            motivo = leerTextoNoVacio();
        } else if (estado.equals("DESPEDIDO")) {
            System.out.print("Fecha de despedida (AAAA-MM-DD, >= " + fechaContratacion + "): ");
            fechaDespedida = leerFechaDespedidaObligatoria(fechaContratacion);
            System.out.print("Motivo de despido (obligatorio): ");
            motivo = leerTextoNoVacio();
        }

        empleadoController.registrar(
                idPersona, dni, primerNombre, segundoNombre,
                apellidoPaterno, apellidoMaterno, direccion, distrito,
                codigoPostal, telefono, correo,
                idEmpleado, idUsuario, tipo, salario, bono,
                fechaContratacion, fechaDespedida, estado, motivo
        );
    }

    private void buscarEmpleado() {
        System.out.print("\nIngrese el ID del empleado a buscar (ej. EMP-0001): ");
        String idEmpleado = leerIdEmpleado();
        empleadoController.mostrarPorId(idEmpleado);
    }

    private void modificarEmpleado() {
        System.out.println("--- MODIFICAR EMPLEADO ---");
        System.out.print("idPersona (ej. PER-0001): ");
        String idPersona = leerIdPersona();
        System.out.print("DNI (8 dígitos): ");
        String dni = leerDni();
        System.out.print("Primer nombre: ");
        String primerNombre = leerSoloLetras();
        System.out.print("Segundo nombre (opcional): ");
        String segundoNombre = leerSoloLetrasOpcional();
        if (segundoNombre.isBlank()) segundoNombre = null;
        System.out.print("Apellido paterno: ");
        String apellidoPaterno = leerSoloLetras();
        System.out.print("Apellido materno: ");
        String apellidoMaterno = leerSoloLetras();
        System.out.print("Dirección: ");
        String direccion = leerTextoNoVacio();
        System.out.print("Distrito: ");
        String distrito = leerSoloLetras();
        System.out.print("Código postal (5 dígitos): ");
        String codigoPostal = leerCodigoPostal();
        System.out.print("Teléfono (9 dígitos, empieza con 9): ");
        String telefono = leerTelefono();
        System.out.print("Correo: ");
        String correo = leerCorreo();

        System.out.print("idEmpleado (ej. EMP-0001): ");
        String idEmpleado = leerIdEmpleado();
        System.out.print("idUsuario: ");
        int idUsuario = leerEnteroPositivo();
        System.out.print("Tipo (ADMINISTRADOR / VENDEDOR): ");
        String tipo = leerDeLista("ADMINISTRADOR", "VENDEDOR");
        System.out.print("Salario: ");
        double salario = leerDecimalPositivo();
        System.out.print("Bono: ");
        double bono = leerDecimal();
        System.out.print("Fecha de contratación (AAAA-MM-DD): ");
        LocalDate fechaContratacion = leerFecha();
        System.out.print("Estado (ACTIVO / SUSPENDIDO / DESPEDIDO): ");
        String estado = leerDeLista("ACTIVO", "SUSPENDIDO", "DESPEDIDO");

        LocalDate fechaDespedida = null;
        String motivo = null;

        if (estado.equals("SUSPENDIDO")) {
            System.out.print("Motivo de suspensión (obligatorio): ");
            motivo = leerTextoNoVacio();
        } else if (estado.equals("DESPEDIDO")) {
            System.out.print("Fecha de despedida (AAAA-MM-DD, >= " + fechaContratacion + "): ");
            fechaDespedida = leerFechaDespedidaObligatoria(fechaContratacion);
            System.out.print("Motivo de despido (obligatorio): ");
            motivo = leerTextoNoVacio();
        }

        empleadoController.actualizar(
                idPersona, dni, primerNombre, segundoNombre,
                apellidoPaterno, apellidoMaterno, direccion, distrito,
                codigoPostal, telefono, correo,
                idEmpleado, idUsuario, tipo, salario, bono,
                fechaContratacion, fechaDespedida, estado, motivo
        );
    }

    private void eliminarEmpleado() {
        System.out.print("\nIngrese el ID del empleado a eliminar (ej. EMP-0001): ");
        String idEmpleado = leerIdEmpleado();
        empleadoController.eliminar(idEmpleado);
    }

    // =====================================================================
    //                      CLIENTE
    // =====================================================================
    private void registrarCliente() {
        System.out.println("--- REGISTRAR CLIENTE ---");
        System.out.print("idPersona (ej. PER-0009): ");
        String idPersona = leerIdPersona();
        System.out.print("DNI (8 dígitos): ");
        String dni = leerDni();
        System.out.print("Primer nombre: ");
        String primerNombre = leerSoloLetras();
        System.out.print("Segundo nombre (opcional): ");
        String segundoNombre = leerSoloLetrasOpcional();
        if (segundoNombre.isBlank()) segundoNombre = null;
        System.out.print("Apellido paterno: ");
        String apellidoPaterno = leerSoloLetras();
        System.out.print("Apellido materno: ");
        String apellidoMaterno = leerSoloLetras();
        System.out.print("Dirección: ");
        String direccion = leerTextoNoVacio();
        System.out.print("Distrito: ");
        String distrito = leerSoloLetras();
        System.out.print("Código postal (5 dígitos): ");
        String codigoPostal = leerCodigoPostal();
        System.out.print("Teléfono (9 dígitos, empieza con 9): ");
        String telefono = leerTelefono();
        System.out.print("Correo: ");
        String correo = leerCorreo();

        System.out.print("idCliente (ej. CLI-0004): ");
        String idCliente = leerIdCliente();
        System.out.print("idNivelCliente (entero positivo): ");
        String idNivelCliente = String.valueOf(leerEnteroPositivo());
        System.out.print("Fecha de registro (AAAA-MM-DD, no futura): ");
        LocalDate fechaRegistro = leerFechaNoFutura();

        clienteController.registrar(
                idPersona, dni, primerNombre, segundoNombre,
                apellidoPaterno, apellidoMaterno, direccion, distrito,
                codigoPostal, telefono, correo,
                idCliente, idNivelCliente, fechaRegistro
        );
    }

    private void buscarCliente() {
        System.out.print("\nIngrese el ID del cliente a buscar (ej. CLI-0001): ");
        String idCliente = leerIdCliente();
        clienteController.mostrarPorId(idCliente);
    }

    private void modificarCliente() {
        System.out.println("--- MODIFICAR CLIENTE ---");
        System.out.print("idPersona (ej. PER-0006): ");
        String idPersona = leerIdPersona();
        System.out.print("DNI (8 dígitos): ");
        String dni = leerDni();
        System.out.print("Primer nombre: ");
        String primerNombre = leerSoloLetras();
        System.out.print("Segundo nombre (opcional): ");
        String segundoNombre = leerSoloLetrasOpcional();
        if (segundoNombre.isBlank()) segundoNombre = null;
        System.out.print("Apellido paterno: ");
        String apellidoPaterno = leerSoloLetras();
        System.out.print("Apellido materno: ");
        String apellidoMaterno = leerSoloLetras();
        System.out.print("Dirección: ");
        String direccion = leerTextoNoVacio();
        System.out.print("Distrito: ");
        String distrito = leerSoloLetras();
        System.out.print("Código postal (5 dígitos): ");
        String codigoPostal = leerCodigoPostal();
        System.out.print("Teléfono (9 dígitos, empieza con 9): ");
        String telefono = leerTelefono();
        System.out.print("Correo: ");
        String correo = leerCorreo();

        System.out.print("idCliente (ej. CLI-0001): ");
        String idCliente = leerIdCliente();
        System.out.print("idNivelCliente (entero positivo): ");
        String idNivelCliente = String.valueOf(leerEnteroPositivo());
        System.out.print("Fecha de registro (AAAA-MM-DD, no futura): ");
        LocalDate fechaRegistro = leerFechaNoFutura();

        clienteController.actualizar(
                idPersona, dni, primerNombre, segundoNombre,
                apellidoPaterno, apellidoMaterno, direccion, distrito,
                codigoPostal, telefono, correo,
                idCliente, idNivelCliente, fechaRegistro
        );
    }

    private void eliminarCliente() {
        System.out.print("\nIngrese el ID del cliente a eliminar (ej. CLI-0001): ");
        String idCliente = leerIdCliente();
        clienteController.eliminar(idCliente);
    }

    // =====================================================================
    //                      PRODUCTO
    // =====================================================================
    private void registrarProducto() {
        System.out.println("--- REGISTRAR PRODUCTO ---");
        System.out.print("Codigo (ej. POL-003): ");
        String codigo = leerId();
        System.out.print("Nombre: ");
        String nombre = leerTextoNoVacio();
        System.out.print("Descripcion: ");
        String descripcion = leerTextoNoVacio();
        System.out.print("Precio: ");
        double precio = leerDecimalPositivo();
        System.out.print("ID Genero: ");
        int idGenero = leerEnteroPositivo();
        System.out.print("ID Categoria (1=Polo, 2=Jean, 3=Hoodie, 4=Buzo): ");
        int idCategoria = leerEnteroPositivo();
        System.out.print("Activo (ACTIVO / INACTIVO o S / N): ");
        String activo = leerActivo();
        productoController.registrar(0, codigo, nombre, descripcion, precio, idGenero, idCategoria, activo);
    }

    private void buscarProducto() {
        System.out.print("\nIngrese el ID del producto a buscar: ");
        int idProductoBuscado = leerEnteroPositivo();
        productoController.mostrarProductoPorId(idProductoBuscado);
    }

    private void modificarProducto() {
        System.out.println("--- MODIFICAR PRODUCTO ---");
        System.out.print("ID Producto a modificar: ");
        int idProducto = leerEnteroPositivo();
        System.out.print("Nuevo nombre: ");
        String nombre = leerTextoNoVacio();
        System.out.print("Nueva descripción: ");
        String descripcion = leerTextoNoVacio();
        System.out.print("Nuevo precio: ");
        double precio = leerDecimalPositivo();
        System.out.print("Activo (ACTIVO / INACTIVO o S / N): ");
        String activo = leerActivo();
        productoController.actualizarProducto(idProducto, nombre, descripcion, precio, activo);
    }

    private void eliminarProducto() {
        System.out.print("\nIngrese el ID del producto a eliminar: ");
        int idProducto = leerEnteroPositivo();
        productoController.eliminarProducto(idProducto);
    }

    // =====================================================================
    //                      VENTA Y DETALLE_VENTA
    // =====================================================================
    private void registrarVenta(String idEmpleado) {
        List<DetalleVentaModel> detalles = new ArrayList<>();

        System.out.println("\n===== REGISTRAR VENTA =====");

        System.out.print("idCliente (ej. CLI-0001): ");
        String idCliente = leerIdCliente();

        System.out.print("Fecha (AAAA-MM-DD, no futura): ");
        String fechaHora = leerFechaNoFutura().toString();

        double total = 0;
        String estado = "REGISTRADA";

        while (true) {
            System.out.println("\n--- AGREGAR PRODUCTO ---");

            varianteProductoController.mostrarTodos();

            System.out.print("ID Variante: ");
            int idVariante = leerEnteroPositivo();

            ProductoVentaModel producto = varianteProductoController.buscarParaVenta(idVariante);

            if (producto == null) {
                System.out.println("La variante no existe o el producto está inactivo.");
                continue;
            }

            System.out.println("\nProducto encontrado:");
            System.out.println("Nombre: " + producto.getNombreProducto());
            System.out.println("Talla: " + producto.getTalla());
            System.out.println("Color: " + producto.getColor());
            System.out.println("Precio: S/ " + producto.getPrecio());
            System.out.println("Stock disponible: " + producto.getStock());

            System.out.print("Cantidad: ");
            int cantidad = leerEnteroPositivo();

            if (cantidad > producto.getStock()) {
                System.out.println("Stock insuficiente.");
                continue;
            }

            double precioUnitario = producto.getPrecio();
            // mismo cálculo que la interfaz gráfica: incluye el descuento por volumen del producto
            double subtotal = varianteProductoController.calcularSubtotal(producto, cantidad);

            total += subtotal;

            System.out.println("Subtotal: S/ " + subtotal);
            System.out.println("Total acumulado: S/ " + total);

            detalles.add(new DetalleVentaModel(0, 0, idVariante, cantidad, precioUnitario, subtotal));

            System.out.print("\n¿Desea agregar otro producto? (S/N): ");
            String respuesta = leerDeLista("S", "N");

            if (respuesta.equals("N")) {
                break;
            }
        }

        System.out.print("Método de pago (EFECTIVO / TARJETA / YAPE / PLIN / TRANSFERENCIA): ");
        String metodoPago = leerDeLista(Validador.METODOS_PAGO);

        System.out.println("\n===== RESUMEN DE VENTA =====");
        System.out.println("Cliente: " + idCliente);
        System.out.println("Total: S/ " + total);

        int idVenta = ventaController.registrarVentaConDetalles(
                idEmpleado,
                idCliente,
                fechaHora,
                total,
                estado,
                metodoPago,
                detalles
        );

        if (idVenta == -1) {
            System.out.println("No se pudo registrar la venta.");
            return;
        }

        System.out.println("\nVenta registrada correctamente.");
        System.out.println("Código de venta: " + idVenta);
    }

    private void buscarVenta() {
        System.out.print("\nIngrese el ID de la venta a buscar: ");
        int idVenta = leerEnteroPositivo();
        ventaController.mostrarVentaPorCodigo(idVenta);
    }

    private void modificarVenta(EmpleadoModel actor) {
        System.out.println("--- MODIFICAR VENTA ---");
        System.out.print("ID Venta: ");
        int idVenta = leerEnteroPositivo();
        System.out.print("Nuevo total: ");
        double total = leerDecimal();
        System.out.print("Nuevo estado (REGISTRADA / ANULADA): ");
        String estado = leerEstado();
        ventaController.actualizarVenta(actor, idVenta, total, estado);
    }

    private void eliminarVenta(EmpleadoModel actor) {
        System.out.print("\nIngrese el ID de la venta a eliminar: ");
        int idVenta = leerEnteroPositivo();
        ventaController.eliminarVenta(actor, idVenta);
    }

    private void registrarDetalleVenta() {
        System.out.println("--- REGISTRAR DETALLE DE VENTA ---");
        System.out.print("idVenta: ");
        int idVenta = leerEnteroPositivo();
        System.out.print("idVariante: ");
        int idVariante = leerEnteroPositivo();
        System.out.print("Cantidad: ");
        int cantidad = leerEnteroPositivo();
        System.out.print("Precio Unitario: ");
        double precioUnitario = leerDecimalPositivo();
        double subtotal = Math.round(cantidad * precioUnitario * 100.0) / 100.0;
        System.out.println("Subtotal calculado: " + subtotal);
        detalleVentaController.registrar(0, idVenta, idVariante, cantidad, precioUnitario, subtotal);
    }

    private void buscarDetalleVenta() {
        System.out.print("\nIngrese el ID del detalle de venta a buscar: ");
        int idDetalle = leerEnteroPositivo();
        detalleVentaController.mostrarDetallePorCodigo(idDetalle);
    }

    private void modificarDetalleVenta() {
        System.out.println("--- MODIFICAR DETALLE DE VENTA ---");
        System.out.print("ID Detalle: ");
        int idDetalle = leerEnteroPositivo();
        System.out.print("Nueva cantidad: ");
        int cantidad = leerEnteroPositivo();
        System.out.print("Nuevo precio unitario: ");
        double precioUnitario = leerDecimalPositivo();
        double subtotal = Math.round(cantidad * precioUnitario * 100.0) / 100.0;
        System.out.println("Subtotal calculado: " + subtotal);
        detalleVentaController.actualizarDetalle(idDetalle, cantidad, precioUnitario, subtotal);
    }

    private void eliminarDetalleVenta() {
        System.out.print("\nIngrese el ID del detalle de venta a eliminar: ");
        int idDetalle = leerEnteroPositivo();
        detalleVentaController.eliminarDetalle(idDetalle);
    }

    // =====================================================================
    //                      NIVEL_CLIENTE
    // =====================================================================
    private void registrarNivel() {
        System.out.println("--- REGISTRAR NIVEL DE CLIENTE ---");
        System.out.print("Nombre: ");
        String nombre = leerTextoNoVacio();
        System.out.print("Monto minimo: ");
        double montoMinimo = leerDecimal();
        nivelClienteController.registrar(0, nombre, montoMinimo);
    }

    private void buscarNivel() {
        System.out.print("\nIngrese el ID del nivel a buscar: ");
        int idNivel = leerEnteroPositivo();
        nivelClienteController.mostrarNivelPorCodigo(idNivel);
    }

    private void modificarNivel() {
        System.out.println("--- MODIFICAR NIVEL DE CLIENTE ---");
        System.out.print("ID Nivel: ");
        int idNivel = leerEnteroPositivo();
        System.out.print("Nuevo nombre: ");
        String nombre = leerTextoNoVacio();
        System.out.print("Nuevo monto mínimo: ");
        double montoMinimo = leerDecimal();
        nivelClienteController.actualizarNivel(idNivel, nombre, montoMinimo);
    }

    private void eliminarNivel() {
        System.out.print("\nIngrese el ID del nivel a eliminar: ");
        int idNivel = leerEnteroPositivo();
        nivelClienteController.eliminarNivel(idNivel);
    }

    // =====================================================================
    //                      USUARIO
    // =====================================================================
    private void registrarUsuario() {
        System.out.println("--- REGISTRAR USUARIO ---");
        System.out.print("Nombre de usuario: ");
        String usuario = leerId();
        System.out.print("Contraseña: ");
        String contrasena = leerTextoNoVacio();
        System.out.print("Activo (ACTIVO / INACTIVO o S / N): ");
        String activo = leerActivo();
        usuarioController.registrar(0, usuario, contrasena, activo);
    }

    private void buscarUsuario() {
        System.out.print("\nIngrese el ID del usuario a buscar: ");
        int idUsuario = leerEnteroPositivo();
        usuarioController.mostrarUsuarioPorCodigo(idUsuario);
    }

    private void modificarUsuario() {
        System.out.println("--- MODIFICAR USUARIO ---");
        System.out.print("ID Usuario: ");
        int idUsuario = leerEnteroPositivo();
        System.out.print("Nuevo nombre de usuario: ");
        String usuario = leerId();
        System.out.print("Nueva contraseña: ");
        String contrasena = leerTextoNoVacio();
        System.out.print("Activo (ACTIVO / INACTIVO o S / N): ");
        String activo = leerActivo();
        usuarioController.actualizarUsuario(idUsuario, usuario, contrasena, activo);
    }

    private void eliminarUsuario() {
        System.out.print("\nIngrese el ID del usuario a eliminar: ");
        int idUsuario = leerEnteroPositivo();
        usuarioController.eliminarUsuario(idUsuario);
    }

    // =====================================================================
    //                      GENERO
    // =====================================================================
    private void registrarGenero() {
        System.out.println("--- REGISTRAR GÉNERO ---");
        System.out.print("Nombre del género: ");
        String nombre = leerSoloLetras();
        generoController.registrar(0, nombre);
    }

    private void buscarGenero() {
        System.out.print("\nIngrese el ID del género a buscar: ");
        int idGenero = leerEnteroPositivo();
        generoController.mostrarGeneroPorCodigo(idGenero);
    }

    private void modificarGenero() {
        System.out.println("--- MODIFICAR GÉNERO ---");
        System.out.print("ID Género: ");
        int idGenero = leerEnteroPositivo();
        System.out.print("Nuevo nombre: ");
        String nombre = leerSoloLetras();
        generoController.actualizarGenero(idGenero, nombre);
    }

    private void eliminarGenero() {
        System.out.print("\nIngrese el ID del género a eliminar: ");
        int idGenero = leerEnteroPositivo();
        generoController.eliminarGenero(idGenero);
    }

    // =====================================================================
    //                      CATEGORIA
    // =====================================================================
    private void registrarCategoria() {
        System.out.println("--- REGISTRAR CATEGORÍA ---");
        System.out.print("Nombre de la categoría: ");
        String nombre = leerSoloLetras();
        categoriaController.registrar(0, nombre);
    }

    private void buscarCategoria() {
        System.out.print("\nIngrese el ID de la categoría a buscar: ");
        int idCategoria = leerEnteroPositivo();
        categoriaController.mostrarCategoriaPorCodigo(idCategoria);
    }

    private void modificarCategoria() {
        System.out.println("--- MODIFICAR CATEGORÍA ---");
        System.out.print("ID Categoría: ");
        int idCategoria = leerEnteroPositivo();
        System.out.print("Nuevo nombre: ");
        String nombre = leerSoloLetras();
        categoriaController.actualizarCategoria(idCategoria, nombre);
    }

    private void eliminarCategoria() {
        System.out.print("\nIngrese el ID de la categoría a eliminar: ");
        int idCategoria = leerEnteroPositivo();
        categoriaController.eliminarCategoria(idCategoria);
    }

    // =====================================================================
    //                      VARIANTE_PRODUCTO
    // =====================================================================
    private void registrarVarianteProducto() {
        System.out.println("--- REGISTRAR VARIANTE DE PRODUCTO ---");
        System.out.print("ID Producto: ");
        int idProducto = leerEnteroPositivo();
        System.out.print("Talla (XS, S, M, L, XL, XXL o 20..49): ");
        String talla = leerTalla();
        System.out.print("Color: ");
        String color = leerSoloLetras();
        System.out.print("Stock: ");
        int stock = leerEntero();
        varianteProductoController.registrar(0, idProducto, talla, color, stock);
    }

    private void buscarVarianteProducto() {
        System.out.print("\nIngrese el ID de la variante a buscar: ");
        int idVariante = leerEnteroPositivo();
        varianteProductoController.mostrarVariantePorCodigo(idVariante);
    }

    private void modificarVarianteProducto() {
        System.out.println("--- MODIFICAR VARIANTE DE PRODUCTO ---");
        System.out.print("ID Variante: ");
        int idVariante = leerEnteroPositivo();
        System.out.print("Nueva talla (XS, S, M, L, XL, XXL o 20..49): ");
        String talla = leerTalla();
        System.out.print("Nuevo color: ");
        String color = leerSoloLetras();
        System.out.print("Nuevo stock: ");
        int stock = leerEntero();
        varianteProductoController.actualizarVariante(idVariante, talla, color, stock);
    }

    private void eliminarVarianteProducto() {
        System.out.print("\nIngrese el ID de la variante a eliminar: ");
        int idVariante = leerEnteroPositivo();
        varianteProductoController.eliminarVariante(idVariante);
    }

    // =====================================================================
    //                      PAGO
    // =====================================================================
    private void registrarPago() {
        System.out.println("--- REGISTRAR PAGO ---");
        System.out.print("ID Venta: ");
        int idVenta = leerEnteroPositivo();
        System.out.print("Método de pago (EFECTIVO / TARJETA / YAPE / PLIN / TRANSFERENCIA): ");
        String metodoPago = leerDeLista(Validador.METODOS_PAGO);
        System.out.print("Monto: ");
        double monto = leerDecimalPositivo();
        System.out.print("Fecha de pago (AAAA-MM-DD, no futura): ");
        String fechaPago = leerFechaNoFutura().toString();
        pagoController.registrar(0, idVenta, metodoPago, monto, fechaPago);
    }

    private void buscarPago() {
        System.out.print("\nIngrese el ID del pago a buscar: ");
        int idPago = leerEnteroPositivo();
        pagoController.mostrarPagoPorCodigo(idPago);
    }

    private void modificarPago() {
        System.out.println("--- MODIFICAR PAGO ---");
        System.out.print("ID Pago: ");
        int idPago = leerEnteroPositivo();
        System.out.print("Nuevo método de pago (EFECTIVO / TARJETA / YAPE / PLIN / TRANSFERENCIA): ");
        String metodoPago = leerDeLista(Validador.METODOS_PAGO);
        System.out.print("Nuevo monto: ");
        double monto = leerDecimalPositivo();
        System.out.print("Nueva fecha de pago (AAAA-MM-DD, no futura): ");
        String fechaPago = leerFechaNoFutura().toString();
        pagoController.actualizarPago(idPago, metodoPago, monto, fechaPago);
    }

    private void eliminarPago() {
        System.out.print("\nIngrese el ID del pago a eliminar: ");
        int idPago = leerEnteroPositivo();
        pagoController.eliminarPago(idPago);
    }

    // =====================================================================
    //                      RECLAMO
    // =====================================================================
    private void registrarReclamo() {
        System.out.println("--- REGISTRAR RECLAMO ---");
        System.out.print("ID Cliente (ej. CLI-0001): ");
        String idCliente = leerIdCliente();
        System.out.print("ID Venta (0 si no aplica): ");
        int idVenta = leerEntero();
        System.out.print("ID Empleado que registra (ej. EMP-0002): ");
        String idEmpleadoRegistro = leerIdEmpleado();
        System.out.print("Tipo (PRODUCTO_DEFECTUOSO / TALLA_INCORRECTA / ATENCION / COBRO / OTRO): ");
        String tipo = leerDeLista(Validador.TIPOS_RECLAMO);
        System.out.print("Descripción: ");
        String descripcion = leerTextoNoVacio();
        System.out.print("Fecha de registro (AAAA-MM-DD, no futura): ");
        String fechaRegistro = leerFechaNoFutura().toString();
        System.out.print("Estado (PENDIENTE / EN_PROCESO / RESUELTO / RECHAZADO): ");
        String estado = leerDeLista(Validador.ESTADOS_RECLAMO);

        String idEmpleadoResolucion = null;
        String respuesta = null;
        String fechaResolucion = null;

        if (estado.equals("RESUELTO") || estado.equals("RECHAZADO")) {
            System.out.print("ID Empleado que resolvió (ej. EMP-0001): ");
            idEmpleadoResolucion = leerIdEmpleado();
            System.out.print("Respuesta de resolución (obligatoria): ");
            respuesta = leerTextoNoVacio();
            System.out.print("Fecha de resolución (AAAA-MM-DD): ");
            fechaResolucion = leerFechaNoFutura().toString();
        }

        reclamoController.registrar(0, idCliente, idVenta, idEmpleadoRegistro,
                idEmpleadoResolucion, tipo, descripcion, fechaRegistro, estado, respuesta, fechaResolucion);
    }

    private void buscarReclamo() {
        System.out.print("\nIngrese el ID del reclamo a buscar: ");
        int idReclamo = leerEnteroPositivo();
        reclamoController.mostrarReclamoPorCodigo(idReclamo);
    }

    private void modificarReclamo() {
        System.out.println("--- MODIFICAR RECLAMO ---");
        System.out.print("ID Reclamo: ");
        int idReclamo = leerEnteroPositivo();
        System.out.print("Nuevo tipo (PRODUCTO_DEFECTUOSO / TALLA_INCORRECTA / ATENCION / COBRO / OTRO): ");
        String tipo = leerDeLista(Validador.TIPOS_RECLAMO);
        System.out.print("Nueva descripción: ");
        String descripcion = leerTextoNoVacio();
        System.out.print("Estado (PENDIENTE / EN_PROCESO / RESUELTO / RECHAZADO): ");
        String estado = leerDeLista(Validador.ESTADOS_RECLAMO);

        String idEmpleadoResolucion = null;
        String respuesta = null;
        String fechaResolucion = null;

        if (estado.equals("RESUELTO") || estado.equals("RECHAZADO")) {
            System.out.print("ID Empleado que resolvió (ej. EMP-0001): ");
            idEmpleadoResolucion = leerIdEmpleado();
            System.out.print("Respuesta de resolución (obligatoria): ");
            respuesta = leerTextoNoVacio();
            System.out.print("Fecha de resolución (AAAA-MM-DD): ");
            fechaResolucion = leerFechaNoFutura().toString();
        }

        reclamoController.actualizarReclamoCompleto(idReclamo, tipo, descripcion, estado,
                idEmpleadoResolucion, respuesta, fechaResolucion);
    }

    private void eliminarReclamo() {
        System.out.print("\nIngrese el ID del reclamo a eliminar: ");
        int idReclamo = leerEnteroPositivo();
        reclamoController.eliminarReclamo(idReclamo);
    }

    // =====================================================================
    //                      MOVIMIENTO_STOCK
    // =====================================================================
    private void registrarMovimientoStock() {
        System.out.println("--- REGISTRAR MOVIMIENTO DE STOCK ---");
        System.out.print("ID Variante: ");
        int idVariante = leerEnteroPositivo();
        System.out.print("ID Venta (0 si no aplica): ");
        int idVenta = leerEntero();
        System.out.print("Tipo (INGRESO / SALIDA_VENTA / ENTRADA_ANULACION / AJUSTE): ");
        String tipo = leerDeLista(Validador.TIPOS_MOVIMIENTO);
        System.out.print("Cantidad: ");
        int cantidad = leerEnteroPositivo();
        System.out.print("Stock resultante: ");
        int stockResultante = leerEntero();
        System.out.print("Fecha (AAAA-MM-DD, no futura): ");
        String fecha = leerFechaNoFutura().toString();
        System.out.print("Observación (opcional): ");
        String observacion = leerTextoOpcional();
        if (observacion.isBlank()) observacion = null;

        movimientoStockController.registrar(0, idVariante, idVenta, tipo, cantidad, stockResultante, fecha, observacion);
    }

    private void buscarMovimientoStock() {
        System.out.print("\nIngrese el ID del movimiento a buscar: ");
        int idMovimiento = leerEnteroPositivo();
        movimientoStockController.mostrarMovimientoPorCodigo(idMovimiento);
    }

    private void modificarMovimientoStock() {
        System.out.println("--- MODIFICAR MOVIMIENTO DE STOCK ---");
        System.out.print("ID Movimiento: ");
        int idMovimiento = leerEnteroPositivo();
        System.out.print("Nueva cantidad: ");
        int cantidad = leerEnteroPositivo();
        System.out.print("Nuevo stock resultante: ");
        int stockResultante = leerEntero();
        System.out.print("Nueva fecha (AAAA-MM-DD, no futura): ");
        String fecha = leerFechaNoFutura().toString();
        System.out.print("Nueva observación (opcional): ");
        String observacion = leerTextoOpcional();
        if (observacion.isBlank()) observacion = null;

        movimientoStockController.actualizarMovimiento(idMovimiento, cantidad, stockResultante, fecha, observacion);
    }

    private void eliminarMovimientoStock() {
        System.out.print("\nIngrese el ID del movimiento a eliminar: ");
        int idMovimiento = leerEnteroPositivo();
        movimientoStockController.eliminarMovimiento(idMovimiento);
    }

    // =====================================================================
    //                      STORED PROCEDURE: REPORTE DESEMPEÑO
    // =====================================================================
    private void consultarReporteDesempenoProductos() {
        System.out.println("\n--- REPORTE DE DESEMPEÑO E INVENTARIO DE PRODUCTOS (SP) ---");
        categoriaController.mostrarTodos();
        System.out.print("Ingrese ID Categoría a filtrar (0 para todas las categorías): ");
        int idCategoria = leerEntero();
        productoController.consultarReporteDesempeno(idCategoria == 0 ? null : idCategoria);
    }

    // =====================================================================
    //                      MÉTODOS DE VALIDACIÓN
    // =====================================================================
    private static final String REGEX_LETRAS = "[A-Za-zÁÉÍÓÚÜÑáéíóúüñ]+( [A-Za-zÁÉÍÓÚÜÑáéíóúüñ]+)*";
    private static final String REGEX_CORREO = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$";

    //Lee una línea y exige que NO esté vacía.
    private static String leerTextoNoVacio() {
        while (true) {
            String texto = scanner.nextLine().trim();
            if (!texto.isEmpty()) return texto;
            System.out.print("  [!] No puede estar vacío. Intente de nuevo: ");
        }
    }

    //Lee texto que puede quedar vacío (devuelve "" si está vacío).
    private static String leerTextoOpcional() {
        return scanner.nextLine().trim();
    }

    //Solo letras (con tildes, ñ) y espacios: nombres, apellidos, distrito.
    private static String leerSoloLetras() {
        while (true) {
            String texto = scanner.nextLine().trim();
            if (texto.matches(REGEX_LETRAS)) return texto;
            System.out.print("  [!] Solo se permiten letras (sin números ni símbolos). Intente de nuevo: ");
        }
    }

    //Solo letras, pero permite dejarlo vacío (segundo nombre).
    private static String leerSoloLetrasOpcional() {
        while (true) {
            String texto = scanner.nextLine().trim();
            if (texto.isEmpty() || texto.matches(REGEX_LETRAS)) return texto;
            System.out.print("  [!] Solo se permiten letras o deje vacío. Intente de nuevo: ");
        }
    }

    //Identificadores: letras, números y guiones, sin espacios (ej. POL-001, admin).
    private static String leerId() {
        while (true) {
            String texto = scanner.nextLine().trim();
            if (texto.matches("[A-Za-z0-9_-]+")) return texto;
            System.out.print("  [!] Solo letras, números o guiones, sin espacios. Intente de nuevo: ");
        }
    }

    private static String leerIdPersona() {
        while (true) {
            String texto = scanner.nextLine().trim().toUpperCase();
            if (Validador.esIdPersona(texto)) return texto;
            System.out.print("  [!] Formato inválido. Use PER-0001 (4 dígitos): ");
        }
    }

    private static String leerIdEmpleado() {
        while (true) {
            String texto = scanner.nextLine().trim().toUpperCase();
            if (Validador.esIdEmpleado(texto)) return texto;
            System.out.print("  [!] Formato inválido. Use EMP-0001 (4 dígitos): ");
        }
    }

    private static String leerIdCliente() {
        while (true) {
            String texto = scanner.nextLine().trim().toUpperCase();
            if (Validador.esIdCliente(texto)) return texto;
            System.out.print("  [!] Formato inválido. Use CLI-0001 (4 dígitos): ");
        }
    }

    private static String leerTalla() {
        while (true) {
            String texto = scanner.nextLine().trim().toUpperCase();
            if (Validador.esTallaValida(texto)) return texto;
            System.out.print("  [!] Talla inválida. Use XS, S, M, L, XL, XXL o un número entre 20 y 49: ");
        }
    }

    private static int leerAnio() {
        while (true) {
            int anio = leerEnteroPositivo();
            if (Validador.esAnioValido(anio)) return anio;
            System.out.print("  [!] Ingrese un año válido (2000 - 2100): ");
        }
    }

    private static int leerMes() {
        while (true) {
            int mes = leerEnteroPositivo();
            if (Validador.esMesValido(mes)) return mes;
            System.out.print("  [!] Ingrese un mes válido (1 - 12): ");
        }
    }

    //DNI peruano: exactamente 8 dígitos.
    private static String leerDni() {
        while (true) {
            String texto = scanner.nextLine().trim();
            if (texto.matches("\\d{8}")) return texto;
            System.out.print("  [!] El DNI debe tener exactamente 8 números. Intente de nuevo: ");
        }
    }

    //Teléfono móvil peruano: 9 dígitos y empieza con 9.
    private static String leerTelefono() {
        while (true) {
            String texto = scanner.nextLine().trim();
            if (texto.matches("9\\d{8}")) return texto;
            System.out.print("  [!] El teléfono debe tener 9 números y empezar con 9. Intente de nuevo: ");
        }
    }

    //Código postal: solo 5 dígitos (formato de Perú).
    private static String leerCodigoPostal() {
        while (true) {
            String texto = scanner.nextLine().trim();
            if (texto.matches("\\d{5}")) return texto;
            System.out.print("  [!] El código postal debe tener 5 números. Intente de nuevo: ");
        }
    }

    //Correo con formato usuario@dominio.com
    private static String leerCorreo() {
        while (true) {
            String texto = scanner.nextLine().trim();
            if (texto.matches(REGEX_CORREO)) return texto;
            System.out.print("  [!] Correo inválido (ej: nombre@correo.com). Intente de nuevo: ");
        }
    }

    //Número entero positivo (0 o más).
    private static int leerEntero() {
        while (true) {
            String texto = scanner.nextLine().trim();
            if (texto.matches("\\d{1,9}")) return Integer.parseInt(texto);
            System.out.print("  [!] Ingrese solo números enteros (sin letras ni decimales). Intente de nuevo: ");
        }
    }

    // Número decimal positivo (acepta 10.50 o 10,50).
    private static double leerDecimal() {
        while (true) {
            String texto = scanner.nextLine().trim().replace(',', '.');
            if (texto.matches("\\d+(\\.\\d{1,2})?")) return Double.parseDouble(texto);
            System.out.print("  [!] Ingrese un número válido (ej: 25 o 25.50). Intente de nuevo: ");
        }
    }

    //Entero de 1 en adelante (ids y cantidades).
    private static int leerEnteroPositivo() {
        while (true) {
            int numero = leerEntero();
            if (Validador.esEnteroPositivo(numero)) return numero;
            System.out.print("  [!] Debe ser un número mayor que 0. Intente de nuevo: ");
        }
    }

    //Decimal MAYOR que 0 (total, precio, salario). Rechaza 0 y negativos.
    private static double leerDecimalPositivo() {
        while (true) {
            double numero = leerDecimal();
            if (Validador.esPositivo(numero)) return numero;
            System.out.print("  [!] Debe ser mayor que 0. Intente de nuevo: ");
        }
    }

    //ACTIVO o INACTIVO (usuario, producto). Devuelve S o N normalizado para la BD.
    private static String leerActivo() {
        String opcion = leerDeLista(Validador.ESTADOS_ACTIVO);
        return Validador.normalizarActivoDB(opcion);
    }

    //REGISTRADA o ANULADA (venta).
    private static String leerEstado() {
        return leerDeLista(Validador.ESTADOS);
    }

    //Fecha real que no sea futura.
    private static LocalDate leerFechaNoFutura() {
        while (true) {
            LocalDate fecha = leerFecha();
            if (Validador.esFechaNoFutura(fecha)) return fecha;
            System.out.print("  [!] La fecha no puede ser futura. Intente de nuevo: ");
        }
    }

    //Fecha de despedida obligatoria: válida y no anterior a la contratación.
    private static LocalDate leerFechaDespedidaObligatoria(LocalDate contratacion) {
        while (true) {
            LocalDate fecha = leerFecha();
            if (!fecha.isBefore(contratacion)) return fecha;
            System.out.print("  [!] No puede ser anterior a la contratación (" + contratacion + "). Intente de nuevo: ");
        }
    }

    //Fecha en formato AAAA-MM-DD.
    private static LocalDate leerFecha() {
        while (true) {
            String texto = scanner.nextLine().trim();
            try {
                return LocalDate.parse(texto);
            } catch (DateTimeParseException e) {
                System.out.print("  [!] Fecha inválida. Use AAAA-MM-DD (ej: 2026-11-25). Intente de nuevo: ");
            }
        }
    }

    //Acepta solo una de las opciones indicadas (sin importar mayúsculas).
    private static String leerDeLista(String... opciones) {
        while (true) {
            String texto = scanner.nextLine().trim().toUpperCase();
            for (String opcion : opciones) {
                if (opcion.equals(texto)) return opcion;
            }
            System.out.print("  [!] Opción inválida. Elija: " + String.join(" / ", opciones) + ": ");
        }
    }
}
