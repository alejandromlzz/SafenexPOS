package Vista;
 
import Modelo.ComprasDAO;
import Modelo.ComprasDAO.CompraRow;
import Modelo.ComprasDAO.DetalleCompraRow;
import Modelo.SesionUsuario;
import Util.ExportadorExcel;
import Util.ExportadorPDF;
import Util.GsFormatter;
import Util.ResizeUtil;
import java.awt.Color;  
import java.awt.Component;
import java.awt.Desktop;
import java.awt.Dimension;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
 
public class FrmFiltrarCompras extends javax.swing.JInternalFrame {
 
    private final ComprasDAO dao = new ComprasDAO();
    private DefaultTableModel modelo;
 
    public FrmFiltrarCompras() {
        initComponents();
        
        txtNroCompra.setText("TODOS");
        txtProveedor.setText("TODOS");
        cmbEstado.setModel(new javax.swing.DefaultComboBoxModel<>(
            new String[]{"TODOS", "FINALIZADA", "CANCELADA"}));
        cmbTipoPago.setModel(new javax.swing.DefaultComboBoxModel<>(
            new String[]{"TODOS", "EFECTIVO", "TRANSFERENCIA", "CREDITO", "QR"}));
        
        setSize(new Dimension(1000, 620));
        inicializarTabla();
        aplicarListenerRecursivo(this);
        ResizeUtil.hacerResponsive(this);
 
        // Solo admin puede cancelar
        boolean esAdmin = SesionUsuario.getUsuarioActual() != null &&
            "ADMINISTRADOR".equalsIgnoreCase(SesionUsuario.getUsuarioActual().getRol());
        btnCancelarCompra.setEnabled(esAdmin);
        btnCancelarCompra.setVisible(esAdmin);
 
        btnFiltrar.addActionListener(e -> filtrar());
        btnHoy.addActionListener(e -> filtrarHoy());
        btnAyer.addActionListener(e -> filtrarAyer());
        btnEstaSemana.addActionListener(e -> filtrarSemana());
        btnLimpiar.addActionListener(e -> limpiar());
        btnCancelarCompra.addActionListener(e -> cancelarCompra());
 
        // Fecha de hoy por defecto
        dcDesde.setDate(new java.util.Date());
        dcHasta.setDate(new java.util.Date());
        ((javax.swing.JTextField) dcDesde.getDateEditor().getUiComponent()).setEditable(false);
        ((javax.swing.JTextField) dcHasta.getDateEditor().getUiComponent()).setEditable(false);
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
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                if (value instanceof java.time.LocalDateTime)
                    value = ((java.time.LocalDateTime) value)
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                if (value instanceof Double)
                    value = GsFormatter.format(((Double) value).longValue()) + " Gs";
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                try {
                    int modelRow = table.convertRowIndexToModel(row);
                    Object estado = table.getModel().getValueAt(modelRow, 6);
                    if ("CANCELADA".equals(estado)) {
                        setBackground(isSelected ? new Color(180, 0, 0) : new Color(255, 180, 180));
                        setForeground(Color.BLACK);
                    } else {
                        setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
                        setForeground(isSelected ? table.getSelectionForeground() : Color.BLACK);
                    }
                } catch (Exception ex) {
                    setBackground(Color.WHITE);
                }
                return this;
            }
        });
        tblCompras.setAutoCreateRowSorter(true);
    }
 
    private void filtrar() {
        LocalDate desde = dcDesde.getDate() != null
            ? dcDesde.getDate().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate() : null;
        LocalDate hasta = dcHasta.getDate() != null
            ? dcHasta.getDate().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate() : null;
 
        String proveedor = txtProveedor.getText().trim();
        String tipoPago  = cmbTipoPago.getSelectedItem().toString();
        String estado    = cmbEstado.getSelectedItem().toString();
        Integer nro      = null;
 
        if (!txtNroCompra.getText().isBlank() && !txtNroCompra.getText().equalsIgnoreCase("TODOS")) {
            try { nro = Integer.parseInt(txtNroCompra.getText().trim()); } catch (Exception ignored) {}
        }
 
        modelo.setRowCount(0);
        for (CompraRow c : dao.filtrarCompras(desde, hasta, proveedor, tipoPago, nro, estado)) {
            modelo.addRow(new Object[]{
                c.idCompra, c.fecha, c.proveedor,
                c.totalGs, c.tipoPago, c.usuario, c.estado
            });
        }
    }
 
    private void mostrarPdf(int idCompra) {
        CompraRow compra = dao.obtenerPorId(idCompra);
        List<DetalleCompraRow> detalle = dao.obtenerDetalle(idCompra);

        if (detalle.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Esta compra no tiene detalle registrado.");
            return;
        }

        try {
            String ruta = System.getProperty("java.io.tmpdir") + File.separator +
                          "Compra_" + idCompra + ".pdf";

            java.util.List<String[]> productos = new java.util.ArrayList<>();
            for (DetalleCompraRow d : detalle) {
                productos.add(new String[]{
                    d.producto,
                    String.valueOf(d.cantidad),
                    GsFormatter.format((long) d.precioUnitario),
                    GsFormatter.format((long) d.subtotal)
                });
            }

            Util.ExportadorPDF.exportarDetalleCompra(
                idCompra,
                compra.fecha != null ? compra.fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) : "-",
                compra.proveedor, compra.tipoPago, compra.usuario, compra.estado,
                GsFormatter.format((long) compra.totalGs),
                productos, ruta
            );

            File pdfFile = new File(ruta);
            if (Desktop.isDesktopSupported()) Desktop.getDesktop().open(pdfFile);
            else JOptionPane.showMessageDialog(this, "PDF generado en: " + ruta);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al generar PDF: " + e.getMessage());
        }
    }
 
    private void cancelarCompra() {
        int fila = tblCompras.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una compra de la tabla.");
            return;
        }
        int modelRow = tblCompras.convertRowIndexToModel(fila);
        int idCompra = (int) modelo.getValueAt(modelRow, 0);
        String estadoActual = modelo.getValueAt(modelRow, 6).toString();
 
        if ("CANCELADA".equals(estadoActual)) {
            JOptionPane.showMessageDialog(this, "Esta compra ya está cancelada.");
            return;
        }
 
        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Cancelar la compra #" + idCompra + "?\n\n" +
            "Se revertirá el stock de todos los productos de esta compra.",
            "Confirmar Cancelación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
 
        String resultado = dao.cancelarCompra(idCompra);
 
        if ("OK".equals(resultado)) {
            JOptionPane.showMessageDialog(this,
                "Compra #" + idCompra + " cancelada correctamente.\nStock revertido.",
                "Cancelación Exitosa", JOptionPane.INFORMATION_MESSAGE);
            filtrar();
        } else if (resultado.startsWith("NO_CANCELABLE:")) {
            String producto = resultado.substring("NO_CANCELABLE:".length());
            JOptionPane.showMessageDialog(this,
                "No se puede cancelar esta compra.\n\n" +
                "El producto \"" + producto + "\" ya tiene ventas registradas\n" +
                "posteriores a la fecha de esta compra.",
                "Cancelación No Permitida", JOptionPane.ERROR_MESSAGE);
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
        dcDesde.setDate(new java.util.Date());
        dcHasta.setDate(new java.util.Date());
        txtProveedor.setText("TODOS");
        txtNroCompra.setText("TODOS");
        cmbTipoPago.setSelectedIndex(0);
        cmbEstado.setSelectedIndex(0);
        modelo.setRowCount(0);
    }
 
    private void aplicarListenerRecursivo(java.awt.Component c) {
        c.addMouseListener(new java.awt.event.MouseAdapter() {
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
            Util.TableMaximizeUtil.ajustar(pnlTabla, jScrollPane1, tblCompras));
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
        txtProveedor = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txtNroCompra = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        cmbTipoPago = new javax.swing.JComboBox<>();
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
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnHoy.setText("HOY");
        jPanel1.add(btnHoy, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 10, 100, 30));

        btnAyer.setText("AYER");
        jPanel1.add(btnAyer, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 10, 90, 30));

        btnEstaSemana.setText("ESTA SEMANA");
        jPanel1.add(btnEstaSemana, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 50, 170, 30));

        btnFiltrar.setText("FILTRAR");
        jPanel1.add(btnFiltrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 90, 170, 40));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 10, 240, 140));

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

        cmbEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel2.add(cmbEstado, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 80, 140, 20));

        jLabel9.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel9.setText("ESTADO:");
        jPanel2.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 80, -1, -1));
        jPanel2.add(txtProveedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 50, 110, 20));

        jLabel6.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel6.setText("PROVEEDOR:");
        jPanel2.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, -1, -1));

        jLabel4.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel4.setText("NRO. COMPRA:");
        jPanel2.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 50, -1, 20));
        jPanel2.add(txtNroCompra, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 50, 90, 20));

        jLabel8.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel8.setText("TIPO DE PAGO:");
        jPanel2.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 110, -1, -1));

        cmbTipoPago.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel2.add(cmbTipoPago, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 110, 100, 20));

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 480, 140));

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

        getContentPane().add(pnlTabla, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 160, 970, 420));

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnCancelarCompra.setBackground(new java.awt.Color(255, 51, 51));
        btnCancelarCompra.setFont(new java.awt.Font("Inter", 1, 15)); // NOI18N
        btnCancelarCompra.setText("CANCELAR COMPRA");
        jPanel3.add(btnCancelarCompra, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 90, 210, 40));

        btnExportarExcel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/xlsx.png"))); // NOI18N
        btnExportarExcel.addActionListener(this::btnExportarExcelActionPerformed);
        jPanel3.add(btnExportarExcel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 40, 40));

        btnExportarPdf.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/archivo-pdf.png"))); // NOI18N
        btnExportarPdf.addActionListener(this::btnExportarPdfActionPerformed);
        jPanel3.add(btnExportarPdf, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 10, 40, 40));

        btnLimpiar.setText("LIMPIAR FILTROS");
        jPanel3.add(btnLimpiar, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 10, 110, 40));

        getContentPane().add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(750, 10, 230, 140));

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
            double total = (double) modelo.getValueAt(modelRow, 3);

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
                        (java.awt.Frame) SwingUtilities.getWindowAncestor(
                            FrmFiltrarCompras.this), idCompra, total);
                    dlg.setVisible(true);
                    filtrar(); // refrescar tabla después de pagar
                }
            } else {
                mostrarPdf(idCompra);
            }
        }
    }//GEN-LAST:event_tblComprasMouseClicked

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAyer;
    private javax.swing.JButton btnCancelarCompra;
    private javax.swing.JButton btnEstaSemana;
    private javax.swing.JButton btnExportarExcel;
    private javax.swing.JButton btnExportarPdf;
    private javax.swing.JButton btnFiltrar;
    private javax.swing.JButton btnHoy;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JComboBox<String> cmbEstado;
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
    private javax.swing.JTextField txtProveedor;
    // End of variables declaration//GEN-END:variables
}