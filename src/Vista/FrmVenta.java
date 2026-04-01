package Vista;

import Modelo.CajaDAO;
import Modelo.Clientes;
import Modelo.ClientesDAO;
import Modelo.ComisionesDAO;
import Modelo.DevolucionesDAO;
import Modelo.Login;
import Modelo.LoginDAO;
import Modelo.Productos;
import Modelo.ProductosDAO;
import Modelo.SesionUsuario;
import Modelo.Vendedores;
import Modelo.VendedoresDAO;
import Modelo.Ventas;
import Modelo.VentasDAO;
import Util.ExportadorExcel;
import Util.ExportadorPDF;
import java.awt.Component;
import java.awt.event.KeyEvent;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import Util.GsFormatter;
import Util.MilesRenderer;
import Util.ResizeUtil;
import Util.TableMaximizeUtil;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.KeyAdapter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import com.toedter.calendar.JDateChooser;
import java.awt.Frame;

public class FrmVenta extends javax.swing.JInternalFrame {
    
    private VentasDAO ventasDAO;
    private ProductosDAO productoDAO;
    private ClientesDAO cliDAO;
    private DefaultTableModel modeloTabla;
    private int totalVenta = 0;
    private Productos productoActual;
    private int idClienteSeleccionado = 0;
    private int idRolCliente = 0;              // 0 = sin cliente / ocasional por defecto
    private String nombreRolCliente = "OCASIONAL";
    private double totalVentaGs = 0;
    private int filaEditando = -1;
    private double cotizacionUsd = 0; // default fallback
    private double cotizacionRs  = 0; // default fallback
    private boolean actualizandoDescuento = false;
    private int idPresupuestoActual = 0;
    private final Modelo.PresupuestosDAO presupuestosDAO = new Modelo.PresupuestosDAO();

    public FrmVenta() {
        initComponents();
        inicializarTabla();
        inicializarTablaVentas();
        configurarBordesFoco();
        
        VendedoresDAO vendedoresDAO = new VendedoresDAO();
        // Sin TODOS - para crear venta
        cmbVendedor.setModel(new javax.swing.DefaultComboBoxModel<>(
            vendedoresDAO.obtenerNombresSinTodos().toArray(new String[0])
        ));
        
        // Mostrar comisión del primer vendedor al cargar
        if (cmbVendedor.getItemCount() > 0) {
            String nombreVendedor = cmbVendedor.getItemAt(0);
            for (Vendedores v : vendedoresDAO.obtenerActivos()) {
                if (v.getNombreCompleto().equals(nombreVendedor)) {
                    txtComision.setText(String.valueOf(v.getComisionPct()));
                    break;
                }
            }
        }
        
        // Con TODOS - para filtrar
        cmbFVendedor.setModel(new javax.swing.DefaultComboBoxModel<>(
            vendedoresDAO.obtenerNombres().toArray(new String[0])
        ));
        
        LoginDAO loginDAO = new LoginDAO();
        cmbFUsuario.setModel(new javax.swing.DefaultComboBoxModel<>(
            loginDAO.obtenerUsuarios().toArray(new String[0])
        ));
        
        // Fecha de hoy por defecto en los calendarios
        dcDesde.setDate(new java.util.Date());
        dcHasta.setDate(new java.util.Date());
        // Solo editar desde el calendario, no escribiendo
        ((javax.swing.JTextField) dcDesde.getDateEditor().getUiComponent()).setEditable(false);
        ((javax.swing.JTextField) dcHasta.getDateEditor().getUiComponent()).setEditable(false);
        
        txtNumeroVenta.setPreferredSize(new java.awt.Dimension(80, 20));
        txtNumeroVenta.setMinimumSize(new java.awt.Dimension(80, 20));
        
        txtNumeroVenta.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                    btnFiltrar.doClick();
                }
            }
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                // Solo permitir números o "TODOS"
                String texto = txtNumeroVenta.getText();
                if (!texto.equalsIgnoreCase("TODOS")) {
                    txtNumeroVenta.setText(texto.replaceAll("[^0-9]", ""));
                }
            }
        });
        
        txtFCliente.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
                    buscarClienteParaFiltro();
                }
            }
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                txtFCliente.setText(txtFCliente.getText().toUpperCase());
            }
        });
        
        tablaProductos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tablaProductosMouseClicked(evt);
            }
        });
        
        tablaProductos.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DELETE) {
                    eliminarProductoSeleccionado();
                }
            }
        });

        btnBorrarProductoCargado.setEnabled(false);
        txtDescuento.setEnabled(false);
        txtPorcentajeDescuento.setEnabled(false);
        tablaProductos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                btnBorrarProductoCargado.setEnabled(tablaProductos.getSelectedRow() != -1);
            }
        });

        cmbEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TODOS", "FINALIZADA", "PRESUPUESTO", "ANULADO" }));
        cmbEstado.setSelectedIndex(1); // arranca en FINALIZADA
        
        estiloTotal(txtTotalGs,  20, java.awt.Color.RED, java.awt.Color.WHITE);
        estiloTotal(txtTotalUsd, 14, java.awt.Color.BLACK,            new java.awt.Color(230, 255, 230)); // verde suave
        estiloTotal(txtTotalRs,  14, java.awt.Color.BLACK,            new java.awt.Color(230, 230, 255)); // azul suave
        estiloTotal(txtTotal, 14, java.awt.Color.BLACK, java.awt.Color.LIGHT_GRAY);
        txtTotalGs.setText("0"); txtTotalUsd.setText("0,00"); txtTotalRs.setText("0,00");
        
        txtPrecio.setFont(new java.awt.Font("Consolas", java.awt.Font.BOLD, 14));
        txtPrecio.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        txtPrecio.setForeground(java.awt.Color.BLACK);
        txtPrecio.setEditable(true);

        setClosable(true);
        setMaximizable(true);
        setIconifiable(false);
        setResizable(false);
        ventasDAO = new VentasDAO();
        productoDAO = new ProductosDAO();
        cliDAO = new ClientesDAO();
        setTitle("VENTA");
        setSize(980, 702);
        aplicarListenerRecursivo(this);
        configurarComponentes();
        lblNumeroVenta.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        actualizarNumeroVenta();
        configurarAtajos();
        ResizeUtil.hacerResponsive(this);
        cargarCotizaciones();
        
        chkPresupuesto.addActionListener(e -> {
            boolean esPresupuesto = chkPresupuesto.isSelected();
            Color fondo = esPresupuesto ? new Color(51, 153, 255) : new Color(204, 255, 255);
            jPanel1.setBackground(fondo);
            jPanel6.setBackground(fondo);
            btnFacturarVenta.setText(esPresupuesto ? "GUARDAR PRESUPUESTO" : "FACTURAR");
            actualizarNumeroVenta();
        });
        
        javax.swing.SwingUtilities.invokeLater(() -> {
            txtCliente.requestFocusInWindow();
        });
        modeloTabla = (DefaultTableModel) tablaProductos.getModel();
        
        txtDescuento.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                txtPorcentajeDescuento.setText("0");
                aplicarDescuento();
            }
        });

        txtPorcentajeDescuento.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                txtDescuento.setText("0");
                aplicarDescuento();
            }
        });
        
        buttonGroup1.add(rbContado);
        buttonGroup1.add(rbCredito);

        rbContado.addActionListener(e -> {
            cmbTipoPago.setEnabled(true);
        });

        rbCredito.addActionListener(e -> {
            cmbTipoPago.setEnabled(false);
            cmbTipoPago.setSelectedItem("CREDITO");
        });
    }
    
    private void buscarClienteParaFiltro() {
        String texto = txtFCliente.getText().trim();
        if (texto.isEmpty() || texto.equalsIgnoreCase("TODOS")) {
            btnFiltrar.doClick();
            return;
        }

        List<Clientes> lista = cliDAO.buscarPorNombreOId(texto);

        if (lista == null || lista.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cliente no encontrado.");
            return;
        }

        if (lista.size() == 1) {
            txtFCliente.setText(lista.get(0).getNombre());
            btnFiltrar.doClick();
        } else {
            DialogSelecionarCliente dlg = new DialogSelecionarCliente(
                (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this),
                true
            );
            dlg.cargarClientes(lista);
            dlg.setVisible(true);

            if (dlg.isSeleccionRealizada() && dlg.getClienteSeleccionado() != null) {
                txtFCliente.setText(dlg.getClienteSeleccionado().getNombre());
                btnFiltrar.doClick();
            }
        }
    }
    
    private void configurarBordesFoco() {
        javax.swing.JTextField[] campos = {
            txtCliente, txtRUC, txtDireccion, txtTelefono, txtNombreProducto, txtCategoria, txtMarca, txtPrecio, txtCantidad, txtDescuento, txtPorcentajeDescuento
        };
        Color celeste = new Color(0, 191, 255);
        for (javax.swing.JTextField campo : campos) {
            String titulo = "";
            if (campo.getBorder() instanceof javax.swing.border.TitledBorder) {
                titulo = ((javax.swing.border.TitledBorder) campo.getBorder()).getTitle();
            }
            final String t = titulo;
            campo.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override public void focusGained(java.awt.event.FocusEvent e) {
                    campo.setBorder(javax.swing.BorderFactory.createTitledBorder(
                        javax.swing.BorderFactory.createLineBorder(celeste, 1), t));
                }
                @Override public void focusLost(java.awt.event.FocusEvent e) {
                    campo.setBorder(javax.swing.BorderFactory.createTitledBorder(t));
                }
            });
        }
    }
    
    private void cargarCotizaciones() {
        String sql = "SELECT nombre, cotizacion FROM monedas";
        try (java.sql.Connection con = Modelo.Conexion.getConnection();
             java.sql.PreparedStatement ps = con.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String nombre = rs.getString("nombre");
                double valor  = rs.getDouble("cotizacion");
                if (nombre.equalsIgnoreCase("Dolar")) cotizacionUsd = valor;
                else if (nombre.equalsIgnoreCase("Real")) cotizacionRs = valor;
            }
        } catch (Exception e) {
            System.err.println("Error cargando cotizaciones: " + e.getMessage());
        }
    }
    
    @Override
    public void setMaximum(boolean maximum) throws java.beans.PropertyVetoException {
        int filas = getModelo().getRowCount();
        Object[][] datos = new Object[filas][11];
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < 11; j++) {
                datos[i][j] = getModelo().getValueAt(i, j);
            }
        }

        super.setMaximum(maximum);

        SwingUtilities.invokeLater(() -> {
            getModelo().setRowCount(0);
            for (Object[] fila : datos) {
                getModelo().addRow(fila);
            }
           // tablaProductos
            TableMaximizeUtil.ajustar(jPanel7, jScrollPane1, tablaProductos);

            // tblVentas
            TableMaximizeUtil.ajustar(jPanel11, jScrollPane2, tblVentas);
        });
    }
 
    private DefaultTableModel getModelo() {
        return (DefaultTableModel) tablaProductos.getModel();
    }
    
    private void configurarAtajos() {

        javax.swing.InputMap im = getRootPane().getInputMap(javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW);
        javax.swing.ActionMap am = getRootPane().getActionMap();

        // F3 = Facturar
        im.put(javax.swing.KeyStroke.getKeyStroke("F9"), "facturar");
        am.put("facturar", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                btnFacturarVenta.doClick();
            }
        });

        // ESC = Cancelar venta
        im.put(javax.swing.KeyStroke.getKeyStroke("ESCAPE"), "cancelar");
        am.put("cancelar", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                btnCancelarVenta.doClick();
            }
        });

        // F1 = Buscar cliente
        im.put(javax.swing.KeyStroke.getKeyStroke("F1"), "cliente");
        am.put("cliente", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                txtCliente.requestFocus();
            }
        });

        // F2 = Código barra
        im.put(javax.swing.KeyStroke.getKeyStroke("F2"), "producto");
        am.put("producto", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                txtCodigoBarra.requestFocus();
            }
        });
       
        txtCodigoBarra.requestFocus();
        
    }

    private enum TipoBusquedaCliente { NOMBRE_O_ID, TELEFONO, DIRECCION, RUC }

    private void buscarYCargarCliente(TipoBusquedaCliente tipo) {
        String texto;

        switch (tipo) {
            case NOMBRE_O_ID -> texto = txtCliente.getText().trim();
            case TELEFONO    -> texto = txtTelefono.getText().trim();
            case DIRECCION   -> texto = txtDireccion.getText().trim();
            case RUC         -> texto = txtRUC.getText().trim();
            default          -> { return; }
        }

        if (texto.isEmpty()) return;

        List<Clientes> lista;

        switch (tipo) {
            case NOMBRE_O_ID -> lista = cliDAO.buscarPorNombreOId(texto);
            case TELEFONO    -> lista = cliDAO.buscarPorTelefonoLike(texto);
            case DIRECCION   -> lista = cliDAO.buscarPorDireccionLike(texto);
            case RUC         -> lista = cliDAO.buscarPorRucLike(texto);
            default          -> { return; }
        }

        if (lista == null || lista.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cliente no encontrado");
            return;
        }

        Clientes c;

        if (lista.size() == 1) {
            c = lista.get(0);
        } else {
            DialogSelecionarCliente dlg = new DialogSelecionarCliente(
                (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this),
                true
            );
            dlg.cargarClientes(lista);
            dlg.setVisible(true);

            if (!dlg.isSeleccionRealizada()) return;

            c = dlg.getClienteSeleccionado();
            if (c == null) return;
        }
        
        Clientes completo = cliDAO.buscarPorId(c.getId_cliente());
        if (completo != null) c = completo;

        cargarClienteEnFormulario(c);
    }

    private void cargarClienteEnFormulario(Clientes c) {
        idClienteSeleccionado = c.getId_cliente();
        idRolCliente = c.getId_rol();

        nombreRolCliente =
            (c.getNombreRol() != null)
            ? c.getNombreRol()
            : "OCASIONAL";

        txtCliente.setText(c.getNombre());
        txtDireccion.setText(c.getDireccion());
        txtRUC.setText(c.getRuc_cedula());
        txtTelefono.setText(c.getTelefono());

        lblIdCliente.setText(String.valueOf(idClienteSeleccionado));
        lblRolCliente.setText(nombreRolCliente);

        // ✅ si ya había un producto cargado, actualizar el precio por el nuevo rol
        if (productoActual != null) {
            int precioAplicado = productoActual.getPrecio_venta(); // ocasional por defecto

            if (idRolCliente > 0) {
                Integer precioRol = productoDAO.obtenerPrecioPorRol(productoActual.getId_producto(), idRolCliente);
                if (precioRol != null && precioRol > 0) {
                    precioAplicado = precioRol;
                }
            }

            txtPrecio.setEditable(true);
            txtPrecio.setText(GsFormatter.format(precioAplicado));

            // opcional: recalcular total de línea si ya había cantidad escrita
            calcularTotalLineaActual();
        }
        refrescarPrecioProductoActual();
        txtCodigoBarra.requestFocus();
    }
    
    private void actualizarNumeroVenta() {
        if (chkPresupuesto.isSelected()) {
            lblNumeroVenta.setText(
                String.format("P-%04d", presupuestosDAO.siguienteNumero())
            );
        } else {
            lblNumeroVenta.setText(
                String.format("%04d", ventasDAO.obtenerSiguienteNumeroVenta())
            );
        }
    }
    
    private void inicializarTabla() {
        modeloTabla = new DefaultTableModel(
            new Object[][]{},
            new String[]{
                "ID_PROD", "COD_BARRA", "PRODUCTO", "CATEGORIA",
                "PRECIO_MIN", "PRECIO", "CANTIDAD", "MARCA",
                "TOTAL", "COSTO", "STOCK"
            }
        ) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        tablaProductos.setModel(modeloTabla);
        modeloTabla = (DefaultTableModel) tablaProductos.getModel();

        // Ocultar columnas
        ocultarColumna(0);
        ocultarColumna(1);
        ocultarColumna(3);
        ocultarColumna(4);
        ocultarColumna(9);
        ocultarColumna(10);

        // Aplicar renderers DESPUÉS de setModel
        MilesRenderer renderer = new MilesRenderer();
        tablaProductos.getColumnModel().getColumn(5).setCellRenderer(renderer);
        tablaProductos.getColumnModel().getColumn(6).setCellRenderer(renderer);
        tablaProductos.getColumnModel().getColumn(8).setCellRenderer(renderer);
    }
    
    private void ocultarColumna(int index) {
        var col = tablaProductos.getColumnModel().getColumn(index);
        col.setMinWidth(0);
        col.setMaxWidth(0);
        col.setPreferredWidth(0);
    }
    
    private void configurarComponentes() {
        // Enfocar el campo de código de barra al iniciar
        txtCodigoBarra.requestFocus();
    }
    
    // Método para cargar los datos del producto en los campos
    private void cargarDatosProducto(Productos producto) {
        productoActual = producto;

        txtNombreProducto.setText(producto.getNombre());
        txtCategoria.setText(producto.getCategoria());
        txtMarca.setText(producto.getMarca());

        // ====== PRECIO SEGÚN ROL ======
        int precioAplicado = obtenerPrecioAplicado(producto);

        txtPrecio.setEditable(true);
        txtPrecio.setText(GsFormatter.format(precioAplicado));

        // Reset de línea actual
        txtCantidad.setText("");
        txtTotal.setText(""); // total de línea, no acumulado

        if (producto.getStock() <= 0) {
            JOptionPane.showMessageDialog(this,
                "¡ADVERTENCIA! Este producto no tiene stock disponible\nStock actual: " + producto.getStock(),
                "Sin Stock",
                JOptionPane.WARNING_MESSAGE);
        }

        txtCantidad.requestFocus();
        txtCantidad.selectAll();
    }

    // Método para mostrar el diálogo de selección
    private void mostrarDialogoSeleccion(List<Productos> productos) {
        DialogSeleccionarProducto dialogo = new DialogSeleccionarProducto(
            (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this), 
            true
        );

        dialogo.cargarProductos(productos);
        dialogo.setVisible(true);

        // Verificar si se seleccionó un producto
        if (dialogo.isSeleccionRealizada()) {
            Productos productoSeleccionado = dialogo.getProductoSeleccionado();

            // Buscar el producto completo por ID para tener todos los datos
            Productos productoCompleto = productoDAO.buscarPorId(productoSeleccionado.getId_producto());

            if (productoCompleto != null) {
                cargarDatosProducto(productoCompleto);
            }
        } else {
            // Se canceló la selección
            limpiarCamposProducto();
            txtCodigoBarra.requestFocus();
        }
    }
    
    /* ========== AGREGAR PRODUCTO A LA TABLA ========== */
    private void agregarProductoATabla() {
        try {
            String cantidadTexto = txtCantidad.getText().replace(".", "").trim();

            if (cantidadTexto.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ingrese la cantidad", "Campo vacío", JOptionPane.WARNING_MESSAGE);
                txtCantidad.requestFocus();
                return;
            }

            int cantidad = Integer.parseInt(cantidadTexto);

            if (cantidad <= 0) {
                JOptionPane.showMessageDialog(this, "La cantidad debe ser mayor a 0", "Cantidad inválida", JOptionPane.WARNING_MESSAGE);
                txtCantidad.requestFocus();
                return;
            }

            int precio = Integer.parseInt(txtPrecio.getText().replace(".", "").trim());
            int totalLinea = precio * cantidad;

            // MODO EDICIÓN
            if (filaEditando != -1 && filaEditando < getModelo().getRowCount()) {

                // Validar margen mínimo en edición también
                int costFila = (int) getModelo().getValueAt(filaEditando, 9); // columna COSTO
                double margenMinimo = obtenerMargenMinimo();
                int precioMinimo = (int) Math.round(costFila * (1.0 + margenMinimo / 100.0));

                if (precio < precioMinimo) {
                    JOptionPane.showMessageDialog(this,
                        "Precio por debajo del margen mínimo permitido.\n" +
                        "Precio mínimo: " + GsFormatter.format(precioMinimo) + " Gs",
                        "Precio inválido", JOptionPane.ERROR_MESSAGE);
                    txtPrecio.requestFocus();
                    return;
                }

                getModelo().setValueAt(precio, filaEditando, 5);
                getModelo().setValueAt(cantidad, filaEditando, 6);
                getModelo().setValueAt(totalLinea, filaEditando, 8);
                filaEditando = -1;
                txtTotal.setText(GsFormatter.format(totalLinea));
                recalcularTotalesDesdeTabla();
                limpiarCamposProducto();
                txtCodigoBarra.requestFocus();
                return;
            }

            // MODO NORMAL
            if (productoActual == null) {
                JOptionPane.showMessageDialog(this, "Primero debe buscar un producto", "Sin producto", JOptionPane.WARNING_MESSAGE);
                txtCodigoBarra.requestFocus();
                return;
            }

            if (cantidad > productoActual.getStock()) {
                int confirmacion = JOptionPane.showConfirmDialog(this,
                    "Stock insuficiente\nCantidad solicitada: " + cantidad +
                    "\nStock disponible: " + productoActual.getStock() + "\n\n¿Desea continuar de todas formas?",
                    "Stock Insuficiente", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (confirmacion != JOptionPane.YES_OPTION) return;
            }

            // Obtener margen mínimo de BD
            double margenMinimo = obtenerMargenMinimo();
            int precioMinimo = (int) Math.round(productoActual.getPrecio_compra() * (1.0 + margenMinimo / 100.0));

            if (precio < precioMinimo) {
                JOptionPane.showMessageDialog(this,
                    "Precio por debajo del margen mínimo permitido.\n" +
                    "Precio mínimo: " + GsFormatter.format(precioMinimo) + " Gs",
                    "Precio inválido", JOptionPane.ERROR_MESSAGE);
                txtPrecio.requestFocus();
                return;
            }

            Object[] fila = {
                productoActual.getId_producto(),
                productoActual.getCodigo_barra(),
                productoActual.getNombre(),
                productoActual.getCategoria(),
                precioMinimo,
                precio,
                cantidad,
                productoActual.getMarca(),
                totalLinea,
                productoActual.getPrecio_compra(),
                productoActual.getStock()
            };

            getModelo().addRow(fila);

            // Verificación debug (podés eliminar después de confirmar que funciona)
            System.out.println("¿Mismo modelo? " + (getModelo() == tablaProductos.getModel()));
            System.out.println("Filas tras addRow: " + getModelo().getRowCount());

            tablaProductos.revalidate();
            tablaProductos.repaint();

            int ultimaFila = getModelo().getRowCount() - 1;
            tablaProductos.scrollRectToVisible(tablaProductos.getCellRect(ultimaFila, 0, true));

            txtTotal.setText(GsFormatter.format(totalLinea));
            recalcularTotalesDesdeTabla();
            limpiarCamposProducto();
            productoActual = null;
            txtCodigoBarra.requestFocus();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "La cantidad y el precio deben ser números válidos", "Error", JOptionPane.ERROR_MESSAGE);
            txtCantidad.requestFocus();
        }
    }
    
    private double obtenerMargenMinimo() {
        try {
            String sql = "SELECT margen_minimo FROM config_precios WHERE id_config=1";
            try (java.sql.Connection con = Modelo.Conexion.getConnection();
                 java.sql.PreparedStatement ps = con.prepareStatement(sql);
                 java.sql.ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return 20.0; // fallback
    }

    // ========== ACTUALIZAR STOCK ==========
    private void actualizarStockProductos() {
        for (int i = 0; i < getModelo().getRowCount(); i++) {
            int idProducto = (int) getModelo().getValueAt(i, 0);
            int cantidad   = (int) getModelo().getValueAt(i, 6);
            productoDAO.actualizarStock(idProducto, cantidad);
        }
    }
    
    // ========== MÉTODO 1: BUSCAR EXCLUSIVAMENTE POR CÓDIGO DE BARRA ==========
    private void buscarPorCodigoBarra(String codigoBarra) {
        try {
            Productos producto = productoDAO.buscarPorCodigoBarra(codigoBarra);
            
            if (producto != null) {
                cargarDatosProducto(producto);
            } else {
                JOptionPane.showMessageDialog(this,
                    "No se encontró ningún producto con ese código de barra\n" +
                    "Código buscado: " + codigoBarra,
                    "No encontrado",
                    JOptionPane.INFORMATION_MESSAGE);
                
                limpiarCamposProducto();
                txtCodigoBarra.requestFocus();
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al buscar producto: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    // ========== MÉTODO 2: BUSCAR POR NOMBRE O ID ==========
    private void buscarPorNombreOId(String busqueda) {
        try {
            List<Productos> productosEncontrados = productoDAO.buscarPorNombreOId(busqueda);
            
            if (productosEncontrados.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "No se encontró ningún producto\n" +
                    "Búsqueda: " + busqueda,
                    "No encontrado",
                    JOptionPane.INFORMATION_MESSAGE);
                
                limpiarCamposProducto();
                txtNombreProducto.requestFocus();
                
            } else if (productosEncontrados.size() == 1) {
                // Se encontró exactamente 1 producto
                cargarDatosProducto(productosEncontrados.get(0));
                
            } else {
                // Se encontraron MÚLTIPLES productos
                mostrarDialogoSeleccion(productosEncontrados, "nombre/ID");
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al buscar producto: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    // ========== MÉTODO 3: BUSCAR POR CATEGORÍA ==========
    private void buscarPorCategoria(String categoria) {
        try {
            List<Productos> productosEncontrados = productoDAO.buscarPorCategoria(categoria);
            
            if (productosEncontrados.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "No se encontraron productos en esa categoría\n" +
                    "Categoría buscada: " + categoria,
                    "No encontrado",
                    JOptionPane.INFORMATION_MESSAGE);
                
                txtCategoria.setText("");
                txtCategoria.requestFocus();
                
            } else if (productosEncontrados.size() == 1) {
                // Se encontró exactamente 1 producto
                cargarDatosProducto(productosEncontrados.get(0));
                
            } else {
                // Se encontraron MÚLTIPLES productos
                mostrarDialogoSeleccion(productosEncontrados, "categoría");
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al buscar productos: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    // ========== MÉTODO 4: BUSCAR POR MARCA ==========
    private void buscarPorMarca(String marca) {
        try {
            List<Productos> productosEncontrados = productoDAO.buscarPorMarca(marca);
            
            if (productosEncontrados.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "No se encontraron productos de esa marca\n" +
                    "Marca buscada: " + marca,
                    "No encontrado",
                    JOptionPane.INFORMATION_MESSAGE);
                
                txtMarca.setText("");
                txtMarca.requestFocus();
                
            } else if (productosEncontrados.size() == 1) {
                // Se encontró exactamente 1 producto
                cargarDatosProducto(productosEncontrados.get(0));
                
            } else {
                // Se encontraron MÚLTIPLES productos
                mostrarDialogoSeleccion(productosEncontrados, "marca");
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al buscar productos: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    // ========== MÉTODO: MOSTRAR DIÁLOGO DE SELECCIÓN ==========
    private void mostrarDialogoSeleccion(List<Productos> productos, String tipoBusqueda) {
        DialogSeleccionarProducto dialogo = new DialogSeleccionarProducto(
            (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this), 
            true
        );
        
        dialogo.cargarProductos(productos);
        dialogo.setTitle("Búsqueda por " + tipoBusqueda);
        dialogo.setVisible(true);
        
        // Verificar si se seleccionó un producto
        if (dialogo.isSeleccionRealizada()) {
            Productos productoSeleccionado = dialogo.getProductoSeleccionado();
            
            // Buscar el producto completo por ID para tener todos los datos
            Productos productoCompleto = productoDAO.buscarPorId(productoSeleccionado.getId_producto());
            
            if (productoCompleto != null) {
                cargarDatosProducto(productoCompleto);
            }
        } else {
            // Se canceló la selección
            limpiarCamposProducto();
            txtCodigoBarra.requestFocus();
        }
    }
        
    // Método que agrega el MouseListener a todos los componentes del formulario
    // de manera recursiva para que cualquier clic traiga el formulario al frente
    private void aplicarListenerRecursivo(java.awt.Component componente) {
        // Agregar el listener al componente actual
        componente.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                try {
                    setSelected(true);
                    toFront();
                    if (getParent() instanceof javax.swing.JLayeredPane) {
                        ((javax.swing.JLayeredPane)getParent()).moveToFront(FrmVenta.this);
                    }
                } catch (java.beans.PropertyVetoException ex) {
                    System.err.println("Error al traer formulario al frente: " + ex.getMessage());
                }
            }
        });
        
        // Si el componente es un contenedor, aplicar recursivamente a sus hijos
        if (componente instanceof java.awt.Container) {
            java.awt.Container contenedor = (java.awt.Container) componente;
            for (java.awt.Component hijo : contenedor.getComponents()) {
                aplicarListenerRecursivo(hijo);
            }
        }
    }
    
    private void limpiarFormulario() {
        txtCliente.setText("");
        txtDireccion.setText("");
        txtRUC.setText("");
        txtTelefono.setText("");
        limpiarCamposProducto();
        getModelo().setRowCount(0);
        totalVenta = 0;
        txtTotal.setText("");
        productoActual = null;
        cmbTipoPago.setSelectedIndex(0);
        rbContado.setSelected(true);
        txtCodigoBarra.requestFocus();
        idClienteSeleccionado = 0;
        idRolCliente = 0;
        nombreRolCliente = "OCASIONAL";
        txtTotalGs.setText("0");
        txtTotalUsd.setText("0,00");
        txtTotalRs.setText("0,00");
    }

    // ========== LIMPIAR CAMPOS PRODUCTO ==========
    private void limpiarCamposProducto() {
        txtCodigoBarra.setText("");
        txtNombreProducto.setText("");
        txtCategoria.setText("");
        txtMarca.setText("");
        txtPrecio.setText("");
        txtPrecio.setEditable(true);
        txtPrecio.setBackground(java.awt.Color.WHITE);
        txtCantidad.setText("");
        txtTotal.setText("");
    }
    
    private void calcularTotalLineaActual() {
        String precioStr = txtPrecio.getText().replace(".", "").trim();
        String cantTxt   = txtCantidad.getText().replace(".", "").trim();

        if (precioStr.isEmpty() || cantTxt.isEmpty()) {
            txtTotal.setText("");
            return;
        }

        try {
            int precio   = Integer.parseInt(precioStr);
            int cantidad = Integer.parseInt(cantTxt);

            if (precio <= 0 || cantidad <= 0) {
                txtTotal.setText("");
                return;
            }

            txtTotal.setText(GsFormatter.format(precio * cantidad));
        } catch (NumberFormatException e) {
            txtTotal.setText("");
        }
    }

    public void aplicarFormatoPrecios() {
        MilesRenderer renderer = new MilesRenderer();

        // PRECIO
        tablaProductos.getColumnModel().getColumn(5).setCellRenderer(renderer);
        // CANTIDAD
        tablaProductos.getColumnModel().getColumn(6).setCellRenderer(renderer);
        // TOTAL
        tablaProductos.getColumnModel().getColumn(8).setCellRenderer(renderer);
    }
 
    private void recalcularTotalesDesdeTabla() {
        long total = 0;
        for (int i = 0; i < modeloTabla.getRowCount(); i++) {
            Object valor = modeloTabla.getValueAt(i, 8);
            if (valor != null) {
                String limpio = valor.toString().replace(".", "").trim();
                if (!limpio.isEmpty()) total += Long.parseLong(limpio);
            }
        }
        totalVentaGs = total;

        // Resetear descuento al modificar tabla
        txtDescuento.setText("0");
        txtPorcentajeDescuento.setText("0");

        txtTotalGs.setText(GsFormatter.format(total));
        txtTotalUsd.setText(GsFormatter.formatDecimal(total / cotizacionUsd));
        txtTotalRs.setText(GsFormatter.formatDecimal(total / cotizacionRs));
        
        boolean hayProductos = modeloTabla.getRowCount() > 0;
        txtDescuento.setEnabled(hayProductos);
        txtPorcentajeDescuento.setEnabled(hayProductos);
        btnBorrarProductoCargado.setEnabled(hayProductos && tablaProductos.getSelectedRow() != -1);
    }

    private void estiloTotal(javax.swing.JTextField campo,int size, java.awt.Color colorTexto, java.awt.Color colorFondo) {
        campo.setEditable(false);
        campo.setFocusable(false);
        campo.setRequestFocusEnabled(false);
        // tamaño más grande
        campo.setFont(new java.awt.Font("Consolas", java.awt.Font.BOLD, size));
        // alineación derecha
        campo.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        campo.setForeground(colorTexto);
        campo.setBackground(colorFondo);
    }
    
    private void eliminarProductoSeleccionado() {
        int fila = tablaProductos.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto para eliminar", "Sin selección", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "¿Eliminar producto seleccionado?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        getModelo().removeRow(fila);
        recalcularTotalesDesdeTabla();
    }
    
    private int obtenerPrecioAplicado(Productos p) {
        int precio = p.getPrecio_venta(); // OCASIONAL por defecto

        if (idRolCliente > 0) {
            Integer precioRol = productoDAO.obtenerPrecioPorRol(p.getId_producto(), idRolCliente);
            if (precioRol != null && precioRol > 0) {
                precio = precioRol;
            }
        }

        return precio;
    }

    private void refrescarPrecioProductoActual() {
        if (productoActual == null) return;
        int precioAplicado = obtenerPrecioAplicado(productoActual);
        txtPrecio.setText(GsFormatter.format(precioAplicado));
    }
    /* ===== PANEL FILTRAR VENTAS =====*/
    
    private javax.swing.table.DefaultTableModel modelVentas;

    private void inicializarTablaVentas() {
        modelVentas = new javax.swing.table.DefaultTableModel(
            new Object[][]{},
            new String[]{"NRO_VENTA","FECHA","CLIENTE","TIPO_PAGO","TOTAL_GS","VENDEDOR","USUARIO","ESTADO","DEVOLUCION"}
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        tblVentas.setModel(modelVentas);

        // opcional: ordenar por columnas
        tblVentas.setAutoCreateRowSorter(true);
        
        tblVentas.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    int filaVista = tblVentas.getSelectedRow();
                    if (filaVista == -1) return;
                    int fila = tblVentas.convertRowIndexToModel(filaVista);
                    mostrarDetalleVenta(fila);
                }
            }
        });
        
        tblVentas.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int col) {

                // Formatear fecha
                if (value instanceof java.time.LocalDateTime)
                    value = ((java.time.LocalDateTime) value)
                        .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

                // Formatear números
                if (value instanceof Double)
                    value = Util.GsFormatter.format(((Double) value).longValue());

                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);

                // Color naranja si tiene devolución
                try {
                    int modelRow = table.convertRowIndexToModel(row);
                    Object dev = table.getModel().getValueAt(modelRow, 8);
                    String devStr = dev != null ? dev.toString().trim() : "";
                    if (!devStr.isEmpty() && !devStr.equalsIgnoreCase("NINGUNA")) {
                        setBackground(isSelected ? new Color(200, 120, 0) : new Color(255, 180, 50));
                        setForeground(Color.BLACK);
                    } else {
                        setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
                        setForeground(isSelected ? table.getSelectionForeground() : Color.BLACK);
                    }
                } catch (Exception e) {
                    setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
                }
                return this;
            }
        });
    }
    
    private void mostrarDetalleVenta(int fila) {
        int idVenta = (int) modelVentas.getValueAt(fila, 0);
        String estadoDev = modelVentas.getValueAt(fila, 8) != null ? 
                           modelVentas.getValueAt(fila, 8).toString() : "NINGUNA";

        double descuentoTicket = 0;
        Ventas vt = ventasDAO.obtenerPorId(idVenta);
        if (vt != null) descuentoTicket = vt.getDescuentoGs();

        Object[] cabecera = new Object[]{
            modelVentas.getValueAt(fila, 0),
            modelVentas.getValueAt(fila, 1),
            modelVentas.getValueAt(fila, 2),
            modelVentas.getValueAt(fila, 3),
            modelVentas.getValueAt(fila, 4),
            modelVentas.getValueAt(fila, 5),
            modelVentas.getValueAt(fila, 6),
            modelVentas.getValueAt(fila, 7),
            descuentoTicket,
            cotizacionUsd,
            cotizacionRs
        };

        List<VentasDAO.DetalleRow> detalleOriginal = ventasDAO.obtenerDetalle(idVenta);

        // Si tiene devolución parcial, preguntar qué ticket ver
        if ("PARCIAL".equals(estadoDev)) {
            String[] opciones = {"Ticket Original", "Ticket Actualizado", "Ambos"};
            int opcion = JOptionPane.showOptionDialog(this,
                "Esta venta tiene una devolución PARCIAL.\n¿Qué desea ver?",
                "Venta con Devolución",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, opciones, opciones[0]);

            if (opcion == 0) {
                // Ticket original
                DialogTicket ticket = new DialogTicket(
                    (java.awt.Frame) SwingUtilities.getWindowAncestor(this),
                    idVenta, cabecera, detalleOriginal);
                ticket.setVisible(true);

            } else if (opcion == 1) {
                // Ticket actualizado: restar devueltos
                mostrarTicketActualizado(idVenta, cabecera, detalleOriginal);

            } else if (opcion == 2) {
                // Ambos
                DialogTicket ticketOrig = new DialogTicket(
                    (java.awt.Frame) SwingUtilities.getWindowAncestor(this),
                    idVenta, cabecera, detalleOriginal);
                ticketOrig.setVisible(true);
                mostrarTicketActualizado(idVenta, cabecera, detalleOriginal);
            }

        } else {
            DialogTicket ticket = new DialogTicket(
                (java.awt.Frame) SwingUtilities.getWindowAncestor(this),
                idVenta, cabecera, detalleOriginal);
            ticket.setVisible(true);
        }
        
        List<VentasDAO.DetalleRow> detalle = ventasDAO.obtenerDetalle(idVenta);

        // Si tiene devolución parcial, restar cantidades devueltas
        Ventas ventaObj = ventasDAO.obtenerPorId(idVenta);
        if (ventaObj != null && "PARCIAL".equals(ventaObj.getEstadoDevolucion())) {
            DevolucionesDAO devDAO = new DevolucionesDAO();
            // Obtener todas las devoluciones de esta venta
            List<DevolucionesDAO.DetalleDevolucionRow> devueltos = devDAO.obtenerDetallesPorVenta(idVenta);

            // Restar cantidades
            for (VentasDAO.DetalleRow d : detalle) {
                for (DevolucionesDAO.DetalleDevolucionRow dev : devueltos) {
                    if (dev.idProducto == d.idProducto) {
                        d.cantidad -= dev.cantidadDevuelta;
                        d.subtotal = d.cantidad * d.precioUnitario;
                    }
                }
            }
            // Eliminar productos con cantidad 0
            detalle.removeIf(d -> d.cantidad <= 0);
            
            double nuevoTotal = detalle.stream().mapToDouble(d -> d.subtotal).sum();
            cabecera[4] = nuevoTotal;
        }
    }

    private void mostrarTicketActualizado(int idVenta, Object[] cabeceraOriginal,
            List<VentasDAO.DetalleRow> detalleOriginal) {

        // Obtener todas las devoluciones de esta venta
        Modelo.DevolucionesDAO devDAO = new Modelo.DevolucionesDAO();
        List<Modelo.DevolucionesDAO.DevolucionRow> devoluciones = devDAO.obtenerHistorial()
            .stream().filter(d -> d.idVenta == idVenta).toList();

        // Sumar cantidades devueltas por producto
        java.util.Map<Integer, Integer> devueltos = new java.util.HashMap<>();
        for (Modelo.DevolucionesDAO.DevolucionRow dev : devoluciones) {
            for (Modelo.DevolucionesDAO.DetalleDevolucionRow det : devDAO.obtenerDetalle(dev.idDevolucion)) {
                devueltos.merge(det.idProducto, det.cantidadDevuelta, Integer::sum);
            }
        }

        // Construir detalle actualizado
        List<VentasDAO.DetalleRow> detalleActualizado = new java.util.ArrayList<>();
        double nuevoTotal = 0;
        for (VentasDAO.DetalleRow d : detalleOriginal) {
            int cantDevuelta = devueltos.getOrDefault(d.idProducto, 0);
            int cantRestante = d.cantidad - cantDevuelta;
            if (cantRestante > 0) {
                double nuevoSubtotal = cantRestante * d.precioUnitario;
                nuevoTotal += nuevoSubtotal;
                detalleActualizado.add(new VentasDAO.DetalleRow(
                    d.producto, d.idProducto, cantRestante, d.precioUnitario, nuevoSubtotal));
            }
        }

        // Cabecera actualizada con nuevo total
        Object[] cabeceraActualizada = cabeceraOriginal.clone();
        cabeceraActualizada[4] = nuevoTotal;

        DialogTicket ticketActualizado = new DialogTicket(
            (java.awt.Frame) SwingUtilities.getWindowAncestor(this),
            idVenta, cabeceraActualizada, detalleActualizado);
        ticketActualizado.setTitle("Ticket Actualizado - Venta #" + idVenta);
        ticketActualizado.setVisible(true);
    }
    
    private LocalDate parseFecha(String texto) {

        if (texto == null) return null;

        texto = texto.trim();

        if (texto.equals("00/00/0000") || texto.equals("//")) return null;

        try {
            DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            return LocalDate.parse(texto, f);
        } catch (Exception e) {
            return null;
        }
    }
    
    private void configurarFechaMask(javax.swing.JFormattedTextField ff) {
        try {
            javax.swing.text.MaskFormatter mf = new javax.swing.text.MaskFormatter("##/##/####");
            mf.setPlaceholderCharacter('0');
            mf.setValueContainsLiteralCharacters(true);
            ff.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(mf));

            // ← fecha de hoy por defecto
            String hoy = java.time.LocalDate.now()
                    .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            ff.setText(hoy);

        } catch (java.text.ParseException e) {
            e.printStackTrace();
        }
    }
    
    private void aplicarDescuento() {
        if (totalVentaGs <= 0) return;

        // Calcular el total mínimo permitido según precios de rol
        long totalMinimo = 0;
        for (int i = 0; i < modeloTabla.getRowCount(); i++) {
            Object precioMin = modeloTabla.getValueAt(i, 4); // columna PRECIO_MIN (precio por rol)
            Object cantidad  = modeloTabla.getValueAt(i, 6); // columna CANTIDAD
            if (precioMin != null && cantidad != null) {
                totalMinimo += Long.parseLong(precioMin.toString().replace(".", "").trim())
                             * Long.parseLong(cantidad.toString().replace(".", "").trim());
            }
        }

        double descuentoMaximo = totalVentaGs - totalMinimo;
        if (descuentoMaximo < 0) descuentoMaximo = 0;

        try {
            String gsTexto  = txtDescuento.getText().replace(".", "").trim();
            String pctTexto = txtPorcentajeDescuento.getText().replace(",", ".").trim();

            double descuentoGs  = gsTexto.isEmpty()  || gsTexto.equals("0")  ? 0 : Double.parseDouble(gsTexto);
            double descuentoPct = pctTexto.isEmpty() || pctTexto.equals("0") ? 0 : Double.parseDouble(pctTexto);

            if (!actualizandoDescuento) {
                actualizandoDescuento = true;

                if (descuentoGs > 0) {
                    // Validar que no baje del costo
                    if (descuentoGs > descuentoMaximo) {
                        descuentoGs = descuentoMaximo;
                        txtDescuento.setText(GsFormatter.format((long) descuentoGs));
                        JOptionPane.showMessageDialog(this,
                            "Descuento máximo permitido: " + GsFormatter.format((long) descuentoMaximo) + " Gs\n" +
                            "No se puede vender por debajo del costo.",
                            "Límite de descuento", JOptionPane.WARNING_MESSAGE);
                    }
                    descuentoPct = (descuentoGs / totalVentaGs) * 100;
                    txtPorcentajeDescuento.setText(String.format("%.1f", descuentoPct));

                } else if (descuentoPct > 0) {
                    descuentoGs = (totalVentaGs * descuentoPct) / 100;
                    if (descuentoGs > descuentoMaximo) {
                        descuentoGs = descuentoMaximo;
                        descuentoPct = (descuentoGs / totalVentaGs) * 100;
                        txtPorcentajeDescuento.setText(String.format("%.1f", descuentoPct));
                        txtDescuento.setText(GsFormatter.format((long) descuentoGs));
                        JOptionPane.showMessageDialog(this,
                            "Descuento máximo permitido: " + String.format("%.1f", descuentoPct) + "%\n" +
                            "No se puede vender por debajo del costo.",
                            "Límite de descuento", JOptionPane.WARNING_MESSAGE);
                    } else {
                        txtDescuento.setText(GsFormatter.format((long) descuentoGs));
                    }
                }

                actualizandoDescuento = false;
            }

            double totalConDescuento = totalVentaGs - descuentoGs;

            txtTotalGs.setText(GsFormatter.format((long) totalConDescuento));
            txtTotalUsd.setText(GsFormatter.formatDecimal(totalConDescuento / cotizacionUsd));
            txtTotalRs.setText(GsFormatter.formatDecimal(totalConDescuento / cotizacionRs));

        } catch (NumberFormatException e) {
            // ignorar entrada inválida
        }
    }
    
    private void guardarPresupuesto() {
        if (modeloTabla.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay productos para guardar.");
            return;
        }

        Login usuarioActual = SesionUsuario.getUsuarioActual();
        int idUsuario = usuarioActual != null ? usuarioActual.getId_usuario() : 0;

        Integer idVendedor = null;
        String nombreVendedor = cmbVendedor.getSelectedItem().toString();
        if (!nombreVendedor.isBlank()) {
            VendedoresDAO vendedoresDAO = new VendedoresDAO();
            for (Vendedores v : vendedoresDAO.obtenerActivos()) {
                if (v.getNombreCompleto().equals(nombreVendedor)) {
                    idVendedor = v.getIdVendedor();
                    break;
                }
            }
        }

        double descuento = 0;
        String descTexto = txtDescuento.getText().replace(".", "").trim();
        if (!descTexto.isEmpty() && !descTexto.equals("0"))
            descuento = Double.parseDouble(descTexto);

        double total = Double.parseDouble(txtTotalGs.getText().replace(".", "").trim());

        // Armar detalle
        List<Modelo.PresupuestosDAO.DetallePresupuestoRow> detalle = new java.util.ArrayList<>();
        for (int i = 0; i < modeloTabla.getRowCount(); i++) {
            int idProd   = (int) modeloTabla.getValueAt(i, 0);
            int cantidad = (int) modeloTabla.getValueAt(i, 6);
            double precio   = (double) ((int) modeloTabla.getValueAt(i, 5));
            double subtotal = (double) ((int) modeloTabla.getValueAt(i, 8));
            detalle.add(new Modelo.PresupuestosDAO.DetallePresupuestoRow(
                0, idProd, "", "", cantidad, precio, subtotal));
        }

        int id = presupuestosDAO.guardar(
            idClienteSeleccionado > 0 ? idClienteSeleccionado : null,
            total, descuento,
            cmbTipoPago.getSelectedItem().toString(),
            idUsuario, idVendedor, null, detalle
        );

        if (id > 0) {
            JOptionPane.showMessageDialog(this,
                "Presupuesto #" + String.format("%04d", id) + " guardado correctamente.",
                "Presupuesto Guardado", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            actualizarNumeroVenta();
        } else {
            JOptionPane.showMessageDialog(this, "Error al guardar el presupuesto.", "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public void cargarPresupuesto(int idPresupuesto) {
        Modelo.PresupuestosDAO.PresupuestoCompleto p = presupuestosDAO.obtenerPorId(idPresupuesto);
        if (p == null) {
            JOptionPane.showMessageDialog(this, "No se encontró el presupuesto.");
            return;
        }

        // Limpiar formulario primero
        limpiarFormulario();
        idPresupuestoActual = idPresupuesto;

        // Marcar como presupuesto
        chkPresupuesto.setSelected(true);
        jPanel1.setBackground(new Color(51, 153, 255));
        jPanel6.setBackground(new Color(51, 153, 255));
        btnFacturarVenta.setText("GUARDAR PRESUPUESTO");

        // Cargar cliente
        if (p.idCliente != null) {
            Clientes c = cliDAO.buscarPorId(p.idCliente);
            if (c != null) cargarClienteEnFormulario(c);
        }

        // Cargar vendedor
        if (p.idVendedor != null) {
            VendedoresDAO vDAO = new VendedoresDAO();
            for (Vendedores v : vDAO.obtenerActivos()) {
                if (v.getIdVendedor() == p.idVendedor) {
                    cmbVendedor.setSelectedItem(v.getNombreCompleto());
                    break;
                }
            }
        }

        // Cargar tipo de pago
        cmbTipoPago.setSelectedItem(p.tipoPago);

        // Cargar descuento
        txtDescuento.setText(GsFormatter.format((long) p.descuentoGs));

        // Cargar productos
        for (Modelo.PresupuestosDAO.DetallePresupuestoRow d : presupuestosDAO.obtenerDetalle(idPresupuesto)) {
            Productos prod = productoDAO.buscarPorId(d.idProducto);
            if (prod == null) continue;
            double margen = obtenerMargenMinimo();
            int precioMin = (int) Math.round(prod.getPrecio_compra() * (1.0 + margen / 100.0));
            modeloTabla.addRow(new Object[]{
                d.idProducto, prod.getCodigo_barra(), prod.getNombre(),
                prod.getCategoria(), precioMin,
                (int) d.precioUnitario, d.cantidad,
                prod.getMarca(), (int) d.subtotal,
                prod.getPrecio_compra(), prod.getStock()
            });
        }

        recalcularTotalesDesdeTabla();
        aplicarDescuento();
        lblNumeroVenta.setText("P-" + String.format("%04d", idPresupuesto));

        // Activar el tab CREAR VENTA
        jTabbedPane.setSelectedIndex(0);
    }
    
     /* This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor. */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        buttonGroup2 = new javax.swing.ButtonGroup();
        jTabbedPane = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        txtDireccion = new javax.swing.JTextField();
        txtRUC = new javax.swing.JTextField();
        txtTelefono = new javax.swing.JTextField();
        txtCliente = new javax.swing.JTextField();
        txtNombreProducto = new javax.swing.JTextField();
        txtCodigoBarra = new javax.swing.JTextField();
        txtCategoria = new javax.swing.JTextField();
        txtMarca = new javax.swing.JTextField();
        txtPrecio = new javax.swing.JTextField();
        txtTotal = new javax.swing.JTextField();
        txtCantidad = new javax.swing.JTextField();
        jPanel8 = new javax.swing.JPanel();
        chkPresupuesto = new javax.swing.JCheckBox();
        lblNumeroVenta = new javax.swing.JLabel();
        btnCargar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        jPanel5 = new javax.swing.JPanel();
        lblRolCliente = new javax.swing.JLabel();
        jlabel = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        lblIdCliente = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tablaProductos = new javax.swing.JTable();
        jPanel6 = new javax.swing.JPanel();
        btnFacturarVenta = new javax.swing.JButton();
        btnCancelarVenta = new javax.swing.JButton();
        txtPorcentajeDescuento = new javax.swing.JTextField();
        rbContado = new javax.swing.JRadioButton();
        rbCredito = new javax.swing.JRadioButton();
        cmbTipoPago = new javax.swing.JComboBox<>();
        txtTotalUsd = new javax.swing.JTextField();
        txtTotalRs = new javax.swing.JTextField();
        txtTotalGs = new javax.swing.JTextField();
        txtDescuento = new javax.swing.JTextField();
        btnBorrarProductoCargado = new javax.swing.JButton();
        cmbVendedor = new javax.swing.JComboBox<>();
        txtComision = new javax.swing.JTextField();
        jPanel2 = new javax.swing.JPanel();
        jPanel9 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        cmbFiltrarTipoPago = new javax.swing.JComboBox<>();
        txtNumeroVenta = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtFCliente = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        cmbFUsuario = new javax.swing.JComboBox<>();
        cmbFVendedor = new javax.swing.JComboBox<>();
        cmbEstado = new javax.swing.JComboBox<>();
        jLabel9 = new javax.swing.JLabel();
        dcDesde = new com.toedter.calendar.JDateChooser();
        dcHasta = new com.toedter.calendar.JDateChooser();
        jPanel11 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblVentas = new javax.swing.JTable();
        jPanel10 = new javax.swing.JPanel();
        btnLimpiarCampos = new javax.swing.JButton();
        btnFiltrar = new javax.swing.JButton();
        btnEstaSemana = new javax.swing.JButton();
        btnExportarPdf = new javax.swing.JButton();
        btnExportarExcel = new javax.swing.JButton();
        btnHoy = new javax.swing.JButton();
        btnAyer = new javax.swing.JButton();

        setClosable(true);
        setMaximizable(true);
        setTitle("VENTA");

        jPanel1.setBackground(new java.awt.Color(204, 255, 255));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtDireccion.setBorder(javax.swing.BorderFactory.createTitledBorder("DIRECCION:"));
        txtDireccion.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtDireccionKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtDireccionKeyReleased(evt);
            }
        });
        jPanel4.add(txtDireccion, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 10, 180, -1));

        txtRUC.setBorder(javax.swing.BorderFactory.createTitledBorder("RUC/CI:"));
        txtRUC.addActionListener(this::txtRUCActionPerformed);
        txtRUC.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtRUCKeyPressed(evt);
            }
        });
        jPanel4.add(txtRUC, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 10, 150, -1));

        txtTelefono.setBorder(javax.swing.BorderFactory.createTitledBorder("TELEFONO:"));
        txtTelefono.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtTelefonoKeyPressed(evt);
            }
        });
        jPanel4.add(txtTelefono, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 10, 150, -1));

        txtCliente.setBorder(javax.swing.BorderFactory.createTitledBorder("CLIENTE:"));
        txtCliente.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtClienteKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtClienteKeyReleased(evt);
            }
        });
        jPanel4.add(txtCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 290, -1));

        txtNombreProducto.setBorder(javax.swing.BorderFactory.createTitledBorder("NOMBRE DEL PRODUCTO:"));
        txtNombreProducto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtNombreProductoKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtNombreProductoKeyReleased(evt);
            }
        });
        jPanel4.add(txtNombreProducto, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, 290, -1));

        txtCodigoBarra.setBackground(new java.awt.Color(255, 255, 153));
        txtCodigoBarra.setBorder(javax.swing.BorderFactory.createTitledBorder("CODIGO DE BARRA:"));
        txtCodigoBarra.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtCodigoBarraKeyPressed(evt);
            }
        });
        jPanel4.add(txtCodigoBarra, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 110, 290, -1));

        txtCategoria.setBorder(javax.swing.BorderFactory.createTitledBorder("CATEGORIA:"));
        txtCategoria.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtCategoriaKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCategoriaKeyReleased(evt);
            }
        });
        jPanel4.add(txtCategoria, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 60, 260, -1));

        txtMarca.setBorder(javax.swing.BorderFactory.createTitledBorder("MARCA:"));
        txtMarca.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtMarcaKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtMarcaKeyReleased(evt);
            }
        });
        jPanel4.add(txtMarca, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 60, 230, -1));

        txtPrecio.setBorder(javax.swing.BorderFactory.createTitledBorder("PRECIO PRODUCTO:"));
        txtPrecio.addActionListener(this::txtPrecioActionPerformed);
        txtPrecio.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtPrecioKeyPressed(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtPrecioKeyTyped(evt);
            }
        });
        jPanel4.add(txtPrecio, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 110, 150, -1));

        txtTotal.setEditable(false);
        txtTotal.setBorder(javax.swing.BorderFactory.createTitledBorder("TOTAL:"));
        txtTotal.addActionListener(this::txtTotalActionPerformed);
        txtTotal.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtTotalKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTotalKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtTotalKeyTyped(evt);
            }
        });
        jPanel4.add(txtTotal, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 110, 130, -1));

        txtCantidad.setBorder(javax.swing.BorderFactory.createTitledBorder("CANTIDAD:"));
        txtCantidad.addActionListener(this::txtCantidadActionPerformed);
        txtCantidad.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtCantidadKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCantidadKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtCantidadKeyTyped(evt);
            }
        });
        jPanel4.add(txtCantidad, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 110, 100, -1));

        jPanel8.setBackground(new java.awt.Color(204, 255, 255));
        jPanel8.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel8.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        chkPresupuesto.setBackground(new java.awt.Color(255, 255, 255));
        chkPresupuesto.setFont(new java.awt.Font("Segoe UI", 1, 10)); // NOI18N
        chkPresupuesto.setText("PRESUPUESTO");
        jPanel8.add(chkPresupuesto, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 40, 100, 30));

        lblNumeroVenta.setBackground(new java.awt.Color(51, 51, 255));
        lblNumeroVenta.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        lblNumeroVenta.setForeground(new java.awt.Color(255, 255, 255));
        lblNumeroVenta.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 2));
        lblNumeroVenta.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        lblNumeroVenta.setOpaque(true);
        jPanel8.add(lblNumeroVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 100, 20));

        jPanel4.add(jPanel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(820, 70, 120, 80));

        btnCargar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/add.png"))); // NOI18N
        btnCargar.addActionListener(this::btnCargarActionPerformed);
        btnCargar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnCargarKeyPressed(evt);
            }
        });
        jPanel4.add(btnCargar, new org.netbeans.lib.awtextra.AbsoluteConstraints(720, 110, 40, 40));

        btnLimpiar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/clean.png"))); // NOI18N
        btnLimpiar.addActionListener(this::btnLimpiarActionPerformed);
        jPanel4.add(btnLimpiar, new org.netbeans.lib.awtextra.AbsoluteConstraints(770, 110, 40, 40));

        jPanel5.setBackground(new java.awt.Color(204, 255, 255));
        jPanel5.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel5.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblRolCliente.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jPanel5.add(lblRolCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 10, 80, 10));

        jlabel.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jlabel.setText(" ID:");
        jPanel5.add(jlabel, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 30, 20, 10));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel1.setText("T.C:");
        jPanel5.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(3, 10, 30, 10));

        lblIdCliente.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jPanel5.add(lblIdCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 30, 30, 10));

        jPanel4.add(jPanel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(820, 10, 120, 50));

        jPanel1.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 11, 950, 160));

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));
        jPanel7.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel7.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tablaProductos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "PRODUCTOS", "PRECIO", "CANTIDAD", "MARCA", "TOTAL"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tablaProductos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tablaProductosMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tablaProductos);

        jPanel7.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 950, 290));

        jPanel1.add(jPanel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 180, 950, 290));

        jPanel6.setBackground(new java.awt.Color(204, 255, 255));
        jPanel6.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel6.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnFacturarVenta.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnFacturarVenta.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/factura.png"))); // NOI18N
        btnFacturarVenta.setText("FACTURAR");
        btnFacturarVenta.addActionListener(this::btnFacturarVentaActionPerformed);
        jPanel6.add(btnFacturarVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(770, 90, 170, 50));

        btnCancelarVenta.setBackground(new java.awt.Color(255, 102, 102));
        btnCancelarVenta.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnCancelarVenta.setText("CANCELAR");
        btnCancelarVenta.addActionListener(this::btnCancelarVentaActionPerformed);
        jPanel6.add(btnCancelarVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 90, 123, 50));

        txtPorcentajeDescuento.setText("0");
        txtPorcentajeDescuento.setBorder(javax.swing.BorderFactory.createTitledBorder("% :"));
        txtPorcentajeDescuento.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtPorcentajeDescuentoKeyPressed(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtPorcentajeDescuentoKeyTyped(evt);
            }
        });
        jPanel6.add(txtPorcentajeDescuento, new org.netbeans.lib.awtextra.AbsoluteConstraints(480, 10, 40, 40));

        rbContado.setBackground(new java.awt.Color(255, 255, 255));
        rbContado.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        rbContado.setSelected(true);
        rbContado.setText("CONTADO");
        jPanel6.add(rbContado, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 90, 30));

        rbCredito.setBackground(new java.awt.Color(255, 255, 255));
        rbCredito.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        rbCredito.setText("CREDITO");
        jPanel6.add(rbCredito, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 10, 90, 30));

        cmbTipoPago.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "EFECTIVO", "TRANSFERENCIA", "QR" }));
        jPanel6.add(cmbTipoPago, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 10, 130, 30));

        txtTotalUsd.setEditable(false);
        txtTotalUsd.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtTotalUsd.setBorder(javax.swing.BorderFactory.createTitledBorder("TOTAL $:"));
        jPanel6.add(txtTotalUsd, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 10, 90, 40));

        txtTotalRs.setEditable(false);
        txtTotalRs.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtTotalRs.setToolTipText("");
        txtTotalRs.setBorder(javax.swing.BorderFactory.createTitledBorder("TOTAL RS:"));
        jPanel6.add(txtTotalRs, new org.netbeans.lib.awtextra.AbsoluteConstraints(530, 10, 90, 40));

        txtTotalGs.setEditable(false);
        txtTotalGs.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        txtTotalGs.setBorder(javax.swing.BorderFactory.createTitledBorder("TOTAL GS:"));
        txtTotalGs.addActionListener(this::txtTotalGsActionPerformed);
        txtTotalGs.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTotalGsKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtTotalGsKeyTyped(evt);
            }
        });
        jPanel6.add(txtTotalGs, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 10, 160, 60));

        txtDescuento.setText("0");
        txtDescuento.setBorder(javax.swing.BorderFactory.createTitledBorder("DESCUENTO:"));
        txtDescuento.addActionListener(this::txtDescuentoActionPerformed);
        txtDescuento.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtDescuentoKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtDescuentoKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtDescuentoKeyTyped(evt);
            }
        });
        jPanel6.add(txtDescuento, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 10, 120, -1));

        btnBorrarProductoCargado.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/borrar.png"))); // NOI18N
        btnBorrarProductoCargado.addActionListener(this::btnBorrarProductoCargadoActionPerformed);
        jPanel6.add(btnBorrarProductoCargado, new org.netbeans.lib.awtextra.AbsoluteConstraints(900, 20, 40, 40));

        cmbVendedor.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbVendedor.setBorder(javax.swing.BorderFactory.createTitledBorder("VENDEDOR:"));
        cmbVendedor.addActionListener(this::cmbVendedorActionPerformed);
        jPanel6.add(cmbVendedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 65, 180, 50));

        txtComision.setEditable(false);
        txtComision.setBorder(javax.swing.BorderFactory.createTitledBorder("%:"));
        jPanel6.add(txtComision, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 70, 40, 40));

        jPanel1.add(jPanel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 480, 950, 150));

        jTabbedPane.addTab("CREAR VENTA", jPanel1);

        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel9.setBackground(new java.awt.Color(255, 255, 255));
        jPanel9.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel9.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel2.setText("DESDE:");
        jPanel9.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, 20));

        jLabel3.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel3.setText("HASTA:");
        jPanel9.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 10, -1, 20));

        cmbFiltrarTipoPago.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TODOS", "EFECTIVO", "TRANSFERENCIA", "QR" }));
        jPanel9.add(cmbFiltrarTipoPago, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 50, -1, 20));

        txtNumeroVenta.setFont(new java.awt.Font("Inter", 1, 15)); // NOI18N
        txtNumeroVenta.setText("TODOS");
        jPanel9.add(txtNumeroVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(610, 10, -1, 20));

        jLabel4.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel4.setText("NRO. VENTA:");
        jPanel9.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 10, -1, 20));

        txtFCliente.setFont(new java.awt.Font("Inter", 1, 15)); // NOI18N
        txtFCliente.setText("TODOS");
        jPanel9.add(txtFCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 50, 130, 20));

        jLabel5.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel5.setText("CLIENTE:");
        jPanel9.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, -1, 20));

        jLabel6.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel6.setText("VENDEDOR:");
        jPanel9.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 80, -1, -1));

        jLabel7.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel7.setText("USUARIO:");
        jPanel9.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 110, 80, -1));

        jLabel8.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel8.setText("TIPO DE PAGO:");
        jPanel9.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 50, -1, -1));

        cmbFUsuario.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TODOS", "Item 2", "Item 3", "Item 4" }));
        jPanel9.add(cmbFUsuario, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 110, 110, 20));

        cmbFVendedor.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TODOS", "Item 2", "Item 3", "Item 4" }));
        jPanel9.add(cmbFVendedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 80, 110, 20));

        cmbEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TODOS", "FACTURADO", "PRESUPUESTO", "ANULADO" }));
        cmbEstado.setSelectedIndex(1);
        jPanel9.add(cmbEstado, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 80, 160, 20));

        jLabel9.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel9.setText("ESTADO:");
        jPanel9.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 80, -1, -1));

        dcDesde.setRequestFocusEnabled(false);
        jPanel9.add(dcDesde, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 10, 160, 20));

        dcHasta.setRequestFocusEnabled(false);
        jPanel9.add(dcHasta, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 10, 170, 20));

        jPanel2.add(jPanel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 700, 150));

        jPanel11.setBackground(new java.awt.Color(255, 255, 255));
        jPanel11.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel11.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblVentas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "NRO_VENTA", "FECHA", "CLIENTE", "TIPO_PAGO", "TOTAL_GS", "VENDEDOR", "USUARIO", "ESTADO", "DEVOLUCION"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tblVentas);

        jPanel11.add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 950, 460));

        jPanel2.add(jPanel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 170, 950, 460));

        jPanel10.setBackground(new java.awt.Color(255, 255, 255));
        jPanel10.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel10.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnLimpiarCampos.setBackground(new java.awt.Color(255, 102, 102));
        btnLimpiarCampos.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        btnLimpiarCampos.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/clean.png"))); // NOI18N
        btnLimpiarCampos.setText("LIMPIAR");
        btnLimpiarCampos.addActionListener(this::btnLimpiarCamposActionPerformed);
        jPanel10.add(btnLimpiarCampos, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 100, 50, 40));

        btnFiltrar.setText("FILTRAR");
        btnFiltrar.addActionListener(this::btnFiltrarActionPerformed);
        jPanel10.add(btnFiltrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 100, 110, 40));

        btnEstaSemana.setText("ESTA SEMANA");
        btnEstaSemana.addActionListener(this::btnEstaSemanaActionPerformed);
        jPanel10.add(btnEstaSemana, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 50, 170, 40));

        btnExportarPdf.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/archivo-pdf.png"))); // NOI18N
        btnExportarPdf.addActionListener(this::btnExportarPdfActionPerformed);
        jPanel10.add(btnExportarPdf, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 100, 40, 40));

        btnExportarExcel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/xlsx.png"))); // NOI18N
        btnExportarExcel.addActionListener(this::btnExportarExcelActionPerformed);
        jPanel10.add(btnExportarExcel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, 40, 40));

        btnHoy.setText("HOY");
        btnHoy.addActionListener(this::btnHoyActionPerformed);
        jPanel10.add(btnHoy, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 10, 80, 30));

        btnAyer.setText("AYER");
        btnAyer.addActionListener(this::btnAyerActionPerformed);
        jPanel10.add(btnAyer, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 10, 80, 30));

        jPanel2.add(jPanel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(720, 10, 240, 150));

        jTabbedPane.addTab("FILTRAR VENTA", jPanel2);

        getContentPane().add(jTabbedPane, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnAyerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAyerActionPerformed
        cmbEstado.setSelectedIndex(1);
        cmbFiltrarTipoPago.setSelectedIndex(0);
        cmbFVendedor.setSelectedIndex(0);
        cmbFUsuario.setSelectedIndex(0);
        txtFCliente.setText("TODOS");
        txtNumeroVenta.setText("TODOS");
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.add(java.util.Calendar.DAY_OF_MONTH, -1);
        dcDesde.setDate(cal.getTime());
        dcHasta.setDate(cal.getTime());
        btnFiltrar.doClick();
    }//GEN-LAST:event_btnAyerActionPerformed

    private void btnHoyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHoyActionPerformed
        cmbEstado.setSelectedIndex(1);
        cmbFiltrarTipoPago.setSelectedIndex(0);
        cmbFVendedor.setSelectedIndex(0);
        cmbFUsuario.setSelectedIndex(0);
        txtFCliente.setText("TODOS");
        txtNumeroVenta.setText("TODOS");
        dcDesde.setDate(new java.util.Date());
        dcHasta.setDate(new java.util.Date());
        btnFiltrar.doClick();
    }//GEN-LAST:event_btnHoyActionPerformed

    private void btnExportarExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarExcelActionPerformed
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("VENTAS.xlsx"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".xlsx")) ruta += ".xlsx";

            try {
                ExportadorExcel.exportar(tblVentas, ruta);
                JOptionPane.showMessageDialog(this, "Excel creado exitosamente");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnExportarExcelActionPerformed

    private void btnExportarPdfActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarPdfActionPerformed
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("VENTAS.pdf"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".pdf")) ruta += ".pdf";

            try {
                ExportadorPDF.exportar(tblVentas, ruta, "LISTA DE VENTAS");
                JOptionPane.showMessageDialog(this, "PDF creado exitosamente");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnExportarPdfActionPerformed

    private void btnEstaSemanaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEstaSemanaActionPerformed
        cmbEstado.setSelectedIndex(1);
        cmbFiltrarTipoPago.setSelectedIndex(0);
        cmbFVendedor.setSelectedIndex(0);
        cmbFUsuario.setSelectedIndex(0);
        txtFCliente.setText("TODOS");
        txtNumeroVenta.setText("TODOS");
        java.util.Calendar inicio = java.util.Calendar.getInstance();
        inicio.set(java.util.Calendar.DAY_OF_WEEK, inicio.getFirstDayOfWeek());
        dcDesde.setDate(inicio.getTime());
        dcHasta.setDate(new java.util.Date());
        btnFiltrar.doClick();
    }//GEN-LAST:event_btnEstaSemanaActionPerformed

    private void btnFiltrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFiltrarActionPerformed
        LocalDate desde = dcDesde.getDate() != null
        ? dcDesde.getDate().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate()
        : null;
        LocalDate hasta = dcHasta.getDate() != null
        ? dcHasta.getDate().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate()
        : null;

        String tipoPago = cmbFiltrarTipoPago.getSelectedItem().toString(); // combo del panel FILTRAR
        String cliente = txtFCliente.getText().trim();
        String estado = cmbEstado.getSelectedItem().toString();  // FACTURADO/PRESUPUESTO/ANULADO
        String usuario = cmbFUsuario.getSelectedItem().toString();  // si vas a filtrar por usuario
        String vendedor = cmbFVendedor.getSelectedItem().toString();// si vas a filtrar por vendedor

        Integer nroVenta = null;
        if (!txtNumeroVenta.getText().isBlank() &&
            !txtNumeroVenta.getText().equalsIgnoreCase("TODOS")) {
            nroVenta = Integer.parseInt(txtNumeroVenta.getText());
        }

        // Si busca por NRO VENTA específico, limpiar cliente para no conflicto
        if (nroVenta != null) {
            txtFCliente.setText("TODOS");
        }

        List<VentasDAO.VentaRow> filas =
        ventasDAO.filtrarVentas(desde, hasta, tipoPago, cliente, estado, usuario, vendedor, nroVenta);

        modelVentas.setRowCount(0);

        for (VentasDAO.VentaRow v : filas) {
            modelVentas.addRow(new Object[]{
                v.idVenta,
                v.fecha,
                v.cliente,
                v.tipoPago,
                v.totalGs,
                v.vendedor,
                v.usuario,
                v.estado,
                v.estadoDevolucion
            });
        }
    }//GEN-LAST:event_btnFiltrarActionPerformed

    private void btnLimpiarCamposActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarCamposActionPerformed
        dcDesde.setDate(new java.util.Date());
        dcHasta.setDate(new java.util.Date());
        txtFCliente.setText("TODOS");
        txtNumeroVenta.setText("TODOS");
        cmbFiltrarTipoPago.setSelectedIndex(0);
        cmbEstado.setSelectedItem("FINALIZADA");
        cmbFVendedor.setSelectedIndex(0);
        cmbFUsuario.setSelectedIndex(0);
        modelVentas.setRowCount(0);
    }//GEN-LAST:event_btnLimpiarCamposActionPerformed

    private void cmbVendedorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbVendedorActionPerformed
        String nombreVendedor = cmbVendedor.getSelectedItem().toString();
        if (!nombreVendedor.isBlank()) {
            VendedoresDAO vendedoresDAO = new VendedoresDAO();
            for (Vendedores v : vendedoresDAO.obtenerActivos()) {
                if (v.getNombreCompleto().equals(nombreVendedor)) {
                    txtComision.setText(String.valueOf(v.getComisionPct()));
                    break;
                }
            }
        } else {
            txtComision.setText("");
        }
    }//GEN-LAST:event_cmbVendedorActionPerformed

    private void btnBorrarProductoCargadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBorrarProductoCargadoActionPerformed
        eliminarProductoSeleccionado();
    }//GEN-LAST:event_btnBorrarProductoCargadoActionPerformed

    private void txtDescuentoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescuentoKeyTyped
        char car = evt.getKeyChar();
        if (!GsFormatter.esDigito(car)) evt.consume();
    }//GEN-LAST:event_txtDescuentoKeyTyped

    private void txtDescuentoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescuentoKeyReleased
        txtDescuento.setText(GsFormatter.formatTextoNumerico(txtDescuento.getText()));
    }//GEN-LAST:event_txtDescuentoKeyReleased

    private void txtDescuentoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescuentoKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtPorcentajeDescuento.requestFocus();
        }
    }//GEN-LAST:event_txtDescuentoKeyPressed

    private void txtDescuentoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDescuentoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDescuentoActionPerformed

    private void txtTotalGsKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTotalGsKeyTyped
        char car = evt.getKeyChar();
        if (!GsFormatter.esDigito(car)) evt.consume();
    }//GEN-LAST:event_txtTotalGsKeyTyped

    private void txtTotalGsKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTotalGsKeyReleased
        txtTotalGs.setText(GsFormatter.formatTextoNumerico(txtTotalGs.getText()));
    }//GEN-LAST:event_txtTotalGsKeyReleased

    private void txtTotalGsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTotalGsActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTotalGsActionPerformed

    private void txtPorcentajeDescuentoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPorcentajeDescuentoKeyTyped
        char car = evt.getKeyChar();
        if (!GsFormatter.esDigito(car)) evt.consume();
    }//GEN-LAST:event_txtPorcentajeDescuentoKeyTyped

    private void txtPorcentajeDescuentoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPorcentajeDescuentoKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            btnFacturarVenta.requestFocus();
        }
    }//GEN-LAST:event_txtPorcentajeDescuentoKeyPressed

    private void btnCancelarVentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarVentaActionPerformed
        if (modeloTabla.getRowCount() > 0 || !txtCodigoBarra.getText().isEmpty()) {
            int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de cancelar esta venta?",
                "Confirmar cancelación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

            if (confirmacion == JOptionPane.YES_OPTION) {
                limpiarFormulario();
                txtTotalGs.setText("0");
                txtTotalUsd.setText("0,00");
                txtTotalRs.setText("0,00");
            }
        } else {
            limpiarFormulario();
            txtTotalGs.setText("0");
            txtTotalUsd.setText("0,00");
            txtTotalRs.setText("0,00");
        }
    }//GEN-LAST:event_btnCancelarVentaActionPerformed

    private void btnFacturarVentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFacturarVentaActionPerformed
        // Verificar caja abierta
        CajaDAO cajaDAO = new CajaDAO();
        if (!cajaDAO.hayCajaAbierta()) {
            int resp = JOptionPane.showConfirmDialog(this,
                "No hay una caja abierta.\n¿Desea abrir la caja ahora?",
                "Caja no abierta", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (resp == JOptionPane.YES_OPTION) {
                FrmAbrirCaja frm = new FrmAbrirCaja();
                if (getParent() != null) {
                    ((javax.swing.JLayeredPane) getParent()).add(frm, javax.swing.JLayeredPane.PALETTE_LAYER);
                    frm.setLocation(
                        (getParent().getWidth() - frm.getWidth()) / 2,
                        (getParent().getHeight() - frm.getHeight()) / 2
                    );
                    frm.setVisible(true);
                    try { frm.setSelected(true); } catch (java.beans.PropertyVetoException ex) {}
                }
            }
            return;
        }
        
        // Si está en modo presupuesto, guardar como presupuesto
        if (chkPresupuesto.isSelected()) {
            guardarPresupuesto();
            return;
        }
        
        // Validar que hay productos
        if (modeloTabla.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this,
                "No hay productos para facturar",
                "Tabla vacía",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        int totalGs = Integer.parseInt(txtTotalGs.getText().replace(".", "").trim());

        if (totalGs <= 0) {
            JOptionPane.showMessageDialog(this,
                "El total debe ser mayor a 0",
                "Total inválido",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // Crear venta
            Ventas nuevaVenta = new Ventas();
            nuevaVenta.setFecha(LocalDateTime.now());

            // Total con descuento aplicado
            double totalConDescuento = Double.parseDouble(
                txtTotalGs.getText().replace(".", "").trim()
            );
            nuevaVenta.setTotalGs(totalConDescuento);

            // ID Cliente
            String clienteTexto = txtCliente.getText().trim();
            if (idClienteSeleccionado > 0) {
                nuevaVenta.setIdCliente(idClienteSeleccionado);
            } else {
                nuevaVenta.setIdCliente(null);
            }

            // Total y tipo de pago
            nuevaVenta.setTipoPago(cmbTipoPago.getSelectedItem().toString());

            // Usuario logueado
            Login usuarioActual = SesionUsuario.getUsuarioActual();
            if (usuarioActual != null) {
                nuevaVenta.setIdUsuario(usuarioActual.getId_usuario());
            }

            // Vendedor seleccionado
            String nombreVendedor = cmbVendedor.getSelectedItem().toString();
            if (!nombreVendedor.isBlank()) {
                VendedoresDAO vendedoresDAO = new VendedoresDAO();
                List<Vendedores> vendedores = vendedoresDAO.obtenerActivos();
                for (Vendedores v : vendedores) {
                    if (v.getNombreCompleto().equals(nombreVendedor)) {
                        nuevaVenta.setIdVendedor(v.getIdVendedor());
                        break;
                    }
                }
            }

            // Descuento aplicado
            double descuentoAplicado = 0;
            String descTexto = txtDescuento.getText().replace(".", "").trim();
            if (!descTexto.isEmpty() && !descTexto.equals("0")) {
                descuentoAplicado = Double.parseDouble(descTexto);
            }
            nuevaVenta.setDescuentoGs(descuentoAplicado);

            int diasCredito = 0;

            if (rbCredito.isSelected()) {
                String[] opciones = {"7 días", "15 días", "30 días", "60 días", "90 días", "Personalizado"};
                String seleccion = (String) JOptionPane.showInputDialog(this,
                    "¿Cuántos días de plazo tiene el cliente para pagar?",
                    "Plazo de Crédito",
                    JOptionPane.QUESTION_MESSAGE,
                    null, opciones, opciones[1]);

                if (seleccion == null) return; // canceló

                if (seleccion.equals("Personalizado")) {
                    String input = JOptionPane.showInputDialog(this, "Ingrese los días:");
                    if (input == null || input.trim().isEmpty()) return;
                    diasCredito = Integer.parseInt(input.trim());
                } else {
                    diasCredito = Integer.parseInt(seleccion.replace(" días", ""));
                }

                nuevaVenta.setTipoPago("CREDITO");
                nuevaVenta.setDiasCredito(diasCredito);
                nuevaVenta.setFechaVencimiento(LocalDateTime.now().plusDays(diasCredito));
            }

            // Estado de pago
            if (rbCredito.isSelected()) {
                nuevaVenta.setEstadoPago("PENDIENTE");
            } else {
                nuevaVenta.setEstadoPago("PAGADO");
            }
            
            // Antes de insertar — validar cuenta si es QR o transferencia
            if ("TRANSFERENCIA".equals(nuevaVenta.getTipoPago()) || "QR".equals(nuevaVenta.getTipoPago())) {
                List<CajaDAO.CuentaBancoRow> cuentas = cajaDAO.getCuentasBanco();
                if (cuentas.isEmpty()) {
                    JOptionPane.showMessageDialog(this,
                        "No hay cuentas bancarias registradas.\nRegistre una en el módulo BANCO.",
                        "Sin cuentas", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }

            // Guardar venta
            if (ventasDAO.insertar(nuevaVenta)) {

                // Guardar detalle de productos
                for (int i = 0; i < getModelo().getRowCount(); i++) {
                    int idProducto     = (int)    getModelo().getValueAt(i, 0);
                    int cantidad       = (int)    getModelo().getValueAt(i, 6);
                    double precio      = (double) ((int) getModelo().getValueAt(i, 5));
                    double subtotal    = (double) ((int) getModelo().getValueAt(i, 8));
                    ventasDAO.insertarDetalle(nuevaVenta.getIdVenta(), idProducto, cantidad, precio, subtotal);
                }

                actualizarStockProductos();
                
                // Registrar movimiento en caja o banco
                String tipoPago = nuevaVenta.getTipoPago();
                int idUsuario = SesionUsuario.getUsuarioActual() != null 
                    ? SesionUsuario.getUsuarioActual().getId_usuario() : 0;

                if ("EFECTIVO".equals(tipoPago)) {
                    cajaDAO.registrarMovimiento("INGRESO", "VENTA",
                        "Venta #" + nuevaVenta.getIdVenta(),
                        nuevaVenta.getTotalGs(), nuevaVenta.getIdVenta(), idUsuario);

                } else if ("TRANSFERENCIA".equals(tipoPago) || "QR".equals(tipoPago)) {
                    List<CajaDAO.CuentaBancoRow> cuentas = cajaDAO.getCuentasBanco();
                    if (cuentas.isEmpty()) {
                        JOptionPane.showMessageDialog(this,
                            "No hay cuentas bancarias registradas.\nRegistre una cuenta en el módulo BANCO.",
                            "Sin cuentas", JOptionPane.WARNING_MESSAGE);
                        return; // ← bloquea la venta
                    }
                    String[] opciones = cuentas.stream()
                        .map(c -> c.banco + " - " + c.numeroCuenta)
                        .toArray(String[]::new);
                    int seleccion = JOptionPane.showOptionDialog(this,
                        "¿A qué cuenta ingresa el pago?",
                        "Seleccionar Cuenta Bancaria",
                        JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                        null, opciones, opciones[0]);

                    if (seleccion < 0) return; // ← canceló, bloquea la venta

                    CajaDAO.CuentaBancoRow cuenta = cuentas.get(seleccion);
                    cajaDAO.registrarMovimientoBanco(cuenta.idCuenta, "INGRESO", "VENTA",
                        "Venta #" + nuevaVenta.getIdVenta(),
                        nuevaVenta.getTotalGs(), nuevaVenta.getIdVenta(), idUsuario);
                }

                JOptionPane.showMessageDialog(this,
                    "¡VENTA REGISTRADA EXITOSAMENTE!\n\n" +
                    "ID Venta: " + nuevaVenta.getIdVenta() + "\n" +
                    "Total: Gs " + GsFormatter.format((long) nuevaVenta.getTotalGs()) + "\n" +
                    "Tipo de Pago: " + nuevaVenta.getTipoPago(),
                    "Venta Exitosa",
                    JOptionPane.INFORMATION_MESSAGE);

                int verTicket = JOptionPane.showConfirmDialog(this,
                    "¿Desea ver el ticket?",
                    "Ticket",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);

                if (verTicket == JOptionPane.YES_OPTION) {
                    try {
                        String nombreCliente = txtCliente.getText().trim().isEmpty() ? "OCASIONAL" : txtCliente.getText().trim();
                        String vendedorTicket = cmbVendedor.getSelectedItem() != null ? cmbVendedor.getSelectedItem().toString() : "-";
                        String nombreUsuario = Modelo.SesionUsuario.getUsuarioActual() != null ? Modelo.SesionUsuario.getUsuarioActual().getUsuario() : "-";

                        double cotUsd = 0, cotRs = 0;
                        try (java.sql.Connection con = Modelo.Conexion.getConnection();
                            java.sql.PreparedStatement ps = con.prepareStatement("SELECT cotizacion FROM monedas WHERE nombre=?")) {
                            ps.setString(1, "Dolar");
                            java.sql.ResultSet rs = ps.executeQuery();
                            if (rs.next()) cotUsd = rs.getDouble(1);
                            ps.setString(1, "Real");
                            rs = ps.executeQuery();
                            if (rs.next()) cotRs = rs.getDouble(1);
                        } catch (Exception ignored) {}

                        Object[] cabecera = new Object[]{
                            nuevaVenta.getIdVenta(),           // [0] id
                            nuevaVenta.getFecha(),             // [1] fecha
                            nombreCliente,                     // [2] cliente
                            nuevaVenta.getTipoPago(),          // [3] tipoPago
                            nuevaVenta.getTotalGs(),           // [4] totalGs
                            nombreVendedor,                    // [5] vendedor
                            nombreUsuario,                     // [6] usuario
                            "FINALIZADA",                      // [7] estado
                            nuevaVenta.getDescuentoGs(),       // [8] descuento
                            cotUsd,                            // [9] cotizacion USD
                            cotRs                              // [10] cotizacion Real
                        };

                        List<VentasDAO.DetalleRow> detalle = ventasDAO.obtenerDetalle(nuevaVenta.getIdVenta());
                        java.awt.Frame frame = (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this);
                        DialogTicket ticket = new DialogTicket(frame, nuevaVenta.getIdVenta(), cabecera, detalle);
                        ticket.setVisible(true);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Error al abrir ticket: " + ex.getMessage());
                        ex.printStackTrace();
                    }
                }

                limpiarFormulario();
                actualizarNumeroVenta();
            }

            // Registrar comisión si hay vendedor
            if (nuevaVenta.getIdVendedor() != null) {
                String pctTexto = txtComision.getText().trim();
                double pct = pctTexto.isEmpty() ? 0 : Double.parseDouble(pctTexto);
                if (pct > 0) {
                    ComisionesDAO comisionesDAO = new ComisionesDAO();
                    comisionesDAO.registrar(
                        nuevaVenta.getIdVenta(),
                        nuevaVenta.getIdVendedor(),
                        pct,
                        nuevaVenta.getTotalGs()
                    );
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }//GEN-LAST:event_btnFacturarVentaActionPerformed

    private void tablaProductosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tablaProductosMouseClicked
        if (evt.getClickCount() == 2) {
            filaEditando = tablaProductos.getSelectedRow();
            if (filaEditando == -1) return;

            txtCodigoBarra.setText(getModelo().getValueAt(filaEditando, 1).toString());
            txtNombreProducto.setText(getModelo().getValueAt(filaEditando, 2).toString());
            txtCategoria.setText(getModelo().getValueAt(filaEditando, 3).toString());
            txtMarca.setText(getModelo().getValueAt(filaEditando, 7).toString());

            String precioStr   = getModelo().getValueAt(filaEditando, 5).toString();
            String cantidadStr = getModelo().getValueAt(filaEditando, 6).toString();

            txtPrecio.setText(precioStr);
            txtCantidad.setText(cantidadStr);

            try {
                int precio   = Integer.parseInt(precioStr.replace(".", "").trim());
                int cantidad = Integer.parseInt(cantidadStr.replace(".", "").trim());
                txtTotal.setText(GsFormatter.format(precio * cantidad));
            } catch (NumberFormatException ex) {
                txtTotal.setText("");
            }

            txtCantidad.requestFocus();
            txtCantidad.selectAll();
        }
    }//GEN-LAST:event_tablaProductosMouseClicked

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        txtCodigoBarra.setText("");
        txtNombreProducto.setText("");
        txtCategoria.setText("");
        txtMarca.setText("");
        txtPrecio.setText("");
        txtCantidad.setText("");
        txtTotal.setText("");
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnCargarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnCargarKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            btnCargar.doClick(); // Simula un click en el botón
        }
    }//GEN-LAST:event_btnCargarKeyPressed

    private void btnCargarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCargarActionPerformed
        agregarProductoATabla();
    }//GEN-LAST:event_btnCargarActionPerformed

    private void txtCantidadKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCantidadKeyTyped
        char car = evt.getKeyChar();
        if (!GsFormatter.esDigito(car)) evt.consume();
    }//GEN-LAST:event_txtCantidadKeyTyped

    private void txtCantidadKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCantidadKeyReleased
        calcularTotalLineaActual();
    }//GEN-LAST:event_txtCantidadKeyReleased

    private void txtCantidadKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCantidadKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtCantidad.transferFocus();
        }
    }//GEN-LAST:event_txtCantidadKeyPressed

    private void txtCantidadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCantidadActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCantidadActionPerformed

    private void txtTotalKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTotalKeyTyped
        char car = evt.getKeyChar();
        if (!GsFormatter.esDigito(car)) evt.consume();
    }//GEN-LAST:event_txtTotalKeyTyped

    private void txtTotalKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTotalKeyReleased
        txtTotal.setText(GsFormatter.formatTextoNumerico(txtTotal.getText()));
    }//GEN-LAST:event_txtTotalKeyReleased

    private void txtTotalKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTotalKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtTotal.transferFocus();
        }
    }//GEN-LAST:event_txtTotalKeyPressed

    private void txtTotalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTotalActionPerformed

    }//GEN-LAST:event_txtTotalActionPerformed

    private void txtPrecioKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPrecioKeyTyped
        char car = evt.getKeyChar();
        if (!GsFormatter.esDigito(car)) evt.consume();
    }//GEN-LAST:event_txtPrecioKeyTyped

    private void txtPrecioKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPrecioKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            calcularTotalLineaActual();
            txtCantidad.requestFocus();
        }
    }//GEN-LAST:event_txtPrecioKeyPressed

    private void txtPrecioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPrecioActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtPrecioActionPerformed

    private void txtMarcaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtMarcaKeyReleased
        txtMarca.setText(txtMarca.getText().toUpperCase());
    }//GEN-LAST:event_txtMarcaKeyReleased

    private void txtMarcaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtMarcaKeyPressed
        if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
            String marca = txtMarca.getText().trim();

            if (!marca.isEmpty()) {
                buscarPorMarca(marca);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Ingrese una marca",
                    "Campo vacío",
                    JOptionPane.WARNING_MESSAGE);
            }
        }
    }//GEN-LAST:event_txtMarcaKeyPressed

    private void txtCategoriaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCategoriaKeyReleased
        txtCategoria.setText(txtCategoria.getText().toUpperCase());
    }//GEN-LAST:event_txtCategoriaKeyReleased

    private void txtCategoriaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCategoriaKeyPressed
        if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
            String categoria = txtCategoria.getText().trim();

            if (!categoria.isEmpty()) {
                buscarPorCategoria(categoria);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Ingrese una categoría",
                    "Campo vacío",
                    JOptionPane.WARNING_MESSAGE);
            }
        }
    }//GEN-LAST:event_txtCategoriaKeyPressed

    private void txtCodigoBarraKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCodigoBarraKeyPressed
        if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
            String codigoBarra = txtCodigoBarra.getText().trim();

            if (!codigoBarra.isEmpty()) {
                buscarPorCodigoBarra(codigoBarra);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Ingrese un código de barra",
                    "Campo vacío",
                    JOptionPane.WARNING_MESSAGE);
            }
        }
    }//GEN-LAST:event_txtCodigoBarraKeyPressed

    private void txtNombreProductoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNombreProductoKeyReleased
        txtNombreProducto.setText(txtNombreProducto.getText().toUpperCase());
    }//GEN-LAST:event_txtNombreProductoKeyReleased

    private void txtNombreProductoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNombreProductoKeyPressed
        if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
            String busqueda = txtNombreProducto.getText().trim();

            if (!busqueda.isEmpty()) {
                buscarPorNombreOId(busqueda);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Ingrese un nombre o ID de producto",
                    "Campo vacío",
                    JOptionPane.WARNING_MESSAGE);
            }
        }
    }//GEN-LAST:event_txtNombreProductoKeyPressed

    private void txtClienteKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtClienteKeyReleased
        txtCliente.setText(txtCliente.getText().toUpperCase());
    }//GEN-LAST:event_txtClienteKeyReleased

    private void txtClienteKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtClienteKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            buscarYCargarCliente(TipoBusquedaCliente.NOMBRE_O_ID);
        }
    }//GEN-LAST:event_txtClienteKeyPressed

    private void txtTelefonoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTelefonoKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            buscarYCargarCliente(TipoBusquedaCliente.TELEFONO);
        }
    }//GEN-LAST:event_txtTelefonoKeyPressed

    private void txtRUCKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtRUCKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            buscarYCargarCliente(TipoBusquedaCliente.RUC);
        }
    }//GEN-LAST:event_txtRUCKeyPressed

    private void txtRUCActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtRUCActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtRUCActionPerformed

    private void txtDireccionKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDireccionKeyReleased
        txtDireccion.setText(txtDireccion.getText().toUpperCase());
    }//GEN-LAST:event_txtDireccionKeyReleased

    private void txtDireccionKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDireccionKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            buscarYCargarCliente(TipoBusquedaCliente.DIRECCION);
        }
    }//GEN-LAST:event_txtDireccionKeyPressed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAyer;
    private javax.swing.JButton btnBorrarProductoCargado;
    private javax.swing.JButton btnCancelarVenta;
    private javax.swing.JButton btnCargar;
    private javax.swing.JButton btnEstaSemana;
    private javax.swing.JButton btnExportarExcel;
    private javax.swing.JButton btnExportarPdf;
    private javax.swing.JButton btnFacturarVenta;
    private javax.swing.JButton btnFiltrar;
    private javax.swing.JButton btnHoy;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnLimpiarCampos;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.ButtonGroup buttonGroup2;
    private javax.swing.JCheckBox chkPresupuesto;
    private javax.swing.JComboBox<String> cmbEstado;
    private javax.swing.JComboBox<String> cmbFUsuario;
    private javax.swing.JComboBox<String> cmbFVendedor;
    private javax.swing.JComboBox<String> cmbFiltrarTipoPago;
    private javax.swing.JComboBox<String> cmbTipoPago;
    private javax.swing.JComboBox<String> cmbVendedor;
    private com.toedter.calendar.JDateChooser dcDesde;
    private com.toedter.calendar.JDateChooser dcHasta;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTabbedPane jTabbedPane;
    private javax.swing.JLabel jlabel;
    private javax.swing.JLabel lblIdCliente;
    private javax.swing.JLabel lblNumeroVenta;
    private javax.swing.JLabel lblRolCliente;
    private javax.swing.JRadioButton rbContado;
    private javax.swing.JRadioButton rbCredito;
    private javax.swing.JTable tablaProductos;
    private javax.swing.JTable tblVentas;
    private javax.swing.JTextField txtCantidad;
    private javax.swing.JTextField txtCategoria;
    private javax.swing.JTextField txtCliente;
    private javax.swing.JTextField txtCodigoBarra;
    private javax.swing.JTextField txtComision;
    private javax.swing.JTextField txtDescuento;
    private javax.swing.JTextField txtDireccion;
    private javax.swing.JTextField txtFCliente;
    private javax.swing.JTextField txtMarca;
    private javax.swing.JTextField txtNombreProducto;
    private javax.swing.JTextField txtNumeroVenta;
    private javax.swing.JTextField txtPorcentajeDescuento;
    private javax.swing.JTextField txtPrecio;
    private javax.swing.JTextField txtRUC;
    private javax.swing.JTextField txtTelefono;
    private javax.swing.JTextField txtTotal;
    private javax.swing.JTextField txtTotalGs;
    private javax.swing.JTextField txtTotalRs;
    private javax.swing.JTextField txtTotalUsd;
    // End of variables declaration//GEN-END:variables
}