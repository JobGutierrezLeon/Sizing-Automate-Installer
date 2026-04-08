package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class DBUtil {
	
	public static boolean validarConexion(String tns, String user, String pass) {
		
		try {
			
			Class.forName("oracle.jdbc.driver.OracleDriver");
			String url = "jdbc:oracle:thin:@" + tns;
			
			Connection con = DriverManager.getConnection(url, user, pass);
			
			if (con != null && !con.isClosed()) {
				con.close();
				return true;
			}
			
		} catch (Exception e) {
			e.printStackTrace();
			System.err.println("Error en BD: " + e.getMessage());
			return false;
		}
		
		return false;
	}
	
	public static boolean ejecutarQueryPrueba(String tns, String user, String pass) {

	    try {
	        String url = "jdbc:oracle:thin:@" + tns;

	        Connection con = DriverManager.getConnection(url, user, pass);

	        Statement stmt = con.createStatement();
	        ResultSet rs = stmt.executeQuery("SELECT USER FROM DUAL");
	     
	        if (rs.next()) {
	            String userDB = rs.getString(1);
	            System.out.println("Conectado como: " + userDB);
	            con.close();
	            return true;
	        }

	        con.close();

	    } catch (Exception e) {
	        System.err.println("ERROR QUERY: " + e.getMessage());
	        e.printStackTrace();
	        return false;
	    }

	    return false;
	}
	
}
