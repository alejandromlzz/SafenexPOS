package Util;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class TableSearchUtil {

    private JTable tabla;
    private JTextField txtBuscar;
    private TableRowSorter<DefaultTableModel> sorter;
    private int columnaFiltro = 0;

    public TableSearchUtil(JTable tabla, JTextField txtBuscar, int columnaInicial) {

        this.tabla = tabla;
        this.txtBuscar = txtBuscar;
        this.columnaFiltro = columnaInicial;

        inicializar();
    }

    private void inicializar() {

        DefaultTableModel model = (DefaultTableModel) tabla.getModel();

        sorter = new TableRowSorter<>(model);

        tabla.setRowSorter(sorter);

        // escribir filtra
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                filtrar();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filtrar();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filtrar();
            }
        });

        // click header cambia columna
        tabla.getTableHeader().addMouseListener(new java.awt.event.MouseAdapter() {

            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {

                int col = tabla.columnAtPoint(e.getPoint());

                if (col >= 0) {

                    columnaFiltro = tabla.convertColumnIndexToModel(col);

                    actualizarTitulo();
                }
            }
        });

        // enter selecciona
        txtBuscar.addActionListener(e -> {

            if (tabla.getRowCount() > 0) {

                tabla.setRowSelectionInterval(0, 0);

                tabla.scrollRectToVisible(
                        tabla.getCellRect(0, 0, true)
                );
            }
        });

        actualizarTitulo();
    }

    private void filtrar() {

        String texto = txtBuscar.getText().trim();

        if (texto.isEmpty()) {

            sorter.setRowFilter(null);

            return;
        }

        sorter.setRowFilter(
                RowFilter.regexFilter(
                        "(?i)" + java.util.regex.Pattern.quote(texto),
                        columnaFiltro
                )
        );
    }

    private void actualizarTitulo() {

        String nombre = tabla.getModel().getColumnName(columnaFiltro);

        txtBuscar.setBorder(
                BorderFactory.createTitledBorder("BUSCAR (" + nombre + ")")
        );
    }

    // importante cuando recargas tabla
    public void refrescar() {

        DefaultTableModel model = (DefaultTableModel) tabla.getModel();

        sorter.setModel(model);

        tabla.setRowSorter(sorter);
    }
}