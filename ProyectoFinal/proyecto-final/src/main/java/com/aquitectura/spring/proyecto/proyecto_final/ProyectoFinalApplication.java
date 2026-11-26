package com.aquitectura.spring.proyecto.proyecto_final;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal de arranque de la aplicación Spring Boot del Sistema Gestor de Empleados.
 *
 * <p><b>Componente:</b> Módulo principal / Arranque de la aplicación.</p>
 * <p><b>Descripción:</b> Configura automáticamente el contexto de Spring, el escaneo de
 * componentes ({@code controllers}, {@code models}, {@code repositories}), el servidor embebido
 * en el puerto {@code 9525} (definido en {@code application.properties}) y la conexión JPA/MySQL.</p>
 *
 * @author Reza Islas Mia Valentina
 * @author Rivera Manzanero Alessandra Anelisse
 * @author Sánchez Sánchez Cristian Uriel
 * 
 * @version 1.0
 */
@SpringBootApplication
public class ProyectoFinalApplication {

	/**
	 * Constructor por defecto de la clase principal de la aplicación
	 */
	public ProyectoFinalApplication() {
	}

	/**
	 * Punto de entrada principal de la JVM para iniciar la aplicación
	 *
	 * <p><b>Servicio implementado:</b> Inicialización del contenedor de Spring Boot mediante
	 * {@link SpringApplication#run(Class, String...)}.</p>
	 *
	 * @param args arreglo de argumentos de línea de comandos recibidos al ejecutar la aplicación
	 */
	public static void main(String[] args) {
		SpringApplication.run(ProyectoFinalApplication.class, args);
	}

}
