package Vista;

import Modelo.CategoriaWeb;
import Modelo.CategoriaWebDAO;
import Modelo.ProductoWeb;
import Modelo.ProductoWebDAO;
import Modelo.Productos;
import Modelo.ProductosDAO;
import Servicio.SupabaseProductsService;
import Servicio.SupabaseStorageService;
import Util.AtajosUtil;
import Util.ImageOptimizer;
import Util.ResizeUtil;
import Util.TableStyleUtil;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.io.File;

public class FrmProductosWeb extends javax.swing.JInternalFrame {

    private final ProductosDAO productosDAO = new ProductosDAO();
    private final ProductoWebDAO productoWebDAO = new ProductoWebDAO();
    private final CategoriaWebDAO categoriaWebDAO = new CategoriaWebDAO();
    private File imagenSeleccionada;
    
    private DefaultTableModel modeloTabla;
    private int idProductoSeleccionado = 0;
    
    public FrmProductosWeb() {
        initComponents();
        AtajosUtil.registrarEsc(this);
        TableStyleUtil.estiloGris(tblProductos);

        setSize(987, 600);
        setClosable(true);
        setMaximizable(true);

        inicializarTabla();
        cargarTablaProductos();
        cargarCategorias();

        aplicarListenerRecursivo(this);
        ResizeUtil.hacerResponsive(this);

        tblProductos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                try {
                    cargarProductoSeleccionado();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });
    }
    
      private void inicializarTabla() {
        modeloTabla = new DefaultTableModel(
            new Object[][]{},
            new String[]{"ID", "NOMBRE", "PRECIO", "STOCK"}
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblProductos.setModel(modeloTabla);
        tblProductos.setRowHeight(24);
        tblProductos.setAutoCreateRowSorter(true);
 
        // Ocultar columna ID
        tblProductos.getColumnModel().getColumn(0).setMinWidth(0);
        tblProductos.getColumnModel().getColumn(0).setMaxWidth(0);
    }

    private void cargarTablaProductos() {
        modeloTabla.setRowCount(0);
        for (Productos p : productosDAO.listarProductos()) {
            modeloTabla.addRow(new Object[]{
                p.getId_producto(),
                p.getNombre(),
                p.getPrecio_venta(),
                p.getStock()
            });
        }
    }
    
    private void cargarTablaProductosFiltrado(String texto) {
        modeloTabla.setRowCount(0);
        for (Productos p : productosDAO.buscarProductosPorNombre(texto)) {
            modeloTabla.addRow(new Object[]{
                p.getId_producto(),
                p.getNombre(),
                p.getPrecio_venta(),
                p.getStock()
            });
        }
    }
    
    private void cargarCategorias() {
        try {
            cmbCategoriaWeb.removeAllItems();
            cmbCategoriaWeb.addItem("-- Sin categoría --");
            for (CategoriaWeb c : categoriaWebDAO.listar()) {
                cmbCategoriaWeb.addItem(c.getNombre());
            }
        } catch (SQLException ex) {
            System.getLogger(FrmProductosWeb.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
    
    private void cargarProductoSeleccionado() {
        try {
            int fila = tblProductos.getSelectedRow();
            if (fila < 0) return;
            int modelRow = tblProductos.convertRowIndexToModel(fila);
            
            idProductoSeleccionado = (int) modeloTabla.getValueAt(modelRow, 0);
            String nombre = modeloTabla.getValueAt(modelRow, 1).toString();
            
            txtIdProducto.setText(String.valueOf(idProductoSeleccionado));
            txtNombreProducto.setText(nombre);
            
            // Buscar o crear configuración web
            ProductoWeb pw = productoWebDAO.buscarPorIdProducto(idProductoSeleccionado);
            
            if (pw == null) {
                productoWebDAO.crearSiNoExiste(idProductoSeleccionado, nombre);
                pw = productoWebDAO.buscarPorIdProducto(idProductoSeleccionado);
            }
            
            if (pw != null) {
                if(
                    pw.getImgUrl() != null
                    && !pw.getImgUrl().isBlank()
                ){
                    cargarPreviewAsync(
                            pw.getImgUrl()
                    );
                }else{
                    lblPreview.setIcon(null);
                }
                chkMostrarWeb.setSelected(pw.isMostrarWeb());
                txtDescripcion.setText(pw.getDescripcionWeb() != null ? pw.getDescripcionWeb() : "");
                
                // Slug: usar el guardado o generar automático
                txtSlug.setText(
                        generarSlug(nombre)
                );
                
                // Categoría
                if (pw.getCategoriaWebId() != null) {
                    CategoriaWeb cat = categoriaWebDAO.buscarPorId(pw.getCategoriaWebId());
                    if (cat != null) cmbCategoriaWeb.setSelectedItem(cat.getNombre());
                    else cmbCategoriaWeb.setSelectedIndex(0);
                } else {
                    cmbCategoriaWeb.setSelectedIndex(0);
                }
            }
        } catch (SQLException ex) {
            System.getLogger(FrmProductosWeb.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
    
    private String generarSlug(String texto) {
        return texto.toLowerCase()
            .trim()
            .replaceAll("[áàäâ]", "a")
            .replaceAll("[éèëê]", "e")
            .replaceAll("[íìïî]", "i")
            .replaceAll("[óòöô]", "o")
            .replaceAll("[úùüû]", "u")
            .replaceAll("[ñ]", "n")
            .replaceAll("[^a-z0-9\\s-]", "")
            .replaceAll("\\s+", "-")
            .replaceAll("-+", "-");
    }
    
    private void cargarPreviewAsync(String urlImagen){
        lblPreview.setText("Cargando...");
        lblPreview.setIcon(null);
        new javax.swing.SwingWorker<javax.swing.ImageIcon, Void>() {
            @Override
            protected javax.swing.ImageIcon doInBackground()
                    throws Exception {

                java.net.URL url =
                        new java.net.URL(urlImagen);

                javax.swing.ImageIcon icon =
                        new javax.swing.ImageIcon(url);

                java.awt.Image img =
                        icon.getImage()
                        .getScaledInstance(
                                270,
                                200,
                                java.awt.Image.SCALE_SMOOTH
                        );

                return new javax.swing.ImageIcon(img);
            }

            @Override
            protected void done() {

                try {

                    lblPreview.setText("");

                    lblPreview.setIcon(
                            get()
                    );

                } catch (Exception ex) {

                    lblPreview.setText("");

                    lblPreview.setIcon(null);
                }
            }
        }.execute();
    }
    
    private void guardar() throws SQLException, Exception{
        if (idProductoSeleccionado == 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto primero.");
            return;
        }
 
        // Obtener categoría seleccionada
        Integer categoriaWebId = null;
        String catNombre = cmbCategoriaWeb.getSelectedItem().toString();
        if (!catNombre.equals("-- Sin categoría --")) {
            for (CategoriaWeb c : categoriaWebDAO.listar()) {
                if (c.getNombre().equals(catNombre)) {
                    categoriaWebId = c.getIdCategoria();
                    break;
                }
            }
        }
 
        ProductoWeb pw = productoWebDAO.buscarPorIdProducto(idProductoSeleccionado);

        boolean tieneImagenGuardada =
                pw != null
                && pw.getImgUrl() != null
                && !pw.getImgUrl().isBlank();

        boolean tieneImagenNueva =
                imagenSeleccionada != null;

        if(!tieneImagenGuardada && !tieneImagenNueva){

            JOptionPane.showMessageDialog(
                    this,
                    "Debe seleccionar una imagen."
            );

            return;
        }
 
        if (pw != null) {
            pw.setMostrarWeb(chkMostrarWeb.isSelected());
            pw.setSlug(
                generarSlug(
                    txtNombreProducto.getText()
                )
            );
            pw.setDescripcionWeb(txtDescripcion.getText().trim());
            pw.setCategoriaWebId(categoriaWebId);
            if(imagenSeleccionada != null){
                SupabaseStorageService storage =
                        new SupabaseStorageService();

                File optimizada =
                        ImageOptimizer.optimizar(
                                imagenSeleccionada
                        );

                String url =
                        storage.subirImagen(
                                optimizada
                        );
                pw.setImgUrl(url);
            }
            productoWebDAO.actualizar(pw);
            Productos producto =
                    productosDAO.buscarPorId(
                            idProductoSeleccionado
                    );

            SupabaseProductsService supabase =
                    new SupabaseProductsService();

            supabase.upsertProducto(
                    producto,
                    pw
            );
        } else {
            pw = new ProductoWeb();
            pw.setIdProducto(idProductoSeleccionado);
            pw.setMostrarWeb(chkMostrarWeb.isSelected());
            pw.setSlug(
                generarSlug(
                    txtNombreProducto.getText()
                )
            );
            pw.setDescripcionWeb(txtDescripcion.getText().trim());
            pw.setCategoriaWebId(categoriaWebId);
            productoWebDAO.guardar(pw);
            pw =
                    productoWebDAO.buscarPorIdProducto(
                            idProductoSeleccionado
                    );

            Productos producto =
                    productosDAO.buscarPorId(
                            idProductoSeleccionado
                    );

            SupabaseProductsService supabase =
                    new SupabaseProductsService();

            supabase.upsertProducto(
                    producto,
                    pw
            );
        }
 
        JOptionPane.showMessageDialog(this,
            "Configuración web guardada correctamente.",
            "Guardado", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void limpiarFormulario() {
        idProductoSeleccionado = 0;
        txtIdProducto.setText("");
        txtNombreProducto.setText("");
        chkMostrarWeb.setSelected(false);
        txtSlug.setText("");
        txtDescripcion.setText("");
        cmbCategoriaWeb.setSelectedIndex(0);
        tblProductos.clearSelection();
    }
    
    private void aplicarListenerRecursivo(java.awt.Component c) {
        c.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                try { setSelected(true); toFront(); }
                catch (java.beans.PropertyVetoException ex) {}
            }
        });
        if (c instanceof java.awt.Container container)
            for (java.awt.Component h : container.getComponents())
                aplicarListenerRecursivo(h);
    }            
    
    private void buscarPorId() {
        String texto = txtBuscarId.getText().trim();
        if (texto.isEmpty()) return;
 
        try {
            int id = Integer.parseInt(texto);
            seleccionarFilaPorId(id);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                this,
                "Ingrese un ID numérico válido.",
                "Error",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }
    
    private void seleccionarFilaPorId(int id) {
        for (int i = 0; i < modeloTabla.getRowCount(); i++) {
            int idFila = (int) modeloTabla.getValueAt(i, 0);
            if (idFila == id) {
                // Convertir índice de modelo a índice de vista (por si hay sorter activo)
                int filaVista = tblProductos.convertRowIndexToView(i);
                tblProductos.setRowSelectionInterval(filaVista, filaVista);
                tblProductos.scrollRectToVisible(
                    tblProductos.getCellRect(filaVista, 0, true)
                );
                return;
            }
        }
        JOptionPane.showMessageDialog(
            this,
            "Producto no encontrado en la tabla.",
            "Sin resultados",
            JOptionPane.WARNING_MESSAGE
        );
    }
     
    /* This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
    */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlIzq = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtBuscar = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblProductos = new javax.swing.JTable();
        txtBuscarId = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        pnlConfig = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        txtIdProducto = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtNombreProducto = new javax.swing.JTextField();
        chkMostrarWeb = new javax.swing.JCheckBox();
        jLabel4 = new javax.swing.JLabel();
        cmbCategoriaWeb = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        txtSlug = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        txtDescripcion = new javax.swing.JTextArea();
        btnGuardar = new javax.swing.JButton();
        btnSeleccionarImagen = new javax.swing.JButton();
        lblPreview = new javax.swing.JLabel();

        setClosable(true);
        setTitle("PRODUCTOS WEB");
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlIzq.setBackground(new java.awt.Color(255, 255, 255));
        pnlIzq.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlIzq.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setText("ID:");
        pnlIzq.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 40, 60, 25));

        txtBuscar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBuscarKeyReleased(evt);
            }
        });
        pnlIzq.add(txtBuscar, new org.netbeans.lib.awtextra.AbsoluteConstraints(75, 10, 200, 25));

        tblProductos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3"
            }
        ));
        jScrollPane1.setViewportView(tblProductos);

        pnlIzq.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 80, 380, 470));

        txtBuscarId.addActionListener(this::txtBuscarIdActionPerformed);
        txtBuscarId.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBuscarIdKeyReleased(evt);
            }
        });
        pnlIzq.add(txtBuscarId, new org.netbeans.lib.awtextra.AbsoluteConstraints(75, 40, 200, 25));

        jLabel8.setText("BUSCAR:");
        pnlIzq.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 60, 25));

        getContentPane().add(pnlIzq, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 380, 550));

        pnlConfig.setBackground(new java.awt.Color(255, 255, 255));
        pnlConfig.setBorder(javax.swing.BorderFactory.createTitledBorder("CONFIGURACIÓN WEB"));
        pnlConfig.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setText("NOMBRE:");
        pnlConfig.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 55, 80, 25));

        txtIdProducto.setEditable(false);
        pnlConfig.add(txtIdProducto, new org.netbeans.lib.awtextra.AbsoluteConstraints(95, 20, 60, 25));

        jLabel3.setText("ID:");
        pnlConfig.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 20, 80, 25));

        txtNombreProducto.setEditable(false);
        pnlConfig.add(txtNombreProducto, new org.netbeans.lib.awtextra.AbsoluteConstraints(95, 55, 460, 25));

        chkMostrarWeb.setText("MOSTRAR EN WEB");
        pnlConfig.add(chkMostrarWeb, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 95, 200, 25));

        jLabel4.setText("CATEGORÍA:");
        pnlConfig.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 130, 80, 25));

        cmbCategoriaWeb.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        pnlConfig.add(cmbCategoriaWeb, new org.netbeans.lib.awtextra.AbsoluteConstraints(95, 130, 200, 25));

        jLabel5.setText("SLUG:");
        pnlConfig.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 165, 80, 25));

        txtSlug.setEditable(false);
        pnlConfig.add(txtSlug, new org.netbeans.lib.awtextra.AbsoluteConstraints(95, 165, 460, -1));

        jLabel6.setText("IMAGEN:");
        pnlConfig.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 200, 80, 25));

        jLabel7.setText("DESCRIPCIÓN:");
        pnlConfig.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 420, 80, 25));

        txtDescripcion.setColumns(20);
        txtDescripcion.setRows(4);
        jScrollPane2.setViewportView(txtDescripcion);

        pnlConfig.add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(100, 420, 450, -1));

        btnGuardar.setText("GUARDAR");
        btnGuardar.addActionListener(this::btnGuardarActionPerformed);
        pnlConfig.add(btnGuardar, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 500, 180, 40));

        btnSeleccionarImagen.setText("SELECCIONAR IMAGEN");
        btnSeleccionarImagen.addActionListener(this::btnSeleccionarImagenActionPerformed);
        pnlConfig.add(btnSeleccionarImagen, new org.netbeans.lib.awtextra.AbsoluteConstraints(95, 200, -1, 25));

        lblPreview.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlConfig.add(lblPreview, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 200, 260, 210));

        getContentPane().add(pnlConfig, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 10, 565, 550));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtBuscarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBuscarKeyReleased
        String texto = txtBuscar.getText().trim();
        if (texto.isEmpty()) cargarTablaProductos();
        else cargarTablaProductosFiltrado(texto);
    }//GEN-LAST:event_txtBuscarKeyReleased

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        try {
            guardar();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnSeleccionarImagenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSeleccionarImagenActionPerformed
        javax.swing.JFileChooser chooser =
            new javax.swing.JFileChooser();

        chooser.setFileFilter(
            new javax.swing.filechooser.FileNameExtensionFilter(
                "Imágenes",
                "jpg",
                "jpeg",
                "png",
                "webp"
            )
        );

        int resultado =
                chooser.showOpenDialog(this);

        if(resultado ==
                javax.swing.JFileChooser.APPROVE_OPTION){

            imagenSeleccionada =
                    chooser.getSelectedFile();
            
            javax.swing.ImageIcon icon =
            new javax.swing.ImageIcon(
                    imagenSeleccionada.getAbsolutePath()
            );

            java.awt.Image img =
                    icon.getImage().getScaledInstance(
                            270,
                            200,
                            java.awt.Image.SCALE_SMOOTH
                    );

            lblPreview.setIcon(
                    new javax.swing.ImageIcon(img)
            );
        }
    }//GEN-LAST:event_btnSeleccionarImagenActionPerformed

    private void txtBuscarIdActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarIdActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBuscarIdActionPerformed

    private void txtBuscarIdKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBuscarIdKeyReleased
        if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) {
            buscarPorId();
        }
    }//GEN-LAST:event_txtBuscarIdKeyReleased

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnSeleccionarImagen;
    private javax.swing.JCheckBox chkMostrarWeb;
    private javax.swing.JComboBox<String> cmbCategoriaWeb;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblPreview;
    private javax.swing.JPanel pnlConfig;
    private javax.swing.JPanel pnlIzq;
    private javax.swing.JTable tblProductos;
    private javax.swing.JTextField txtBuscar;
    private javax.swing.JTextField txtBuscarId;
    private javax.swing.JTextArea txtDescripcion;
    private javax.swing.JTextField txtIdProducto;
    private javax.swing.JTextField txtNombreProducto;
    private javax.swing.JTextField txtSlug;
    // End of variables declaration//GEN-END:variables
}