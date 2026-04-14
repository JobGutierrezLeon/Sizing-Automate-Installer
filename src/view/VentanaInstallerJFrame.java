package view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import model.EsquemaModel;
import service.ConexionService;
import service.ScriptExecutor;
import service.ScriptService;
import worker.InstaladorWorker;

public class VentanaInstallerJFrame extends JFrame{
	
	//Componentes globales
    private JTextField rutaField;
    
    private JComboBox<String> tipoCombo;
    private JComboBox<String> ambienteCombo;

    private JTable tablaEsquemas;
    
    private DefaultTableModel tableModel;

    private JTextArea logArea;
        
    private ConexionService conexionService = new ConexionService();
    
    private Map<String, String> tnsMap = new HashMap<>();	
    
    private ScriptService scriptService = new ScriptService();
    
    private ScriptExecutor scriptExecutor = new ScriptExecutor();
    
    private JProgressBar progressBar;
    
    private JLabel lblEstadoBar;
    
    private JButton btnEjecutar;
    
    //Boton detener
    private InstaladorWorker worker;
    
    private JButton btnDetener;
    
    public VentanaInstallerJFrame() {
    	
    	inicializarTNS();
    	
        setTitle("Instalador CHG");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
    	
        add(crearPanelConfiguracion(), BorderLayout.NORTH);
        add(crearPanelCentral(), BorderLayout.CENTER);
        add(crearPanelInferior(), BorderLayout.SOUTH);
          
    }

	private JPanel crearPanelConfiguracion() {
		
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Configuración"));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5,5,5,5);
        c.fill = GridBagConstraints.HORIZONTAL;

        // Ruta
        c.gridx = 0; c.gridy = 0;
        panel.add(new JLabel("Ruta CHO:"), c);

        rutaField = new JTextField();
        rutaField.setEditable(false);
        c.gridx = 1; c.weightx = 1;
        panel.add(rutaField, c);

        JButton btnSeleccionar = new JButton("Seleccionar");
        c.gridx = 2; c.weightx = 0;
        panel.add(btnSeleccionar, c);
        
        btnSeleccionar.addActionListener(e -> seleccionarCarpeta());

        // Tipo
        c.gridx = 0; c.gridy = 1;
        panel.add(new JLabel("Tipo:"), c);

        tipoCombo = new JComboBox<>(new String[]{"INSTALL", "ROLLBACK"});
        c.gridx = 1;
        panel.add(tipoCombo, c);

        // Ambiente
        c.gridx = 0; c.gridy = 2;
        panel.add(new JLabel("Ambiente:"), c);

        ambienteCombo = new JComboBox<>(new String[]{"DEV", "QA", "PRD"});
        c.gridx = 1;
        panel.add(ambienteCombo, c);

        return panel;
	}
	
	private void seleccionarCarpeta() {
		
		JFileChooser chooser = new JFileChooser();
		chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
		
		int result = chooser.showOpenDialog(this);
		
		if (result == JFileChooser.APPROVE_OPTION) {
			File carpeta = chooser.getSelectedFile();
			rutaField.setText(carpeta.getAbsolutePath());
			
			log("CHG seleccionado: " + carpeta.getName());
			
			cargarEsquemas(carpeta);
			
		}
		
	}

	private void cargarEsquemas(File rutaCho) {
		
	    tableModel.setRowCount(0); // limpiar tabla

	    File dbObjects = new File(rutaCho, "DBObjects");

	    if (!dbObjects.exists()) {
	        log("No existe carpeta DBObjects");
	        return;
	    }
	    
	    File[] servidores = dbObjects.listFiles();
	    
	    for (File servidor : servidores) {

	        if (!servidor.isDirectory()) continue;

	        File[] esquemas = servidor.listFiles();

	        if (esquemas == null) continue;

	        for (File esquemaFolder : esquemas) {

	            if (!esquemaFolder.isDirectory()) continue;

	            String nombreCarpeta = esquemaFolder.getName();

	            String esquemaReal = obtenerEsquemaReal(nombreCarpeta);
	            String tipo = obtenerTipo(nombreCarpeta);

	            agregarEsquema(
	                servidor.getName(),
	                esquemaReal,
	                tipo
	            );

	            log("Detectado: " + nombreCarpeta + " -> " + esquemaReal);
	        }
	    }
		
	}

	private String obtenerEsquemaReal(String nombre) {
	    String[] partes = nombre.trim().toUpperCase().split(" ");
	    return partes[partes.length - 1];
	}
	
	private String obtenerTipo(String nombre) {
	    if (nombre.toUpperCase().startsWith("HIGIENICOS")) {
	        return "HIGIENICOS";
	    }
	    return "NORMAL";
	}



	private JSplitPane crearPanelCentral() {
		
		//Tabla
        String[] columnas = {"Servidor", "Esquema", "Tipo", "Password"};
        tableModel = new DefaultTableModel(columnas, 0);

        tablaEsquemas = new JTable(tableModel);
        tablaEsquemas.getColumnModel().getColumn(3)
        .setCellRenderer(new DefaultTableCellRenderer() {
        	@Override
        	protected void setValue(Object value) {
        		if (value != null) {
                    setText("********");
                } else {
                    setText("");
                }
        	}
        });
        
        JScrollPane tablaScroll = new JScrollPane(tablaEsquemas);
        tablaScroll.setBorder(BorderFactory.createTitledBorder("Esquemas detectados"));

        //Logs
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createTitledBorder("Logs"));

        //Split
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tablaScroll, logScroll);
        split.setDividerLocation(250);

        return split;
	}
    
	private JPanel crearPanelInferior() {
		
		JPanel panel = new JPanel(new BorderLayout());

        JPanel botones = new JPanel();

        btnEjecutar = new JButton("Ejecutar");
        btnEjecutar.addActionListener(e -> iniciarEjecucion());
        
        JButton btnSimular = new JButton("Simular");
        
        
        btnDetener = new JButton("Detener");
        btnDetener.addActionListener(e -> detenerEjecucion());
        
        botones.add(btnEjecutar);
        botones.add(btnSimular);
        botones.add(btnDetener);

        
        
        progressBar = new JProgressBar(0,100);
        progressBar.setStringPainted(true);
        
        lblEstadoBar = new JLabel("Esperando ejecución...");
        
        JPanel barraPanel = new JPanel(new BorderLayout());
        barraPanel.add(lblEstadoBar, BorderLayout.WEST);
        barraPanel.add(progressBar, BorderLayout.CENTER);

        panel.add(botones, BorderLayout.NORTH);
        panel.add(progressBar, BorderLayout.SOUTH);

        return panel;
		
	}

	private void detenerEjecucion() {
		if(worker != null && !worker.isDone()) {
			log("Deteniendo ejecución...");
			worker.cancel(true);
			scriptExecutor.detenerProceso();
		}
	}

	private void iniciarEjecucion() {

	    if (tablaEsquemas.isEditing()) {
	        tablaEsquemas.getCellEditor().stopCellEditing();
	    }

	    List<EsquemaModel> lista = obtenerEsquemasDesdeTabla();

	    if (lista.isEmpty()) {
	        log("No hay esquemas válidos");
	        return;
	    }

	    btnEjecutar.setEnabled(false);
	    progressBar.setValue(0);
	    lblEstadoBar.setText("Iniciando...");

	    worker = new InstaladorWorker(
	        lista,
	        rutaField.getText(),
	        scriptService,
	        scriptExecutor,
	        conexionService,
	        this::log
	    );

	    worker.addPropertyChangeListener(evt -> {
	        if ("progress".equals(evt.getPropertyName())) {
	            int progress = (Integer) evt.getNewValue();
	            progressBar.setValue(progress);
	            lblEstadoBar.setText("Ejecutando... " + progress + "%");
	        }
	    });

	    worker.execute();
	}

	//Metodo para los logs 
    public void log(String mensaje) {    	
    	logArea.append(mensaje + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());

        System.out.println(mensaje);
    }
    
/*    private void ejecutarValidacion() {

        if (tablaEsquemas.isEditing()) {
            tablaEsquemas.getCellEditor().stopCellEditing();
        }

        List<EsquemaModel> lista = obtenerEsquemasDesdeTabla();

        boolean ok = conexionService.validarConexiones(lista, this::log);

        if (!ok) {
            log("Proceso detenido");
            return;
        }

        log("Conexiones OK");

        for (EsquemaModel esquema : lista) {

            File installFile = leerArchivoInstall(rutaField.getText(), esquema.getServidor(), esquema.getEsquema());

            if (!installFile.exists()) {
                log("No existe INSTALL para: " + esquema.getEsquema());
                continue;
            }

            List<String> scripts = scriptService.leerArchivoInstall(installFile, this::log);

            for (String script : scripts) {
            	
                String scriptLimpio = script.startsWith("\\") ? script.substring(1) : script;
                scriptLimpio = scriptLimpio.replace("/", "\\");
                
                File baseDir = installFile.getParentFile();
                
                File fileScript = new File(baseDir, scriptLimpio);

                if (!fileScript.exists()) {
                    log("No existe: " + fileScript.getAbsolutePath());
                    continue;
                }

                log("Encontrado: " + fileScript.getAbsolutePath());

                boolean okScript = scriptExecutor.ejecutarScript(fileScript, esquema, this::log);

                if (!okScript) {
                    log("Deteniendo ejecución por error");
                    return;
                }
            }
        }
    }
*/    
    private List<EsquemaModel> obtenerEsquemasDesdeTabla() {

        List<EsquemaModel> lista = new ArrayList<>();

        for (int i = 0; i < tableModel.getRowCount(); i++) {

            String servidor = (String) tableModel.getValueAt(i, 0);
            String esquema = (String) tableModel.getValueAt(i, 1);
            String tipo = (String) tableModel.getValueAt(i, 2);
            String password = (String) tableModel.getValueAt(i, 3);

            if (password == null || password.trim().isEmpty()) {
                log("Password vacío: " + esquema);
                continue;
            }

            EsquemaModel obj = new EsquemaModel(servidor, esquema, tipo, password);

            String ambiente = (String) ambienteCombo.getSelectedItem();
            String key = servidor + "_" + ambiente;

            obj.setTns(tnsMap.get(key));

            lista.add(obj);
        }

        return lista;
    }

    //Metodo para agregar filas
    public void agregarEsquema(String servidor, String esquema, String tipo) {
        tableModel.addRow(new Object[]{servidor, esquema, tipo, ""});
    }

	private void inicializarTNS() {
		
	    tnsMap.put("fciasdes_DEV", "oxfbdfciasd00.femcom.net:1535/FCIASDES.FEMCOM.NET");
	    tnsMap.put("fciasdes_QA", "oxfbdfciasq00.femcom.net:1535/FCIASQA.FEMCOM.NET");
	    tnsMap.put("fciasdes_PRD", "oxfbdfciasp00.femcom.net:1535/FCIASPRD.FEMCOM.NET");

	    tnsMap.put("fcpveprd_DEV", "172.26.174.72:1521/FCPVEDES.FEMCOM.NET");
	    tnsMap.put("fcpveprd_QA", "oxvfcias00.femcom.net:1535/FCPVEQA.FEMCOM.NET");
	    tnsMap.put("fcpveprd_PRD", "fcmdb2p00.femcom.net:1531/FCPVEPRD.FEMCOM.NET");
		
	}
	
	private File leerArchivoInstall(String rutaCho, String servidor, String esquema) {
		
		String servidorFinal = servidor.toLowerCase();
		
		File file = new File(rutaCho, "DBObjects/" + servidorFinal + "/" + esquema + "/INSTALL_" + esquema + ".sql");
		
		System.out.println("Buscando INSTALL en: " + file);
		System.out.println(esquema);
		System.out.println(file);
		return file;
	}
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new VentanaInstallerJFrame().setVisible(true);
        });
    }

}
