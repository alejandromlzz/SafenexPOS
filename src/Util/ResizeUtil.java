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

            @Override
            public void componentResized(ComponentEvent e) {
                // Capturar bounds la PRIMERA vez que se redimensiona (ya tiene tamaño real)
                if (tamañoOriginal == null || tamañoOriginal.width == 0) {
                    tamañoOriginal = new Dimension(target.getWidth(), target.getHeight());
                    boundsOriginales = new HashMap<>();
                    capturarBoundsRecursivo(target, boundsOriginales);
                    return; // Primera vez solo capturamos, no escalamos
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
                int nuevoX     = (int)(original.x      * ratioAncho);
                int nuevoY     = (int)(original.y      * ratioAlto);
                int nuevoAncho = (int)(original.width  * ratioAncho);
                int nuevoAlto  = (int)(original.height * ratioAlto);
                comp.setBounds(nuevoX, nuevoY, nuevoAncho, nuevoAlto);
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