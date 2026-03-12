package Vista;

import Modelo.Conexion;
import Modelo.Productos;
import Modelo.ProductosDAO;
import java.awt.Color;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Component;
import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import Util.ExportadorExcel;
import Util.ExportadorPDF;
import Util.GsFormatter;
import Util.MilesRenderer;
import Util.ResizeUtil;
import Util.TableSearchUtil;

public class FrmProducto extends javax.swing.JInternalFrame {
    Productos pro = new Productos();
    ProductosDAO proDao = new ProductosDAO();
    private TableSearchUtil buscador;
    public FrmProducto() {
        initComponents();
        this.setSize(900, 550);
        listarTabla();
        ajustarAnchoColumnas();
        aplicarFormatoPrecios();
        configurarBordesFoco();
        aplicarListenerRecursivo(this);
        buscarProducto("");
        ResizeUtil.hacerResponsive(this);
      
        buscador = new TableSearchUtil(tblProductos, txtBuscarProducto, 1);
    }
    
    @Override
    public void setMaximum(boolean maximum) throws java.beans.PropertyVetoException {
        super.setMaximum(maximum);
        javax.swing.SwingUtilities.invokeLater(() -> {
            Util.TableMaximizeUtil.ajustar(jPanel2, jScrollPane2, tblProductos);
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
                        ((javax.swing.JLayeredPane)getParent()).moveToFront(FrmProducto.this);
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

    DefaultTableModel modelo = new DefaultTableModel();

    public void listarTabla() {
         List<Productos> lista = proDao.listarProductos();
        modelo = (DefaultTableModel) tblProductos.getModel();
        modelo.setRowCount(0); // Limpia la tabla

        // Crear el array una sola vez fuera del bucle es más eficiente
        for (Productos producto : lista) {
            Object[] ob = new Object[8];
            ob[0] = producto.getId_producto();
            ob[1] = producto.getNombre();
            ob[2] = producto.getPrecio_compra();
            ob[3] = producto.getPrecio_venta();
            ob[4] = producto.getStock();
            ob[5] = producto.getCategoria();
            ob[6] = producto.getCodigo_barra();
            ob[7] = producto.getMarca();
            modelo.addRow(ob);
        }
    }
    
    // Suponiendo que tu tabla se llama tblProductos
    public void ajustarAnchoColumnas() {
        // Obtenemos el modelo de columnas
        javax.swing.table.TableColumnModel columnModel = tblProductos.getColumnModel();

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
        tblProductos.getColumnModel().getColumn(2).setCellRenderer(renderer);
        // PRECIO VENTA
        tblProductos.getColumnModel().getColumn(3).setCellRenderer(renderer);
        // STOCK
        tblProductos.getColumnModel().getColumn(4).setCellRenderer(renderer);
    }
    
    private void buscarProducto(String texto) {
        DefaultTableModel modelo = (DefaultTableModel) tblProductos.getModel();
        modelo.setRowCount(0);

        try {
            Conexion conexion = new Conexion();
            Connection con = conexion.getConnection();
            String sql = "SELECT * FROM productos WHERE nombre LIKE ? OR codigo_barra LIKE ? OR  marca LIKE ?";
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
                listarTabla();
            }

            rs.close();
            ps.close();
            con.close();

        } catch(Exception e) {
            JOptionPane.showMessageDialog(this, "Error al buscar: " + e.getMessage());
        }
    }
    
    public void configurarBordesFoco(){
        JTextField[] campos = {txtNombreProducto, txtPrecioCompra, txtPrecioVenta, txtCantidadProducto, txtCategoria, txtCodBarra, txtBuscarProducto, txtMarca};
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
        txtCodBarra.setText("");
        txtNombreProducto.setText("");
        txtPrecioCompra.setText("");
        txtPrecioVenta.setText("");
        txtCantidadProducto.setText("");
        txtCategoria.setText("");
        txtMarca.setText("");
        txtNombreProducto.requestFocus(); // Pone el cursor de nuevo en el nombre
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
        txtCodBarra = new javax.swing.JTextField();
        txtNombreProducto = new javax.swing.JTextField();
        txtPrecioCompra = new javax.swing.JTextField();
        txtPrecioVenta = new javax.swing.JTextField();
        txtCantidadProducto = new javax.swing.JTextField();
        txtCategoria = new javax.swing.JTextField();
        txtMarca = new javax.swing.JTextField();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblProductos = new javax.swing.JTable();
        jPanel4 = new javax.swing.JPanel();
        btnGuardar = new javax.swing.JButton();
        txtBuscarProducto = new javax.swing.JTextField();
        btnExportarExcel = new javax.swing.JButton();
        btnExportarPdf = new javax.swing.JButton();

        setClosable(true);
        setMaximizable(true);
        setTitle("NUEVO PROUCTO");
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtCodBarra.setBorder(javax.swing.BorderFactory.createTitledBorder("CODIGO DE BARRA:"));
        txtCodBarra.addActionListener(this::txtCodBarraActionPerformed);
        txtCodBarra.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtCodBarraKeyPressed(evt);
            }
        });
        jPanel1.add(txtCodBarra, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 60, 190, 40));

        txtNombreProducto.setBorder(javax.swing.BorderFactory.createTitledBorder("NOMBRE DEL PRODUCTO:"));
        txtNombreProducto.addActionListener(this::txtNombreProductoActionPerformed);
        txtNombreProducto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtNombreProductoKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtNombreProductoKeyReleased(evt);
            }
        });
        jPanel1.add(txtNombreProducto, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 190, 40));

        txtPrecioCompra.setBorder(javax.swing.BorderFactory.createTitledBorder("PRECIO DE COMPRA:"));
        txtPrecioCompra.addActionListener(this::txtPrecioCompraActionPerformed);
        txtPrecioCompra.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtPrecioCompraKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtPrecioCompraKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtPrecioCompraKeyTyped(evt);
            }
        });
        jPanel1.add(txtPrecioCompra, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 10, 190, 40));

        txtPrecioVenta.setBorder(javax.swing.BorderFactory.createTitledBorder("PRECIO DE VENTA:"));
        txtPrecioVenta.addActionListener(this::txtPrecioVentaActionPerformed);
        txtPrecioVenta.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtPrecioVentaKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtPrecioVentaKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtPrecioVentaKeyTyped(evt);
            }
        });
        jPanel1.add(txtPrecioVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 60, 190, 40));

        txtCantidadProducto.setBorder(javax.swing.BorderFactory.createTitledBorder("CANTIDAD:"));
        txtCantidadProducto.addActionListener(this::txtCantidadProductoActionPerformed);
        txtCantidadProducto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtCantidadProductoKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCantidadProductoKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtCantidadProductoKeyTyped(evt);
            }
        });
        jPanel1.add(txtCantidadProducto, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, 190, 40));

        txtCategoria.setBorder(javax.swing.BorderFactory.createTitledBorder("CATEGORIA:"));
        txtCategoria.addActionListener(this::txtCategoriaActionPerformed);
        txtCategoria.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtCategoriaKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCategoriaKeyReleased(evt);
            }
        });
        jPanel1.add(txtCategoria, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 10, 190, 40));

        txtMarca.setBorder(javax.swing.BorderFactory.createTitledBorder("MARCA:"));
        txtMarca.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtMarcaKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtMarcaKeyReleased(evt);
            }
        });
        jPanel1.add(txtMarca, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 110, 190, -1));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 610, 160));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblProductos.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane2.setViewportView(tblProductos);

        jPanel2.add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 870, 330));

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 180, 870, 330));

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnGuardar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnGuardar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/guardar-datos.png"))); // NOI18N
        btnGuardar.setText("GUARDAR PRODUCTO");
        btnGuardar.addActionListener(this::btnGuardarActionPerformed);
        jPanel4.add(btnGuardar, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, 230, 40));

        txtBuscarProducto.setBorder(javax.swing.BorderFactory.createTitledBorder("BUSCAR PRODUCTO:"));
        txtBuscarProducto.addActionListener(this::txtBuscarProductoActionPerformed);
        txtBuscarProducto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtBuscarProductoKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBuscarProductoKeyReleased(evt);
            }
        });
        jPanel4.add(txtBuscarProducto, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 230, -1));

        btnExportarExcel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/xlsx.png"))); // NOI18N
        btnExportarExcel.addActionListener(this::btnExportarExcelActionPerformed);
        jPanel4.add(btnExportarExcel, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 110, 40, 40));

        btnExportarPdf.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/archivo-pdf.png"))); // NOI18N
        btnExportarPdf.addActionListener(this::btnExportarPdfActionPerformed);
        jPanel4.add(btnExportarPdf, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 110, 40, 40));

        getContentPane().add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(630, 10, 250, 160));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtCodBarraActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCodBarraActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCodBarraActionPerformed

    private void txtNombreProductoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNombreProductoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNombreProductoActionPerformed

    private void txtPrecioCompraActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPrecioCompraActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtPrecioCompraActionPerformed

    private void txtPrecioVentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPrecioVentaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtPrecioVentaActionPerformed

    private void txtCantidadProductoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCantidadProductoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCantidadProductoActionPerformed

    private void txtCategoriaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCategoriaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCategoriaActionPerformed

    private void txtNombreProductoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNombreProductoKeyReleased
       txtNombreProducto.setText(txtNombreProducto.getText().toUpperCase());
    }//GEN-LAST:event_txtNombreProductoKeyReleased

    private void txtCategoriaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCategoriaKeyReleased
        txtCategoria.setText(txtCategoria.getText().toUpperCase());
    }//GEN-LAST:event_txtCategoriaKeyReleased

    private void txtPrecioCompraKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPrecioCompraKeyReleased
        txtPrecioCompra.setText(GsFormatter.formatTextoNumerico(txtPrecioCompra.getText()));
    }//GEN-LAST:event_txtPrecioCompraKeyReleased

    private void txtPrecioVentaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPrecioVentaKeyReleased
        txtPrecioVenta.setText(GsFormatter.formatTextoNumerico(txtPrecioVenta.getText()));
    }//GEN-LAST:event_txtPrecioVentaKeyReleased

    private void txtCantidadProductoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCantidadProductoKeyReleased
        txtCantidadProducto.setText(GsFormatter.formatTextoNumerico(txtCantidadProducto.getText()));
    }//GEN-LAST:event_txtCantidadProductoKeyReleased

    private void txtPrecioCompraKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPrecioCompraKeyTyped
        char car = evt.getKeyChar();
        if (!GsFormatter.esDigito(car)) evt.consume();
    }//GEN-LAST:event_txtPrecioCompraKeyTyped

    private void txtPrecioVentaKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPrecioVentaKeyTyped
        char car = evt.getKeyChar();
        if (!GsFormatter.esDigito(car)) evt.consume();
    }//GEN-LAST:event_txtPrecioVentaKeyTyped

    private void txtCantidadProductoKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCantidadProductoKeyTyped
        char car = evt.getKeyChar();
        if (!GsFormatter.esDigito(car)) evt.consume();
    }//GEN-LAST:event_txtCantidadProductoKeyTyped

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        if (!txtNombreProducto.getText().isEmpty() && !txtPrecioVenta.getText().isEmpty() && !txtCantidadProducto.getText().isEmpty()) {
            try {
                // 2. Llenamos el objeto 'pro'
                // Convertimos a mayúsculas y limpiamos espacios
                pro.setCodigo_barra(txtCodBarra.getText().trim().toUpperCase());
                pro.setNombre(txtNombreProducto.getText().trim().toUpperCase());
                pro.setCategoria(txtCategoria.getText().trim().toUpperCase());
                pro.setMarca(txtMarca.getText().trim().toUpperCase());

                // --- IMPORTANTE: LIMPIEZA DE PUNTOS ---
                // Quitamos los puntos de miles antes de convertir a entero
                String pCompra = txtPrecioCompra.getText().replace(".", "").trim();
                String pVenta = txtPrecioVenta.getText().replace(".", "").trim();
                String stock = txtCantidadProducto.getText().replace(".", "").trim();

                pro.setPrecio_compra(Integer.parseInt(pCompra));
                pro.setPrecio_venta(Integer.parseInt(pVenta));
                pro.setStock(Integer.parseInt(stock));
                // --------------------------------------

                // 3. Ejecutamos el registro
                if (proDao.registrarProducto(pro)) {
                    javax.swing.JOptionPane.showMessageDialog(null, "¡Producto guardado correctamente!");
                    limpiarCampos();
                    listarTabla();
                } else {
                    javax.swing.JOptionPane.showMessageDialog(null, "Error al guardar: Revisa si el código de barra ya existe.");
                }
            } catch (NumberFormatException e) {
                javax.swing.JOptionPane.showMessageDialog(null, "Error: Asegúrate de ingresar solo números en los precios y cantidad.");
            }

        } else {
            javax.swing.JOptionPane.showMessageDialog(null, "Por favor, completa los campos principales (Nombre, Precio Venta y Cantidad).");
        }
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void txtBuscarProductoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarProductoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBuscarProductoActionPerformed

    private void txtBuscarProductoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBuscarProductoKeyPressed
        
    }//GEN-LAST:event_txtBuscarProductoKeyPressed

    private void txtBuscarProductoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBuscarProductoKeyReleased
       
    }//GEN-LAST:event_txtBuscarProductoKeyReleased

    private void txtNombreProductoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNombreProductoKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtNombreProducto.transferFocus();
        }
    }//GEN-LAST:event_txtNombreProductoKeyPressed

    private void txtCantidadProductoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCantidadProductoKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtCantidadProducto.transferFocus();
        }
    }//GEN-LAST:event_txtCantidadProductoKeyPressed

    private void txtPrecioCompraKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPrecioCompraKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtPrecioCompra.transferFocus();
        }
    }//GEN-LAST:event_txtPrecioCompraKeyPressed

    private void txtPrecioVentaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPrecioVentaKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtPrecioVenta.transferFocus();
        }
    }//GEN-LAST:event_txtPrecioVentaKeyPressed

    private void txtCategoriaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCategoriaKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtCategoria.transferFocus();
        }
    }//GEN-LAST:event_txtCategoriaKeyPressed

    private void txtCodBarraKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCodBarraKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtCodBarra.transferFocus();
        }
    }//GEN-LAST:event_txtCodBarraKeyPressed

    private void btnExportarExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarExcelActionPerformed
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("Productos.xlsx"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".xlsx")) ruta += ".xlsx";

            try {
                ExportadorExcel.exportar(tblProductos, ruta);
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
                ExportadorPDF.exportar(tblProductos, ruta, "LISTA DE PRODUCTOS");
                JOptionPane.showMessageDialog(this, "PDF creado exitosamente");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnExportarPdfActionPerformed

    private void txtMarcaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtMarcaKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtMarca.transferFocus();
        }

    }//GEN-LAST:event_txtMarcaKeyPressed

    private void txtMarcaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtMarcaKeyReleased
        txtMarca.setText(txtMarca.getText().toUpperCase());
    }//GEN-LAST:event_txtMarcaKeyReleased


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnExportarExcel;
    private javax.swing.JButton btnExportarPdf;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable tblProductos;
    private javax.swing.JTextField txtBuscarProducto;
    private javax.swing.JTextField txtCantidadProducto;
    private javax.swing.JTextField txtCategoria;
    private javax.swing.JTextField txtCodBarra;
    private javax.swing.JTextField txtMarca;
    private javax.swing.JTextField txtNombreProducto;
    private javax.swing.JTextField txtPrecioCompra;
    private javax.swing.JTextField txtPrecioVenta;
    // End of variables declaration//GEN-END:variables
}
