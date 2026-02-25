package Util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.FileOutputStream;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class ExportadorExcel {
    
    public static void exportar(JTable tabla, String rutaArchivo) throws Exception {
        Workbook libro = new XSSFWorkbook();
        Sheet hoja = libro.createSheet("Datos");
        
        // Crear encabezados
        Row filaEncabezado = hoja.createRow(0);
        
        // Estilo para encabezados
        CellStyle estiloEncabezado = libro.createCellStyle();
        Font fuenteEncabezado = libro.createFont();
        fuenteEncabezado.setBold(true);
        estiloEncabezado.setFont(fuenteEncabezado);
        estiloEncabezado.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        estiloEncabezado.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        
        DefaultTableModel modelo = (DefaultTableModel) tabla.getModel();
        
        // Encabezados
        for (int i = 0; i < modelo.getColumnCount(); i++) {
            Cell celda = filaEncabezado.createCell(i);
            celda.setCellValue(modelo.getColumnName(i));
            celda.setCellStyle(estiloEncabezado);
        }
        
        // Datos
        for (int i = 0; i < modelo.getRowCount(); i++) {
            Row fila = hoja.createRow(i + 1);
            for (int j = 0; j < modelo.getColumnCount(); j++) {
                Cell celda = fila.createCell(j);
                Object valor = modelo.getValueAt(i, j);
                if (valor != null) {
                    celda.setCellValue(valor.toString());
                }
            }
        }
        
        // Ajustar ancho de columnas
        for (int i = 0; i < modelo.getColumnCount(); i++) {
            hoja.autoSizeColumn(i);
        }
        
        FileOutputStream archivo = new FileOutputStream(rutaArchivo);
        libro.write(archivo);
        archivo.close();
        libro.close();
    }
}
