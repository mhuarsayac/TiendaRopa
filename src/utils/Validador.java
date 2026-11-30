package utils;

import java.time.LocalDate;
import java.util.Arrays;

/**
 * Reglas de validación del negocio, compartidas por las vistas y los controladores.
 * Así, aunque una vista falle, el controlador igual rechaza datos inválidos (ej. total = -1).
 */
public final class Validador {

    private Validador() { }

    // ---------------------------------------------------------------
    // VALORES PERMITIDOS
    // ---------------------------------------------------------------
    public static final String ACTIVO = "ACTIVO";
    public static final String INACTIVO = "INACTIVO";
    public static final String REGISTRADA = "REGISTRADA";
    public static final String ANULADA = "ANULADA";
    /** Estados válidos para: usuario.activo, producto.activo */
    public static final String[] ESTADOS_ACTIVO = {ACTIVO, INACTIVO, "S", "N"};

    public static final String ADMINISTRADOR = "ADMINISTRADOR";
    public static final String VENDEDOR = "VENDEDOR";
    public static final String[] TIPOS_EMPLEADO = {ADMINISTRADOR, VENDEDOR};
    public static final String[] ESTADOS_EMPLEADO = {"ACTIVO", "SUSPENDIDO", "DESPEDIDO"};
    public static final String[] ESTADOS = {REGISTRADA, ANULADA};
    public static final String[] METODOS_PAGO = {"EFECTIVO", "TARJETA", "YAPE", "PLIN", "TRANSFERENCIA"};
    public static final String[] TIPOS_RECLAMO = {"PRODUCTO_DEFECTUOSO", "TALLA_INCORRECTA", "ATENCION", "COBRO", "OTRO"};
    public static final String[] ESTADOS_RECLAMO = {"PENDIENTE", "EN_PROCESO", "RESUELTO", "RECHAZADO"};
    public static final String[] TIPOS_MOVIMIENTO = {"INGRESO", "SALIDA_VENTA", "ENTRADA_ANULACION", "AJUSTE"};

    private static final String REGEX_LETRAS = "[A-Za-zÁÉÍÓÚÜÑáéíóúüñ]+( [A-Za-zÁÉÍÓÚÜÑáéíóúüñ]+)*";
    private static final String REGEX_CORREO = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$";
    private static final String REGEX_TALLA = "^(XS|S|M|L|XL|XXL|[2-4][0-9])$";

    // ---------------------------------------------------------------
    // NÚMEROS
    // ---------------------------------------------------------------
    /** Mayor que 0 (total, precio, salario, monto...). Rechaza 0, negativos, NaN e infinito. */
    public static boolean esPositivo(double valor) {
        return !Double.isNaN(valor) && !Double.isInfinite(valor) && valor > 0;
    }

    /** 0 o más (bono, monto mínimo...). */
    public static boolean esNoNegativo(double valor) {
        return !Double.isNaN(valor) && !Double.isInfinite(valor) && valor >= 0;
    }

    /** Entero de 1 en adelante (ids, cantidades). */
    public static boolean esEnteroPositivo(int valor) {
        return valor >= 1;
    }

    /** Entero de 0 en adelante (stock). */
    public static boolean esEnteroNoNegativo(int valor) {
        return valor >= 0;
    }

    // ---------------------------------------------------------------
    // TEXTO / FORMATOS
    // ---------------------------------------------------------------
    public static boolean noVacio(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }

    public static boolean esSoloLetras(String texto) {
        return texto != null && texto.trim().matches(REGEX_LETRAS);
    }

    public static boolean esSoloLetrasOpcional(String texto) {
        return texto == null || texto.trim().isEmpty() || texto.trim().matches(REGEX_LETRAS);
    }

    public static boolean estaEn(String valor, String... permitidos) {
        if (valor == null) return false;
        return Arrays.stream(permitidos).anyMatch(p -> p.equalsIgnoreCase(valor.trim()));
    }

    /** Rol del empleado (empleado.tipo) igual a ADMINISTRADOR. */
    public static boolean esAdministrador(String tipoEmpleado) {
        return estaEn(tipoEmpleado, ADMINISTRADOR);
    }

    public static boolean esEstadoActivoValido(String valor) {
        return estaEn(valor, ESTADOS_ACTIVO);
    }

    /** ¿El texto guardado en la BD significa "activo"? (tolera variantes comunes) */
    public static boolean esActivo(String valor) {
        return estaEn(valor, ACTIVO, "A", "S", "SI", "SÍ", "1", "TRUE");
    }

    /** Convierte ACTIVO/S/SI a 'S' y INACTIVO/N/NO a 'N' para guardar en ENUM('S','N') de MySQL. */
    public static String normalizarActivoDB(String valor) {
        return esActivo(valor) ? "S" : "N";
    }

    public static boolean esDni(String dni) {
        return dni != null && dni.trim().matches("\\d{8}");
    }

    /** Móvil peruano: 9 dígitos y empieza con 9. */
    public static boolean esTelefono(String telefono) {
        return telefono != null && telefono.trim().matches("9\\d{8}");
    }

    public static boolean esTelefonoOpcional(String telefono) {
        return telefono == null || telefono.trim().isEmpty() || esTelefono(telefono);
    }

    public static boolean esCodigoPostal(String codigoPostal) {
        return codigoPostal != null && codigoPostal.trim().matches("\\d{5}");
    }

    public static boolean esCodigoPostalOpcional(String codigoPostal) {
        return codigoPostal == null || codigoPostal.trim().isEmpty() || esCodigoPostal(codigoPostal);
    }

    public static boolean esCorreo(String correo) {
        return correo != null && correo.trim().matches(REGEX_CORREO);
    }

    public static boolean esCorreoOpcional(String correo) {
        return correo == null || correo.trim().isEmpty() || esCorreo(correo);
    }

    public static boolean esIdPersona(String id) {
        return id != null && id.trim().matches("^PER-\\d{4}$");
    }

    public static boolean esIdEmpleado(String id) {
        return id != null && id.trim().matches("^EMP-\\d{4}$");
    }

    public static boolean esIdCliente(String id) {
        return id != null && id.trim().matches("^CLI-\\d{4}$");
    }

    public static boolean esTallaValida(String talla) {
        return talla != null && talla.trim().toUpperCase().matches(REGEX_TALLA);
    }

    public static boolean esMetodoPagoValido(String metodo) {
        return estaEn(metodo, METODOS_PAGO);
    }

    public static boolean esTipoReclamoValido(String tipo) {
        return estaEn(tipo, TIPOS_RECLAMO);
    }

    public static boolean esEstadoReclamoValido(String estado) {
        return estaEn(estado, ESTADOS_RECLAMO);
    }

    public static boolean esTipoMovimientoValido(String tipo) {
        return estaEn(tipo, TIPOS_MOVIMIENTO);
    }

    public static boolean esCoherenteEstadoEmpleado(String estado, LocalDate fechaContratacion, LocalDate fechaDespedida, String motivo) {
        if (!estaEn(estado, ESTADOS_EMPLEADO) || fechaContratacion == null) return false;
        String est = estado.trim().toUpperCase();
        boolean tieneMotivo = noVacio(motivo);
        if (est.equals("ACTIVO")) {
            return fechaDespedida == null && !tieneMotivo;
        } else if (est.equals("SUSPENDIDO")) {
            return fechaDespedida == null && tieneMotivo;
        } else if (est.equals("DESPEDIDO")) {
            return fechaDespedida != null && !fechaDespedida.isBefore(fechaContratacion) && tieneMotivo;
        }
        return false;
    }

    public static boolean esCoherenteEstadoReclamo(String estado, String idEmpleadoResolucion, String respuesta, String fechaResolucion) {
        if (!esEstadoReclamoValido(estado)) return false;
        String est = estado.trim().toUpperCase();
        if (est.equals("RESUELTO") || est.equals("RECHAZADO")) {
            return noVacio(respuesta) && noVacio(fechaResolucion) && (idEmpleadoResolucion == null || esIdEmpleado(idEmpleadoResolucion));
        }
        return true;
    }

    public static boolean esAnioValido(int anio) {
        return anio >= 2000 && anio <= 2100;
    }

    public static boolean esMesValido(int mes) {
        return mes >= 1 && mes <= 12;
    }

    // ---------------------------------------------------------------
    // FECHAS
    // ---------------------------------------------------------------
    public static boolean esFechaNoFutura(LocalDate fecha) {
        return fecha != null && !fecha.isAfter(LocalDate.now());
    }

    /** Intenta leer AAAA-MM-DD; devuelve null si no es una fecha real. */
    public static LocalDate parsearFecha(String texto) {
        try {
            return LocalDate.parse(texto.trim());
        } catch (Exception e) {
            return null;
        }
    }
}
