import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Formulario {

    // Clase interna estática que representa la ventana principal
    static class VentanaPrincipal extends JFrame implements ActionListener {

        private JTextField campoNombre;
        private JLabel etiquetaResultado;

        public VentanaPrincipal() {
            // 1. Configurar el JFrame
            setTitle("Formulario Básico");
            setSize(350, 180);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLocationRelativeTo(null);

            // 2. Crear el JPanel contenedor
            JPanel panel = new JPanel();
            panel.setLayout(new FlowLayout());
            add(panel);

            // 3. Etiqueta + campo de texto para el nombre
            JLabel etiquetaNombre = new JLabel("Introduce tu nombre:");
            campoNombre = new JTextField(20);
            panel.add(etiquetaNombre);
            panel.add(campoNombre);

            // 4. Botón y etiqueta de resultado vacía
            JButton botonSaludar = new JButton("Saludar");
            etiquetaResultado = new JLabel(" "); // empieza vacía
            panel.add(botonSaludar);
            panel.add(etiquetaResultado);

            // 5. Asociar ActionListener al botón
            botonSaludar.addActionListener(this);

            setVisible(true);
        }

        // 5. Método que se ejecuta al hacer clic en "Saludar"
        @Override
        public void actionPerformed(ActionEvent e) {
            String nombre = campoNombre.getText();
            etiquetaResultado.setText("¡Hola, " + nombre + "!");
        }
    }

    public static void main(String[] args) {
        // Buena práctica: lanzar la UI en el hilo de eventos de Swing
        SwingUtilities.invokeLater(() -> new VentanaPrincipal());
    }
}
