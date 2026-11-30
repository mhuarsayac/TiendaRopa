package ui.vista;

import models.ClienteModel;
import models.EmpleadoModel;
import ui.Tareas;
import ui.Tema;
import models.Boleta;
import utils.Validador;
import models.ItemCatalogo;
import models.LineaCarrito;
import ui.Controladores;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Pantalla de venta rápida del vendedor: catálogo con imagen a la izquierda y carrito a la derecha.
 * Toda la lógica (validaciones finales, registro, stock) vive en VentaController; aquí solo hay interfaz.
 */
public class PanelNuevaVenta extends JPanel {

    private static final String TODAS = "Todas las categorías";
    private static final int STOCK_BAJO = 3;
    private static final long VENTANA_DUPLICADO_MS = 60_000;

    private final Controladores ctl;
    private final EmpleadoModel vendedor;
    private final Runnable alEmitir;

    private final List<ItemCatalogo> todos = new ArrayList<>();
    private final List<LineaCarrito> carrito = new ArrayList<>();
    private ClienteModel cliente;
    private boolean emitiendo;
    private boolean cargandoCategorias;
    private String ultimaFirma;
    private long ultimaEmision;
    private String ultimaBoleta;

    // catálogo
    private final JTextField tfBuscar = new JTextField();
    private final JComboBox<String> cbCategoria = new JComboBox<>();
    private final TablaSimple<ItemCatalogo> tablaCatalogo =
            new TablaSimple<>("Código", "Producto", "Categoría", "Talla", "Color", "Precio", "Stock");
    private final JLabel lblConteo = Tema.suave(" ");
    private final JLabel lblImagen = new JLabel();
    private final JLabel lblNombre = Tema.subtitulo("Selecciona una prenda");
    private final JLabel lblFicha = Tema.suave(" ");
    private final JLabel lblDisponible = new JLabel(" ");
    private final JTextArea txtDescripcion = new JTextArea(3, 20);
    private final JSpinner spCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 1, 1));
    private final JButton btnAgregar = Tema.botonPrimario("Agregar al carrito");

    // carrito
    private final TablaSimple<LineaCarrito> tablaCarrito =
            new TablaSimple<>("Producto", "Talla", "Color", "Cant.", "P. unit.", "Dscto.", "Subtotal");
    private final JLabel lblEstadoVenta = new JLabel();
    private final JLabel lblCliente = new JLabel();
    private final JButton btnCliente = Tema.botonNeutro("Buscar cliente…");
    private final JComboBox<String> cbPago = new JComboBox<>(Validador.METODOS_PAGO);
    private final JButton btnMas = Tema.botonNeutro("+");
    private final JButton btnMenos = Tema.botonNeutro("−");
    private final JButton btnQuitar = Tema.botonNeutro("Quitar");
    private final JButton btnVaciar = Tema.botonNeutro("Vaciar");
    private final JLabel lblResumen = Tema.suave(" ");
    private final JLabel lblTotal = new JLabel(Tema.soles(0), SwingConstants.RIGHT);
    private final JLabel lblAyuda = new JLabel(" ");
    private final JButton btnEmitir = Tema.boton("Emitir boleta", Tema.EXITO);

    public PanelNuevaVenta(Controladores ctl, EmpleadoModel vendedor, Runnable alEmitir) {
        this.ctl = ctl;
        this.vendedor = vendedor;
        this.alEmitir = alEmitir;

        setLayout(new BorderLayout());
        setBackground(Tema.FONDO);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, construirCatalogo(), construirCarrito());
        split.setBorder(null);
        split.setResizeWeight(0.56);
        split.setDividerLocation(660);
        split.setContinuousLayout(true);
        add(split, BorderLayout.CENTER);

        conectarEventos();
        refrescarCarrito();
        mostrarDetalle(null);
        cargarCatalogo();
    }

    public boolean tieneCarrito() {
        return !carrito.isEmpty();
    }

    // ================================================================== construcción

    private JPanel construirCatalogo() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));

        JPanel norte = new JPanel(new BorderLayout(0, 6));
        norte.setOpaque(false);
        norte.add(Tema.subtitulo("Catálogo"), BorderLayout.NORTH);
        JPanel filtros = new JPanel(new BorderLayout(8, 0));
        filtros.setOpaque(false);
        JPanel buscar = new JPanel(new BorderLayout(0, 3));
        buscar.setOpaque(false);
        buscar.add(Tema.suave("Buscar por nombre, código, talla o color"), BorderLayout.NORTH);
        buscar.add(tfBuscar, BorderLayout.CENTER);
        filtros.add(buscar, BorderLayout.CENTER);
        JPanel der = new JPanel(new BorderLayout(6, 0));
        der.setOpaque(false);
        JPanel abajo = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        abajo.setOpaque(false);
        JButton btnRecargar = Tema.botonNeutro("Actualizar");
        btnRecargar.addActionListener(e -> cargarCatalogo());
        cbCategoria.setPreferredSize(new Dimension(190, 32));
        abajo.add(cbCategoria);
        abajo.add(btnRecargar);
        der.add(new JLabel(" "), BorderLayout.NORTH);
        der.add(abajo, BorderLayout.CENTER);
        filtros.add(der, BorderLayout.EAST);
        norte.add(filtros, BorderLayout.CENTER);
        p.add(norte, BorderLayout.NORTH);

        tablaCatalogo.ancho(0, 70).ancho(1, 190).ancho(2, 80).ancho(3, 45).ancho(4, 70).ancho(5, 70).ancho(6, 50);
        tablaCatalogo.moneda(5).stock(6, STOCK_BAJO);
        JPanel centro = new JPanel(new BorderLayout(0, 4));
        centro.setOpaque(false);
        centro.add(new JScrollPane(tablaCatalogo), BorderLayout.CENTER);
        centro.add(lblConteo, BorderLayout.SOUTH);
        p.add(centro, BorderLayout.CENTER);

        // ficha del producto seleccionado
        JPanel ficha = Tema.panelTarjeta();
        ficha.setLayout(new BorderLayout(14, 0));
        lblImagen.setPreferredSize(new Dimension(150, 150));
        lblImagen.setBorder(BorderFactory.createLineBorder(Tema.BORDE));
        ficha.add(lblImagen, BorderLayout.WEST);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        lblNombre.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblFicha.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblDisponible.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblDisponible.setFont(Tema.fuente(Font.BOLD, Tema.TAM));
        txtDescripcion.setEditable(false);
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);
        txtDescripcion.setOpaque(false);
        txtDescripcion.setForeground(Tema.TEXTO_SUAVE);
        txtDescripcion.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtDescripcion.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        info.add(lblNombre);
        info.add(Box.createVerticalStrut(2));
        info.add(lblFicha);
        info.add(Box.createVerticalStrut(4));
        info.add(lblDisponible);
        info.add(Box.createVerticalStrut(6));
        info.add(txtDescripcion);
        info.add(Box.createVerticalGlue());

        JPanel agregar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        agregar.setOpaque(false);
        agregar.setAlignmentX(Component.LEFT_ALIGNMENT);
        spCantidad.setPreferredSize(new Dimension(70, 34));
        agregar.add(new JLabel("Cantidad"));
        agregar.add(spCantidad);
        agregar.add(btnAgregar);
        info.add(agregar);
        ficha.add(info, BorderLayout.CENTER);
        p.add(ficha, BorderLayout.SOUTH);
        return p;
    }

    private JPanel construirCarrito() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));

        // cabecera: estado, cliente y método de pago
        JPanel cab = Tema.panelTarjeta();
        cab.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(0, 0, 8, 8);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        JPanel fila0 = new JPanel(new BorderLayout());
        fila0.setOpaque(false);
        fila0.add(Tema.subtitulo("Venta actual"), BorderLayout.WEST);
        lblEstadoVenta.setOpaque(true);
        lblEstadoVenta.setFont(Tema.fuente(Font.BOLD, 12));
        fila0.add(lblEstadoVenta, BorderLayout.EAST);
        cab.add(fila0, c);

        c.gridy = 1;
        c.gridwidth = 1;
        c.weightx = 1;
        lblCliente.setFont(Tema.fuente(Font.BOLD, Tema.TAM));
        JPanel clientePanel = new JPanel(new BorderLayout(0, 2));
        clientePanel.setOpaque(false);
        clientePanel.add(Tema.suave("Cliente"), BorderLayout.NORTH);
        clientePanel.add(lblCliente, BorderLayout.CENTER);
        cab.add(clientePanel, c);
        c.gridx = 1;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        c.anchor = GridBagConstraints.SOUTHEAST;
        cab.add(btnCliente, c);

        c.gridx = 0;
        c.gridy = 2;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(0, 0, 0, 0);
        JPanel pago = new JPanel(new BorderLayout(10, 0));
        pago.setOpaque(false);
        pago.add(Tema.suave("Método de pago"), BorderLayout.WEST);
        pago.add(cbPago, BorderLayout.CENTER);
        cab.add(pago, c);
        p.add(cab, BorderLayout.NORTH);

        // líneas del carrito
        tablaCarrito.setRowSorter(null);
        tablaCarrito.setAutoCreateRowSorter(false);
        tablaCarrito.ancho(0, 150).ancho(1, 45).ancho(2, 65).ancho(3, 45).ancho(4, 70).ancho(5, 65).ancho(6, 80);
        tablaCarrito.derecha(3).moneda(4, 5, 6);
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        barra.setOpaque(false);
        barra.add(btnMenos);
        barra.add(btnMas);
        barra.add(btnQuitar);
        barra.add(btnVaciar);
        JPanel centro = new JPanel(new BorderLayout(0, 6));
        centro.setOpaque(false);
        centro.add(barra, BorderLayout.NORTH);
        centro.add(new JScrollPane(tablaCarrito), BorderLayout.CENTER);
        p.add(centro, BorderLayout.CENTER);

        // totales y emisión
        JPanel sur = Tema.panelTarjeta();
        sur.setLayout(new BorderLayout(0, 6));
        JPanel totales = new JPanel(new BorderLayout());
        totales.setOpaque(false);
        totales.add(lblResumen, BorderLayout.WEST);
        lblTotal.setFont(Tema.fuente(Font.BOLD, 28));
        totales.add(lblTotal, BorderLayout.EAST);
        sur.add(totales, BorderLayout.NORTH);
        lblAyuda.setForeground(Tema.TEXTO_SUAVE);
        sur.add(lblAyuda, BorderLayout.CENTER);
        btnEmitir.setPreferredSize(new Dimension(100, 46));
        sur.add(btnEmitir, BorderLayout.SOUTH);
        p.add(sur, BorderLayout.SOUTH);
        return p;
    }

    private void conectarEventos() {
        tfBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { aplicarFiltro(); }
            @Override public void removeUpdate(DocumentEvent e) { aplicarFiltro(); }
            @Override public void changedUpdate(DocumentEvent e) { aplicarFiltro(); }
        });
        cbCategoria.addActionListener(e -> {
            if (!cargandoCategorias) aplicarFiltro();
        });
        tablaCatalogo.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) mostrarDetalle(tablaCatalogo.seleccionado());
        });
        tablaCatalogo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) agregarAlCarrito();
            }
        });
        tablaCarrito.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) actualizarControles();
        });
        btnAgregar.addActionListener(e -> agregarAlCarrito());
        btnMas.addActionListener(e -> cambiarCantidad(+1));
        btnMenos.addActionListener(e -> cambiarCantidad(-1));
        btnQuitar.addActionListener(e -> quitarSeleccion());
        btnVaciar.addActionListener(e -> vaciar());
        btnCliente.addActionListener(e -> elegirCliente());
        btnEmitir.addActionListener(e -> emitir());
    }

    // ================================================================== catálogo

    private void cargarCatalogo() {
        Tareas.ejecutar(this, () -> ctl.productos.listarCatalogo(true), items -> {
            todos.clear();
            todos.addAll(items);
            recargarCategorias();
            aplicarFiltro();
        });
    }

    private void recargarCategorias() {
        Object previa = cbCategoria.getSelectedItem();
        cargandoCategorias = true;
        cbCategoria.removeAllItems();
        cbCategoria.addItem(TODAS);
        List<String> vistas = new ArrayList<>();
        for (ItemCatalogo i : todos) {
            if (!vistas.contains(i.getCategoria())) vistas.add(i.getCategoria());
        }
        for (String s : vistas) cbCategoria.addItem(s);
        if (previa != null) cbCategoria.setSelectedItem(previa);
        if (cbCategoria.getSelectedItem() == null) cbCategoria.setSelectedIndex(0);
        cargandoCategorias = false;
    }

    private void aplicarFiltro() {
        String q = tfBuscar.getText().trim().toLowerCase(Locale.ROOT);
        Object cat = cbCategoria.getSelectedItem();
        ItemCatalogo previo = tablaCatalogo.seleccionado();
        List<ItemCatalogo> filtrados = new ArrayList<>();
        for (ItemCatalogo i : todos) {
            boolean okCat = cat == null || TODAS.equals(cat) || cat.equals(i.getCategoria());
            String hay = (i.getCodigo() + " " + i.getNombre() + " " + i.getTalla() + " " + i.getColor() + " "
                    + i.getCategoria() + " " + i.getGenero()).toLowerCase(Locale.ROOT);
            if (okCat && (q.isEmpty() || hay.contains(q))) filtrados.add(i);
        }
        tablaCatalogo.cargar(filtrados, i -> new Object[]{
                i.getCodigo(), i.getNombre(), i.getCategoria(), i.getTalla(), i.getColor(), i.getPrecio(), i.getStock()});
        lblConteo.setText(filtrados.size() + " variante(s) · doble clic para agregar");
        if (previo != null) {
            for (int r = 0; r < tablaCatalogo.getRowCount(); r++) {
                ItemCatalogo it = filtrados.get(tablaCatalogo.convertRowIndexToModel(r));
                if (it.getIdVariante() == previo.getIdVariante()) {
                    tablaCatalogo.setRowSelectionInterval(r, r);
                    break;
                }
            }
        }
        mostrarDetalle(tablaCatalogo.seleccionado());
    }

    private void mostrarDetalle(ItemCatalogo i) {
        if (i == null) {
            lblImagen.setIcon(ImagenesProducto.para("__ninguno__", 148, 148));
            lblNombre.setText("Selecciona una prenda");
            lblFicha.setText(" ");
            lblDisponible.setText(" ");
            txtDescripcion.setText("");
            spCantidad.setModel(new SpinnerNumberModel(1, 1, 1, 1));
        } else {
            lblImagen.setIcon(ImagenesProducto.para(i.getCodigo(), 148, 148));
            lblNombre.setText(i.getNombre());
            lblFicha.setText(i.getCodigo() + " · " + i.getCategoria() + " · " + i.getGenero()
                    + " · Talla " + i.getTalla() + " · " + i.getColor() + " · " + Tema.soles(i.getPrecio()));
            int libre = i.getStock() - cantidadEnCarrito(i.getIdVariante());
            if (i.getStock() <= 0) {
                lblDisponible.setForeground(Tema.PELIGRO);
                lblDisponible.setText("Sin stock");
            } else {
                lblDisponible.setForeground(i.getStock() <= STOCK_BAJO ? Tema.AVISO : Tema.EXITO);
                lblDisponible.setText("Stock disponible: " + i.getStock()
                        + (libre != i.getStock() ? "  (te quedan " + Math.max(libre, 0) + " por agregar)" : ""));
            }
            txtDescripcion.setText(i.getDescripcion());
            int max = Math.max(1, libre);
            spCantidad.setModel(new SpinnerNumberModel(1, 1, max, 1));
        }
        actualizarControles();
    }

    private int cantidadEnCarrito(int idVariante) {
        for (LineaCarrito l : carrito) {
            if (l.getItem().getIdVariante() == idVariante) return l.getCantidad();
        }
        return 0;
    }

    // ================================================================== carrito

    private void agregarAlCarrito() {
        if (emitiendo) return;
        ItemCatalogo item = tablaCatalogo.seleccionado();
        if (item == null) {
            Tareas.aviso(this, "Selecciona primero una prenda del catálogo.");
            return;
        }
        int cantidad = ((Number) spCantidad.getValue()).intValue();
        if (cantidad <= 0) {
            Tareas.aviso(this, "La cantidad debe ser mayor que 0.");
            return;
        }
        if (item.getStock() <= 0) {
            Tareas.aviso(this, "«" + item.getNombre() + "» (" + item.getTalla() + ", " + item.getColor() + ") no tiene stock.");
            return;
        }
        int yaEnCarrito = cantidadEnCarrito(item.getIdVariante());
        if (yaEnCarrito + cantidad > item.getStock()) {
            Tareas.aviso(this, "Stock insuficiente: hay " + item.getStock() + " unidad(es) y ya tienes "
                    + yaEnCarrito + " en el carrito.");
            return;
        }
        LineaCarrito existente = null;
        for (LineaCarrito l : carrito) {
            if (l.getItem().getIdVariante() == item.getIdVariante()) existente = l;
        }
        if (existente != null) existente.setCantidad(existente.getCantidad() + cantidad);
        else carrito.add(new LineaCarrito(item, cantidad));
        refrescarCarrito();
        mostrarDetalle(item);
    }

    private void cambiarCantidad(int delta) {
        if (emitiendo) return;
        LineaCarrito l = tablaCarrito.seleccionado();
        if (l == null) return;
        int nueva = l.getCantidad() + delta;
        if (nueva <= 0) {
            carrito.remove(l);
        } else if (nueva > l.getItem().getStock()) {
            Tareas.aviso(this, "Stock insuficiente: solo hay " + l.getItem().getStock() + " unidad(es).");
            return;
        } else {
            l.setCantidad(nueva);
        }
        refrescarCarrito(nueva > 0 ? l : null);
        mostrarDetalle(tablaCatalogo.seleccionado());
    }

    private void quitarSeleccion() {
        if (emitiendo) return;
        LineaCarrito l = tablaCarrito.seleccionado();
        if (l == null) return;
        carrito.remove(l);
        refrescarCarrito();
        mostrarDetalle(tablaCatalogo.seleccionado());
    }

    private void vaciar() {
        if (emitiendo || carrito.isEmpty()) return;
        int r = JOptionPane.showConfirmDialog(this, "¿Vaciar el carrito?", "Vaciar carrito",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (r != JOptionPane.YES_OPTION) return;
        carrito.clear();
        refrescarCarrito();
        mostrarDetalle(tablaCatalogo.seleccionado());
    }

    private void refrescarCarrito() {
        refrescarCarrito(null);
    }

    private void refrescarCarrito(LineaCarrito reseleccionar) {
        tablaCarrito.cargar(carrito, l -> new Object[]{
                l.getItem().getNombre(), l.getItem().getTalla(), l.getItem().getColor(), l.getCantidad(),
                l.getPrecioUnitario(), l.getDescuento(), l.getSubtotal()});
        if (reseleccionar != null) {
            int idx = carrito.indexOf(reseleccionar);
            if (idx >= 0) tablaCarrito.setRowSelectionInterval(idx, idx);
        }
        double total = 0;
        double descuento = 0;
        int prendas = 0;
        for (LineaCarrito l : carrito) {
            total += l.getSubtotal();
            descuento += l.getDescuento();
            prendas += l.getCantidad();
        }
        total = Math.round(total * 100.0) / 100.0;
        lblTotal.setText(Tema.soles(total));
        lblResumen.setText(prendas == 0 ? "Carrito vacío"
                : prendas + (prendas == 1 ? " prenda" : " prendas")
                + (descuento > 0 ? " · Dscto. por volumen " + Tema.soles(descuento) : ""));
        actualizarControles();
    }

    private void elegirCliente() {
        if (emitiendo) return;
        ClienteModel c = SelectorClienteDialog.elegir(this, ctl);
        if (c != null) {
            cliente = c;
            mostrarCliente();
            actualizarControles();
        }
    }

    private void mostrarCliente() {
        if (cliente == null) {
            lblCliente.setForeground(Tema.TEXTO_SUAVE);
            lblCliente.setText("Sin cliente seleccionado");
        } else {
            lblCliente.setForeground(Tema.TEXTO);
            lblCliente.setText(cliente.getNombreCompleto() + " · " + cliente.getId_cliente());
        }
    }

    // ================================================================== estado de los controles

    private void actualizarControles() {
        boolean libre = !emitiendo;
        boolean hayItems = !carrito.isEmpty();
        ItemCatalogo item = tablaCatalogo.seleccionado();
        boolean hayLinea = tablaCarrito.seleccionado() != null;

        btnEmitir.setEnabled(libre && hayItems && cliente != null);
        btnAgregar.setEnabled(libre && item != null && item.getStock() - cantidadEnCarrito(item.getIdVariante()) > 0);
        spCantidad.setEnabled(libre);
        btnMas.setEnabled(libre && hayLinea);
        btnMenos.setEnabled(libre && hayLinea);
        btnQuitar.setEnabled(libre && hayLinea);
        btnVaciar.setEnabled(libre && hayItems);
        btnCliente.setEnabled(libre);
        cbPago.setEnabled(libre);
        tablaCatalogo.setEnabled(libre);
        mostrarCliente();

        if (emitiendo) {
            lblAyuda.setText("Procesando la venta… espera a que termine.");
            ponerEstado("EMITIENDO…", Tema.AVISO);
        } else {
            if (!hayItems) lblAyuda.setText("Agrega productos desde el catálogo para armar la venta.");
            else if (cliente == null) lblAyuda.setText("Selecciona un cliente para poder emitir la boleta.");
            else lblAyuda.setText("Todo listo: revisa el total y emite la boleta.");
            if (ultimaBoleta != null && !hayItems) ponerEstado("REGISTRADA " + ultimaBoleta, Tema.EXITO);
            else ponerEstado(hayItems ? "EN PREPARACIÓN" : "NUEVA VENTA", Tema.NEUTRO);
        }
    }

    private void ponerEstado(String texto, Color color) {
        lblEstadoVenta.setText(texto);
        lblEstadoVenta.setForeground(color);
        lblEstadoVenta.setBackground(mezclarConBlanco(color));
        lblEstadoVenta.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
    }

    private static Color mezclarConBlanco(Color c) {
        double f = 0.88;
        return new Color((int) (c.getRed() + (255 - c.getRed()) * f),
                (int) (c.getGreen() + (255 - c.getGreen()) * f),
                (int) (c.getBlue() + (255 - c.getBlue()) * f));
    }

    // ================================================================== emitir

    private void emitir() {
        if (emitiendo) return;                       // evita doble clic / doble emisión
        if (carrito.isEmpty()) {
            Tareas.aviso(this, "El carrito está vacío: agrega productos antes de emitir la boleta.");
            return;
        }
        if (cliente == null) {
            Tareas.aviso(this, "Selecciona el cliente de la venta.");
            return;
        }
        for (LineaCarrito l : carrito) {
            if (l.getCantidad() <= 0) {
                Tareas.aviso(this, "Hay una cantidad no válida en el carrito.");
                return;
            }
            if (l.getCantidad() > l.getItem().getStock()) {
                Tareas.aviso(this, "Stock insuficiente para «" + l.getItem().getNombre() + "» (hay "
                        + l.getItem().getStock() + ", pides " + l.getCantidad() + "). Actualiza el catálogo.");
                return;
            }
        }

        final String metodo = (String) cbPago.getSelectedItem();
        final ClienteModel clienteVenta = cliente;
        final List<LineaCarrito> copia = new ArrayList<>();
        int prendas = 0;
        double total = 0;
        StringBuilder firma = new StringBuilder(clienteVenta.getId_cliente()).append('|').append(metodo);
        for (LineaCarrito l : carrito) {
            copia.add(new LineaCarrito(l.getItem(), l.getCantidad()));
            prendas += l.getCantidad();
            total += l.getSubtotal();
            firma.append('|').append(l.getItem().getIdVariante()).append('x').append(l.getCantidad());
        }
        total = Math.round(total * 100.0) / 100.0;

        String resumen = "<html><b>¿Emitir la boleta?</b><br><br>"
                + "Cliente: " + html(clienteVenta.getNombreCompleto()) + "<br>"
                + "Pago: " + html(metodo) + "<br>"
                + "Prendas: " + prendas + "<br><br>"
                + "<b>Total: " + Tema.soles(total) + "</b></html>";
        int r = JOptionPane.showConfirmDialog(this, resumen, "Confirmar venta", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (r != JOptionPane.YES_OPTION) return;

        long ahora = System.currentTimeMillis();
        if (firma.toString().equals(ultimaFirma) && ahora - ultimaEmision < VENTANA_DUPLICADO_MS) {
            long seg = (ahora - ultimaEmision) / 1000;
            Object[] opciones = {"No, cancelar", "Sí, emitir otra"};
            int d = JOptionPane.showOptionDialog(this,
                    "Esta venta es idéntica a la boleta " + ultimaBoleta + " emitida hace " + seg + " s.\n"
                            + "¿Seguro que quieres emitir otra igual?",
                    "Posible boleta duplicada", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE,
                    null, opciones, opciones[0]);
            if (d != 1) return;
        }

        emitiendo = true;                            // bloquea el botón mientras se procesa
        actualizarControles();
        final String firmaFinal = firma.toString();
        Tareas.ejecutar(this, () -> ctl.ventas.emitirVenta(vendedor, clienteVenta, metodo, copia),
                (Boleta b) -> {
                    emitiendo = false;
                    ultimaFirma = firmaFinal;
                    ultimaEmision = System.currentTimeMillis();
                    ultimaBoleta = b.getNumero();
                    carrito.clear();
                    cliente = null;
                    refrescarCarrito();
                    BoletaDialog.mostrar(this, b);
                    cargarCatalogo();
                    if (alEmitir != null) alEmitir.run();
                },
                err -> {
                    emitiendo = false;
                    actualizarControles();
                    Tareas.mostrarError(this, err);
                    cargarCatalogo();
                });
    }

    private static String html(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
