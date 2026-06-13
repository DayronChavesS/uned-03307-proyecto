/*
UNIVERSIDAD ESTATAL A DISTANCIA
VICERRECTORIA ACADÉMICA
ESCUELA DE CIENCIAS EXACTAS Y NATURALES
CARRERA DE INGENIERÍA INFORMÁTICA


ASIGNATURA: COMPILADORES
CÓDIGO: 03307

PROYECTO
MINGOL


GRUPO NO.5
PROFESORA ELLUANY FIORELLA CALVO ROJAS



DAYRON ANTONY CHAVES SANDOVAL
305240018

CENTRO UNIVERSITARIO DE TURRIALBA


FECHA DE ENTREGA
04 DE MAYO

PRIMER CUATRIMESTRE, 2022.
*/
package Utilidades;

import Clases.Archivo;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import static java.lang.Thread.sleep;
import java.util.Scanner;

public class EjecutarProceso {

    static Thread hiloLector;
    static Thread hiloError;
    static Thread hiloEscritor;
    static ProcessBuilder constructor;
    static Process proceso;
    static Scanner escaner;
    static OutputStream inputUsuario;
    static InputStream outputTerminal;
    static InputStream outputError;
    static BufferedReader lector;
    static BufferedReader error;
    static BufferedWriter escritor;

    public static void a68g(Archivo ALGOL_File) throws InterruptedException {
        /*
        [VARIABLES DEL METODO]
        o hiloLector: hilo encargado exclusivamente de leer la terminal.
        o hiloError: hilo encargado exclusivamente de leer los errores.
        o hiloEscritor: holo encargado exclusivamente de enviar los inputs del usuario al terminal.
        o constructor: Objeto encargado de configurar todos los parametros para crear el proceso.
        o proceso: Objeto que se encarga de ejecutar el comando para abrir a68g.exe
        o escanaer: captura el input del usuario para enviarlo "inputUsuario" y luego a proceso.
        o inputUsuario: Puente entre los inputs que recibe MINGOL.jar para enviarlos a a68g.exe
        o outputTerminal: Obtiene todo el output de a68g.exe y lo envia a MINGOL.jar para imprimirlo.
        o outputError: Obtiene todo el output de errores de a68g.exe y lo envia a MINGOL.jar para manejarlo.
        o lector: Objeto que lee el output de "Process" para imprimirlo en la terminal
        o escritor: Objeto que recibe informacion de escaner, y la escribe en inputUsuario para que sea enviada a a68g.exe
        o ruta_archivo: String que almacena la ruta del archivo .a68
        o ruta_compilador: String que almacena la ruta del compilador a68g.exe
         */

        String rutaArchivo;
        String rutaCompilador;

        //Se obtiene las rutas desde el objeto "Archivo" creado previamente
        rutaArchivo = ALGOL_File.getArchivo().getAbsolutePath();
        //Se asume que la ruta del compilador es la misma que la del archivo .a68
        //Se hace un remplazo en el string
        rutaCompilador = ALGOL_File.getArchivo().getAbsolutePath().replace(ALGOL_File.getArchivo().getName(), "a68g.exe");

        try {
            escaner = new Scanner(System.in);
            constructor = new ProcessBuilder(rutaCompilador, rutaArchivo);
            constructor.redirectErrorStream(true);
            proceso = constructor.start();

            inputUsuario = proceso.getOutputStream();
            outputTerminal = proceso.getInputStream();
            outputError = proceso.getErrorStream();

            lector = new BufferedReader(new InputStreamReader(outputTerminal));
            escritor = new BufferedWriter(new OutputStreamWriter(inputUsuario));
            error = new BufferedReader(new InputStreamReader(outputError));

            System.out.print("\n\n" + "Ejecutando: " + rutaCompilador + " " + rutaArchivo);
            System.out.println("\nEscriba \"exit\" para salir de a68g.exe");
            System.out.println("Si el programa se estanca, ingrese cualquier valor. \n\n");

            hiloLector = new Thread(() -> {
                String lineaLector;
                try {
                    while ((lineaLector = lector.readLine()) != null) {
                        System.out.println(lineaLector);
                    }
                } catch (IOException e) {
                    killThreads();
                }
            });

            hiloError = new Thread(() -> {
                try {
                    String lineaError;
                    while ((lineaError = error.readLine()) != null) {
                        System.out.println(lineaError);
                    }
                } catch (IOException e) {
                    killThreads();
                }
            });

            hiloEscritor = new Thread(() -> {
                String lineaEscritor = null;
                while (lineaEscritor != "exit") {
                    try {
                        lineaEscritor = escaner.nextLine();
                        escritor.write(lineaEscritor + "\n");
                        escritor.newLine();
                        escritor.flush();
                    } catch (IOException e) {
                        killThreads();
                    }
                }
            });

            hiloLector.start();
            hiloError.start();
            hiloEscritor.start();

            while (Thread.activeCount() > 1) {
                //se pone a dormir el hilo main hasta que los demas terminen
                //es decir, se escriba "exit" o ocurra una excepcion.
                Thread.sleep(1);
            }
        } catch (IOException e) {
            System.out.println("ERROR: " + e);

            System.out.println("\nPor favor copie el compilador de Algol en el "
                    + "directorio de MINGOL.jar y nombrelo 'a68g.exe'.");
            System.exit(0);
        }

    }

    public static void killThreads() {
        hiloLector.stop();
        hiloError.stop();
        hiloEscritor.stop();
    }

}

/*
 «Copyright 2022 Dayron Antony Chaves Sandoval»

This file is part of ChavesDayron_Proyecto_3307.

ChavesDayron_Proyecto_3307 is open source software: you can redistribute it and/or modify it under the terms of the Apache 2.0 License as published by the Apache Foundation.

ChavesDayron_Proyecto_3307 is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the Apache 2.0 License for more details.

You should have received a copy of the Apache 2.0 License along with ChavesDayron_Proyecto_3307. If not, see <http://www.apache.org/licenses/LICENSE-2.0/>.
*/
