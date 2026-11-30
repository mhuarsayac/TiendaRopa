package services;

import models.Boleta;
import models.VentaModel;
import utils.Fechas;
import utils.Validador;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Reglas de auditoría: resúmenes por vendedor y detección de movimientos sospechosos.
 * Es lógica pura (no accede a la BD): los datos se los entrega VentaController.cargarAuditoria().
 */
public class AuditoriaService {

    // Umbrales ajustables
    public static final double UMBRAL_TASA_ANULACION = 0.30;
    public static final int MIN_VENTAS_PARA_TASA = 3;
    public static final int RAFAGA_VENTAS = 5;
    public static final int RAFAGA_MINUTOS = 15;
    public static final double FACTOR_MONTO_ATIPICO = 3.0;
    public static final int MIN_VENTAS_PARA_MONTO_ATIPICO = 5;

    public static class ResumenVendedor {
        public final String idEmpleado;
        public final String nombre;
        public int registradas;
        public int anuladas;
        public double totalVendido;

        ResumenVendedor(String idEmpleado, String nombre) {
            this.idEmpleado = idEmpleado;
            this.nombre = nombre;
        }

        public int getTotalVentas() { return registradas + anuladas; }
        public double getTasaAnulacion() { return getTotalVentas() == 0 ? 0 : (double) anuladas / getTotalVentas(); }
        public double getTicketPromedio() { return registradas == 0 ? 0 : totalVendido / registradas; }
    }

    public static class Alerta {
        public final String nivel;     // ALTA / MEDIA
        public final String tipo;
        public final String empleado;
        public final Integer idVenta;  // null si aplica al empleado en general
        public final String detalle;

        Alerta(String nivel, String tipo, String empleado, Integer idVenta, String detalle) {
            this.nivel = nivel;
            this.tipo = tipo;
            this.empleado = empleado;
            this.idVenta = idVenta;
            this.detalle = detalle;
        }
    }

    public static class Datos {
        public List<VentaModel> ventas = new ArrayList<>();
        public Map<String, String> nombresEmpleado = new HashMap<>();
        public Map<String, String> nombresCliente = new HashMap<>();
        public List<ResumenVendedor> resumen = new ArrayList<>();
        public List<Alerta> alertas = new ArrayList<>();
    }

    /** Arma el resumen y las alertas a partir de datos ya leídos por el Controller. */
    public static Datos analizar(List<VentaModel> ventas, Map<String, String> nombresEmpleado,
                                 Map<String, String> nombresCliente, Set<Integer> idsConDetalle) {
        Datos d = new Datos();
        if (ventas != null) d.ventas.addAll(ventas);
        d.ventas.sort(Comparator.comparingInt(VentaModel::getIdVenta).reversed());
        d.nombresEmpleado = nombresEmpleado;
        d.nombresCliente = nombresCliente;
        d.resumen = resumir(d.ventas, nombresEmpleado);
        d.alertas = detectar(d.ventas, nombresEmpleado, idsConDetalle);
        return d;
    }

    public static List<ResumenVendedor> resumir(List<VentaModel> ventas, Map<String, String> nombres) {
        Map<String, ResumenVendedor> mapa = new LinkedHashMap<>();
        for (VentaModel v : ventas) {
            ResumenVendedor r = mapa.get(v.getIdEmpleado());
            if (r == null) {
                r = new ResumenVendedor(v.getIdEmpleado(), nombres.getOrDefault(v.getIdEmpleado(), v.getIdEmpleado()));
                mapa.put(v.getIdEmpleado(), r);
            }
            if (Validador.estaEn(v.getEstado(), Validador.ANULADA)) {
                r.anuladas++;
            } else {
                r.registradas++;
                r.totalVendido += v.getTotal();
            }
        }
        List<ResumenVendedor> lista = new ArrayList<>(mapa.values());
        lista.sort(Comparator.comparingDouble((ResumenVendedor r) -> r.totalVendido).reversed());
        return lista;
    }

    public static List<Alerta> detectar(List<VentaModel> ventas, Map<String, String> nombres, Set<Integer> idsConDetalle) {
        List<Alerta> alertas = new ArrayList<>();

        // 1) Boletas vacías: sin detalle o con total 0 (el caso de las "boletas infinitas")
        for (VentaModel v : ventas) {
            boolean sinDetalle = !idsConDetalle.contains(v.getIdVenta());
            boolean sinMonto = v.getTotal() <= 0;
            if (sinDetalle || sinMonto) {
                alertas.add(new Alerta("ALTA", "Boleta vacía", nombre(nombres, v.getIdEmpleado()), v.getIdVenta(),
                        "Venta #" + v.getIdVenta() + (sinDetalle ? " sin productos en el detalle" : "")
                                + (sinMonto ? (sinDetalle ? " y" : "") + " con total S/ 0.00" : "") + "."));
            }
        }

        // 2) Tasa alta de anulaciones por vendedor
        for (ResumenVendedor r : resumir(ventas, nombres)) {
            if (r.getTotalVentas() >= MIN_VENTAS_PARA_TASA && r.getTasaAnulacion() >= UMBRAL_TASA_ANULACION) {
                alertas.add(new Alerta("ALTA", "Muchas anulaciones", r.nombre, null,
                        r.anuladas + " de " + r.getTotalVentas() + " ventas anuladas ("
                                + Math.round(r.getTasaAnulacion() * 100) + " %)."));
            }
        }

        // 3) Ráfaga de boletas en pocos minutos
        Map<String, List<LocalDateTime>> porEmpleado = new LinkedHashMap<>();
        for (VentaModel v : ventas) {
            LocalDateTime f = Fechas.parsear(v.getFechaHora());
            if (f != null) porEmpleado.computeIfAbsent(v.getIdEmpleado(), k -> new ArrayList<>()).add(f);
        }
        for (Map.Entry<String, List<LocalDateTime>> en : porEmpleado.entrySet()) {
            List<LocalDateTime> fs = en.getValue();
            fs.sort(Comparator.naturalOrder());
            int mejor = 0;
            for (int i = 0, j = 0; i < fs.size(); i++) {
                while (ChronoUnit.MINUTES.between(fs.get(j), fs.get(i)) > RAFAGA_MINUTOS) j++;
                mejor = Math.max(mejor, i - j + 1);
            }
            if (mejor >= RAFAGA_VENTAS) {
                alertas.add(new Alerta("MEDIA", "Ráfaga de boletas", nombre(nombres, en.getKey()), null,
                        mejor + " boletas en una ventana de " + RAFAGA_MINUTOS + " minutos."));
            }
        }

        // 4) Montos atípicos respecto al promedio
        double suma = 0;
        int n = 0;
        for (VentaModel v : ventas) {
            if (!Validador.estaEn(v.getEstado(), Validador.ANULADA) && v.getTotal() > 0) {
                suma += v.getTotal();
                n++;
            }
        }
        if (n >= MIN_VENTAS_PARA_MONTO_ATIPICO) {
            double promedio = suma / n;
            for (VentaModel v : ventas) {
                if (!Validador.estaEn(v.getEstado(), Validador.ANULADA) && v.getTotal() > promedio * FACTOR_MONTO_ATIPICO) {
                    alertas.add(new Alerta("MEDIA", "Monto atípico", nombre(nombres, v.getIdEmpleado()), v.getIdVenta(),
                            "Venta #" + v.getIdVenta() + " por " + Boleta.soles(v.getTotal()) + " (promedio "
                                    + Boleta.soles(promedio) + ")."));
                }
            }
        }

        alertas.sort(Comparator.comparing((Alerta a) -> a.nivel.equals("ALTA") ? 0 : 1));
        return alertas;
    }

    private static String nombre(Map<String, String> nombres, String id) {
        return nombres.getOrDefault(id, id);
    }
}
