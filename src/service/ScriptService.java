package service;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ScriptService {
	
	public List<String> leerArchivoInstall(File archivoInstall, LogCallbackI log){
		
		List<String> scripts = new ArrayList<>();
		
		try (Scanner scannerTxt = new Scanner(archivoInstall)){
			
			while(scannerTxt.hasNextLine()) {
				
				String linea = scannerTxt.nextLine().trim();
				
				if(linea.isEmpty() || linea.startsWith("--")) continue;
				
				if (!linea.toLowerCase().endsWith(".sql")) {
					log.log("Ignorado, no es .sql" + linea);
					continue;
				}
				
				scripts.add(linea);
			}
			
			log.log("Scripts encontrados: " + scripts.size());
			
			
		} catch (Exception e){
			log.log("Error leyendo INSTALL: " + e.getMessage());
		}
		
		return scripts;
	}
	
}
