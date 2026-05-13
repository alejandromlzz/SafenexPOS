package Vista;

import Modelo.RolCliente;
import Util.AtajosUtil;
import Util.ExportadorExcel;
import Util.ExportadorPDF;
import Util.ResizeUtil;
import java.awt.Color;
import java.awt.event.KeyEvent;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import Util.TableSearchUtil;
import Util.TableStyleUtil;

public class FrmGestionarClientes extends javax.swing.JInternalFrame {
    
    Modelo.Clientes cli = new Modelo.Clientes();
    Modelo.ClientesDAO cliDao = new Modelo.ClientesDAO();
    int idSeleccionado = 0;
    DefaultTableModel modelo = new DefaultTableModel();
    private TableSearchUtil buscadorClientes;
    
    public FrmGestionarClientes() {
        initComponents();
        AtajosUtil.registrarEsc(this);
        AtajosUtil.registrar(this, "F9", "guardar", () -> btnActualizarCliente.doClick());
        setSize(900, 550);
        aplicarListenerRecursivo(this);
        cargarRoles();
        listar();
        ajustarAnchoColumnas();
        configurarBordesFoco();
        buscadorClientes = new TableSearchUtil(tblActualizarClientes, txtBuscarCliente, 2);
        ResizeUtil.hacerResponsive(this);
        TableStyleUtil.estiloGris(tblActualizarClientes);
    }

    // ========== CARGAR ROLES EN EL COMBOBOX ==========
    private void cargarRoles() {
        cmbRol.removeAllItems();

        try {
            List<RolCliente> roles = cliDao.listarRoles();

            for (RolCliente rol : roles) {
                cmbRol.addItem(rol.getId_rol() + "|" + rol.getNombre_rol()); // "id|nombre"
            }

            // Mostrar solo el nombre (no el id)
            cmbRol.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
                javax.swing.JLabel lbl = new javax.swing.JLabel();
                if (value != null) {
                    String s = value.toString();
                    int p = s.indexOf('|');
                    lbl.setText(p >= 0 ? s.substring(p + 1) : s);
                }
                if (isSelected) {
                    lbl.setOpaque(true);
                    lbl.setBackground(list.getSelectionBackground());
                    lbl.setForeground(list.getSelectionForeground());
                } else {
                    lbl.setOpaque(true);
                    lbl.setBackground(list.getBackground());
                    lbl.setForeground(list.getForeground());
                }
                return lbl;
            });

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error cargando roles: " + e.getMessage());
        }
    }
    
    @Override
    public void setMaximum(boolean maximum) throws java.beans.PropertyVetoException {
        super.setMaximum(maximum);
        javax.swing.SwingUtilities.invokeLater(() -> {
            Util.TableMaximizeUtil.ajustar(jPanel3, jScrollPane1, tblActualizarClientes);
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
                        ((javax.swing.JLayeredPane)getParent()).moveToFront(FrmGestionarClientes.this);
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
        modelo = (DefaultTableModel) tblActualizarClientes.getModel();
        modelo.setRowCount(0);            // ✅ importante si el DAO no lo hace
        cliDao.listarConRol(modelo);

        if (buscadorClientes != null) {   // ✅ mantiene filtro y evita errores
            buscadorClientes.refrescar();
        }
    }

    public void ajustarAnchoColumnas() {
        var columnModel = tblActualizarClientes.getColumnModel();

        columnModel.getColumn(0).setPreferredWidth(40);   // ID
        columnModel.getColumn(1).setPreferredWidth(75);  // RUC/CI
        columnModel.getColumn(2).setPreferredWidth(150);  // NOMBRE
        columnModel.getColumn(3).setPreferredWidth(150);  // APELLIDO
        columnModel.getColumn(4).setPreferredWidth(100);  // TELEFONO
        columnModel.getColumn(5).setPreferredWidth(150);  // DIRECCION
        columnModel.getColumn(6).setPreferredWidth(100);  // ROL

        columnModel.getColumn(0).setMinWidth(40);
        columnModel.getColumn(0).setMaxWidth(40);
    }
    
    public void configurarBordesFoco(){
        JTextField[] campos = {txtNombreCliente, txtRucCI, txtTelefonoCliente, txtDireccion, txtApellido, txtBuscarCliente};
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
        txtNombreCliente = new javax.swing.JTextField();
        txtTelefonoCliente = new javax.swing.JTextField();
        txtDireccion = new javax.swing.JTextField();
        txtRucCI = new javax.swing.JTextField();
        txtApellido = new javax.swing.JTextField();
        cmbRol = new javax.swing.JComboBox<>();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        btnActualizarCliente = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        txtBuscarCliente = new javax.swing.JTextField();
        btnExportarExcel = new javax.swing.JButton();
        btnExportarPdf = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblActualizarClientes = new javax.swing.JTable();

        setClosable(true);
        setMaximizable(true);
        setTitle("GESTIONAR CLIENTES");
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtNombreCliente.setBorder(javax.swing.BorderFactory.createTitledBorder("NOMBRE:"));
        txtNombreCliente.addActionListener(this::txtNombreClienteActionPerformed);
        txtNombreCliente.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtNombreClienteKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtNombreClienteKeyReleased(evt);
            }
        });
        jPanel1.add(txtNombreCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 180, 40));

        txtTelefonoCliente.setBorder(javax.swing.BorderFactory.createTitledBorder("TELEFONO:"));
        txtTelefonoCliente.addActionListener(this::txtTelefonoClienteActionPerformed);
        txtTelefonoCliente.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtTelefonoClienteKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtTelefonoClienteKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtTelefonoClienteKeyTyped(evt);
            }
        });
        jPanel1.add(txtTelefonoCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, 180, 40));

        txtDireccion.setBorder(javax.swing.BorderFactory.createTitledBorder("DIRECCION:"));
        txtDireccion.addActionListener(this::txtDireccionActionPerformed);
        txtDireccion.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtDireccionKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtDireccionKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtDireccionKeyTyped(evt);
            }
        });
        jPanel1.add(txtDireccion, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 10, 180, 40));

        txtRucCI.setBorder(javax.swing.BorderFactory.createTitledBorder("RUC/CI"));
        txtRucCI.addActionListener(this::txtRucCIActionPerformed);
        txtRucCI.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtRucCIKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtRucCIKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtRucCIKeyTyped(evt);
            }
        });
        jPanel1.add(txtRucCI, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 60, 180, 40));

        txtApellido.setBorder(javax.swing.BorderFactory.createTitledBorder("APELLIDO:"));
        txtApellido.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtApellidoKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtApellidoKeyReleased(evt);
            }
        });
        jPanel1.add(txtApellido, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 10, 180, -1));

        cmbRol.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "OCASIONAL", "A", "B", "C", "MAYORISTA" }));
        cmbRol.setBorder(javax.swing.BorderFactory.createTitledBorder(""));
        jPanel1.add(cmbRol, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 80, 180, 20));

        jLabel1.setFont(new java.awt.Font("Noto Sans", 1, 10)); // NOI18N
        jLabel1.setText("TIPO DE CLIENTE:");
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 65, -1, -1));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 400, 580, 110));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnActualizarCliente.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnActualizarCliente.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/guardar-datos.png"))); // NOI18N
        btnActualizarCliente.setText("(F9) GUARDAR CAMBIOS");
        btnActualizarCliente.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnActualizarClienteMouseClicked(evt);
            }
        });
        btnActualizarCliente.addActionListener(this::btnActualizarClienteActionPerformed);
        jPanel2.add(btnActualizarCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, 160, 41));

        btnEliminar.setBackground(new java.awt.Color(255, 0, 0));
        btnEliminar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnEliminar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/carpetaDelete.png"))); // NOI18N
        btnEliminar.addActionListener(this::btnEliminarActionPerformed);
        jPanel2.add(btnEliminar, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 60, 42, 41));

        txtBuscarCliente.setBorder(javax.swing.BorderFactory.createTitledBorder("BUSCAR CLIENTE:"));
        txtBuscarCliente.addActionListener(this::txtBuscarClienteActionPerformed);
        txtBuscarCliente.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtBuscarClienteKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBuscarClienteKeyReleased(evt);
            }
        });
        jPanel2.add(txtBuscarCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 210, -1));

        btnExportarExcel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/xlsx.png"))); // NOI18N
        btnExportarExcel.addActionListener(this::btnExportarExcelActionPerformed);
        jPanel2.add(btnExportarExcel, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 10, 40, 40));

        btnExportarPdf.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/archivo-pdf.png"))); // NOI18N
        btnExportarPdf.addActionListener(this::btnExportarPdfActionPerformed);
        jPanel2.add(btnExportarPdf, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 60, 40, 40));

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 400, 280, 110));

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblActualizarClientes.setAutoCreateRowSorter(true);
        tblActualizarClientes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "RUC_CEDULA", "NOMBRE", "APELLIDO", "TELEFONO", "DIRECCION", "ROL"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblActualizarClientes.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblActualizarClientesMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblActualizarClientes);

        jPanel3.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 870, 380));

        getContentPane().add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 870, 380));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtNombreClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNombreClienteActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNombreClienteActionPerformed

    private void txtNombreClienteKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNombreClienteKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtNombreCliente.transferFocus();
        }
    }//GEN-LAST:event_txtNombreClienteKeyPressed

    private void txtNombreClienteKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNombreClienteKeyReleased
        txtNombreCliente.setText(txtNombreCliente.getText().toUpperCase());
    }//GEN-LAST:event_txtNombreClienteKeyReleased

    private void txtTelefonoClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTelefonoClienteActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTelefonoClienteActionPerformed

    private void txtTelefonoClienteKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTelefonoClienteKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtTelefonoCliente.transferFocus();
        }
    }//GEN-LAST:event_txtTelefonoClienteKeyPressed

    private void txtTelefonoClienteKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTelefonoClienteKeyReleased

    }//GEN-LAST:event_txtTelefonoClienteKeyReleased

    private void txtTelefonoClienteKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtTelefonoClienteKeyTyped
        char car = evt.getKeyChar();
        if((car < '0' || car > '9')) {
            evt.consume(); // Ignora la tecla si no es un número
        }
    }//GEN-LAST:event_txtTelefonoClienteKeyTyped

    private void txtDireccionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDireccionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDireccionActionPerformed

    private void txtDireccionKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDireccionKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtDireccion.transferFocus();
        }
    }//GEN-LAST:event_txtDireccionKeyPressed

    private void txtDireccionKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDireccionKeyReleased
        txtDireccion.setText(txtDireccion.getText().toUpperCase());
    }//GEN-LAST:event_txtDireccionKeyReleased

    private void txtDireccionKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDireccionKeyTyped

    }//GEN-LAST:event_txtDireccionKeyTyped

    private void txtRucCIActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtRucCIActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtRucCIActionPerformed

    private void txtRucCIKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtRucCIKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtNombreCliente.requestFocus();
        }
    }//GEN-LAST:event_txtRucCIKeyPressed

    private void txtRucCIKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtRucCIKeyReleased
  
    }//GEN-LAST:event_txtRucCIKeyReleased

    private void txtRucCIKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtRucCIKeyTyped
        char car = evt.getKeyChar();
        if((car < '0' || car > '9')) {
            evt.consume(); // Ignora la tecla si no es un número
        }
    }//GEN-LAST:event_txtRucCIKeyTyped

    private void txtApellidoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtApellidoKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtApellido.transferFocus();
        }
    }//GEN-LAST:event_txtApellidoKeyPressed

    private void btnActualizarClienteMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnActualizarClienteMouseClicked

    }//GEN-LAST:event_btnActualizarClienteMouseClicked

    private void btnActualizarClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarClienteActionPerformed
        if (idSeleccionado == 0) {
            JOptionPane.showMessageDialog(null, "Seleccione una fila de la tabla primero");
        } else {
            int confirmacion = JOptionPane.showConfirmDialog(this, "¿Seguro que quiere actualizar este cliente?", "Confirmar actualizacion", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if(confirmacion == 0){
                try {
                    // 2. Usamos la variable global para el ID
                    cli.setId_cliente(idSeleccionado);
                    cli.setNombre(txtNombreCliente.getText().trim().toUpperCase());
                    cli.setApellido(txtApellido.getText().trim().toUpperCase());
                    cli.setDireccion(txtDireccion.getText().trim().toUpperCase());

                    // Limpiamos puntos de miles antes de convertir
                    cli.setRuc_cedula(txtRucCI.getText());
                    cli.setTelefono(txtTelefonoCliente.getText());
                    
                    String itemRol = (String) cmbRol.getSelectedItem();
                    if (itemRol == null || !itemRol.contains("|")) {
                        JOptionPane.showMessageDialog(this, "Seleccione un tipo de cliente válido.");
                        return;
                    }
                    int idRol = Integer.parseInt(itemRol.split("\\|")[0]);
                    cli.setId_rol(idRol);


                    // 3. Llamamos al DAO
                    if (cliDao.modificarCliente(cli)) {
                        JOptionPane.showMessageDialog(null, "¡Cliente actualizado!");
                        limpiarCampos();
                        idSeleccionado = 0; // Reseteamos la variable tras actualizar
                        listar();
                    } else {
                        JOptionPane.showMessageDialog(null, "Error al modificar en la base de datos.");
                    }
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(null, "Error: Asegúrate de ingresar solo números en los telefonos y ruc/ci.");
                }
            }
        }
    }//GEN-LAST:event_btnActualizarClienteActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        if (idSeleccionado != 0) {
            int pregunta = JOptionPane.showConfirmDialog(null, "¿Está seguro de eliminar este cliente?", "Confirmar", JOptionPane.YES_NO_OPTION);

            if (pregunta == 0) { // 0 es 'SI'
                if (cliDao.eliminarCliente(idSeleccionado)) {
                    JOptionPane.showMessageDialog(null, "Cliente eliminado correctamente");
                    limpiarCampos();
                    idSeleccionado = 0; // Reseteamos la variable
                    listar(); // Refrescamos la tabla para que ya no aparezca
                } else {
                    JOptionPane.showMessageDialog(null, "Error al eliminar al cliente.");
                }
            }
        } else {
            JOptionPane.showMessageDialog(null, "Seleccione una fila de la tabla primero.");
        }
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void txtBuscarClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarClienteActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBuscarClienteActionPerformed

    private void txtBuscarClienteKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBuscarClienteKeyPressed

    }//GEN-LAST:event_txtBuscarClienteKeyPressed

    private void txtBuscarClienteKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBuscarClienteKeyReleased
        txtBuscarCliente.setText(txtBuscarCliente.getText().toUpperCase());
    }//GEN-LAST:event_txtBuscarClienteKeyReleased

    private void btnExportarExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarExcelActionPerformed
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("Clientes.xlsx"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".xlsx")) ruta += ".xlsx";

            try {
                ExportadorExcel.exportar(tblActualizarClientes, ruta);
                JOptionPane.showMessageDialog(this, "Excel creado exitosamente");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnExportarExcelActionPerformed

    private void btnExportarPdfActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarPdfActionPerformed
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("Clientes.pdf"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".pdf")) ruta += ".pdf";

            try {
                ExportadorPDF.exportar(tblActualizarClientes, ruta, "LISTA DE CLIENTES");
                JOptionPane.showMessageDialog(this, "PDF creado exitosamente");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnExportarPdfActionPerformed

    private void tblActualizarClientesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblActualizarClientesMouseClicked
        int fila = tblActualizarClientes.getSelectedRow();
        if (fila < 0) return;

        idSeleccionado = Integer.parseInt(String.valueOf(tblActualizarClientes.getValueAt(fila, 0)));

        txtRucCI.setText(String.valueOf(tblActualizarClientes.getValueAt(fila, 1)));
        txtNombreCliente.setText(String.valueOf(tblActualizarClientes.getValueAt(fila, 2)));
        txtApellido.setText(String.valueOf(tblActualizarClientes.getValueAt(fila, 3)));
        txtTelefonoCliente.setText(String.valueOf(tblActualizarClientes.getValueAt(fila, 4)));
        txtDireccion.setText(String.valueOf(tblActualizarClientes.getValueAt(fila, 5)));

        String rolTabla = String.valueOf(tblActualizarClientes.getValueAt(fila, 6)).trim(); // puede ser ID o NOMBRE

        for (int i = 0; i < cmbRol.getItemCount(); i++) {
            String item = cmbRol.getItemAt(i); // "id|nombre"
            String[] parts = item.split("\\|", 2);
            String idItem = parts[0].trim();
            String nombreItem = (parts.length > 1 ? parts[1] : "").trim();

            // Caso 1: tabla trae ID
            if (rolTabla.equals(idItem)) {
                cmbRol.setSelectedIndex(i);
                break;
            }

            // Caso 2: tabla trae NOMBRE
            if (!nombreItem.isEmpty() && rolTabla.equalsIgnoreCase(nombreItem)) {
                cmbRol.setSelectedIndex(i);
                break;
            }
        }
    }//GEN-LAST:event_tblActualizarClientesMouseClicked

    private void txtApellidoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtApellidoKeyReleased
        txtApellido.setText(txtApellido.getText().toUpperCase());
    }//GEN-LAST:event_txtApellidoKeyReleased


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizarCliente;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnExportarExcel;
    private javax.swing.JButton btnExportarPdf;
    private javax.swing.JComboBox<String> cmbRol;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblActualizarClientes;
    private javax.swing.JTextField txtApellido;
    private javax.swing.JTextField txtBuscarCliente;
    private javax.swing.JTextField txtDireccion;
    private javax.swing.JTextField txtNombreCliente;
    private javax.swing.JTextField txtRucCI;
    private javax.swing.JTextField txtTelefonoCliente;
    // End of variables declaration//GEN-END:variables

    private void limpiarCampos() {
        txtNombreCliente.setText("");
        txtTelefonoCliente.setText("");
        txtDireccion.setText("");
        txtRucCI.setText("");
        txtApellido.setText("");
        txtNombreCliente.requestFocus(); // Pone el cursor de nuevo en el nombre
    }
}