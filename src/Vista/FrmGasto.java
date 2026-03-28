package Vista;
 
import Modelo.CajaDAO;
import Modelo.CajaDAO.GastoRow;
import Modelo.SesionUsuario;
import Util.ExportadorExcel;
import Util.ExportadorPDF;
import Util.GsFormatter;
import Util.ResizeUtil;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.KeyEvent;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
 
public class FrmGasto extends javax.swing.JInternalFrame {
 
    private final CajaDAO cajaDAO = new CajaDAO();
    private DefaultTableModel modeloGastos;
 
    public FrmGasto() {
        initComponents();
        setSize(new Dimension(900, 580));
        inicializarTabla();
        aplicarListenerRecursivo(this);
        ResizeUtil.hacerResponsive(this);
 
        // Solo números en monto
        txtMonto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent e) {
                if (!Character.isDigit(e.getKeyChar()) &&
                    e.getKeyChar() != java.awt.event.KeyEvent.VK_BACK_SPACE) e.consume();
            }
            public void keyReleased(java.awt.event.KeyEvent e) {
                txtMonto.setText(GsFormatter.formatTextoNumerico(txtMonto.getText()));
            }
        });
 
        txtCategoria.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent e) {
                txtCategoria.setText(txtCategoria.getText().toUpperCase());
            }
        });
 
        btnRegistrar.addActionListener(e -> registrarGasto());
 
        // Verificar caja y cargar historial
        verificarCaja();
        cargarHistorial();
    }
 
    private void verificarCaja() {
        boolean cajaAbierta = cajaDAO.hayCajaAbierta();
        btnRegistrar.setEnabled(cajaAbierta);
        txtCategoria.setEnabled(cajaAbierta);
        txtDescripcion.setEnabled(cajaAbierta);
        txtMonto.setEnabled(cajaAbierta);
 
        if (!cajaAbierta) {
            lblEstadoCaja.setText("⚠ No hay caja abierta — no se pueden registrar gastos");
            lblEstadoCaja.setForeground(Color.RED);
        } else {
            double saldo = cajaDAO.getSaldoActual();
            lblEstadoCaja.setText("Saldo actual en caja: " + GsFormatter.format((long) saldo) + " Gs");
            lblEstadoCaja.setForeground(new Color(0, 130, 0));
        }
    }
 
    private void inicializarTabla() {
        modeloGastos = new DefaultTableModel(
            new Object[][]{},
            new String[]{"ID", "FECHA", "CATEGORÍA", "DESCRIPCIÓN", "MONTO", "USUARIO"}
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblGastos.setModel(modeloGastos);
 
        // Ocultar ID
        tblGastos.getColumnModel().getColumn(0).setMinWidth(0);
        tblGastos.getColumnModel().getColumn(0).setMaxWidth(0);
 
        tblGastos.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                if (value instanceof java.time.LocalDateTime)
                    value = ((java.time.LocalDateTime) value)
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                if (value instanceof Double)
                    value = GsFormatter.format(((Double) value).longValue()) + " Gs";
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                setBackground(isSelected ? table.getSelectionBackground() : new Color(255, 240, 240));
                setForeground(isSelected ? table.getSelectionForeground() : Color.BLACK);
                return this;
            }
        });
        tblGastos.setRowHeight(26);
        tblGastos.setAutoCreateRowSorter(true);
    }
 
    private void cargarHistorial() {
        modeloGastos.setRowCount(0);
        double totalGastos = 0;
 
        List<GastoRow> lista = cajaDAO.getGastosActuales();
        for (GastoRow g : lista) {
            modeloGastos.addRow(new Object[]{
                g.idGasto, g.fecha, g.categoria,
                g.descripcion, g.monto, g.usuario
            });
            totalGastos += g.monto;
        }
        lblTotalGastos.setText("Total gastos: " + GsFormatter.format((long) totalGastos) + " Gs");
    }
 
    private void registrarGasto() {
        String categoria = txtCategoria.getText().trim();
        String descripcion = txtDescripcion.getText().trim();
        String montoTxt = txtMonto.getText().replace(".", "").trim();

        if (categoria.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese la categoría del gasto.");
            txtCategoria.requestFocus();
            return;
        }
        if (montoTxt.isEmpty() || montoTxt.equals("0")) {
            JOptionPane.showMessageDialog(this, "Ingrese un monto válido.");
            txtMonto.requestFocus();
            return;
        }

        double monto;
        try {
            monto = Double.parseDouble(montoTxt);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Monto inválido.");
            return;
        }

        // Verificar saldo suficiente en caja (solo si es efectivo, pero verificamos igual)
        double saldo = cajaDAO.getSaldoActual();

        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Registrar gasto?\n\n" +
            "Categoría:   " + categoria + "\n" +
            "Descripción: " + (descripcion.isEmpty() ? "-" : descripcion) + "\n" +
            "Monto:       " + GsFormatter.format((long) monto) + " Gs",
            "Confirmar Gasto", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        int idUsuario = SesionUsuario.getUsuarioActual() != null
            ? SesionUsuario.getUsuarioActual().getId_usuario() : 0;

        // Pedir tipo de pago
        JComboBox<String> cmbTipo = new JComboBox<>(new String[]{"EFECTIVO", "TRANSFERENCIA"});
        int confirmTipo = JOptionPane.showConfirmDialog(this,
            new Object[]{"¿Cómo se realiza el pago?", cmbTipo},
            "Tipo de Pago", JOptionPane.OK_CANCEL_OPTION);
        if (confirmTipo != JOptionPane.OK_OPTION) return;

        String tipoPago = cmbTipo.getSelectedItem().toString();

        // Si efectivo, verificar saldo suficiente en caja
        if ("EFECTIVO".equals(tipoPago) && monto > saldo) {
            JOptionPane.showMessageDialog(this,
                "Saldo insuficiente en caja.\n" +
                "Saldo actual: " + GsFormatter.format((long) saldo) + " Gs\n" +
                "Monto gasto:  " + GsFormatter.format((long) monto) + " Gs",
                "Saldo insuficiente", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Si transferencia, pedir cuenta bancaria
        CajaDAO.CuentaBancoRow cuentaSeleccionada = null;
        if ("TRANSFERENCIA".equals(tipoPago)) {
            java.util.List<CajaDAO.CuentaBancoRow> cuentas = cajaDAO.getCuentasBanco();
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

        // Registrar según tipo de pago
        boolean exito;
        if ("EFECTIVO".equals(tipoPago)) {
            exito = cajaDAO.registrarGasto(categoria, descripcion, monto, idUsuario);
        } else {
            exito = cajaDAO.registrarGastoBanco(categoria, descripcion, monto,
                idUsuario, cuentaSeleccionada.idCuenta);
        }

        if (exito) {
            JOptionPane.showMessageDialog(this,
                "Gasto registrado correctamente.",
                "Gasto Registrado", JOptionPane.INFORMATION_MESSAGE);
            txtCategoria.setText("");
            txtDescripcion.setText("");
            txtMonto.setText("0");
            verificarCaja();
            cargarHistorial();
        } else {
            JOptionPane.showMessageDialog(this, "Error al registrar el gasto.", "Error",
                JOptionPane.ERROR_MESSAGE);
        }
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
            Util.TableMaximizeUtil.ajustar(pnlTabla, jScrollPane1, tblGastos));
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
        tblGastos = new javax.swing.JTable();
        pnlInfo = new javax.swing.JPanel();
        lblEstadoCaja = new javax.swing.JLabel();
        btnExportarExcel = new javax.swing.JButton();
        btnExportarPdf = new javax.swing.JButton();
        lblTotalGastos = new javax.swing.JLabel();
        pnlRegistrar = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtCategoria = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        txtDescripcion = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtMonto = new javax.swing.JTextField();
        btnRegistrar = new javax.swing.JButton();

        setClosable(true);
        setMaximizable(true);
        setTitle("REGISTRAR GASTO");
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlTabla.setBackground(new java.awt.Color(255, 255, 255));
        pnlTabla.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlTabla.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblGastos.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tblGastos);

        pnlTabla.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 870, 370));

        getContentPane().add(pnlTabla, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 170, 870, 370));

        pnlInfo.setBackground(new java.awt.Color(255, 255, 255));
        pnlInfo.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlInfo.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblEstadoCaja.setFont(new java.awt.Font("Inter", 1, 13)); // NOI18N
        lblEstadoCaja.setText("ESTADO DE CAJA");
        pnlInfo.add(lblEstadoCaja, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 500, -1));

        btnExportarExcel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/xlsx.png"))); // NOI18N
        btnExportarExcel.addActionListener(this::btnExportarExcelActionPerformed);
        pnlInfo.add(btnExportarExcel, new org.netbeans.lib.awtextra.AbsoluteConstraints(800, 10, 40, 30));

        btnExportarPdf.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/archivo-pdf.png"))); // NOI18N
        btnExportarPdf.addActionListener(this::btnExportarPdfActionPerformed);
        pnlInfo.add(btnExportarPdf, new org.netbeans.lib.awtextra.AbsoluteConstraints(750, 10, 40, 30));

        lblTotalGastos.setFont(new java.awt.Font("Inter", 1, 13)); // NOI18N
        lblTotalGastos.setText("Total gastos: 0 Gs");
        pnlInfo.add(lblTotalGastos, new org.netbeans.lib.awtextra.AbsoluteConstraints(520, 10, -1, -1));

        getContentPane().add(pnlInfo, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 110, 870, 50));

        pnlRegistrar.setBackground(new java.awt.Color(255, 255, 255));
        pnlRegistrar.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlRegistrar.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setText("DESCRIPCION:");
        pnlRegistrar.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 12, -1, -1));

        txtCategoria.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtCategoriaKeyPressed(evt);
            }
        });
        pnlRegistrar.add(txtCategoria, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 8, 180, -1));

        jLabel2.setText("CATEGORIA:");
        pnlRegistrar.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 12, -1, -1));

        jLabel3.setText("CATEGORIA:");
        pnlRegistrar.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 12, -1, -1));

        txtDescripcion.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtDescripcionKeyPressed(evt);
            }
        });
        pnlRegistrar.add(txtDescripcion, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 8, 250, 28));

        jLabel4.setText("MONTO:");
        pnlRegistrar.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, -1, -1));

        txtMonto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtMontoKeyPressed(evt);
            }
        });
        pnlRegistrar.add(txtMonto, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 46, 180, -1));

        btnRegistrar.setText("REGISTRAR GASTO");
        btnRegistrar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                btnRegistrarKeyPressed(evt);
            }
        });
        pnlRegistrar.add(btnRegistrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(660, 44, 200, 36));

        getContentPane().add(pnlRegistrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 870, 90));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnExportarExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarExcelActionPerformed
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("Gastos.xlsx"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".xlsx")) ruta += ".xlsx";

            try {
                ExportadorExcel.exportar(tblGastos, ruta);
                JOptionPane.showMessageDialog(this, "Excel creado exitosamente");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnExportarExcelActionPerformed

    private void btnExportarPdfActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarPdfActionPerformed
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("Gastos.pdf"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".pdf")) ruta += ".pdf";

            try {
                ExportadorPDF.exportar(tblGastos, ruta, "LISTA DE GASTOS");
                JOptionPane.showMessageDialog(this, "PDF creado exitosamente");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnExportarPdfActionPerformed

    private void txtCategoriaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCategoriaKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtCategoria.transferFocus();
        }
    }//GEN-LAST:event_txtCategoriaKeyPressed

    private void txtDescripcionKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescripcionKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtDescripcion.transferFocus();
        }
    }//GEN-LAST:event_txtDescripcionKeyPressed

    private void txtMontoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtMontoKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            btnRegistrar.requestFocus();
        }
    }//GEN-LAST:event_txtMontoKeyPressed

    private void btnRegistrarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_btnRegistrarKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            btnRegistrar.doClick();
        }
    }//GEN-LAST:event_btnRegistrarKeyPressed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnExportarExcel;
    private javax.swing.JButton btnExportarPdf;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblEstadoCaja;
    private javax.swing.JLabel lblTotalGastos;
    private javax.swing.JPanel pnlInfo;
    private javax.swing.JPanel pnlRegistrar;
    private javax.swing.JPanel pnlTabla;
    private javax.swing.JTable tblGastos;
    private javax.swing.JTextField txtCategoria;
    private javax.swing.JTextField txtDescripcion;
    private javax.swing.JTextField txtMonto;
    // End of variables declaration//GEN-END:variables
}
