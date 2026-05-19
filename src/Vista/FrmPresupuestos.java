package Vista;
 
import Modelo.PresupuestosDAO;
import Modelo.PresupuestosDAO.PresupuestoRow;
import Util.AtajosUtil;
import Util.GsFormatter;
import Util.ResizeUtil;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
 
public class FrmPresupuestos extends javax.swing.JInternalFrame {
 
    private final PresupuestosDAO dao = new PresupuestosDAO();
    private DefaultTableModel modelo;
 
    public FrmPresupuestos() {
        initComponents();
        AtajosUtil.registrarEsc(this);
        setSize(new Dimension(900, 550));
        inicializarTabla();
        aplicarListenerRecursivo(this);
        ResizeUtil.hacerResponsive(this);
        configurarBordesFoco();
        filtrar();
    }
 
    private void inicializarTabla() {
        modelo = new DefaultTableModel(
            new Object[][]{},
            new String[]{"NRO", "FECHA", "CLIENTE", "TOTAL GS", "DESCUENTO", "TIPO PAGO", "VENDEDOR", "USUARIO", "ESTADO"}
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblPresupuestos.setModel(modelo);
 
        tblPresupuestos.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                if (value instanceof java.time.LocalDateTime)
                    value = ((java.time.LocalDateTime) value)
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                if (value instanceof Double)
                    value = GsFormatter.format(((Double) value).longValue()) + " Gs";
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
 
                Object estado = table.getModel().getValueAt(row, 8);
                if ("FACTURADO".equals(estado)) {
                    setBackground(isSelected ? table.getSelectionBackground() : new Color(220, 255, 220));
                } else if ("CANCELADO".equals(estado)) {
                    setBackground(isSelected ? new Color(180, 0, 0) : new Color(255, 180, 180));
                } else {
                    setBackground(isSelected ? new Color(51, 100, 200) : new Color(204, 229, 255));
                }
                setForeground(isSelected ? table.getSelectionForeground() : Color.BLACK);
                return this;
            }
        });
        tblPresupuestos.setRowHeight(26);
        tblPresupuestos.setAutoCreateRowSorter(true);
    }
 
    private void filtrar() {
        String cliente = txtCliente.getText().trim();
        String estado  = cmbEstado.getSelectedItem().toString();
        Integer nro    = null;
 
        if (!txtNro.getText().isBlank() && !txtNro.getText().equalsIgnoreCase("TODOS")) {
            try { nro = Integer.parseInt(txtNro.getText().trim()); } catch (Exception ignored) {}
        }
 
        modelo.setRowCount(0);
        List<PresupuestoRow> lista = dao.filtrar(cliente, estado, nro);
        for (PresupuestoRow p : lista) {
            modelo.addRow(new Object[]{
                p.idPresupuesto, p.fecha, p.cliente,
                p.totalGs, p.descuentoGs, p.tipoPago,
                p.vendedor, p.usuario, p.estado
            });
        }
        lblResultados.setText("Resultados: " + lista.size());
    }
 
    private void cargarEnVenta() {
        int fila = tblPresupuestos.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un presupuesto de la tabla.");
            return;
        }
        int modelRow = tblPresupuestos.convertRowIndexToModel(fila);
        String estado = modelo.getValueAt(modelRow, 8).toString();
 
        if ("FACTURADO".equals(estado)) {
            JOptionPane.showMessageDialog(this,
                "Este presupuesto ya fue facturado.", "No disponible", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if ("CANCELADO".equals(estado)) {
            JOptionPane.showMessageDialog(this,
                "Este presupuesto está cancelado.", "No disponible", JOptionPane.WARNING_MESSAGE);
            return;
        }
 
        int idPresupuesto = (int) modelo.getValueAt(modelRow, 0);
 
        // Buscar FrmVenta abierto en el panel
        javax.swing.JLayeredPane panel = (javax.swing.JLayeredPane) getParent();
        FrmVenta frmVenta = null;
        if (panel != null) {
            for (java.awt.Component c : panel.getComponents()) {
                if (c instanceof FrmVenta frm) {
                    frmVenta = frm;
                    break;
                }
            }
        }
 
        if (frmVenta == null) {
            frmVenta = new FrmVenta();
            if (panel != null) {
                panel.add(frmVenta, javax.swing.JLayeredPane.PALETTE_LAYER);
                int x = (panel.getWidth() - frmVenta.getWidth()) / 2;
                int y = ((panel.getHeight() - frmVenta.getHeight()) / 2) + 60;
                frmVenta.setLocation(x, y);

                final FrmVenta frmVentaFinal = frmVenta; // ← agregar esta línea
                frmVentaFinal.addInternalFrameListener(new javax.swing.event.InternalFrameAdapter() {
                    @Override
                    public void internalFrameActivated(javax.swing.event.InternalFrameEvent e) {
                        panel.moveToFront(frmVentaFinal); // ← usar frmVentaFinal
                    }
                });
                frmVentaFinal.setVisible(true);
            }
        }

        // Cargar el presupuesto en FrmVenta
        frmVenta.cargarPresupuesto(idPresupuesto);
        try { frmVenta.setSelected(true); } catch (java.beans.PropertyVetoException ex) {}
        
        // Cargar el presupuesto en FrmVenta
        frmVenta.cargarPresupuesto(idPresupuesto);
        try { frmVenta.setSelected(true); } catch (java.beans.PropertyVetoException ex) {}
 
        dispose();
    }
 
    private void cancelarPresupuesto() {
        int fila = tblPresupuestos.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un presupuesto de la tabla.");
            return;
        }
        int modelRow = tblPresupuestos.convertRowIndexToModel(fila);
        int idPresupuesto = (int) modelo.getValueAt(modelRow, 0);
        String estado = modelo.getValueAt(modelRow, 8).toString().trim().toUpperCase();
 
        if (!"PENDIENTE".equals(estado)) {
            JOptionPane.showMessageDialog(this,
                "Solo se pueden cancelar presupuestos PENDIENTES.", "No permitido",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
 
        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Cancelar el presupuesto #" + String.format("%04d", idPresupuesto) + "?",
            "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
 
        if (dao.cancelar(idPresupuesto)) {
            JOptionPane.showMessageDialog(this, "Presupuesto cancelado correctamente.");
            filtrar();
        } else {
            JOptionPane.showMessageDialog(this, "Error al cancelar.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void buscarCliente() {
        String texto = txtCliente.getText().trim();
        if (texto.isEmpty()) return;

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
 
    private void limpiar() {
        txtCliente.setText("");
        txtNro.setText("");
        cmbEstado.setSelectedIndex(0);
        modelo.setRowCount(0);
        lblResultados.setText("Resultados: 0");
    }
    
    public void configurarBordesFoco(){
        JTextField[] campos = {txtCliente, txtNro};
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
            Util.TableMaximizeUtil.ajustar(pnlTabla, jScrollPane1, tblPresupuestos));
    }

    /* This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
    */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlTabla = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPresupuestos = new javax.swing.JTable();
        pnlFiltros = new javax.swing.JPanel();
        lblCli = new javax.swing.JLabel();
        lblNro = new javax.swing.JLabel();
        lblEstado = new javax.swing.JLabel();
        txtCliente = new javax.swing.JTextField();
        txtNro = new javax.swing.JTextField();
        cmbEstado = new javax.swing.JComboBox<>();
        btnFiltrar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        lblResultados = new javax.swing.JLabel();
        pnlBotones = new javax.swing.JPanel();
        btnCargar = new javax.swing.JButton();
        btnCancelar = new javax.swing.JButton();
        lblHint = new javax.swing.JLabel();

        setClosable(true);
        setMaximizable(true);
        setTitle("PRESUPUESTOS");
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlTabla.setBackground(new java.awt.Color(255, 255, 255));
        pnlTabla.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlTabla.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblPresupuestos.setModel(new javax.swing.table.DefaultTableModel(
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
        tblPresupuestos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblPresupuestosMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblPresupuestos);

        pnlTabla.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 870, 350));

        getContentPane().add(pnlTabla, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 150, 870, 350));

        pnlFiltros.setBackground(new java.awt.Color(255, 255, 255));
        pnlFiltros.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlFiltros.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblCli.setFont(new java.awt.Font("Adwaita Sans", 1, 14)); // NOI18N
        lblCli.setText("CLIENTE:");
        pnlFiltros.add(lblCli, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 12, -1, -1));

        lblNro.setFont(new java.awt.Font("Adwaita Sans", 1, 14)); // NOI18N
        lblNro.setText("NRO:");
        pnlFiltros.add(lblNro, new org.netbeans.lib.awtextra.AbsoluteConstraints(270, 12, -1, -1));

        lblEstado.setFont(new java.awt.Font("Adwaita Sans", 1, 14)); // NOI18N
        lblEstado.setText("ESTADO:");
        pnlFiltros.add(lblEstado, new org.netbeans.lib.awtextra.AbsoluteConstraints(410, 12, -1, -1));

        txtCliente.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtClienteKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtClienteKeyReleased(evt);
            }
        });
        pnlFiltros.add(txtCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 10, 150, -1));

        txtNro.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtNroKeyPressed(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtNroKeyTyped(evt);
            }
        });
        pnlFiltros.add(txtNro, new org.netbeans.lib.awtextra.AbsoluteConstraints(310, 10, 80, -1));

        cmbEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TODOS", "PENDIENTE", "FACTURADO", "CANCELADO" }));
        pnlFiltros.add(cmbEstado, new org.netbeans.lib.awtextra.AbsoluteConstraints(480, 10, 130, -1));

        btnFiltrar.setBackground(new java.awt.Color(0, 120, 215));
        btnFiltrar.setFont(new java.awt.Font("Inter", 1, 14)); // NOI18N
        btnFiltrar.setForeground(new java.awt.Color(255, 255, 255));
        btnFiltrar.setText("FILTRAR");
        btnFiltrar.addActionListener(this::btnFiltrarActionPerformed);
        pnlFiltros.add(btnFiltrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 6, 100, 30));

        btnLimpiar.setBackground(new java.awt.Color(220, 50, 50));
        btnLimpiar.setFont(new java.awt.Font("Inter", 1, 14)); // NOI18N
        btnLimpiar.setForeground(new java.awt.Color(255, 255, 255));
        btnLimpiar.setText("LIMPIAR");
        btnLimpiar.addActionListener(this::btnLimpiarActionPerformed);
        pnlFiltros.add(btnLimpiar, new org.netbeans.lib.awtextra.AbsoluteConstraints(750, 6, 100, 30));

        lblResultados.setFont(new java.awt.Font("Inter", 1, 12)); // NOI18N
        lblResultados.setForeground(new java.awt.Color(0, 100, 200));
        lblResultados.setText("Resultados...");
        pnlFiltros.add(lblResultados, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 44, -1, -1));

        getContentPane().add(pnlFiltros, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 870, 65));

        pnlBotones.setBackground(new java.awt.Color(255, 255, 255));
        pnlBotones.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlBotones.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnCargar.setBackground(new java.awt.Color(51, 153, 255));
        btnCargar.setFont(new java.awt.Font("Inter", 1, 13)); // NOI18N
        btnCargar.setForeground(new java.awt.Color(255, 255, 255));
        btnCargar.setText("CARGAR EN VENTA");
        btnCargar.addActionListener(this::btnCargarActionPerformed);
        pnlBotones.add(btnCargar, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 8, 200, 35));

        btnCancelar.setBackground(new java.awt.Color(180, 0, 0));
        btnCancelar.setFont(new java.awt.Font("Inter", 1, 13)); // NOI18N
        btnCancelar.setForeground(new java.awt.Color(255, 255, 255));
        btnCancelar.setText("CANCELAR PRESUPUESTO");
        btnCancelar.addActionListener(this::btnCancelarActionPerformed);
        pnlBotones.add(btnCancelar, new org.netbeans.lib.awtextra.AbsoluteConstraints(225, 8, 220, 35));

        lblHint.setFont(new java.awt.Font("Inter", 0, 12)); // NOI18N
        lblHint.setText("* Doble clic en una fila para cargar en venta");
        pnlBotones.add(lblHint, new org.netbeans.lib.awtextra.AbsoluteConstraints(460, 14, -1, -1));

        getContentPane().add(pnlBotones, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 85, 870, 55));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtClienteKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtClienteKeyPressed
        if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) buscarCliente();
    }//GEN-LAST:event_txtClienteKeyPressed

    private void txtClienteKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtClienteKeyReleased
        txtCliente.setText(txtCliente.getText().toUpperCase());
    }//GEN-LAST:event_txtClienteKeyReleased

    private void txtNroKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNroKeyPressed
        if (evt.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) filtrar();
    }//GEN-LAST:event_txtNroKeyPressed

    private void txtNroKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtNroKeyTyped
        if (!Character.isDigit(evt.getKeyChar()) &&  evt.getKeyChar() != java.awt.event.KeyEvent.VK_BACK_SPACE) evt.consume();
    }//GEN-LAST:event_txtNroKeyTyped

    private void tblPresupuestosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblPresupuestosMouseClicked
        if (evt.getClickCount() == 2) cargarEnVenta();
    }//GEN-LAST:event_tblPresupuestosMouseClicked

    private void btnFiltrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFiltrarActionPerformed
        filtrar();
    }//GEN-LAST:event_btnFiltrarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiar();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnCargarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCargarActionPerformed
        cargarEnVenta();
    }//GEN-LAST:event_btnCargarActionPerformed

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        cancelarPresupuesto();
    }//GEN-LAST:event_btnCancelarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnCargar;
    private javax.swing.JButton btnFiltrar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JComboBox<String> cmbEstado;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblCli;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JLabel lblHint;
    private javax.swing.JLabel lblNro;
    private javax.swing.JLabel lblResultados;
    private javax.swing.JPanel pnlBotones;
    private javax.swing.JPanel pnlFiltros;
    private javax.swing.JPanel pnlTabla;
    private javax.swing.JTable tblPresupuestos;
    private javax.swing.JTextField txtCliente;
    private javax.swing.JTextField txtNro;
    // End of variables declaration//GEN-END:variables
}