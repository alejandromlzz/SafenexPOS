package Vista;

import Modelo.Productos;
import Modelo.ProductosDAO;
import Util.GsFormatter;
import java.awt.*;
import java.awt.event.KeyEvent;
import javax.swing.*;
import java.util.List;

public class DialogNuevoProductoRapido extends JDialog {

    private Productos productoRegistrado = null;
    private final ProductosDAO dao = new ProductosDAO();
    private final String codigoInicial;

    // Campos
    private JTextField txtCodBarra;
    private JTextField txtNombre;
    private JTextField txtPrecioCompra;
    private JTextField txtPrecioVenta;
    private JTextField txtCategoria;
    private JTextField txtMarca;
    private JTextField txtStock;
    private JButton btnGuardar;
    private JButton btnCancelar;

    public DialogNuevoProductoRapido(Frame parent, String codigoInicial) {
        super(parent, "Registrar Nuevo Producto", true);
        this.codigoInicial = codigoInicial;
        inicializarComponentes();
        txtCodBarra.setText(codigoInicial);
        txtNombre.requestFocus();
    }

    private void inicializarComponentes() {
        setSize(480, 320);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        JPanel pnlCampos = new JPanel(new GridLayout(7, 2, 8, 6));
        pnlCampos.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        pnlCampos.setBackground(Color.WHITE);

        txtCodBarra    = crearCampo();
        txtNombre      = crearCampo();
        txtPrecioCompra = crearCampo();
        txtPrecioVenta = crearCampo();
        txtCategoria   = crearCampo();
        txtMarca       = crearCampo();
        txtStock       = crearCampo();
        txtStock.setText("0");

        // Solo números en precios y stock
        agregarFiltroNumero(txtPrecioCompra);
        agregarFiltroNumero(txtPrecioVenta);
        agregarFiltroNumero(txtStock);

        // Formato miles
        txtPrecioCompra.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                txtPrecioCompra.setText(GsFormatter.formatTextoNumerico(txtPrecioCompra.getText()));
            }
        });
        txtPrecioVenta.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                txtPrecioVenta.setText(GsFormatter.formatTextoNumerico(txtPrecioVenta.getText()));
            }
        });

        // Mayúsculas
        agregarMayusculas(txtNombre);
        agregarMayusculas(txtCategoria);
        agregarMayusculas(txtMarca);

        // Tab con Enter
        agregarEnterATab(txtCodBarra, txtNombre);
        agregarEnterATab(txtNombre, txtPrecioCompra);
        agregarEnterATab(txtPrecioCompra, txtPrecioVenta);
        agregarEnterATab(txtPrecioVenta, txtCategoria);
        agregarEnterATab(txtCategoria, txtMarca);
        agregarEnterATab(txtMarca, txtStock);

        pnlCampos.add(new JLabel("Código de Barra:")); pnlCampos.add(txtCodBarra);
        pnlCampos.add(new JLabel("Nombre:"));          pnlCampos.add(txtNombre);
        pnlCampos.add(new JLabel("Precio Compra:"));   pnlCampos.add(txtPrecioCompra);
        pnlCampos.add(new JLabel("Precio Venta:"));    pnlCampos.add(txtPrecioVenta);
        pnlCampos.add(new JLabel("Categoría:"));       pnlCampos.add(txtCategoria);
        pnlCampos.add(new JLabel("Marca:"));           pnlCampos.add(txtMarca);
        pnlCampos.add(new JLabel("Stock inicial:"));   pnlCampos.add(txtStock);

        // Botones
        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        pnlBotones.setBackground(new Color(240, 240, 240));

        btnGuardar = new JButton("GUARDAR Y AGREGAR");
        btnGuardar.setBackground(new Color(0, 120, 215));
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFocusPainted(false);
        btnGuardar.addActionListener(e -> guardar());

        btnCancelar = new JButton("CANCELAR");
        btnCancelar.setBackground(new Color(220, 50, 50));
        btnCancelar.setForeground(Color.WHITE);
        btnCancelar.setFocusPainted(false);
        btnCancelar.addActionListener(e -> dispose());

        pnlBotones.add(btnGuardar);
        pnlBotones.add(btnCancelar);

        add(pnlCampos, BorderLayout.CENTER);
        add(pnlBotones, BorderLayout.SOUTH);
    }

    private void guardar() {
        if (txtNombre.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre es obligatorio.", "Validación", JOptionPane.WARNING_MESSAGE);
            txtNombre.requestFocus();
            return;
        }
        if (txtPrecioVenta.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El precio de venta es obligatorio.", "Validación", JOptionPane.WARNING_MESSAGE);
            txtPrecioVenta.requestFocus();
            return;
        }

        try {
            Productos p = new Productos();
            p.setCodigo_barra(txtCodBarra.getText().trim());
            p.setNombre(txtNombre.getText().trim().toUpperCase());
            p.setPrecio_compra(txtPrecioCompra.getText().trim().isEmpty() ? 0
                : Integer.parseInt(txtPrecioCompra.getText().replace(".", "").trim()));
            p.setPrecio_venta(Integer.parseInt(txtPrecioVenta.getText().replace(".", "").trim()));
            p.setCategoria(txtCategoria.getText().trim().toUpperCase());
            p.setMarca(txtMarca.getText().trim().toUpperCase());
            p.setStock(txtStock.getText().trim().isEmpty() ? 0
                : Integer.parseInt(txtStock.getText().replace(".", "").trim()));

            if (dao.registrarProducto(p)) {
                // Obtener el producto recién registrado con su ID
                productoRegistrado = dao.buscarPorCodigoBarra(p.getCodigo_barra());
                if (productoRegistrado == null) {
                    // Si no tiene código de barra, buscar por nombre
                    List<Productos> encontrados = dao.buscarProductosPorNombre(p.getNombre());
                    if (!encontrados.isEmpty()) productoRegistrado = encontrados.get(0);
                }
                JOptionPane.showMessageDialog(this, "Producto registrado correctamente.");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Error al registrar el producto.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Verificá que los precios sean números válidos.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public Productos getProductoRegistrado() {
        return productoRegistrado;
    }

    // ======= Helpers =======
    private JTextField crearCampo() {
        JTextField txt = new JTextField();
        txt.setFont(new Font("Inter", Font.PLAIN, 13));
        return txt;
    }

    private void agregarFiltroNumero(JTextField txt) {
        txt.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                if (!GsFormatter.esDigito(e.getKeyChar())) e.consume();
            }
        });
    }

    private void agregarMayusculas(JTextField txt) {
        txt.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                txt.setText(txt.getText().toUpperCase());
            }
        });
    }

    private void agregarEnterATab(JTextField desde, JTextField hasta) {
        desde.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) hasta.requestFocus();
            }
        });
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent evt) {
                closeDialog(evt);
            }
        });

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void closeDialog(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_closeDialog
        setVisible(false);
        dispose();
    }//GEN-LAST:event_closeDialog

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}