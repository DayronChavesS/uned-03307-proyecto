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
import Clases.Errors;
import Clases.Simbolo;
import Main.Run;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Errores {

    //En un intento de respetar el orden de los errores, se crean cuatro listas diferentes.
    public static ArrayList<Errors> listaErroresLexicos = new ArrayList<>();
    public static ArrayList<Errors> listaErroresSemanticos = new ArrayList<>();
    public static ArrayList<Errors> listaErroresSintacticos = new ArrayList<>();
    public static ArrayList<Errors> listaErroresCompleta = new ArrayList<>();
    public static int numeroRealErrores;
    public static int tipoError;

    //Calcula el total de errores, advertencias incluidas.
    public static int getAbsoluteErrors() {
        int totalErrores = 0;

        totalErrores = totalErrores + Utilidades.Errores.listaErroresLexicos.size();
        totalErrores = totalErrores + Utilidades.Errores.listaErroresSintacticos.size();
        totalErrores = totalErrores + Utilidades.Errores.listaErroresSemanticos.size();

        return totalErrores;
    }

    public static void crearErrorLexico(int id, Simbolo culpable) {
        tipoError = 1;
        Errors error = new Errors(id);
        error.setLexema(culpable.getToken());
        error.setUbicacion(culpable.getPosicionLinea());
        añadirError(error);
    }

    //sobrecarga para errores sin lexemas culpables
    //notese que parametros son diferentes
    public static void crearErrorLexico(int id, int ubicacion) {
        tipoError = 1;
        Errors error = new Errors(id);
        error.setUbicacion(ubicacion);
        añadirError(error);
    }

    public static void crearErrorSintactico(int id, Simbolo culpable) {
        tipoError = 2;
        Errors error = new Errors(id);
        error.setLexema(culpable.getToken());
        error.setUbicacion(culpable.getPosicionLinea());
        añadirError(error);
    }

    //SOBRECARGA
    public static void crearErrorSintactico(int id, int ubicacion) {
        tipoError = 2;
        Errors error = new Errors(id);
        error.setUbicacion(ubicacion);
        añadirError(error);
    }

    public static void crearErrorSemantico(int id, Simbolo culpable) {
        tipoError = 3;
        Errors error = new Errors(id);
        error.setLexema(culpable.getToken());
        error.setUbicacion(culpable.getPosicionLinea());
        añadirError(error);
    }

    //SOBRECARGA
    public static void crearErrorSemantico(int id, int ubicacion) {
        tipoError = 3;
        Errors error = new Errors(id);
        error.setUbicacion(ubicacion);
        añadirError(error);
    }

    //metodo para añadir un error a una lista, dependiendo de su tipo.
    public static void añadirError(Errors elError) {
        switch (tipoError) {
            case 1:
                listaErroresLexicos.add(elError);
                break;
            case 2:
                listaErroresSintacticos.add(elError);
                break;
            case 3:
                listaErroresSemanticos.add(elError);
                break;
        }

        //no se aumenta el numero de errores si es advertencia
        if (elError.getId() != 14) {
            numeroRealErrores++;
        }
    }

    public static void crearListaErroresCompleta() {
        //se ordenan las tres listas con base en la ubicacion de todos los errores
        Collections.sort(listaErroresLexicos);
        Collections.sort(listaErroresSintacticos);
        Collections.sort(listaErroresSemanticos);

        //Se unen las tres listas en una sola
        //Se realiza en el orden esperado: Lexico -> Sintactico -> Semantico
        listaErroresCompleta.addAll(listaErroresLexicos);
        listaErroresCompleta.addAll(listaErroresSintacticos);
        listaErroresCompleta.addAll(listaErroresSemanticos);

        //Se ordena una vez mas para alinear las ubicaciones
        Collections.sort(listaErroresCompleta);
    }

    //recorre la lista completa de errores y los envia a escribir a -errores.txt uno por uno.
    public static void escribirTodosLosErrores() {
        crearListaErroresCompleta();

        for (int i = 0; i < listaErroresCompleta.size(); i++) {
            escribirUnError(listaErroresCompleta.get(i));
            actualizarPosicionErrores(listaErroresCompleta.size(), i);
        }
    }

    public static void escribirUnError(Errors elError) {
        int contador;
        Path inputFile;
        List<String> lines;
        int LineNumber;
        int ErrorLine;
        Archivo ERRORES_File;

        ERRORES_File = Run.getArchivo(2);
        inputFile = ERRORES_File.getArchivo().toPath();
        LineNumber = 0;
        contador = 0;
        ErrorLine = elError.getUbicacion();

        try {
            lines = Files.readAllLines(inputFile);

            //Si la ubicacion del error esta justo al final del documento
            //Es necesario hacer espacio para el error primero
            if (ErrorLine >= lines.size()) {

                String añadirMasLineas = "\r\n\r\n";
                //Se abre un escritor en modo adjuntar
                FileWriter escritor = new FileWriter(ERRORES_File.getArchivo(), true);
                //Se escriben las lineas al final
                escritor.write(añadirMasLineas);
                escritor.close();

                //actualizar los datos
                lines = Files.readAllLines(inputFile);
            }

            //se abre un escritor en modo sobreescribir
            FileWriter escritor = new FileWriter(ERRORES_File.getArchivo(), false);
            //se recorren todas las lineas
            for (String line : lines) {
                //si la linea es la del error, se escribe
                if (LineNumber == ErrorLine) {
                    escritor.write("\r\n" + elError.toString());
                }
                //si no se aumenta el iterador
                LineNumber++;
                if (contador != 0) {
                    line = "\r\n" + line;
                }
                //se escribe la linea normal
                escritor.write(line);
                contador++;
            }
            //al final se cierra el escritor
            int b = 2;
            escritor.close();
            int a = 1;
        } catch (Exception ex) {
            System.out.println("ERROR: " + ex);
        }
    }

    //cada vez que se escribe un error, la posicion de los demas errores cambia (+1)
    //este metodo maneja esa problematica
    public static void actualizarPosicionErrores(int TamanoLista, int PosicionLista) {
        for (int i = PosicionLista; i < TamanoLista; i++) {
            int ubicacion_anterior = listaErroresCompleta.get(i).getUbicacion();
            int ubicacion_nueva = ubicacion_anterior + 1;
            listaErroresCompleta.get(i).setUbicacion(ubicacion_nueva);
        }
    }
}

/*
 «Copyright 2022 Dayron Antony Chaves Sandoval»

This file is part of ChavesDayron_Proyecto_3307.

ChavesDayron_Proyecto_3307 is open source software: you can redistribute it and/or modify it under the terms of the Apache 2.0 License as published by the Apache Foundation.

ChavesDayron_Proyecto_3307 is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the Apache 2.0 License for more details.

You should have received a copy of the Apache 2.0 License along with ChavesDayron_Proyecto_3307. If not, see <http://www.apache.org/licenses/LICENSE-2.0/>.
 */
