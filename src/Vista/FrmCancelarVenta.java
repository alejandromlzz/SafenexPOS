package Vista;
 
import Modelo.VentasDAO;
import Modelo.VentasDAO.VentaRow;
import Modelo.VendedoresDAO;
import Modelo.LoginDAO;
import Util.AtajosUtil;
import Util.ExportadorExcel;
import Util.ExportadorPDF;
import Util.GsFormatter;
import Util.ResizeUtil;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
 
public class FrmCancelarVenta extends javax.swing.JInternalFrame {
 
    private final VentasDAO ventasDAO = new VentasDAO();
    private DefaultTableModel modelo;
 
    public FrmCancelarVenta() {
        initComponents();
        AtajosUtil.registrarEsc(this);
 
        VendedoresDAO vendedoresDAO = new VendedoresDAO();
        String[] vendedores = vendedoresDAO.obtenerNombres().toArray(new String[0]);
        cmbVendedor.setModel(new javax.swing.DefaultComboBoxModel<>(vendedores));
 
        LoginDAO loginDAO = new LoginDAO();
        String[] usuarios = loginDAO.obtenerUsuarios().toArray(new String[0]);
        cmbUsuario.setModel(new javax.swing.DefaultComboBoxModel<>(usuarios));
 
        setSize(new Dimension(1000, 620));
        inicializarTabla();
        aplicarListenerRecursivo(this);
        ResizeUtil.hacerResponsive(this);
 
        dcDesde.setDate(new java.util.Date());
        dcHasta.setDate(new java.util.Date());
        
        ((javax.swing.JTextField) dcDesde.getDateEditor().getUiComponent()).setEditable(false);
        ((javax.swing.JTextField) dcHasta.getDateEditor().getUiComponent()).setEditable(false);
    }
 
    private void inicializarTabla() {
        modelo = new DefaultTableModel(
            new Object[][]{},
            new String[]{"NRO_VENTA", "FECHA", "CLIENTE", "TOTAL GS", "TIPO PAGO", "VENDEDOR", "USUARIO", "ESTADO", "DEVOLUCION"}
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblVentas.setModel(modelo);
 
        tblVentas.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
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
                    Object estado = table.getModel().getValueAt(modelRow, 7);
                    Object dev    = table.getModel().getValueAt(modelRow, 8);
                    String devStr = dev != null ? dev.toString() : "NINGUNA";

                    if ("ANULADO".equals(estado)) {
                        setBackground(isSelected ? new Color(180, 0, 0) : new Color(255, 180, 180));
                    } else if ("COMPLETA".equals(devStr) || "PARCIAL".equals(devStr)) {
                        setBackground(isSelected ? new Color(200, 120, 0) : new Color(255, 200, 100));
                    } else {
                        setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
                    }
                } catch (Exception ex) {
                    setBackground(Color.WHITE);
                }
                return this;
            }
        });
        tblVentas.setAutoCreateRowSorter(true);
    }
 
    private void filtrar() {
        if (txtNroVenta != null) {
            txtCliente.setText("TODOS");
        }
        
        LocalDate desde = dcDesde.getDate() != null
            ? dcDesde.getDate().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate() : null;
        LocalDate hasta = dcHasta.getDate() != null
            ? dcHasta.getDate().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate() : null;
 
        String cliente  = txtCliente.getText().trim();
        String tipoPago = cmbTipoPago.getSelectedItem().toString();
        String estado   = cmbEstado.getSelectedItem().toString();
        String vendedor = cmbVendedor.getSelectedItem().toString();
        String usuario  = cmbUsuario.getSelectedItem().toString();
        Integer nro     = null;
 
        if (!txtNroVenta.getText().isBlank() && !txtNroVenta.getText().equalsIgnoreCase("TODOS")) {
            try { nro = Integer.parseInt(txtNroVenta.getText().trim()); } catch (Exception ignored) {}
        }
 
        modelo.setRowCount(0);
        List<VentaRow> filas = ventasDAO.filtrarVentas(desde, hasta, tipoPago, cliente, estado, usuario, vendedor, nro);
        for (VentaRow v : filas) {
            modelo.addRow(new Object[]{
                v.idVenta, v.fecha, v.cliente,
                v.totalGs, v.tipoPago, v.vendedor, v.usuario, v.estado,
                v.estadoDevolucion
            });
        }
    }
 
    private void cancelarVenta() {
        int fila = tblVentas.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una venta de la tabla.");
            return;
        }
        int modelRow = tblVentas.convertRowIndexToModel(fila);
        int idVenta = (int) modelo.getValueAt(modelRow, 0);
        String estadoActual = modelo.getValueAt(modelRow, 7).toString();
 
        if ("ANULADO".equals(estadoActual)) {
            JOptionPane.showMessageDialog(this, "Esta venta ya está anulada.");
            return;
        }
 
        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Cancelar la venta #" + idVenta + "?\n\n" +
            "El stock de los productos será devuelto al inventario.",
            "Confirmar Cancelación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
 
        String resultado = ventasDAO.cancelarVenta(idVenta);
 
        switch (resultado) {
            case "OK" ->
                JOptionPane.showMessageDialog(this,
                    "Venta #" + idVenta + " cancelada correctamente.\nStock revertido.",
                    "Cancelación Exitosa", JOptionPane.INFORMATION_MESSAGE);
            case "YA_CANCELADA" ->
                JOptionPane.showMessageDialog(this, "Esta venta ya está anulada.");
            case "DEVOLUCION_COMPLETA" ->
                JOptionPane.showMessageDialog(this,
                    "No se puede cancelar esta venta.\n\nYa tiene una devolución completa registrada.",
                    "Cancelación No Permitida", JOptionPane.ERROR_MESSAGE);
            case "DEVOLUCION_PARCIAL" ->
                JOptionPane.showMessageDialog(this,
                    "No se puede cancelar esta venta.\n\nTiene una devolución parcial registrada.\n" +
                    "Solo se pueden registrar más devoluciones.",
                    "Cancelación No Permitida", JOptionPane.ERROR_MESSAGE);
            case "TIENE_PAGOS" ->
                JOptionPane.showMessageDialog(this,
                    "No se puede cancelar esta venta.\n\nTiene pagos de crédito registrados.\n" +
                    "Gestione la devolución desde el módulo de devoluciones.",
                    "Cancelación No Permitida", JOptionPane.ERROR_MESSAGE);
            default ->
                JOptionPane.showMessageDialog(this, resultado, "Error", JOptionPane.ERROR_MESSAGE);
        }
 
        if ("OK".equals(resultado)) filtrar();
    }
 
    private void exportarPdf() {
        if (modelo.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay datos para exportar.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("Ventas.pdf"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".pdf")) ruta += ".pdf";
            try {
                ExportadorPDF.exportar(tblVentas, ruta, "HISTORIAL DE VENTAS");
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
        chooser.setSelectedFile(new File("Ventas.xlsx"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".xlsx")) ruta += ".xlsx";
            try {
                ExportadorExcel.exportar(tblVentas, ruta);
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
        txtCliente.setText("TODOS");
        txtNroVenta.setText("TODOS");
        cmbTipoPago.setSelectedIndex(0);
        cmbEstado.setSelectedIndex(0);
        cmbVendedor.setSelectedIndex(0);
        cmbUsuario.setSelectedIndex(0);
        modelo.setRowCount(0);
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
            Util.TableMaximizeUtil.ajustar(pnlTabla, jScrollPane1, tblVentas));
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel4 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        btnCancelarVenta = new javax.swing.JButton();
        btnExportarExcel = new javax.swing.JButton();
        btnExportarPdf = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        btnHoy = new javax.swing.JButton();
        btnEstaSemana = new javax.swing.JButton();
        btnFiltrar = new javax.swing.JButton();
        btnAyer = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        dcDesde = new com.toedter.calendar.JDateChooser();
        jLabel3 = new javax.swing.JLabel();
        dcHasta = new com.toedter.calendar.JDateChooser();
        jLabel9 = new javax.swing.JLabel();
        cmbEstado = new javax.swing.JComboBox<>();
        jLabel8 = new javax.swing.JLabel();
        cmbTipoPago = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txtNroVenta = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        cmbUsuario = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        txtCliente = new javax.swing.JTextField();
        cmbVendedor = new javax.swing.JComboBox<>();
        pnlTabla = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblVentas = new javax.swing.JTable();

        setBackground(new java.awt.Color(255, 51, 51));
        setClosable(true);
        setMaximizable(true);
        setTitle("CANCELAR VENTA");
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel4.setBackground(new java.awt.Color(225, 40, 40));
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnCancelarVenta.setBackground(new java.awt.Color(255, 51, 51));
        btnCancelarVenta.setFont(new java.awt.Font("Inter", 1, 15)); // NOI18N
        btnCancelarVenta.setText("CANCELAR VENTA");
        btnCancelarVenta.addActionListener(this::btnCancelarVentaActionPerformed);
        jPanel3.add(btnCancelarVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 90, 210, 40));

        btnExportarExcel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/xlsx.png"))); // NOI18N
        btnExportarExcel.addActionListener(this::btnExportarExcelActionPerformed);
        jPanel3.add(btnExportarExcel, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 40, 40, 40));

        btnExportarPdf.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/archivo-pdf.png"))); // NOI18N
        btnExportarPdf.addActionListener(this::btnExportarPdfActionPerformed);
        jPanel3.add(btnExportarPdf, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 90, 40, 40));

        btnLimpiar.setText("LIMPIAR FILTROS");
        btnLimpiar.addActionListener(this::btnLimpiarActionPerformed);
        jPanel3.add(btnLimpiar, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 40, 210, 40));

        btnHoy.setText("HOY");
        btnHoy.addActionListener(this::btnHoyActionPerformed);
        jPanel3.add(btnHoy, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 90, 30));

        btnEstaSemana.setText("ESTA SEMANA");
        btnEstaSemana.addActionListener(this::btnEstaSemanaActionPerformed);
        jPanel3.add(btnEstaSemana, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, 190, 30));

        btnFiltrar.setText("FILTRAR");
        btnFiltrar.addActionListener(this::btnFiltrarActionPerformed);
        jPanel3.add(btnFiltrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 90, 190, 40));

        btnAyer.setText("AYER");
        btnAyer.addActionListener(this::btnAyerActionPerformed);
        jPanel3.add(btnAyer, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 10, 90, 30));

        jPanel4.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 10, 480, 140));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel2.setText("DESDE:");
        jPanel2.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, 20));
        jPanel2.add(dcDesde, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 10, 160, 20));

        jLabel3.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel3.setText("HASTA:");
        jPanel2.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 10, -1, 20));
        jPanel2.add(dcHasta, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 10, 160, 20));

        jLabel9.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel9.setText("ESTADO:");
        jPanel2.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 80, -1, -1));

        cmbEstado.setFont(new java.awt.Font("Inter", 1, 13)); // NOI18N
        cmbEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TODOS", "FINALIZADA", "ANULADO", "PRESUPUESTO" }));
        jPanel2.add(cmbEstado, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 80, 140, 20));

        jLabel8.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel8.setText("TIPO DE PAGO:");
        jPanel2.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 110, -1, -1));

        cmbTipoPago.setFont(new java.awt.Font("Inter", 1, 13)); // NOI18N
        cmbTipoPago.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TODOS", "EFECTIVO", "TRANSFERENCIA", "CREDITO", "QR" }));
        jPanel2.add(cmbTipoPago, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 110, 100, 20));

        jLabel6.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel6.setText("VENDEDOR:");
        jPanel2.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, -1, -1));

        jLabel4.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel4.setText("USUARIO:");
        jPanel2.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 80, -1, 20));

        txtNroVenta.setFont(new java.awt.Font("Inter", 1, 13)); // NOI18N
        txtNroVenta.setText("TODOS");
        txtNroVenta.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtNroVentaKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtNroVentaKeyReleased(evt);
            }
        });
        jPanel2.add(txtNroVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 50, 100, 20));

        jLabel5.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel5.setText("NRO. VENTA:");
        jPanel2.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 50, -1, 20));

        cmbUsuario.setFont(new java.awt.Font("Inter", 1, 13)); // NOI18N
        cmbUsuario.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel2.add(cmbUsuario, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 80, 130, 20));

        jLabel7.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel7.setText("CLIENTE:");
        jPanel2.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 110, -1, 20));

        txtCliente.setFont(new java.awt.Font("Inter", 1, 13)); // NOI18N
        txtCliente.setText("TODOS");
        jPanel2.add(txtCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 110, 130, 20));

        cmbVendedor.setFont(new java.awt.Font("Inter", 1, 13)); // NOI18N
        cmbVendedor.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel2.add(cmbVendedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 50, 120, 20));

        jPanel4.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 480, 140));

        pnlTabla.setBackground(new java.awt.Color(255, 255, 255));
        pnlTabla.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlTabla.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblVentas.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tblVentas);

        pnlTabla.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 970, 420));

        jPanel4.add(pnlTabla, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 160, 970, 420));

        getContentPane().add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 990, 590));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnExportarExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarExcelActionPerformed
        exportarExcel();
    }//GEN-LAST:event_btnExportarExcelActionPerformed

    private void btnExportarPdfActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarPdfActionPerformed
        exportarPdf();
    }//GEN-LAST:event_btnExportarPdfActionPerformed

    private void btnFiltrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFiltrarActionPerformed
        filtrar();
    }//GEN-LAST:event_btnFiltrarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiar();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnHoyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHoyActionPerformed
        filtrarHoy();
    }//GEN-LAST:event_btnHoyActionPerformed

    private void btnAyerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAyerActionPerformed
        filtrarAyer();
    }//GEN-LAST:event_btnAyerActionPerformed

    private void btnEstaSemanaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEstaSemanaActionPerformed
        filtrarSemana();
    }//GEN-LAST:event_btnEstaSemanaActionPerformed

    private void btnCancelarVentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarVentaActionPerformed
        cancelarVenta();
    }//GEN-LAST:event_btnCancelarVentaActionPerformed

    private void txtNroVentaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNroVentaKeyReleased
        String texto = txtNroVenta.getText();
        if (!texto.equalsIgnoreCase("TODOS"))
            txtNroVenta.setText(texto.replaceAll("[^0-9]", ""));
    }//GEN-LAST:event_txtNroVentaKeyReleased

    private void txtNroVentaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNroVentaKeyPressed
        if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER){
            btnFiltrar.doClick();
        }
    }//GEN-LAST:event_txtNroVentaKeyPressed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAyer;
    private javax.swing.JButton btnCancelarVenta;
    private javax.swing.JButton btnEstaSemana;
    private javax.swing.JButton btnExportarExcel;
    private javax.swing.JButton btnExportarPdf;
    private javax.swing.JButton btnFiltrar;
    private javax.swing.JButton btnHoy;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JComboBox<String> cmbEstado;
    private javax.swing.JComboBox<String> cmbTipoPago;
    private javax.swing.JComboBox<String> cmbUsuario;
    private javax.swing.JComboBox<String> cmbVendedor;
    private com.toedter.calendar.JDateChooser dcDesde;
    private com.toedter.calendar.JDateChooser dcHasta;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JPanel pnlTabla;
    private javax.swing.JTable tblVentas;
    private javax.swing.JTextField txtCliente;
    private javax.swing.JTextField txtNroVenta;
    // End of variables declaration//GEN-END:variables
}