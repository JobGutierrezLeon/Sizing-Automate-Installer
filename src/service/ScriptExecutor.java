package service;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;

import model.EsquemaModel;

public class ScriptExecutor {

	public boolean ejecutarScript(File script, EsquemaModel esquema, LogCallbackI log) {
		
		try {
			
			String comando = construirComando(script, esquema);
			log.log("Comando: " + comando);
			log.log("Ejecutando: " + script.getName());
			
			Process proceso = Runtime.getRuntime().exec(comando);
			
			BufferedReader reader = new BufferedReader(new InputStreamReader(proceso.getInputStream()));
			
			String linea;
			boolean error = false;
			
			while ((linea = reader.readLine()) != null) {
				
				log.log(linea);
				
				if (linea.contains("ORA-") || linea.contains("SP2-")) {
					error = true;
				}
			}
			
			proceso.waitFor();
			
			if (error) {
				log.log("Error en script: " + script.getName());
				return false;
			}
			
			log.log("Ok: " + script.getName());
			return true;
			
		} catch (Exception e){
			log.log("Error ejecutando script: " + e.getMessage());
			e.printStackTrace();
			return false;
		}
	}

	private String construirComando(File script, EsquemaModel esquema) {
		
		return "cmd /c EXIT | sqlplus -S "
				+ esquema.getEsquema() + "/"
				+ esquema.getPassword() + "@"
				+ esquema.getTns()
				+ " @\"" + script.getAbsolutePath() + "\"";
		
	}
	
}
