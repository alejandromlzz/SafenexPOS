package Util;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import java.io.FileOutputStream;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class ExportadorPDF {
    
    public static void exportar(JTable tabla, String rutaArchivo, String tituloDocumento) throws Exception {
        Document documento = new Document();
        PdfWriter.getInstance(documento, new FileOutputStream(rutaArchivo));
        documento.open();
        
        // Título
        Font fuenteTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLACK);
        Paragraph titulo = new Paragraph(tituloDocumento, fuenteTitulo);
        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingAfter(20);
        documento.add(titulo);
        
        // Fecha
        Font fuenteFecha = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.GRAY);
        Paragraph fecha = new Paragraph("Generado: " + new java.util.Date().toString(), fuenteFecha);
        fecha.setAlignment(Element.ALIGN_RIGHT);
        fecha.setSpacingAfter(20);
        documento.add(fecha);
        
        // Crear tabla
        DefaultTableModel modelo = (DefaultTableModel) tabla.getModel();
        PdfPTable pdfTabla = new PdfPTable(modelo.getColumnCount());
        pdfTabla.setWidthPercentage(100);
        
        // Encabezados
        Font fuenteEncabezado = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.WHITE);
        for (int i = 0; i < modelo.getColumnCount(); i++) {
            PdfPCell celda = new PdfPCell(new Phrase(modelo.getColumnName(i), fuenteEncabezado));
            celda.setBackgroundColor(BaseColor.DARK_GRAY);
            celda.setHorizontalAlignment(Element.ALIGN_CENTER);
            celda.setPadding(5);
            pdfTabla.addCell(celda);
        }
        
        // Datos
        Font fuenteDatos = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.BLACK);
        for (int i = 0; i < modelo.getRowCount(); i++) {
            for (int j = 0; j < modelo.getColumnCount(); j++) {
                Object valor = modelo.getValueAt(i, j);
                PdfPCell celda = new PdfPCell(new Phrase(valor != null ? valor.toString() : "", fuenteDatos));
                celda.setPadding(5);
                pdfTabla.addCell(celda);
            }
        }
        
        documento.add(pdfTabla);
        documento.close();
    }
    
    public static void exportarTexto(String texto, String rutaArchivo, String titulo) throws Exception {
        // Tamaño ticket térmico ~80mm de ancho
        Rectangle tamanoTicket = new Rectangle(226, 600);
        Document documento = new Document(tamanoTicket, 10, 10, 10, 10);
        PdfWriter.getInstance(documento, new FileOutputStream(rutaArchivo));
        documento.open();

        Font fuenteTitulo = FontFactory.getFont(FontFactory.COURIER_BOLD, 10, BaseColor.BLACK);
        Paragraph tit = new Paragraph(titulo, fuenteTitulo);
        tit.setAlignment(Element.ALIGN_CENTER);
        tit.setSpacingAfter(5);
        documento.add(tit);

        Font fuenteTexto = FontFactory.getFont(FontFactory.COURIER, 8, BaseColor.BLACK);
        Paragraph contenido = new Paragraph(texto, fuenteTexto);
        documento.add(contenido);

        documento.close();
    }
    
    public static void exportarDetalleCompra(
        int idCompra,
        String fecha,
        String proveedor,
        String tipoPago,
        String usuario,
        String estado,
        String totalGs,
        java.util.List<String[]> productos, // {nombre, cantidad, precioUnit, subtotal}
        String rutaArchivo) throws Exception {

        Document doc = new Document(PageSize.A4, 40, 40, 40, 40);
        PdfWriter.getInstance(doc, new FileOutputStream(rutaArchivo));
        doc.open();

        // Título
        Font fTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLACK);
        Paragraph titulo = new Paragraph("DETALLE DE COMPRA", fTitulo);
        titulo.setAlignment(Element.ALIGN_CENTER);
        titulo.setSpacingAfter(5);
        doc.add(titulo);

        // Línea separadora
        doc.add(new Paragraph("________________________________________________"));

        // Cabecera
        Font fLabel = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, BaseColor.BLACK);
        Font fValor = FontFactory.getFont(FontFactory.HELVETICA, 11, BaseColor.BLACK);

        PdfPTable tblCabecera = new PdfPTable(2);
        tblCabecera.setWidthPercentage(100);
        tblCabecera.setSpacingBefore(10);
        tblCabecera.setSpacingAfter(15);
        tblCabecera.setWidths(new float[]{1f, 2f});

        agregarFilaCabecera(tblCabecera, "Compra N°:", String.format("%04d", idCompra), fLabel, fValor);
        agregarFilaCabecera(tblCabecera, "Fecha:", fecha, fLabel, fValor);
        agregarFilaCabecera(tblCabecera, "Proveedor:", proveedor, fLabel, fValor);
        agregarFilaCabecera(tblCabecera, "Tipo de Pago:", tipoPago, fLabel, fValor);
        agregarFilaCabecera(tblCabecera, "Usuario:", usuario, fLabel, fValor);
        agregarFilaCabecera(tblCabecera, "Estado:", estado, fLabel, fValor);
        doc.add(tblCabecera);

        // Tabla productos
        PdfPTable tblProductos = new PdfPTable(4);
        tblProductos.setWidthPercentage(100);
        tblProductos.setWidths(new float[]{3f, 1f, 2f, 2f});
        tblProductos.setSpacingAfter(15);

        Font fEncabezado = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, BaseColor.WHITE);
        String[] encabezados = {"PRODUCTO", "CANT.", "PRECIO UNIT.", "SUBTOTAL"};
        for (String enc : encabezados) {
            PdfPCell cell = new PdfPCell(new Phrase(enc, fEncabezado));
            cell.setBackgroundColor(new BaseColor(50, 50, 50));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(6);
            tblProductos.addCell(cell);
        }

        Font fDatos = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.BLACK);
        boolean par = false;
        for (String[] prod : productos) {
            BaseColor fondo = par ? new BaseColor(245, 245, 245) : BaseColor.WHITE;
            for (int i = 0; i < prod.length; i++) {
                PdfPCell cell = new PdfPCell(new Phrase(prod[i], fDatos));
                cell.setBackgroundColor(fondo);
                cell.setPadding(5);
                cell.setHorizontalAlignment(i == 0 ? Element.ALIGN_LEFT : Element.ALIGN_RIGHT);
                tblProductos.addCell(cell);
            }
            par = !par;
        }
        doc.add(tblProductos);

        // Total
        Font fTotal = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, BaseColor.BLACK);
        Paragraph pTotal = new Paragraph("TOTAL: " + totalGs + " Gs", fTotal);
        pTotal.setAlignment(Element.ALIGN_RIGHT);
        doc.add(pTotal);

        // Pie
        Font fPie = FontFactory.getFont(FontFactory.HELVETICA, 9, BaseColor.GRAY);
        Paragraph pie = new Paragraph(
            "\nGenerado el: " + new java.util.Date().toString(), fPie);
        pie.setAlignment(Element.ALIGN_CENTER);
        doc.add(pie);

        doc.close();
    }

    private static void agregarFilaCabecera(PdfPTable tabla, String label, String valor,
            Font fLabel, Font fValor) {
        PdfPCell cLabel = new PdfPCell(new Phrase(label, fLabel));
        cLabel.setBorder(Rectangle.NO_BORDER);
        cLabel.setPadding(3);
        tabla.addCell(cLabel);

        PdfPCell cValor = new PdfPCell(new Phrase(valor != null ? valor : "-", fValor));
        cValor.setBorder(Rectangle.NO_BORDER);
        cValor.setPadding(3);
        tabla.addCell(cValor);
    }
}