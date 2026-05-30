package Vista;

import Modelo.PrecioConfig;
import Modelo.PrecioConfigDAO;
import Util.GsFormatter;
import Util.ResizeUtil;
import Util.TableSearchUtil;
import Util.TableStyleUtil;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.KeyEvent;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class FrmConfigListaPrecios extends javax.swing.JInternalFrame {
    
    private final PrecioConfigDAO dao = new PrecioConfigDAO();
    private boolean syncActiva = false;
    private int costoActual = 0;
    private TableSearchUtil buscadorProductos;
    
   public FrmConfigListaPrecios() {
        initComponents();
        this.setSize(new Dimension(1100, 700));
        aplicarListenerRecursivo(this);
        configurarBordesFoco();
        configurarTablaGeneral();
        configurarTablaProducto();
        cargarActualesEnPanelDerecho();
        cargarTablaGeneral();
        cargarTablaProducto();
        buscadorProductos = new TableSearchUtil(tblPreview1, txtBuscarProducto, 1);
        configurarListenerSeleccion();
        configurarSincronizacion();
        aplicarRendererGs(tblPreview, 4);
        aplicarRendererGs(tblPreview1, 5);
        ResizeUtil.hacerResponsive(this);
        TableStyleUtil.estiloGris(tblPreview);
        TableStyleUtil.centrarContenido(tblPreview);
        TableStyleUtil.estiloGris(tblPreview1);
        TableStyleUtil.centrarContenido(tblPreview1);
    }
   
    //  [1] btnReset: MIXTO -> GENERAL
    private void ejecutarReset() {
        int viewRow = tblPreview1.getSelectedRow();
        if (viewRow < 0) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "Seleccione un producto en la tabla primero.",
                "Sin seleccion", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow  = tblPreview1.convertRowIndexToModel(viewRow);
        String modo   = tblPreview1.getModel().getValueAt(modelRow, 2).toString();
        String nombre = tblPreview1.getModel().getValueAt(modelRow, 1).toString();

        if ("GENERAL".equalsIgnoreCase(modo)) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "\"" + nombre + "\" ya esta en modo GENERAL.",
                "Sin cambios", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int ok = javax.swing.JOptionPane.showConfirmDialog(this,
            "Resetear \"" + nombre + "\" a precios GENERALES?\n" +
            "Se eliminaran sus precios especiales (MIXTO -> GENERAL).",
            "Confirmar Reset", javax.swing.JOptionPane.YES_NO_OPTION,
            javax.swing.JOptionPane.QUESTION_MESSAGE);

        if (ok != javax.swing.JOptionPane.YES_OPTION) return;

        try {
            int idProducto = toInt(tblPreview1.getModel().getValueAt(modelRow, 0));
            dao.eliminarPreciosEspecialesProducto(idProducto);
            cargarTablaProducto();

            if (viewRow < tblPreview1.getRowCount())
                tblPreview1.setRowSelectionInterval(viewRow, viewRow);

            javax.swing.JOptionPane.showMessageDialog(this,
                "\"" + nombre + "\" vuelve a usar configuracion GENERAL.",
                "Reset exitoso", javax.swing.JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            error("Error al resetear", e);
        }
    }
    
    //  [2] Seleccion de fila -> cargar paneles
    private void configurarListenerSeleccion() {
        tblPreview1.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            cargarPanelesDesdeFilaSeleccionada();
        });
    }
    
    private void cargarPanelesDesdeFilaSeleccionada() {
        int viewRow = tblPreview1.getSelectedRow();
        System.out.println("SELECCION viewRow=" + viewRow + " cols=" + tblPreview1.getModel().getColumnCount());
        if (viewRow < 0) { costoActual = 0; return; }

        int    modelRow   = tblPreview1.convertRowIndexToModel(viewRow);
        var    model      = tblPreview1.getModel();
        int    idProducto = toInt(model.getValueAt(modelRow, 0));
        long   precioVenta = toLong(model.getValueAt(modelRow, 3));
        double margenMin   = toDouble(model.getValueAt(modelRow, 4));
        long   pA          = toLong(model.getValueAt(modelRow, 5));
        long   pB          = toLong(model.getValueAt(modelRow, 6));
        long   pC          = toLong(model.getValueAt(modelRow, 7));
        long   pM          = toLong(model.getValueAt(modelRow, 8));

        costoActual = obtenerPrecioCompra(idProducto);

        syncActiva = true;
        try {
            txtDescuentoA.setText(GsFormatter.format(pA));
            txtDescuentoB.setText(GsFormatter.format(pB));
            txtDescuentoC.setText(GsFormatter.format(pC));
            txtDescuentoMayorista.setText(GsFormatter.format(pM));
            txtMargenBase.setText(GsFormatter.format(precioVenta));
            txtMargenMinimoEdit1.setText(intStr(margenMin));
            if (costoActual > 0) {
                long pisoGs = Math.round(costoActual * (1.0 + margenMin / 100.0));
                txtMargenMinimoGs.setText(GsFormatter.format(pisoGs));
            } else {
                txtMargenMinimoGs.setText("0");
            }

            if (precioVenta > 0) {
                txtDescAEdit1.setText(calcPctStr(pA, precioVenta));
                txtDescBEdit1.setText(calcPctStr(pB, precioVenta));
                txtDescCEdit1.setText(calcPctStr(pC, precioVenta));
                txtDescMayoristaEdit1.setText(calcPctStr(pM, precioVenta));
            } else {
                txtDescAEdit1.setText("0"); txtDescBEdit1.setText("0");
                txtDescCEdit1.setText("0"); txtDescMayoristaEdit1.setText("0");
            }
        } finally { syncActiva = false; }
    }

     //  [3] Sincronizacion bidireccional GS <-> %
    private void configurarSincronizacion() {
        docListener(txtDescuentoA,         () -> gsAPct(txtDescuentoA,         txtDescAEdit1));
        docListener(txtDescuentoB,         () -> gsAPct(txtDescuentoB,         txtDescBEdit1));
        docListener(txtDescuentoC,         () -> gsAPct(txtDescuentoC,         txtDescCEdit1));
        docListener(txtDescuentoMayorista, () -> gsAPct(txtDescuentoMayorista, txtDescMayoristaEdit1));

        docListener(txtDescAEdit1,         () -> pctAGs(txtDescAEdit1,         txtDescuentoA));
        docListener(txtDescBEdit1,         () -> pctAGs(txtDescBEdit1,         txtDescuentoB));
        docListener(txtDescCEdit1,         () -> pctAGs(txtDescCEdit1,         txtDescuentoC));
        docListener(txtDescMayoristaEdit1, () -> pctAGs(txtDescMayoristaEdit1, txtDescuentoMayorista));

        // Margen mínimo % -> Gs
        docListener(txtMargenMinimoEdit1, () -> {
            if (syncActiva || costoActual <= 0) return;
            double pct = parsePct(txtMargenMinimoEdit1.getText());
            long gs = Math.round(costoActual * (1.0 + pct / 100.0));
            syncActiva = true;
            try { txtMargenMinimoGs.setText(GsFormatter.format(gs)); }
            finally { syncActiva = false; }
        });

        // Margen mínimo Gs -> %
        docListener(txtMargenMinimoGs, () -> {
            if (syncActiva || costoActual <= 0) return;
            long gs = parseLongGs(txtMargenMinimoGs.getText());
            if (gs <= 0) return;
            double pct = ((double) gs / costoActual - 1.0) * 100.0;
            if (pct < 0) pct = 0;
            syncActiva = true;
            try { txtMargenMinimoEdit1.setText(intStr(pct)); }
            finally { syncActiva = false; }
        });
    }
    
    
    /* GS -> %
     * El usuario escribio un precio en Guaranies.
     * desc% = (1 - gs / precioBase) x 100
    */
    private void gsAPct(JTextField txtGs, JTextField txtPct) {
        if (syncActiva) return;
        long precioVenta = parseLongGs(txtMargenBase.getText());
        if (precioVenta <= 0) return;

        long gs = parseLongGs(txtGs.getText());
        if (gs <= 0) return;

        double pct = (1.0 - (double) gs / precioVenta) * 100.0;
        if (pct < 0) pct = 0;
        if (pct > 100) return;

        syncActiva = true;
        try { txtPct.setText(intStr(pct)); }
        finally { syncActiva = false; }
    }
    
    
    /* % -> GS
     * El usuario escribio un porcentaje de descuento.
     * gs = precioBase x (1 - pct/100), con piso = precio_compra x (1 + margenMin/100)
    */
    private void pctAGs(JTextField txtPct, JTextField txtGs) {
        if (syncActiva) return;
        long precioVenta = parseLongGs(txtMargenBase.getText());
        double margenMin = parsePct(txtMargenMinimoEdit1.getText());
        if (precioVenta <= 0) return;

        String pctStr = txtPct.getText().trim();
        if (pctStr.isEmpty()) return;

        double pct;
        try { pct = Double.parseDouble(pctStr); }
        catch (NumberFormatException e) { return; }
        if (pct < 0 || pct > 100) return;

        double gs   = precioVenta * (1.0 - pct / 100.0);
        double piso = costoActual > 0 ? costoActual * (1.0 + margenMin / 100.0) : 0;
        gs = Math.max(gs, piso);

        syncActiva = true;
        try { txtGs.setText(GsFormatter.format(Math.round(gs))); }
        finally { syncActiva = false; }
    }
    
    /* Cuando cambia margenBase o margenMinimo, recalcula todos los GS manteniendo los % */
    private void recalcularTodosGsDesdePanel() {
        if (syncActiva || costoActual <= 0) return;
        pctAGs(txtDescAEdit1,         txtDescuentoA);
        pctAGs(txtDescBEdit1,         txtDescuentoB);
        pctAGs(txtDescCEdit1,         txtDescuentoC);
        pctAGs(txtDescMayoristaEdit1, txtDescuentoMayorista);
    }
    
    //  Configuracion de tablas
    private void configurarTablaGeneral() {
        tblPreview.setModel(new javax.swing.table.DefaultTableModel(
            new Object[]{"ID", "PRODUCTO","MODO","PRECIO VENTA","MARGEN MINIMO",
                         "PRECIO A","PRECIO B","PRECIO C","PRECIO MAYORISTA"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        });
    }

    private void configurarTablaProducto() {
        tblPreview1.setModel(new javax.swing.table.DefaultTableModel(
            new Object[]{"ID","PRODUCTO","MODO","PRECIO VENTA","MARGEN MINIMO",
                         "PRECIO A","PRECIO B","PRECIO C","PRECIO MAYORISTA"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        });
        var colId = tblPreview1.getColumnModel().getColumn(0);
        colId.setMinWidth(0); colId.setMaxWidth(0); colId.setPreferredWidth(0);
    }
    
    //  Carga de datos desde BD
    private void cargarActualesEnPanelDerecho() {
        try {
            Modelo.PrecioConfig cfg = dao.obtenerPrecioConfig(); 
            
            txtMargenMinimoActual.setText(intStr((int) cfg.getMargenMinimo()));
            txtDescAActual.setText(intStr((int) cfg.getDescuentoA()));
            txtDescBActual.setText(intStr((int) cfg.getDescuentoB()));
            txtDescCActual.setText(intStr((int) cfg.getDescuentoC()));
            txtDescMayoristaActual.setText(intStr((int) cfg.getDescuentoMayorista()));
        } catch (Exception e) { 
            error("Error cargando configuracion general", e); 
        }
    }

    private void cargarTablaGeneral() {
        try {
            var model = (javax.swing.table.DefaultTableModel) tblPreview.getModel();
            model.setRowCount(0);
            
            for (Modelo.ProductoPreview prod : dao.obtenerPreviewProductos()) {
                Object[] row = new Object[] {
                    prod.getIdProducto(),
                    prod.getProducto(),
                    prod.getModo(),
                    prod.getPrecioVenta(),
                    prod.getMargenMinimo(),
                    prod.getPrecioA(),
                    prod.getPrecioB(),
                    prod.getPrecioC(),
                    prod.getPrecioMayorista()
                };
                model.addRow(row);
            }
            
            if (tblPreview.getColumnCount() > 0) {
                tblPreview.getColumnModel().getColumn(0).setMinWidth(0);
                tblPreview.getColumnModel().getColumn(0).setMaxWidth(0);
                tblPreview.getColumnModel().getColumn(0).setPreferredWidth(0);
            }
        } catch (Exception e) { 
            error("Error cargando tabla general", e); 
        }
    }

    private void cargarTablaProducto() {
        try {
            DefaultTableModel model = (DefaultTableModel) tblPreview1.getModel();
            model.setRowCount(0);

            for (Modelo.ProductoPreview prod : dao.obtenerPreviewProductosConId()) { 
                Object[] row = new Object[] {
                    prod.getIdProducto(),
                    prod.getProducto(),
                    prod.getModo(),
                    prod.getPrecioVenta(),
                    prod.getMargenMinimo(),
                    prod.getPrecioA(),
                    prod.getPrecioB(),
                    prod.getPrecioC(),
                    prod.getPrecioMayorista()
                };
                model.addRow(row);
            }

            if (buscadorProductos != null)
                buscadorProductos.refrescar();

        } catch (Exception e) {
            error("Error cargando tabla por producto", e);
        }
    }
    
    //  Renderer GS para columnas de precio en tablas
    private void aplicarRendererGs(javax.swing.JTable tabla, int desdeCol) {
        var renderer = new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value instanceof Number
                    ? GsFormatter.format(((Number) value).longValue()) : "");
                setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
            }
        };
        var cols = tabla.getColumnModel();
        for (int i = desdeCol; i < cols.getColumnCount(); i++)
            cols.getColumn(i).setCellRenderer(renderer);
    }
    
    // Helpers / utilidades
    private void docListener(JTextField campo, Runnable accion) {
        campo.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e)  { accion.run(); }
            @Override
            public void removeUpdate(DocumentEvent e)  { accion.run(); }
            @Override
            public void changedUpdate(DocumentEvent e) { accion.run(); }
        });
    }

    private String calcPctStr(long gs, double precioBase) {
        if (precioBase <= 0 || gs <= 0) return "0";
        double pct = (1.0 - (double) gs / precioBase) * 100.0;
        return intStr(Math.max(0, pct));
    }

    private int obtenerPrecioCompra(int idProducto) {
        try {
            Modelo.Productos p = new Modelo.ProductosDAO().buscarPorId(idProducto);
            return (p != null) ? p.getPrecio_compra() : 0;
        } catch (Exception e) {
            System.err.println("Error obteniendo precio_compra id=" + idProducto + ": " + e.getMessage());
            return 0;
        }
    }
    
     private long parseLongGs(String s) {
        if (s == null || s.isBlank()) return 0;
        try { return Long.parseLong(s.replace(".", "").trim()); }
        catch (NumberFormatException e) { return 0; }
    }

    private double parsePct(String s) {
        if (s == null || s.isBlank()) return 0;
        try { return Double.parseDouble(s.trim()); }
        catch (NumberFormatException e) { return 0; }
    }

    private String intStr(double v) { return String.valueOf((int) Math.round(v)); }

    private int toInt(Object o) {
        if (o == null) return 0;
        if (o instanceof Number number) return number.intValue();
        try { return Integer.parseInt(o.toString().trim()); }
        catch (NumberFormatException e) { return 0; }
    }

    private long toLong(Object o) {
        if (o == null) return 0L;
        if (o instanceof Number number) return number.longValue();
        try { return Long.parseLong(o.toString().replace(".", "").trim()); }
        catch (NumberFormatException e) { return 0L; }
    }

    private double toDouble(Object o) {
        if (o == null) return 0;
        if (o instanceof Number number) return number.doubleValue();
        try { return Double.parseDouble(o.toString().trim()); }
        catch (NumberFormatException e) { return 0; }
    }

    private double parseDoubleSeguro(String s) {
        if (s == null || s.isBlank()) return 0;
        try { return Double.parseDouble(s.trim().replace(",", ".")); }
        catch (NumberFormatException e) { return 0; }
    }

    private Long parseLongOpcional(String s) {
        if (s == null || s.isBlank()) return null;
        try { return Long.valueOf(s.replace(".", "").trim()); }
        catch (NumberFormatException e) { return null; }
    }

    private void validarPorcentaje(double v, String campo) {
        if (v < 0 || v > 100) throw new IllegalArgumentException(campo + " debe estar entre 0 y 100.");
    }

    private boolean todosVaciosEdicion() {
        return txtMargenMinimoEdit.getText().isBlank() &&
               txtDescAEdit.getText().isBlank()      && txtDescBEdit.getText().isBlank()        &&
               txtDescCEdit.getText().isBlank()      && txtDescMayoristaEdit.getText().isBlank();
    }

    private void limpiarCamposGeneral() {
        txtMargenMinimoEdit.setText("");
        txtDescAEdit.setText("");      txtDescBEdit.setText("");
        txtDescCEdit.setText("");      txtDescMayoristaEdit.setText("");
        txtMargenMinimoEdit.requestFocus();
    }

    private void limpiarCamposProducto() {
        syncActiva = true;
        try {
            txtMargenBase.setText(""); txtMargenMinimoEdit1.setText("");
            txtMargenMinimoGs.setText("");
            txtDescAEdit1.setText("");      txtDescBEdit1.setText("");
            txtDescCEdit1.setText("");      txtDescMayoristaEdit1.setText("");
            txtDescuentoA.setText(""); txtDescuentoB.setText("");
            txtDescuentoC.setText(""); txtDescuentoMayorista.setText("");
        } finally { syncActiva = false; }
        txtDescuentoA.requestFocus();
    }

    private void error(String msg, Exception e) {
        javax.swing.JOptionPane.showMessageDialog(this, msg + ": " + e.getMessage());
        e.printStackTrace();
    }

    public void configurarBordesFoco() {
        JTextField[] campos = {
            txtMargenMinimoEdit, txtDescAEdit, txtDescBEdit,
            txtDescCEdit, txtDescMayoristaEdit, txtDescuentoA, txtDescuentoB,
            txtDescuentoC, txtDescuentoMayorista, txtMargenMinimoEdit1,
            txtDescAEdit1, txtDescBEdit1, txtDescCEdit1, txtDescMayoristaEdit1, txtBuscarProducto
        };
        Color celeste = new Color(0, 191, 255);
        for (JTextField campo : campos) {
            String titulo = (campo.getBorder() instanceof javax.swing.border.TitledBorder tb)
                ? tb.getTitle() : "";
            campo.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusGained(java.awt.event.FocusEvent e) {
                    campo.setBorder(javax.swing.BorderFactory.createTitledBorder(
                        javax.swing.BorderFactory.createLineBorder(celeste, 1), titulo));
                }
                @Override
                public void focusLost(java.awt.event.FocusEvent e) {
                    campo.setBorder(javax.swing.BorderFactory.createTitledBorder(titulo));
                }
            });
        }
    }
    
    private void aplicarListenerRecursivo(java.awt.Component comp) {
        comp.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                try {
                    setSelected(true); toFront();
                    if (getParent() instanceof javax.swing.JLayeredPane lp)
                        lp.moveToFront(FrmConfigListaPrecios.this);
                } catch (java.beans.PropertyVetoException ex) {}
            }
        });
        if (comp instanceof java.awt.Container c)
            for (java.awt.Component hijo : c.getComponents())
                aplicarListenerRecursivo(hijo);
    }
    
    @Override
    public void setMaximum(boolean maximum) throws java.beans.PropertyVetoException {
        super.setMaximum(maximum);
        javax.swing.SwingUtilities.invokeLater(() -> {
            Util.TableMaximizeUtil.ajustar(jPanel2, jScrollPane1, tblPreview);
            Util.TableMaximizeUtil.ajustar(jPanel7, jScrollPane2, tblPreview1);
        });
    }
  
    
    /* This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
    */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTabbedPane1 = new javax.swing.JTabbedPane();
        pnlGeneral = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        txtMargenMinimoActual = new javax.swing.JTextField();
        txtDescMayoristaActual = new javax.swing.JTextField();
        txtDescAActual = new javax.swing.JTextField();
        txtDescBActual = new javax.swing.JTextField();
        txtDescCActual = new javax.swing.JTextField();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPreview = new javax.swing.JTable();
        jPanel4 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        txtMargenMinimoEdit = new javax.swing.JTextField();
        txtDescMayoristaEdit = new javax.swing.JTextField();
        txtDescAEdit = new javax.swing.JTextField();
        txtDescBEdit = new javax.swing.JTextField();
        txtDescCEdit = new javax.swing.JTextField();
        jPanel5 = new javax.swing.JPanel();
        btnActualizar = new javax.swing.JButton();
        pnlProducto = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        btnActualizar1 = new javax.swing.JButton();
        txtBuscarProducto = new javax.swing.JTextField();
        btnReset = new javax.swing.JButton();
        jPanel7 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblPreview1 = new javax.swing.JTable();
        jPanel3 = new javax.swing.JPanel();
        txtDescuentoC = new javax.swing.JTextField();
        txtDescuentoA = new javax.swing.JTextField();
        txtDescuentoB = new javax.swing.JTextField();
        txtDescuentoMayorista = new javax.swing.JTextField();
        txtMargenMinimoGs = new javax.swing.JTextField();
        txtMargenBase = new javax.swing.JTextField();
        jPanel8 = new javax.swing.JPanel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        txtMargenMinimoEdit1 = new javax.swing.JTextField();
        txtDescMayoristaEdit1 = new javax.swing.JTextField();
        txtDescAEdit1 = new javax.swing.JTextField();
        txtDescBEdit1 = new javax.swing.JTextField();
        txtDescCEdit1 = new javax.swing.JTextField();

        setClosable(true);
        setMaximizable(true);
        setTitle("CONFIGURACION LISTA DE PRECIOS");

        pnlGeneral.setBackground(new java.awt.Color(0, 204, 153));
        pnlGeneral.setBorder(javax.swing.BorderFactory.createTitledBorder(""));
        pnlGeneral.setPreferredSize(new java.awt.Dimension(870, 245));
        pnlGeneral.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel3.setText("Margen Minimo:");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 20, -1, -1));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel4.setText("Descuento A:");
        jPanel1.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 20, -1, -1));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel5.setText("Descuento B:");
        jPanel1.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 70, -1, -1));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setText("Descuento Mayorista:");
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 70, -1, -1));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel6.setText("Descuento C:");
        jPanel1.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 120, -1, -1));

        txtMargenMinimoActual.setEditable(false);
        txtMargenMinimoActual.setBorder(javax.swing.BorderFactory.createTitledBorder("%"));
        jPanel1.add(txtMargenMinimoActual, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 10, 40, 40));

        txtDescMayoristaActual.setEditable(false);
        txtDescMayoristaActual.setBorder(javax.swing.BorderFactory.createTitledBorder("%"));
        jPanel1.add(txtDescMayoristaActual, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 60, 40, 40));

        txtDescAActual.setEditable(false);
        txtDescAActual.setBorder(javax.swing.BorderFactory.createTitledBorder("%"));
        txtDescAActual.addActionListener(this::txtDescAActualActionPerformed);
        jPanel1.add(txtDescAActual, new org.netbeans.lib.awtextra.AbsoluteConstraints(460, 10, 40, 40));

        txtDescBActual.setEditable(false);
        txtDescBActual.setBorder(javax.swing.BorderFactory.createTitledBorder("%"));
        jPanel1.add(txtDescBActual, new org.netbeans.lib.awtextra.AbsoluteConstraints(460, 60, 40, 40));

        txtDescCActual.setEditable(false);
        txtDescCActual.setBorder(javax.swing.BorderFactory.createTitledBorder("%"));
        jPanel1.add(txtDescCActual, new org.netbeans.lib.awtextra.AbsoluteConstraints(460, 110, 40, 40));

        pnlGeneral.add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 10, 525, 160));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblPreview.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "PRODUCTO", "MODO", "MARGEN BASE", "MARGEN MINIMO", "PRECIO A", "PRECIO B", "PRECIO C", "PRECIO MAYORISTA"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblPreview);
        if (tblPreview.getColumnModel().getColumnCount() > 0) {
            tblPreview.getColumnModel().getColumn(3).setResizable(false);
            tblPreview.getColumnModel().getColumn(3).setPreferredWidth(50);
        }

        jPanel2.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1070, 370));

        pnlGeneral.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 180, 1070, 370));

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel8.setText("Margen Minimo:");
        jPanel4.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 20, -1, -1));

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel9.setText("Descuento A:");
        jPanel4.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 20, -1, -1));

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel10.setText("Descuento B:");
        jPanel4.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 70, -1, -1));

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel11.setText("Descuento Mayorista:");
        jPanel4.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 70, -1, -1));

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel12.setText("Descuento C:");
        jPanel4.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 120, -1, -1));

        txtMargenMinimoEdit.setBorder(javax.swing.BorderFactory.createTitledBorder("%"));
        txtMargenMinimoEdit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtMargenMinimoEditKeyPressed(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtMargenMinimoEditKeyTyped(evt);
            }
        });
        jPanel4.add(txtMargenMinimoEdit, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 10, 40, 40));

        txtDescMayoristaEdit.setBorder(javax.swing.BorderFactory.createTitledBorder("%"));
        txtDescMayoristaEdit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtDescMayoristaEditKeyPressed(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtDescMayoristaEditKeyTyped(evt);
            }
        });
        jPanel4.add(txtDescMayoristaEdit, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 60, 40, 40));

        txtDescAEdit.setBorder(javax.swing.BorderFactory.createTitledBorder("%"));
        txtDescAEdit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtDescAEditKeyPressed(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtDescAEditKeyTyped(evt);
            }
        });
        jPanel4.add(txtDescAEdit, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 10, 40, 40));

        txtDescBEdit.setBorder(javax.swing.BorderFactory.createTitledBorder("%"));
        txtDescBEdit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtDescBEditKeyPressed(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtDescBEditKeyTyped(evt);
            }
        });
        jPanel4.add(txtDescBEdit, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 60, 40, 40));

        txtDescCEdit.setBorder(javax.swing.BorderFactory.createTitledBorder("%"));
        txtDescCEdit.addActionListener(this::txtDescCEditActionPerformed);
        txtDescCEdit.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtDescCEditKeyPressed(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtDescCEditKeyTyped(evt);
            }
        });
        jPanel4.add(txtDescCEdit, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 110, 40, 40));

        pnlGeneral.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 525, 160));

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel5.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnActualizar.setText("ACTUALIZAR");
        btnActualizar.addActionListener(this::btnActualizarActionPerformed);
        jPanel5.add(btnActualizar, new org.netbeans.lib.awtextra.AbsoluteConstraints(940, 10, 118, 39));

        pnlGeneral.add(jPanel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 560, 1070, 60));

        jTabbedPane1.addTab("General", pnlGeneral);

        pnlProducto.setBackground(new java.awt.Color(0, 204, 153));
        pnlProducto.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel6.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnActualizar1.setText("ACTUALIZAR");
        btnActualizar1.addActionListener(this::btnActualizar1ActionPerformed);
        jPanel6.add(btnActualizar1, new org.netbeans.lib.awtextra.AbsoluteConstraints(940, 10, 118, 39));

        txtBuscarProducto.setBorder(javax.swing.BorderFactory.createTitledBorder("BUSCAR PRODUCTO:"));
        txtBuscarProducto.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBuscarProductoKeyReleased(evt);
            }
        });
        jPanel6.add(txtBuscarProducto, new org.netbeans.lib.awtextra.AbsoluteConstraints(7, 7, 220, -1));

        btnReset.setText("RESET");
        btnReset.addActionListener(this::btnResetActionPerformed);
        jPanel6.add(btnReset, new org.netbeans.lib.awtextra.AbsoluteConstraints(840, 10, 90, 40));

        pnlProducto.add(jPanel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 560, 1070, 60));

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));
        jPanel7.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel7.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblPreview1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "PRODUCTO", "MODO", "MARGEN BASE", "MARGEN MINIMO", "PRECIO A", "PRECIO B", "PRECIO C", "PRECIO MAYORISTA"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tblPreview1);

        jPanel7.add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1070, 370));

        pnlProducto.add(jPanel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 180, 1070, 370));

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtDescuentoC.setBorder(javax.swing.BorderFactory.createTitledBorder("DESCUENTO C:"));
        txtDescuentoC.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtDescuentoCKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtDescuentoCKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtDescuentoCKeyTyped(evt);
            }
        });
        jPanel3.add(txtDescuentoC, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 110, 230, -1));

        txtDescuentoA.setBorder(javax.swing.BorderFactory.createTitledBorder("DESCUENTO A:"));
        txtDescuentoA.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtDescuentoAKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtDescuentoAKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtDescuentoAKeyTyped(evt);
            }
        });
        jPanel3.add(txtDescuentoA, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 10, 230, -1));

        txtDescuentoB.setBorder(javax.swing.BorderFactory.createTitledBorder("DESCUENTO B:"));
        txtDescuentoB.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtDescuentoBKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtDescuentoBKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtDescuentoBKeyTyped(evt);
            }
        });
        jPanel3.add(txtDescuentoB, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 60, 230, -1));

        txtDescuentoMayorista.setBorder(javax.swing.BorderFactory.createTitledBorder("DESCUENTO MAYORISTA:"));
        txtDescuentoMayorista.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtDescuentoMayoristaKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtDescuentoMayoristaKeyReleased(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtDescuentoMayoristaKeyTyped(evt);
            }
        });
        jPanel3.add(txtDescuentoMayorista, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 10, 220, -1));

        txtMargenMinimoGs.setEditable(false);
        txtMargenMinimoGs.setBorder(javax.swing.BorderFactory.createTitledBorder("MARGEN MINIMO:"));
        jPanel3.add(txtMargenMinimoGs, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 60, 220, -1));

        txtMargenBase.setEditable(false);
        txtMargenBase.setBorder(javax.swing.BorderFactory.createTitledBorder("MARGEN BASE:"));
        jPanel3.add(txtMargenBase, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 110, 220, -1));

        pnlProducto.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 525, 160));

        jPanel8.setBackground(new java.awt.Color(255, 255, 255));
        jPanel8.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jPanel8.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel14.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel14.setText("Margen Minimo:");
        jPanel8.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 20, -1, -1));

        jLabel15.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel15.setText("Descuento A:");
        jPanel8.add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 20, -1, -1));

        jLabel16.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel16.setText("Descuento B:");
        jPanel8.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 70, -1, -1));

        jLabel17.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel17.setText("Descuento Mayorista:");
        jPanel8.add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 70, -1, -1));

        jLabel18.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel18.setText("Descuento C:");
        jPanel8.add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 120, -1, -1));

        txtMargenMinimoEdit1.setEditable(false);
        txtMargenMinimoEdit1.setBorder(javax.swing.BorderFactory.createTitledBorder("%"));
        txtMargenMinimoEdit1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtMargenMinimoEdit1KeyPressed(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtMargenMinimoEdit1KeyTyped(evt);
            }
        });
        jPanel8.add(txtMargenMinimoEdit1, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 10, 40, 40));

        txtDescMayoristaEdit1.setBorder(javax.swing.BorderFactory.createTitledBorder("%"));
        txtDescMayoristaEdit1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtDescMayoristaEdit1KeyPressed(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtDescMayoristaEdit1KeyTyped(evt);
            }
        });
        jPanel8.add(txtDescMayoristaEdit1, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 60, 40, 40));

        txtDescAEdit1.setBorder(javax.swing.BorderFactory.createTitledBorder("%"));
        txtDescAEdit1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtDescAEdit1KeyPressed(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtDescAEdit1KeyTyped(evt);
            }
        });
        jPanel8.add(txtDescAEdit1, new org.netbeans.lib.awtextra.AbsoluteConstraints(460, 10, 40, 40));

        txtDescBEdit1.setBorder(javax.swing.BorderFactory.createTitledBorder("%"));
        txtDescBEdit1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtDescBEdit1KeyPressed(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtDescBEdit1KeyTyped(evt);
            }
        });
        jPanel8.add(txtDescBEdit1, new org.netbeans.lib.awtextra.AbsoluteConstraints(460, 60, 40, 40));

        txtDescCEdit1.setBorder(javax.swing.BorderFactory.createTitledBorder("%"));
        txtDescCEdit1.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtDescCEdit1KeyPressed(evt);
            }
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtDescCEdit1KeyTyped(evt);
            }
        });
        jPanel8.add(txtDescCEdit1, new org.netbeans.lib.awtextra.AbsoluteConstraints(460, 110, 40, 40));

        pnlProducto.add(jPanel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(550, 10, 525, 160));

        jTabbedPane1.addTab("Por Producto", pnlProducto);

        getContentPane().add(jTabbedPane1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
        try {
            if (todosVaciosEdicion()) return;

            double margenMin = parseDoubleSeguro(txtMargenMinimoEdit.getText());
            double descA = parseDoubleSeguro(txtDescAEdit.getText());
            double descB = parseDoubleSeguro(txtDescBEdit.getText());
            double descC = parseDoubleSeguro(txtDescCEdit.getText());
            double descM = parseDoubleSeguro(txtDescMayoristaEdit.getText());

            validarPorcentaje(margenMin, "Margen Minimo");
            validarPorcentaje(descA, "Descuento A");
            validarPorcentaje(descB, "Descuento B");
            validarPorcentaje(descC, "Descuento C");
            validarPorcentaje(descM, "Descuento Mayorista");

            // Guarda configuración general
            PrecioConfig cfg = new PrecioConfig();
            cfg.setMargenMinimo(margenMin);
            cfg.setDescuentoA(descA);
            cfg.setDescuentoB(descB);
            cfg.setDescuentoC(descC);
            cfg.setDescuentoMayorista(descM);

            // 2. Pasar el objeto contenedor al DAO
            dao.guardarPrecioConfig(cfg); 
        
            cargarActualesEnPanelDerecho();
            cargarTablaGeneral();
            cargarTablaProducto();

            javax.swing.JOptionPane.showMessageDialog(this, "Configuracion general actualizada.");
            limpiarCamposGeneral();

        } catch (Exception e) { 
            error("No se pudo actualizar la configuracion general", e); 
        }
    }//GEN-LAST:event_btnActualizarActionPerformed

    private void btnActualizar1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizar1ActionPerformed
        try {
            int viewRow = tblPreview1.getSelectedRow();
            if (viewRow < 0) {
                javax.swing.JOptionPane.showMessageDialog(this, "Seleccione un producto.");
                return;
            }

            int modelRow = tblPreview1.convertRowIndexToModel(viewRow);
            int idProducto = toInt(tblPreview1.getModel().getValueAt(modelRow, 0));

            // Tomar los precios en Gs de los campos
            Long precioA = parseLongOpcional(txtDescuentoA.getText());
            Long precioB = parseLongOpcional(txtDescuentoB.getText());
            Long precioC = parseLongOpcional(txtDescuentoC.getText());
            Long precioMayorista = parseLongOpcional(txtDescuentoMayorista.getText());

            if (precioA == null && precioB == null && precioC == null && precioMayorista == null) {
                javax.swing.JOptionPane.showMessageDialog(this, "Ingrese al menos un precio.");
                return;
            }
            
            dao.guardarPreciosEspecialesProducto(idProducto, precioA, precioB, precioC, precioMayorista);

            cargarTablaProducto();
            cargarTablaGeneral();
            if (viewRow < tblPreview1.getRowCount())
                tblPreview1.setRowSelectionInterval(viewRow, viewRow);

            javax.swing.JOptionPane.showMessageDialog(this, "Precios guardados en productos.");
        } catch (Exception e) { 
            error("Error guardando precios", e); 
        }
    }//GEN-LAST:event_btnActualizar1ActionPerformed

    private void txtMargenMinimoEditKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtMargenMinimoEditKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtDescMayoristaEdit.requestFocus();
        }
    }//GEN-LAST:event_txtMargenMinimoEditKeyPressed

    private void txtDescMayoristaEditKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescMayoristaEditKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtDescAEdit.requestFocus();
        }
    }//GEN-LAST:event_txtDescMayoristaEditKeyPressed

    private void txtDescAEditKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescAEditKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtDescBEdit.requestFocus();
        }
    }//GEN-LAST:event_txtDescAEditKeyPressed

    private void txtDescBEditKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescBEditKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtDescCEdit.requestFocus();
        }
    }//GEN-LAST:event_txtDescBEditKeyPressed

    private void txtDescCEditKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescCEditKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtMargenMinimoEdit.requestFocus();
        }
    }//GEN-LAST:event_txtDescCEditKeyPressed

    private void txtDescuentoAKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescuentoAKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtDescuentoB.requestFocus();
        }
    }//GEN-LAST:event_txtDescuentoAKeyPressed

    private void txtDescuentoBKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescuentoBKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtDescuentoC.requestFocus();
        }
    }//GEN-LAST:event_txtDescuentoBKeyPressed

    private void txtDescuentoCKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescuentoCKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtDescuentoMayorista.requestFocus();
        }
    }//GEN-LAST:event_txtDescuentoCKeyPressed

    private void txtDescuentoMayoristaKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescuentoMayoristaKeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtDescuentoA.requestFocus();
        }
    }//GEN-LAST:event_txtDescuentoMayoristaKeyPressed

    private void txtDescMayoristaEdit1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescMayoristaEdit1KeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtDescAEdit1.requestFocus();
        }
    }//GEN-LAST:event_txtDescMayoristaEdit1KeyPressed

    private void txtDescAEdit1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescAEdit1KeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtDescBEdit1.requestFocus();
        }
    }//GEN-LAST:event_txtDescAEdit1KeyPressed

    private void txtDescBEdit1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescBEdit1KeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtDescCEdit1.requestFocus();
        }
    }//GEN-LAST:event_txtDescBEdit1KeyPressed

    private void txtDescCEdit1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescCEdit1KeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtMargenMinimoEdit1.requestFocus();
        }
    }//GEN-LAST:event_txtDescCEdit1KeyPressed

    private void txtMargenMinimoEdit1KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtMargenMinimoEdit1KeyPressed
        if(evt.getKeyCode() == KeyEvent.VK_ENTER) {
            txtDescMayoristaEdit1.requestFocus();
        }
    }//GEN-LAST:event_txtMargenMinimoEdit1KeyPressed

    private void txtDescuentoAKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescuentoAKeyTyped
        char car = evt.getKeyChar();
        if (!GsFormatter.esDigito(car)) evt.consume();
    }//GEN-LAST:event_txtDescuentoAKeyTyped

    private void txtDescuentoBKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescuentoBKeyTyped
        char car = evt.getKeyChar();
        if (!GsFormatter.esDigito(car)) evt.consume();
    }//GEN-LAST:event_txtDescuentoBKeyTyped

    private void txtDescuentoCKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescuentoCKeyTyped
        char car = evt.getKeyChar();
        if (!GsFormatter.esDigito(car)) evt.consume();
    }//GEN-LAST:event_txtDescuentoCKeyTyped

    private void txtDescuentoMayoristaKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescuentoMayoristaKeyTyped
        char car = evt.getKeyChar();
        if (!GsFormatter.esDigito(car)) evt.consume();
    }//GEN-LAST:event_txtDescuentoMayoristaKeyTyped

    private void txtDescuentoAKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescuentoAKeyReleased
        txtDescuentoA.setText(GsFormatter.formatTextoNumerico(txtDescuentoA.getText()));
    }//GEN-LAST:event_txtDescuentoAKeyReleased

    private void txtDescuentoBKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescuentoBKeyReleased
        txtDescuentoB.setText(GsFormatter.formatTextoNumerico(txtDescuentoB.getText()));
    }//GEN-LAST:event_txtDescuentoBKeyReleased

    private void txtDescuentoCKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescuentoCKeyReleased
        txtDescuentoC.setText(GsFormatter.formatTextoNumerico(txtDescuentoC.getText()));
    }//GEN-LAST:event_txtDescuentoCKeyReleased

    private void txtDescuentoMayoristaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescuentoMayoristaKeyReleased
        txtDescuentoMayorista.setText(GsFormatter.formatTextoNumerico(txtDescuentoMayorista.getText()));
    }//GEN-LAST:event_txtDescuentoMayoristaKeyReleased

    private void txtMargenMinimoEditKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtMargenMinimoEditKeyTyped
        char car = evt.getKeyChar();
        if (!GsFormatter.esDigito(car)) evt.consume();
    }//GEN-LAST:event_txtMargenMinimoEditKeyTyped

    private void txtDescMayoristaEditKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescMayoristaEditKeyTyped
        char car = evt.getKeyChar();
        if (!GsFormatter.esDigito(car)) evt.consume();
    }//GEN-LAST:event_txtDescMayoristaEditKeyTyped

    private void txtDescAEditKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescAEditKeyTyped
        char car = evt.getKeyChar();
        if (!GsFormatter.esDigito(car)) evt.consume();
    }//GEN-LAST:event_txtDescAEditKeyTyped

    private void txtDescBEditKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescBEditKeyTyped
        char car = evt.getKeyChar();
        if (!GsFormatter.esDigito(car)) evt.consume();
    }//GEN-LAST:event_txtDescBEditKeyTyped

    private void txtDescCEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDescCEditActionPerformed
       
    }//GEN-LAST:event_txtDescCEditActionPerformed

    private void txtDescCEditKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescCEditKeyTyped
        char car = evt.getKeyChar();
        if (!GsFormatter.esDigito(car)) evt.consume();
    }//GEN-LAST:event_txtDescCEditKeyTyped

    private void txtMargenMinimoEdit1KeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtMargenMinimoEdit1KeyTyped
        char car = evt.getKeyChar();
        if (!GsFormatter.esDigito(car)) evt.consume();
    }//GEN-LAST:event_txtMargenMinimoEdit1KeyTyped

    private void txtDescMayoristaEdit1KeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescMayoristaEdit1KeyTyped
        char car = evt.getKeyChar();
        if (!GsFormatter.esDigito(car)) evt.consume();
    }//GEN-LAST:event_txtDescMayoristaEdit1KeyTyped

    private void txtDescAEdit1KeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescAEdit1KeyTyped
        char car = evt.getKeyChar();
        if (!GsFormatter.esDigito(car)) evt.consume();
    }//GEN-LAST:event_txtDescAEdit1KeyTyped

    private void txtDescBEdit1KeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescBEdit1KeyTyped
        char car = evt.getKeyChar();
        if (!GsFormatter.esDigito(car)) evt.consume();
    }//GEN-LAST:event_txtDescBEdit1KeyTyped

    private void txtDescCEdit1KeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtDescCEdit1KeyTyped
        char car = evt.getKeyChar();
        if (!GsFormatter.esDigito(car)) evt.consume();
    }//GEN-LAST:event_txtDescCEdit1KeyTyped

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
        ejecutarReset();
    }//GEN-LAST:event_btnResetActionPerformed

    private void txtBuscarProductoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBuscarProductoKeyReleased
        txtBuscarProducto.setText(txtBuscarProducto.getText().toUpperCase());
    }//GEN-LAST:event_txtBuscarProductoKeyReleased

    private void txtDescAActualActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDescAActualActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDescAActualActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnActualizar1;
    private javax.swing.JButton btnReset;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JPanel pnlGeneral;
    private javax.swing.JPanel pnlProducto;
    private javax.swing.JTable tblPreview;
    private javax.swing.JTable tblPreview1;
    private javax.swing.JTextField txtBuscarProducto;
    private javax.swing.JTextField txtDescAActual;
    private javax.swing.JTextField txtDescAEdit;
    private javax.swing.JTextField txtDescAEdit1;
    private javax.swing.JTextField txtDescBActual;
    private javax.swing.JTextField txtDescBEdit;
    private javax.swing.JTextField txtDescBEdit1;
    private javax.swing.JTextField txtDescCActual;
    private javax.swing.JTextField txtDescCEdit;
    private javax.swing.JTextField txtDescCEdit1;
    private javax.swing.JTextField txtDescMayoristaActual;
    private javax.swing.JTextField txtDescMayoristaEdit;
    private javax.swing.JTextField txtDescMayoristaEdit1;
    private javax.swing.JTextField txtDescuentoA;
    private javax.swing.JTextField txtDescuentoB;
    private javax.swing.JTextField txtDescuentoC;
    private javax.swing.JTextField txtDescuentoMayorista;
    private javax.swing.JTextField txtMargenBase;
    private javax.swing.JTextField txtMargenMinimoActual;
    private javax.swing.JTextField txtMargenMinimoEdit;
    private javax.swing.JTextField txtMargenMinimoEdit1;
    private javax.swing.JTextField txtMargenMinimoGs;
    // End of variables declaration//GEN-END:variables
}