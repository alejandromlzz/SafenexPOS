package Vista;

import Modelo.VentasDAO;
import Util.GsFormatter;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import java.text.MessageFormat;

public class DialogTicket extends JDialog {

    private final int idVenta;
    private final Object[] cabecera;
    private final List<VentasDAO.DetalleRow> detalle;
    private JTextArea txtTicket;

    public DialogTicket(Frame parent, int idVenta, Object[] cabecera, List<VentasDAO.DetalleRow> detalle) {
        super(parent, "Ticket Venta #" + idVenta, true);
        this.idVenta  = idVenta;
        this.cabecera = cabecera;
        this.detalle  = detalle;
        initComponents();
        generarTicket();
    }

    private void initComponents() {
        setSize(400, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setResizable(false);

        txtTicket = new JTextArea();
        txtTicket.setEditable(false);
        txtTicket.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtTicket.setBackground(Color.WHITE);
        txtTicket.setMargin(new Insets(10, 15, 10, 15));

        JScrollPane scroll = new JScrollPane(txtTicket);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        add(scroll, BorderLayout.CENTER);

        // Botones
        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        pnlBotones.setBackground(new Color(240, 240, 240));

        JButton btnImprimir = new JButton("🖨  IMPRIMIR");
        btnImprimir.setBackground(new Color(51, 153, 255));
        btnImprimir.setForeground(Color.WHITE);
        btnImprimir.setFocusPainted(false);
        btnImprimir.addActionListener(e -> imprimir());

        JButton btnPdf = new JButton("📄  EXPORTAR PDF");
        btnPdf.setBackground(new Color(255, 153, 0));
        btnPdf.setForeground(Color.WHITE);
        btnPdf.setFocusPainted(false);
        btnPdf.addActionListener(e -> exportarPdf());

        JButton btnCerrar = new JButton("✖  CERRAR");
        btnCerrar.setBackground(new Color(255, 80, 80));
        btnCerrar.setForeground(Color.WHITE);
        btnCerrar.setFocusPainted(false);
        btnCerrar.addActionListener(e -> dispose());

        pnlBotones.add(btnImprimir);
        pnlBotones.add(btnPdf);
        pnlBotones.add(btnCerrar);
        add(pnlBotones, BorderLayout.SOUTH);
    }

    private String buildTicket() {
        StringBuilder sb = new StringBuilder();
        String L1 = "========================================\n";
        String L2 = "----------------------------------------\n";

        sb.append(L1);
        sb.append("        ** SISTEMA VENTAS **          \n");
        sb.append(L1);
        sb.append(String.format("Ticket N°  : %s%n", cabecera[0]));
        String fechaStr;
        try {
            java.time.LocalDateTime ldt = (java.time.LocalDateTime) cabecera[1];
            fechaStr = ldt.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        } catch (Exception e) {
            fechaStr = cabecera[1].toString();
        }
        sb.append(String.format("Fecha      : %s%n", fechaStr));
        sb.append(String.format("Cliente    : %s%n", cabecera[2]));
        sb.append(String.format("Tipo Pago  : %s%n", cabecera[3]));
        sb.append(String.format("Vendedor   : %s%n", cabecera[5]));
        sb.append(String.format("Usuario    : %s%n", cabecera[6]));
        sb.append(String.format("Estado     : %s%n", cabecera[7]));
        sb.append(L2);
        // header de tabla
        sb.append(String.format("%-4s %-18s %4s %9s%n", "COD", "ARTICULO", "CANT", "SUBTOTAL"));
        sb.append(L2);
        for (VentasDAO.DetalleRow d : detalle) {
            String codigo = String.valueOf(d.idProducto);
            String nombre = d.producto;
            if (nombre.length() > 18) {
                sb.append(String.format("%-4s %-18s%n", codigo, nombre.substring(0, 18)));
                nombre = "     " + nombre.substring(18);
                codigo = "";
            }
            sb.append(String.format("%-4s %-18s %4d %9s%n",
                codigo, nombre, d.cantidad,
                GsFormatter.format((long) d.subtotal)));
            sb.append(String.format("     P.Unit: %s Gs%n",
                GsFormatter.format((long) d.precioUnitario)));
            sb.append(L2);
        }

        sb.append(L1);

        double descuento = cabecera.length > 8 ? (double) cabecera[8] : 0;
        if (descuento > 0) {
            sb.append(String.format("DESCUENTO : %s Gs%n",
                GsFormatter.format((long) descuento)));
        }

        double totalGs = (double) cabecera[4];
        sb.append(String.format("TOTAL GS  : %s Gs%n", GsFormatter.format((long) totalGs)));

        if (cabecera.length > 10) {
            double cotUsd = (double) cabecera[9];
            double cotRs  = (double) cabecera[10];
            if (cotUsd > 0)
                sb.append(String.format("TOTAL USD : $ %.2f%n", totalGs / cotUsd));
            if (cotRs > 0)
                sb.append(String.format("TOTAL RS  : R$ %.2f%n", totalGs / cotRs));
        }

        sb.append(String.format("FORMA PAGO: %s%n", cabecera[3]));
        sb.append(L1);
        sb.append("      ¡Gracias por su compra!       \n");
        sb.append(L2);
        return sb.toString();
    }

    private void generarTicket() {
        txtTicket.setText(buildTicket());
        txtTicket.setCaretPosition(0);
    }

    private void imprimir() {
        try {
            txtTicket.print(
                new MessageFormat("Ticket #" + idVenta),
                new MessageFormat("Página {0}"),
                true, null, null, true
            );
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al imprimir: " + e.getMessage());
        }
    }

    private void exportarPdf() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("Ticket_" + idVenta + ".pdf"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String ruta = chooser.getSelectedFile().getAbsolutePath();
            if (!ruta.endsWith(".pdf")) ruta += ".pdf";

            try {
                Util.ExportadorPDF.exportarTexto(txtTicket.getText(), ruta, "Ticket Venta #" + idVenta);
                JOptionPane.showMessageDialog(this, "PDF generado: " + ruta);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }
}