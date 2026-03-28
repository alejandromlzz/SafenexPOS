package Vista;
 
import Modelo.CajaDAO;
import Modelo.CajaDAO.MovimientoCajaRow;
import Modelo.SesionUsuario;
import Util.GsFormatter;
import Util.ResizeUtil;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
 
public class FrmCerrarCaja extends javax.swing.JInternalFrame {
 
    private final CajaDAO cajaDAO = new CajaDAO();
    private DefaultTableModel modeloMovimientos;
 
    public FrmCerrarCaja() {
        initComponents();
        setSize(new Dimension(900, 580));
        inicializarTabla();
        cargarDatos();
        aplicarListenerRecursivo(this);
        ResizeUtil.hacerResponsive(this);
 
        txtMontoReal.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent e) {
                if (!GsFormatter.esDigito(e.getKeyChar())) e.consume();
            }
            public void keyReleased(java.awt.event.KeyEvent e) {
                txtMontoReal.setText(GsFormatter.formatTextoNumerico(txtMontoReal.getText()));
                calcularDiferencia();
            }
        });
 
        btnCerrar.addActionListener(e -> cerrarCaja());
        btnCancelar.addActionListener(e -> dispose());
    }
 
    private void inicializarTabla() {
        modeloMovimientos = new DefaultTableModel(
            new Object[][]{},
            new String[]{"FECHA", "TIPO", "CONCEPTO", "DESCRIPCION", "MONTO", "USUARIO"}
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblMovimientos.setModel(modeloMovimientos);
 
        tblMovimientos.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                if (value instanceof java.time.LocalDateTime)
                    value = ((java.time.LocalDateTime) value)
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                if (value instanceof Double)
                    value = GsFormatter.format(((Double) value).longValue()) + " Gs";
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                // Color por tipo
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
    }
 
    private void cargarDatos() {
        // Saldo del sistema
        double saldoSistema = cajaDAO.getSaldoActual();
        lblSaldoSistema.setText(GsFormatter.format((long) saldoSistema) + " Gs");
 
        // Fecha apertura
        int idCaja = cajaDAO.getIdCajaAbierta();
        if (idCaja != -1) {
            String sqlFecha = "SELECT fecha_apertura, monto_apertura FROM cajas WHERE id_caja = ?";
            try (java.sql.Connection con = Modelo.Conexion.getConnection();
                 java.sql.PreparedStatement ps = con.prepareStatement(sqlFecha)) {
                ps.setInt(1, idCaja);
                try (java.sql.ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        lblFechaApertura.setText(rs.getTimestamp("fecha_apertura")
                            .toLocalDateTime()
                            .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
                        lblMontoApertura.setText(GsFormatter.format(
                            (long) rs.getDouble("monto_apertura")) + " Gs");
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
 
        // Cargar movimientos
        modeloMovimientos.setRowCount(0);
        List<MovimientoCajaRow> movimientos = cajaDAO.getMovimientosActuales();
        for (MovimientoCajaRow m : movimientos) {
            modeloMovimientos.addRow(new Object[]{
                m.fecha, m.tipo, m.concepto, m.descripcion, m.monto, m.usuario
            });
        }
    }
 
    private void calcularDiferencia() {
        try {
            double saldoSistema = cajaDAO.getSaldoActual();
            String txt = txtMontoReal.getText().replace(".", "").trim();
            if (txt.isEmpty()) return;
            double montoReal = Double.parseDouble(txt);
            double diferencia = montoReal - saldoSistema;
 
            lblDiferencia.setText(GsFormatter.format((long) diferencia) + " Gs");
            if (diferencia < 0) {
                lblDiferencia.setForeground(Color.RED);
                lblDiferencia.setText("FALTANTE: " + GsFormatter.format((long) Math.abs(diferencia)) + " Gs");
            } else if (diferencia > 0) {
                lblDiferencia.setForeground(new Color(0, 150, 0));
                lblDiferencia.setText("SOBRANTE: " + GsFormatter.format((long) diferencia) + " Gs");
            } else {
                lblDiferencia.setForeground(Color.BLACK);
                lblDiferencia.setText("SIN DIFERENCIA");
            }
        } catch (NumberFormatException ignored) {}
    }
 
    private void cerrarCaja() {
        // Solo administrador
        if (SesionUsuario.getUsuarioActual() == null ||
            !"ADMINISTRADOR".equalsIgnoreCase(SesionUsuario.getUsuarioActual().getRol())) {
            JOptionPane.showMessageDialog(this,
                "Solo el administrador puede cerrar la caja.",
                "Sin permiso", JOptionPane.WARNING_MESSAGE);
            return;
        }
 
        if (txtMontoReal.getText().trim().isEmpty() || txtMontoReal.getText().equals("0")) {
            JOptionPane.showMessageDialog(this, "Ingrese el monto físico en caja.");
            txtMontoReal.requestFocus();
            return;
        }
 
        double montoReal;
        try {
            montoReal = Double.parseDouble(txtMontoReal.getText().replace(".", "").trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Monto inválido.");
            return;
        }
 
        double saldoSistema = cajaDAO.getSaldoActual();
        double diferencia = montoReal - saldoSistema;
 
        String msgDif = diferencia == 0 ? "Sin diferencia"
            : (diferencia < 0 ? "FALTANTE: " : "SOBRANTE: ") +
              GsFormatter.format((long) Math.abs(diferencia)) + " Gs";
 
        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Cerrar la caja?\n\n" +
            "Saldo sistema: " + GsFormatter.format((long) saldoSistema) + " Gs\n" +
            "Monto físico:  " + GsFormatter.format((long) montoReal) + " Gs\n" +
            msgDif,
            "Confirmar cierre", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
 
        int idUsuario = SesionUsuario.getUsuarioActual().getId_usuario();
        if (cajaDAO.cerrarCaja(montoReal, idUsuario)) {
            JOptionPane.showMessageDialog(this,
                "¡Caja cerrada correctamente!\n" + msgDif,
                "Caja Cerrada", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Error al cerrar la caja.", "Error",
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
            Util.TableMaximizeUtil.ajustar(pnlMovimientos, jScrollPane1, tblMovimientos));
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlMovimientos = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblMovimientos = new javax.swing.JTable();
        pnlResumen = new javax.swing.JPanel();
        lblFechaApertura = new javax.swing.JLabel();
        lblMontoApertura = new javax.swing.JLabel();
        lblSaldoSistema = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        pnlCierre = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        txtMontoReal = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        lblDiferencia = new javax.swing.JLabel();
        btnCerrar = new javax.swing.JButton();
        btnCancelar = new javax.swing.JButton();

        setClosable(true);
        setMaximizable(true);
        setTitle("CERRAR CAJA LOCAL");
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlMovimientos.setBackground(new java.awt.Color(255, 255, 255));
        pnlMovimientos.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlMovimientos.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblMovimientos.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tblMovimientos);

        pnlMovimientos.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 870, 390));

        getContentPane().add(pnlMovimientos, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 140, 870, 390));

        pnlResumen.setBackground(new java.awt.Color(255, 255, 255));
        pnlResumen.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlResumen.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        pnlResumen.add(lblFechaApertura, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 45, 200, -1));
        pnlResumen.add(lblMontoApertura, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 65, 200, -1));
        pnlResumen.add(lblSaldoSistema, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 85, 200, -1));

        jLabel1.setText("CIERRE DE CAJA");
        pnlResumen.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        jLabel2.setText("Apertura:");
        pnlResumen.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 45, -1, -1));

        jLabel3.setText("Monto Apertura:");
        pnlResumen.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 65, -1, -1));

        jLabel4.setText("Saldo Sistema:");
        pnlResumen.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 85, -1, -1));

        getContentPane().add(pnlResumen, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 360, 120));

        pnlCierre.setBackground(new java.awt.Color(255, 255, 255));
        pnlCierre.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlCierre.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel5.setText("Monto  Fisico:");
        pnlCierre.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 15, -1, -1));
        pnlCierre.add(txtMontoReal, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 10, 180, 32));

        jLabel6.setText("Gs");
        pnlCierre.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 15, -1, -1));

        jLabel7.setText("Diferencia:");
        pnlCierre.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 55, -1, -1));
        pnlCierre.add(lblDiferencia, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 55, 250, -1));

        btnCerrar.setText("CERRAR");
        pnlCierre.add(btnCerrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 70, 120, 38));

        btnCancelar.setText("CANCELAR");
        pnlCierre.add(btnCancelar, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 70, 120, 38));

        getContentPane().add(pnlCierre, new org.netbeans.lib.awtextra.AbsoluteConstraints(380, 10, 500, 120));

        pack();
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnCerrar;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblDiferencia;
    private javax.swing.JLabel lblFechaApertura;
    private javax.swing.JLabel lblMontoApertura;
    private javax.swing.JLabel lblSaldoSistema;
    private javax.swing.JPanel pnlCierre;
    private javax.swing.JPanel pnlMovimientos;
    private javax.swing.JPanel pnlResumen;
    private javax.swing.JTable tblMovimientos;
    private javax.swing.JTextField txtMontoReal;
    // End of variables declaration//GEN-END:variables
}
