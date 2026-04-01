package Vista;
 
import Modelo.CajaDAO;
import Modelo.CajaDAO.CajaRow;
import Modelo.CajaDAO.MovimientoCajaRow;
import Modelo.SesionUsuario;
import Util.ExportadorExcel;
import Util.ExportadorPDF;
import Util.GsFormatter;
import Util.ResizeUtil;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.time.format.DateTimeFormatter;
import java.util.List;
import static javax.management.Query.value;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
 
public class FrmCajaAdmin extends javax.swing.JInternalFrame {
 
    private final CajaDAO cajaDAO = new CajaDAO();
    private DefaultTableModel modeloMovimientos;
    private DefaultTableModel modeloHistorial;
 
    public FrmCajaAdmin() {
        initComponents();
        setSize(new Dimension(934, 620));
        inicializarTablas();
        aplicarListenerRecursivo(this);
        ResizeUtil.hacerResponsive(this);
        cargarResumen();
        cargarHistorial();
 
        btnRetiro.addActionListener(e -> registrarRetiro());
        btnPdfResumen.addActionListener(e -> exportarPdfResumen());
        btnExcelResumen.addActionListener(e -> exportarExcelResumen());
        btnPdfHistorial.addActionListener(e -> exportarPdfHistorial());
        btnExcelHistorial.addActionListener(e -> exportarExcelHistorial());
 
        tblHistorial.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) verMovimientosCaja();
            }
        });
    }
 
    private void inicializarTablas() {
        // Tabla movimientos
        modeloMovimientos = new DefaultTableModel(
            new Object[][]{},
            new String[]{"FECHA", "TIPO", "CONCEPTO", "DESCRIPCIÓN", "MONTO", "USUARIO"}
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
        tblMovimientos.setRowHeight(26);
        tblMovimientos.setAutoCreateRowSorter(true);
 
        // Tabla historial
        modeloHistorial = new DefaultTableModel(
            new Object[][]{},
            new String[]{"ID", "APERTURA", "CIERRE", "MONTO APERTURA",
                         "MONTO SISTEMA", "MONTO REAL", "DIFERENCIA", "ESTADO", "USUARIO"}
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblHistorial.setModel(modeloHistorial);
 
        // Ocultar ID
        tblHistorial.getColumnModel().getColumn(0).setMinWidth(0);
        tblHistorial.getColumnModel().getColumn(0).setMaxWidth(0);
 
        tblHistorial.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                if (value instanceof java.time.LocalDateTime)
                    value = ((java.time.LocalDateTime) value)
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                if (value instanceof Double)
                    value = GsFormatter.format(((Double) value).longValue()) + " Gs";
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
 
                // Color por diferencia
                try {
                    Object dif = table.getModel().getValueAt(row, 6);
                    Object est = table.getModel().getValueAt(row, 7);
                    if ("ABIERTA".equals(est)) {
                        setBackground(isSelected ? table.getSelectionBackground() : new Color(220, 240, 255));
                    } else if (dif instanceof Double d) {
                        if (d < 0) setBackground(isSelected ? table.getSelectionBackground() : new Color(255, 210, 210));
                        else if (d > 0) setBackground(isSelected ? table.getSelectionBackground() : new Color(210, 255, 210));
                        else setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
                    }
                } catch (Exception ex) {
                    setBackground(Color.WHITE);
                }
                setForeground(isSelected ? table.getSelectionForeground() : Color.BLACK);
                return this;
            }
        });
        tblHistorial.setRowHeight(26);
        tblHistorial.setAutoCreateRowSorter(true);
    }
 
    private void cargarResumen() {
        boolean cajaAbierta = cajaDAO.hayCajaAbierta();
 
        if (!cajaAbierta) {
            lblSaldoActual.setText("0 Gs");
            lblTotalIngresos.setText("0 Gs");
            lblTotalEgresos.setText("0 Gs");
            lblEstado.setText("CAJA CERRADA");
            lblEstado.setForeground(Color.RED);
            btnRetiro.setEnabled(false);
            return;
        }
 
        lblEstado.setText("CAJA ABIERTA");
        lblEstado.setForeground(new Color(0, 130, 0));
        btnRetiro.setEnabled(true);
 
        double saldo = cajaDAO.getSaldoActual();
        lblSaldoActual.setText(GsFormatter.format((long) saldo) + " Gs");
 
        // Calcular ingresos y egresos
        modeloMovimientos.setRowCount(0);
        double totalIngresos = 0, totalEgresos = 0;
 
        List<MovimientoCajaRow> movimientos = cajaDAO.getMovimientosActuales();
        for (MovimientoCajaRow m : movimientos) {
            modeloMovimientos.addRow(new Object[]{
                m.fecha, m.tipo, m.concepto, m.descripcion, m.monto, m.usuario
            });
            if ("INGRESO".equals(m.tipo)) totalIngresos += m.monto;
            else totalEgresos += m.monto;
        }
 
        lblTotalIngresos.setText(GsFormatter.format((long) totalIngresos) + " Gs");
        lblTotalEgresos.setText(GsFormatter.format((long) totalEgresos) + " Gs");
    }
 
    private void cargarHistorial() {
        modeloHistorial.setRowCount(0);
        List<CajaRow> lista = cajaDAO.getHistorialCajas();
        for (CajaRow c : lista) {
            modeloHistorial.addRow(new Object[]{
                c.idCaja,
                c.fechaApertura,
                c.fechaCierre,
                c.montoApertura,
                c.montoCierre_Sistema,
                c.montoCierreReal,
                c.diferencia,
                c.estado,
                c.usuario
            });
        }
    }
 
    private void registrarRetiro() {
        JTextField txtMonto = new JTextField();
        txtMonto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent e) {
                if (!Character.isDigit(e.getKeyChar()) &&
                    e.getKeyChar() != java.awt.event.KeyEvent.VK_BACK_SPACE) e.consume();
            }
            public void keyReleased(java.awt.event.KeyEvent e) {
                txtMonto.setText(GsFormatter.formatTextoNumerico(txtMonto.getText()));
            }
        });
 
        JTextField txtMotivo = new JTextField();
 
        int confirm = JOptionPane.showConfirmDialog(this,
            new Object[]{
                "Saldo actual: " + GsFormatter.format((long) cajaDAO.getSaldoActual()) + " Gs",
                "Motivo del retiro:", txtMotivo,
                "Monto a retirar:", txtMonto
            },
            "Registrar Retiro", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
 
        if (confirm != JOptionPane.OK_OPTION) return;
 
        String montoTxt = txtMonto.getText().replace(".", "").trim();
        if (montoTxt.isEmpty() || montoTxt.equals("0")) {
            JOptionPane.showMessageDialog(this, "Ingrese un monto válido.");
            return;
        }
 
        double monto;
        try {
            monto = Double.parseDouble(montoTxt);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Monto inválido.");
            return;
        }
 
        double saldo = cajaDAO.getSaldoActual();
        if (monto > saldo) {
            JOptionPane.showMessageDialog(this,
                "Saldo insuficiente.\nSaldo actual: " + GsFormatter.format((long) saldo) + " Gs",
                "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
 
        String motivo = txtMotivo.getText().trim().isEmpty() ? "RETIRO" : txtMotivo.getText().trim();
        int idUsuario = SesionUsuario.getUsuarioActual() != null
            ? SesionUsuario.getUsuarioActual().getId_usuario() : 0;
 
        if (cajaDAO.registrarMovimiento("EGRESO", "RETIRO", motivo, monto, null, idUsuario)) {
            JOptionPane.showMessageDialog(this,
                "Retiro registrado correctamente.\n" +
                "Nuevo saldo: " + GsFormatter.format((long) (saldo - monto)) + " Gs",
                "Retiro Exitoso", JOptionPane.INFORMATION_MESSAGE);
            cargarResumen();
        } else {
            JOptionPane.showMessageDialog(this, "Error al registrar el retiro.", "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
 
    private void verMovimientosCaja() {
        int fila = tblHistorial.getSelectedRow();
        if (fila < 0) return;
        int modelRow = tblHistorial.convertRowIndexToModel(fila);
        int idCaja = (int) modeloHistorial.getValueAt(modelRow, 0);
        Object fechaObj = modeloHistorial.getValueAt(modelRow, 1);
        String titulo = "Movimientos caja #" + idCaja;
 
        // Obtener movimientos de esa caja
        DefaultTableModel modeloMov = new DefaultTableModel(
            new Object[][]{},
            new String[]{"FECHA", "TIPO", "CONCEPTO", "DESCRIPCIÓN", "MONTO", "USUARIO"}
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
 
        String sql = """
            SELECT m.creado_en, m.tipo, m.concepto, m.descripcion, m.monto,
                   COALESCE(u.usuario, '-') AS usuario
              FROM movimientos_caja m
              LEFT JOIN usuarios u ON u.id_usuario = m.id_usuario
             WHERE m.id_caja = ?
             ORDER BY m.creado_en ASC
        """;
 
        try (java.sql.Connection con = Modelo.Conexion.getConnection();
             java.sql.PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCaja);
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    java.sql.Timestamp ts = rs.getTimestamp("creado_en");
                    modeloMov.addRow(new Object[]{
                        ts != null ? ts.toLocalDateTime() : null,
                        rs.getString("tipo"),
                        rs.getString("concepto"),
                        rs.getString("descripcion"),
                        rs.getDouble("monto"),
                        rs.getString("usuario")
                    });
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            return;
        }
 
        // Mostrar en dialog
        JTable tblMov = new JTable(modeloMov);
        tblMov.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                if (value instanceof java.time.LocalDateTime)
                    value = ((java.time.LocalDateTime) value)
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                if (value instanceof Double)
                    value = GsFormatter.format(((Double) value).longValue()) + " Gs";
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                Object tipo = table.getModel().getValueAt(row, 1);
                if ("INGRESO".equals(tipo))
                    setBackground(isSelected ? table.getSelectionBackground() : new Color(220, 255, 220));
                else
                    setBackground(isSelected ? table.getSelectionBackground() : new Color(255, 220, 220));
                setForeground(isSelected ? table.getSelectionForeground() : Color.BLACK);
                return this;
            }
        });
        tblMov.setRowHeight(24);
 
        JScrollPane scroll = new JScrollPane(tblMov);
        scroll.setPreferredSize(new Dimension(800, 400));
 
        JPanel pnlDialog = new JPanel(new java.awt.BorderLayout());
        pnlDialog.add(scroll, java.awt.BorderLayout.CENTER);
 
        // Botones exportar
        JPanel pnlBtns = new JPanel();
        JButton btnPdf = new JButton("Exportar PDF");
        JButton btnXls = new JButton("Exportar Excel");
        btnPdf.addActionListener(e -> {
            try {
                JFileChooser chooser = new JFileChooser();
                chooser.setSelectedFile(new java.io.File("Caja_" + idCaja + ".pdf"));
                if (chooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
                    String ruta = chooser.getSelectedFile().getAbsolutePath();
                    if (!ruta.endsWith(".pdf")) ruta += ".pdf";
                    ExportadorPDF.exportar(tblMov, ruta, titulo);
                    JOptionPane.showMessageDialog(null, "PDF exportado correctamente.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
            }
        });
        btnXls.addActionListener(e -> {
            try {
                JFileChooser chooser = new JFileChooser();
                chooser.setSelectedFile(new java.io.File("Caja_" + idCaja + ".xlsx"));
                if (chooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
                    String ruta = chooser.getSelectedFile().getAbsolutePath();
                    if (!ruta.endsWith(".xlsx")) ruta += ".xlsx";
                    ExportadorExcel.exportar(tblMov, ruta);
                    JOptionPane.showMessageDialog(null, "Excel exportado correctamente.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
            }
        });
        pnlBtns.add(btnPdf);
        pnlBtns.add(btnXls);
        pnlDialog.add(pnlBtns, java.awt.BorderLayout.SOUTH);
 
        JOptionPane.showMessageDialog(this, pnlDialog, titulo, JOptionPane.PLAIN_MESSAGE);
    }
 
    private void exportarPdfResumen() {
        if (modeloMovimientos.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay datos para exportar.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("ResumenCaja.pdf"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".pdf")) ruta += ".pdf";
            try {
                ExportadorPDF.exportar(tblMovimientos, ruta, "RESUMEN DE CAJA");
                JOptionPane.showMessageDialog(this, "PDF exportado correctamente.");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }
 
    private void exportarExcelResumen() {
        if (modeloMovimientos.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay datos para exportar.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("ResumenCaja.xlsx"));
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
 
    private void exportarPdfHistorial() {
        if (modeloHistorial.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay datos para exportar.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("HistorialCajas.pdf"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".pdf")) ruta += ".pdf";
            try {
                ExportadorPDF.exportar(tblHistorial, ruta, "HISTORIAL DE CAJAS");
                JOptionPane.showMessageDialog(this, "PDF exportado correctamente.");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }
 
    private void exportarExcelHistorial() {
        if (modeloHistorial.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay datos para exportar.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("HistorialCajas.xlsx"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".xlsx")) ruta += ".xlsx";
            try {
                ExportadorExcel.exportar(tblHistorial, ruta);
                JOptionPane.showMessageDialog(this, "Excel exportado correctamente.");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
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
        javax.swing.SwingUtilities.invokeLater(() -> {
            if (pnlMovimientos != null)
                Util.TableMaximizeUtil.ajustar(pnlMovimientos, jScrollPane1, tblMovimientos);
            if (pnlHistorial != null)
                Util.TableMaximizeUtil.ajustar(pnlHistorial, jScrollPane2, tblHistorial);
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

        pnlTab2 = new javax.swing.JTabbedPane();
        pnlTab1 = new javax.swing.JPanel();
        pnlResumen = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        lblEstado = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        lblSaldoActual = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        lblTotalIngresos = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        lblTotalEgresos = new javax.swing.JLabel();
        btnRetiro = new javax.swing.JButton();
        btnExcelResumen = new javax.swing.JButton();
        btnPdfResumen = new javax.swing.JButton();
        pnlMovimientos = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblMovimientos = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        pnlBotonesHist = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        btnExcelHistorial = new javax.swing.JButton();
        btnPdfHistorial = new javax.swing.JButton();
        pnlHistorial = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblHistorial = new javax.swing.JTable();

        setClosable(true);
        setMaximizable(true);
        setTitle("CAJA ADMIN");

        pnlTab1.setBackground(new java.awt.Color(255, 255, 255));
        pnlTab1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlResumen.setBackground(new java.awt.Color(245, 245, 255));
        pnlResumen.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlResumen.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Inter", 1, 14)); // NOI18N
        jLabel1.setText("ESTADO:");
        pnlResumen.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 12, -1, -1));

        lblEstado.setFont(new java.awt.Font("Inter", 1, 14)); // NOI18N
        lblEstado.setText("estado...");
        pnlResumen.add(lblEstado, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 10, -1, -1));

        jLabel2.setFont(new java.awt.Font("Inter", 1, 14)); // NOI18N
        jLabel2.setText("ALDO ACTUAL:");
        pnlResumen.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 12, -1, -1));

        lblSaldoActual.setFont(new java.awt.Font("Inter", 1, 16)); // NOI18N
        lblSaldoActual.setForeground(new java.awt.Color(0, 130, 0));
        lblSaldoActual.setText("saldo actual...");
        pnlResumen.add(lblSaldoActual, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 10, -1, -1));

        jLabel3.setFont(new java.awt.Font("Inter", 1, 14)); // NOI18N
        jLabel3.setText("INGRESOS:");
        pnlResumen.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 42, -1, -1));

        lblTotalIngresos.setFont(new java.awt.Font("Inter", 1, 13)); // NOI18N
        lblTotalIngresos.setForeground(new java.awt.Color(0, 130, 0));
        lblTotalIngresos.setText("total ingresos...");
        pnlResumen.add(lblTotalIngresos, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 42, -1, -1));

        jLabel4.setFont(new java.awt.Font("Inter", 1, 14)); // NOI18N
        jLabel4.setText("EGRESOS:");
        pnlResumen.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 42, -1, -1));

        lblTotalEgresos.setFont(new java.awt.Font("Inter", 1, 13)); // NOI18N
        lblTotalEgresos.setForeground(new java.awt.Color(255, 0, 0));
        lblTotalEgresos.setText("total egresos...");
        pnlResumen.add(lblTotalEgresos, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 42, -1, -1));

        btnRetiro.setBackground(new java.awt.Color(180, 0, 0));
        btnRetiro.setFont(new java.awt.Font("Inter", 1, 12)); // NOI18N
        btnRetiro.setForeground(new java.awt.Color(255, 255, 255));
        btnRetiro.setText("RETIRAR");
        pnlResumen.add(btnRetiro, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 8, 180, 50));

        btnExcelResumen.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/xlsx.png"))); // NOI18N
        btnExcelResumen.addActionListener(this::btnExcelResumenActionPerformed);
        pnlResumen.add(btnExcelResumen, new org.netbeans.lib.awtextra.AbsoluteConstraints(850, 8, 50, 50));

        btnPdfResumen.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/archivo-pdf.png"))); // NOI18N
        btnPdfResumen.addActionListener(this::btnPdfResumenActionPerformed);
        pnlResumen.add(btnPdfResumen, new org.netbeans.lib.awtextra.AbsoluteConstraints(790, 8, 50, 50));

        pnlTab1.add(pnlResumen, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 5, 910, 70));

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

        pnlMovimientos.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 910, 450));

        pnlTab1.add(pnlMovimientos, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 85, 910, 450));

        pnlTab2.addTab("RESUMEN ACTUAL", pnlTab1);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlBotonesHist.setBackground(new java.awt.Color(245, 245, 255));
        pnlBotonesHist.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlBotonesHist.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel5.setFont(new java.awt.Font("Inter", 1, 15)); // NOI18N
        jLabel5.setText("Doble clic en una caja para ver sus movimientos");
        pnlBotonesHist.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 15, -1, -1));

        btnExcelHistorial.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/xlsx.png"))); // NOI18N
        btnExcelHistorial.addActionListener(this::btnExcelHistorialActionPerformed);
        pnlBotonesHist.add(btnExcelHistorial, new org.netbeans.lib.awtextra.AbsoluteConstraints(850, 8, 50, 50));

        btnPdfHistorial.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/archivo-pdf.png"))); // NOI18N
        btnPdfHistorial.addActionListener(this::btnPdfHistorialActionPerformed);
        pnlBotonesHist.add(btnPdfHistorial, new org.netbeans.lib.awtextra.AbsoluteConstraints(790, 8, 50, 50));

        jPanel2.add(pnlBotonesHist, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 5, 910, 70));

        pnlHistorial.setBackground(new java.awt.Color(255, 255, 255));
        pnlHistorial.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlHistorial.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblHistorial.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane2.setViewportView(tblHistorial);

        pnlHistorial.add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 910, 450));

        jPanel2.add(pnlHistorial, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 85, 910, 450));

        pnlTab2.addTab("HISTORIAL DE CAJAS", jPanel2);

        getContentPane().add(pnlTab2, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnExcelResumenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExcelResumenActionPerformed
            
    }//GEN-LAST:event_btnExcelResumenActionPerformed

    private void btnPdfResumenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPdfResumenActionPerformed
        
    }//GEN-LAST:event_btnPdfResumenActionPerformed

    private void btnExcelHistorialActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExcelHistorialActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnExcelHistorialActionPerformed

    private void btnPdfHistorialActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPdfHistorialActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnPdfHistorialActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnExcelHistorial;
    private javax.swing.JButton btnExcelResumen;
    private javax.swing.JButton btnPdfHistorial;
    private javax.swing.JButton btnPdfResumen;
    private javax.swing.JButton btnRetiro;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JLabel lblSaldoActual;
    private javax.swing.JLabel lblTotalEgresos;
    private javax.swing.JLabel lblTotalIngresos;
    private javax.swing.JPanel pnlBotonesHist;
    private javax.swing.JPanel pnlHistorial;
    private javax.swing.JPanel pnlMovimientos;
    private javax.swing.JPanel pnlResumen;
    private javax.swing.JPanel pnlTab1;
    private javax.swing.JTabbedPane pnlTab2;
    private javax.swing.JTable tblHistorial;
    private javax.swing.JTable tblMovimientos;
    // End of variables declaration//GEN-END:variables
}