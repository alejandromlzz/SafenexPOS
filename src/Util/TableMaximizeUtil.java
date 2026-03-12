package Util;

import javax.swing.*;
import java.awt.Dimension;

public class TableMaximizeUtil {
    
    public static void ajustar(JPanel panelContenedor, JScrollPane scrollPane, JTable tabla) {
        scrollPane.setSize(panelContenedor.getWidth(), panelContenedor.getHeight());
        scrollPane.setPreferredSize(new Dimension(panelContenedor.getWidth(), panelContenedor.getHeight()));
        tabla.setSize(scrollPane.getWidth(), scrollPane.getHeight());
        tabla.revalidate();
        tabla.repaint();
        scrollPane.revalidate();
        scrollPane.repaint();
        panelContenedor.revalidate();
        panelContenedor.repaint();
    }
}