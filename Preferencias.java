import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Preferencias {

    // ----------------------------------------------------------------
    // Ventana secundaria (diálogo modal)
    // ----------------------------------------------------------------
    static class DialogoPreferencias extends JDialog implements ActionListener {

        private JCheckBox chkModoOscuro;
        private JCheckBox chkNotificaciones;
        private JCheckBox chkAutoguardado;
        private JLabel    etiquetaPrincipal; // referencia a la etiqueta de la ventana padre

        public DialogoPreferencias(JFrame padre, JLabel etiqueta) {
            // true = modal: bloquea la ventana principal hasta que se cierre
            super(padre, "Configurar Preferencias", true);
            this.etiquetaPrincipal = etiqueta;

            setSize(260, 200);
            setLocationRelativeTo(padre);

            JPanel panel = new JPanel(new GridLayout(4, 1, 5, 5));
            panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

            // 3. Tres casillas de verificación
            chkModoOscuro     = new JCheckBox("Modo Oscuro");
            chkNotificaciones = new JCheckBox("Notificaciones");
            chkAutoguardado   = new JCheckBox("Autoguardado");
            JButton botonAceptar = new JButton("Aceptar");

            panel.add(chkModoOscuro);
            panel.add(chkNotificaciones);
            panel.add(chkAutoguardado);
            panel.add(botonAceptar);

            add(panel);

            // 5. ActionListener al botón "Aceptar"
            botonAceptar.addActionListener(this);
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            // 6. Construir cadena con las opciones marcadas
            StringBuilder sb = new StringBuilder("Opciones seleccionadas: ");
            boolean alguna = false;

            if (chkModoOscuro.isSelected())     { sb.append("Modo Oscuro, ");     alguna = true; }
            if (chkNotificaciones.isSelected()) { sb.append("Notificaciones, "); alguna = true; }
            if (chkAutoguardado.isSelected())   { sb.append("Autoguardado, ");   alguna = true; }

            if (!alguna) {
                sb.append("Ninguna");
            } else {
                // Eliminar la coma y espacio finales
                sb.setLength(sb.length() - 2);
            }

            // Actualizar etiqueta de la ventana principal
            etiquetaPrincipal.setText(sb.toString());

            // Cerrar el diálogo
            dispose();
        }
    }

    // ----------------------------------------------------------------
    // Ventana principal
    // ----------------------------------------------------------------
    static class VentanaPrincipal extends JFrame implements ActionListener {

        private JLabel etiquetaOpciones;

        public VentanaPrincipal() {
            setTitle("Panel de Preferencias");
            setSize(400, 150);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLocationRelativeTo(null);

            JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 20));
            add(panel);

            // 1. Etiqueta y botón en la ventana principal
            etiquetaOpciones = new JLabel("Opciones seleccionadas: Ninguna");
            JButton botonConfigurar = new JButton("Configurar Preferencias");

            panel.add(etiquetaOpciones);
            panel.add(botonConfigurar);

            // 4. Abrir el diálogo al pulsar el botón
            botonConfigurar.addActionListener(this);

            setVisible(true);
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            DialogoPreferencias dialogo = new DialogoPreferencias(this, etiquetaOpciones);
            dialogo.setVisible(true); // bloquea aquí hasta que se cierre el diálogo
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaPrincipal());
    }
}