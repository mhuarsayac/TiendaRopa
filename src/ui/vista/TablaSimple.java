package ui.vista;

import ui.Tema;

import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** JTable de solo lectura que guarda los objetos de cada fila, para recuperar el seleccionado sin lógica extra. */
public class TablaSimple<T> extends JTable {

    private static class Modelo extends DefaultTableModel {
        Modelo(String[] columnas) {
            super(columnas, 0);
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int c) {
            if (getRowCount() > 0 && getValueAt(0, c) != null) return getValueAt(0, c).getClass();
            return Object.class;
        }
    }

    private final DefaultTableModel modelo;
    private final List<T> datos = new ArrayList<>();

    public TablaSimple(String... columnas) {
        super(new Modelo(columnas));
        this.modelo = (DefaultTableModel) getModel();
        Tema.estilizarTabla(this);
        setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        setAutoCreateRowSorter(true);
    }

    public void cargar(List<T> items, Function<T, Object[]> aFila) {
        datos.clear();
        datos.addAll(items);
        modelo.setRowCount(0);
        for (T t : items) modelo.addRow(aFila.apply(t));
    }

    public List<T> getDatos() {
        return datos;
    }

    public T seleccionado() {
        int fila = getSelectedRow();
        if (fila < 0) return null;
        int m = convertRowIndexToModel(fila);
        return m >= 0 && m < datos.size() ? datos.get(m) : null;
    }

    public void seleccionarPrimera() {
        if (getRowCount() > 0) setRowSelectionInterval(0, 0);
    }

    public TablaSimple<T> ancho(int columna, int px) {
        getColumnModel().getColumn(columna).setPreferredWidth(px);
        return this;
    }

    public TablaSimple<T> derecha(int... columnas) {
        for (int c : columnas) {
            getColumnModel().getColumn(c).setCellRenderer(new DefaultTableCellRenderer() {
                { setHorizontalAlignment(SwingConstants.RIGHT); }
            });
        }
        return this;
    }

    /** Muestra un Double como "S/ 12.50", alineado a la derecha. */
    public TablaSimple<T> moneda(int... columnas) {
        for (int c : columnas) {
            getColumnModel().getColumn(c).setCellRenderer(new DefaultTableCellRenderer() {
                { setHorizontalAlignment(SwingConstants.RIGHT); }

                @Override
                protected void setValue(Object v) {
                    setText(v instanceof Number ? Tema.soles(((Number) v).doubleValue()) : String.valueOf(v));
                }
            });
        }
        return this;
    }

    /** Colorea el texto de la columna según el estado (ACTIVO, ANULADA, etc.). */
    public TablaSimple<T> estado(int columna) {
        getColumnModel().getColumn(columna).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int f, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, foco, f, c);
                l.setForeground(Tema.colorEstado(v == null ? null : v.toString()));
                l.setFont(l.getFont().deriveFont(Font.BOLD));
                return l;
            }
        });
        return this;
    }

    /** Stock: rojo si es 0, ámbar si es bajo. */
    public TablaSimple<T> stock(int columna, final int stockBajo) {
        getColumnModel().getColumn(columna).setCellRenderer(new DefaultTableCellRenderer() {
            { setHorizontalAlignment(SwingConstants.RIGHT); }

            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int f, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, foco, f, c);
                int n = v instanceof Number ? ((Number) v).intValue() : 0;
                Color col = n <= 0 ? Tema.PELIGRO : (n <= stockBajo ? Tema.AVISO : Tema.TEXTO);
                l.setForeground(col);
                l.setFont(l.getFont().deriveFont(n <= stockBajo ? Font.BOLD : Font.PLAIN));
                return l;
            }
        });
        return this;
    }
}
