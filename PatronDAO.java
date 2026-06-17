import java.sql.*;
import java.util.ArrayList;


public class PatronDAO {

    // ==================================================================
    // 1. MODELO: clase POJO que representa la tabla "empleados"
    // ==================================================================
    static class Empleado {
        private int id;
        private String nombre;
        private String departamento;

        // Constructor para registros que ya tienen ID (vienen de la BD)
        public Empleado(int id, String nombre, String departamento) {
            this.id = id;
            this.nombre = nombre;
            this.departamento = departamento;
        }

        // Constructor para registros nuevos (todavía sin ID, lo asigna la BD)
        public Empleado(String nombre, String departamento) {
            this(0, nombre, departamento);
        }

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }

        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }

        public String getDepartamento() { return departamento; }
        public void setDepartamento(String departamento) { this.departamento = departamento; }

        @Override
        public String toString() {
            return "Empleado{id=" + id + ", nombre='" + nombre + "', departamento='" + departamento + "'}";
        }
    }

    // ==================================================================
    // Clase de conexión (la reutilizamos igual que en el ejercicio base)
    // ==================================================================
    static class ConexionDB {
        private static final String URL = "jdbc:mysql://localhost:3306/empresa_db";
        private static final String USER = "root";
        private static final String PASSWORD = "manuel7";

        public static Connection conectar() {
            Connection conexion = null;
            try {
                conexion = DriverManager.getConnection(URL, USER, PASSWORD);
            } catch (SQLException e) {
                System.out.println("Error al conectar con la base de datos: " + e.getMessage());
            }
            return conexion;
        }
    }

    // ==================================================================
    // 2. INTERFAZ DAO: estandariza las operaciones de acceso a datos
    // ==================================================================
    interface OperacionesDAO {
        void insertar(Empleado emp);
        void modificar(Empleado emp);
        void eliminar(int id);
        ArrayList<Empleado> consultarTodos();
    }

    // ==================================================================
    // 3. CLASE DAO: implementa la interfaz usando PreparedStatement
    // ==================================================================
    static class EmpleadoDAO implements OperacionesDAO {

        @Override
        public void insertar(Empleado emp) {
            String sql = "INSERT INTO empleados (nombre, departamento) VALUES (?, ?)";

            try (Connection conn = ConexionDB.conectar();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(1, emp.getNombre());
                pstmt.setString(2, emp.getDepartamento());
                pstmt.executeUpdate();
                System.out.println("Empleado insertado: " + emp.getNombre());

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
                System.out.println("Empleado con ID " + emp.getId() + " modificado.");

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
                System.out.println("Empleado con ID " + id + " eliminado.");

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

                // Iterar el ResultSet y construir objetos Empleado
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String nombre = rs.getString("nombre");
                    String departamento = rs.getString("departamento");
                    lista.add(new Empleado(id, nombre, departamento));
                }

            } catch (SQLException e) {
                System.out.println("Error al consultar: " + e.getMessage());
            }

            return lista;
        }
    }

    // ==================================================================
    // Prueba rápida del DAO
    // ==================================================================
    public static void main(String[] args) {
        EmpleadoDAO dao = new EmpleadoDAO();

        dao.insertar(new Empleado("Juan Pérez", "Ventas"));

        ArrayList<Empleado> empleados = dao.consultarTodos();
        for (Empleado e : empleados) {
            System.out.println(e);
        }
    }
}