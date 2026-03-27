package Vista;
 
import Modelo.CajaDAO;
import Modelo.CajaDAO.CuentaBancoRow;
import Util.ExportadorExcel;
import Util.ExportadorPDF;
import Util.GsFormatter;
import Util.ResizeUtil;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import com.toedter.calendar.JDateChooser;
 
public class FrmBanco extends javax.swing.JInternalFrame {
 
    private final CajaDAO cajaDAO = new CajaDAO();
    private DefaultTableModel modeloCuentas;
 
    public FrmBanco() {
        initComponents();
        setSize(new Dimension(800, 500));
        inicializarTabla();
        cargarCuentas();
        aplicarListenerRecursivo(this);
        ResizeUtil.hacerResponsive(this);
 
        btnNuevaCuenta.addActionListener(e -> nuevaCuenta());
        btnRefrescar.addActionListener(e -> cargarCuentas());
        btnDesactivar.addActionListener(e -> desactivarCuenta());
 
        tblCuentas.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) verMovimientos();
            }
        });
        
        tblCuentas.getSelectionModel().addListSelectionListener(e -> {
            int fila = tblCuentas.getSelectedRow();
            if (fila < 0) return;
            // Verificar si está activa para cambiar el texto del botón
            String sqlEstado = "SELECT activo FROM cuentas_banco WHERE id_cuenta = ?";
            try (java.sql.Connection con = Modelo.Conexion.getConnection();
                 java.sql.PreparedStatement ps = con.prepareStatement(sqlEstado)) {
                int modelRow = tblCuentas.convertRowIndexToModel(fila);
                ps.setInt(1, (int) modeloCuentas.getValueAt(modelRow, 0));
                try (java.sql.ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        boolean activa = rs.getBoolean("activo");
                        btnDesactivar.setText(activa ? "DESACTIVAR CUENTA" : "ACTIVAR CUENTA");
                        btnDesactivar.setBackground(activa ? new Color(180, 0, 0) : new Color(0, 150, 0));
                    }
                }
            } catch (Exception ex) { ex.printStackTrace(); }
        });
    }
 
    private void inicializarTabla() {
        modeloCuentas = new DefaultTableModel(
            new Object[][]{},
            new String[]{"ID", "BANCO", "NRO CUENTA", "TIPO", "TITULAR", "SALDO ACTUAL", "ACTIVO"}
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblCuentas.setModel(modeloCuentas);
 
        // Ocultar columna ID
        tblCuentas.getColumnModel().getColumn(0).setMinWidth(0);
        tblCuentas.getColumnModel().getColumn(0).setMaxWidth(0);
 
        tblCuentas.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                if (value instanceof Double)
                    value = GsFormatter.format(((Double) value).longValue()) + " Gs";
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
                setForeground(isSelected ? table.getSelectionForeground() : Color.BLACK);
                // Saldo en verde
                if (col == 5 && !isSelected)
                    setForeground(new Color(0, 130, 0));
              
                Object activo = table.getModel().getValueAt(row, 6);
                if (Boolean.FALSE.equals(activo)) {
                    setBackground(new Color(220, 220, 220));
                    setForeground(Color.GRAY);
                }
                return this;
            }
        });
        tblCuentas.setRowHeight(28);
        tblCuentas.setFont(new java.awt.Font("Inter", java.awt.Font.PLAIN, 13));
    }
 
    private void cargarCuentas() {
        modeloCuentas.setRowCount(0);
        List<CuentaBancoRow> cuentas = cajaDAO.getCuentasBanco(false);
        double totalGeneral = 0;
        for (CuentaBancoRow c : cuentas) {
            double saldo = cajaDAO.getSaldoCuenta(c.idCuenta);
            totalGeneral += saldo;
            modeloCuentas.addRow(new Object[]{
                c.idCuenta, c.banco, c.numeroCuenta,
                c.tipoCuenta, c.titular, saldo
            });
        }
        lblTotalBanco.setText("TOTAL EN BANCOS: " + GsFormatter.format((long) totalGeneral) + " Gs");
    }
 
    private void verMovimientos() {
        int fila = tblCuentas.getSelectedRow();
        if (fila < 0) return;
        int modelRow = tblCuentas.convertRowIndexToModel(fila);
        int idCuenta = (int) modeloCuentas.getValueAt(modelRow, 0);
        String banco = modeloCuentas.getValueAt(modelRow, 1).toString();
        String nroCuenta = modeloCuentas.getValueAt(modelRow, 2).toString();
 
        DialogMovimientosBanco dlg = new DialogMovimientosBanco(
            (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this),
            true, idCuenta, banco + " - " + nroCuenta);
        dlg.setVisible(true);
        cargarCuentas(); // Refrescar saldos al cerrar
    }
 
    private void nuevaCuenta() {
        DialogNuevaCuenta dlg = new DialogNuevaCuenta(
            (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this), true);
        dlg.setVisible(true);
        if (dlg.isGuardado()) cargarCuentas();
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
            Util.TableMaximizeUtil.ajustar(pnlTabla, jScrollPane1, tblCuentas));
    }

    private void desactivarCuenta() {
        int fila = tblCuentas.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una cuenta.");
            return;
        }
        int modelRow = tblCuentas.convertRowIndexToModel(fila);
        int idCuenta = (int) modeloCuentas.getValueAt(modelRow, 0);
        String banco = modeloCuentas.getValueAt(modelRow, 1).toString();

        // Verificar estado actual
        boolean estaActiva = false;
        String sqlEstado = "SELECT activo FROM cuentas_banco WHERE id_cuenta = ?";
        try (java.sql.Connection con = Modelo.Conexion.getConnection();
             java.sql.PreparedStatement ps = con.prepareStatement(sqlEstado)) {
            ps.setInt(1, idCuenta);
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                if (rs.next()) estaActiva = rs.getBoolean("activo");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            return;
        }

        String accion = estaActiva ? "desactivar" : "activar";
        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Desea " + accion + " la cuenta de " + banco + "?",
            "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        String sqlUpdate = "UPDATE cuentas_banco SET activo = ? WHERE id_cuenta = ?";
        try (java.sql.Connection con = Modelo.Conexion.getConnection();
             java.sql.PreparedStatement ps = con.prepareStatement(sqlUpdate)) {
            ps.setBoolean(1, !estaActiva);
            ps.setInt(2, idCuenta);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this,
                "Cuenta " + (estaActiva ? "desactivada" : "activada") + " correctamente.");
            cargarCuentas();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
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
        tblCuentas = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        btnNuevaCuenta = new javax.swing.JButton();
        btnRefrescar = new javax.swing.JButton();
        btnDesactivar = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        lblTotalBanco = new javax.swing.JLabel();

        setClosable(true);
        setMaximizable(true);
        setTitle("BANCOS");
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlTabla.setBackground(new java.awt.Color(255, 255, 255));
        pnlTabla.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlTabla.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblCuentas.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tblCuentas);

        pnlTabla.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 770, 380));

        getContentPane().add(pnlTabla, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 80, 770, 380));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnNuevaCuenta.setText("NUEVA  CUENTA");
        btnNuevaCuenta.addActionListener(this::btnNuevaCuentaActionPerformed);
        jPanel2.add(btnNuevaCuenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 150, 40));

        btnRefrescar.setText("REFRESCAR");
        jPanel2.add(btnRefrescar, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 10, 150, 40));

        btnDesactivar.setBackground(new java.awt.Color(255, 102, 102));
        btnDesactivar.setText("DESACTIVAR");
        jPanel2.add(btnDesactivar, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 10, 50, 40));

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 10, 390, 60));

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTotalBanco.setText("Total  en  bancos");
        jPanel3.add(lblTotalBanco, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        getContentPane().add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 370, 60));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnNuevaCuentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevaCuentaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnNuevaCuentaActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDesactivar;
    private javax.swing.JButton btnNuevaCuenta;
    private javax.swing.JButton btnRefrescar;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblTotalBanco;
    private javax.swing.JPanel pnlTabla;
    private javax.swing.JTable tblCuentas;
    // End of variables declaration//GEN-END:variables

    // =====================================================
    // DIALOG MOVIMIENTOS
    // =====================================================
    public static class DialogMovimientosBanco extends JDialog {
 
        private final CajaDAO cajaDAO = new CajaDAO();
        private DefaultTableModel modeloMov;
        private final int idCuenta;
        private JDateChooser dcDesde, dcHasta;
        private JTable tblMovimientos;
        private JScrollPane scrollMov;
        private JLabel lblSaldo;
        private JPanel pnlTabla;
 
        public DialogMovimientosBanco(java.awt.Frame parent, boolean modal,
                                       int idCuenta, String tituloCuenta) {
            super(parent, "Movimientos — " + tituloCuenta, modal);
            this.idCuenta = idCuenta;
            setSize(880, 565);
            setLocationRelativeTo(parent);
            setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
 
            // Filtros
            JPanel pnlFiltros = new JPanel(new org.netbeans.lib.awtextra.AbsoluteLayout());
            pnlFiltros.setBackground(Color.WHITE);
            pnlFiltros.setBorder(javax.swing.BorderFactory.createLineBorder(Color.BLACK));
 
            JLabel lblDesde = new JLabel("DESDE:");
            lblDesde.setFont(new java.awt.Font("Adwaita Sans", java.awt.Font.BOLD, 14));
            pnlFiltros.add(lblDesde, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 12, -1, -1));
            dcDesde = new JDateChooser();
            dcDesde.setDate(new java.util.Date());
            pnlFiltros.add(dcDesde, new org.netbeans.lib.awtextra.AbsoluteConstraints(75, 8, 150, 25));
 
            JLabel lblHasta = new JLabel("HASTA:");
            lblHasta.setFont(new java.awt.Font("Adwaita Sans", java.awt.Font.BOLD, 14));
            pnlFiltros.add(lblHasta, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 12, -1, -1));
            dcHasta = new JDateChooser();
            dcHasta.setDate(new java.util.Date());
            pnlFiltros.add(dcHasta, new org.netbeans.lib.awtextra.AbsoluteConstraints(305, 8, 150, 25));
            ((JTextField) dcDesde.getDateEditor().getUiComponent()).setEditable(false);
            ((JTextField) dcHasta.getDateEditor().getUiComponent()).setEditable(false);
 
            JButton btnFiltrar = new JButton("FILTRAR");
            btnFiltrar.setBackground(new Color(0, 120, 215));
            btnFiltrar.setForeground(Color.WHITE);
            btnFiltrar.addActionListener(e -> cargarMovimientos());
            pnlFiltros.add(btnFiltrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 6, 100, 30));
 
            JButton btnTodos = new JButton("TODOS");
            btnTodos.addActionListener(e -> { dcDesde.setDate(null); dcHasta.setDate(null); cargarMovimientos(); });
            pnlFiltros.add(btnTodos, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 6, 90, 30));
 
            JButton btnPdf = new JButton();
            try { btnPdf.setIcon(new ImageIcon(getClass().getResource("/Img/archivo-pdf.png"))); }
            catch (Exception e) { btnPdf.setText("PDF"); }
            btnPdf.addActionListener(e -> exportarPdf());
            pnlFiltros.add(btnPdf, new org.netbeans.lib.awtextra.AbsoluteConstraints(680, 6, 40, 30));
 
            JButton btnExcel = new JButton();
            try { btnExcel.setIcon(new ImageIcon(getClass().getResource("/Img/xlsx.png"))); }
            catch (Exception e) { btnExcel.setText("XLS"); }
            btnExcel.addActionListener(e -> exportarExcel());
            pnlFiltros.add(btnExcel, new org.netbeans.lib.awtextra.AbsoluteConstraints(730, 6, 40, 30));
 
            add(pnlFiltros, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 860, 50));
 
            // Saldo
            lblSaldo = new JLabel("Saldo actual: calculando...");
            lblSaldo.setFont(new java.awt.Font("Inter", java.awt.Font.BOLD, 15));
            lblSaldo.setForeground(new Color(0, 130, 0));
            add(lblSaldo, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 68, -1, -1));
 
            // Tabla
            pnlTabla = new JPanel(new org.netbeans.lib.awtextra.AbsoluteLayout());
            pnlTabla.setBackground(Color.WHITE);
            pnlTabla.setBorder(javax.swing.BorderFactory.createLineBorder(Color.BLACK));
 
            modeloMov = new DefaultTableModel(
                new Object[][]{},
                new String[]{"FECHA", "TIPO", "CONCEPTO", "DESCRIPCION", "MONTO", "SALDO ACUM."}
            ) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
            tblMovimientos = new JTable(modeloMov);
            tblMovimientos.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value,
                        boolean isSelected, boolean hasFocus, int row, int col) {
                    if (value instanceof LocalDateTime)
                        value = ((LocalDateTime) value)
                            .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                    if (value instanceof Double)
                        value = GsFormatter.format(((Double) value).longValue()) + " Gs";
                    super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                    Object tipo = table.getModel().getValueAt(row, 1);
                    if ("INGRESO".equals(tipo)) {
                        setBackground(isSelected ? table.getSelectionBackground() : new Color(220, 255, 220));
                    } else {
                        setBackground(isSelected ? table.getSelectionBackground() : new Color(255, 220, 220));
                    }
                    setForeground(isSelected ? table.getSelectionForeground() : Color.BLACK);
                    return this;
                }
            });
            tblMovimientos.setAutoCreateRowSorter(true);
 
            scrollMov = new JScrollPane(tblMovimientos);
            pnlTabla.add(scrollMov, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 860, 430));
            add(pnlTabla, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 95, 860, 430));
 
            cargarMovimientos();
        }
 
        private void cargarMovimientos() {
            modeloMov.setRowCount(0);
 
            LocalDate desde = dcDesde.getDate() != null
                ? dcDesde.getDate().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate() : null;
            LocalDate hasta = dcHasta.getDate() != null
                ? dcHasta.getDate().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate() : null;
 
            StringBuilder sql = new StringBuilder("""
                SELECT m.fecha, m.tipo, m.concepto, m.descripcion, m.monto,
                       SUM(CASE WHEN m.tipo = 'INGRESO' THEN m.monto ELSE -m.monto END)
                           OVER (ORDER BY m.fecha, m.id_movimiento) AS saldo_acum
                  FROM movimientos_banco m
                 WHERE m.id_cuenta = ?
            """);
 
            java.util.List<Object> params = new java.util.ArrayList<>();
            params.add(idCuenta);
 
            if (desde != null) {
                sql.append(" AND m.fecha::date >= ? ");
                params.add(java.sql.Date.valueOf(desde));
            }
            if (hasta != null) {
                sql.append(" AND m.fecha::date <= ? ");
                params.add(java.sql.Date.valueOf(hasta));
            }
            sql.append(" ORDER BY m.fecha ASC ");
 
            try (java.sql.Connection con = Modelo.Conexion.getConnection();
                 java.sql.PreparedStatement ps = con.prepareStatement(sql.toString())) {
                for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
                try (java.sql.ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        java.sql.Timestamp ts = rs.getTimestamp("fecha");
                        modeloMov.addRow(new Object[]{
                            ts != null ? ts.toLocalDateTime() : null,
                            rs.getString("tipo"),
                            rs.getString("concepto"),
                            rs.getString("descripcion") != null ? rs.getString("descripcion") : "",
                            rs.getDouble("monto"),
                            rs.getDouble("saldo_acum")
                        });
                    }
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
                e.printStackTrace();
            }
 
            // Actualizar saldo actual
            double saldo = cajaDAO.getSaldoCuenta(idCuenta);
            lblSaldo.setText("Saldo actual: " + GsFormatter.format((long) saldo) + " Gs");
        }
 
        private void exportarPdf() {
            if (modeloMov.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "No hay datos para exportar.");
                return;
            }
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new java.io.File("Movimientos.pdf"));
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                String ruta = chooser.getSelectedFile().getAbsolutePath();
                if (!ruta.endsWith(".pdf")) ruta += ".pdf";
                try {
                    ExportadorPDF.exportar(tblMovimientos, ruta, "MOVIMIENTOS BANCARIOS");
                    JOptionPane.showMessageDialog(this, "PDF exportado correctamente.");
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
                }
            }
        }
 
        private void exportarExcel() {
            if (modeloMov.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "No hay datos para exportar.");
                return;
            }
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new java.io.File("Movimientos.xlsx"));
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                String ruta = chooser.getSelectedFile().getAbsolutePath();
                if (!ruta.endsWith(".xlsx")) ruta += ".xlsx";
                try {
                    ExportadorExcel.exportar(tblMovimientos, ruta);
                    JOptionPane.showMessageDialog(this, "Excel exportado correctamente.");
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
                }
            }
        }
    }
 
 
    // =====================================================
    // DIALOG NUEVA CUENTA
    // =====================================================
    public static class DialogNuevaCuenta extends JDialog {
 
        private final CajaDAO cajaDAO = new CajaDAO();
        private boolean guardado = false;
        private JTextField txtBanco, txtNroCuenta, txtTitular, txtSaldoInicial;
        private JComboBox<String> cmbTipo;
 
        public DialogNuevaCuenta(java.awt.Frame parent, boolean modal) {
            super(parent, "Nueva Cuenta Bancaria", modal);
            setSize(420, 340);
            setLocationRelativeTo(parent);
            setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
            getContentPane().setBackground(Color.WHITE);
 
            // Campos
            agregarLabel("BANCO:", 20, 20);
            txtBanco = new JTextField();
            add(txtBanco, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 17, 230, 28));
 
            agregarLabel("NRO. CUENTA:", 20, 60);
            txtNroCuenta = new JTextField();
            add(txtNroCuenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 57, 230, 28));
            
            txtNroCuenta.addKeyListener(new java.awt.event.KeyAdapter() {
                @Override
                public void keyTyped(java.awt.event.KeyEvent e) {
                    if (!Character.isDigit(e.getKeyChar()) && 
                        e.getKeyChar() != java.awt.event.KeyEvent.VK_BACK_SPACE) e.consume();
                }
            });
 
            agregarLabel("TIPO:", 20, 100);
            cmbTipo = new JComboBox<>(new String[]{"CORRIENTE", "AHORRO", "BILLETERA", "OTRO"});
            add(cmbTipo, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 97, 230, 28));
 
            agregarLabel("TITULAR:", 20, 140);
            txtTitular = new JTextField();
            add(txtTitular, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 137, 230, 28));
 
            agregarLabel("SALDO INICIAL:", 20, 180);
            txtSaldoInicial = new JTextField("0");
            txtSaldoInicial.addKeyListener(new java.awt.event.KeyAdapter() {
                public void keyTyped(java.awt.event.KeyEvent e) {
                    if (!GsFormatter.esDigito(e.getKeyChar())) e.consume();
                }
                public void keyReleased(java.awt.event.KeyEvent e) {
                    txtSaldoInicial.setText(GsFormatter.formatTextoNumerico(txtSaldoInicial.getText()));
                }
            });
            add(txtSaldoInicial, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 177, 230, 28));
 
            // Botones
            JButton btnGuardar = new JButton("GUARDAR");
            btnGuardar.setBackground(new Color(0, 150, 0));
            btnGuardar.setForeground(Color.WHITE);
            btnGuardar.setFont(new java.awt.Font("Inter", java.awt.Font.BOLD, 13));
            btnGuardar.addActionListener(e -> guardar());
            add(btnGuardar, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 260, 130, 38));
 
            JButton btnCancelar = new JButton("CANCELAR");
            btnCancelar.setBackground(new Color(220, 50, 50));
            btnCancelar.setForeground(Color.WHITE);
            btnCancelar.addActionListener(e -> dispose());
            add(btnCancelar, new org.netbeans.lib.awtextra.AbsoluteConstraints(225, 260, 120, 38));
        }
 
        private void agregarLabel(String texto, int x, int y) {
            JLabel lbl = new JLabel(texto);
            lbl.setFont(new java.awt.Font("Adwaita Sans", java.awt.Font.BOLD, 13));
            add(lbl, new org.netbeans.lib.awtextra.AbsoluteConstraints(x, y, -1, -1));
        }
 
        private void guardar() {
            String banco = txtBanco.getText().trim().toUpperCase();
            String nro   = txtNroCuenta.getText().trim();
            String tipo  = cmbTipo.getSelectedItem().toString();
            String titular = txtTitular.getText().trim().toUpperCase();
 
            if (banco.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ingrese el nombre del banco.");
                txtBanco.requestFocus();
                return;
            }
 
            double saldoInicial = 0;
            try {
                String txt = txtSaldoInicial.getText().replace(".", "").trim();
                if (!txt.isEmpty()) saldoInicial = Double.parseDouble(txt);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Saldo inicial inválido.");
                return;
            }
 
            if (cajaDAO.registrarCuenta(banco, nro, tipo, titular, saldoInicial)) {
                JOptionPane.showMessageDialog(this, "Cuenta registrada correctamente.");
                guardado = true;
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Error al registrar la cuenta.", "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
 
        public boolean isGuardado() { return guardado; }
    } 
}