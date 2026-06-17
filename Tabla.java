import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Tabla {

    // ==================================================================
    // MODELO
    // ==================================================================
    static class Empleado {
        private int id;
        private String nombre;
        private String departamento;

        public Empleado(int id, String nombre, String departamento) {
            this.id = id;
            this.nombre = nombre;
            this.departamento = departamento;
        }

        public Empleado(String nombre, String departamento) {
            this(0, nombre, departamento);
        }

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public String getDepartamento() { return departamento; }
        public void setDepartamento(String departamento) { this.departamento = departamento; }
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
    // DAO
    // ==================================================================
    interface OperacionesDAO {
        void insertar(Empleado emp);
        void modificar(Empleado emp);
        void eliminar(int id);
        ArrayList<Empleado> consultarTodos();
    }

    static class EmpleadoDAO implements OperacionesDAO {

        @Override
        public void insertar(Empleado emp) {
            String sql = "INSERT INTO empleados (nombre, departamento) VALUES (?, ?)";
            try (Connection conn = ConexionDB.conectar();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, emp.getNombre());
                pstmt.setString(2, emp.getDepartamento());
                pstmt.executeUpdate();
            } catch (SQLException e) {
                System.out.println("Error al insertar: " + e.getMessage());
            }
        }

        @Override
        public void modificar(Empleado emp) {
            String sql = "UPDATE empleados SET nombre = ?, departamento = ? WHERE id = ?";
            try (Connection conn = ConexionDB.conectar();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, emp.getNombre());
                pstmt.setString(2, emp.getDepartamento());
                pstmt.setInt(3, emp.getId());
                pstmt.executeUpdate();
            } catch (SQLException e) {
                System.out.println("Error al modificar: " + e.getMessage());
            }
        }

        @Override
        public void eliminar(int id) {
            String sql = "DELETE FROM empleados WHERE id = ?";
            try (Connection conn = ConexionDB.conectar();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                pstmt.executeUpdate();
            } catch (SQLException e) {
                System.out.println("Error al eliminar: " + e.getMessage());
            }
        }

        @Override
        public ArrayList<Empleado> consultarTodos() {
            ArrayList<Empleado> lista = new ArrayList<>();
            String sql = "SELECT * FROM empleados";
            try (Connection conn = ConexionDB.conectar();
                 PreparedStatement pstmt = conn.prepareStatement(sql);
                 ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Empleado(rs.getInt("id"), rs.getString("nombre"), rs.getString("departamento")));
                }
            } catch (SQLException e) {
                System.out.println("Error al consultar: " + e.getMessage());
            }
            return lista;
        }
    }

    // ==================================================================
    // VISTA: JFrame con JTable + formulario lateral
    // ==================================================================
    static class VentanaGestion extends JFrame implements ActionListener, MouseListener {

        private EmpleadoDAO dao = new EmpleadoDAO();

        private JTable tabla;
        private DefaultTableModel modeloTabla;

        private JTextField campoId;
        private JTextField campoNombre;
        private JTextField campoDepartamento;

        private JButton botonModificar;
        private JButton botonEliminar;

        public VentanaGestion() {
            setTitle("Gestión de Empleados");
            setSize(650, 400);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLocationRelativeTo(null);
            setLayout(new BorderLayout(10, 10));

            // ---------- Lado derecho: tabla ----------
            modeloTabla = new DefaultTableModel(new Object[]{"ID", "Nombre", "Departamento"}, 0);
            tabla = new JTable(modeloTabla);
            JScrollPane scroll = new JScrollPane(tabla);
            add(scroll, BorderLayout.CENTER);

            // 3. Evento de selección con MouseListener
            tabla.addMouseListener(this);

            // ---------- Lado izquierdo: formulario ----------
            JPanel panelFormulario = new JPanel(new GridLayout(5, 1, 5, 5));
            panelFormulario.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            campoId = new JTextField();
            campoId.setEditable(false); // el ID no se edita manualmente
            campoNombre = new JTextField();
            campoDepartamento = new JTextField();
            botonModificar = new JButton("Modificar");
            botonEliminar = new JButton("Eliminar");

            panelFormulario.add(new JLabel("ID:"));
            panelFormulario.add(campoId);
            panelFormulario.add(new JLabel("Nombre:"));
            panelFormulario.add(campoNombre);
            panelFormulario.add(new JLabel("Departamento:"));
            panelFormulario.add(campoDepartamento);
            panelFormulario.add(botonModificar);
            panelFormulario.add(botonEliminar);

            add(panelFormulario, BorderLayout.WEST);

            botonModificar.addActionListener(this);
            botonEliminar.addActionListener(this);

            // 2. Poblar la tabla al cargar la ventana
            cargarDatosEnTabla();

            setVisible(true);
        }

        // 2. Poblar la tabla consultando el DAO
        private void cargarDatosEnTabla() {
            modeloTabla.setRowCount(0); // limpia antes de recargar
            ArrayList<Empleado> empleados = dao.consultarTodos();
            for (Empleado emp : empleados) {
                modeloTabla.addRow(new Object[]{emp.getId(), emp.getNombre(), emp.getDepartamento()});
            }
        }

        private void limpiarFormulario() {
            campoId.setText("");
            campoNombre.setText("");
            campoDepartamento.setText("");
        }

        // 3 y 4. Al hacer clic en una fila, transferir sus datos al formulario
        @Override
        public void mouseClicked(MouseEvent e) {
            int fila = tabla.getSelectedRow();
            if (fila >= 0) {
                campoId.setText(tabla.getValueAt(fila, 0).toString());
                campoNombre.setText(tabla.getValueAt(fila, 1).toString());
                campoDepartamento.setText(tabla.getValueAt(fila, 2).toString());
            }
        }

        // Métodos vacíos requeridos por la interfaz MouseListener
        @Override public void mousePressed(MouseEvent e) {}
        @Override public void mouseReleased(MouseEvent e) {}
        @Override public void mouseEntered(MouseEvent e) {}
        @Override public void mouseExited(MouseEvent e) {}

        @Override
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == botonModificar) {
                if (campoId.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Selecciona primero un empleado de la tabla.");
                    return;
                }
                // 5. Recoger valores y modificar mediante el DAO
                int id = Integer.parseInt(campoId.getText());
                Empleado emp = new Empleado(id, campoNombre.getText(), campoDepartamento.getText());
                dao.modificar(emp);

                cargarDatosEnTabla();
                limpiarFormulario();

            } else if (e.getSource() == botonEliminar) {
                if (campoId.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Selecciona primero un empleado de la tabla.");
                    return;
                }
                // 6. Recoger solo el ID y eliminar mediante el DAO
                int id = Integer.parseInt(campoId.getText());
                dao.eliminar(id);

                cargarDatosEnTabla();
                limpiarFormulario();
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaGestion());
    }
}
