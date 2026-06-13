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

 /*
ENTORNO DE DESAROLLO
Product Version: Apache NetBeans IDE 12.6
Java: 17.0.2; OpenJDK 64-Bit Server VM 17.0.2+8
Runtime: OpenJDK Runtime Environment 17.0.2+8
System: Windows 10 Enterprise LTSB 1607 running on amd64; Cp1252; es_ES (nb)
Builder: Apache Ant
 */
//se importan todas las clases necesarias para el proyecto.
package Main;

import Clases.*;
import Lexico.AnalizadorLexico;
import Semantico.AnalizadorSemantico;
import Utilidades.*;
import Sintactico.*;
import java.io.IOException;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Run {

    static Archivo archivoMingol;
    static Archivo archivoErrores;
    static Archivo archivoAlgol;

    //el programa arranca aqui
    //Main dirige el flujo principal del programa
    public static void main(String[] args) {

        System.out.println("[INICIANDO EL PROGRAMA]");

        /*
        [VARIABLES DEL METODO]
        o Args: Son los argumentos digitados por el usuario en el CMD
        o MINGOL_File: Guarda todos los datos relacionados al codigo fuente
        o ERRORES_File: Copia de MINGOL_File con los errores sintacticos encontrados
        o ALGOL_File: Copia de MINGOL_File con extencion adaptada para ag68.exe
         */
        archivoMingol = new Archivo();
        archivoErrores = new Archivo();
        archivoAlgol = new Archivo();

//-------------------------VALIDACION ARGUMENTOS-------------------------------//        
        System.out.println("\n\n[ARGUMENTOS]");

        //Se sale si no hay argumentos
        if (args.length == 0) {
            System.out.println("\nERROR: Digite el nombre del archivo al lado de"
                    + " MINGOL.jar");
            FORCE_EXIT();
        }

        //Se sale si hay mas de un argumento (o uso espacios en el nombre)
        if (args.length > 1) {
            System.out.println("\nERROR: Solo puede haber un argumento."
                    + " No digite espacios en el nombre del archivo.");
            FORCE_EXIT();
        }

        //Se sale si el argumento no es valido.
        System.out.println("\nValidando argumentos...");
        if (!validarARGS(args)) {
            System.out.println("\nERROR: Verifique los argumentos de su comando.");
            FORCE_EXIT();
        }
        System.out.println("\nArgumentos validos. (!)");

//-------------------------LECTURA DE .MINGOL---------------------------------//        
        System.out.println("\n\n[.MINGOL]");

        System.out.println("\nBuscando y validando archivo...");
        //Se intenta obtener el archivo desde los argumentos en CMD
        archivoMingol.setArchivo(Archivos.obtenerMingol(args));

        //Se sale si el archivo no existe o estaba vacio
        if (archivoMingol.getArchivo() == null) {
            FORCE_EXIT();
        }
        archivoMingol.setNombre(archivoMingol.getArchivo().getName());
        System.out.println("\nEl archivo existe y no esta vacio. (!)");

        System.out.println("\nLeyendo el archivo .MINGOL...");
        Archivos.extraerInformacion(archivoMingol);

//------------------------CREACION ERRORES.TXT--------------------------------//
        System.out.println("\n\n[ERRORES.TXT]");

        System.out.println("\nCreando archivo de errores...");
        archivoErrores.setArchivo(Archivos.crearArchivo(archivoMingol,
                "-errores.txt"));

        if (archivoErrores.getArchivo() == null) {
            FORCE_EXIT();
        }

        archivoErrores.setNombre(archivoErrores.getArchivo().getName());
        System.out.println("\nSe ha creado '-errores.txt'. (!)");

        System.out.println("\nCopiando informacion a Errores.txt...");
        Archivos.copiarDatos(archivoMingol, archivoErrores);

        System.out.println("\nAdjuntando numeros de lineas...");

        try {
            Archivos.adjuntarNumeroLineas(archivoErrores);
        } catch (IOException ex) {
            System.out.println("\nAlgo salio mal: " + ex);
        }

        System.out.println("\nLeyendo el archivo de errores...");
        Archivos.extraerInformacion(archivoErrores);

        //hacerTest(); //pruebas, ignorar.
        //---------------------------ANALISIS LEXICO----------------------------------//

        System.out.println("\n\n[INICIANDO BUSQUEDA DE ERRORES]");

        System.out.println("\n--------------------ANALISIS LEXICO-----------------------\n");

        System.out.println("Ejecutando analisis lexico...");
        AnalizadorLexico.run(archivoMingol);

//-------------------------------ANALISIS SINTACTICO--------------------------//
        System.out.println("\n--------------------ANALISIS SINTACTICO-----------------------\n");

        System.out.println("Ejecutando analisis sintactico...");
        AnalizadorSintactico.run(archivoMingol);

//-------------------------------ANALISIS SEMANTICO--------------------------//
        System.out.println("\n--------------------ANALISIS SEMANTICO-----------------------\n");

        System.out.println("Ejecutando analisis semantico...");
        AnalizadorSemantico.run(archivoMingol);

//-------------------------------IMPRIMIR TABLA------------------------------//
        //imprimir();
//---------------------------EJECUCION DE A68G.EXE-----------------------------//
        if (Utilidades.Errores.getAbsoluteErrors() != 0) {
            Utilidades.Errores.escribirTodosLosErrores();
        }

        if (Utilidades.Errores.numeroRealErrores == 0) //numero provisional
        {
            System.out.println("\n\n[COMPILANDO]");

            System.out.println("\nCreando archivo .A68...");

            archivoAlgol.setArchivo(Archivos.crearArchivo(archivoMingol,
                    ".a68"));
            if (archivoAlgol.getArchivo() == null) {
                FORCE_EXIT();
            }
            archivoAlgol.setNombre(archivoAlgol.getArchivo().getName());
            System.out.println("\nSe ha creado el '.a68'. (!)");

            System.out.println("\nCopiando informacion al .a68...");
            archivoAlgol.setDatos(archivoMingol.getDatos());
            Archivos.copiarDatos(archivoMingol, archivoAlgol);

            System.out.println("\nEjecutando a68g.exe...");
            try {
                EjecutarProceso.a68g(archivoAlgol);
            } catch (InterruptedException ex) {
                Logger.getLogger(Run.class.getName()).log(Level.SEVERE, null, ex);
            }

        } else {
            System.out.println("\nEl archivo " + archivoMingol.getNombre() + " contiene "
                    + Utilidades.Errores.numeroRealErrores
                    + " errores, debe corregirlos antes de compilar.");

            System.out.println("Consulte "
                    + archivoErrores.getArchivo().getName()
                    + " para mas informacion.");
        }

//---------------------------------FIN----------------------------------------//
        //Buen final del programa
        System.out.println("\nEl programa a finalizado satisfactoriamente.");
        FORCE_EXIT();
    }

    public static boolean validarARGS(String[] args) {
        boolean esValido = true;

        //Se define las reglas que deben ser evaluadas
        int[] vectorIDs = {0, 1, 2, 3, 4};

        //Se envian las reglas a ser evaluadas y se obtienen los resultados
        boolean[] resultadosObtenidos = Utilidades.Regex.checkVarios(args[0], vectorIDs);

        //Se recorre el vector de resultados
        for (int i = 0; i < vectorIDs.length; i++) {
            //si al menos uno de ellos es falso
            if (resultadosObtenidos[i] == false) {
                //entonces los argumentos no son validos
                esValido = false;
            }
        }

        return esValido;
    }

    public static void FORCE_EXIT() {
        System.out.println("\n[PROGRAMA FINALIZADO]");
        System.exit(0);
    }

    public static Archivo getArchivo(int id) {
        switch (id) {
            case 1:
                return archivoMingol;
            case 2:
                return archivoErrores;
            case 3:
                return archivoAlgol;
        }
        return null;
    }

    public static void imprimir() {
        
        if(archivoMingol.getTablaSimbolos() != null)
        {
            System.out.println("\nSe han hecho todos los analisis. "
                    + "\n¿Desea ver la tabla de simbolos? S/N");

            Scanner userInput = new Scanner(System.in);
            String respuesta;

            do {
                respuesta = userInput.nextLine();
                if (respuesta.matches("(S|s)")) {
                    archivoMingol.imprimirTablaSimbolos();
                } else if (respuesta.matches("(N|n)")) {
                    break;
                } else {
                    System.out.println("ERROR: Escriba S/N.");
                }
            } while (!respuesta.matches("(n|N|S|s)"));
        }
    }

    //Por favor ignorar este metodo
    //El estudiante solo lo utiliza para hacer pruebas
    public static void hacerTest() {
        boolean hacerTest = true;

        if (hacerTest == true) {
            /*
            //TEST DE ERRORES            
            Simbolo simbolo1 = new Simbolo();
            Simbolo simbolo2 = new Simbolo();
            Simbolo simbolo3 = new Simbolo();
            simbolo1.setPosicionLinea(2);
            simbolo2.setPosicionLinea(2);
            simbolo3.setPosicionLinea(2);
            simbolo1.setLexema("Soy el error Lexico");
            simbolo2.setLexema("Soy el error Sintactico");
            simbolo3.setLexema("Soy el error Semantico");

            Utilidades.Errores.crearErrorLexico(3, simbolo1);
            Utilidades.Errores.crearErrorSintactico(4, simbolo2);
            Utilidades.Errores.crearErrorSemantico(5, simbolo3);

            Utilidades.Errores.escribirTodosLosErrores();
            
            System.out.println("\n\n[TEST REALIZADO CORRECTAMENTE]");
            FORCE_EXIT();
             */
        }
        ;
    }

}


/*
«Copyright 2022 Dayron Antony Chaves Sandoval»

This file is part of ChavesDayron_Proyecto_3307.

ChavesDayron_Proyecto_3307 is open source software: you can redistribute it and/or modify it under the terms of the Apache 2.0 License as published by the Apache Foundation.

ChavesDayron_Proyecto_3307 is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the Apache 2.0 License for more details.

You should have received a copy of the Apache 2.0 License along with ChavesDayron_Proyecto_3307. If not, see <http://www.apache.org/licenses/LICENSE-2.0/>.
 */
