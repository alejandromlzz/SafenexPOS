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
}