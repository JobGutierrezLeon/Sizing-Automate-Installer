package service;

import java.util.List;

import model.EsquemaModel;
import util.DBUtil;

public class ConexionService {
	
	public boolean validarConexiones(List<EsquemaModel> esquemas, LogCallbackI log) {
		log.log("Validando conexiones...");
		
		for (EsquemaModel esquema : esquemas) {
			if (esquema.getTns() == null) {
				log.log("Sin TNS: " + esquema.getServidor());
				return false;
			}
			boolean ok = DBUtil.ejecutarQueryPrueba(
				    esquema.getTns(),
				    esquema.getEsquema(),
				    esquema.getPassword()
				);
			
			if (!ok) {
				log.log("Error de conexión: " + esquema.getEsquema());
				return false;
			}
			
			log.log("Hay conexión: " + esquema.getEsquema());
		}
		
		return true;
	}

}
