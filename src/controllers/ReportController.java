package controllers;

import dao.ProductoDAO;
import dao.impl.ProductoDAOImpl;
import models.EmpleadoModel;
import models.ReporteDesempenoProductoModel;
import net.sf.jasperreports.engine.JasperPrint;
import services.ReporteService;
import utils.NegocioException;
import utils.Validador;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Reportes JasperReports. Aquí se validan los parámetros y los permisos y se obtienen los datos;
 * ReporteService hace el trabajo con Jasper.
 *   Reporte 1 (BD):        View -> ReportController -> ReporteService -> consulta SQL del .jrxml -> MySQL
 *   Reporte 2 (colección): View -> ReportController -> ProductoDAO (CALL sp_reporte_desempeno_productos)
 *                          -> List<ReporteDesempenoProductoModel> -> ReporteService (JRBeanCollectionDataSource)
 */
public class ReportController {

    private final ReporteService reporteService = new ReporteService();
    private final ProductoDAO productoDAO = new ProductoDAOImpl();

    /**
     * Ventas del periodo. El ADMINISTRADOR ve las de todos; el VENDEDOR solo las suyas
     * (el filtro lo impone el Controller, no la vista).
     */
    public JasperPrint reporteVentasDesdeBD(EmpleadoModel actor, LocalDate desde, LocalDate hasta) throws NegocioException {
        if (actor == null) throw new NegocioException("No hay un usuario en sesión.");
        if (desde == null || hasta == null) throw new NegocioException("Indica la fecha inicial y la fecha final.");
        if (desde.isAfter(hasta)) throw new NegocioException("La fecha inicial no puede ser posterior a la final.");

        boolean admin = Validador.esAdministrador(actor.getTipo());
        Map<String, Object> params = new HashMap<>();
        params.put("FECHA_DESDE", desde.toString());
        params.put("FECHA_HASTA", hasta.toString());
        params.put("ID_EMPLEADO", admin ? "%" : actor.getIdEmpleado());
        params.put("ALCANCE", admin ? "Todos los vendedores" : "Mis ventas (" + actor.getNombreCompleto() + ")");
        return reporteService.desdeBaseDeDatos(ReporteService.PLANTILLA_VENTAS_BD, params);
    }

    /** Desempeño de productos (solo ADMINISTRADOR). idCategoria null o 0 = todas. */
    public JasperPrint reporteDesempenoDesdeColeccion(EmpleadoModel actor, Integer idCategoria,
                                                      String nombreCategoria) throws NegocioException {
        if (actor == null || !Validador.esAdministrador(actor.getTipo())) {
            throw new NegocioException("Solo un administrador puede generar el reporte de desempeño de productos.");
        }
        List<ReporteDesempenoProductoModel> datos = new ArrayList<>(productoDAO.consultarReporteDesempeno(idCategoria));
        // la colección se ordena por categoría (para agrupar) y, dentro de cada una, por ingresos descendentes
        datos.sort(Comparator.comparing(ReporteDesempenoProductoModel::getCategoria, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Comparator.comparingDouble(ReporteDesempenoProductoModel::getIngresosGenerados).reversed()));
        Map<String, Object> params = new HashMap<>();
        params.put("FILTRO", "Categoría: " + (nombreCategoria == null || nombreCategoria.isBlank() ? "Todas" : nombreCategoria)
                + "   ·   " + datos.size() + " producto(s)");
        return reporteService.desdeColeccion(ReporteService.PLANTILLA_DESEMPENO_COLECCION, params, datos);
    }

    public void exportarPdf(JasperPrint print, File destino) throws NegocioException {
        if (print == null || destino == null) throw new NegocioException("No hay un reporte que exportar.");
        reporteService.exportarPdf(print, destino);
    }
}
