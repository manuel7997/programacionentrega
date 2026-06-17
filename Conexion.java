import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;


public class Conexion {

    // ----------------------------------------------------------------
    // Clase encargada exclusivamente de la conexión
    // ----------------------------------------------------------------
    static class ConexionDB {
        private static final String URL = "jdbc:mysql://localhost:3306/empresa_db";
        private static final String USER = "root";
        private static final String PASSWORD = "manuel7"; 

        public static Connection conectar() {
            Connection conexion = null;
            try {
                conexion = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("¡Conexión a la base de datos establecida con éxito!");
            } catch (SQLException e) {
                System.out.println("Error al conectar con la base de datos: " + e.getMessage());
            }
            return conexion;
        }
    }

    // ----------------------------------------------------------------
    // Clase con las operaciones CRUD usando PreparedStatement
    // ----------------------------------------------------------------
    static class OperacionesDB {

        public void insertarEmpleado(String nombre, String departamento) {
            String sql = "INSERT INTO empleados (nombre, departamento) VALUES (?, ?)";

            try (Connection conn = ConexionDB.conectar();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(1, nombre);
                pstmt.setString(2, departamento);
                pstmt.executeUpdate();
                System.out.println("Empleado '" + nombre + "' insertado correctamente.");

            } catch (SQLException e) {
                System.out.println("Error al insertar: " + e.getMessage());
            }
        }

        public void actualizarDepartamento(int id, String nuevoDepartamento) {
            String sql = "UPDATE empleados SET departamento = ? WHERE id = ?";

            try (Connection conn = ConexionDB.conectar();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(1, nuevoDepartamento);
                pstmt.setInt(2, id);

                int filasAfectadas = pstmt.executeUpdate();
                if (filasAfectadas > 0) {
                    System.out.println("El departamento del empleado con ID " + id
                            + " fue actualizado a: " + nuevoDepartamento);
                } else {
                    System.out.println("No se encontró un empleado con el ID: " + id);
                }

            } catch (SQLException e) {
                System.out.println("Error al actualizar: " + e.getMessage());
            }
        }

        public void borrarEmpleado(int id) {
            String sql = "DELETE FROM empleados WHERE id = ?";

            try (Connection conn = ConexionDB.conectar();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setInt(1, id);

                int filasAfectadas = pstmt.executeUpdate();
                if (filasAfectadas > 0) {
                    System.out.println("El empleado con ID " + id + " ha sido borrado exitosamente.");
                } else {
                    System.out.println("No se encontró un empleado con el ID: " + id);
                }

            } catch (SQLException e) {
                System.out.println("Error al borrar: " + e.getMessage());
            }
        }
    }

    // ----------------------------------------------------------------
    // Punto de entrada para probar las operaciones
    // ----------------------------------------------------------------
    public static void main(String[] args) {
        OperacionesDB ops = new OperacionesDB();

        // 1. INSERT
        ops.insertarEmpleado("Ana García", "Recursos Humanos");

        // 2. UPDATE (suponiendo que a Ana se le asignó el ID 1)
        ops.actualizarDepartamento(1, "Finanzas");

        // 3. DELETE
        ops.borrarEmpleado(1);
    }
}
