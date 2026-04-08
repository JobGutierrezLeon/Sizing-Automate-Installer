package model;

public class EsquemaModel {
	
	private String servidor;
	private String esquema;
	private String tipo;
	private String password;
	private String tns;
	
	public EsquemaModel (String servidor, String esquema, String tipo, String password){
		this.servidor = servidor;
		this.esquema = esquema;
		this.tipo = tipo;
		this.password = password;
	}

	public String getServidor() {
		return servidor;
	}

	public String getEsquema() {
		return esquema;
	}

	public String getTipo() {
		return tipo;
	}

	public String getPassword() {
		return password;
	}

	public String getTns() {
		return tns;
	}

	public void setTns(String tns) {
		this.tns = tns;
	}
	
	

}
