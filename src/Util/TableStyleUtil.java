package Util;

import javax.swing.JTable;
import java.awt.Color;

public class TableStyleUtil {
    
    public static final Color AZUL_PRIMARIO = new Color(49, 140, 231);
    public static final Color VERDE_OSCURO = new Color(0, 150, 100);
    public static final Color MORADO = new Color(108, 92, 231);
    public static final Color ROJO = new Color(220, 53, 69);
    public static final Color GRIS_OSCURO = new Color(52, 58, 64);
    
    public static void estiloAzul(JTable tabla) {
        aplicarEstilo(tabla, AZUL_PRIMARIO, Color.WHITE, 13, 30, 24);
    }
    
    public static void estiloVerde(JTable tabla) {
        aplicarEstilo(tabla, VERDE_OSCURO, Color.WHITE, 13, 30, 24);
    }
    
    public static void estiloMorado(JTable tabla) {
        aplicarEstilo(tabla, MORADO, Color.WHITE, 13, 30, 24);
    }
    
    public static void estiloRojo(JTable tabla) {
        aplicarEstilo(tabla, ROJO, Color.WHITE, 13, 30, 24);
    }
    
    public static void estiloGris(JTable tabla) {
        aplicarEstilo(tabla, GRIS_OSCURO, Color.WHITE, 13, 30, 24);
    }
    
    public static void aplicarEstilo(JTable tabla, Color headerBg, Color headerFg, 
                                     int fontSize, int headerHeight, int rowHeight) {
        tabla.getTableHeader().setBackground(headerBg);
        tabla.getTableHeader().setForeground(headerFg);
        tabla.getTableHeader().setFont(new java.awt.Font("Inter", java.awt.Font.BOLD, fontSize));
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getTableHeader().setPreferredSize(new java.awt.Dimension(0, headerHeight));
        tabla.setRowHeight(rowHeight);
    }
    
    // Personalizado simplificado
    public static void aplicarEstilo(JTable tabla, Color headerBg) {
        aplicarEstilo(tabla, headerBg, Color.WHITE, 13, 30, 24);
    }
    
    public static void centrarContenido(JTable tabla) {
        javax.swing.table.DefaultTableCellRenderer centrado = new javax.swing.table.DefaultTableCellRenderer();
        centrado.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        for (int i = 0; i < tabla.getColumnCount(); i++) {
            tabla.getColumnModel().getColumn(i).setCellRenderer(centrado);
        }
    }
}