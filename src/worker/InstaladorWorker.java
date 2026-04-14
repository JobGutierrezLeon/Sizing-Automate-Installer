package worker;

import java.io.File;
import java.util.Iterator;
import java.util.List;

import javax.swing.SwingWorker;

import model.EsquemaModel;
import service.ConexionService;
import service.LogCallbackI;
import service.ScriptExecutor;
import service.ScriptService;

public class InstaladorWorker extends SwingWorker<Void, String>{
	
    private List<EsquemaModel> lista;
    private String rutaCho;
    private ScriptService scriptService;
    private ScriptExecutor scriptExecutor;
    private ConexionService conexionService;
    private LogCallbackI log;

    public InstaladorWorker(List<EsquemaModel> lista, String rutaCho, ScriptService scriptService, ScriptExecutor scriptExecutor, ConexionService conexionService, LogCallbackI log) {
        this.lista = lista;
        this.rutaCho = rutaCho;
        this.scriptService = scriptService;
        this.scriptExecutor = scriptExecutor;
        this.conexionService = conexionService;
        this.log = log;
    }

    @Override
    protected Void doInBackground() {

        publish("Validando conexiones...");

        boolean ok = conexionService.validarConexiones(lista, log);

        if (!ok) {
            publish("Error en conexiones");
            return null;
        }

        //publish("Conexiones OK");

        int totalScripts = calcularTotalScripts();
        int ejecutados = 0;

        for (EsquemaModel esquema : lista) {

        	//Validar cancelacion en loops
        	if (isCancelled()) {
				publish("Proceso cancelado por el usuario.");
				return null;
			}
        	
            File installFile = new File(rutaCho,
                    "DBObjects/" + esquema.getServidor().toLowerCase() +
                    "/" + esquema.getEsquema() +
                    "/INSTALL_" + esquema.getEsquema() + ".sql");

            if (!installFile.exists()) {
                publish("No existe INSTALL: " + esquema.getEsquema());
                continue;
            }

            List<String> scripts = scriptService.leerArchivoInstall(installFile, log);

            for (String script : scripts) {

            	if (isCancelled()) {
            	    publish("Cancelado durante ejecución.");
            	    return null;
				}
            	
                String limpio = script.startsWith("\\") ? script.substring(1) : script;
                limpio = limpio.replace("/", "\\");

                File fileScript = new File(installFile.getParentFile(), limpio);

                if (!fileScript.exists()) {
                    publish("No existe: " + fileScript.getAbsolutePath());
                    continue;
                }

                ejecutados++;
                
                publish("Ejecutando (" + ejecutados + "/" + totalScripts + "): " + fileScript.getName());

                boolean okScript = scriptExecutor.ejecutarScript(fileScript, esquema, log);
                if (isCancelled()) {
                    publish("Cancelado después de script.");
                    return null;
				}

                int progress = (int) ((ejecutados * 100.0) / totalScripts);
                setProgress(progress);

                if (!okScript) {
                    publish("Error. Deteniendo ejecución.");
                    return null;
                }
            }
        }

        return null;
    }

    private int calcularTotalScripts() {
        int total = 0;

        for (EsquemaModel esquema : lista) {

            File installFile = new File(rutaCho,
                    "DBObjects/" + esquema.getServidor().toLowerCase() +
                    "/" + esquema.getEsquema() +
                    "/INSTALL_" + esquema.getEsquema() + ".sql");

            if (!installFile.exists()) continue;

            List<String> scripts = scriptService.leerArchivoInstall(installFile, log);
            total += scripts.size();
        }

        return total == 0 ? 1 : total;
    }

    @Override
    protected void process(List<String> chunks) {
        for (String msg : chunks) {
            log.log(msg);
        }
    }

    @Override
    protected void done() {
    	
    	if (isCancelled()) {
    	    log.log("Ejecucion cancelada por el ususario.");
    	    return;
		}
    	
        try {
            get();
            log.log("Instalación finalizada correctamente.");
        } catch (Exception e) {
            log.log("Error en ejecución: " + e.getMessage());
        }
    }
}
