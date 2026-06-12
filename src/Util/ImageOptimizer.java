package Util;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class ImageOptimizer {

    public static File optimizar(File original) throws Exception {

        BufferedImage imagen = ImageIO.read(original);

        int ancho = imagen.getWidth();
        int alto = imagen.getHeight();

        int maxSize = 800;

        double escala = Math.min(
                (double) maxSize / ancho,
                (double) maxSize / alto
        );

        if (escala > 1) {
            escala = 1;
        }

        int nuevoAncho = (int) (ancho * escala);
        int nuevoAlto = (int) (alto * escala);

        BufferedImage nueva =
                new BufferedImage(
                        nuevoAncho,
                        nuevoAlto,
                        BufferedImage.TYPE_INT_RGB
                );

        Graphics2D g = nueva.createGraphics();

        g.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR
        );

        g.drawImage(
                imagen,
                0,
                0,
                nuevoAncho,
                nuevoAlto,
                null
        );

        g.dispose();

        File temporal =
                File.createTempFile(
                        "producto_",
                        ".jpg"
                );

        ImageIO.write(
                nueva,
                "jpg",
                temporal
        );

        return temporal;
    }
}