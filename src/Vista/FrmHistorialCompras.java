package Vista;
 
import Modelo.CajaDAO;
import Modelo.ComprasDAO;
import Modelo.ComprasDAO.CompraRow;
import Modelo.ComprasDAO.DetalleCompraRow;
import Modelo.SesionUsuario;
import Util.AtajosUtil;
import Util.ExportadorExcel;
import Util.ExportadorPDF;
import Util.GsFormatter;
import Util.ResizeUtil;
import Util.TableStyleUtil;
import java.awt.Color;  
import java.awt.Component;
import java.awt.Desktop;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
 
public class FrmHistorialCompras extends javax.swing.JInternalFrame {
 
    private final ComprasDAO dao = new ComprasDAO();
    private DefaultTableModel modelo;
 
    public FrmHistorialCompras() {
        initComponents();
        AtajosUtil.registrarEsc(this);
        TableStyleUtil.estiloGris(tblCompras);
        setSize(1000, 620);
        inicializarTabla();
        aplicarListenerRecursivo(this);
        ResizeUtil.hacerResponsive(this);
        txtNroCompra.addActionListener(e -> filtrar());
 
        // Fecha de hoy por defecto
        dcDesde.setDate(new java.util.Date());
        dcHasta.setDate(new java.util.Date());
        
        ((javax.swing.JTextField) dcDesde.getDateEditor().getUiComponent()).setEditable(false);
        ((javax.swing.JTextField) dcHasta.getDateEditor().getUiComponent()).setEditable(false);
        
        Modelo.ProveedoresDAO provDAO = new Modelo.ProveedoresDAO();
        java.util.List<String> proveedores = new java.util.ArrayList<>();
        proveedores.add("TODOS");
        for (Modelo.Proveedores p : provDAO.obtenerTodos()) {
            proveedores.add(p.getNombre());
        }
        cmbProveedor.setModel(new javax.swing.DefaultComboBoxModel<>(
            proveedores.toArray(new String[0])
        ));
    }
 
    private void inicializarTabla() {
        modelo = new DefaultTableModel(
            new Object[][]{},
            new String[]{"NRO_COMPRA", "FECHA", "PROVEEDOR", "TOTAL GS", "TIPO PAGO", "USUARIO", "ESTADO"}
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblCompras.setModel(modelo);
 
        tblCompras.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column
            ) {

                if (value instanceof LocalDateTime fecha) {
                    value = fecha.format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
                    );
                }

                if (value instanceof Long monto) {
                    value = GsFormatter.format(monto) + " Gs";
                }

                super.getTableCellRendererComponent(
                    table,
                    value,
                    isSelected,
                    hasFocus,
                    row,
                    column
                );

                int modelRow = table.convertRowIndexToModel(row);

                String estado = table.getModel()
                    .getValueAt(modelRow, 6)
                    .toString();

                if ("CANCELADA".equalsIgnoreCase(estado)) {
                    setBackground(
                        isSelected ? new Color(180, 0, 0) : new Color(255, 180, 180)
                    );
                    setForeground(Color.BLACK);
                } else {
                    setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE
                    );
                    setForeground(isSelected ? table.getSelectionForeground() : Color.BLACK
                    );
                }
                return this;
            }
        });
        tblCompras.setAutoCreateRowSorter(true);
    }
 
    private void filtrar() {
        LocalDate desde = obtenerFecha(dcDesde);
        LocalDate hasta = obtenerFecha(dcHasta);

        String proveedor = cmbProveedor.getSelectedItem().toString();
        String tipoPago = cmbTipoPago.getSelectedItem().toString();
        String estado = cmbEstado.getSelectedItem().toString();

        Integer nroCompra = null;

        String texto = txtNroCompra.getText().trim();

        if (!texto.isBlank() && !texto.equalsIgnoreCase("TODOS")) {
            try {
                nroCompra = Integer.valueOf(texto);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                    "Número de compra inválido.");
                return;
            }
        }

        modelo.setRowCount(0);

        List<CompraRow> compras = dao.filtrarCompras(
            desde,
            hasta,
            proveedor,
            tipoPago,
            nroCompra,
            estado
        );

        for (CompraRow c : compras) {
            modelo.addRow(new Object[]{
                c.idCompra,
                c.fecha,
                c.proveedor,
                c.totalGs,
                c.tipoPago,
                c.usuario,
                c.estado
            });
        }
    }
    
    private LocalDate obtenerFecha(com.toedter.calendar.JDateChooser chooser) {
        if (chooser.getDate() == null) {
            return null;
        }
        return chooser.getDate()
            .toInstant()
            .atZone(java.time.ZoneId.systemDefault())
            .toLocalDate();
    }
 
    private void mostrarPdf(int idCompra) {
        CompraRow compra = dao.obtenerPorId(idCompra);
        if (compra == null) {
            JOptionPane.showMessageDialog(this, "No se encontró la compra.");
            return;
        }

        List<DetalleCompraRow> detalle = dao.obtenerDetalle(idCompra);

        if (detalle.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Esta compra no tiene detalle registrado.");
            return;
        }

        try {
            String ruta = System.getProperty("java.io.tmpdir")
                    + File.separator
                    + "Compra_" + idCompra + ".pdf";

            List<String[]> productos = new java.util.ArrayList<>();

            for (DetalleCompraRow d : detalle) {
                productos.add(new String[]{
                    d.producto,
                    String.valueOf(d.cantidad),
                    GsFormatter.format(d.precioUnitario),
                    GsFormatter.format(d.getSubtotal())
                });
            }

            ExportadorPDF.exportarDetalleCompra(
                    idCompra,
                    compra.fecha != null
                            ? compra.fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                            : "-",
                    compra.proveedor,
                    compra.tipoPago,
                    compra.usuario,
                    compra.estado,
                    GsFormatter.format(compra.totalGs),
                    productos,
                    ruta
            );

            File pdfFile = new File(ruta);

            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(pdfFile);
            } else {
                JOptionPane.showMessageDialog(this,
                        "PDF generado en:\n" + ruta);
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error al generar PDF:\n" + e.getMessage()
            );
        }
    }
 
    private void cancelarCompra() {
        int fila = tblCompras.getSelectedRow();

        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una compra.");
            return;
        }

        int modelRow = tblCompras.convertRowIndexToModel(fila);
        int idCompra = (int) modelo.getValueAt(modelRow, 0);
        String estadoActual = modelo.getValueAt(modelRow, 6).toString();

        if ("CANCELADA".equalsIgnoreCase(estadoActual)) {
            JOptionPane.showMessageDialog(this, "Esta compra ya está cancelada.");
            return;
        }

        ComprasDAO.CompraRow compra = dao.obtenerPorId(idCompra);
        if (compra == null) {
            JOptionPane.showMessageDialog(this, "No se pudo obtener la compra.");
            return;
        }

        double totalPagado = dao.obtenerTotalPagadoCompra(idCompra);

        String mensaje = """
            ¿Cancelar la compra #%d?
            Se revertirá el stock de los productos.
            """.formatted(idCompra);

        if (totalPagado > 0) {
            mensaje += """
                Ya existen pagos registrados:
                Total pagado: %s Gs
                """.formatted(Util.GsFormatter.format((long) totalPagado));
        }

        int confirm = JOptionPane.showConfirmDialog(this, mensaje, "Confirmar Cancelación", 
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) return;

        // SIEMPRE PREGUNTAR A DÓNDE DEVOLVER (aunque sea CRÉDITO)
        String metodoDevolucion = "CAJA";  // Default
        Integer idCuentaBanco = null;

        // Preguntar dónde devolver el dinero
        String[] opciones = {"CAJA", "BANCO"};
        int opcion = JOptionPane.showOptionDialog(this,
            "¿A dónde devuelve el dinero de la compra?",
            "Método de devolución",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            opciones,
            opciones[0]);

        if (opcion < 0) return;  // Canceló

        metodoDevolucion = opciones[opcion];

        // SI ELIGE CAJA
        if ("CAJA".equals(metodoDevolucion)) {
            CajaDAO cajaDAO = new CajaDAO();
            if (!cajaDAO.hayCajaAbierta()) {
                JOptionPane.showMessageDialog(this, 
                    "Debe haber una caja abierta para devolver el dinero.", 
                    "Caja Cerrada", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        // SI ELIGE BANCO
        else if ("BANCO".equals(metodoDevolucion)) {
            Modelo.CuentaBancoDAO bancoDAO = new Modelo.CuentaBancoDAO();
            java.util.List<Modelo.CuentaBanco> cuentas = bancoDAO.obtenerCuentasActivas();

            if (cuentas.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "No hay cuentas bancarias registradas.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            JComboBox<Modelo.CuentaBanco> combo = new JComboBox<>();
            for (Modelo.CuentaBanco c : cuentas) {
                combo.addItem(c);
            }

            int op = JOptionPane.showConfirmDialog(
                this,
                combo,
                "Seleccione la cuenta donde ingresará el dinero",
                JOptionPane.OK_CANCEL_OPTION);

            if (op != JOptionPane.OK_OPTION) {
                return;
            }

            Modelo.CuentaBanco cuentaSeleccionada = (Modelo.CuentaBanco) combo.getSelectedItem();

            if (cuentaSeleccionada == null) {
                JOptionPane.showMessageDialog(this, 
                    "Debe seleccionar una cuenta.", 
                    "Cuenta requerida", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            idCuentaBanco = cuentaSeleccionada.getIdCuenta();
        }

        // CANCELAR COMPRA
        int idUsuario = SesionUsuario.getUsuarioActual().getId_usuario();
        String resultado = dao.cancelarCompra(idCompra, metodoDevolucion, idCuentaBanco, idUsuario);

        // RESPUESTA
        if ("OK".equals(resultado)) {
            JOptionPane.showMessageDialog(this,
                "Compra cancelada correctamente.\n" +
                "Stock revertido y dinero devuelto a " + metodoDevolucion,
                "Éxito",
                JOptionPane.INFORMATION_MESSAGE);
            filtrar();
        } else if (resultado.startsWith("NO_CANCELABLE:")) {
            String producto = resultado.substring("NO_CANCELABLE:".length());
            JOptionPane.showMessageDialog(this,
                "No se puede cancelar.\n\n" +
                "El producto \"" + producto + "\"\n" +
                "ya tiene ventas posteriores.",
                "Cancelación No Permitida",
                JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, resultado, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
 
    private void exportarPdf() {
        if (modelo.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay datos para exportar.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("Compras.pdf"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".pdf")) ruta += ".pdf";
            try {
                ExportadorPDF.exportar(tblCompras, ruta, "HISTORIAL DE COMPRAS");
                JOptionPane.showMessageDialog(this, "PDF exportado correctamente.");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }
 
    private void exportarExcel() {
        if (modelo.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay datos para exportar.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("Compras.xlsx"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".xlsx")) ruta += ".xlsx";
            try {
                ExportadorExcel.exportar(tblCompras, ruta);
                JOptionPane.showMessageDialog(this, "Excel exportado correctamente.");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }
 
    private void filtrarHoy() {
        dcDesde.setDate(new java.util.Date());
        dcHasta.setDate(new java.util.Date());
        cmbEstado.setSelectedIndex(0);
        filtrar();
    }
 
    private void filtrarAyer() {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.add(java.util.Calendar.DAY_OF_MONTH, -1);
        dcDesde.setDate(cal.getTime());
        dcHasta.setDate(cal.getTime());
        cmbEstado.setSelectedIndex(0);
        filtrar();
    }
 
    private void filtrarSemana() {
        java.util.Calendar inicio = java.util.Calendar.getInstance();
        inicio.set(java.util.Calendar.DAY_OF_WEEK, inicio.getFirstDayOfWeek());
        dcDesde.setDate(inicio.getTime());
        dcHasta.setDate(new java.util.Date());
        cmbEstado.setSelectedIndex(0);
        filtrar();
    }
 
    private void limpiar() {
        java.util.Date hoy = new java.util.Date();
        dcDesde.setDate(hoy);
        dcHasta.setDate(hoy);
        cmbProveedor.setSelectedIndex(0);
        cmbTipoPago.setSelectedIndex(0);
        cmbEstado.setSelectedIndex(0);
        txtNroCompra.setText("TODOS");
        modelo.setRowCount(0);
    }
 
    private void aplicarListenerRecursivo(java.awt.Component c) {
        c.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                try { setSelected(true); toFront(); } catch (java.beans.PropertyVetoException ex) {}
            }
        });
        if (c instanceof java.awt.Container container)
            for (java.awt.Component h : container.getComponents())
                aplicarListenerRecursivo(h);
    }
 
    @Override
    public void setMaximum(boolean maximum) throws java.beans.PropertyVetoException {
        super.setMaximum(maximum);
        javax.swing.SwingUtilities.invokeLater(() ->
            Util.TableMaximizeUtil.ajustar(pnlTabla, jScrollPane1, tblCompras));
    }

    
    /* This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
    */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        PanelBase = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        btnHoy = new javax.swing.JButton();
        btnAyer = new javax.swing.JButton();
        btnEstaSemana = new javax.swing.JButton();
        btnFiltrar = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        dcDesde = new com.toedter.calendar.JDateChooser();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        dcHasta = new com.toedter.calendar.JDateChooser();
        cmbEstado = new javax.swing.JComboBox<>();
        jLabel9 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txtNroCompra = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        cmbTipoPago = new javax.swing.JComboBox<>();
        cmbProveedor = new javax.swing.JComboBox<>();
        pnlTabla = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblCompras = new javax.swing.JTable();
        jPanel3 = new javax.swing.JPanel();
        btnCancelarCompra = new javax.swing.JButton();
        btnExportarExcel = new javax.swing.JButton();
        btnExportarPdf = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();

        setClosable(true);
        setMaximizable(true);
        setTitle("HISTORIAL DE COMPRAS");

        PanelBase.setBackground(new java.awt.Color(102, 255, 255));
        PanelBase.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnHoy.setText("HOY");
        btnHoy.addActionListener(this::btnHoyActionPerformed);
        jPanel1.add(btnHoy, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 85, 30));

        btnAyer.setText("AYER");
        btnAyer.addActionListener(this::btnAyerActionPerformed);
        jPanel1.add(btnAyer, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 10, 85, 30));

        btnEstaSemana.setText("ESTA SEMANA");
        btnEstaSemana.addActionListener(this::btnEstaSemanaActionPerformed);
        jPanel1.add(btnEstaSemana, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, 185, 30));

        btnFiltrar.setText("FILTRAR");
        btnFiltrar.addActionListener(this::btnFiltrarActionPerformed);
        jPanel1.add(btnFiltrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 90, 185, 40));

        PanelBase.add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 10, 210, 140));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        jPanel2.add(dcDesde, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 10, 160, 20));

        jLabel2.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel2.setText("DESDE:");
        jPanel2.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, 20));

        jLabel3.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel3.setText("HASTA:");
        jPanel2.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 10, -1, 20));
        jPanel2.add(dcHasta, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 10, 160, 20));

        cmbEstado.setFont(new java.awt.Font("Inter", 1, 13)); // NOI18N
        cmbEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TODOS", "FINALIZADA", "CANCELADA" }));
        jPanel2.add(cmbEstado, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 80, 140, 20));

        jLabel9.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel9.setText("ESTADO:");
        jPanel2.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 80, -1, -1));

        jLabel6.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel6.setText("PROVEEDOR:");
        jPanel2.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, -1, -1));

        jLabel4.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel4.setText("NRO. COMPRA:");
        jPanel2.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 50, -1, 20));

        txtNroCompra.setFont(new java.awt.Font("Inter", 1, 13)); // NOI18N
        txtNroCompra.setText("TODOS");
        txtNroCompra.addActionListener(this::txtNroCompraActionPerformed);
        jPanel2.add(txtNroCompra, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 50, 90, 20));

        jLabel8.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel8.setText("TIPO DE PAGO:");
        jPanel2.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 110, -1, -1));

        cmbTipoPago.setFont(new java.awt.Font("Inter", 1, 13)); // NOI18N
        cmbTipoPago.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TODOS", "EFECTIVO", "TRANSFERENCIA", "QR", "CREDITO" }));
        jPanel2.add(cmbTipoPago, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 110, 100, 20));

        cmbProveedor.setFont(new java.awt.Font("Inter", 1, 13)); // NOI18N
        cmbProveedor.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TODOS", "Item 2", "Item 3", "Item 4" }));
        jPanel2.add(cmbProveedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 50, -1, 20));

        PanelBase.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 480, 140));

        pnlTabla.setBackground(new java.awt.Color(255, 255, 255));
        pnlTabla.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlTabla.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblCompras.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tblCompras.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblComprasMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblCompras);

        pnlTabla.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 970, 420));

        PanelBase.add(pnlTabla, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 160, 970, 420));

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnCancelarCompra.setBackground(new java.awt.Color(255, 51, 51));
        btnCancelarCompra.setFont(new java.awt.Font("Inter", 1, 14)); // NOI18N
        btnCancelarCompra.setText("CANCELAR COMPRA");
        btnCancelarCompra.addActionListener(this::btnCancelarCompraActionPerformed);
        jPanel3.add(btnCancelarCompra, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 60, 190, 40));

        btnExportarExcel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/xlsx.png"))); // NOI18N
        btnExportarExcel.addActionListener(this::btnExportarExcelActionPerformed);
        jPanel3.add(btnExportarExcel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, 40, 40));

        btnExportarPdf.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/archivo-pdf.png"))); // NOI18N
        btnExportarPdf.addActionListener(this::btnExportarPdfActionPerformed);
        jPanel3.add(btnExportarPdf, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 40, 40));

        btnLimpiar.setText("LIMPIAR FILTROS");
        btnLimpiar.addActionListener(this::btnLimpiarActionPerformed);
        jPanel3.add(btnLimpiar, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 10, 190, 40));

        PanelBase.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(720, 10, 260, 140));

        getContentPane().add(PanelBase, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnExportarPdfActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarPdfActionPerformed
        exportarPdf();
    }//GEN-LAST:event_btnExportarPdfActionPerformed

    private void btnExportarExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarExcelActionPerformed
        exportarExcel();
    }//GEN-LAST:event_btnExportarExcelActionPerformed

    private void tblComprasMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblComprasMouseClicked
        if (evt.getClickCount() == 2) {
            int fila = tblCompras.getSelectedRow();
            if (fila < 0) return;
            int modelRow = tblCompras.convertRowIndexToModel(fila);
            int idCompra = (int) modelo.getValueAt(modelRow, 0);
            String tipoPago = modelo.getValueAt(modelRow, 4).toString();
            long total = (long) modelo.getValueAt(modelRow, 3);

            if ("CREDITO".equals(tipoPago)) {
                // Preguntar qué quiere ver
                String[] opciones = {"Ver PDF", "Ver Pagos"};
                int op = JOptionPane.showOptionDialog(null,
                    "¿Qué desea hacer?", "Compra #" + idCompra,
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                    null, opciones, opciones[0]);
                if (op == 0) mostrarPdf(idCompra);
                else if (op == 1) {
                    DialogPagosCompra dlg = new DialogPagosCompra(
                        (java.awt.Frame) SwingUtilities.getWindowAncestor(FrmHistorialCompras.this), idCompra, total);
                    dlg.setVisible(true);
                    filtrar(); // refrescar tabla después de pagar
                }
            } else {
                mostrarPdf(idCompra);
            }
        }
    }//GEN-LAST:event_tblComprasMouseClicked

    private void btnFiltrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFiltrarActionPerformed
        filtrar();
    }//GEN-LAST:event_btnFiltrarActionPerformed

    private void btnHoyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHoyActionPerformed
        filtrarHoy();
    }//GEN-LAST:event_btnHoyActionPerformed

    private void btnAyerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAyerActionPerformed
        filtrarAyer();
    }//GEN-LAST:event_btnAyerActionPerformed

    private void btnEstaSemanaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEstaSemanaActionPerformed
       filtrarSemana();
    }//GEN-LAST:event_btnEstaSemanaActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiar();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnCancelarCompraActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarCompraActionPerformed
        cancelarCompra();
    }//GEN-LAST:event_btnCancelarCompraActionPerformed

    private void txtNroCompraActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNroCompraActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNroCompraActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel PanelBase;
    private javax.swing.JButton btnAyer;
    private javax.swing.JButton btnCancelarCompra;
    private javax.swing.JButton btnEstaSemana;
    private javax.swing.JButton btnExportarExcel;
    private javax.swing.JButton btnExportarPdf;
    private javax.swing.JButton btnFiltrar;
    private javax.swing.JButton btnHoy;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JComboBox<String> cmbEstado;
    private javax.swing.JComboBox<String> cmbProveedor;
    private javax.swing.JComboBox<String> cmbTipoPago;
    private com.toedter.calendar.JDateChooser dcDesde;
    private com.toedter.calendar.JDateChooser dcHasta;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JPanel pnlTabla;
    private javax.swing.JTable tblCompras;
    private javax.swing.JTextField txtNroCompra;
    // End of variables declaration//GEN-END:variables
}