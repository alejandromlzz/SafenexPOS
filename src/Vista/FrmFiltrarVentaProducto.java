package Vista;
 
import Modelo.VentasDAO;
import Modelo.VentasDAO.VentaProductoRow;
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
import com.toedter.calendar.JDateChooser;
 
public class FrmFiltrarVentaProducto extends javax.swing.JInternalFrame {
 
    private final VentasDAO ventasDAO = new VentasDAO();
    private DefaultTableModel modelo;
    private int idClienteSeleccionado = 0;
    private int idProductoSeleccionado = 0;
 
    public FrmFiltrarVentaProducto() {
        initComponents();
        setSize(new Dimension(900, 550));
        inicializarTabla();
        TableStyleUtil.estiloGris(tblVentas);
        aplicarListenerRecursivo(this);
        ResizeUtil.hacerResponsive(this);
 
        dcDesde.setDate(new java.util.Date());
        dcHasta.setDate(new java.util.Date());
        ((javax.swing.JTextField) dcDesde.getDateEditor().getUiComponent()).setEditable(false);
        ((javax.swing.JTextField) dcHasta.getDateEditor().getUiComponent()).setEditable(false);
    }
 
    private void inicializarTabla() {
        modelo = new DefaultTableModel(
            new Object[][]{},
            new String[]{"NRO_VENTA", "FECHA", "CLIENTE", "PRODUCTO", "CANTIDAD", "PRECIO UNIT.", "SUBTOTAL", "VENDEDOR", "USUARIO"}
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblVentas.setModel(modelo);
 
        tblVentas.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                if (value instanceof java.time.LocalDateTime localDateTime)
                    value = localDateTime
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                if (value instanceof Double aDouble)
                    value = GsFormatter.format(aDouble.longValue()) + " Gs";
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
                setForeground(isSelected ? table.getSelectionForeground() : Color.BLACK);
                return this;
            }
        });
        tblVentas.setAutoCreateRowSorter(true);
    }
    
    private void buscarCliente() {
        String texto = txtCliente.getText().trim();
        if (texto.isEmpty() || texto.equalsIgnoreCase("TODOS")) return;

        Modelo.ClientesDAO cliDAO = new Modelo.ClientesDAO();
        java.util.List<Modelo.Clientes> lista = cliDAO.buscarPorNombreOId(texto);

        if (lista == null || lista.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cliente no encontrado.");
            return;
        }
        if (lista.size() == 1) {
            txtCliente.setText(lista.get(0).getNombre());
            filtrar();
        } else {
            DialogSelecionarCliente dlg = new DialogSelecionarCliente(
                (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this), true);
            dlg.cargarClientes(lista);
            dlg.setVisible(true);
            if (dlg.isSeleccionRealizada() && dlg.getClienteSeleccionado() != null) {
                txtCliente.setText(dlg.getClienteSeleccionado().getNombre());
                filtrar();
            }
        }
    }

    private void buscarProducto() {
        String texto = txtProducto.getText().trim();
        if (texto.isEmpty()) return;

        Modelo.ProductosDAO prodDAO = new Modelo.ProductosDAO();

        // Intentar por código de barra primero
        Modelo.Productos p = prodDAO.buscarPorCodigoBarra(texto);
        if (p != null) {
            txtProducto.setText(p.getNombre());
            idProductoSeleccionado = p.getId_producto();
            filtrar();
            return;
        }

        // Intentar por ID
        try {
            int id = Integer.parseInt(texto);
            Modelo.Productos porId = prodDAO.buscarPorId(id);
            if (porId != null) {
                txtProducto.setText(porId.getNombre());
                idProductoSeleccionado = porId.getId_producto();
                filtrar();
                txtCliente.requestFocus();
                return;
            }
        } catch (NumberFormatException ignored) {}

        // Buscar por nombre
        java.util.List<Modelo.Productos> lista = prodDAO.buscarPorNombreOId(texto);
        if (lista == null || lista.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Producto no encontrado.");
            filtrar();
            return;
        }
        if (lista.size() == 1) {
            txtProducto.setText(lista.get(0).getNombre());
            idProductoSeleccionado = lista.get(0).getId_producto();
            filtrar();
        } else {
            DialogSeleccionarProducto dlg = new DialogSeleccionarProducto(
                (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this), true);
            dlg.cargarProductos(lista);
            dlg.setVisible(true);
            if (dlg.isSeleccionRealizada() && dlg.getProductoSeleccionado() != null) {
                txtProducto.setText(dlg.getProductoSeleccionado().getNombre());
                idProductoSeleccionado = dlg.getProductoSeleccionado().getId_producto();
                filtrar();
            }
        }
    }
 
    private void filtrar() {
        LocalDate desde = dcDesde.getDate() != null
            ? dcDesde.getDate().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate() : null;
        LocalDate hasta = dcHasta.getDate() != null
            ? dcHasta.getDate().toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate() : null;

        String busqueda = txtProducto.getText().trim();
        String cliente  = txtCliente.getText().trim();

        modelo.setRowCount(0);
        List<VentaProductoRow> lista = ventasDAO.filtrarPorProducto(
                                        idProductoSeleccionado > 0 ? null : txtProducto.getText().trim(),
                                        idClienteSeleccionado > 0 ? null : txtCliente.getText().trim(),
                                        idProductoSeleccionado,
                                        idClienteSeleccionado,
                                        desde, hasta);
        for (VentaProductoRow r : lista) {
            modelo.addRow(new Object[]{
                r.idVenta, r.fecha, r.cliente, r.producto,
                r.cantidad, r.precioUnitario, r.subtotal,
                r.vendedor, r.usuario
            });
        }
        lblResultados.setText("Resultados: " + lista.size());
    }
 
    private void filtrarHoy() {
        dcDesde.setDate(new java.util.Date());
        dcHasta.setDate(new java.util.Date());
        filtrar();
    }
 
    private void filtrarAyer() {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.add(java.util.Calendar.DAY_OF_MONTH, -1);
        dcDesde.setDate(cal.getTime());
        dcHasta.setDate(cal.getTime());
        filtrar();
    }
 
    private void filtrarSemana() {
        java.util.Calendar inicio = java.util.Calendar.getInstance();
        inicio.set(java.util.Calendar.DAY_OF_WEEK, inicio.getFirstDayOfWeek());
        dcDesde.setDate(inicio.getTime());
        dcHasta.setDate(new java.util.Date());
        filtrar();
    }
 
    private void limpiar() {
        txtCliente.setText("");
        dcDesde.setDate(new java.util.Date());
        dcHasta.setDate(new java.util.Date());
        modelo.setRowCount(0);
        lblResultados.setText("Resultados:");
        txtProducto.setText("");
        idClienteSeleccionado = 0;
        idProductoSeleccionado = 0;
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
        javax.swing.SwingUtilities.invokeLater(() ->
            Util.TableMaximizeUtil.ajustar(pnlTabla, jScrollPane1, tblVentas));
    }

    /* This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
    */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel3 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        dcDesde = new com.toedter.calendar.JDateChooser();
        jLabel3 = new javax.swing.JLabel();
        dcHasta = new com.toedter.calendar.JDateChooser();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        txtCliente = new javax.swing.JTextField();
        lblResultados = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        txtProducto = new javax.swing.JTextField();
        pnlTabla = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblVentas = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        btnHoy = new javax.swing.JButton();
        btnAyer = new javax.swing.JButton();
        btnEstaSemana = new javax.swing.JButton();
        btnFiltrar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        btnExportarExcel = new javax.swing.JButton();
        btnExportarPdf = new javax.swing.JButton();

        setClosable(true);
        setMaximizable(true);
        setTitle("FILTRO  DE  VENTA POR PRODUCTO");

        jPanel3.setBackground(new java.awt.Color(153, 255, 255));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel2.setText("PRODUCTO:");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, -1, 20));
        jPanel1.add(dcDesde, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 10, 160, 20));

        jLabel3.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel3.setText("HASTA:");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 10, -1, 20));
        jPanel1.add(dcHasta, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 10, 160, 20));

        jLabel4.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel4.setText("DESDE:");
        jPanel1.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, 20));

        jLabel5.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel5.setText("DESDE:");
        jPanel1.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, 20));

        txtCliente.setFont(new java.awt.Font("Inter", 1, 15)); // NOI18N
        txtCliente.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtClienteKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtClienteKeyReleased(evt);
            }
        });
        jPanel1.add(txtCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 90, 310, 20));

        lblResultados.setText("Resultados:");
        jPanel1.add(lblResultados, new org.netbeans.lib.awtextra.AbsoluteConstraints(480, 10, -1, -1));

        jLabel6.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel6.setText("CLIENTE:");
        jPanel1.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 90, -1, 20));

        txtProducto.setFont(new java.awt.Font("Inter", 1, 15)); // NOI18N
        txtProducto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtProductoKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtProductoKeyReleased(evt);
            }
        });
        jPanel1.add(txtProducto, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 50, 310, 20));

        jPanel3.add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 590, 140));

        pnlTabla.setBackground(new java.awt.Color(255, 255, 255));
        pnlTabla.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblVentas.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tblVentas);

        pnlTabla.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 870, 350));

        jPanel3.add(pnlTabla, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 160, -1, 350));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnHoy.setText("HOY");
        btnHoy.addActionListener(this::btnHoyActionPerformed);
        jPanel2.add(btnHoy, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 100, 30));

        btnAyer.setText("AYER");
        btnAyer.addActionListener(this::btnAyerActionPerformed);
        jPanel2.add(btnAyer, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 10, 90, 30));

        btnEstaSemana.setText("ESTA SEMANA");
        btnEstaSemana.addActionListener(this::btnEstaSemanaActionPerformed);
        jPanel2.add(btnEstaSemana, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 50, 200, 30));

        btnFiltrar.setText("FILTRAR");
        btnFiltrar.addActionListener(this::btnFiltrarActionPerformed);
        jPanel2.add(btnFiltrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 90, 200, 40));

        btnLimpiar.setText("LIMPIAR FILTROS");
        btnLimpiar.addActionListener(this::btnLimpiarActionPerformed);
        jPanel2.add(btnLimpiar, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 10, 40, 20));

        btnExportarExcel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/xlsx.png"))); // NOI18N
        btnExportarExcel.addActionListener(this::btnExportarExcelActionPerformed);
        jPanel2.add(btnExportarExcel, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 40, 40, 40));

        btnExportarPdf.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/archivo-pdf.png"))); // NOI18N
        btnExportarPdf.addActionListener(this::btnExportarPdfActionPerformed);
        jPanel2.add(btnExportarPdf, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 90, 40, 40));

        jPanel3.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(610, 10, 270, 140));

        getContentPane().add(jPanel3, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnExportarExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarExcelActionPerformed
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("Productos.xlsx"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".xlsx")) ruta += ".xlsx";

            try {
                ExportadorExcel.exportar(tblVentas, ruta);
                JOptionPane.showMessageDialog(this, "Excel creado exitosamente");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnExportarExcelActionPerformed

    private void btnExportarPdfActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarPdfActionPerformed
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("Productos.pdf"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".pdf")) ruta += ".pdf";

            try {
                ExportadorPDF.exportar(tblVentas, ruta, "LISTA DE PRODUCTOS");
                JOptionPane.showMessageDialog(this, "PDF creado exitosamente");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnExportarPdfActionPerformed

    private void btnHoyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHoyActionPerformed
        filtrarHoy();
    }//GEN-LAST:event_btnHoyActionPerformed

    private void btnAyerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAyerActionPerformed
        filtrarAyer();
    }//GEN-LAST:event_btnAyerActionPerformed

    private void btnEstaSemanaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEstaSemanaActionPerformed
        filtrarSemana();
    }//GEN-LAST:event_btnEstaSemanaActionPerformed

    private void btnFiltrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFiltrarActionPerformed
        filtrar();
    }//GEN-LAST:event_btnFiltrarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiar();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void txtClienteKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtClienteKeyPressed
        if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) buscarCliente();
        if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) filtrar();
    }//GEN-LAST:event_txtClienteKeyPressed

    private void txtClienteKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtClienteKeyReleased
        txtCliente.setText(txtCliente.getText().toUpperCase());
    }//GEN-LAST:event_txtClienteKeyReleased

    private void txtProductoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtProductoKeyPressed
        if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) buscarProducto();
    }//GEN-LAST:event_txtProductoKeyPressed

    private void txtProductoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtProductoKeyReleased
        txtProducto.setText(txtProducto.getText().toUpperCase());
    }//GEN-LAST:event_txtProductoKeyReleased

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAyer;
    private javax.swing.JButton btnEstaSemana;
    private javax.swing.JButton btnExportarExcel;
    private javax.swing.JButton btnExportarPdf;
    private javax.swing.JButton btnFiltrar;
    private javax.swing.JButton btnHoy;
    private javax.swing.JButton btnLimpiar;
    private com.toedter.calendar.JDateChooser dcDesde;
    private com.toedter.calendar.JDateChooser dcHasta;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblResultados;
    private javax.swing.JPanel pnlTabla;
    private javax.swing.JTable tblVentas;
    private javax.swing.JTextField txtCliente;
    private javax.swing.JTextField txtProducto;
    // End of variables declaration//GEN-END:variables
}