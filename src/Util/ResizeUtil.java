package Util;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;

public class ResizeUtil {

    public static void hacerResponsive(Container contenedor) {
        Container target;
        if (contenedor instanceof JInternalFrame) {
            target = ((JInternalFrame) contenedor).getContentPane();
        } else if (contenedor instanceof JFrame) {
            target = ((JFrame) contenedor).getContentPane();
        } else {
            target = contenedor;
        }

        target.addComponentListener(new ComponentAdapter() {
            private Dimension tamañoOriginal = null;
            private Map<Component, Rectangle> boundsOriginales = null;
            private boolean capturado = false;

            @Override
            public void componentResized(ComponentEvent e) {
                if (!capturado) {
                    if (target.getWidth() > 0 && target.getHeight() > 0) {
                        SwingUtilities.invokeLater(() -> {
                            if (!capturado) {
                                tamañoOriginal = new Dimension(target.getWidth(), target.getHeight());
                                boundsOriginales = new HashMap<>();
                                capturarBoundsRecursivo(target, boundsOriginales);
                                capturado = true;
                            }
                        });
                    }
                    return;
                }

                if (target.getWidth() == 0 || target.getHeight() == 0) return;

                double ratioAncho = (double) target.getWidth()  / tamañoOriginal.getWidth();
                double ratioAlto  = (double) target.getHeight() / tamañoOriginal.getHeight();

                aplicarBoundsRecursivo(target, boundsOriginales, ratioAncho, ratioAlto);

                target.revalidate();
                target.repaint();
            }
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
        contenedor.setLayout(null);
        for (Component comp : contenedor.getComponents()) {
            Rectangle original = mapa.get(comp);
            if (original != null && original.width > 0 && original.height > 0) {
                comp.setBounds(
                    (int)(original.x      * ratioAncho),
                    (int)(original.y      * ratioAlto),
                    (int)(original.width  * ratioAncho),
                    (int)(original.height * ratioAlto)
                );
            }
            if (comp instanceof Container) {
                aplicarBoundsRecursivo((Container) comp, mapa, ratioAncho, ratioAlto);
            }
        }
    }

    public static void hacerResponsiveRecursivo(Container contenedor) {
        hacerResponsive(contenedor);
    }
}