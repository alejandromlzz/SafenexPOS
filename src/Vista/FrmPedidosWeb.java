package Vista;

import Modelo.PedidoItemWeb;
import Modelo.PedidoWeb;
import Servicio.SupabasePedidosService;
import Util.AtajosUtil;
import Util.ResizeUtil;
import Util.TableStyleUtil;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

public class FrmPedidosWeb extends javax.swing.JInternalFrame {

    private SupabasePedidosService pedidosService = new SupabasePedidosService();

    public FrmPedidosWeb() {
        initComponents();
        setSize(1000, 550);
        AtajosUtil.registrarEsc(this);
        TableStyleUtil.estiloGris(tblDetalle);
        TableStyleUtil.estiloGris(tblPedidos);
        ResizeUtil.hacerResponsive(this);
        cargarPedidos();
    }
    
    /* Bloquea/desbloquea los botones durante operaciones de red. */
    private void setBotonesBloqueados(boolean bloqueado) {
        btnActualizar.setEnabled(!bloqueado);
        btnProcesar.setEnabled(!bloqueado);
        btnCancelarPedido.setEnabled(!bloqueado);
    }
    
    private void cargarPedidos() {
        setBotonesBloqueados(true);
 
        new SwingWorker<List<PedidoWeb>, Void>() {
 
            @Override
            protected List<PedidoWeb> doInBackground() throws Exception {
                return pedidosService.listarPedidosPendientes();
            }
 
            @Override
            protected void done() {
                try {
                    List<PedidoWeb> pedidos = get();
                    DefaultTableModel modelo = (DefaultTableModel) tblPedidos.getModel();
                    modelo.setRowCount(0);
 
                    for (PedidoWeb p : pedidos) {
                        modelo.addRow(new Object[]{
                            p.getId(),
                            p.getClienteName(),
                            p.getClienteTelefono(),
                            p.getTotal(),
                            p.getEstado(),
                            p.isProcesado() ? "SI" : "NO",
                            p.getCreatedAt()
                        });
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(
                        FrmPedidosWeb.this,
                        "Error al cargar pedidos: " + e.getCause().getMessage()
                    );
                } finally {
                    setBotonesBloqueados(false);
                }
            }
        }.execute();
    }

    private void cargarDetallePedido(long pedidoId) {
        setBotonesBloqueados(true);
 
        // Limpiar tabla mientras carga
        ((DefaultTableModel) tblDetalle.getModel()).setRowCount(0);
 
        new SwingWorker<List<PedidoItemWeb>, Void>() {
 
            @Override
            protected List<PedidoItemWeb> doInBackground() throws Exception {
                return pedidosService.listarItemsPedido(pedidoId);
            }
 
            @Override
            protected void done() {
                try {
                    List<PedidoItemWeb> items = get();
                    DefaultTableModel modelo = (DefaultTableModel) tblDetalle.getModel();
                    modelo.setRowCount(0);
 
                    for (PedidoItemWeb item : items) {
                        double subtotal = item.getCantidad() * item.getPrecioUnitario();
                        modelo.addRow(new Object[]{
                            item.getProductoNombre(),
                            item.getCantidad(),
                            item.getPrecioUnitario(),
                            subtotal
                        });
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(
                        FrmPedidosWeb.this,
                        "Error al cargar detalle: " + e.getCause().getMessage()
                    );
                } finally {
                    setBotonesBloqueados(false);
                }
            }
        }.execute();
    }
    
      private void crearPresupuestoDesdePedido(long pedidoId) {
        setBotonesBloqueados(true);
 
        new SwingWorker<Integer, Void>() {
 
            @Override
            protected Integer doInBackground() throws Exception {
                PedidoWeb pedido = pedidosService.buscarPedidoPorId(pedidoId);
 
                if (pedido == null) {
                    throw new Exception("No se encontró el pedido #" + pedidoId);
                }
 
                // Validar que el pedido no esté cancelado
                if ("CANCELADO".equalsIgnoreCase(pedido.getEstado())) {
                    throw new Exception("No se puede procesar un pedido cancelado.");
                }
 
                List<PedidoItemWeb> items = pedidosService.listarItemsPedido(pedidoId);
 
                java.util.List<Modelo.DetallePresupuestos> detalle = new java.util.ArrayList<>();
                double total = 0;
 
                for (PedidoItemWeb item : items) {
                    Modelo.DetallePresupuestos d = new Modelo.DetallePresupuestos();
                    d.setIdProducto((int) item.getProductoId());
                    d.setCantidad(item.getCantidad());
                    d.setPrecioUnitario(item.getPrecioUnitario());
                    d.setSubtotal(item.getCantidad() * item.getPrecioUnitario());
                    total += d.getSubtotal();
                    detalle.add(d);
                }
 
                Modelo.PresupuestosDAO dao = new Modelo.PresupuestosDAO();
                int idPresupuesto = dao.guardar(
                    null, total, 0, "WEB", null, null,
                    "Pedido Web #" + pedidoId, detalle
                );
 
                if (idPresupuesto <= 0) {
                    throw new Exception("No se pudo crear el presupuesto.");
                }
 
                pedidosService.vincularPresupuesto(pedidoId, idPresupuesto);
                pedidosService.marcarProcesado(pedidoId);
 
                return idPresupuesto;
            }
 
            @Override
            protected void done() {
                try {
                    int idPresupuesto = get();
                    cargarPedidos();
                    JOptionPane.showMessageDialog(
                        FrmPedidosWeb.this,
                        "Pedido convertido en presupuesto N° " + idPresupuesto
                    );
                } catch (Exception e) {
                    Throwable causa = e.getCause() != null ? e.getCause() : e;
                    JOptionPane.showMessageDialog(
                        FrmPedidosWeb.this,
                        causa.getMessage()
                    );
                    setBotonesBloqueados(false);
                }
                // Si fue exitoso, cargarPedidos() ya llama setBotonesBloqueados(false) al terminar
            }
        }.execute();
    }

    /* This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
    */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblDetalle = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPedidos = new javax.swing.JTable();
        jPanel3 = new javax.swing.JPanel();
        btnCancelarPedido = new javax.swing.JButton();
        btnActualizar = new javax.swing.JButton();
        btnProcesar = new javax.swing.JButton();

        setClosable(true);
        setMaximizable(true);
        setTitle("PEDIDOS WEB");
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblDetalle.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "PRODUCTO", "CANTIDAD", "PRECIO", "SUBTOTAL"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tblDetalle);
        if (tblDetalle.getColumnModel().getColumnCount() > 0) {
            tblDetalle.getColumnModel().getColumn(0).setResizable(false);
            tblDetalle.getColumnModel().getColumn(1).setResizable(false);
            tblDetalle.getColumnModel().getColumn(2).setResizable(false);
            tblDetalle.getColumnModel().getColumn(3).setResizable(false);
        }

        jPanel1.add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 480, 430));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 10, 480, 430));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblPedidos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "CLIENTE", "TELEFONO", "TOTAL", "ESTADO", "PROCESADO", "FECHA"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblPedidos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblPedidosMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblPedidos);
        if (tblPedidos.getColumnModel().getColumnCount() > 0) {
            tblPedidos.getColumnModel().getColumn(0).setResizable(false);
            tblPedidos.getColumnModel().getColumn(1).setResizable(false);
            tblPedidos.getColumnModel().getColumn(2).setResizable(false);
            tblPedidos.getColumnModel().getColumn(3).setResizable(false);
            tblPedidos.getColumnModel().getColumn(4).setResizable(false);
            tblPedidos.getColumnModel().getColumn(5).setResizable(false);
            tblPedidos.getColumnModel().getColumn(6).setResizable(false);
        }

        jPanel2.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 480, 430));

        getContentPane().add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 480, 430));

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnCancelarPedido.setBackground(new java.awt.Color(255, 51, 0));
        btnCancelarPedido.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnCancelarPedido.setText("CANCELAR PEDIDO");
        btnCancelarPedido.addActionListener(this::btnCancelarPedidoActionPerformed);
        jPanel3.add(btnCancelarPedido, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 10, 160, 40));

        btnActualizar.setText("ACTUALIZAR");
        btnActualizar.addActionListener(this::btnActualizarActionPerformed);
        jPanel3.add(btnActualizar, new org.netbeans.lib.awtextra.AbsoluteConstraints(845, 10, 120, 40));

        btnProcesar.setText("PROCESAR PEDIDO");
        btnProcesar.addActionListener(this::btnProcesarActionPerformed);
        jPanel3.add(btnProcesar, new org.netbeans.lib.awtextra.AbsoluteConstraints(680, 10, 160, 40));

        getContentPane().add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 450, 970, 60));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void tblPedidosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblPedidosMouseClicked
        int fila = tblPedidos.getSelectedRow();
        if (fila < 0) return;
 
        Object valor = tblPedidos.getValueAt(fila, 0);
        if (valor == null) return;
 
        long pedidoId = Long.parseLong(valor.toString());
        cargarDetallePedido(pedidoId);
    }//GEN-LAST:event_tblPedidosMouseClicked

    private void btnCancelarPedidoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarPedidoActionPerformed
        int fila = tblPedidos.getSelectedRow();

        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un pedido");
            return;
        }

        String procesado = tblPedidos.getValueAt(fila, 5).toString();
        if ("SI".equals(procesado)) {
            JOptionPane.showMessageDialog(this, "No se puede cancelar un pedido ya procesado.");
            return;
        }

        String estado = tblPedidos.getValueAt(fila, 4).toString();
        if ("CANCELADO".equalsIgnoreCase(estado)) {
            JOptionPane.showMessageDialog(this, "Este pedido ya está cancelado.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "¿Confirma la cancelación del pedido seleccionado?",
            "Cancelar Pedido",
            JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) return;

        long pedidoId = Long.parseLong(tblPedidos.getValueAt(fila, 0).toString());
        setBotonesBloqueados(true);

        new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground() throws Exception {
                pedidosService.cancelarPedido(pedidoId);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    cargarPedidos();
                    JOptionPane.showMessageDialog(
                        FrmPedidosWeb.this,
                        "Pedido cancelado correctamente."
                    );
                } catch (Exception e) {
                    Throwable causa = e.getCause() != null ? e.getCause() : e;
                    JOptionPane.showMessageDialog(
                        FrmPedidosWeb.this,
                        causa.getMessage()
                    );
                    setBotonesBloqueados(false);
                }
            }
        }.execute();
    }//GEN-LAST:event_btnCancelarPedidoActionPerformed

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
        cargarPedidos();
    }//GEN-LAST:event_btnActualizarActionPerformed

    private void btnProcesarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProcesarActionPerformed
        int fila = tblPedidos.getSelectedRow();
 
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un pedido");
            return;
        }
 
        Object idValor = tblPedidos.getValueAt(fila, 0);
        if (idValor == null) return;
 
        long pedidoId = Long.parseLong(idValor.toString());
 
        String procesado = tblPedidos.getValueAt(fila, 5).toString();
        if ("SI".equals(procesado)) {
            JOptionPane.showMessageDialog(this, "Este pedido ya fue procesado");
            return;
        }
 
        String estado = tblPedidos.getValueAt(fila, 4).toString();
        if ("CANCELADO".equalsIgnoreCase(estado)) {
            JOptionPane.showMessageDialog(this, "No se puede procesar un pedido cancelado.");
            return;
        }
 
        crearPresupuestoDesdePedido(pedidoId);
    }//GEN-LAST:event_btnProcesarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnCancelarPedido;
    private javax.swing.JButton btnProcesar;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable tblDetalle;
    private javax.swing.JTable tblPedidos;
    // End of variables declaration//GEN-END:variables
}