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
package Semantico;

import Clases.Archivo;
import Clases.Simbolo;
import Utilidades.Tabla;
import java.util.ArrayList;

public class AnalizadorSemantico {

    public static void run(Archivo archivoMingol) {
        AnalizadorSemantico semantico = new AnalizadorSemantico();
        ArrayList<Simbolo> tablaSimbolos;

        tablaSimbolos = archivoMingol.getTablaSimbolos();
        semantico.analizarTabla(tablaSimbolos);
    }

    private void analizarTabla(ArrayList<Simbolo> tablaSimbolos) {
        validarAsignaciones(tablaSimbolos);
    }
    
    private void validarAsignaciones(ArrayList<Simbolo> tablaSimbolos) {

        System.out.println("\nValidando asignaciones...");

        //lista de ubicaciones de todas las asignaciones.
        ArrayList<Simbolo> listaAsignaciones = new ArrayList<>();
        //lista con los tipos de datos de la expresion de asignacion.
        ArrayList<String> listaTipoDato = new ArrayList<>();

        listaAsignaciones = Tabla.encontrarTodos(tablaSimbolos, "tipo", "Asignacion", 0, tablaSimbolos.size());
        String tipoDatoInicial = null;
        String tipoDatoAsignado = null;
        int indiceReal = -1;

        Simbolo[] contextoSimbolo = null;
        Simbolo simboloAnterior = null;
        Simbolo simboloActual = null;
        Simbolo simboloSiguiente = null;
        Simbolo simboloFinal = null;

        for (int iterador1 = 0; iterador1 < listaAsignaciones.size(); iterador1++) {
            listaTipoDato.clear();//Cada ciclo se reinicia la lista de tipos de datos
            indiceReal = tablaSimbolos.indexOf(listaAsignaciones.get(iterador1));
            contextoSimbolo = Tabla.getContextoSimbolo(tablaSimbolos, indiceReal);
            simboloAnterior = contextoSimbolo[0];
            simboloActual = contextoSimbolo[1];
            simboloSiguiente = contextoSimbolo[2];

            //PASO 1: Se intenta determinar el final de la asignacion.
            int finalExpresion = Tabla.iterarHaciaAdelanteHastaQue(tablaSimbolos, (indiceReal + 1), "tipo", "\\w+\\b(?<!\\bIdentificador|Algol|Literal|Entero|Decimal|Agrupacion|Aritmetico)");
            simboloFinal = Tabla.getSimbolo(tablaSimbolos, finalExpresion);
            //se valida el limite encontrado
            if (!simboloFinal.getToken().matches("(;|FI|OD|END|ELSE)")) {
                if (!Tabla.getSimbolo(tablaSimbolos, (finalExpresion + 1)).getToken().matches(";")) {
                    Utilidades.Errores.crearErrorSemantico(2, contextoSimbolo[0]);
                }
            }

            //PASO 2: Se intenta obtener los tipos de datos involucrados en la asignacion.
            for (int iterador2 = (indiceReal - 1); iterador2 <= finalExpresion; iterador2++) {
                Simbolo simboloAsignado = Tabla.getSimbolo(tablaSimbolos, iterador2);

                switch (simboloAsignado.getTipo()) {

                    case "Entero" -> {
                        tipoDatoAsignado = "INT";
                        listaTipoDato.add(tipoDatoAsignado);
                    }
                    case "Decimal" -> {
                        tipoDatoAsignado = "REAL";
                        listaTipoDato.add(tipoDatoAsignado);
                    }
                    case "Literal" -> {
                        tipoDatoAsignado = "CHAR";
                        listaTipoDato.add(tipoDatoAsignado);
                    }
                    case "Identificador" -> {
                        if (simboloAsignado.getVariable() != null && simboloAsignado.getVariable().isVarDeclarada() == true) {
                            tipoDatoAsignado = simboloAsignado.getVariable().getVarTipoDeDato();
                            listaTipoDato.add(tipoDatoAsignado);
                        } else {
                            Utilidades.Errores.crearErrorSemantico(39, simboloAsignado);
                        }
                    }
                    default -> {
                        //estos son los unicos otros tipos de simbolos permitidos en la expresion
                        //si se encuentra cualquier otra cosa: ERROR.
                        if (!simboloAsignado.getTipo().matches("(Asignacion|Algol|Agrupacion|Aritmetico|Puntuacion)")) {
                            Utilidades.Errores.crearErrorSemantico(40, simboloAsignado);
                        }
                    }

                }

            }

            //PASO 3: Se valida que el tipo de dato inicial sea compatible con los asignados.
            for (int iterador3 = 0; iterador3 < listaTipoDato.size(); iterador3++) {

                //el primer tipo de dato manda
                if (iterador3 == 0) {
                    tipoDatoInicial = listaTipoDato.get(iterador3);
                }
                tipoDatoAsignado = listaTipoDato.get(iterador3);

                switch (tipoDatoAsignado) {
                    case "CHAR" -> {
                        if (tipoDatoInicial.matches("INT")) {
                            Utilidades.Errores.crearErrorSemantico(41, simboloActual);
                        } else if (tipoDatoInicial.matches("REAL")) {
                            Utilidades.Errores.crearErrorSemantico(94, simboloActual);
                        }
                    }
                    case "INT" -> {
                        if (!tipoDatoInicial.matches("INT|REAL")) {
                            Utilidades.Errores.crearErrorSemantico(96, simboloActual);
                        }
                    }
                    case "REAL" -> {
                        if (!tipoDatoInicial.matches("INT|REAL")) {
                            Utilidades.Errores.crearErrorSemantico(95, simboloActual);
                        }
                    }

                }

            }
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
