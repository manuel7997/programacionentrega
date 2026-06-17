import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Arrays;

public class Login {

    static class VentanaLogin extends JFrame implements ActionListener {

        private JTextField     campoUsuario;
        private JPasswordField campoPassword;

        // 6. Contraseña predefinida almacenada como atributo privado
        private final String CONTRASENA_SECRETA = "admin123";

        public VentanaLogin() {
            setTitle("Inicio de Sesión");
            setSize(320, 180);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLocationRelativeTo(null);

            // 1. Panel principal con GridLayout para alinear etiquetas y campos
            JPanel panel = new JPanel(new GridLayout(3, 2, 8, 8));
            panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            add(panel);

            // 2. Campo de usuario
            JLabel lblUsuario = new JLabel("Usuario:");
            campoUsuario = new JTextField(20);
            panel.add(lblUsuario);
            panel.add(campoUsuario);

            // 3. Campo de contraseña con JPasswordField
            JLabel lblPassword = new JLabel("Contraseña:");
            campoPassword = new JPasswordField("", 20);

            // 4. Mostrar '*' en lugar de los caracteres reales
            campoPassword.setEchoChar('*');

            panel.add(lblPassword);
            panel.add(campoPassword);

            // 5. Botón de acceso
            JButton botonAcceder = new JButton("Acceder");
            panel.add(new JLabel()); // celda vacía para alinear
            panel.add(botonAcceder);

            // 6. Asociar ActionListener
            botonAcceder.addActionListener(this);

            setVisible(true);
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            // 7. Obtener la contraseña como char[] (más seguro que String)
            char[] passwordIntroducida = campoPassword.getPassword();

            // 8. Comparar con la contraseña secreta
            if (Arrays.equals(passwordIntroducida, CONTRASENA_SECRETA.toCharArray())) {
                JOptionPane.showMessageDialog(
                    this,
                    "¡Acceso correcto! Bienvenido, " + campoUsuario.getText() + ".",
                    "Acceso permitido",
                    JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Contraseña incorrecta. Inténtalo de nuevo.",
                    "Acceso denegado",
                    JOptionPane.ERROR_MESSAGE
                );
                // Limpiar el campo de contraseña para volver a intentarlo
                campoPassword.setText("");
            }

            // Buena práctica: limpiar el array de la contraseña de la memoria
            Arrays.fill(passwordIntroducida, '\0');
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaLogin());
    }
}
