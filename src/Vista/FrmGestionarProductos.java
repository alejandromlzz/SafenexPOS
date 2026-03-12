package Vista;

import Modelo.Conexion;
import Modelo.Productos;
import Modelo.ProductosDAO;
import java.awt.Color;
import java.sql.Connection; 
import java.util.List;
import javax.swing.table.DefaultTableModel;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Component;
import java.awt.event.KeyEvent;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JTextField;
import Util.ExportadorExcel;
import Util.ExportadorPDF;
import javax.swing.JFileChooser;
import Util.GsFormatter;
import Util.MilesRenderer;
import Util.ResizeUtil;
import Util.TableSearchUtil;

public class FrmGestionarProductos extends javax.swing.JInternalFrame {
    Modelo.Productos pro = new Modelo.Productos();
    Modelo.ProductosDAO proDao = new Modelo.ProductosDAO();
    int idSeleccionado = 0;
    DefaultTableModel modelo = new DefaultTableModel();
    private TableSearchUtil buscador;
    public FrmGestionarProductos() {
        initComponents();
        this.setSize(900, 550);
        listar();
        txtBuscarProducto.setBorder(javax.swing.BorderFactory.createTitledBorder("BUSCAR PRODUCTO:"));
        ajustarAnchoColumnas();
        aplicarFormatoPrecios();
        aplicarListenerRecursivo(this);
        configurarBordesFoco();
        ResizeUtil.hacerResponsive(this);
        buscador = new TableSearchUtil(tblActualizarProductos, txtBuscarProducto, 1);
    }
    
    @Override
    public void setMaximum(boolean maximum) throws java.beans.PropertyVetoException {
        super.setMaximum(maximum);
        javax.swing.SwingUtilities.invokeLater(() -> {
            Util.TableMaximizeUtil.ajustar(jPanel1, jScrollPane1, tblActualizarProductos);
        });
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
                        ((javax.swing.JLayeredPane)getParent()).moveToFront(FrmGestionarProductos.this);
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
    
    public void listar() {
        List<Productos> lista = proDao.listarProductos(); // Reutilizas el método del DAO
        modelo = (DefaultTableModel) tblActualizarProductos.getModel(); 
        modelo.setRowCount(0);
        Object[] ob = new Object[8];
        for (int i = 0; i < lista.size(); i++) {
            ob[0] = lista.get(i).getId_producto();
            ob[1] = lista.get(i).getNombre();
            ob[2] = lista.get(i).getPrecio_compra();
            ob[3] = lista.get(i).getPrecio_venta();
            ob[4] = lista.get(i).getStock();
            ob[5] = lista.get(i).getCategoria();
            ob[6] = lista.get(i).getCodigo_barra();
            ob[7] = lista.get(i).getMarca();
            modelo.addRow(ob);
        }
        tblActualizarProductos.setModel(modelo);
    }
    
    public void ajustarAnchoColumnas() {
        // Obtenemos el modelo de columnas
        javax.swing.table.TableColumnModel columnModel = tblActualizarProductos.getColumnModel();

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
        tblActualizarProductos.getColumnModel().getColumn(2).setCellRenderer(renderer);
        // PRECIO VENTA
        tblActualizarProductos.getColumnModel().getColumn(3).setCellRenderer(renderer);
        // STOCK
        tblActualizarProductos.getColumnModel().getColumn(4).setCellRenderer(renderer);
    }
    
    private void buscarProducto(String texto) {
        DefaultTableModel modelo = (DefaultTableModel) tblActualizarProductos.getModel();
        modelo.setRowCount(0);

        try {
            Conexion conexion = new Conexion();
            Connection con = conexion.getConnection();
            String sql = "SELECT * FROM productos WHERE nombre LIKE ? OR codigo_barra LIKE ? OR marca LIKE ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, "%" + texto + "%");
            ps.setString(2, "%" + texto + "%");
            ps.setString(3, "%" + texto + "%");

            ResultSet rs = ps.executeQuery();

            while(rs.next()) {
                modelo.addRow(new Object[]{
                    rs.getInt("id_producto"),
                    rs.getString("nombre"),
                    rs.getDouble("precio_compra"),
                    rs.getDouble("precio_venta"),
                    rs.getInt("stock"),
                    rs.getString("categoria"),
                    rs.getString("codigo_barra"),
                    rs.getString("marca")
                });
            }

            if(modelo.getRowCount() == 0) {
                listar();
            }

            rs.close();
            ps.close();
            con.close();

        } catch(Exception e) {
            JOptionPane.showMessageDialog(this, "Error al buscar: " + e.getMessage());
        }
    }
    
    public void configurarBordesFoco(){
        JTextField[] campos = {txtNombre, txtPrecioC, txtPrecioV, txtStock, txtCat, txtCod, txtBuscarProducto, txtMarca};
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
    
    private void limpiarCampos() {
        txtCod.setText("");
        txtNombre.setText("");
        txtPrecioC.setText("");
        txtPrecioV.setText("");
        txtStock.setText("");
        txtCat.setText("");
        txtMarca.setText("");
        txtNombre.requestFocus(); // Pone el cursor de nuevo en el nombre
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
        jScrollPane1 = new javax.swing.JScrollPane();
        tblActualizarProductos = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        btnActualizarProductos = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        txtBuscarProducto = new javax.swing.JTextField();
        btnExportarExcel = new javax.swing.JButton();
        btnExportarPdf = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        txtCat = new javax.swing.JTextField();
        txtNombre = new javax.swing.JTextField();
        txtPrecioC = new javax.swing.JTextField();
        txtPrecioV = new javax.swing.JTextField();
        txtStock = new javax.swing.JTextField();
        txtCod = new javax.swing.JTextField();
        txtMarca = new javax.swing.JTextField();

        setClosable(true);
        setMaximizable(true);
        setTitle("GESTIONAR PRODUCTOS");
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblActualizarProductos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "NOMBRE_PRODUCTO", "PRECIO_COMPRA", "PRECIO_VENTA", "STOCK", "CATEGORIA", "COD_BARRA", "MARCA"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblActualizarProductos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblActualizarProductosMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblActualizarProductos);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 870, 330));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 870, 330));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnActualizarProductos.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnActualizarProductos.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/guardar-datos.png"))); // NOI18N
        btnActualizarProductos.setText("GUARDAR CAMBIOS");
        btnActualizarProductos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnActualizarProductosMouseClicked(evt);
            }
        });
        btnActualizarProductos.addActionListener(this::btnActualizarProductosActionPerformed);
        jPanel2.add(btnActualizarProductos, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, 230, 41));

        btnEliminar.setBackground(new java.awt.Color(255, 0, 0));
        btnEliminar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnEliminar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/carpetaDelete.png"))); // NOI18N
        btnEliminar.addActionListener(this::btnEliminarActionPerformed);
        jPanel2.add(btnEliminar, new org.netbeans.lib.awtextra.AbsoluteConstraints(110, 110, 42, 41));

        txtBuscarProducto.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createTitledBorder("BUSCAR PRODUCTO:")));
        txtBuscarProducto.addActionListener(this::txtBuscarProductoActionPerformed);
        txtBuscarProducto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtBuscarProductoKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBuscarProductoKeyReleased(evt);
            }
        });
        jPanel2.add(txtBuscarProducto, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 230, -1));

        btnExportarExcel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/xlsx.png"))); // NOI18N
        btnExportarExcel.addActionListener(this::btnExportarExcelActionPerformed);
        jPanel2.add(btnExportarExcel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 110, 40, 40));

        btnExportarPdf.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/archivo-pdf.png"))); // NOI18N
        btnExportarPdf.addActionListener(this::btnExportarPdfActionPerformed);
        jPanel2.add(btnExportarPdf, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 110, 40, 40));

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 350, 250, 160));

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtCat.setBorder(javax.swing.BorderFactory.createTitledBorder("CATEGORIA:"));
        txtCat.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtCatKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCatKeyReleased(evt);
            }
        });
        jPanel3.add(txtCat, new org.netbeans.lib.awtextra.AbsoluteConstraints(413, 11, 188, -1));

        txtNombre.setBorder(javax.swing.BorderFactory.createTitledBorder("NOMBRE:"));
        txtNombre.addActionListener(this::txtNombreActionPerformed);
        txtNombre.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtNombreKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtNombreKeyReleased(evt);
            }
        });
        jPanel3.add(txtNombre, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 188, -1));

        txtPrecioC.setBorder(javax.swing.BorderFactory.createTitledBorder("PRECIO DE COMPRA:"));
        txtPrecioC.addActionListener(this::txtPrecioCActionPerformed);
        txtPrecioC.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtPrecioCKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtPrecioCKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtPrecioCKeyTyped(evt);
            }
        });
        jPanel3.add(txtPrecioC, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 60, 188, -1));

        txtPrecioV.setBorder(javax.swing.BorderFactory.createTitledBorder("PRECIO DE VENTA:"));
        txtPrecioV.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtPrecioVKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtPrecioVKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtPrecioVKeyTyped(evt);
            }
        });
        jPanel3.add(txtPrecioV, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 10, 188, -1));

        txtStock.setBorder(javax.swing.BorderFactory.createTitledBorder("CANTIDAD:"));
        txtStock.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtStockKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtStockKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtStockKeyTyped(evt);
            }
        });
        jPanel3.add(txtStock, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, 188, -1));

        txtCod.setBorder(javax.swing.BorderFactory.createTitledBorder("CODIGO DE BARRA:"));
        txtCod.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtCodKeyPressed(evt);
            }
        });
        jPanel3.add(txtCod, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 60, 188, -1));

        txtMarca.setBorder(javax.swing.BorderFactory.createTitledBorder("MARCA:"));
        txtMarca.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtMarcaKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtMarcaKeyReleased(evt);
            }
        });
        jPanel3.add(txtMarca, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 110, 190, -1));

        getContentPane().add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 350, 610, 160));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void tblActualizarProductosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblActualizarProductosMouseClicked
        int fila = tblActualizarProductos.getSelectedRow();

        if (fila >= 0) {
            // Obtener valores de forma segura
            Object idObj = tblActualizarProductos.getValueAt(fila, 0);
            Object nombreObj = tblActualizarProductos.getValueAt(fila, 1);
            Object precioCObj = tblActualizarProductos.getValueAt(fila, 2);
            Object precioVObj = tblActualizarProductos.getValueAt(fila, 3);
            Object stockObj = tblActualizarProductos.getValueAt(fila, 4);
            Object catObj = tblActualizarProductos.getValueAt(fila, 5);
            Object codObj = tblActualizarProductos.getValueAt(fila, 6);
            Object marcaObj = tblActualizarProductos.getValueAt(fila, 7);

            // Cargar datos validando null
            if (idObj != null) {
                idSeleccionado = Integer.parseInt(idObj.toString());
            }

            txtNombre.setText(nombreObj != null ? nombreObj.toString() : "");
            txtPrecioC.setText(precioCObj != null ? precioCObj.toString() : "");
            txtPrecioV.setText(precioVObj != null ? precioVObj.toString() : "");
            txtStock.setText(stockObj != null ? stockObj.toString() : "");
            txtCat.setText(catObj != null ? catObj.toString() : "");
            txtCod.setText(codObj != null ? codObj.toString() : "");
            txtMarca.setText(marcaObj != null ? marcaObj.toString() : "");
        }
    }//GEN-LAST:event_tblActualizarProductosMouseClicked

    private void txtNombreKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNombreKeyReleased
        txtNombre.setText(txtNombre.getText().toUpperCase());
    }//GEN-LAST:event_txtNombreKeyReleased

    private void txtCatKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCatKeyReleased
        txtCat.setText(txtCat.getText().toUpperCase());
    }//GEN-LAST:event_txtCatKeyReleased

    private void txtPrecioCKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPrecioCKeyReleased
        txtPrecioC.setText(GsFormatter.formatTextoNumerico(txtPrecioC.getText()));
    }//GEN-LAST:event_txtPrecioCKeyReleased

    private void txtPrecioVKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPrecioVKeyReleased
        txtPrecioV.setText(GsFormatter.formatTextoNumerico(txtPrecioV.getText()));
    }//GEN-LAST:event_txtPrecioVKeyReleased

    private void txtStockKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtStockKeyReleased
        txtStock.setText(GsFormatter.formatTextoNumerico(txtStock.getText()));
    }//GEN-LAST:event_txtStockKeyReleased

    private void txtPrecioCKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPrecioCKeyTyped
        char car = evt.getKeyChar();
        if (!GsFormatter.esDigito(car)) evt.consume();
    }//GEN-LAST:event_txtPrecioCKeyTyped

    private void txtPrecioVKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPrecioVKeyTyped
        char car = evt.getKeyChar();
        if (!GsFormatter.esDigito(car)) evt.consume();
    }//GEN-LAST:event_txtPrecioVKeyTyped

    private void txtStockKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtStockKeyTyped
        char car = evt.getKeyChar();
        if (!GsFormatter.esDigito(car)) evt.consume();
    }//GEN-LAST:event_txtStockKeyTyped

    private void btnActualizarProductosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarProductosActionPerformed
        if (idSeleccionado == 0) {
            JOptionPane.showMessageDialog(null, "Seleccione una fila de la tabla primero");
        } else {
            int confirmacion = JOptionPane.showConfirmDialog(this, "¿Seguro que quiere actualizar este producto?", "Confirmar actualizacion", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if(confirmacion == 0){
                try {
                    // 2. Usamos la variable global para el ID
                    pro.setId_producto(idSeleccionado);
                    pro.setCodigo_barra(txtCod.getText().trim().toUpperCase());
                    pro.setNombre(txtNombre.getText().trim().toUpperCase());
                    pro.setCategoria(txtCat.getText().trim().toUpperCase());
                    pro.setMarca(txtMarca.getText().trim().toUpperCase());

                    // Limpiamos puntos de miles antes de convertir
                    pro.setPrecio_compra(Integer.parseInt(txtPrecioC.getText().replace(".", "").trim()));
                    pro.setPrecio_venta(Integer.parseInt(txtPrecioV.getText().replace(".", "").trim()));
                    pro.setStock(Integer.parseInt(txtStock.getText().replace(".", "").trim()));

                    // 3. Llamamos al DAO
                    if (proDao.modificarProducto(pro)) {
                        JOptionPane.showMessageDialog(null, "¡Producto actualizado!");
                        limpiarCampos();
                        idSeleccionado = 0; // Reseteamos la variable tras actualizar
                        listar(); 
                    } else {
                        JOptionPane.showMessageDialog(null, "Error al modificar en la base de datos.");
                    }
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(null, "Error: Verifique que los precios y cantidad sean números válidos.");
                }
            }
        }
    }//GEN-LAST:event_btnActualizarProductosActionPerformed

    private void btnActualizarProductosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnActualizarProductosMouseClicked
        
    }//GEN-LAST:event_btnActualizarProductosMouseClicked

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        if (idSeleccionado != 0) {
            int pregunta = JOptionPane.showConfirmDialog(null, "¿Está seguro de eliminar este producto?", "Confirmar", JOptionPane.YES_NO_OPTION);

            if (pregunta == 0) { // 0 es 'SI'
                if (proDao.eliminarProducto(idSeleccionado)) {
                    JOptionPane.showMessageDialog(null, "Producto eliminado correctamente");
                    limpiarCampos();
                    idSeleccionado = 0; // Reseteamos la variable
                    listar(); // Refrescamos la tabla para que ya no aparezca
                } else {
                    JOptionPane.showMessageDialog(null, "Error al eliminar el producto");
                }
            }
        } else {
            JOptionPane.showMessageDialog(null, "Seleccione una fila de la tabla primero");
        }
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void txtBuscarProductoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBuscarProductoKeyPressed
        
    }//GEN-LAST:event_txtBuscarProductoKeyPressed

    private void txtBuscarProductoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBuscarProductoKeyReleased
        
    }//GEN-LAST:event_txtBuscarProductoKeyReleased

    private void txtNombreKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNombreKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtNombre.transferFocus();
        }
    }//GEN-LAST:event_txtNombreKeyPressed

    private void txtPrecioCKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPrecioCKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtPrecioC.transferFocus();
        }
    }//GEN-LAST:event_txtPrecioCKeyPressed

    private void txtPrecioVKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPrecioVKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtPrecioV.transferFocus();
        }
    }//GEN-LAST:event_txtPrecioVKeyPressed

    private void txtStockKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtStockKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtStock.transferFocus();
        }
    }//GEN-LAST:event_txtStockKeyPressed

    private void txtCatKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCatKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtCat.transferFocus();
        }
    }//GEN-LAST:event_txtCatKeyPressed

    private void txtCodKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCodKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
        txtNombre.requestFocus(); // Vuelve al primer campo
        }
    }//GEN-LAST:event_txtCodKeyPressed

    private void txtBuscarProductoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarProductoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBuscarProductoActionPerformed

    private void btnExportarExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarExcelActionPerformed
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("Productos.xlsx"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".xlsx")) ruta += ".xlsx";

            try {
                ExportadorExcel.exportar(tblActualizarProductos, ruta);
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
                ExportadorPDF.exportar(tblActualizarProductos, ruta, "LISTA DE PRODUCTOS");
                JOptionPane.showMessageDialog(this, "PDF creado exitosamente");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnExportarPdfActionPerformed

    private void txtNombreActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNombreActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNombreActionPerformed

    private void txtPrecioCActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPrecioCActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtPrecioCActionPerformed

    private void txtMarcaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtMarcaKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
           txtMarca.transferFocus();
        }
    }//GEN-LAST:event_txtMarcaKeyPressed

    private void txtMarcaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtMarcaKeyReleased
        txtMarca.setText(txtMarca.getText().toUpperCase());
    }//GEN-LAST:event_txtMarcaKeyReleased


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizarProductos;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnExportarExcel;
    private javax.swing.JButton btnExportarPdf;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblActualizarProductos;
    private javax.swing.JTextField txtBuscarProducto;
    private javax.swing.JTextField txtCat;
    private javax.swing.JTextField txtCod;
    private javax.swing.JTextField txtMarca;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtPrecioC;
    private javax.swing.JTextField txtPrecioV;
    private javax.swing.JTextField txtStock;
    // End of variables declaration//GEN-END:variables
 }