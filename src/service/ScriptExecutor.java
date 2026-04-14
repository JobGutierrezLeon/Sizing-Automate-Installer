package service;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;

import model.EsquemaModel;

public class ScriptExecutor {

	private Process procesoActual;
	
	public boolean ejecutarScript(File script, EsquemaModel esquema, LogCallbackI log) {
		
		try {
			
			String comando = construirComando(script, esquema);
			//log.log("Comando: " + comando);
			//log.log("Ejecutando: " + script.getName());
			
			//Guardamos el proceso para poder detener
			procesoActual = Runtime.getRuntime().exec(comando);
			Process proceso = procesoActual;
			
			BufferedReader reader = new BufferedReader(new InputStreamReader(proceso.getInputStream()));
			
			String linea;
			boolean error = false;
			
			//Cortar ejecucion si lo cancelan
			while ((linea = reader.readLine()) != null) {
				
				if (Thread.currentThread().isInterrupted()) {
					log.log("Proceso interrumpido.");
					return false;
				}
				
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

	public void detenerProceso() {
		try {
			if (procesoActual != null && procesoActual.isAlive()) {
				procesoActual.destroy(); //Proceso normal
				Thread.sleep(500);
				if (procesoActual.isAlive()) {
					procesoActual.destroyForcibly(); //Fuerza la kill de proceso
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
}
