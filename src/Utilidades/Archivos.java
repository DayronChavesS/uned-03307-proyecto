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

import Clases.*;
import Main.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.Writer;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Archivos {

    //Permitir ejecucion dinamica
    public static File obtenerMingol(String[] args) {

        //se obtiene la ruta desde donde se ejecuta el JAR
        String rutaArchivo = Paths.get("").toAbsolutePath().toString();

        //se verifica si hay que adjuntar el ".MINGOL"
        if (!Utilidades.Regex.checkUno(args[0], 5)) {
            args[0] = args[0] + ".MINGOL";
        }

        //se adjunta el supuesto nombre del archivo
        rutaArchivo = rutaArchivo + "\\" + args[0];

        System.out.println("\nSe esta buscando en esta ruta: " + rutaArchivo);

        //se crea un archivo con base en esta ruta
        File file = new File(rutaArchivo);

        if (Archivos.archivoExiste(file) && !Archivos.archivoVacio(file)) {
            return file;
        } else {
            return null;
        }

    }

    //se verifica que ya exista el archivo
    public static Boolean archivoExiste(File file) {

        if (file.isFile() && file.exists()) {
            return true;
        } else {
            System.out.println("\nERROR: No se pudo encontrar el archivo indicado dentro de los argumentos");
            return false;
        }
    }

    //determina si el archivo esta vacio
    public static Boolean archivoVacio(File file) {

        if (file.length() == 0) {
            System.out.println("\nERROR: Este archivo esta vacio, por favor escriba codigo fuente en ALGOL en el.");
            return true;

        } else {
            return false;
        }

    }

    public static File crearArchivo(Archivo archivoMingol, String nuevoSufijo) {

        File archivoNuevo;
        //nombre + -errores.txt
        String nombre = archivoMingol.getArchivo().getName(); //se obtiene el nombre original
        nombre = nombre.split("\\.", 2)[0]; //se remueve todo despues del punto
        nombre = nombre + nuevoSufijo; //se añade el nuevo sufijo

        archivoNuevo = new File(nombre);

        try {
            archivoNuevo.createNewFile();
            return archivoNuevo;
        } catch (IOException ex) {
            System.out.println("\nERROR: " + ex);
            return null;
        }

    }

    //metodo que lee TODO el archivo.
    //se usa para crear el archivo de errores
    public static void extraerInformacion(Archivo elArchivo) {
        //variables de la funcion
        byte[] byteArray = null;
        FileInputStream extractor;
        String datos;

        try {
            //creamos un vector de tamaño adecuado para guardar la informacion del archivo en disco duro que esta en forma de bytes
            byteArray = new byte[(int) elArchivo.getArchivo().length()];
            //obtenemos la informacion del archivo
            extractor = new FileInputStream(elArchivo.getArchivo());
            //interpretamos la informacion en el archivo
            extractor.read(byteArray);
        } catch (IOException ex) {
            System.out.println("\nERROR: " + ex);
        }

        //convertimos los datos obtenidos a string
        datos = new String(byteArray);

        //guardamos la informacion
        elArchivo.setDatos(datos);
    }

    //se procede a leer el archivo linea a linea
    //cada linea se guarda en un ArrayList para posterior analisis
    public static ArrayList<String> leerLineaPorLinea(Archivo archivoMingol, ArrayList<String> listaLineas) {
        System.out.println("\nLeyendo archivo linea a linea...");

        try {
            Scanner escaner = new Scanner(archivoMingol.getArchivo());
            escaner.useDelimiter(System.getProperty("line.separator"));
            while (escaner.hasNext()) {
                listaLineas.add(escaner.nextLine());
            }

        } catch (FileNotFoundException ex) {
            System.out.println("\nAlgo no salio bien aqui: " + ex);
        }

        return listaLineas;
    }

    public static void copiarDatos(Archivo origen, Archivo destino) {

        Writer escritor;

        try {
            escritor = new FileWriter(destino.getArchivo().getAbsolutePath());
            //se escribe la informacion
            escritor.write(origen.getDatos());
            //se cierra y se limpia el canal para no transmitir mas informacion al disco duro
            escritor.close();
        } catch (IOException ex) {
            System.out.println("\nAlgo no salio bien aqui: " + ex);
        }
    }

    public static void adjuntarNumeroLineas(Archivo elArchivo) throws IOException {

        Path inputFile;
        Charset charset;
        List<String> lines;
        int numeroLinea;

        inputFile = elArchivo.getArchivo().toPath();
        charset = Charset.defaultCharset();
        lines = Files.readAllLines(inputFile, charset);
        numeroLinea = 0;

        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(inputFile,
                charset,
                StandardOpenOption.TRUNCATE_EXISTING))) {
            for (String line : lines) {
                numeroLinea++;
                if (numeroLinea > 99999) {
                    System.out.println("\nERROR: Cantidad ilegal de lineas de codigo fuente. Saliendo...");
                    System.exit(0);
                }
                out.printf("%05d    %s%n", numeroLinea, line);
            }
            out.close();
        }
    }

    public static List<String> leerTodasLasLineas(Archivo elArchivo) throws IOException {
        Path inputFile;
        Charset charset;
        inputFile = elArchivo.getArchivo().toPath();
        charset = Charset.defaultCharset();
        List<String> lines;
        lines = Files.readAllLines(inputFile, charset);

        return lines;
    }
}

/*
 «Copyright 2022 Dayron Antony Chaves Sandoval»

This file is part of ChavesDayron_Proyecto_3307.

ChavesDayron_Proyecto_3307 is open source software: you can redistribute it and/or modify it under the terms of the Apache 2.0 License as published by the Apache Foundation.

ChavesDayron_Proyecto_3307 is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the Apache 2.0 License for more details.

You should have received a copy of the Apache 2.0 License along with ChavesDayron_Proyecto_3307. If not, see <http://www.apache.org/licenses/LICENSE-2.0/>.
*/
