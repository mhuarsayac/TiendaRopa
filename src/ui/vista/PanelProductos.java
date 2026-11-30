package ui.vista;

import models.EmpleadoModel;
import models.MovimientoStockModel;
import ui.Tareas;
import ui.Tema;
import utils.Fechas;
import models.ItemCatalogo;
import ui.Controladores;
import utils.Validador;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Productos, variantes y stock (todos, incluso inactivos) con su historial de movimientos. */
public class PanelProductos extends JPanel implements Recargable {

    private static final String TODAS = "Todas las categorías";

    private final Controladores ctl;
    private final EmpleadoModel admin;
    private final List<ItemCatalogo> todos = new ArrayList<>();
    private boolean cargandoCategorias;

    private final TablaSimple<ItemCatalogo> tabla = new TablaSimple<>(
            "Código", "Producto", "Categoría", "Género", "Talla", "Color", "Precio", "Stock", "Activo");
    private final TablaSimple<MovimientoStockModel> tablaMov =
            new TablaSimple<>("Fecha", "Tipo", "Cant.", "Stock result.", "Observación");
    private final JTextField tfBuscar = new JTextField(22);
    private final JComboBox<String> cbCategoria = new JComboBox<>();
    private final JLabel lblImagen = new JLabel();
    private final JLabel lblTituloMov = Tema.subtitulo("Movimientos de stock");
    private final JButton btnIngreso = Tema.botonPrimario("Registrar ingreso…");
    private final JButton btnAjuste = Tema.botonNeutro("Ajustar stock…");

    public PanelProductos(Controladores ctl, EmpleadoModel admin) {
        this.ctl = ctl;
        this.admin = admin;
        setLayout(new BorderLayout(0, 10));
        setBackground(Tema.FONDO);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JButton btnActualizar = Tema.botonNeutro("Actualizar");
        btnActualizar.addActionListener(e -> recargar());
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filtros.setOpaque(false);
        filtros.add(new JLabel("Buscar"));
        filtros.add(tfBuscar);
        cbCategoria.setPreferredSize(new Dimension(190, 30));
        filtros.add(cbCategoria);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 6));
        acciones.setOpaque(false);
        JButton btnNuevoProd = Tema.botonPrimario("Nuevo producto…");
        JButton btnEditarProd = Tema.botonNeutro("Editar producto…");
        JButton btnNuevaVar = Tema.botonNeutro("Nueva variante…");
        btnNuevoProd.addActionListener(e -> nuevoProducto());
        btnEditarProd.addActionListener(e -> editarProducto());
        btnNuevaVar.addActionListener(e -> nuevaVariante());
        acciones.add(btnNuevoProd);
        acciones.add(btnEditarProd);
        acciones.add(btnNuevaVar);
        acciones.add(btnIngreso);
        acciones.add(btnAjuste);
        acciones.add(btnActualizar);
        JPanel barra = new JPanel(new BorderLayout());
        barra.setOpaque(false);
        barra.add(filtros, BorderLayout.WEST);
        barra.add(acciones, BorderLayout.SOUTH);   // segunda fila: con 7 botones no caben junto a los filtros
        JPanel norte = new JPanel(new BorderLayout(0, 6));
        norte.setOpaque(false);
        norte.add(Tema.subtitulo("Productos y stock"), BorderLayout.NORTH);
        norte.add(barra, BorderLayout.CENTER);
        add(norte, BorderLayout.NORTH);

        tabla.ancho(0, 70).ancho(1, 220).ancho(2, 90).ancho(3, 80).ancho(4, 50).ancho(5, 80).ancho(6, 80).ancho(7, 60).ancho(8, 60);
        tabla.moneda(6).stock(7, 5);
        tablaMov.ancho(0, 140).ancho(1, 140).ancho(2, 60).ancho(3, 90).ancho(4, 400);
        tablaMov.derecha(2, 3);

        lblImagen.setPreferredSize(new Dimension(130, 130));
        lblImagen.setBorder(BorderFactory.createLineBorder(Tema.BORDE));
        JPanel abajo = new JPanel(new BorderLayout(12, 6));
        abajo.setOpaque(false);
        JPanel izq = new JPanel(new BorderLayout());
        izq.setOpaque(false);
        izq.add(lblImagen, BorderLayout.NORTH);
        abajo.add(izq, BorderLayout.WEST);
        JPanel der = new JPanel(new BorderLayout(0, 6));
        der.setOpaque(false);
        der.add(lblTituloMov, BorderLayout.NORTH);
        der.add(new JScrollPane(tablaMov), BorderLayout.CENTER);
        abajo.add(der, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tabla), abajo);
        split.setBorder(null);
        split.setResizeWeight(0.62);
        split.setDividerLocation(330);
        add(split, BorderLayout.CENTER);

        tfBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { aplicarFiltro(); }
            @Override public void removeUpdate(DocumentEvent e) { aplicarFiltro(); }
            @Override public void changedUpdate(DocumentEvent e) { aplicarFiltro(); }
        });
        cbCategoria.addActionListener(e -> {
            if (!cargandoCategorias) aplicarFiltro();
        });
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) alSeleccionar();
        });
        btnIngreso.addActionListener(e -> mover("INGRESO"));
        btnAjuste.addActionListener(e -> mover("AJUSTE"));
        alSeleccionar();
        recargar();
    }

    @Override
    public void recargar() {
        final ItemCatalogo previo = tabla.seleccionado();
        Tareas.ejecutar(this, () -> ctl.productos.listarCatalogo(false), items -> {
            todos.clear();
            todos.addAll(items);
            Object cat = cbCategoria.getSelectedItem();
            cargandoCategorias = true;
            cbCategoria.removeAllItems();
            cbCategoria.addItem(TODAS);
            List<String> vistas = new ArrayList<>();
            for (ItemCatalogo i : todos) if (!vistas.contains(i.getCategoria())) vistas.add(i.getCategoria());
            for (String s : vistas) cbCategoria.addItem(s);
            if (cat != null) cbCategoria.setSelectedItem(cat);
            if (cbCategoria.getSelectedItem() == null) cbCategoria.setSelectedIndex(0);
            cargandoCategorias = false;
            aplicarFiltro();
            if (previo != null) seleccionarItem(previo);
        });
    }

    private void aplicarFiltro() {
        String q = tfBuscar.getText().trim().toLowerCase(Locale.ROOT);
        Object cat = cbCategoria.getSelectedItem();
        List<ItemCatalogo> f = new ArrayList<>();
        for (ItemCatalogo i : todos) {
            boolean okCat = cat == null || TODAS.equals(cat) || cat.equals(i.getCategoria());
            String hay = (i.getCodigo() + " " + i.getNombre() + " " + i.getTalla() + " " + i.getColor() + " "
                    + i.getCategoria() + " " + i.getGenero()).toLowerCase(Locale.ROOT);
            if (okCat && (q.isEmpty() || hay.contains(q))) f.add(i);
        }
        tabla.cargar(f, i -> new Object[]{i.getCodigo(), i.getNombre(), i.getCategoria(), i.getGenero(), i.getTalla(),
                i.getColor(), i.getPrecio(), i.getStock(), Validador.esActivo(i.getProducto().getActivo()) ? "Sí" : "No"});
        alSeleccionar();
    }

    private void seleccionarItem(ItemCatalogo previo) {
        for (int r = 0; r < tabla.getRowCount(); r++) {
            ItemCatalogo it = tabla.getDatos().get(tabla.convertRowIndexToModel(r));
            boolean mismo = previo.isSinVariante()
                    ? it.isSinVariante() && it.getProducto().getIdProducto() == previo.getProducto().getIdProducto()
                    : it.getIdVariante() == previo.getIdVariante();
            if (mismo) {
                tabla.setRowSelectionInterval(r, r);
                return;
            }
        }
    }

    private void alSeleccionar() {
        final ItemCatalogo i = tabla.seleccionado();
        boolean sinVariante = i != null && i.isSinVariante();
        btnIngreso.setEnabled(i != null && !sinVariante);
        btnAjuste.setEnabled(i != null && !sinVariante);
        if (i == null) {
            lblImagen.setIcon(ImagenesProducto.para("__ninguno__", 128, 128));
            lblTituloMov.setText("Movimientos de stock · selecciona una variante");
            tablaMov.cargar(new ArrayList<MovimientoStockModel>(), m -> new Object[0]);
            return;
        }
        lblImagen.setIcon(ImagenesProducto.para(i.getCodigo(), 128, 128));
        if (sinVariante) {
            lblTituloMov.setText(i.getNombre() + " · sin variantes — usa «Nueva variante…» para crear una talla/color");
            tablaMov.cargar(new ArrayList<MovimientoStockModel>(), m -> new Object[0]);
            return;
        }
        lblTituloMov.setText("Movimientos · " + i.getNombre() + " (" + i.getTalla() + ", " + i.getColor() + ")");
        Tareas.ejecutar(this, () -> ctl.movimientos.listarPorVariante(i.getIdVariante()), movs -> {
            ItemCatalogo actual = tabla.seleccionado();
            if (actual == null || actual.getIdVariante() != i.getIdVariante()) return;
            tablaMov.cargar(movs, m -> new Object[]{Fechas.corta(m.getFecha()), m.getTipo(), m.getCantidad(),
                    m.getStockResultante(), m.getObservacion() == null ? "" : m.getObservacion()});
        });
    }

    private void mover(final String tipo) {
        final ItemCatalogo i = tabla.seleccionado();
        if (i == null || i.isSinVariante()) return;
        boolean ingreso = "INGRESO".equals(tipo);
        JSpinner sp = new JSpinner(new SpinnerNumberModel(ingreso ? 1 : i.getStock(), ingreso ? 1 : 0, 100000, 1));
        JTextField obs = new JTextField(22);
        JPanel p = new JPanel(new GridLayout(3, 2, 8, 8));
        p.add(new JLabel("Stock actual"));
        p.add(new JLabel(String.valueOf(i.getStock())));
        p.add(new JLabel(ingreso ? "Unidades que ingresan" : "Nuevo stock"));
        p.add(sp);
        p.add(new JLabel("Observación"));
        p.add(obs);
        int r = JOptionPane.showConfirmDialog(this, p,
                (ingreso ? "Registrar ingreso · " : "Ajustar stock · ") + i.getNombre() + " " + i.getTalla() + "/" + i.getColor(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return;
        final int cantidad = ((Number) sp.getValue()).intValue();
        final String o = obs.getText();
        Tareas.ejecutar(this, () -> {
            ctl.variantes.ajustarStock(admin, i.getIdVariante(), tipo, cantidad, o);
            return Boolean.TRUE;
        }, ok -> recargar());
    }

    // ------------------------------------------------------------------ altas y ediciones (solo administrador)

    private static class Listas {
        java.util.List<models.CategoriaModel> categorias;
        java.util.List<models.GeneroModel> generos;
    }

    private void nuevoProducto() {
        Tareas.ejecutar(this, () -> {
            Listas l = new Listas();
            l.categorias = ctl.categorias.listar();
            l.generos = ctl.generos.listar();
            return l;
        }, l -> {
            String[] cats = l.categorias.stream().map(models.CategoriaModel::getNombre).toArray(String[]::new);
            String[] gens = l.generos.stream().map(models.GeneroModel::getNombre).toArray(String[]::new);
            boolean ok = FormularioDialog.de(this, "Nuevo producto", v -> {
                        double precio;
                        try {
                            precio = Double.parseDouble(v.get("precio").replace(',', '.'));
                        } catch (NumberFormatException ex) {
                            throw new utils.NegocioException("El precio debe ser un número (ej. 89.90).");
                        }
                        int idCat = l.categorias.stream().filter(c -> c.getNombre().equals(v.get("categoria")))
                                .mapToInt(models.CategoriaModel::getIdCategoria).findFirst().orElse(0);
                        int idGen = l.generos.stream().filter(g -> g.getNombre().equals(v.get("genero")))
                                .mapToInt(models.GeneroModel::getIdGenero).findFirst().orElse(0);
                        ctl.productos.crear(admin, v.get("codigo"), v.get("nombre"), v.get("descripcion"), precio, idGen, idCat);
                    })
                    .texto("codigo", "Código (ej. POL-003)")
                    .texto("nombre", "Nombre")
                    .texto("descripcion", "Descripción")
                    .texto("precio", "Precio (S/)")
                    .combo("categoria", "Categoría", cats)
                    .combo("genero", "Género", gens)
                    .mostrar();
            if (ok) recargar();
        });
    }

    private void editarProducto() {
        final ItemCatalogo i = tabla.seleccionado();
        if (i == null) {
            Tareas.aviso(this, "Selecciona una fila del producto que quieres editar.");
            return;
        }
        final models.ProductoModel p = i.getProducto();
        boolean ok = FormularioDialog.de(this, "Editar producto · " + p.getCodigo(), v -> {
                    double precio;
                    try {
                        precio = Double.parseDouble(v.get("precio").replace(',', '.'));
                    } catch (NumberFormatException ex) {
                        throw new utils.NegocioException("El precio debe ser un número (ej. 89.90).");
                    }
                    ctl.productos.editar(admin, p.getIdProducto(), v.get("nombre"), v.get("descripcion"), precio,
                            "Activo (visible para el vendedor)".equals(v.get("estado")));
                })
                .texto("nombre", "Nombre", p.getNombre())
                .texto("descripcion", "Descripción", p.getDescripcion())
                .texto("precio", "Precio (S/)", String.valueOf(p.getPrecio()))
                .combo("estado", "Estado", "Activo (visible para el vendedor)", "Inactivo (oculto)")
                .mostrar();
        if (ok) recargar();
    }

    private void nuevaVariante() {
        final ItemCatalogo i = tabla.seleccionado();
        if (i == null) {
            Tareas.aviso(this, "Selecciona una fila del producto al que quieres añadir una talla/color.");
            return;
        }
        boolean ok = FormularioDialog.de(this, "Nueva variante · " + i.getNombre(), v -> {
                    int stock;
                    try {
                        stock = Integer.parseInt(v.get("stock"));
                    } catch (NumberFormatException ex) {
                        throw new utils.NegocioException("El stock inicial debe ser un número entero.");
                    }
                    ctl.variantes.crear(admin, i.getProducto().getIdProducto(), v.get("talla"), v.get("color"), stock);
                })
                .texto("talla", "Talla (XS…XXL o 20-49)")
                .texto("color", "Color")
                .texto("stock", "Stock inicial", "0")
                .mostrar();
        if (ok) recargar();
    }
}
