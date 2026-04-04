package Vista;
 
import Util.ExportadorExcel;
import Util.ExportadorPDF;
import Util.GsFormatter;
import Util.ResizeUtil;
import java.awt.Color;
import java.awt.Component;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
 
public class FrmHistorialPagos extends javax.swing.JInternalFrame {
 
    private DefaultTableModel modeloPagos;
    private int idClienteFiltro = 0;
 
    public FrmHistorialPagos() {
        initComponents();
        setSize(900, 500);
        inicializarTabla();
        aplicarListenerRecursivo(this);
        ResizeUtil.hacerResponsive(this);
    }
 
    private void inicializarTabla() {
        modeloPagos = new DefaultTableModel(
            new Object[][]{},
            new String[]{"NRO_PAGO", "NRO_VENTA", "CLIENTE", "FECHA_PAGO", 
                         "MONTO_PAGADO", "TIPO_PAGO", "REGISTRADO_POR", "OBSERVACION"}
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblPagos.setModel(modeloPagos);
 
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
                setForeground(isSelected ? table.getSelectionForeground() : Color.BLACK);
                return this;
            }
        });
        tblPagos.setAutoCreateRowSorter(true);
    }
 
    private void cargarPagos() {
        modeloPagos.setRowCount(0);
 
        String cliente = txtCliente.getText().trim();
        String nroVentaTxt = txtNroVenta.getText().trim();
        Integer nroVenta = null;
 
        if (!nroVentaTxt.isEmpty()) {
            try { nroVenta = Integer.parseInt(nroVentaTxt); } catch (Exception ignored) {}
        }
 
        if (cliente.isEmpty() && nroVenta == null) {
            JOptionPane.showMessageDialog(this, 
                "Ingrese al menos un filtro: cliente o número de venta.");
            return;
        }
 
        StringBuilder sql = new StringBuilder("""
            SELECT pc.id_pago, pc.id_venta,
                   COALESCE(c.nombre, 'OCASIONAL') AS cliente,
                   pc.fecha_pago, pc.monto_pagado, pc.tipo_pago,
                   pc.registrado_por, pc.observacion
              FROM pagos_credito pc
              JOIN ventas v ON v.id_venta = pc.id_venta
              LEFT JOIN clientes c ON c.id_cliente = v.id_cliente
             WHERE 1=1
        """);
 
        java.util.List<Object> params = new java.util.ArrayList<>();
 
        if (nroVenta != null) {
            sql.append(" AND pc.id_venta = ? ");
            params.add(nroVenta);
        }
 
        if (!cliente.isEmpty() && !cliente.equalsIgnoreCase("TODOS")) {
            if (idClienteFiltro > 0) {
                sql.append(" AND v.id_cliente = ? ");
                params.add(idClienteFiltro);
            } else {
                sql.append(" AND UPPER(c.nombre) = UPPER(?) ");
                params.add(cliente);
            }
        }
 
        sql.append(" ORDER BY pc.fecha_pago ASC ");
 
        try (java.sql.Connection con = Modelo.Conexion.getConnection();
             java.sql.PreparedStatement ps = con.prepareStatement(sql.toString())) {
 
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
 
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    java.sql.Timestamp ts = rs.getTimestamp("fecha_pago");
                    modeloPagos.addRow(new Object[]{
                        rs.getInt("id_pago"),
                        rs.getInt("id_venta"),
                        rs.getString("cliente"),
                        ts != null ? ts.toLocalDateTime() : null,
                        rs.getDouble("monto_pagado"),
                        rs.getString("tipo_pago"),
                        rs.getString("registrado_por"),
                        rs.getString("observacion") != null ? rs.getString("observacion") : ""
                    });
                }
            }
 
            lblResultados.setText("Total pagos: " + modeloPagos.getRowCount());
 
            // Mostrar total pagado
            double totalPagado = 0;
            for (int i = 0; i < modeloPagos.getRowCount(); i++)
                totalPagado += (double) modeloPagos.getValueAt(i, 4);
            lblTotalPagado.setText("Total pagado: " + GsFormatter.format((long) totalPagado) + " Gs");
 
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
 
    private void buscarCliente() {
        String texto = txtCliente.getText().trim();
        if (texto.isEmpty() || texto.equalsIgnoreCase("TODOS")) {
            idClienteFiltro = 0;
            cargarPagos();
            return;
        }

        Modelo.ClientesDAO cliDAO = new Modelo.ClientesDAO();
        java.util.List<Modelo.Clientes> lista = cliDAO.buscarPorNombreOId(texto);

        if (lista == null || lista.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cliente no encontrado.");
            return;
        }
        if (lista.size() == 1) {
            idClienteFiltro = lista.get(0).getId_cliente();
            txtCliente.setText(lista.get(0).getNombre());
            cargarPagos();
        } else {
            DialogSelecionarCliente dlg = new DialogSelecionarCliente(
                (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this), true);
            dlg.cargarClientes(lista);
            dlg.setVisible(true);
            if (dlg.isSeleccionRealizada() && dlg.getClienteSeleccionado() != null) {
                idClienteFiltro = dlg.getClienteSeleccionado().getId_cliente();
                txtCliente.setText(dlg.getClienteSeleccionado().getNombre());
                cargarPagos();
            }
        }
    }
 
    private void limpiar() {
        txtCliente.setText("TODOS");
        txtNroVenta.setText("TODOS");
        modeloPagos.setRowCount(0);
        lblResultados.setText("Total pagos: 0");
        lblTotalPagado.setText("Total pagado: 0 Gs");
        idClienteFiltro = 0;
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
            Util.TableMaximizeUtil.ajustar(pnlTabla, jScrollPane1, tblPagos));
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
        jLabel6 = new javax.swing.JLabel();
        txtCliente = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtNroVenta = new javax.swing.JTextField();
        lblResultados = new javax.swing.JLabel();
        lblTotalPagado = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        btnBuscar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        btnExportarExcel = new javax.swing.JButton();
        btnExportarPdf = new javax.swing.JButton();
        pnlTabla = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPagos = new javax.swing.JTable();

        setClosable(true);
        setMaximizable(true);
        setTitle("HISTORIAL DE PAGOS");
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel6.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel6.setText("CLIENTE:");
        jPanel1.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, 20));

        txtCliente.setFont(new java.awt.Font("Inter", 1, 13)); // NOI18N
        txtCliente.setText("TODOS");
        txtCliente.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtClienteKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtClienteKeyReleased(evt);
            }
        });
        jPanel1.add(txtCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 10, 130, 20));

        jLabel4.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel4.setText("NRO. VENTA:");
        jPanel1.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 10, -1, 20));

        txtNroVenta.setFont(new java.awt.Font("Inter", 1, 13)); // NOI18N
        txtNroVenta.setText("TODOS");
        txtNroVenta.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtNroVentaKeyPressed(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtNroVentaKeyTyped(evt);
            }
        });
        jPanel1.add(txtNroVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 10, 80, 20));

        lblResultados.setText("Total Pagos: 0 ");
        jPanel1.add(lblResultados, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 10, -1, -1));

        lblTotalPagado.setText("Total Pagado: 0 Gs");
        jPanel1.add(lblTotalPagado, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 70, -1, -1));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 620, 100));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnBuscar.setText("BUSCAR");
        btnBuscar.addActionListener(this::btnBuscarActionPerformed);
        jPanel2.add(btnBuscar, new org.netbeans.lib.awtextra.AbsoluteConstraints(62, 50, 170, 40));

        btnLimpiar.setText("LIMPIAR");
        btnLimpiar.addActionListener(this::btnLimpiarActionPerformed);
        jPanel2.add(btnLimpiar, new org.netbeans.lib.awtextra.AbsoluteConstraints(62, 8, 170, 35));

        btnExportarExcel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/xlsx.png"))); // NOI18N
        btnExportarExcel.addActionListener(this::btnExportarExcelActionPerformed);
        jPanel2.add(btnExportarExcel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 8, 40, 40));

        btnExportarPdf.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/archivo-pdf.png"))); // NOI18N
        btnExportarPdf.addActionListener(this::btnExportarPdfActionPerformed);
        jPanel2.add(btnExportarPdf, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 53, 40, 40));

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 10, 240, 100));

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

        pnlTabla.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 870, 390));

        getContentPane().add(pnlTabla, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 120, 870, 390));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnExportarExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarExcelActionPerformed
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("Historial de Pagos.xlsx"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".xlsx")) ruta += ".xlsx";

            try {
                ExportadorExcel.exportar(tblPagos, ruta);
                JOptionPane.showMessageDialog(this, "Excel creado exitosamente");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnExportarExcelActionPerformed

    private void btnExportarPdfActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarPdfActionPerformed
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("Historial de Pagos.pdf"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".pdf")) ruta += ".pdf";

            try {
                ExportadorPDF.exportar(tblPagos, ruta, "LISTA DE PAGOS");
                JOptionPane.showMessageDialog(this, "PDF creado exitosamente");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnExportarPdfActionPerformed

    private void txtClienteKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtClienteKeyPressed
        if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) buscarCliente();
    }//GEN-LAST:event_txtClienteKeyPressed

    private void txtClienteKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtClienteKeyReleased
        txtCliente.setText(txtCliente.getText().toUpperCase());
    }//GEN-LAST:event_txtClienteKeyReleased

    private void txtNroVentaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNroVentaKeyPressed
        if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) cargarPagos();
    }//GEN-LAST:event_txtNroVentaKeyPressed

    private void txtNroVentaKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNroVentaKeyTyped
        if (!Character.isDigit(evt.getKeyChar()) && evt.getKeyChar() != java.awt.event.KeyEvent.VK_BACK_SPACE) evt.consume();
    }//GEN-LAST:event_txtNroVentaKeyTyped

    private void btnBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarActionPerformed
        cargarPagos();
    }//GEN-LAST:event_btnBuscarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiar();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnExportarExcel;
    private javax.swing.JButton btnExportarPdf;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblResultados;
    private javax.swing.JLabel lblTotalPagado;
    private javax.swing.JPanel pnlTabla;
    private javax.swing.JTable tblPagos;
    private javax.swing.JTextField txtCliente;
    private javax.swing.JTextField txtNroVenta;
    // End of variables declaration//GEN-END:variables
}