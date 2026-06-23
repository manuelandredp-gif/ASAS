import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DbHelper {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/importease_db?useSSL=false&serverTimezone=America/Lima";
        try {
            Connection con = DriverManager.getConnection(url, "root", "");
            System.out.println("Checking documents...");
            
            PreparedStatement psCheck = con.prepareStatement("SELECT COUNT(*) FROM documentos_importacion WHERE importacion_id = 101");
            ResultSet rsCheck = psCheck.executeQuery();
            boolean exists = false;
            if (rsCheck.next() && rsCheck.getInt(1) > 0) {
                exists = true;
            }
            rsCheck.close();
            psCheck.close();
            
            if (!exists) {
                System.out.println("No test document found. Inserting...");
                PreparedStatement psInsert = con.prepareStatement(
                    "INSERT INTO documentos_importacion (importacion_id, tipo_documento, ruta_archivo, es_obligatorio, estado_validacion, checksum_hash) VALUES (?, ?, ?, ?, ?, ?)"
                );
                psInsert.setInt(1, 101);
                psInsert.setString(2, "Factura Comercial");
                psInsert.setString(3, "C:/temp/factura_101.pdf");
                psInsert.setBoolean(4, true);
                psInsert.setString(5, "PENDIENTE");
                psInsert.setString(6, "abcdef1234567890");
                psInsert.executeUpdate();
                psInsert.close();
                System.out.println("Test document inserted successfully!");
            } else {
                System.out.println("Test document already exists.");
            }
            
            // List all documents
            PreparedStatement psList = con.prepareStatement("SELECT id, importacion_id, tipo_documento, estado_validacion FROM documentos_importacion");
            ResultSet rsList = psList.executeQuery();
            while (rsList.next()) {
                System.out.println("DocID: " + rsList.getInt("id") + " | OpID: " + rsList.getInt("importacion_id") + " | Tipo: " + rsList.getString("tipo_documento") + " | Estado: " + rsList.getString("estado_validacion"));
            }
            rsList.close();
            psList.close();
            
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
