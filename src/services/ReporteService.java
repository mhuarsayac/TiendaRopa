package services;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import utils.NegocioException;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Único punto de contacto con JasperReports: compila las plantillas .jrxml de la carpeta /reportes,
 * las llena (con una conexión JDBC o con una colección de objetos Java) y las exporta.
 * No conoce roles ni reglas de negocio: eso es de ReportController.
 */
public class ReporteService {

    public static final String PLANTILLA_VENTAS_BD = "reporte_ventas_bd.jrxml";
    public static final String PLANTILLA_DESEMPENO_COLECCION = "reporte_desempeno_coleccion.jrxml";

    private static final Map<String, JasperReport> COMPILADOS = new HashMap<>();

    /** REPORTE 1: el .jrxml trae su propia consulta SQL y se ejecuta con una conexión a MySQL. */
    public JasperPrint desdeBaseDeDatos(String plantilla, Map<String, Object> parametros) throws NegocioException {
        JasperReport reporte = compilar(plantilla);
        try (Connection cn = DatabaseConnector.getConnection()) {
            if (cn == null) throw new NegocioException("No hay conexión con la base de datos.");
            return JasperFillManager.fillReport(reporte, parametros, cn);
        } catch (JRException e) {
            throw new NegocioException("No se pudo generar el reporte: " + causa(e));
        } catch (java.sql.SQLException e) {
            throw new NegocioException("Error de base de datos al generar el reporte: " + e.getMessage());
        }
    }

    /** REPORTE 2: los datos son una colección de objetos Java (JRBeanCollectionDataSource), sin acceso a la BD. */
    public JasperPrint desdeColeccion(String plantilla, Map<String, Object> parametros,
                                      Collection<?> datos) throws NegocioException {
        JasperReport reporte = compilar(plantilla);
        try {
            return JasperFillManager.fillReport(reporte, parametros, new JRBeanCollectionDataSource(datos));
        } catch (JRException e) {
            throw new NegocioException("No se pudo generar el reporte: " + causa(e));
        }
    }

    public void exportarPdf(JasperPrint print, File destino) throws NegocioException {
        try {
            JasperExportManager.exportReportToPdfFile(print, destino.getAbsolutePath());
        } catch (JRException e) {
            throw new NegocioException("No se pudo exportar el PDF: " + causa(e));
        }
    }

    private static synchronized JasperReport compilar(String plantilla) throws NegocioException {
        JasperReport cacheado = COMPILADOS.get(plantilla);
        if (cacheado != null) return cacheado;
        try (InputStream in = abrir(plantilla)) {
            JasperReport r = JasperCompileManager.compileReport(in);
            COMPILADOS.put(plantilla, r);
            return r;
        } catch (NegocioException e) {
            throw e;
        } catch (Exception e) {
            throw new NegocioException("No se pudo compilar la plantilla " + plantilla + ": " + causa(e));
        }
    }

    /** Busca la plantilla en el classpath (/reportes) o en la carpeta reportes/ del proyecto. */
    private static InputStream abrir(String plantilla) throws Exception {
        InputStream cp = ReporteService.class.getResourceAsStream("/reportes/" + plantilla);
        if (cp != null) return cp;
        for (String base : new String[]{"reportes", "../reportes"}) {
            File f = new File(base, plantilla);
            if (f.isFile()) return new FileInputStream(f);
        }
        throw new NegocioException("No se encontró la plantilla de reporte «" + plantilla
                + "». Debe estar en la carpeta reportes/ del proyecto.");
    }

    private static String causa(Throwable e) {
        Throwable t = e;
        while (t.getCause() != null && t.getCause() != t) t = t.getCause();
        return t.getMessage() == null ? t.getClass().getSimpleName() : t.getMessage();
    }
}
