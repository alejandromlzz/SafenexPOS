package Vista;

import Util.AtajosUtil;
import Util.ExportadorExcel;
import Util.ExportadorPDF;
import Util.ResizeUtil;
import java.awt.Color;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class FrmCreditos extends javax.swing.JInternalFrame {

    private DefaultTableModel modeloCreditos;
    private int idClienteFiltro = 0;

    public FrmCreditos() {
        initComponents();
        setSize(900, 550);
        inicializarTabla();
        AtajosUtil.registrarEsc(this);
        
        // Formato de fecha visible
        dcFiltroDesde.setDateFormatString("dd/MM/yyyy");
        dcFiltroHasta.setDateFormatString("dd/MM/yyyy");

        // No editable a mano, solo calendario
        ((javax.swing.JTextField) dcFiltroDesde.getDateEditor().getUiComponent()).setEditable(false);
        ((javax.swing.JTextField) dcFiltroHasta.getDateEditor().getUiComponent()).setEditable(false);
        
        // Fechas de hoy por defecto
        dcFiltroDesde.setDate(new java.util.Date());
        dcFiltroHasta.setDate(new java.util.Date());

        tablaCreditos.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(
            javax.swing.JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column) {

                if (value instanceof Double)
                    value = Util.GsFormatter.format(((Double) value).longValue());
                if (value instanceof java.time.LocalDateTime)
                    value = ((java.time.LocalDateTime) value)
                        .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                try {
                    int modelRow = table.convertRowIndexToModel(row);
                    Object venc      = table.getModel().getValueAt(modelRow, 7);
                    Object estadoPago = table.getModel().getValueAt(modelRow, 8);
                    Object estadoDev  = table.getModel().getValueAt(modelRow, 10);

                    if ("COMPLETA".equals(estadoDev)) {
                        setBackground(isSelected ? new Color(180, 0, 0) : new Color(255, 180, 180));
                    } else if ("PAGADO".equals(estadoPago)) {
                        setBackground(isSelected ? table.getSelectionBackground() : new Color(200, 255, 200));
                    } else if ("PARCIAL".equals(estadoDev)) {
                        setBackground(isSelected ? new Color(200, 120, 0) : new Color(255, 200, 100));
                    } else if (venc instanceof java.time.LocalDateTime) {
                        java.time.LocalDateTime fv = (java.time.LocalDateTime) venc;
                        if (fv.isBefore(java.time.LocalDateTime.now()))
                            setBackground(isSelected ? table.getSelectionBackground() : new Color(255, 180, 180));
                        else
                            setBackground(isSelected ? table.getSelectionBackground() : new Color(255, 255, 180));
                    } else {
                        setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
                    }
                } catch (Exception ex) {
                    setBackground(Color.WHITE);
                }
                return this;
            }
        });
        
        aplicarListenerRecursivo(this);
        ResizeUtil.hacerResponsive(this);
    }

    private void inicializarTabla() {
        modeloCreditos = new DefaultTableModel(
            new Object[][]{},
            new String[]{"ID_VENTA", "FECHA", "CLIENTE", "TOTAL_GS", "DESCUENTO", "PAGADO", "SALDO", "VENCIMIENTO", "ESTADO_PAGO", "ESTADO", "ESTADO_DEV"}
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaCreditos.setModel(modeloCreditos);
        tablaCreditos.getColumnModel().getColumn(0).setMinWidth(0);
        tablaCreditos.getColumnModel().getColumn(0).setMaxWidth(0);
        tablaCreditos.getColumnModel().getColumn(9).setMinWidth(0);
        tablaCreditos.getColumnModel().getColumn(9).setMaxWidth(0);
        tablaCreditos.getColumnModel().getColumn(10).setMinWidth(0);
        tablaCreditos.getColumnModel().getColumn(10).setMaxWidth(0);
    }
    
    @Override
    public void setMaximum(boolean maximum) throws java.beans.PropertyVetoException {
        super.setMaximum(maximum);
        javax.swing.SwingUtilities.invokeLater(() -> {
            Util.TableMaximizeUtil.ajustar(jPanel2, jScrollPane1, tablaCreditos);
        });
    }
    
    private void aplicarListenerRecursivo(java.awt.Component componente) {
        componente.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                try {
                    setSelected(true);
                    toFront();
                    if (getParent() instanceof javax.swing.JLayeredPane jLayeredPane) {
                        jLayeredPane.moveToFront(FrmCreditos.this);
                    }
                } catch (java.beans.PropertyVetoException ex) {
                    System.err.println("Error al traer formulario al frente: " + ex.getMessage());
                }
            }
        });
        
        if (componente instanceof java.awt.Container contenedor) {
            for (java.awt.Component hijo : contenedor.getComponents()) {
                aplicarListenerRecursivo(hijo);
            }
        }
    }
    
    private void buscarClienteFiltro() {
        String texto = txtFiltroCliente.getText().trim();
        if (texto.isEmpty() || texto.equalsIgnoreCase("TODOS")) {
            idClienteFiltro = 0;
            cargarCreditos();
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
            txtFiltroCliente.setText(lista.get(0).getNombre());
            cargarCreditos();
        } else {
            DialogSelecionarCliente dlg = new DialogSelecionarCliente(
                (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this), true);
            dlg.cargarClientes(lista);
            dlg.setVisible(true);

            if (dlg.isSeleccionRealizada() && dlg.getClienteSeleccionado() != null) {
                idClienteFiltro = dlg.getClienteSeleccionado().getId_cliente();
                txtFiltroCliente.setText(dlg.getClienteSeleccionado().getNombre());
                cargarCreditos();
            }
        }
    }

    private void cargarCreditos() {
        StringBuilder sql = new StringBuilder("""
            SELECT v.id_venta,
                   v.fecha,
                   COALESCE(c.nombre, 'OCASIONAL') AS cliente,
                   v.total_gs,
                   COALESCE(v.descuento_gs, 0) AS descuento_gs,
                   COALESCE(SUM(p.monto_pagado), 0) AS total_pagado,
                   COALESCE(SUM(dev.total_devuelto), 0) AS total_devuelto,
                   (v.total_gs 
                       - COALESCE(SUM(p.monto_pagado), 0)
                       - COALESCE(SUM(dev.total_devuelto), 0)
                   ) AS saldo,
                   v.fecha_vencimiento,
                   v.estado_pago,
                   v.estado,
                   COALESCE(v.estado_devolucion, 'NINGUNA') AS estado_devolucion
              FROM ventas v
              LEFT JOIN clientes c ON c.id_cliente = v.id_cliente
              LEFT JOIN pagos_credito p ON p.id_venta = v.id_venta
              LEFT JOIN devoluciones dev ON dev.id_venta = v.id_venta
             WHERE v.tipo_pago = 'CREDITO'
        """);
        
        java.util.List<Object> params = new java.util.ArrayList<>();

        String cliente = txtFiltroCliente.getText().trim();
        if (!cliente.isEmpty() && !cliente.equalsIgnoreCase("TODOS")) {
            if (idClienteFiltro > 0) {
                // Filtrar por ID exacto del cliente seleccionado
                sql.append(" AND v.id_cliente = ? ");
                params.add(idClienteFiltro);
            } else {    
                // Sin selección previa — buscar por nombre exacto
                sql.append(" AND UPPER(c.nombre) = UPPER(?) ");
                params.add(cliente);
            }
        }

        // Filtro estado pago
        String estado = cmbFiltroEstado.getSelectedItem().toString();
        if (!estado.equals("TODOS")) {
            sql.append(" AND v.estado_pago = ? ");
            params.add(estado);
        }

        // Filtro fecha desde/hasta
        if (dcFiltroDesde.getDate() != null) {
            sql.append(" AND v.fecha::date >= ? ");
            params.add(new java.sql.Date(dcFiltroDesde.getDate().getTime()));
        }
        if (dcFiltroHasta.getDate() != null) {
            sql.append(" AND v.fecha::date <= ? ");
            params.add(new java.sql.Date(dcFiltroHasta.getDate().getTime()));
        }

        sql.append("""
            GROUP BY v.id_venta, v.fecha, c.nombre, v.total_gs,
                     v.descuento_gs, v.fecha_vencimiento, v.estado_pago,
                     v.estado, v.estado_devolucion
       """);

        // Filtro vencimiento (post GROUP BY)
        String venc = cmbFiltroVencimiento.getSelectedItem().toString();
        switch (venc) {
            case "VENCIDOS" ->
                sql.append(" HAVING v.fecha_vencimiento < NOW() AND v.estado_pago = 'PENDIENTE' ");
            case "POR VENCER" ->
                sql.append(" HAVING v.fecha_vencimiento BETWEEN NOW() AND NOW() + INTERVAL '7 days' AND v.estado_pago = 'PENDIENTE' ");
            case "AL DIA" ->
                sql.append(" HAVING v.fecha_vencimiento > NOW() + INTERVAL '7 days' AND v.estado_pago = 'PENDIENTE' ");
        }

        sql.append(" ORDER BY v.fecha_vencimiento ASC ");

        modeloCreditos.setRowCount(0);

        try (java.sql.Connection con = Modelo.Conexion.getConnection();
             java.sql.PreparedStatement ps = con.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (java.sql.ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    modeloCreditos.addRow(new Object[]{
                        rs.getInt("id_venta"),
                        rs.getTimestamp("fecha").toLocalDateTime(),
                        rs.getString("cliente"),
                        rs.getDouble("total_gs"),
                        rs.getDouble("descuento_gs"),
                        rs.getDouble("total_pagado"),
                        rs.getDouble("saldo"),
                        rs.getTimestamp("fecha_vencimiento") != null
                            ? rs.getTimestamp("fecha_vencimiento").toLocalDateTime() : "-",
                        rs.getString("estado_pago"),
                        rs.getString("estado"),
                        rs.getString("estado_devolucion")
                    });
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void registrarPago() {
        // Verificar caja abierta
        Modelo.CajaDAO cajaDAO = new Modelo.CajaDAO();
        if (!cajaDAO.hayCajaAbierta()) {
            JOptionPane.showMessageDialog(this,
                "No hay una caja abierta.\nDebe abrir la caja antes de registrar pagos.",
                "Caja cerrada", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int fila = tablaCreditos.getSelectedRow();
        if (fila == -1) return;
        int modelRow = tablaCreditos.convertRowIndexToModel(fila);
        int idVenta = (int) modeloCreditos.getValueAt(modelRow, 0);
        String cliente = modeloCreditos.getValueAt(modelRow, 2).toString();
        double saldo = (double) modeloCreditos.getValueAt(modelRow, 6);
        String estadoDev = modeloCreditos.getValueAt(modelRow, 10).toString();

        if ("COMPLETA".equals(estadoDev)) {
            JOptionPane.showMessageDialog(this,
                "Esta venta tiene una devolución completa.\nNo se puede registrar más pagos.",
                "No permitido", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (saldo <= 0) {
            JOptionPane.showMessageDialog(this, "Esta venta ya está pagada.");
            return;
        }

        // Pedir monto
        javax.swing.JTextField txtMonto = new javax.swing.JTextField();
        txtMonto.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                String texto = txtMonto.getText().replace(".", "").trim();
                if (!texto.isEmpty()) {
                    try {
                        long valor = Long.parseLong(texto);
                        txtMonto.setText(Util.GsFormatter.format(valor));
                        txtMonto.setCaretPosition(txtMonto.getText().length());
                    } catch (NumberFormatException ex) {}
                }
            }
            @Override
            public void keyTyped(java.awt.event.KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) && c != java.awt.event.KeyEvent.VK_BACK_SPACE)
                    e.consume();
            }
        });

        // Pedir tipo de pago
        javax.swing.JComboBox<String> cmbTipoPago = new javax.swing.JComboBox<>(
            new String[]{"EFECTIVO", "TRANSFERENCIA", "QR"});

        Object[] message = {
            "Cliente: " + cliente,
            "Saldo pendiente: " + Util.GsFormatter.format((long) saldo) + " Gs",
            "Tipo de pago:", cmbTipoPago,
            "Monto a pagar:", txtMonto
        };

        int opcion = JOptionPane.showConfirmDialog(this, message,
            "Registrar Pago", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (opcion != JOptionPane.OK_OPTION) return;

        String input = txtMonto.getText().replace(".", "").trim();
        if (input.isEmpty()) return;

        double monto;
        try {
            monto = Double.parseDouble(input);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Monto inválido.");
            return;
        }

        if (monto <= 0) {
            JOptionPane.showMessageDialog(this, "El monto debe ser mayor a 0.");
            return;
        }
        if (monto > saldo) {
            JOptionPane.showMessageDialog(this,
                "El monto no puede superar el saldo de " +
                Util.GsFormatter.format((long) saldo) + " Gs.");
            return;
        }

        String tipoPago = cmbTipoPago.getSelectedItem().toString();

        // Si es transferencia o QR, pedir cuenta bancaria
        Modelo.CajaDAO.CuentaBancoRow cuentaSeleccionada = null;
        if ("TRANSFERENCIA".equals(tipoPago) || "QR".equals(tipoPago)) {
            java.util.List<Modelo.CajaDAO.CuentaBancoRow> cuentas = cajaDAO.getCuentasBanco();
            if (cuentas.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "No hay cuentas bancarias registradas.\nRegistre una en el módulo BANCO.",
                    "Sin cuentas", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String[] opciones = cuentas.stream()
                .map(c -> c.banco + " - " + c.numeroCuenta)
                .toArray(String[]::new);
            int sel = JOptionPane.showOptionDialog(this,
                "¿A qué cuenta ingresa el pago?",
                "Seleccionar Cuenta",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, opciones, opciones[0]);
            if (sel < 0) return;
            cuentaSeleccionada = cuentas.get(sel);
        }

        int idUsuario = Modelo.SesionUsuario.getUsuarioActual() != null
            ? Modelo.SesionUsuario.getUsuarioActual().getId_usuario() : 0;

        // Registrar pago
        String sqlPago = """
            INSERT INTO pagos_credito (id_venta, monto_pagado, tipo_pago, registrado_por)
            VALUES (?, ?, ?, ?)
        """;
        try (java.sql.Connection con = Modelo.Conexion.getConnection();
             java.sql.PreparedStatement ps = con.prepareStatement(sqlPago)) {
            ps.setInt(1, idVenta);
            ps.setDouble(2, monto);
            ps.setString(3, tipoPago);
            ps.setString(4, Modelo.SesionUsuario.getNombreCompleto());
            ps.executeUpdate();

            // Actualizar estado si quedó saldado
            if (monto >= saldo) {
                String sqlUpdate = "UPDATE ventas SET estado_pago = 'PAGADO' WHERE id_venta = ?";
                try (java.sql.PreparedStatement psU = con.prepareStatement(sqlUpdate)) {
                    psU.setInt(1, idVenta);
                    psU.executeUpdate();
                }
            }

            // Registrar en caja o banco
            if ("EFECTIVO".equals(tipoPago)) {
                cajaDAO.registrarMovimiento("INGRESO", "COBRO_CREDITO",
                    "Crédito venta #" + idVenta + " - " + cliente,
                    monto, idVenta, idUsuario);
            } else if (cuentaSeleccionada != null) {
                cajaDAO.registrarMovimientoBanco(cuentaSeleccionada.idCuenta,
                    "INGRESO", "COBRO_CREDITO",
                    "Crédito venta #" + idVenta + " - " + cliente,
                    monto, idVenta, idUsuario);
            }

            JOptionPane.showMessageDialog(this, "Pago registrado correctamente.");
            cargarCreditos();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            e.printStackTrace();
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

        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        dcFiltroDesde = new com.toedter.calendar.JDateChooser();
        jLabel3 = new javax.swing.JLabel();
        dcFiltroHasta = new com.toedter.calendar.JDateChooser();
        cmbFiltroEstado = new javax.swing.JComboBox<>();
        jLabel9 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        txtFiltroCliente = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        cmbFiltroVencimiento = new javax.swing.JComboBox<>();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tablaCreditos = new javax.swing.JTable();
        jPanel3 = new javax.swing.JPanel();
        btnExportarExcel = new javax.swing.JButton();
        btnExportarPdf1 = new javax.swing.JButton();
        btnLimpiarFiltros = new javax.swing.JButton();
        btnFiltrar = new javax.swing.JButton();

        setClosable(true);
        setMaximizable(true);
        setTitle("CREDITOS");
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel2.setText("DESDE:");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, 20));
        jPanel1.add(dcFiltroDesde, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 10, 160, 20));

        jLabel3.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel3.setText("HASTA:");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 10, -1, 20));
        jPanel1.add(dcFiltroHasta, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 10, 170, 20));

        cmbFiltroEstado.setFont(new java.awt.Font("Inter", 1, 13)); // NOI18N
        cmbFiltroEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TODOS", "PENDIENTE", "PAGADO" }));
        jPanel1.add(cmbFiltroEstado, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 50, 150, 20));

        jLabel9.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel9.setText("ESTADO:");
        jPanel1.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 50, -1, -1));

        jLabel5.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel5.setText("VENCIMIENTO:");
        jPanel1.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 90, -1, 20));

        txtFiltroCliente.setFont(new java.awt.Font("Inter", 1, 13)); // NOI18N
        txtFiltroCliente.setText("TODOS");
        txtFiltroCliente.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtFiltroClienteKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtFiltroClienteKeyReleased(evt);
            }
        });
        jPanel1.add(txtFiltroCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 50, 140, 20));

        jLabel6.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel6.setText("CLIENTE:");
        jPanel1.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, -1, 20));

        cmbFiltroVencimiento.setFont(new java.awt.Font("Inter", 1, 13)); // NOI18N
        cmbFiltroVencimiento.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TODOS", "VENCIDOS", "AL DIA" }));
        jPanel1.add(cmbFiltroVencimiento, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 90, 150, 20));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 530, 120));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tablaCreditos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "FECHA", "CLIENTE", "TOTAL_GS", "DESCUENTO", "PAGADO", "SALDO", "VENCIMIENTO", "ESTADO_PAGO"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tablaCreditos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tablaCreditosMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tablaCreditos);

        jPanel2.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 870, 370));

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 140, 870, 370));

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnExportarExcel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/xlsx.png"))); // NOI18N
        btnExportarExcel.addActionListener(this::btnExportarExcelActionPerformed);
        jPanel3.add(btnExportarExcel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 70, 40, 40));

        btnExportarPdf1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/archivo-pdf.png"))); // NOI18N
        btnExportarPdf1.addActionListener(this::btnExportarPdf1ActionPerformed);
        jPanel3.add(btnExportarPdf1, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 70, 40, 40));

        btnLimpiarFiltros.setText("LIMPIAR FILTRO");
        btnLimpiarFiltros.addActionListener(this::btnLimpiarFiltrosActionPerformed);
        jPanel3.add(btnLimpiarFiltros, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 10, 130, 40));

        btnFiltrar.setText("FILTRAR");
        btnFiltrar.addActionListener(this::btnFiltrarActionPerformed);
        jPanel3.add(btnFiltrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(11, 10, 170, 40));

        getContentPane().add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 10, 330, 120));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnExportarExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarExcelActionPerformed
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("CREDITOS.xlsx"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".xlsx")) ruta += ".xlsx";

            try {
                ExportadorExcel.exportar(tablaCreditos, ruta);
                JOptionPane.showMessageDialog(this, "Excel creado exitosamente");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnExportarExcelActionPerformed

    private void btnExportarPdf1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarPdf1ActionPerformed
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("CREDITOS.pdf"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".pdf")) ruta += ".pdf";

            try {
                ExportadorPDF.exportar(tablaCreditos, ruta, "LISTA DE CREDITOS");
                JOptionPane.showMessageDialog(this, "PDF creado exitosamente");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnExportarPdf1ActionPerformed

    private void btnLimpiarFiltrosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarFiltrosActionPerformed
        txtFiltroCliente.setText("TODOS");
        cmbFiltroEstado.setSelectedIndex(0);
        cmbFiltroVencimiento.setSelectedIndex(0);
        dcFiltroDesde.setDate(new java.util.Date());
        dcFiltroHasta.setDate(new java.util.Date());
        modeloCreditos.setRowCount(0);
    }//GEN-LAST:event_btnLimpiarFiltrosActionPerformed

    private void tablaCreditosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tablaCreditosMouseClicked
        if (evt.getClickCount() == 2) {
            registrarPago();
        }
    }//GEN-LAST:event_tablaCreditosMouseClicked

    private void txtFiltroClienteKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtFiltroClienteKeyPressed
        if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
            buscarClienteFiltro();
        }
    }//GEN-LAST:event_txtFiltroClienteKeyPressed

    private void txtFiltroClienteKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtFiltroClienteKeyReleased
        txtFiltroCliente.setText(txtFiltroCliente.getText().toUpperCase());
    }//GEN-LAST:event_txtFiltroClienteKeyReleased

    private void btnFiltrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFiltrarActionPerformed
        idClienteFiltro = 0;
        cargarCreditos();
    }//GEN-LAST:event_btnFiltrarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnExportarExcel;
    private javax.swing.JButton btnExportarPdf1;
    private javax.swing.JButton btnFiltrar;
    private javax.swing.JButton btnLimpiarFiltros;
    private javax.swing.JComboBox<String> cmbFiltroEstado;
    private javax.swing.JComboBox<String> cmbFiltroVencimiento;
    private com.toedter.calendar.JDateChooser dcFiltroDesde;
    private com.toedter.calendar.JDateChooser dcFiltroHasta;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tablaCreditos;
    private javax.swing.JTextField txtFiltroCliente;
    // End of variables declaration//GEN-END:variables
}