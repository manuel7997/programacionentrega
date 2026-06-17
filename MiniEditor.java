import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MiniEditor {

    static class VentanaEditor extends JFrame implements ActionListener {

        private JTextArea areaTexto;
        private JMenuItem itemLimpiar;
        private JMenuItem itemSalir;

        public VentanaEditor() {
            // 1. Configurar el JFrame
            setTitle("Mini Editor de Texto");
            setSize(500, 400);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLocationRelativeTo(null);

            // 2. Crear la barra de menús y fijarla al JFrame
            JMenuBar barraMenus = new JMenuBar();
            setJMenuBar(barraMenus);

            // 3. Crear el menú "Archivo" y añadirlo a la barra
            JMenu menuArchivo = new JMenu("Archivo");
            barraMenus.add(menuArchivo);

            // 4. Crear los ítems del menú y añadirlos a "Archivo"
            itemLimpiar = new JMenuItem("Limpiar texto");
            itemSalir   = new JMenuItem("Salir");
            menuArchivo.add(itemLimpiar);
            menuArchivo.add(itemSalir);

            // 5. Área de texto con scroll en el centro
            areaTexto = new JTextArea();
            JScrollPane scroll = new JScrollPane(areaTexto);
            add(scroll, BorderLayout.CENTER);

            // 6. Asociar ActionListener a cada ítem
            itemLimpiar.addActionListener(this);
            itemSalir.addActionListener(this);

            setVisible(true);
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            Object fuente = e.getSource();

            if (fuente == itemLimpiar) {
                // Borra todo el contenido del área de texto
                areaTexto.setText("");
            } else if (fuente == itemSalir) {
                // Cierra la aplicación
                System.exit(0);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaEditor());
    }
}
