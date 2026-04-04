package Vista;

import Modelo.Conexion;
import Modelo.Productos;
import Modelo.ProductosDAO;
import Modelo.Proveedores;
import Modelo.ProveedoresDAO;
import Modelo.SesionUsuario;
import Util.GsFormatter;
import Util.ResizeUtil;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FrmCompra extends javax.swing.JInternalFrame {

    private DefaultTableModel modeloTabla;
    private final ProductosDAO productosDAO = new ProductosDAO();
    private final ProveedoresDAO proveedoresDAO = new ProveedoresDAO();
    private int numeroCompra = 0;
    
    public FrmCompra() {
        initComponents();
        setSize(new Dimension(900, 608));
        inicializarTabla();
        cargarProveedores();
        lblNumeroCompra.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        actualizarNumeroCompra();
        aplicarListenerRecursivo(this);
        ResizeUtil.hacerResponsive(this);
        configurarBordesFoco();
    }
    
    private void inicializarTabla() {
        modeloTabla = new DefaultTableModel(
            new Object[][]{},
            new String[]{"ID", "COD_BARRA", "PRODUCTO", "PRECIO_COMPRA", "CANTIDAD", "SUBTOTAL"}
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaProductos.setModel(modeloTabla);
 
        // Ocultar ID y COD_BARRA
        tablaProductos.getColumnModel().getColumn(0).setMinWidth(0);
        tablaProductos.getColumnModel().getColumn(0).setMaxWidth(0);
        tablaProductos.getColumnModel().getColumn(1).setMinWidth(0);
        tablaProductos.getColumnModel().getColumn(1).setMaxWidth(0);
 
        // Renderer para formato miles
        tablaProductos.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                if (value instanceof Integer || value instanceof Double) {
                    value = GsFormatter.format(((Number) value).longValue());
                }
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                return this;
            }
        });
    }
 
    private void cargarProveedores() {
        cmbProveedor.removeAllItems();
        cmbProveedor.addItem("SELECCIONAR PROVEEDOR");
        for (Proveedores p : proveedoresDAO.obtenerTodos()) {
            cmbProveedor.addItem(p.getIdProveedor() + "|" + p.getNombre());
        }
        cmbProveedor.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
            JLabel lbl = new JLabel();
            if (value != null) {
                String s = value.toString();
                int pos = s.indexOf('|');
                lbl.setText(pos >= 0 ? s.substring(pos + 1) : s);
            }
            lbl.setOpaque(true);
            if (isSelected) { lbl.setBackground(list.getSelectionBackground()); lbl.setForeground(list.getSelectionForeground()); }
            else { lbl.setBackground(list.getBackground()); lbl.setForeground(list.getForeground()); }
            return lbl;
        });
 
        cmbTipoPago.setModel(new DefaultComboBoxModel<>(
            new String[]{"EFECTIVO", "TRANSFERENCIA", "QR", "CREDITO", "PAGO EXTERNO"}
        ));
    }
 
    private void actualizarNumeroCompra() {
        lblNumeroCompra.setText(
            String.format("%04d", productosDAO.obtenerSiguienteNumeroCompra())
        );
    }
 
    private void buscarProducto() {
        String codigo = txtCodigoBarra.getText().trim();
        if (codigo.isEmpty()) return;

        Productos pro = productosDAO.buscarPorCodigoBarra(codigo);

        // Si sigue sin encontrarse, ofrecer registrar
        if (pro == null) {
            int resp = JOptionPane.showConfirmDialog(this,
                "Producto no encontrado.\n¿Desea registrarlo ahora?",
                "Producto no encontrado",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

            if (resp == JOptionPane.YES_OPTION) {
                DialogNuevoProductoRapido dlg = new DialogNuevoProductoRapido(
                    (java.awt.Frame) SwingUtilities.getWindowAncestor(this), codigo);
                dlg.setVisible(true);
                pro = dlg.getProductoRegistrado();
            }
        }

        if (pro != null) {
            txtNombreProducto.setText(pro.getNombre());
            txtPrecioCompra.setText(GsFormatter.format(pro.getPrecio_compra()));
            txtCantidad.setText("1");
            txtCantidad.requestFocus();
            txtCantidad.selectAll();
            calcularTotal();
            txtCodigoBarra.putClientProperty("idProducto", pro.getId_producto());
            txtCodigoBarra.putClientProperty("codigoBarra", pro.getCodigo_barra());
        }
    }
 
    private void calcularTotal() {
        try {
            int cantidad = txtCantidad.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtCantidad.getText().trim());
            long precio = txtPrecioCompra.getText().trim().isEmpty() ? 0 : Long.parseLong(txtPrecioCompra.getText().replace(".", "").trim());
            long total = cantidad * precio;
            txtTotalLinea.setText(GsFormatter.format(total));
        } catch (NumberFormatException ex) {
            txtTotalLinea.setText("0");
        }
    }
 
    private void agregarProducto() {
        if (txtNombreProducto.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Busque un producto primero.");
            txtCodigoBarra.requestFocus();
            return;
        }
        if (txtCantidad.getText().trim().isEmpty() || txtCantidad.getText().equals("0")) {
            JOptionPane.showMessageDialog(this, "Ingrese una cantidad válida.");
            txtCantidad.requestFocus();
            return;
        }
        if (txtPrecioCompra.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese el precio de compra.");
            txtPrecioCompra.requestFocus();
            return;
        }
 
        Object idObj = txtCodigoBarra.getClientProperty("idProducto");
        Object codObj = txtCodigoBarra.getClientProperty("codigoBarra");
        int idProducto = idObj != null ? (int) idObj : 0;
        String codBarra = codObj != null ? codObj.toString() : "";
 
        int cantidad = Integer.parseInt(txtCantidad.getText().trim());
        long precio = Long.parseLong(txtPrecioCompra.getText().replace(".", "").trim());
        long subtotal = cantidad * precio;
 
        // Verificar si el producto ya está en la tabla
        for (int i = 0; i < modeloTabla.getRowCount(); i++) {
            if ((int) modeloTabla.getValueAt(i, 0) == idProducto) {
                int cantActual = (int) modeloTabla.getValueAt(i, 4);
                int nuevaCant = cantActual + cantidad;
                long nuevoSubtotal = nuevaCant * precio;
                modeloTabla.setValueAt(nuevaCant, i, 4);
                modeloTabla.setValueAt((double) nuevoSubtotal, i, 5);
                limpiarCamposProducto();
                actualizarTotalGeneral();
                return;
            }
        }
 
        modeloTabla.addRow(new Object[]{
            idProducto, codBarra,
            txtNombreProducto.getText().trim(),
            (double) precio, cantidad, (double) subtotal
        });
 
        limpiarCamposProducto();
        actualizarTotalGeneral();
    }
 
    private void borrarProducto() {
        int fila = tablaProductos.getSelectedRow();
        if (fila < 0) return;
        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Eliminar este producto de la lista?", "Confirmar",
            JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            modeloTabla.removeRow(fila);
            actualizarTotalGeneral();
        }
    }
 
    private void actualizarTotalGeneral() {
        double total = 0;
        for (int i = 0; i < modeloTabla.getRowCount(); i++) {
            total += (double) modeloTabla.getValueAt(i, 5);
        }
        txtTotalGeneral.setText(GsFormatter.format((long) total));
    }
 
    private void limpiarCamposProducto() {
        txtCodigoBarra.setText("");
        txtNombreProducto.setText("");
        txtPrecioCompra.setText("");
        txtCantidad.setText("");
        txtTotalLinea.setText("");
        txtCodigoBarra.putClientProperty("idProducto", null);
        txtCodigoBarra.putClientProperty("codigoBarra", null);
        txtCodigoBarra.requestFocus();
    }
 
    private void confirmarCompra() {
        if (modeloTabla.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay productos en la lista.");
            return;
        }
        if (cmbProveedor.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un proveedor.");
            return;
        }

        String tipoPago = cmbTipoPago.getSelectedItem().toString();
        double totalGs = Double.parseDouble(txtTotalGeneral.getText().replace(".", "").trim());

        Modelo.CajaDAO cajaDAO = new Modelo.CajaDAO();

        // Validar caja si es efectivo
        if ("EFECTIVO".equals(tipoPago) && !cajaDAO.hayCajaAbierta()) {
            JOptionPane.showMessageDialog(this,
                "No hay una caja abierta.\nDebe abrir la caja antes de registrar una compra en efectivo.",
                "Caja cerrada", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validar cuenta si es transferencia o QR
        Modelo.CajaDAO.CuentaBancoRow cuentaSeleccionada = null;
        if ("TRANSFERENCIA".equals(tipoPago) || "QR".equals(tipoPago)) {
            List<Modelo.CajaDAO.CuentaBancoRow> cuentas = cajaDAO.getCuentasBanco();
            if (cuentas.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "No hay cuentas bancarias registradas.\nRegistre una en el módulo BANCO.",
                    "Sin cuentas", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String[] opciones = cuentas.stream()
                .map(c -> c.banco + " - " + c.numeroCuenta)
                .toArray(String[]::new);
            int sel = JOptionPane.showOptionDialog(this,
                "¿De qué cuenta sale el pago?",
                "Seleccionar Cuenta",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, opciones, opciones[0]);
            if (sel < 0) return;
            cuentaSeleccionada = cuentas.get(sel);
        }

        String itemProveedor = cmbProveedor.getSelectedItem().toString();
        int idProveedor = Integer.parseInt(itemProveedor.split("\\|")[0]);

        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Confirmar compra?\n\nTotal: " + GsFormatter.format((long) totalGs) + " Gs\nTipo de pago: " + tipoPago,
            "Confirmar Compra", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection con = Conexion.getConnection()) {
            con.setAutoCommit(false);
            try {
                String estadoPago = "CREDITO".equals(tipoPago) ? "PENDIENTE" : "PAGADO";
                double saldoPendiente = "CREDITO".equals(tipoPago) ? totalGs : 0;

                String sqlCompra = """
                    INSERT INTO compras (fecha, id_proveedor, total_gs, tipo_pago, estado, 
                                         estado_pago, saldo_pendiente, id_usuario)
                    VALUES (?, ?, ?, ?, 'FINALIZADA', ?, ?, ?)
                """;
                
                int idCompra = 0;
                try (PreparedStatement ps = con.prepareStatement(sqlCompra, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setTimestamp(1, java.sql.Timestamp.valueOf(LocalDateTime.now()));
                    ps.setInt(2, idProveedor);
                    ps.setDouble(3, totalGs);
                    ps.setString(4, tipoPago);
                    ps.setString(5, estadoPago);
                    ps.setDouble(6, saldoPendiente);
                    Integer idUsuario = SesionUsuario.getUsuarioActual() != null
                        ? SesionUsuario.getUsuarioActual().getId_usuario() : null;
                    if (idUsuario != null) ps.setInt(7, idUsuario);
                    else ps.setNull(7, java.sql.Types.INTEGER);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) idCompra = rs.getInt(1);
                    }
                }

                // Insertar detalle y actualizar stock
                String sqlDetalle = """
                    INSERT INTO detalle_compras (id_compra, id_producto, cantidad, precio_unitario, subtotal)
                    VALUES (?, ?, ?, ?, ?)
                """;
                String sqlStock = "UPDATE productos SET stock = stock + ?, precio_compra = ? WHERE id_producto = ?";

                for (int i = 0; i < modeloTabla.getRowCount(); i++) {
                    int idProducto      = (int)    modeloTabla.getValueAt(i, 0);
                    double precioUnit   = (double) modeloTabla.getValueAt(i, 3);
                    int cantidad        = (int)    modeloTabla.getValueAt(i, 4);
                    double subtotal     = (double) modeloTabla.getValueAt(i, 5);

                    try (PreparedStatement ps = con.prepareStatement(sqlDetalle)) {
                        ps.setInt(1, idCompra); ps.setInt(2, idProducto);
                        ps.setInt(3, cantidad); ps.setDouble(4, precioUnit);
                        ps.setDouble(5, subtotal); ps.executeUpdate();
                    }
                    try (PreparedStatement ps = con.prepareStatement(sqlStock)) {
                        ps.setInt(1, cantidad); ps.setDouble(2, precioUnit);
                        ps.setInt(3, idProducto); ps.executeUpdate();
                    }
                }

                con.commit();

                // Registrar movimiento en caja o banco DESPUÉS del commit
                int idUsuario = SesionUsuario.getUsuarioActual() != null
                    ? SesionUsuario.getUsuarioActual().getId_usuario() : 0;
                String desc = "Compra #" + idCompra;

                if ("EFECTIVO".equals(tipoPago)) {
                    cajaDAO.registrarMovimiento("EGRESO", "COMPRA", desc,
                        totalGs, idCompra, idUsuario);

                } else if (("TRANSFERENCIA".equals(tipoPago) || "QR".equals(tipoPago))
                            && cuentaSeleccionada != null) {
                    cajaDAO.registrarMovimientoBanco(cuentaSeleccionada.idCuenta,
                        "EGRESO", "COMPRA", desc, totalGs, idCompra, idUsuario);
                }
                // CREDITO y PAGO EXTERNO no descuentan nada

                JOptionPane.showMessageDialog(this,
                    "¡COMPRA REGISTRADA EXITOSAMENTE!\n\nID Compra: " + idCompra +
                    "\nTotal: " + GsFormatter.format((long) totalGs) + " Gs",
                    "Compra Exitosa", JOptionPane.INFORMATION_MESSAGE);

                int exportar = JOptionPane.showConfirmDialog(this,
                    "¿Desea exportar el detalle de la compra?",
                    "Exportar", JOptionPane.YES_NO_OPTION);
                if (exportar == JOptionPane.YES_OPTION) exportarDetalle();

                limpiarTodo();
                actualizarNumeroCompra();

            } catch (Exception e) {
                con.rollback();
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error de conexión: " + e.getMessage());
        }
    }
 
    private void exportarDetalle() {
        if (modeloTabla.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay productos para exportar.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("Compra_" + numeroCompra + ".pdf"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".pdf")) ruta += ".pdf";
            try {
                // Construir texto del detalle
                StringBuilder sb = new StringBuilder();
                sb.append("========================================\n");
                sb.append("         DETALLE DE COMPRA              \n");
                sb.append("========================================\n");
                sb.append("Compra N°  : ").append(String.format("%04d", numeroCompra)).append("\n");
                sb.append("Fecha      : ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("\n");
                if (cmbProveedor.getSelectedIndex() > 0) {
                    String prov = cmbProveedor.getSelectedItem().toString();
                    sb.append("Proveedor  : ").append(prov.substring(prov.indexOf('|') + 1)).append("\n");
                }
                sb.append("Tipo Pago  : ").append(cmbTipoPago.getSelectedItem()).append("\n");
                sb.append("----------------------------------------\n");
                sb.append(String.format("%-20s %8s %6s %10s%n", "PRODUCTO", "P.UNIT", "CANT", "SUBTOTAL"));
                sb.append("----------------------------------------\n");
 
                for (int i = 0; i < modeloTabla.getRowCount(); i++) {
                    String nombre = modeloTabla.getValueAt(i, 2).toString();
                    if (nombre.length() > 20) nombre = nombre.substring(0, 20);
                    double precio = (double) modeloTabla.getValueAt(i, 3);
                    int cant = (int) modeloTabla.getValueAt(i, 4);
                    double sub = (double) modeloTabla.getValueAt(i, 5);
                    sb.append(String.format("%-20s %8s %6d %10s%n",
                        nombre,
                        GsFormatter.format((long) precio),
                        cant,
                        GsFormatter.format((long) sub)));
                }
 
                sb.append("========================================\n");
                sb.append("TOTAL: ").append(txtTotalGeneral.getText()).append(" Gs\n");
                sb.append("========================================\n");
 
                Util.ExportadorPDF.exportarTexto(sb.toString(), ruta, "Compra #" + numeroCompra);
                JOptionPane.showMessageDialog(this, "PDF exportado correctamente.");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error al exportar: " + e.getMessage());
            }
        }
    }
 
    private void cancelar() {
        if (modeloTabla.getRowCount() > 0) {
            int confirm = JOptionPane.showConfirmDialog(this,
                "¿Cancelar la compra? Se perderán los productos cargados.",
                "Cancelar", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;
        }
        limpiarTodo();
    }
 
    private void limpiarTodo() {
        modeloTabla.setRowCount(0);
        limpiarCamposProducto();
        txtTotalGeneral.setText("0");
        cmbProveedor.setSelectedIndex(0);
        cmbTipoPago.setSelectedIndex(0);
    }
 
    private void configurarBordesFoco() {
        JTextField[] campos = {txtCodigoBarra, txtNombreProducto, txtPrecioCompra, txtCantidad};
        Color celeste = new Color(0, 191, 255);
        for (JTextField campo : campos) {
            String titulo = campo.getBorder() instanceof javax.swing.border.TitledBorder
                ? ((javax.swing.border.TitledBorder) campo.getBorder()).getTitle() : "";
            campo.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusGained(java.awt.event.FocusEvent e) {
                    campo.setBorder(javax.swing.BorderFactory.createTitledBorder(
                        javax.swing.BorderFactory.createLineBorder(celeste, 1), titulo));
                }
                @Override
                public void focusLost(java.awt.event.FocusEvent e) {
                    campo.setBorder(javax.swing.BorderFactory.createTitledBorder(titulo));
                }
            });
        }
    }
 
    private void aplicarListenerRecursivo(java.awt.Component c) {
        c.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                try { setSelected(true); toFront(); } catch (java.beans.PropertyVetoException ex) {}
            }
        });
        if (c instanceof java.awt.Container)
            for (java.awt.Component h : ((java.awt.Container) c).getComponents())
                aplicarListenerRecursivo(h);
    }
 
    @Override
    public void setMaximum(boolean maximum) throws java.beans.PropertyVetoException {
        super.setMaximum(maximum);
        javax.swing.SwingUtilities.invokeLater(() ->
            Util.TableMaximizeUtil.ajustar(jPanel2, jScrollPane1, tablaProductos));
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        txtNombreProducto = new javax.swing.JTextField();
        txtCodigoBarra = new javax.swing.JTextField();
        txtCantidad = new javax.swing.JTextField();
        txtPrecioCompra = new javax.swing.JTextField();
        txtTotalLinea = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        cmbProveedor = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        cmbTipoPago = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        lblNumeroCompra = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tablaProductos = new javax.swing.JTable();
        jPanel3 = new javax.swing.JPanel();
        btnAgregar = new javax.swing.JButton();
        btnBorrar = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        btnCancelar = new javax.swing.JButton();
        btnConfirmar = new javax.swing.JButton();
        txtTotalGeneral = new javax.swing.JTextField();

        setClosable(true);
        setMaximizable(true);
        setTitle("COMPRA");
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel1.setPreferredSize(new java.awt.Dimension(870, 100));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtNombreProducto.setBorder(javax.swing.BorderFactory.createTitledBorder("NOMBRE DEL PRODUCTO:"));
        txtNombreProducto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtNombreProductoKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtNombreProductoKeyReleased(evt);
            }
        });
        jPanel1.add(txtNombreProducto, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 10, 210, -1));

        txtCodigoBarra.setBorder(javax.swing.BorderFactory.createTitledBorder("CODIGO DE BARRA:"));
        txtCodigoBarra.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtCodigoBarraKeyPressed(evt);
            }
        });
        jPanel1.add(txtCodigoBarra, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 210, -1));

        txtCantidad.setBorder(javax.swing.BorderFactory.createTitledBorder("CANTIDAD:"));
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
        jPanel1.add(txtCantidad, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 10, 100, -1));

        txtPrecioCompra.setBorder(javax.swing.BorderFactory.createTitledBorder("PRECIO COMPRA:"));
        txtPrecioCompra.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtPrecioCompraKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtPrecioCompraKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtPrecioCompraKeyTyped(evt);
            }
        });
        jPanel1.add(txtPrecioCompra, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 10, 160, -1));

        txtTotalLinea.setEditable(false);
        txtTotalLinea.setBorder(javax.swing.BorderFactory.createTitledBorder("TOTAL:"));
        jPanel1.add(txtTotalLinea, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 10, 130, -1));

        jLabel1.setFont(new java.awt.Font("Inter", 1, 15)); // NOI18N
        jLabel1.setText("PROVEEDOR:");
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 70, -1, 20));

        cmbProveedor.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel1.add(cmbProveedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 70, 130, 20));

        jLabel2.setFont(new java.awt.Font("Inter", 1, 15)); // NOI18N
        jLabel2.setText("TIPO PAGO:");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 70, -1, 20));

        cmbTipoPago.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel1.add(cmbTipoPago, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 70, 130, 20));

        jLabel3.setFont(new java.awt.Font("Inter", 1, 15)); // NOI18N
        jLabel3.setText("N°:");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 70, -1, -1));

        lblNumeroCompra.setBackground(new java.awt.Color(51, 51, 255));
        lblNumeroCompra.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        lblNumeroCompra.setForeground(new java.awt.Color(255, 255, 255));
        lblNumeroCompra.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 2));
        lblNumeroCompra.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        lblNumeroCompra.setOpaque(true);
        jPanel1.add(lblNumeroCompra, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 70, 100, 20));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 870, 100));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tablaProductos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "PRODUCTO", "PRECIO_COMPRA", "CANTIDAD", "SUBTOTAL"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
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

        jPanel2.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 870, 370));

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 120, 870, 370));

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnAgregar.setBackground(new java.awt.Color(153, 255, 204));
        btnAgregar.setText("+ AGREGAR");
        btnAgregar.addActionListener(this::btnAgregarActionPerformed);
        jPanel3.add(btnAgregar, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, 40));

        btnBorrar.setBackground(new java.awt.Color(255, 102, 102));
        btnBorrar.setText("- BORRAR");
        btnBorrar.addActionListener(this::btnBorrarActionPerformed);
        jPanel3.add(btnBorrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 10, -1, 40));

        jLabel4.setFont(new java.awt.Font("Inter", 1, 15)); // NOI18N
        jLabel4.setText("TOTAL GS:");
        jPanel3.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 20, -1, -1));

        btnCancelar.setBackground(new java.awt.Color(255, 102, 102));
        btnCancelar.setText("CANCELAR");
        btnCancelar.addActionListener(this::btnCancelarActionPerformed);
        jPanel3.add(btnCancelar, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 10, -1, 40));

        btnConfirmar.setText("CONFIRMAR COMPRA");
        btnConfirmar.addActionListener(this::btnConfirmarActionPerformed);
        jPanel3.add(btnConfirmar, new org.netbeans.lib.awtextra.AbsoluteConstraints(670, 10, -1, 40));

        txtTotalGeneral.setEditable(false);
        jPanel3.add(txtTotalGeneral, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 20, 110, 20));

        getContentPane().add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 500, 870, 60));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnConfirmarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConfirmarActionPerformed
        confirmarCompra();
    }//GEN-LAST:event_btnConfirmarActionPerformed

    private void txtCodigoBarraKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCodigoBarraKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) buscarProducto();
    }//GEN-LAST:event_txtCodigoBarraKeyPressed

    private void txtNombreProductoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNombreProductoKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            String texto = txtNombreProducto.getText().trim();
            if (texto.isEmpty()) return;

            Productos pro = null;

            // Buscar por ID si es número
            if (texto.matches("\\d+")) {
                pro = productosDAO.buscarPorId(Integer.parseInt(texto));
            }

            // Si no encontró, buscar por nombre
            if (pro == null) {
                List<Productos> lista = productosDAO.buscarProductosPorNombre(texto);
                if (lista.size() == 1) {
                    pro = lista.get(0);
                } else if (lista.size() > 1) {
                    DialogSeleccionarProducto dlg = new DialogSeleccionarProducto(
                        (java.awt.Frame) SwingUtilities.getWindowAncestor(this), true);
                    dlg.cargarProductos(lista);
                    dlg.setVisible(true);
                    if (dlg.getProductoSeleccionado() != null) pro = dlg.getProductoSeleccionado();
                } else {
                    JOptionPane.showMessageDialog(this, "Producto no encontrado.");
                    return;
                }
            }

            if (pro != null) {
                txtNombreProducto.setText(pro.getNombre());
                txtCodigoBarra.setText(pro.getCodigo_barra() != null ? pro.getCodigo_barra() : "");
                txtPrecioCompra.setText(GsFormatter.format(pro.getPrecio_compra()));
                txtCantidad.setText("1");
                txtCantidad.requestFocus();
                txtCantidad.selectAll();
                calcularTotal();
                txtCodigoBarra.putClientProperty("idProducto", pro.getId_producto());
                txtCodigoBarra.putClientProperty("codigoBarra", pro.getCodigo_barra());
            }
        }
    }//GEN-LAST:event_txtNombreProductoKeyPressed

    private void txtPrecioCompraKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPrecioCompraKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtPrecioCompra.transferFocus();
        }
    }//GEN-LAST:event_txtPrecioCompraKeyPressed

    private void txtCantidadKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCantidadKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            cmbProveedor.requestFocus();
        }
    }//GEN-LAST:event_txtCantidadKeyPressed

    private void txtPrecioCompraKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPrecioCompraKeyReleased
        txtPrecioCompra.setText(GsFormatter.formatTextoNumerico(txtPrecioCompra.getText()));
        calcularTotal();
    }//GEN-LAST:event_txtPrecioCompraKeyReleased

    private void txtCantidadKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCantidadKeyReleased
        calcularTotal();
    }//GEN-LAST:event_txtCantidadKeyReleased

    private void txtNombreProductoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNombreProductoKeyReleased
       txtNombreProducto.setText(txtNombreProducto.getText().toUpperCase());
    }//GEN-LAST:event_txtNombreProductoKeyReleased

    private void txtPrecioCompraKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPrecioCompraKeyTyped
        char car = evt.getKeyChar();
        if((car < '0' || car > '9')) {
            evt.consume(); // Ignora la tecla si no es un número
        }
        if (!GsFormatter.esDigito(evt.getKeyChar())) evt.consume();
    }//GEN-LAST:event_txtPrecioCompraKeyTyped

    private void txtCantidadKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCantidadKeyTyped
        char car = evt.getKeyChar();
        if((car < '0' || car > '9')) {
            evt.consume(); // Ignora la tecla si no es un número
        }
        if (!Character.isDigit(evt.getKeyChar()) && evt.getKeyChar() != KeyEvent.VK_BACK_SPACE) evt.consume();
    }//GEN-LAST:event_txtCantidadKeyTyped

    private void btnAgregarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarActionPerformed
        agregarProducto();
    }//GEN-LAST:event_btnAgregarActionPerformed

    private void btnBorrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBorrarActionPerformed
        borrarProducto();
    }//GEN-LAST:event_btnBorrarActionPerformed

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        cancelar();
    }//GEN-LAST:event_btnCancelarActionPerformed

    private void tablaProductosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tablaProductosMouseClicked
        if (evt.getClickCount() == 2) borrarProducto(); // Doble clic para borrar fila
    }//GEN-LAST:event_tablaProductosMouseClicked

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAgregar;
    private javax.swing.JButton btnBorrar;
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnConfirmar;
    private javax.swing.JComboBox<String> cmbProveedor;
    private javax.swing.JComboBox<String> cmbTipoPago;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblNumeroCompra;
    private javax.swing.JTable tablaProductos;
    private javax.swing.JTextField txtCantidad;
    private javax.swing.JTextField txtCodigoBarra;
    private javax.swing.JTextField txtNombreProducto;
    private javax.swing.JTextField txtPrecioCompra;
    private javax.swing.JTextField txtTotalGeneral;
    private javax.swing.JTextField txtTotalLinea;
    // End of variables declaration//GEN-END:variables
}