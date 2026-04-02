package Vista;

import Modelo.ComisionesDAO;
import Modelo.ComisionesDAO.ComisionRow;
import Modelo.Vendedores;
import Modelo.VendedoresDAO;
import Util.ExportadorExcel;
import Util.ExportadorPDF;
import Util.GsFormatter;
import Util.ResizeUtil;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLayeredPane;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class FrmComisiones extends javax.swing.JInternalFrame {

    private DefaultTableModel modeloComisiones;
    private final ComisionesDAO comisionesDAO = new ComisionesDAO();
    private final VendedoresDAO vendedoresDAO = new VendedoresDAO();
 
    public FrmComisiones() {
        initComponents();
        this.setSize(new Dimension(900, 550));
        inicializarTabla();
        cargarVendedores();
        cargarComisiones();
        aplicarListenerRecursivo(this);
        ResizeUtil.hacerResponsive(this);
    }
 
    private void inicializarTabla() {
        modeloComisiones = new DefaultTableModel(
            new Object[][]{},
            new String[]{"ID_COMISION", "ID_VENTA", "VENDEDOR", "%_COMISION",
                         "MONTO_VENTA", "COMISION_GS", "FECHA", "ESTADO", "FECHA_PAGO"}
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblComisiones.setModel(modeloComisiones);
 
       // Ocultar solo ID_COMISION
        tblComisiones.getColumnModel().getColumn(0).setMinWidth(0);
        tblComisiones.getColumnModel().getColumn(0).setMaxWidth(0);

        // Ajustar ancho de ID_VENTA
        tblComisiones.getColumnModel().getColumn(1).setPreferredWidth(70);
        tblComisiones.getColumnModel().getColumn(1).setMinWidth(70);
        tblComisiones.getColumnModel().getColumn(1).setMaxWidth(70);
 
        // Renderer con colores y formato
        tblComisiones.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
 
                if (value instanceof Double) {
                    value = GsFormatter.format(((Double) value).longValue());
                }
                if (value instanceof java.time.LocalDateTime) {
                    value = ((java.time.LocalDateTime) value)
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                }
 
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
 
                // Renderer
                Object estado = table.getModel().getValueAt(row, 7);
                if ("PAGADO".equals(estado)) {
                  setBackground(new Color(200, 255, 200));
                } else if ("VENTA_CANCELADA".equals(estado) || "VENTA_DEVUELTA".equals(estado)) {
                    setBackground(isSelected ? new Color(180, 0, 0) : new Color(255, 180, 180));
                } else {
                    setBackground(new Color(255, 255, 180));
                }
                if (isSelected) setBackground(table.getSelectionBackground());
                return this;
            }
        }); 
    }
 
    private void cargarVendedores() {
        cmbVendedor.removeAllItems();
        cmbVendedor.addItem("TODOS");
        for (Vendedores v : vendedoresDAO.obtenerTodos()) {
            cmbVendedor.addItem(v.getNombre() + " " + v.getApellido());
        }
        cmbEstado.setModel(new DefaultComboBoxModel<>(
            new String[]{"TODOS", "PENDIENTE", "PAGADO"}
        ));
    }
 
    private void cargarComisiones() {
        modeloComisiones.setRowCount(0);
 
        String vendedor = cmbVendedor.getSelectedItem().toString();
        String estado = cmbEstado.getSelectedItem().toString();
 
        Boolean pagado = null;
        if ("PAGADO".equals(estado)) pagado = true;
        else if ("PENDIENTE".equals(estado)) pagado = false;
 
        List<ComisionRow> lista = comisionesDAO.obtener(
            vendedor.equalsIgnoreCase("TODOS") ? null : vendedor,
            pagado
        );
        
       double totalPendiente = 0;
        for (ComisionRow r : lista) {
            String estadoMostrar;
            if ("VENTA_CANCELADA".equals(r.estado)) {
                estadoMostrar = "VENTA_CANCELADA";
            } else if ("VENTA_DEVUELTA".equals(r.estado)) {
                estadoMostrar = "VENTA_DEVUELTA";
            } else if (r.pagado) {
                estadoMostrar = "PAGADO";
            } else {
                estadoMostrar = "PENDIENTE";
            }

            modeloComisiones.addRow(new Object[]{
                r.idComision,
                r.idVenta,
                r.vendedor,
                r.porcentaje,
                r.montoVenta,
                r.comisionGs,
                r.fecha,
                estadoMostrar,
                r.fechaPago
            });
            if (!r.pagado && "ACTIVA".equals(r.estado)){ 
                totalPendiente += r.comisionGs;
            }
        }
        lblTotalPendiente.setText("TOTAL PENDIENTE: " + GsFormatter.format((long) totalPendiente) + " Gs");
    }
 
    private void marcarPagado() {
        int fila = tblComisiones.getSelectedRow();
        if (fila == -1) return;

        String estado = modeloComisiones.getValueAt(fila, 7).toString();
        if ("PAGADO".equals(estado)) {
            JOptionPane.showMessageDialog(this, "Esta comisión ya fue pagada.");
            return;
        }
        if ("VENTA_CANCELADA".equals(estado)) {
            JOptionPane.showMessageDialog(this,
                "No se puede marcar como pagada.\nLa venta fue cancelada.",
                "No permitido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if ("VENTA_DEVUELTA".equals(estado)) {
            JOptionPane.showMessageDialog(this,
                "No se puede marcar como pagada.\nLa venta tuvo una devolución completa.",
                "No permitido", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Verificar caja abierta
        Modelo.CajaDAO cajaDAO = new Modelo.CajaDAO();
        if (!cajaDAO.hayCajaAbierta()) {
            JOptionPane.showMessageDialog(this,
                "No hay una caja abierta.\nDebe abrir la caja antes de pagar comisiones.",
                "Caja cerrada", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idComision = (int) modeloComisiones.getValueAt(fila, 0);
        int idVenta    = (int) modeloComisiones.getValueAt(fila, 1);
        String vendedor = modeloComisiones.getValueAt(fila, 2).toString();
        double comisionGs = (double) modeloComisiones.getValueAt(fila, 5);

        // Pedir tipo de pago
        JComboBox<String> cmbTipo = new JComboBox<>(
            new String[]{"EFECTIVO", "TRANSFERENCIA"});

        int confirm = JOptionPane.showConfirmDialog(this,
            new Object[]{
                "Vendedor: " + vendedor,
                "Monto: " + GsFormatter.format((long) comisionGs) + " Gs",
                "Forma de pago:", cmbTipo
            },
            "Pagar Comisión", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (confirm != JOptionPane.OK_OPTION) return;

        String tipoPago = cmbTipo.getSelectedItem().toString();

        // Si transferencia, pedir cuenta
        Modelo.CajaDAO.CuentaBancoRow cuentaSeleccionada = null;
        if ("TRANSFERENCIA".equals(tipoPago)) {
            java.util.List<Modelo.CajaDAO.CuentaBancoRow> cuentas = cajaDAO.getCuentasBanco();
            if (cuentas.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "No hay cuentas bancarias registradas.",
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

        int idUsuario = Modelo.SesionUsuario.getUsuarioActual() != null
            ? Modelo.SesionUsuario.getUsuarioActual().getId_usuario() : 0;

        if (comisionesDAO.marcarPagado(idComision)) {
            // Registrar egreso en caja o banco
            if ("EFECTIVO".equals(tipoPago)) {
                cajaDAO.registrarMovimiento("EGRESO", "COMISION",
                    "Comisión vendedor: " + vendedor + " - Venta #" + idVenta,
                    comisionGs, idComision, idUsuario);
            } else if (cuentaSeleccionada != null) {
                cajaDAO.registrarMovimientoBanco(cuentaSeleccionada.idCuenta,
                    "EGRESO", "COMISION",
                    "Comisión vendedor: " + vendedor + " - Venta #" + idVenta,
                    comisionGs, idComision, idUsuario);
            }

            JOptionPane.showMessageDialog(this, "Comisión pagada correctamente.");
            cargarComisiones();
        } else {
            JOptionPane.showMessageDialog(this, "Error al marcar como pagada.");
        }
    }
 
    private void aplicarListenerRecursivo(java.awt.Component componente) {
        componente.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                try {
                    setSelected(true);
                    toFront();
                    if (getParent() instanceof JLayeredPane)
                        ((JLayeredPane) getParent()).moveToFront(FrmComisiones.this);
                } catch (java.beans.PropertyVetoException ex) {}
            }
        });
        if (componente instanceof java.awt.Container) {
            for (java.awt.Component hijo : ((java.awt.Container) componente).getComponents())
                aplicarListenerRecursivo(hijo);
        }
    }
 
    @Override
    public void setMaximum(boolean maximum) throws java.beans.PropertyVetoException {
        super.setMaximum(maximum);
        javax.swing.SwingUtilities.invokeLater(() -> {
            Util.TableMaximizeUtil.ajustar(jPanel1, jScrollPane1, tblComisiones);
        });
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
        jScrollPane1 = new javax.swing.JScrollPane();
        tblComisiones = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        cmbVendedor = new javax.swing.JComboBox<>();
        cmbEstado = new javax.swing.JComboBox<>();
        btnFiltrar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        btnExportarExcel = new javax.swing.JButton();
        btnExportarPdf = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        lblTotalPendiente = new javax.swing.JLabel();

        setClosable(true);
        setMaximizable(true);
        setTitle("COMISIONES");
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblComisiones.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "ID_VENTA", "VENDEDOR", "%_COMISION", "MONTO_VENTA", "COMISION_GS", "FECHA", "ESTADO", "FECHA_PAGO"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblComisiones.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblComisionesMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblComisiones);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 870, 390));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 120, 870, 390));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Inter", 1, 15)); // NOI18N
        jLabel1.setText("ESTADO:");
        jPanel2.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 10, -1, -1));

        jLabel2.setFont(new java.awt.Font("Inter", 1, 15)); // NOI18N
        jLabel2.setText("VENDEDOR:");
        jPanel2.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        cmbVendedor.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel2.add(cmbVendedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 10, 150, 20));

        cmbEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jPanel2.add(cmbEstado, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 10, 150, 20));

        btnFiltrar.setText("FILTRAR");
        btnFiltrar.addActionListener(this::btnFiltrarActionPerformed);
        jPanel2.add(btnFiltrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 50, 130, 40));

        btnLimpiar.setText("LIMPIAR");
        btnLimpiar.addActionListener(this::btnLimpiarActionPerformed);
        jPanel2.add(btnLimpiar, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 50, 120, 40));

        btnExportarExcel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/xlsx.png"))); // NOI18N
        btnExportarExcel.addActionListener(this::btnExportarExcelActionPerformed);
        jPanel2.add(btnExportarExcel, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 50, 40, 40));

        btnExportarPdf.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/archivo-pdf.png"))); // NOI18N
        btnExportarPdf.addActionListener(this::btnExportarPdfActionPerformed);
        jPanel2.add(btnExportarPdf, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 50, 40, 40));

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 530, 100));

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTotalPendiente.setText("Total Pendiente: 0Gs");
        jPanel3.add(lblTotalPendiente, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        getContentPane().add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 10, 330, 100));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnExportarExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarExcelActionPerformed
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("Usuarios.xlsx"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".xlsx")) ruta += ".xlsx";

            try {
                ExportadorExcel.exportar(tblComisiones, ruta);
                JOptionPane.showMessageDialog(this, "Excel creado exitosamente");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnExportarExcelActionPerformed

    private void btnExportarPdfActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarPdfActionPerformed
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("Usuarios.pdf"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".pdf")) ruta += ".pdf";

            try {
                ExportadorPDF.exportar(tblComisiones, ruta, "LISTA DE USUARIOS");
                JOptionPane.showMessageDialog(this, "PDF creado exitosamente");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnExportarPdfActionPerformed

    private void tblComisionesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblComisionesMouseClicked
        if (evt.getClickCount() == 2) marcarPagado(); // Doble clic para marcar como pagado
    }//GEN-LAST:event_tblComisionesMouseClicked

    private void btnFiltrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFiltrarActionPerformed
        cargarComisiones();
    }//GEN-LAST:event_btnFiltrarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        cmbVendedor.setSelectedIndex(0);
        cmbEstado.setSelectedIndex(0);
        cargarComisiones();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnExportarExcel;
    private javax.swing.JButton btnExportarPdf;
    private javax.swing.JButton btnFiltrar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JComboBox<String> cmbEstado;
    private javax.swing.JComboBox<String> cmbVendedor;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblTotalPendiente;
    private javax.swing.JTable tblComisiones;
    // End of variables declaration//GEN-END:variables
}