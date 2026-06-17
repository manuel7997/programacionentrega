import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import javax.swing.*;


public class CrudAvanzado {

    // ==================================================================
    // MODELOS
    // ==================================================================

    // Modelo para la tabla departamentos
    static class Departamento {
        private int idDepto;
        private String nombreDepto;

        public Departamento(int idDepto, String nombreDepto) {
            this.idDepto = idDepto;
            this.nombreDepto = nombreDepto;
        }

        public int getIdDepto() { return idDepto; }
        public String getNombreDepto() { return nombreDepto; }

        // toString() controla lo que se ve en el JComboBox
        @Override
        public String toString() {
            return nombreDepto;
        }
    }

    // Modelo para la tabla empleados (ahora con id_depto y foto)
    static class Empleado {
        private int id;
        private String nombre;
        private int idDepto;        // clave foránea
        private String rutaFoto;    // ruta de la imagen guardada como texto

        public Empleado(int id, String nombre, int idDepto, String rutaFoto) {
            this.id = id;
            this.nombre = nombre;
            this.idDepto = idDepto;
            this.rutaFoto = rutaFoto;
        }

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public int getIdDepto() { return idDepto; }
        public void setIdDepto(int idDepto) { this.idDepto = idDepto; }
        public String getRutaFoto() { return rutaFoto; }
        public void setRutaFoto(String rutaFoto) { this.rutaFoto = rutaFoto; }
    }

    // ==================================================================
    // CONEXIÓN
    // ==================================================================
    static class ConexionDB {
        private static final String URL = "jdbc:mysql://localhost:3306/empresa_db";
        private static final String USER = "root";
        private static final String PASSWORD = "manuel7";

        public static Connection conectar() {
            try {
                return DriverManager.getConnection(URL, USER, PASSWORD);
            } catch (SQLException e) {
                System.out.println("Error al conectar: " + e.getMessage());
                return null;
            }
        }
    }

    // ==================================================================
    // DAO de Departamentos (para llenar el JComboBox)
    // ==================================================================
    static class DepartamentoDAO {
        public ArrayList<Departamento> consultarTodos() {
            ArrayList<Departamento> lista = new ArrayList<>();
            String sql = "SELECT * FROM departamentos";

            try (Connection conn = ConexionDB.conectar();
                 PreparedStatement pstmt = conn.prepareStatement(sql);
                 ResultSet rs = pstmt.executeQuery()) {

                while (rs.next()) {
                    lista.add(new Departamento(rs.getInt("id_depto"), rs.getString("nombre_depto")));
                }
            } catch (SQLException e) {
                System.out.println("Error al consultar departamentos: " + e.getMessage());
            }
            return lista;
        }
    }

    // ==================================================================
    // DAO de Empleados (INSERT incluye id_depto y foto)
    // ==================================================================
    static class EmpleadoDAO {

        public void insertar(Empleado emp) {
            String sql = "INSERT INTO empleados (nombre, id_depto, foto) VALUES (?, ?, ?)";

            try (Connection conn = ConexionDB.conectar();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(1, emp.getNombre());
                pstmt.setInt(2, emp.getIdDepto());
                pstmt.setString(3, emp.getRutaFoto());
                pstmt.executeUpdate();
                System.out.println("Empleado insertado correctamente.");

            } catch (SQLException e) {
                System.out.println("Error al insertar: " + e.getMessage());
            }
        }

        public void modificar(Empleado emp) {
            String sql = "UPDATE empleados SET nombre = ?, id_depto = ?, foto = ? WHERE id = ?";

            try (Connection conn = ConexionDB.conectar();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(1, emp.getNombre());
                pstmt.setInt(2, emp.getIdDepto());
                pstmt.setString(3, emp.getRutaFoto());
                pstmt.setInt(4, emp.getId());
                pstmt.executeUpdate();

            } catch (SQLException e) {
                System.out.println("Error al modificar: " + e.getMessage());
            }
        }
    }

    // ==================================================================
    // VISTA
    // ==================================================================
    static class VentanaEmpleadoAvanzado extends JFrame implements ActionListener {

        private EmpleadoDAO empleadoDAO = new EmpleadoDAO();
        private DepartamentoDAO departamentoDAO = new DepartamentoDAO();

        private JTextField campoNombre;
        private JComboBox<Departamento> comboDepartamentos;
        private JLabel labelFoto;          // previsualización
        private JButton botonBuscarFoto;
        private JButton botonGuardar;

        private String rutaFotoSeleccionada = "";

        public VentanaEmpleadoAvanzado() {
            setTitle("Registro de Empleado");
            setSize(420, 380);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLocationRelativeTo(null);

            JPanel panel = new JPanel();
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
            panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            add(panel);

            // ---- Nombre ----
            panel.add(new JLabel("Nombre:"));
            campoNombre = new JTextField();
            panel.add(campoNombre);
            panel.add(Box.createVerticalStrut(10));

            // ---- 2. JComboBox de departamentos ----
            panel.add(new JLabel("Departamento:"));
            comboDepartamentos = new JComboBox<>();
            cargarDepartamentosEnCombo();
            panel.add(comboDepartamentos);
            panel.add(Box.createVerticalStrut(10));

            // ---- 3. Selección y previsualización de foto ----
            botonBuscarFoto = new JButton("Buscar Foto");
            panel.add(botonBuscarFoto);

            labelFoto = new JLabel("Sin foto seleccionada", SwingConstants.CENTER);
            labelFoto.setPreferredSize(new Dimension(150, 150));
            labelFoto.setBorder(BorderFactory.createLineBorder(Color.GRAY));
            panel.add(Box.createVerticalStrut(10));
            panel.add(labelFoto);
            panel.add(Box.createVerticalStrut(15));

            // ---- Botón guardar ----
            botonGuardar = new JButton("Guardar Empleado");
            panel.add(botonGuardar);

            botonBuscarFoto.addActionListener(this);
            botonGuardar.addActionListener(this);

            setVisible(true);
        }

        // 2. Llenar el combo consultando la tabla departamentos
        private void cargarDepartamentosEnCombo() {
            ArrayList<Departamento> departamentos = departamentoDAO.consultarTodos();
            for (Departamento d : departamentos) {
                comboDepartamentos.addItem(d); // usa toString() para mostrar el nombre
            }
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == botonBuscarFoto) {
                abrirSelectorDeArchivo();
            } else if (e.getSource() == botonGuardar) {
                guardarEmpleado();
            }
        }

        // 3. Usar JFileChooser para elegir la imagen
        private void abrirSelectorDeArchivo() {
            JFileChooser selector = new JFileChooser();
            selector.setDialogTitle("Selecciona una fotografía");

            // Filtrar solo archivos de imagen
            javax.swing.filechooser.FileNameExtensionFilter filtro =
                new javax.swing.filechooser.FileNameExtensionFilter(
                    "Imágenes (jpg, png, gif)", "jpg", "jpeg", "png", "gif");
            selector.setFileFilter(filtro);

            int resultado = selector.showOpenDialog(this);

            if (resultado == JFileChooser.APPROVE_OPTION) {
                File archivoSeleccionado = selector.getSelectedFile();
                rutaFotoSeleccionada = archivoSeleccionado.getAbsolutePath();

                // Previsualizar con setIcon(), escalando la imagen al tamaño de la etiqueta
                ImageIcon iconoOriginal = new ImageIcon(rutaFotoSeleccionada);
                Image imagenEscalada = iconoOriginal.getImage()
                        .getScaledInstance(150, 150, Image.SCALE_SMOOTH);

                labelFoto.setIcon(new ImageIcon(imagenEscalada));
                labelFoto.setText(""); // quitar el texto "Sin foto seleccionada"
            }
        }

        private void guardarEmpleado() {
            String nombre = campoNombre.getText();

            if (nombre.isEmpty()) {
                JOptionPane.showMessageDialog(this, "El nombre es obligatorio.");
                return;
            }

            // 2. Extraer el ID del departamento seleccionado en el combo
            Departamento deptoSeleccionado = (Departamento) comboDepartamentos.getSelectedItem();
            int idDepto = deptoSeleccionado.getIdDepto();

            // Construir el objeto Empleado con la FK y la ruta de la foto
            Empleado nuevoEmpleado = new Empleado(0, nombre, idDepto, rutaFotoSeleccionada);

            empleadoDAO.insertar(nuevoEmpleado);

            JOptionPane.showMessageDialog(this, "Empleado guardado correctamente.");

            // Limpiar formulario
            campoNombre.setText("");
            labelFoto.setIcon(null);
            labelFoto.setText("Sin foto seleccionada");
            rutaFotoSeleccionada = "";
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaEmpleadoAvanzado());
    }
}