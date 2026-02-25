package Util;

import java.awt.Component;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class MilesRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {

        if (value instanceof Number) {
            value = GsFormatter.format(((Number) value).longValue());
        } else if (value != null) {
            // por si viene String numérica
            value = GsFormatter.formatTextoNumerico(value.toString());
        }

        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        setHorizontalAlignment(CENTER);
        return c;
    }
}
