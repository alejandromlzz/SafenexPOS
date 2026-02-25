package Util;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;

public class ResizeUtil {

    public static void hacerResponsive(Container contenedor) {
        SwingUtilities.invokeLater(() -> {
            // Si es JInternalFrame o JFrame, trabajar sobre el ContentPane
            Container target;
            if (contenedor instanceof JInternalFrame) {
                target = ((JInternalFrame) contenedor).getContentPane();
            } else if (contenedor instanceof JFrame) {
                target = ((JFrame) contenedor).getContentPane();
            } else {
                target = contenedor;
            }

            Dimension tamañoOriginal = new Dimension(target.getWidth(), target.getHeight());
            System.out.println("Capturando tamaño original: " + tamañoOriginal); // DEBUG

            Map<Component, Rectangle> boundsOriginales = new HashMap<>();
            capturarBoundsRecursivo(target, boundsOriginales);

            target.addComponentListener(new ComponentAdapter() {
                @Override
                public void componentResized(ComponentEvent e) {
                    double ratioAncho = (double) target.getWidth()  / tamañoOriginal.getWidth();
                    double ratioAlto  = (double) target.getHeight() / tamañoOriginal.getHeight();

                    target.setLayout(null);
                    aplicarBoundsRecursivo(target, boundsOriginales, ratioAncho, ratioAlto);

                    // ✅ Forzar que el JScrollPane dentro de cada JPanel ocupe todo su panel
                    for (Component comp : target.getComponents()) {
                        if (comp instanceof JPanel) {
                            JPanel panel = (JPanel) comp;
                            for (Component hijo : panel.getComponents()) {
                                if (hijo instanceof JScrollPane) {
                                    // El ScrollPane ocupa todo el panel menos un margen de 10px
                                    hijo.setBounds(
                                        10, 10,
                                        panel.getWidth()  - 20,
                                        panel.getHeight() - 20
                                    );
                                }
                            }
                        }
                    }

                    target.revalidate();
                    target.repaint();
                }
            });
        });
    }

    private static void capturarBoundsRecursivo(Container contenedor, Map<Component, Rectangle> mapa) {
        for (Component comp : contenedor.getComponents()) {
            mapa.put(comp, new Rectangle(comp.getBounds()));
            if (comp instanceof Container) {
                capturarBoundsRecursivo((Container) comp, mapa);
            }
        }
    }

    private static void aplicarBoundsRecursivo(Container contenedor, Map<Component, Rectangle> mapa,
            double ratioAncho, double ratioAlto) {
        for (Component comp : contenedor.getComponents()) {
            Rectangle original = mapa.get(comp);
            if (original != null) {
                int nuevoX      = (int)(original.x      * ratioAncho);
                int nuevoY      = (int)(original.y      * ratioAlto);
                int nuevoAncho  = (int)(original.width  * ratioAncho);
                int nuevoAlto   = (int)(original.height * ratioAlto);

                comp.setBounds(nuevoX, nuevoY, nuevoAncho, nuevoAlto);
            }
            if (comp instanceof Container) {
                ((Container) comp).setLayout(null);
                aplicarBoundsRecursivo((Container) comp, mapa, ratioAncho, ratioAlto);
            }
        }
    }

    public static void hacerResponsiveRecursivo(Container contenedor) {
        hacerResponsive(contenedor);
    }
}