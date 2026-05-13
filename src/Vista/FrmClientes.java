package Vista;

import Modelo.Clientes;
import Modelo.RolCliente;
import Util.AtajosUtil;
import Util.ResizeUtil;
import java.awt.Color;
import java.awt.event.KeyEvent;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import Util.ExportadorExcel;
import Util.ExportadorPDF;
import Util.TableSearchUtil;
import Util.TableStyleUtil;

public class FrmClientes extends javax.swing.JInternalFrame {
    
    Modelo.ClientesDAO cliDao = new Modelo.ClientesDAO();
    DefaultTableModel modeloTabla = new DefaultTableModel();
    private TableSearchUtil buscadorClientes;
    
    public FrmClientes() {
        initComponents();
        AtajosUtil.registrarEsc(this);
        AtajosUtil.registrar(this, "F9", "guardar", () ->btnGuardarCliente.doClick());
        setSize(900, 550);
        aplicarListenerRecursivo(this);
        cargarRoles();
        listarClientes();
        configurarBordesFoco();
        buscadorClientes = new TableSearchUtil(tblClientes, txtBuscarCliente, 2);
        ResizeUtil.hacerResponsive(this);
        TableStyleUtil.estiloGris(tblClientes);
    }

    private void cargarRoles() {
        List<RolCliente> roles = cliDao.listarRoles();

        DefaultComboBoxModel modelo = new DefaultComboBoxModel();
        for (RolCliente rol : roles) {
            modelo.addElement(rol);
        }
        cmbRol.setModel(modelo);
    }
    
    private void listarClientes() {
        modeloTabla = (DefaultTableModel) tblClientes.getModel();
        modeloTabla.setRowCount(0);

        List<Clientes> lista = cliDao.listarTodos();
        for (Clientes c : lista) {
            Object[] fila = {
                c.getId_cliente(),
                c.getRuc_cedula()!= null ? c.getRuc_cedula(): "",
                c.getNombre()    != null ? c.getNombre()    : "",
                c.getApellido()  != null ? c.getApellido()  : "",
                c.getTelefono()  != null ? c.getTelefono()  : "",
                c.getDireccion() != null ? c.getDireccion() : "",
                c.getNombreRol() != null ? c.getNombreRol() : ""
            };
            modeloTabla.addRow(fila);
        }
    }
    
    private void limpiarFormulario() {
        JTextField[] campos = {
            txtNombreCliente,
            txtApellido,
            txtDireccion,
            txtTelefonoCliente,
            txtRucCI
        };

        for (JTextField campo : campos) {
            campo.setText("");
        }

        cmbRol.setSelectedIndex(0);
        txtNombreCliente.requestFocus();
    }
        
    public void configurarBordesFoco(){
        JTextField[] campos = {txtNombreCliente, txtRucCI, txtTelefonoCliente, txtDireccion, txtApellido, txtBuscarCliente};
        Color celeste = new Color(0, 191, 255);
        
        for (JTextField campo : campos) {
            String titulo = "";
            if (campo.getBorder() instanceof javax.swing.border.TitledBorder titledBorder){
                titulo = titledBorder.getTitle();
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
                        jLayeredPane.moveToFront(FrmClientes.this);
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
     
    @Override
    public void setMaximum(boolean maximum) throws java.beans.PropertyVetoException {
        super.setMaximum(maximum);
        javax.swing.SwingUtilities.invokeLater(() -> {
            Util.TableMaximizeUtil.ajustar(jPanel3, jScrollPane1, tblClientes);
        });
    }
    
    /* This method is called from within the constructor to initialize the form.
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
        btnGuardarCliente = new javax.swing.JButton();
        txtBuscarCliente = new javax.swing.JTextField();
        btnExportarExcel = new javax.swing.JButton();
        btnExportarPdf = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblClientes = new javax.swing.JTable();

        setClosable(true);
        setMaximizable(true);
        setTitle("NUEVO CLIENTE");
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
        cmbRol.addActionListener(this::cmbRolActionPerformed);
        jPanel1.add(cmbRol, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 80, 180, 20));

        jLabel1.setFont(new java.awt.Font("Noto Sans", 1, 10)); // NOI18N
        jLabel1.setText("TIPO DE CLIENTE:");
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 65, -1, -1));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 580, 110));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnGuardarCliente.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnGuardarCliente.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/guardar-datos.png"))); // NOI18N
        btnGuardarCliente.setText("(F9) GUARDAR CLIENTE");
        btnGuardarCliente.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnGuardarClienteMouseClicked(evt);
            }
        });
        btnGuardarCliente.addActionListener(this::btnGuardarClienteActionPerformed);
        jPanel2.add(btnGuardarCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, 210, 41));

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

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 10, 280, 110));

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblClientes.setAutoCreateRowSorter(true);
        tblClientes.setModel(new javax.swing.table.DefaultTableModel(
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
        tblClientes.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblClientesMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblClientes);
        if (tblClientes.getColumnModel().getColumnCount() > 0) {
            tblClientes.getColumnModel().getColumn(0).setResizable(false);
            tblClientes.getColumnModel().getColumn(0).setPreferredWidth(70);
            tblClientes.getColumnModel().getColumn(1).setResizable(false);
            tblClientes.getColumnModel().getColumn(1).setPreferredWidth(100);
            tblClientes.getColumnModel().getColumn(2).setResizable(false);
            tblClientes.getColumnModel().getColumn(2).setPreferredWidth(150);
            tblClientes.getColumnModel().getColumn(3).setResizable(false);
            tblClientes.getColumnModel().getColumn(3).setPreferredWidth(150);
            tblClientes.getColumnModel().getColumn(4).setResizable(false);
            tblClientes.getColumnModel().getColumn(4).setPreferredWidth(100);
            tblClientes.getColumnModel().getColumn(5).setResizable(false);
            tblClientes.getColumnModel().getColumn(5).setPreferredWidth(100);
            tblClientes.getColumnModel().getColumn(6).setResizable(false);
            tblClientes.getColumnModel().getColumn(6).setPreferredWidth(80);
        }

        jPanel3.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 870, 380));

        getContentPane().add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 130, 870, 380));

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
            evt.consume();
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
            evt.consume();
        }
    }//GEN-LAST:event_txtRucCIKeyTyped

    private void txtApellidoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtApellidoKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtApellido.transferFocus();
        }
    }//GEN-LAST:event_txtApellidoKeyPressed

    private void btnGuardarClienteMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnGuardarClienteMouseClicked

    }//GEN-LAST:event_btnGuardarClienteMouseClicked

    private void btnGuardarClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarClienteActionPerformed
        if (txtNombreCliente.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "El nombre es obligatorio",
                "Validación",
                JOptionPane.WARNING_MESSAGE);
            txtNombreCliente.requestFocus();
            return;
        }

        try {
            Object item = cmbRol.getSelectedItem();
            RolCliente rolSeleccionado = (RolCliente) item;

            Clientes cliente = new Clientes();
            cliente.setNombre(txtNombreCliente.getText().trim());
            cliente.setApellido(txtApellido.getText().trim());
            cliente.setDireccion(txtDireccion.getText().trim());
            cliente.setTelefono(txtTelefonoCliente.getText().trim());
            cliente.setRuc_cedula(txtRucCI.getText().trim());
            cliente.setId_rol(rolSeleccionado.getId_rol());

            if (cliDao.registrarCliente(cliente)) {
                JOptionPane.showMessageDialog(this,
                    """
                    ¡Cliente registrado exitosamente!
                    Nombre: """ + cliente.getNombre() + "\n" +
                    "Rol: " + rolSeleccionado.getNombre_rol(),
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);

                limpiarFormulario();
                listarClientes();
            } else {
                JOptionPane.showMessageDialog(this,
                    "Error al registrar el cliente",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }//GEN-LAST:event_btnGuardarClienteActionPerformed

    private void txtBuscarClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarClienteActionPerformed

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
                ExportadorExcel.exportar(tblClientes, ruta);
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

            if (ruta == null || ruta.isBlank()) {
                JOptionPane.showMessageDialog(this, "Ruta inválida");
                return;
            }

            try {
                ExportadorPDF.exportar(tblClientes, ruta, "LISTA DE CLIENTES");
                JOptionPane.showMessageDialog(this, "PDF creado exitosamente");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error al exportar PDF");
                e.printStackTrace();
            }
        }
    }//GEN-LAST:event_btnExportarPdfActionPerformed

    private void tblClientesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblClientesMouseClicked
        
    }//GEN-LAST:event_tblClientesMouseClicked

    private void txtApellidoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtApellidoKeyReleased
        txtApellido.setText(txtApellido.getText().toUpperCase());
    }//GEN-LAST:event_txtApellidoKeyReleased

    private void cmbRolActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbRolActionPerformed
       
    }//GEN-LAST:event_cmbRolActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnExportarExcel;
    private javax.swing.JButton btnExportarPdf;
    private javax.swing.JButton btnGuardarCliente;
    private javax.swing.JComboBox<String> cmbRol;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblClientes;
    private javax.swing.JTextField txtApellido;
    private javax.swing.JTextField txtBuscarCliente;
    private javax.swing.JTextField txtDireccion;
    private javax.swing.JTextField txtNombreCliente;
    private javax.swing.JTextField txtRucCI;
    private javax.swing.JTextField txtTelefonoCliente;
    // End of variables declaration//GEN-END:variables
}