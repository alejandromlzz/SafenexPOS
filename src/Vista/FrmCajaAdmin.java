package Vista;
 
import Modelo.CajaDAO;
import Modelo.CajaDAO.CajaRow;
import Modelo.CajaDAO.MovimientoCajaRow;
import Modelo.SesionUsuario;
import Util.AtajosUtil;
import Util.ExportadorExcel;
import Util.ExportadorPDF;
import Util.GsFormatter;
import Util.ResizeUtil;
import Util.TableStyleUtil;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
 
public class FrmCajaAdmin extends javax.swing.JInternalFrame {
 
    private final CajaDAO cajaDAO = new CajaDAO();
    private DefaultTableModel modeloMovimientos;
    private DefaultTableModel modeloHistorial;
 
    public FrmCajaAdmin() {
        initComponents();
        AtajosUtil.registrarEsc(this);
        setSize(new Dimension(934, 620));
        inicializarTablas();
        aplicarListenerRecursivo(this);
        ResizeUtil.hacerResponsive(this);
        cargarResumen();
        cargarHistorial();
        TableStyleUtil.estiloGris(tblMovimientos);
        TableStyleUtil.estiloGris(tblHistorial);
        
        // Fecha de hoy por defecto en los calendarios
        dcDesde.setDate(new java.util.Date());
        dcHasta.setDate(new java.util.Date());
        
        // Solo editar desde el calendario, no escribiendo
        ((javax.swing.JTextField) dcDesde.getDateEditor().getUiComponent()).setEditable(false);
        ((javax.swing.JTextField) dcHasta.getDateEditor().getUiComponent()).setEditable(false);
    }
 
    private void inicializarTablas() {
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
                if (value instanceof java.time.LocalDateTime localDateTime)
                    value = localDateTime
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                if (value instanceof Double aDouble)
                    value = GsFormatter.format(aDouble.longValue()) + " Gs";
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
                if (value instanceof java.time.LocalDateTime localDateTime)
                    value = localDateTime
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                if (value instanceof Double aDouble)
                    value = GsFormatter.format(aDouble.longValue()) + " Gs";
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
            @Override
            public void keyTyped(java.awt.event.KeyEvent e) {
                if (!Character.isDigit(e.getKeyChar()) &&
                    e.getKeyChar() != java.awt.event.KeyEvent.VK_BACK_SPACE) e.consume();
            }
            @Override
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

       List<CajaDAO.MovimientoCajaRow> movimientos = cajaDAO.getMovimientosPorCaja(idCaja);

       String titulo = "Movimientos caja #" + idCaja;

       DefaultTableModel modeloMov = new DefaultTableModel(
           new Object[][]{},
           new String[]{"FECHA", "TIPO", "CONCEPTO", "DESCRIPCIÓN", "MONTO", "USUARIO"}
       ) {
           @Override public boolean isCellEditable(int r, int c) { return false; }
       };

       for (CajaDAO.MovimientoCajaRow mov : movimientos) {
           modeloMov.addRow(new Object[]{
               mov.fecha,
               mov.tipo,
               mov.concepto,
               mov.descripcion,
               mov.monto,
               mov.usuario
           });
       }

       // Mostrar en dialog
       JTable tblMov = new JTable(modeloMov);
       tblMov.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
           @Override
           public Component getTableCellRendererComponent(JTable table, Object value,
                   boolean isSelected, boolean hasFocus, int row, int col) {
               if (value instanceof java.time.LocalDateTime localDateTime)
                   value = localDateTime
                       .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
               if (value instanceof Double aDouble)
                   value = GsFormatter.format(aDouble.longValue()) + " Gs";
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
        if (c instanceof java.awt.Container container)
            for (java.awt.Component h : container.getComponents())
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

    /* This method is called from within the constructor to initialize the form.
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
        jLabel6 = new javax.swing.JLabel();
        dcDesde = new com.toedter.calendar.JDateChooser();
        dcHasta = new com.toedter.calendar.JDateChooser();
        jLabel7 = new javax.swing.JLabel();
        btnFiltrar = new javax.swing.JButton();
        cmbEstado = new javax.swing.JComboBox<>();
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
        pnlResumen.add(lblEstado, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 11, -1, 20));

        jLabel2.setFont(new java.awt.Font("Inter", 1, 14)); // NOI18N
        jLabel2.setText("SALDO ACTUAL:");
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
        btnRetiro.addActionListener(this::btnRetiroActionPerformed);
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
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "FECHA", "TIPO", "CONCEPTO", "DESCRIPCION", "MONTO", "USUARIO"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblMovimientos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblMovimientosMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblMovimientos);
        if (tblMovimientos.getColumnModel().getColumnCount() > 0) {
            tblMovimientos.getColumnModel().getColumn(0).setResizable(false);
            tblMovimientos.getColumnModel().getColumn(1).setResizable(false);
            tblMovimientos.getColumnModel().getColumn(2).setResizable(false);
            tblMovimientos.getColumnModel().getColumn(3).setResizable(false);
            tblMovimientos.getColumnModel().getColumn(5).setResizable(false);
        }

        pnlMovimientos.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 910, 460));

        pnlTab1.add(pnlMovimientos, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 85, 910, 460));

        pnlTab2.addTab("RESUMEN ACTUAL", pnlTab1);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlBotonesHist.setBackground(new java.awt.Color(245, 245, 255));
        pnlBotonesHist.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlBotonesHist.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel5.setFont(new java.awt.Font("Inter", 1, 15)); // NOI18N
        jLabel5.setText("Doble clic en una caja para ver sus movimientos");
        pnlBotonesHist.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 40, -1, -1));

        btnExcelHistorial.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/xlsx.png"))); // NOI18N
        btnExcelHistorial.addActionListener(this::btnExcelHistorialActionPerformed);
        pnlBotonesHist.add(btnExcelHistorial, new org.netbeans.lib.awtextra.AbsoluteConstraints(850, 10, 50, 50));

        btnPdfHistorial.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/archivo-pdf.png"))); // NOI18N
        btnPdfHistorial.addActionListener(this::btnPdfHistorialActionPerformed);
        pnlBotonesHist.add(btnPdfHistorial, new org.netbeans.lib.awtextra.AbsoluteConstraints(790, 10, 50, 50));

        jLabel6.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel6.setText("DESDE:");
        pnlBotonesHist.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, 20));

        dcDesde.setRequestFocusEnabled(false);
        pnlBotonesHist.add(dcDesde, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 10, 160, 20));

        dcHasta.setRequestFocusEnabled(false);
        pnlBotonesHist.add(dcHasta, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 10, 170, 20));

        jLabel7.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel7.setText("HASTA:");
        pnlBotonesHist.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 10, -1, 20));

        btnFiltrar.setBackground(new java.awt.Color(0, 255, 153));
        btnFiltrar.setText("FILTRAR");
        btnFiltrar.addActionListener(this::btnFiltrarActionPerformed);
        pnlBotonesHist.add(btnFiltrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(660, 10, 120, 50));

        cmbEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TODOS", "ABIERTA", "CERRADA" }));
        pnlBotonesHist.add(cmbEstado, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 10, 140, 20));

        jPanel2.add(pnlBotonesHist, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 5, 910, 70));

        pnlHistorial.setBackground(new java.awt.Color(255, 255, 255));
        pnlHistorial.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlHistorial.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblHistorial.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "APERTURA", "CIERRE", "MONTO_APERTURA", "MONTO_SISTEMA", "MONTO_REAL", "DIFERENCIA", "ESTADO", "USUARIO"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblHistorial.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblHistorialMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tblHistorial);
        if (tblHistorial.getColumnModel().getColumnCount() > 0) {
            tblHistorial.getColumnModel().getColumn(0).setResizable(false);
            tblHistorial.getColumnModel().getColumn(1).setResizable(false);
            tblHistorial.getColumnModel().getColumn(2).setResizable(false);
            tblHistorial.getColumnModel().getColumn(3).setResizable(false);
            tblHistorial.getColumnModel().getColumn(4).setResizable(false);
            tblHistorial.getColumnModel().getColumn(5).setResizable(false);
            tblHistorial.getColumnModel().getColumn(6).setResizable(false);
            tblHistorial.getColumnModel().getColumn(7).setResizable(false);
        }

        pnlHistorial.add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 910, 460));

        jPanel2.add(pnlHistorial, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 85, 910, 460));

        pnlTab2.addTab("HISTORIAL DE CAJAS", jPanel2);

        getContentPane().add(pnlTab2, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnExcelResumenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExcelResumenActionPerformed
        exportarExcelResumen();
    }//GEN-LAST:event_btnExcelResumenActionPerformed

    private void btnPdfResumenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPdfResumenActionPerformed
        exportarPdfResumen();
    }//GEN-LAST:event_btnPdfResumenActionPerformed

    private void btnExcelHistorialActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExcelHistorialActionPerformed
        exportarExcelHistorial();
    }//GEN-LAST:event_btnExcelHistorialActionPerformed

    private void btnPdfHistorialActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPdfHistorialActionPerformed
        exportarPdfHistorial();
    }//GEN-LAST:event_btnPdfHistorialActionPerformed

    private void tblMovimientosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblMovimientosMouseClicked
        
    }//GEN-LAST:event_tblMovimientosMouseClicked

    private void tblHistorialMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblHistorialMouseClicked
        if (evt.getClickCount() == 2) verMovimientosCaja();
    }//GEN-LAST:event_tblHistorialMouseClicked

    private void btnFiltrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFiltrarActionPerformed
        LocalDate desde = null, hasta = null;
        String estado = "TODOS";

        if (dcDesde.getDate() != null) {
            desde = dcDesde.getDate().toInstant()
                .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
        }

        if (dcHasta.getDate() != null) {
            hasta = dcHasta.getDate().toInstant()
                .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
        }

        if (cmbEstado.getSelectedItem() != null) {
            estado = cmbEstado.getSelectedItem().toString();
        }

        List<CajaDAO.CajaRow> cajas = cajaDAO.filtrarCajasPorFecha(desde, hasta, estado);

        modeloHistorial.setRowCount(0);
        for (CajaDAO.CajaRow c : cajas) {
            modeloHistorial.addRow(new Object[]{
                c.idCaja,
                c.fechaApertura,
                c.fechaCierre,
                c.montoApertura,
                c.montoCierreReal,
                c.montoCierre_Sistema,
                c.diferencia,
                c.estado,
                c.usuario
            });
        }
    }//GEN-LAST:event_btnFiltrarActionPerformed

    private void btnRetiroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRetiroActionPerformed
        registrarRetiro();
    }//GEN-LAST:event_btnRetiroActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnExcelHistorial;
    private javax.swing.JButton btnExcelResumen;
    private javax.swing.JButton btnFiltrar;
    private javax.swing.JButton btnPdfHistorial;
    private javax.swing.JButton btnPdfResumen;
    private javax.swing.JButton btnRetiro;
    private javax.swing.JComboBox<String> cmbEstado;
    private com.toedter.calendar.JDateChooser dcDesde;
    private com.toedter.calendar.JDateChooser dcHasta;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel2;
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