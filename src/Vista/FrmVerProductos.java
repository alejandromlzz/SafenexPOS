package Vista;

import Modelo.Conexion;
import Modelo.Productos;
import java.awt.Color;
import java.awt.Component;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import Util.ExportadorExcel;
import Util.ExportadorPDF;
import Util.MilesRenderer;
import javax.swing.JFileChooser;


public class FrmVerProductos extends javax.swing.JInternalFrame {
    Modelo.Productos pro = new Modelo.Productos();
    Modelo.ProductosDAO proDao = new Modelo.ProductosDAO();
    DefaultTableModel modelo = new DefaultTableModel();
    public FrmVerProductos() {
        initComponents();
        this.setSize(1200, 600);
        ListarTabla();
        buscarProducto(title);
        aplicarFormatoPrecios();
        ajustarAnchoColumnas();
        aplicarListenerRecursivo(this);
        configurarBordesFoco();
    }
    
    /**
    * Método que agrega el MouseListener a todos los componentes del formulario
    * de manera recursiva para que cualquier clic traiga el formulario al frente
    */
    private void aplicarListenerRecursivo(java.awt.Component componente) {
        // Agregar el listener al componente actual
        componente.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                try {
                    setSelected(true);
                    toFront();
                    if (getParent() instanceof javax.swing.JLayeredPane) {
                        ((javax.swing.JLayeredPane)getParent()).moveToFront(FrmVerProductos.this);
                    }
                } catch (java.beans.PropertyVetoException ex) {
                    System.err.println("Error al traer formulario al frente: " + ex.getMessage());
                }
            }
        });
        
        // Si el componente es un contenedor, aplicar recursivamente a sus hijos
        if (componente instanceof java.awt.Container) {
            java.awt.Container contenedor = (java.awt.Container) componente;
            for (java.awt.Component hijo : contenedor.getComponents()) {
                aplicarListenerRecursivo(hijo);
            }
        }
    }
    
    private void ListarTabla() {
        String sql =
            "SELECT p.id_producto, p.nombre, p.precio_compra, p.precio_venta, p.stock, p.categoria, p.codigo_barra, " +
            "ROUND(GREATEST(COALESCE(pra.precio_especial, (p.precio_compra*(1+cfg.margen_base/100))*(1-ra.descuento_porcentaje/100)), (p.precio_compra*(1+cfg.margen_minimo/100)))) AS precio_a, " +
            "ROUND(GREATEST(COALESCE(prb.precio_especial, (p.precio_compra*(1+cfg.margen_base/100))*(1-rb.descuento_porcentaje/100)), (p.precio_compra*(1+cfg.margen_minimo/100)))) AS precio_b, " +
            "ROUND(GREATEST(COALESCE(prc.precio_especial, (p.precio_compra*(1+cfg.margen_base/100))*(1-rc.descuento_porcentaje/100)), (p.precio_compra*(1+cfg.margen_minimo/100)))) AS precio_c, " +
            "ROUND(GREATEST(COALESCE(prm.precio_especial, (p.precio_compra*(1+cfg.margen_base/100))*(1-rm.descuento_porcentaje/100)), (p.precio_compra*(1+cfg.margen_minimo/100)))) AS precio_mayorista " +
            "FROM productos p " +
            "CROSS JOIN config_precios cfg " +
            "JOIN rol_cliente ra ON ra.nombre_rol='A' " +
            "JOIN rol_cliente rb ON rb.nombre_rol='B' " +
            "JOIN rol_cliente rc ON rc.nombre_rol='C' " +
            "JOIN rol_cliente rm ON rm.nombre_rol='MAYORISTA' " +
            "LEFT JOIN precio_por_rol pra ON pra.id_producto=p.id_producto AND pra.id_rol=ra.id_rol " +
            "LEFT JOIN precio_por_rol prb ON prb.id_producto=p.id_producto AND prb.id_rol=rb.id_rol " +
            "LEFT JOIN precio_por_rol prc ON prc.id_producto=p.id_producto AND prc.id_rol=rc.id_rol " +
            "LEFT JOIN precio_por_rol prm ON prm.id_producto=p.id_producto AND prm.id_rol=rm.id_rol " +
            "WHERE cfg.id_config=1 " +
            "ORDER BY p.id_producto";

        try (java.sql.Connection con = Modelo.Conexion.getConnection();
             java.sql.PreparedStatement ps = con.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery()) {

            javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tblVerProductos.getModel();
            model.setRowCount(0);

            while (rs.next()) {

                long compra = rs.getLong("precio_compra");
                long venta  = rs.getLong("precio_venta");

                long a = rs.getLong("precio_a");
                long b = rs.getLong("precio_b");
                long c = rs.getLong("precio_c");
                long m = rs.getLong("precio_mayorista");

                model.addRow(new Object[] {
                    rs.getInt("id_producto"),
                    rs.getString("nombre"),
                    Util.GsFormatter.format(compra),
                    Util.GsFormatter.format(venta),
                    rs.getInt("stock"),
                    rs.getString("categoria"),
                    rs.getString("codigo_barra"),
                    Util.GsFormatter.format(a),
                    Util.GsFormatter.format(b),
                    Util.GsFormatter.format(c),
                    Util.GsFormatter.format(m)
                });
            }

        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error cargando productos: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public void ajustarAnchoColumnas() {
        // Obtenemos el modelo de columnas
        javax.swing.table.TableColumnModel columnModel = tblVerProductos.getColumnModel();

        // Definimos los anchos (ID, NOMBRE, P_COMPRA, P_VENTA, STOCK, CATEGORIA, COD_BARRA)
        columnModel.getColumn(0).setPreferredWidth(40);  // ID (pequeño)
        columnModel.getColumn(1).setPreferredWidth(300); // NOMBRE (más ancho)
        columnModel.getColumn(2).setPreferredWidth(100); // PRECIO COMPRA
        columnModel.getColumn(3).setPreferredWidth(100); // PRECIO VENTA
        columnModel.getColumn(4).setPreferredWidth(60);  // STOCK
        columnModel.getColumn(5).setPreferredWidth(120); // CATEGORIA
        columnModel.getColumn(6).setPreferredWidth(120); // CODIGO DE BARRA

        // Si quieres que el ID NO se pueda mover ni cambiar de tamaño:
        columnModel.getColumn(0).setMinWidth(40);
        columnModel.getColumn(0).setMaxWidth(40);
    }
    
    public void aplicarFormatoPrecios() {
        MilesRenderer renderer = new MilesRenderer();
        // PRECIO COMPRA
        tblVerProductos.getColumnModel().getColumn(2).setCellRenderer(renderer);
        // PRECIO VENTA
        tblVerProductos.getColumnModel().getColumn(3).setCellRenderer(renderer);
        // STOCK
        tblVerProductos.getColumnModel().getColumn(4).setCellRenderer(renderer);
        // PRECIO A
        tblVerProductos.getColumnModel().getColumn(7).setCellRenderer(renderer);
        // PRECIO B
        tblVerProductos.getColumnModel().getColumn(8).setCellRenderer(renderer);
        // PRECIO C
        tblVerProductos.getColumnModel().getColumn(9).setCellRenderer(renderer);
        // PRECIO MAYORISTA
        tblVerProductos.getColumnModel().getColumn(10).setCellRenderer(renderer);
    }

    private void buscarProducto(String texto) {
        DefaultTableModel modelo = (DefaultTableModel) tblVerProductos.getModel();
        modelo.setRowCount(0);

        try {
            Conexion conexion = new Conexion();
            Connection con = conexion.getConnection();
            String sql = "SELECT * FROM productos WHERE nombre LIKE ? OR codigo_barra LIKE ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, "%" + texto + "%");
            ps.setString(2, "%" + texto + "%");

            ResultSet rs = ps.executeQuery();

            while(rs.next()) {
                modelo.addRow(new Object[]{
                    rs.getInt("id_producto"),
                    rs.getString("nombre"),
                    rs.getDouble("precio_compra"),
                    rs.getDouble("precio_venta"),
                    rs.getInt("stock"),
                    rs.getString("categoria"),
                    rs.getString("codigo_barra")
                });
            }

            if(modelo.getRowCount() == 0) {
                ListarTabla();
            }

            rs.close();
            ps.close();
            con.close();

        } catch(Exception e) {
            JOptionPane.showMessageDialog(this, "Error al buscar: " + e.getMessage());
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
    
    /**
     * This method is called from within the constructor to initialize the form.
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
        setTitle("TABLA DE PRODUCTOS");

        txtBuscarProductos.setBorder(javax.swing.BorderFactory.createTitledBorder("BUSCAR PRODUCTO:"));
        txtBuscarProductos.addActionListener(this::txtBuscarProductosActionPerformed);
        txtBuscarProductos.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBuscarProductosKeyReleased(evt);
            }
        });

        btnExportarExcel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/xlsx.png"))); // NOI18N
        btnExportarExcel.addActionListener(this::btnExportarExcelActionPerformed);

        btnExportarPdf.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/archivo-pdf.png"))); // NOI18N
        btnExportarPdf.addActionListener(this::btnExportarPdfActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(txtBuscarProductos, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnExportarExcel, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnExportarPdf, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnExportarExcel, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtBuscarProductos, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnExportarPdf, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(13, 13, 13))
        );

        getContentPane().add(jPanel1, java.awt.BorderLayout.PAGE_START);

        tblVerProductos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "PRODUCTO", "PRECIO_COMPRA", "PRECIO_VENTA", "STOCK", "CATEGORIA", "COD_BARRA", "PRECIO_A", "PRECIO_B", "PRECIO_C", "PRECIO_MAYORISTA"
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

        getContentPane().add(jScrollPane1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtBuscarProductosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarProductosActionPerformed
        
    }//GEN-LAST:event_txtBuscarProductosActionPerformed

    private void txtBuscarProductosKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBuscarProductosKeyReleased
        txtBuscarProductos.setText(txtBuscarProductos.getText().toUpperCase());
        String texto = txtBuscarProductos.getText().trim();
        if(texto.isEmpty() || texto.equals("BUSCAR PRODUCTO:")) {
            ListarTabla();
        } else {
            buscarProducto(texto);
        }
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
