package Vista;
 
import Modelo.Devoluciones;
import Modelo.DevolucionesDAO;
import Modelo.DevolucionesDAO.DetalleDevolucionRow;
import Modelo.DevolucionesDAO.DevolucionRow;
import Modelo.SesionUsuario;
import Modelo.VentasDAO;
import Util.GsFormatter;
import Util.ResizeUtil;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
 
public class FrmDevoluciones extends javax.swing.JInternalFrame {
 
    private final DevolucionesDAO dao = new DevolucionesDAO();
    private final VentasDAO ventasDAO = new VentasDAO();
 
    private DefaultTableModel modeloHistorial;
    private DefaultTableModel modeloDetalle;
    private DefaultTableModel modeloProductos;
 
    public FrmDevoluciones() {
        initComponents();
        setSize(900, 550);
        inicializarTablas();
        cargarHistorial();
        aplicarListenerRecursivo(this);
        ResizeUtil.hacerResponsive(this);   
 
        // Listener tabs
        jTabbedPane1.addChangeListener(e -> {
            if (jTabbedPane1.getSelectedIndex() == 1) cargarHistorial();
        });
 
        // Buscar venta
        btnBuscarVenta.addActionListener(e -> buscarVenta());
        txtNroVenta.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) buscarVenta();
            }
        });
 
        ButtonGroup bgTipo = new ButtonGroup();
        bgTipo.add(rbCompleta);
        bgTipo.add(rbParcial);
        rbCompleta.setSelected(true);
        
        // Seleccionar todo o parcial
        rbCompleta.addActionListener(e -> {
            modeloProductos.setRowCount(0);
            cargarProductosVenta(true);
        });
        rbParcial.addActionListener(e -> {
            modeloProductos.setRowCount(0);
            cargarProductosVenta(false);
        });
 
        // Confirmar devolución
        btnConfirmar.addActionListener(e -> confirmarDevolucion());
 
        // Ver detalle en historial
        tablaHistorial.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) verDetalleDevolucion();
            }
        });
    }
 
    private void inicializarTablas() {
        // Tabla historial
        modeloHistorial = new DefaultTableModel(
            new Object[][]{},
            new String[]{"ID_DEV", "NRO_VENTA", "FECHA", "TIPO", "MÉTODO", "TOTAL DEVUELTO", "USUARIO", "MOTIVO"}
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaHistorial.setModel(modeloHistorial);
        tablaHistorial.getColumnModel().getColumn(0).setMinWidth(0);
        tablaHistorial.getColumnModel().getColumn(0).setMaxWidth(0);
        aplicarRendererGs(tablaHistorial, 5);
 
        // Tabla productos para devolución
        modeloProductos = new DefaultTableModel(
            new Object[][]{},
            new String[]{"ID", "PRODUCTO", "PRECIO", "VENDIDO", "A DEVOLVER"}
        ) {
            @Override public boolean isCellEditable(int r, int c) { 
                return c == 4 && rbParcial.isSelected(); 
            }
        };
        tablaDetalle.setModel(modeloProductos);
        tablaDetalle.getColumnModel().getColumn(0).setMinWidth(0);
        tablaDetalle.getColumnModel().getColumn(0).setMaxWidth(0);
    }
 
    private void cargarHistorial() {
        modeloHistorial.setRowCount(0);
        for (DevolucionRow r : dao.obtenerHistorial()) {
            modeloHistorial.addRow(new Object[]{
                r.idDevolucion,
                r.idVenta,
                r.fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                r.tipoDevolucion,
                r.metodoReembolso,
                r.totalDevuelto,
                r.usuario,
                r.motivo
            });
        }
    }
 
    private void verDetalleDevolucion() {
        int fila = tablaHistorial.getSelectedRow();
        if (fila < 0) return;

        int idDevolucion = (int) modeloHistorial.getValueAt(fila, 0);
        int idVenta = (int) modeloHistorial.getValueAt(fila, 1);

        List<DetalleDevolucionRow> detalleDevolucion = dao.obtenerDetalle(idDevolucion);
        List<VentasDAO.DetalleRow> detalleOriginal = ventasDAO.obtenerDetalle(idVenta);

        DefaultTableModel modeloDet = new DefaultTableModel(
            new Object[][]{},
            new String[]{"PRODUCTO", "CANTIDAD DEV.", "PRECIO UNIT.", "SUBTOTAL", "FECHA"}
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (DetalleDevolucionRow d : detalleDevolucion) {
            modeloDet.addRow(new Object[]{
                d.producto,
                d.cantidadDevuelta,
                GsFormatter.format((long) d.precioUnitario) + " Gs",
                GsFormatter.format((long) d.subtotal) + " Gs",
                d.creadoEn != null ? d.creadoEn.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) : "-"
            });
        }
        JTable tblDet = new JTable(modeloDet);
        JScrollPane scrollDet = new JScrollPane(tblDet);
        scrollDet.setPreferredSize(new Dimension(700, 150));

       Object[] opciones = {"Ver Tickets", "Exportar PDF", "Cerrar"};
        int opcion = JOptionPane.showOptionDialog(this,
            new Object[]{
                "Devolución #" + idDevolucion +
                " | Venta #" + idVenta +
                " | Usuario: " + modeloHistorial.getValueAt(fila, 6) +
                " | Fecha: " + modeloHistorial.getValueAt(fila, 2),
                scrollDet
            },
            "Detalle Devolución",
            JOptionPane.YES_NO_CANCEL_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null, opciones, opciones[2]);

        if (opcion == 0) {
            mostrarTickets(idDevolucion, idVenta, detalleOriginal, detalleDevolucion);
        } else if (opcion == 1) {
            exportarDevolucionPDF(idDevolucion, idVenta, 
                modeloHistorial.getValueAt(fila, 6).toString(),
                modeloHistorial.getValueAt(fila, 2).toString(),
                modeloHistorial.getValueAt(fila, 4).toString(),
                modeloHistorial.getValueAt(fila, 5).toString(),
                detalleDevolucion);
        }
    }
    
    private void exportarDevolucionPDF(int idDevolucion, int idVenta,
        String usuario, String fecha, String metodo, String totalDevuelto,
        List<DetalleDevolucionRow> detalles) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("Devolucion_" + idDevolucion + ".pdf"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".pdf")) ruta += ".pdf";
            try {
                StringBuilder sb = new StringBuilder();
                sb.append("========================================\n");
                sb.append("         COMPROBANTE DE DEVOLUCIÓN      \n");
                sb.append("========================================\n");
                sb.append("Devolución N°: ").append(idDevolucion).append("\n");
                sb.append("Venta N°     : ").append(idVenta).append("\n");
                sb.append("Fecha        : ").append(fecha).append("\n");
                sb.append("Usuario      : ").append(usuario).append("\n");
                sb.append("Método       : ").append(metodo).append("\n");
                sb.append("----------------------------------------\n");
                sb.append(String.format("%-20s %6s %10s %12s%n",
                    "PRODUCTO", "CANT", "P.UNIT", "SUBTOTAL"));
                sb.append("----------------------------------------\n");
                for (DetalleDevolucionRow d : detalles) {
                    String nom = d.producto.length() > 20 ? d.producto.substring(0, 20) : d.producto;
                    sb.append(String.format("%-20s %6d %10s %12s%n",
                        nom, d.cantidadDevuelta,
                        GsFormatter.format((long) d.precioUnitario),
                        GsFormatter.format((long) d.subtotal)));
                }
                sb.append("========================================\n");
                sb.append("TOTAL DEVUELTO: ").append(totalDevuelto).append("\n");
                sb.append("========================================\n");

                Util.ExportadorPDF.exportarTexto(sb.toString(), ruta, "Devolución #" + idDevolucion);
                JOptionPane.showMessageDialog(this, "PDF exportado correctamente.");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error al exportar: " + e.getMessage());
            }
        }
    }
 
   private void mostrarTickets(int idDevolucion, int idVenta,
        List<VentasDAO.DetalleRow> detalleOriginal,
        List<DetalleDevolucionRow> detalleDevolucion) {
 
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("       TICKET ORIGINAL - VENTA #").append(idVenta).append("\n");
        sb.append("========================================\n");
        sb.append(String.format("%-20s %6s %10s%n", "PRODUCTO", "CANT", "SUBTOTAL"));
        sb.append("----------------------------------------\n");
        for (VentasDAO.DetalleRow d : detalleOriginal) {
            sb.append(String.format("%-20s %6d %10s%n",
                d.producto.length() > 20 ? d.producto.substring(0, 20) : d.producto,
                d.cantidad,
                GsFormatter.format((long) d.subtotal)));
        }
 
        sb.append("\n========================================\n");
        sb.append("       PRODUCTOS DEVUELTOS\n");
        sb.append("========================================\n");
        sb.append(String.format("%-20s %6s %10s%n", "PRODUCTO", "CANT", "SUBTOTAL"));
        sb.append("----------------------------------------\n");
        for (DetalleDevolucionRow d : detalleDevolucion) {
            sb.append(String.format("%-20s %6d %10s%n",
                d.producto.length() > 20 ? d.producto.substring(0, 20) : d.producto,
                d.cantidadDevuelta,
                GsFormatter.format((long) d.subtotal)));
        }
 
        JTextArea txtArea = new JTextArea(sb.toString());
        txtArea.setEditable(false);
        txtArea.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(txtArea);
        scroll.setPreferredSize(new Dimension(450, 400));
        JOptionPane.showMessageDialog(this, scroll, "Detalle Devolución #" + idDevolucion, JOptionPane.INFORMATION_MESSAGE);
    }
 
    // ======== NUEVA DEVOLUCIÓN ========
    private int idVentaSeleccionada = 0;
 
    private void buscarVenta() {
        String txt = txtNroVenta.getText().trim();
        if (txt.isEmpty()) return;
        try {
            idVentaSeleccionada = Integer.parseInt(txt);
            Modelo.Ventas venta = ventasDAO.obtenerPorId(idVentaSeleccionada);
            if (venta == null) {
                JOptionPane.showMessageDialog(this, "Venta no encontrada.");
                idVentaSeleccionada = 0;
                return;
            }
            
            // Verificar si ya tiene devolución completa
            if ("COMPLETA".equals(venta.getEstadoDevolucion())) {
                JOptionPane.showMessageDialog(this,
                    "Esta venta ya tiene una devolución COMPLETA registrada.\nNo se puede volver a devolver.",
                    "Devolución no permitida", JOptionPane.WARNING_MESSAGE);
                idVentaSeleccionada = 0;
                lblInfoVenta.setText("Ingrese el número de venta");
                return;
            }
            lblInfoVenta.setText("Venta #" + idVentaSeleccionada +
                " | Total: " + GsFormatter.format((long) venta.getTotalGs()) + " Gs" +
                " | Tipo: " + venta.getTipoPago());
            modeloProductos.setRowCount(0);
            rbCompleta.setSelected(true);
            cargarProductosVenta(true);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Ingrese un número de venta válido.");
        }
    }
 
    private void cargarProductosVenta(boolean completa) {
        if (idVentaSeleccionada == 0) return;
        modeloProductos.setRowCount(0);

        List<VentasDAO.DetalleRow> detalle = ventasDAO.obtenerDetalle(idVentaSeleccionada);

        // Restar cantidades ya devueltas anteriormente
        List<DevolucionesDAO.DetalleDevolucionRow> yaDevueltos = 
            dao.obtenerDetallesPorVenta(idVentaSeleccionada);

        for (VentasDAO.DetalleRow d : detalle) {
            for (DevolucionesDAO.DetalleDevolucionRow dev : yaDevueltos) {
                if (dev.idProducto == d.idProducto) {
                    d.cantidad -= dev.cantidadDevuelta;
                    d.subtotal = d.cantidad * d.precioUnitario;
                }
            }
        }
        // Eliminar productos sin stock disponible para devolver
        detalle.removeIf(d -> d.cantidad <= 0);

        for (VentasDAO.DetalleRow d : detalle) {
            int aDevolver = completa ? d.cantidad : 0;
            modeloProductos.addRow(new Object[]{
                d.idProducto,
                d.producto,
                GsFormatter.format((long) d.precioUnitario),
                d.cantidad,
                aDevolver
            });
        }
    }
 
    private void confirmarDevolucion() {
        if (idVentaSeleccionada == 0) {
            JOptionPane.showMessageDialog(this, "Busque una venta primero.");
            return;
        }
        if (modeloProductos.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No hay productos cargados.");
            return;
        }
        if (txtMotivo.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese el motivo de la devolución.");
            txtMotivo.requestFocus();
            return;
        }
 
        // Validar cantidades
        List<DetalleDevolucionRow> detalles = new ArrayList<>();
        double totalDevuelto = 0;
 
        for (int i = 0; i < modeloProductos.getRowCount(); i++) {
            int idProducto = (int) modeloProductos.getValueAt(i, 0);
            int vendido = (int) modeloProductos.getValueAt(i, 3);
            int aDevolver;
            try {
                aDevolver = Integer.parseInt(modeloProductos.getValueAt(i, 4).toString());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Cantidad inválida en fila " + (i + 1));
                return;
            }
            if (aDevolver < 0 || aDevolver > vendido) {
                JOptionPane.showMessageDialog(this,
                    "Cantidad a devolver inválida en " + modeloProductos.getValueAt(i, 1) +
                    ". Máximo: " + vendido);
                return;
            }
            if (aDevolver == 0) continue;
 
            double precioUnitario = Long.parseLong(
                modeloProductos.getValueAt(i, 2).toString().replace(".", "").trim()
            );
            double subtotal = aDevolver * precioUnitario;
            totalDevuelto += subtotal;
 
            detalles.add(new DetalleDevolucionRow(0, idProducto,
                modeloProductos.getValueAt(i, 1).toString(),
                aDevolver, precioUnitario, subtotal, null));
        }
 
        if (detalles.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay productos a devolver.");
            return;
        }
 
        String metodo = cmbMetodoReembolso.getSelectedItem().toString();
        String tipo = rbCompleta.isSelected() ? "COMPLETA" : "PARCIAL";
 
        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Confirmar devolución?\n\n" +
            "Tipo: " + tipo + "\n" +
            "Total a devolver: " + GsFormatter.format((long) totalDevuelto) + " Gs\n" +
            "Método: " + metodo,
            "Confirmar Devolución", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
 
        try {
            Devoluciones dev = new Devoluciones();
            dev.setIdVenta(idVentaSeleccionada);
            dev.setTipoDevolucion(tipo);
            dev.setMotivo(txtMotivo.getText().trim());
            dev.setMetodoReembolso(metodo);
            dev.setTotalDevuelto(totalDevuelto);
            if (SesionUsuario.getUsuarioActual() != null)
                dev.setIdUsuario(SesionUsuario.getUsuarioActual().getId_usuario());
 
            int idDev = dao.registrar(dev, detalles);
            JOptionPane.showMessageDialog(this,
                "¡Devolución registrada correctamente!\nID Devolución: " + idDev);
 
            // Limpiar
            txtNroVenta.setText("");
            txtMotivo.setText("");
            modeloProductos.setRowCount(0);
            lblInfoVenta.setText("Ingrese el número de venta");
            idVentaSeleccionada = 0;
 
            // Ir al historial
            jTabbedPane1.setSelectedIndex(1);
            cargarHistorial();
 
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
 
    private void aplicarRendererGs(JTable tabla, int columna) {
        tabla.getColumnModel().getColumn(columna).setCellRenderer(
            new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable t, Object v,
                        boolean sel, boolean foc, int r, int c) {
                    if (v instanceof Double)
                        v = GsFormatter.format(((Double) v).longValue()) + " Gs";
                    super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                    return this;
                }
            }
        );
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
        javax.swing.SwingUtilities.invokeLater(() -> {
            Util.TableMaximizeUtil.ajustar(pnlHistorial, jScrollPane2, tablaHistorial);
            Util.TableMaximizeUtil.ajustar(pnlProductos, jScrollPane1, tablaDetalle);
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

        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        txtNroVenta = new javax.swing.JTextField();
        btnBuscarVenta = new javax.swing.JButton();
        lblInfoVenta = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        rbCompleta = new javax.swing.JRadioButton();
        rbParcial = new javax.swing.JRadioButton();
        jLabel6 = new javax.swing.JLabel();
        cmbMetodoReembolso = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        txtMotivo = new javax.swing.JTextField();
        pnlProductos = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tablaDetalle = new javax.swing.JTable();
        jPanel4 = new javax.swing.JPanel();
        btnConfirmar = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        pnlHistorial = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tablaHistorial = new javax.swing.JTable();

        setClosable(true);
        setMaximizable(true);
        setTitle("DEVOLUCIONES");

        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel4.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel4.setText("NRO. VENTA:");
        jPanel3.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, 20));
        jPanel3.add(txtNroVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 10, 70, 20));

        btnBuscarVenta.setText("BUSCAR");
        jPanel3.add(btnBuscarVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 10, 110, 20));

        lblInfoVenta.setText("Venta #");
        jPanel3.add(lblInfoVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 10, 530, -1));

        jLabel5.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel5.setText("REEMBOLSO:");
        jPanel3.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 40, -1, 20));

        rbCompleta.setFont(new java.awt.Font("Inter", 0, 12)); // NOI18N
        rbCompleta.setText("COMPLETA");
        jPanel3.add(rbCompleta, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 40, -1, -1));

        rbParcial.setFont(new java.awt.Font("Inter", 0, 12)); // NOI18N
        rbParcial.setText("PARCIAL");
        rbParcial.addActionListener(this::rbParcialActionPerformed);
        jPanel3.add(rbParcial, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 40, -1, -1));

        jLabel6.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel6.setText("TIPO DE DEVOLUCION:");
        jPanel3.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 40, -1, 20));

        cmbMetodoReembolso.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "EFECTIVO", "TRANSFERENCIA" }));
        jPanel3.add(cmbMetodoReembolso, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 40, -1, 20));

        jLabel7.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel7.setText("MOTIVO:");
        jPanel3.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 70, -1, 20));
        jPanel3.add(txtMotivo, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 70, 770, 20));

        jPanel1.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 870, 100));

        pnlProductos.setBackground(new java.awt.Color(255, 255, 255));
        pnlProductos.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlProductos.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tablaDetalle.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tablaDetalle);

        pnlProductos.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 870, 280));

        jPanel1.add(pnlProductos, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 120, 870, 280));

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnConfirmar.setText("CONFIRMAR DEVOLUCION");
        jPanel4.add(btnConfirmar, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 10, -1, 40));

        jPanel1.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 410, 870, 60));

        jTabbedPane1.addTab("DEVOLUCION", jPanel1);

        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlHistorial.setBackground(new java.awt.Color(255, 255, 255));
        pnlHistorial.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlHistorial.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tablaHistorial.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane2.setViewportView(tablaHistorial);

        pnlHistorial.add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 870, 460));

        jPanel2.add(pnlHistorial, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 870, 460));

        jTabbedPane1.addTab("HISTORIAL DE DEVOLUCIONES", jPanel2);

        getContentPane().add(jTabbedPane1, java.awt.BorderLayout.PAGE_START);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void rbParcialActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbParcialActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rbParcialActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBuscarVenta;
    private javax.swing.JButton btnConfirmar;
    private javax.swing.JComboBox<String> cmbMetodoReembolso;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JLabel lblInfoVenta;
    private javax.swing.JPanel pnlHistorial;
    private javax.swing.JPanel pnlProductos;
    private javax.swing.JRadioButton rbCompleta;
    private javax.swing.JRadioButton rbParcial;
    private javax.swing.JTable tablaDetalle;
    private javax.swing.JTable tablaHistorial;
    private javax.swing.JTextField txtMotivo;
    private javax.swing.JTextField txtNroVenta;
    // End of variables declaration//GEN-END:variables
}
