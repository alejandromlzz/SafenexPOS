package Vista;
 
import Modelo.CajaDAO;
import Modelo.PagosCompraDAO;
import Modelo.PagosCompraDAO.PagoCompraRow;
import Modelo.SesionUsuario;
import Util.ExportadorExcel;
import Util.ExportadorPDF;
import Util.GsFormatter;
import java.awt.Color;
import java.awt.Component;
import java.io.File;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
 
public class DialogPagosCompra extends javax.swing.JDialog {
 
    private final int idCompra;
    private final double totalCompra;
    private final PagosCompraDAO dao = new PagosCompraDAO();
    private DefaultTableModel modelo;
 
    public DialogPagosCompra(java.awt.Frame parent, int idCompra, double totalCompra) {
        super(parent, "Pagos - Compra #" + String.format("%04d", idCompra), true);
        this.idCompra = idCompra;
        this.totalCompra = totalCompra;
        initComponents();
        inicializarTabla();
        cargarResumen();
        cargarPagos();
        setSize(700, 500);
        setLocationRelativeTo(parent);
    }
 
    private void inicializarTabla() {
        modelo = new DefaultTableModel(
            new Object[][]{},
            new String[]{"FECHA", "MONTO", "TIPO PAGO", "USUARIO", "OBSERVACION"}
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblPagos.setModel(modelo);
        tblPagos.setRowHeight(24);
 
        tblPagos.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                if (value instanceof java.time.LocalDateTime)
                    value = ((java.time.LocalDateTime) value)
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                if (value instanceof Double)
                    value = GsFormatter.format(((Double) value).longValue()) + " Gs";
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
                return this;
            }
        });
    }
 
    private void cargarResumen() {
        double saldo = dao.getSaldoPendiente(idCompra);
        double pagado = dao.getTotalPagado(idCompra);
 
        lblTotal.setText("Total compra: " + GsFormatter.format((long) totalCompra) + " Gs");
        lblPagado.setText("Total pagado: " + GsFormatter.format((long) pagado) + " Gs");
        lblSaldo.setText("Saldo pendiente: " + GsFormatter.format((long) saldo) + " Gs");
        lblSaldo.setForeground(saldo > 0 ? Color.RED : new Color(0, 150, 0));
 
        // Deshabilitar pago si ya está saldado
        btnRegistrarPago.setEnabled(saldo > 0);
    }
 
    private void cargarPagos() {
        modelo.setRowCount(0);
        List<PagoCompraRow> lista = dao.obtenerPagos(idCompra);
        for (PagoCompraRow p : lista) {
            modelo.addRow(new Object[]{
                p.fecha, p.monto, p.tipoPago, p.usuario, p.observacion
            });
        }
    }
 
    private void registrarPago() {
        double saldo = dao.getSaldoPendiente(idCompra);
        if (saldo <= 0) {
            JOptionPane.showMessageDialog(this, "Esta compra ya está completamente pagada.");
            return;
        }
 
        CajaDAO cajaDAO = new CajaDAO();
 
        // Pedir tipo de pago
        JComboBox<String> cmbTipo = new JComboBox<>(new String[]{"EFECTIVO", "TRANSFERENCIA"});
        JTextField txtMonto = new JTextField(GsFormatter.format((long) saldo));
        JTextField txtObs = new JTextField();
 
        Object[] campos = {
            "Saldo pendiente: " + GsFormatter.format((long) saldo) + " Gs",
            "Monto a pagar:", txtMonto,
            "Tipo de pago:", cmbTipo,
            "Observación (opcional):", txtObs
        };
 
        int confirm = JOptionPane.showConfirmDialog(this, campos,
            "Registrar Pago", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (confirm != JOptionPane.OK_OPTION) return;
 
        // Validar monto
        double monto;
        try {
            monto = Double.parseDouble(txtMonto.getText().replace(".", "").trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Monto inválido.");
            return;
        }
 
        if (monto <= 0 || monto > saldo) {
            JOptionPane.showMessageDialog(this,
                "El monto debe ser mayor a 0 y no puede superar el saldo pendiente de " +
                GsFormatter.format((long) saldo) + " Gs.");
            return;
        }
 
        String tipoPago = cmbTipo.getSelectedItem().toString();
 
        // Validar caja si es efectivo
        if ("EFECTIVO".equals(tipoPago) && !cajaDAO.hayCajaAbierta()) {
            JOptionPane.showMessageDialog(this,
                "No hay una caja abierta.", "Caja cerrada", JOptionPane.WARNING_MESSAGE);
            return;
        }
 
        // Seleccionar cuenta si es transferencia
        Integer idCuenta = null;
        if ("TRANSFERENCIA".equals(tipoPago)) {
            List<CajaDAO.CuentaBancoRow> cuentas = cajaDAO.getCuentasBanco();
            if (cuentas.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No hay cuentas bancarias registradas.");
                return;
            }
            String[] opciones = cuentas.stream()
                .map(c -> c.banco + " - " + c.numeroCuenta)
                .toArray(String[]::new);
            int sel = JOptionPane.showOptionDialog(this,
                "¿De qué cuenta sale el pago?", "Seleccionar Cuenta",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, opciones, opciones[0]);
            if (sel < 0) return;
            idCuenta = cuentas.get(sel).idCuenta;
        }
 
        int idUsuario = SesionUsuario.getUsuarioActual() != null
            ? SesionUsuario.getUsuarioActual().getId_usuario() : 0;
 
        String obs = txtObs.getText().trim();
 
        if (dao.registrarPago(idCompra, monto, tipoPago, idUsuario,
                              obs.isEmpty() ? null : obs, idCuenta)) {
            JOptionPane.showMessageDialog(this, "Pago registrado correctamente.");
            cargarResumen();
            cargarPagos();
        } else {
            JOptionPane.showMessageDialog(this, "Error al registrar el pago.",
                "Error", JOptionPane.ERROR_MESSAGE);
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
                ExportadorPDF.exportar(tblPagos, ruta, "HISTORIAL DE PAGOS");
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
        chooser.setSelectedFile(new File("Pagos.xlsx"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".xlsx")) ruta += ".xlsx";
            try {
                ExportadorExcel.exportar(tblPagos, ruta);
                JOptionPane.showMessageDialog(this, "Excel exportado correctamente.");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlTabla = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPagos = new javax.swing.JTable();
        pnlResumen = new javax.swing.JPanel();
        lblTotal = new javax.swing.JLabel();
        lblPagado = new javax.swing.JLabel();
        lblSaldo = new javax.swing.JLabel();
        pnlBotones = new javax.swing.JPanel();
        btnRegistrarPago = new javax.swing.JButton();
        btnCerrar = new javax.swing.JButton();
        btnExportarExcel = new javax.swing.JButton();
        btnExportarPdf = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlTabla.setBackground(new java.awt.Color(255, 255, 255));
        pnlTabla.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlTabla.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblPagos.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tblPagos);

        pnlTabla.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 680, 300));

        getContentPane().add(pnlTabla, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 105, 680, 300));

        pnlResumen.setBackground(new java.awt.Color(255, 255, 255));
        pnlResumen.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlResumen.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTotal.setFont(new java.awt.Font("Inter", 1, 13)); // NOI18N
        lblTotal.setText("Total");
        pnlResumen.add(lblTotal, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 8, 300, 20));

        lblPagado.setFont(new java.awt.Font("Inter", 1, 13)); // NOI18N
        lblPagado.setText("Pago");
        pnlResumen.add(lblPagado, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 32, 300, 20));

        lblSaldo.setFont(new java.awt.Font("Inter", 1, 14)); // NOI18N
        lblSaldo.setText("Saldo");
        pnlResumen.add(lblSaldo, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 56, 350, 20));

        getContentPane().add(pnlResumen, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 680, 85));

        pnlBotones.setBackground(new java.awt.Color(255, 255, 255));
        pnlBotones.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlBotones.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnRegistrarPago.setBackground(new java.awt.Color(0, 150, 0));
        btnRegistrarPago.setFont(new java.awt.Font("Inter", 1, 13)); // NOI18N
        btnRegistrarPago.setForeground(new java.awt.Color(255, 255, 255));
        btnRegistrarPago.setText("REGISTRAR PAGO");
        btnRegistrarPago.addActionListener(this::btnRegistrarPagoActionPerformed);
        pnlBotones.add(btnRegistrarPago, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 8, 200, 35));

        btnCerrar.setBackground(new java.awt.Color(200, 50, 50));
        btnCerrar.setFont(new java.awt.Font("Inter", 1, 13)); // NOI18N
        btnCerrar.setForeground(new java.awt.Color(255, 255, 255));
        btnCerrar.setText("CERRAR");
        btnCerrar.addActionListener(this::btnCerrarActionPerformed);
        pnlBotones.add(btnCerrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 8, 120, 35));

        btnExportarExcel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/xlsx.png"))); // NOI18N
        btnExportarExcel.addActionListener(this::btnExportarExcelActionPerformed);
        pnlBotones.add(btnExportarExcel, new org.netbeans.lib.awtextra.AbsoluteConstraints(350, 8, 40, 35));

        btnExportarPdf.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/archivo-pdf.png"))); // NOI18N
        btnExportarPdf.addActionListener(this::btnExportarPdfActionPerformed);
        pnlBotones.add(btnExportarPdf, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 8, 40, 35));

        getContentPane().add(pnlBotones, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 415, 680, 50));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnRegistrarPagoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarPagoActionPerformed
        registrarPago();
    }//GEN-LAST:event_btnRegistrarPagoActionPerformed

    private void btnCerrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarActionPerformed
        dispose();
    }//GEN-LAST:event_btnCerrarActionPerformed

    private void btnExportarExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarExcelActionPerformed
        exportarExcel();
    }//GEN-LAST:event_btnExportarExcelActionPerformed

    private void btnExportarPdfActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarPdfActionPerformed
        exportarPdf();
    }//GEN-LAST:event_btnExportarPdfActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCerrar;
    private javax.swing.JButton btnExportarExcel;
    private javax.swing.JButton btnExportarPdf;
    private javax.swing.JButton btnRegistrarPago;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblPagado;
    private javax.swing.JLabel lblSaldo;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JPanel pnlBotones;
    private javax.swing.JPanel pnlResumen;
    private javax.swing.JPanel pnlTabla;
    private javax.swing.JTable tblPagos;
    // End of variables declaration//GEN-END:variables
}