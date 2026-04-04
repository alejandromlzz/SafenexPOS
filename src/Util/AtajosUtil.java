package Util;

import javax.swing.*;

public class AtajosUtil {

    // Atajo genérico
    public static void registrar(JInternalFrame frm, String tecla, String nombre, Runnable accion) {
        InputMap im = frm.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = frm.getRootPane().getActionMap();
        im.put(KeyStroke.getKeyStroke(tecla), nombre);
        am.put(nombre, new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                accion.run();
            }
        });
    }

    // ESC = cerrar cualquier formulario
    public static void registrarEsc(JInternalFrame frm) {
        registrar(frm, "ESCAPE", "cerrar_" + frm.getClass().getSimpleName(), () -> {
            try { frm.setClosed(true); } catch (java.beans.PropertyVetoException ex) {}
        });
    }
}