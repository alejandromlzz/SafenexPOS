package Util;

import javax.swing.*;
import javax.swing.event.AncestorEvent;
import javax.swing.event.AncestorListener;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

public class TableMaximizeUtil {
    
    
    // Ajusta una tabla dentro de un JScrollPane y lo mantiene responsivo al redimensionar
    public static void ajustar(JPanel panelContenedor, JScrollPane scrollPane, JTable tabla) {
        // Ajuste inicial
        scrollPane.setSize(panelContenedor.getWidth(), panelContenedor.getHeight());
        scrollPane.setPreferredSize(new Dimension(panelContenedor.getWidth(), panelContenedor.getHeight()));
        tabla.setSize(scrollPane.getWidth(), scrollPane.getHeight());
        
        // Agregar listener de redimensión al panel contenedor
        panelContenedor.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                SwingUtilities.invokeLater(() -> {
                    int newWidth = panelContenedor.getWidth();
                    int newHeight = panelContenedor.getHeight();
                    
                    // Actualizar tamaño del ScrollPane
                    scrollPane.setSize(newWidth, newHeight);
                    scrollPane.setPreferredSize(new Dimension(newWidth, newHeight));
                    
                    // Actualizar tamaño de la tabla
                    tabla.setSize(scrollPane.getViewport().getWidth(), scrollPane.getViewport().getHeight());
                    
                    // Redibujar componentes
                    tabla.revalidate();
                    tabla.repaint();
                    scrollPane.revalidate();
                    scrollPane.repaint();
                    panelContenedor.revalidate();
                    panelContenedor.repaint();
                });
            }
        });
        
        // Inicializar
        tabla.revalidate();
        tabla.repaint();
        scrollPane.revalidate();
        scrollPane.repaint();
        panelContenedor.revalidate();
        panelContenedor.repaint();
    }
    
    
    /* Versión alternativa que también funciona con JInternalFrame
     * Útil para mantener la tabla responsiva cuando se maximiza el frame
    */
    public static void ajustarConFrame(JInternalFrame frame, JPanel panelContenedor, JScrollPane scrollPane, JTable tabla) {
        ajustar(panelContenedor, scrollPane, tabla);
        
        // Agregar listener adicional al frame para cuando se maximiza/restaura
        frame.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                SwingUtilities.invokeLater(() -> {
                    int newWidth = panelContenedor.getWidth();
                    int newHeight = panelContenedor.getHeight();
                    
                    scrollPane.setSize(newWidth, newHeight);
                    scrollPane.setPreferredSize(new Dimension(newWidth, newHeight));
                    tabla.setSize(scrollPane.getViewport().getWidth(), scrollPane.getViewport().getHeight());
                    
                    tabla.revalidate();
                    tabla.repaint();
                    scrollPane.revalidate();
                    scrollPane.repaint();
                    panelContenedor.revalidate();
                    panelContenedor.repaint();
                });
            }
        });
    }
}