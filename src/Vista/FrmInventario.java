package Vista;

import Modelo.Conexion;
import Util.AtajosUtil;
import java.awt.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import Util.ExportadorExcel;
import Util.ExportadorPDF;
import Util.MilesRenderer;
import Util.TableSearchUtil;
import javax.swing.JFileChooser;

public class FrmInventario extends javax.swing.JInternalFrame {
    
    private TableSearchUtil buscadorClientes;
    
    public FrmInventario() {
        initComponents();
        AtajosUtil.registrarEsc(this);
        setSize(1200, 600);
        cargarProductos(null);
        aplicarFormatoPrecios();
        aplicarListenerRecursivo(this);
        configurarBordesFoco();
        buscadorClientes = new TableSearchUtil(tblVerProductos, txtBuscarProductos, 1);
        
        // Estilo cabecera
        tblVerProductos.getTableHeader().setBackground(new Color(49, 140, 231));
        tblVerProductos.getTableHeader().setForeground(Color.WHITE);
        tblVerProductos.getTableHeader().setFont(new java.awt.Font("Inter", java.awt.Font.BOLD, 13));
        tblVerProductos.getTableHeader().setReorderingAllowed(false);
        tblVerProductos.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 30));
        tblVerProductos.setRowHeight(24);
        tblVerProductos.setShowGrid(false);
        tblVerProductos.setIntercellSpacing(new java.awt.Dimension(0, 0));
    }
    
    private void cargarProductos(String filtro) {

        String sql = """
        SELECT p.id_producto, p.nombre, p.precio_compra, p.precio_venta, p.stock, p.categoria, p.codigo_barra,
        ROUND(GREATEST(COALESCE(pra.precio_especial, (p.precio_compra*(1+cfg.margen_base/100))*(1-ra.descuento_porcentaje/100)), (p.precio_compra*(1+cfg.margen_minimo/100)))) AS precio_a,
        ROUND(GREATEST(COALESCE(prb.precio_especial, (p.precio_compra*(1+cfg.margen_base/100))*(1-rb.descuento_porcentaje/100)), (p.precio_compra*(1+cfg.margen_minimo/100)))) AS precio_b,
        ROUND(GREATEST(COALESCE(prc.precio_especial, (p.precio_compra*(1+cfg.margen_base/100))*(1-rc.descuento_porcentaje/100)), (p.precio_compra*(1+cfg.margen_minimo/100)))) AS precio_c,
        ROUND(GREATEST(COALESCE(prm.precio_especial, (p.precio_compra*(1+cfg.margen_base/100))*(1-rm.descuento_porcentaje/100)), (p.precio_compra*(1+cfg.margen_minimo/100)))) AS precio_mayorista
        FROM productos p
        CROSS JOIN config_precios cfg
        JOIN rol_cliente ra ON ra.nombre_rol='A'
        JOIN rol_cliente rb ON rb.nombre_rol='B'
        JOIN rol_cliente rc ON rc.nombre_rol='C'
        JOIN rol_cliente rm ON rm.nombre_rol='MAYORISTA'
        LEFT JOIN precio_por_rol pra ON pra.id_producto=p.id_producto AND pra.id_rol=ra.id_rol
        LEFT JOIN precio_por_rol prb ON prb.id_producto=p.id_producto AND prb.id_rol=rb.id_rol
        LEFT JOIN precio_por_rol prc ON prc.id_producto=p.id_producto AND prc.id_rol=rc.id_rol
        LEFT JOIN precio_por_rol prm ON prm.id_producto=p.id_producto AND prm.id_rol=rm.id_rol
        WHERE cfg.id_config=1
        """;

        if (filtro != null && !filtro.isBlank()) {
            sql += " AND (p.nombre ILIKE ? OR p.codigo_barra ILIKE ?)";
        }

        sql += " ORDER BY p.id_producto";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (filtro != null && !filtro.isBlank()) {
                ps.setString(1, "%" + filtro + "%");
                ps.setString(2, "%" + filtro + "%");
            }

            ResultSet rs = ps.executeQuery();

            DefaultTableModel model = (DefaultTableModel) tblVerProductos.getModel();
            model.setRowCount(0);

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id_producto"),
                        rs.getString("nombre"),
                        rs.getInt("stock"),
                        rs.getLong("precio_compra"),
                        rs.getLong("precio_venta"),  
                        rs.getString("categoria"),
                        rs.getString("codigo_barra"),
                        rs.getLong("precio_a"),
                        rs.getLong("precio_b"),
                        rs.getLong("precio_c"),
                        rs.getLong("precio_mayorista")
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error cargando productos: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public void aplicarFormatoPrecios() {
        MilesRenderer r = new MilesRenderer();
        for (int i : new int[]{2,3,4,7,8,9,10}) {
            tblVerProductos.getColumnModel().getColumn(i).setCellRenderer(r);
        }
    }
    
    public void configurarBordesFoco(){
        JTextField[] campos = {txtBuscarProductos};
        Color celeste = new Color(0, 191, 255);
        
        for (JTextField campo : campos) {
            String titulo = "";
            if (campo.getBorder() instanceof javax.swing.border.TitledBorder){
                titulo = ((javax.swing.border.TitledBorder) campo.getBorder()).getTitle();
            }
            final String tituloFinal = titulo;
            campo.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusGained(java.awt.event.FocusEvent evt){
                    campo.setBorder(javax.swing.BorderFactory.createTitledBorder(
                        javax.swing.BorderFactory.createLineBorder(celeste, 1),
                        tituloFinal
                    ));
                }
                
                @Override
                public void focusLost(java.awt.event.FocusEvent evt){
                    campo.setBorder(javax.swing.BorderFactory.createTitledBorder(tituloFinal));
                }
            });
        }
    }
    
    private void aplicarListenerRecursivo(java.awt.Component componente) {
        componente.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                try {
                    setSelected(true);
                    toFront();
                    if (getParent() instanceof javax.swing.JLayeredPane jLayeredPane) {
                        jLayeredPane.moveToFront(FrmInventario.this);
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
    
    /* This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
    */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        txtBuscarProductos = new javax.swing.JTextField();
        btnExportarExcel = new javax.swing.JButton();
        btnExportarPdf = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblVerProductos = new javax.swing.JTable();

        setClosable(true);
        setMaximizable(true);
        setTitle("INVENTARIO");

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setMinimumSize(new java.awt.Dimension(300, 206));
        jPanel1.setPreferredSize(new java.awt.Dimension(80, 60));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtBuscarProductos.setBorder(javax.swing.BorderFactory.createTitledBorder("BUSCAR PRODUCTO:"));
        txtBuscarProductos.addActionListener(this::txtBuscarProductosActionPerformed);
        txtBuscarProductos.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBuscarProductosKeyReleased(evt);
            }
        });
        jPanel1.add(txtBuscarProductos, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 270, 40));

        btnExportarExcel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/xlsx.png"))); // NOI18N
        btnExportarExcel.addActionListener(this::btnExportarExcelActionPerformed);
        jPanel1.add(btnExportarExcel, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 10, 40, 40));

        btnExportarPdf.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/archivo-pdf.png"))); // NOI18N
        btnExportarPdf.addActionListener(this::btnExportarPdfActionPerformed);
        jPanel1.add(btnExportarPdf, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 10, 40, 40));

        getContentPane().add(jPanel1, java.awt.BorderLayout.PAGE_START);

        tblVerProductos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "PRODUCTO", "STOCK", "PRECIO_COMPRA", "PRECIO_VENTA", "CATEGORIA", "COD_BARRA", "PRECIO_A", "PRECIO_B", "PRECIO_C", "PRECIO_MAYORISTA"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblVerProductos);
        if (tblVerProductos.getColumnModel().getColumnCount() > 0) {
            tblVerProductos.getColumnModel().getColumn(0).setMinWidth(50);
            tblVerProductos.getColumnModel().getColumn(0).setPreferredWidth(50);
            tblVerProductos.getColumnModel().getColumn(0).setMaxWidth(60);
        }

        getContentPane().add(jScrollPane1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtBuscarProductosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarProductosActionPerformed
        
    }//GEN-LAST:event_txtBuscarProductosActionPerformed

    private void txtBuscarProductosKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBuscarProductosKeyReleased
        txtBuscarProductos.setText(txtBuscarProductos.getText().toUpperCase());
    }//GEN-LAST:event_txtBuscarProductosKeyReleased

    private void btnExportarExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarExcelActionPerformed
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("Productos.xlsx"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".xlsx")) ruta += ".xlsx";

            try {
                ExportadorExcel.exportar(tblVerProductos, ruta);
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
                ExportadorPDF.exportar(tblVerProductos, ruta, "LISTA DE PRODUCTOS");
                JOptionPane.showMessageDialog(this, "PDF creado exitosamente");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnExportarPdfActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnExportarExcel;
    private javax.swing.JButton btnExportarPdf;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblVerProductos;
    private javax.swing.JTextField txtBuscarProductos;
    // End of variables declaration//GEN-END:variables
}