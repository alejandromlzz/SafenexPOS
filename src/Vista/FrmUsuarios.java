package Vista;

import Modelo.Login;
import Modelo.Conexion;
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
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import Util.ExportadorExcel;
import Util.ExportadorPDF;
import Util.ResizeUtil;
import Util.TableSearchUtil;
import javax.swing.JFileChooser;
import javax.swing.SwingUtilities;

public class FrmUsuarios extends javax.swing.JInternalFrame {
    Modelo.Login usu = new Modelo.Login();
    Modelo.LoginDAO usuDao = new Modelo.LoginDAO();
    int idSeleccionado = 0;
    DefaultTableModel modelo = new DefaultTableModel();
    private TableSearchUtil buscador;
    public FrmUsuarios() {
        initComponents();
        aplicarListenerRecursivo(this);
        setSize(900, 550);
        listar();
        ajustarAnchoColumnas();
        configurarBordesFoco();
        buscarUsuarios("");
        // Buscador (por defecto: columna 2 = NOMBRE)
        buscador = new TableSearchUtil(tblUsuario, txtBuscarUsuario, 2);
        ResizeUtil.hacerResponsive(this);
    }

    @Override
    public void setMaximum(boolean maximum) throws java.beans.PropertyVetoException {
        super.setMaximum(maximum);
        javax.swing.SwingUtilities.invokeLater(() -> {
            Util.TableMaximizeUtil.ajustar(jPanel2, jScrollPane1, tblUsuario);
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
                        ((javax.swing.JLayeredPane)getParent()).moveToFront(FrmUsuarios.this);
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
    
    private void buscarUsuarios(String texto) {
        DefaultTableModel modelo = (DefaultTableModel) tblUsuario.getModel();
        modelo.setRowCount(0);

        try {
            Conexion conexion = new Conexion();
            Connection con = conexion.getConnection();
            
            String sql = "SELECT * FROM usuarios WHERE nombre_completo ILIKE ? OR usuario ILIKE ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, "%" + texto + "%");
            ps.setString(2, "%" + texto + "%");

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelo.addRow(new Object[]{
                    rs.getInt("id_usuario"),
                    rs.getString("nombre_completo"),
                    rs.getString("usuario"),
                    rs.getString("password"),
                    rs.getString("rol")
                });
            }

            if (modelo.getRowCount() == 0) listar();

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al buscar: " + e.getMessage());
        }
    }
    
    public void listar() {
        List<Login> lista = usuDao.listarUsuarios(); // Reutilizas el método del DAO
        modelo = (DefaultTableModel) tblUsuario.getModel(); 
        modelo.setRowCount(0);
        Object[] ob = new Object[5];
        for (int i = 0; i < lista.size(); i++) {
            ob[0] = lista.get(i).getId_usuario();
            ob[1] = lista.get(i).getNombre_completo();
            ob[2] = lista.get(i).getUsuario();
            ob[3] = lista.get(i).getPassword();
            ob[4] = lista.get(i).getRol();
            modelo.addRow(ob);
        }
        tblUsuario.setModel(modelo);
    }
    
    public void ajustarAnchoColumnas() {
        // Obtenemos el modelo de columnas
        javax.swing.table.TableColumnModel columnModel = tblUsuario.getColumnModel();

        // Definimos los anchos 
        columnModel.getColumn(0).setPreferredWidth(40);  // ID (pequeño)
        columnModel.getColumn(1).setPreferredWidth(200); // nombre_completo 
        columnModel.getColumn(2).setPreferredWidth(85); // usuario
        columnModel.getColumn(3).setPreferredWidth(100); //password
        columnModel.getColumn(4).setPreferredWidth(100); // rol

        // Si quieres que el ID NO se pueda mover ni cambiar de tamaño:
        columnModel.getColumn(0).setMinWidth(40);
        columnModel.getColumn(0).setMaxWidth(40);
    }
    
    public void configurarBordesFoco(){
        JTextField[] campos = {txtNombreCompleto, txtPassword, txtUsuario, txtBuscarUsuario};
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
        txtNombreCompleto = new javax.swing.JTextField();
        txtUsuario = new javax.swing.JTextField();
        txtPassword = new javax.swing.JPasswordField();
        CmbRol = new javax.swing.JComboBox<>();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblUsuario = new javax.swing.JTable();
        jPanel3 = new javax.swing.JPanel();
        btnGuardarUsuario = new javax.swing.JButton();
        txtBuscarUsuario = new javax.swing.JTextField();
        btnExportarExcel = new javax.swing.JButton();
        btnExportarPdf = new javax.swing.JButton();

        setClosable(true);
        setMaximizable(true);
        setTitle("REGISTRO DE USUARIOS");
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtNombreCompleto.setBorder(javax.swing.BorderFactory.createTitledBorder("NOMBRE Y APELLIDO:"));
        txtNombreCompleto.addActionListener(this::txtNombreCompletoActionPerformed);
        txtNombreCompleto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtNombreCompletoKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtNombreCompletoKeyReleased(evt);
            }
        });
        jPanel1.add(txtNombreCompleto, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 270, 40));

        txtUsuario.setBorder(javax.swing.BorderFactory.createTitledBorder("USUARIO:"));
        txtUsuario.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtUsuarioKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtUsuarioKeyReleased(evt);
            }
        });
        jPanel1.add(txtUsuario, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 10, 280, -1));

        txtPassword.setBorder(javax.swing.BorderFactory.createTitledBorder("PASSWORD:"));
        jPanel1.add(txtPassword, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, 270, -1));

        CmbRol.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Seleccionar.", "funcionario/a", "administrador" }));
        CmbRol.setBorder(javax.swing.BorderFactory.createTitledBorder("ROL:"));
        jPanel1.add(CmbRol, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 60, 280, 40));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 580, 110));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblUsuario.setAutoCreateRowSorter(true);
        tblUsuario.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "NOMBRE_COMPLETO", "USUARIO", "PASSWORD", "ROL"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblUsuario);

        jPanel2.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 870, 380));

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 130, 870, 380));

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnGuardarUsuario.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnGuardarUsuario.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/guardar-datos.png"))); // NOI18N
        btnGuardarUsuario.setText("GUARDAR USUARIO");
        btnGuardarUsuario.addActionListener(this::btnGuardarUsuarioActionPerformed);
        jPanel3.add(btnGuardarUsuario, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 60, 210, 40));

        txtBuscarUsuario.setBorder(javax.swing.BorderFactory.createTitledBorder("BUSCAR USUARIO:"));
        txtBuscarUsuario.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBuscarUsuarioKeyReleased(evt);
            }
        });
        jPanel3.add(txtBuscarUsuario, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 210, -1));

        btnExportarExcel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/xlsx.png"))); // NOI18N
        btnExportarExcel.addActionListener(this::btnExportarExcelActionPerformed);
        jPanel3.add(btnExportarExcel, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 10, 40, 40));

        btnExportarPdf.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/archivo-pdf.png"))); // NOI18N
        btnExportarPdf.addActionListener(this::btnExportarPdfActionPerformed);
        jPanel3.add(btnExportarPdf, new org.netbeans.lib.awtextra.AbsoluteConstraints(230, 60, 40, 40));

        getContentPane().add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 10, 280, 110));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtNombreCompletoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNombreCompletoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNombreCompletoActionPerformed

    private void txtNombreCompletoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNombreCompletoKeyReleased
        txtNombreCompleto.setText(txtNombreCompleto.getText());
    }//GEN-LAST:event_txtNombreCompletoKeyReleased

    private void btnGuardarUsuarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarUsuarioActionPerformed
        if (!txtNombreCompleto.getText().isEmpty() && !txtUsuario.getText().isEmpty() && !txtPassword.getText().isEmpty() && CmbRol.getSelectedIndex() != 0) { // Validar que se seleccionó un rol
        
        try {
            // Convertimos a formato apropiado y limpiamos espacios
            usu.setNombre_completo(txtNombreCompleto.getText().trim());
            usu.setUsuario(txtUsuario.getText().trim().toLowerCase()); // Usuario en minúsculas
            usu.setPassword(txtPassword.getText().trim()); // Considera encriptarla después
            usu.setRol(CmbRol.getSelectedItem().toString().toLowerCase()); // usuario o administrador
            
            
            if (usuDao.registrarUsuarios(usu)) {
                javax.swing.JOptionPane.showMessageDialog(null, "¡Usuario registrado correctamente!");
                limpiarCampos();
                listar(); // Si tienes una tabla de usuarios
            } else {
                javax.swing.JOptionPane.showMessageDialog(null, "Error al guardar: El nombre de usuario ya existe.");
            }
            
        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
            e.printStackTrace();
        }
        
    } else {
        javax.swing.JOptionPane.showMessageDialog(null, "Por favor, completa todos los campos y selecciona un rol.");
    }
    }//GEN-LAST:event_btnGuardarUsuarioActionPerformed

    private void txtNombreCompletoKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNombreCompletoKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtNombreCompleto.transferFocus();
        }
    }//GEN-LAST:event_txtNombreCompletoKeyPressed

    private void txtBuscarUsuarioKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBuscarUsuarioKeyReleased
        txtBuscarUsuario.setText(txtBuscarUsuario.getText());
        String texto = txtBuscarUsuario.getText().trim();
        if(texto.isEmpty() || texto.equals("BUSCAR USUARIO:")) {
            listar();
        } else {
            buscarUsuarios(texto);
        }
    }//GEN-LAST:event_txtBuscarUsuarioKeyReleased

    private void btnExportarExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarExcelActionPerformed
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("Usuarios.xlsx"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".xlsx")) ruta += ".xlsx";

            try {
                ExportadorExcel.exportar(tblUsuario, ruta);
                JOptionPane.showMessageDialog(this, "Excel creado exitosamente");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnExportarExcelActionPerformed

    private void btnExportarPdfActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarPdfActionPerformed
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("Usuarios.pdf"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".pdf")) ruta += ".pdf";

            try {
                ExportadorPDF.exportar(tblUsuario, ruta, "LISTA DE USUARIOS");
                JOptionPane.showMessageDialog(this, "PDF creado exitosamente");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }//GEN-LAST:event_btnExportarPdfActionPerformed

    private void txtUsuarioKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtUsuarioKeyReleased
        txtUsuario.setText(txtUsuario.getText());
    }//GEN-LAST:event_txtUsuarioKeyReleased

    private void txtUsuarioKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtUsuarioKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtUsuario.transferFocus();
        }
    }//GEN-LAST:event_txtUsuarioKeyPressed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> CmbRol;
    private javax.swing.JButton btnExportarExcel;
    private javax.swing.JButton btnExportarPdf;
    private javax.swing.JButton btnGuardarUsuario;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblUsuario;
    private javax.swing.JTextField txtBuscarUsuario;
    private javax.swing.JTextField txtNombreCompleto;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JTextField txtUsuario;
    // End of variables declaration//GEN-END:variables

    private void limpiarCampos() {
        txtNombreCompleto.setText("");
        txtPassword.setText("");
        txtUsuario.setText("");
        txtNombreCompleto.requestFocus(); // Pone el cursor de nuevo en el nombre
    }
}
