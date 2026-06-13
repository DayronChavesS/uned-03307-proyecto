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

import Clases.Diccionario;
import Clases.Simbolo;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/*
    Contiene todas las operaciones que se realizan normalmente
    sobre la tabla de simbolos. Usada frecuemente por los tres
    analizadores del compilador de MINGOL.
 */
public class Tabla {

    //metodo para obtener un simbolo de la tabla
    public static Simbolo getSimbolo(ArrayList<Simbolo> tablaSimbolos, int posicionSimbolo) {
        int tamañoTabla;
        Simbolo simbolo;

        tamañoTabla = tablaSimbolos.size();

        if (posicionSimbolo < tamañoTabla && posicionSimbolo > -1) {
            simbolo = tablaSimbolos.get(posicionSimbolo);
            return simbolo;
        }

        return null; //si simbolo esta fuera de los limites de la tabla se retorna nulo
    }

    //Con base en un simbolo, devuelve el siguiente o el anterior a el.
    //con base en dos ubicaciones, devuelve una parte especifica de la tabla de simbolos.
    public static ArrayList<Simbolo> getSimbolosDesdeHasta(ArrayList<Simbolo> tablaSimbolos, int inicio, int fin) {
        ArrayList<Simbolo> laSolicitud = new ArrayList<>();

        for (int iterador = inicio; iterador <= fin; iterador++) {
            laSolicitud.add(tablaSimbolos.get(iterador));
        }

        return laSolicitud;
    }

    //metodo para crear contexto que rodea un simbolo (crear los centinelas)
    public static Simbolo[] getContextoSimbolo(ArrayList<Simbolo> tablaSimbolos, int posSimboloActual) {
        Simbolo simboloActual;
        Simbolo simboloAnterior;
        Simbolo simboloSiguiente;

        simboloActual = null;
        simboloAnterior = null;
        simboloSiguiente = null;

        simboloActual = getSimbolo(tablaSimbolos, posSimboloActual);

        if (!(simboloActual == null)) {
            simboloAnterior = getSimbolo(tablaSimbolos, (posSimboloActual - 1));
            simboloSiguiente = getSimbolo(tablaSimbolos, (posSimboloActual + 1));
        }

        Simbolo[] arregloSimbolos = {simboloAnterior, simboloActual, simboloSiguiente};

        return arregloSimbolos;
    }

    //metodo para avanzar +1 o -1 en el contexto.
    public static Simbolo[] iterarContextoSimbolo(ArrayList<Simbolo> tablaSimbolos, int posSimboloActual, int modo) {
        Simbolo[] simbolos = null;

        if (modo == 1) {
            simbolos = getContextoSimbolo(tablaSimbolos, posSimboloActual + 1);
        }
        if (modo == -1) {
            simbolos = getContextoSimbolo(tablaSimbolos, posSimboloActual - 1);
        }

        if ((simbolos[0] == null) && (simbolos[1] == null) && (simbolos[2] == null)) {
            return null;
        }

        return simbolos;

    }

    //retorna el numero de veces que aparece el dato solicitado
    public static int getNumeroSimbolos(ArrayList<Simbolo> tablaSimbolos, String modo, String elPatron, int posInicio, int posFin) {
        int contador = 0;

        Simbolo simboloActual;
        for (int iterador = posInicio; iterador != posFin; iterador++) {
            simboloActual = getSimbolo(tablaSimbolos, iterador);

            switch (modo) {
                case "Id" -> {
                    if (simboloActual.getId() == Integer.valueOf(elPatron)) {
                        contador++;
                    }
                }
                case "tipo" -> {
                    if (simboloActual.getTipo().matches(elPatron)) {
                        contador++;
                    }
                }
                case "lexema" -> {
                    if (simboloActual.getToken().matches(elPatron)) {
                        contador++;
                    }
                }
                case "posicionLinea" -> {
                    if (simboloActual.getPosicionLinea() == Integer.valueOf(elPatron)) {
                        contador++;
                    }
                }
                case "posicionColumna" -> {
                    if (simboloActual.getPosicionColumna() == Integer.valueOf(elPatron)) {
                        contador++;
                    }
                }
                case "varDeclarada" -> {
                    if (simboloActual.getVariable() != null) {
                        if (Boolean.valueOf(elPatron) == true) {
                            if (simboloActual.getVariable().isVarDeclarada() == true) {
                                contador++;
                            }
                        }
                        if (Boolean.valueOf(elPatron) == false) {
                            if (simboloActual.getVariable().isVarDeclarada() == false) {
                                contador++;
                            }
                        }
                    }
                }
                case "varTipoDato" -> {
                    if (simboloActual.getVariable() != null) {
                        if (simboloActual.getVariable().getVarTipoDeDato().matches(elPatron)) {
                            contador++;
                        }
                    }
                }
                case "varValor" -> {
                    if (simboloActual.getVariable() != null) {
                        if (simboloActual.getVariable().getVarValor() == Integer.valueOf(elPatron)) {
                            contador++;
                        }
                    }
                }
            }
        }

        return contador;
    }

    public static ArrayList<Simbolo> buscarComandosAntesDe(ArrayList<Simbolo> tablaSimbolos, Simbolo simboloEje) {
        int iterador;
        ArrayList<Simbolo> comandosAntesDe = new ArrayList<>();

        for (iterador = (tablaSimbolos.indexOf(simboloEje) - 1); iterador > -1; iterador--) {
            comandosAntesDe.add(tablaSimbolos.get(iterador));
        }

        return comandosAntesDe;
    }

    public static ArrayList<Simbolo> buscarComandosDespuesDe(ArrayList<Simbolo> tablaSimbolos, Simbolo simboloEje) {
        int iterador;
        ArrayList<Simbolo> comandosDespuesDe = new ArrayList<>();

        for (iterador = (tablaSimbolos.indexOf(simboloEje) + 1); iterador < tablaSimbolos.size(); iterador++) {
            comandosDespuesDe.add(tablaSimbolos.get(iterador));
        }

        return comandosDespuesDe;
    }

    //metodo para avanzar por toda la tabla hasta algun limite
    public static int iterarHaciaAdelanteHastaQue(ArrayList<Simbolo> tablaSimbolos, int posicionInicio, String modo, String limite) {
        Simbolo simboloActual;
        int ubicacionDatoSolicitado;
        int tamañoTabla;

        tamañoTabla = tablaSimbolos.size();

        for (ubicacionDatoSolicitado = posicionInicio; ubicacionDatoSolicitado != tamañoTabla; ubicacionDatoSolicitado++) {
            simboloActual = getSimbolo(tablaSimbolos, ubicacionDatoSolicitado);

            try {
                switch (modo) {
                    case "Id" -> {
                        if (simboloActual.getId() == Integer.valueOf(limite)) {
                            return ubicacionDatoSolicitado;
                        }
                    }
                    case "tipo" -> {
                        if (simboloActual.getTipo().matches(limite)) {
                            return ubicacionDatoSolicitado;
                        }
                    }
                    case "lexema" -> {
                        if (simboloActual.getToken().matches(limite)) {
                            return ubicacionDatoSolicitado;
                        }
                    }
                    case "posicionLinea" -> {
                        if (simboloActual.getPosicionLinea() == Integer.valueOf(limite)) {
                            return ubicacionDatoSolicitado;
                        }
                    }
                    case "posicionColumna" -> {
                        if (simboloActual.getPosicionColumna() == Integer.valueOf(limite)) {
                            return ubicacionDatoSolicitado;
                        }
                    }
                    case "varDeclarada" -> {
                        if (Boolean.valueOf(limite)) {
                            if (simboloActual.getVariable().isVarDeclarada()) {
                                return ubicacionDatoSolicitado;
                            }

                        } else if (!Boolean.valueOf(limite)) {
                            if (!simboloActual.getVariable().isVarDeclarada()) {
                                return ubicacionDatoSolicitado;
                            }
                        }
                    }
                    case "varTipoDato" -> {
                        if (simboloActual.getVariable().getVarTipoDeDato().matches(limite)) {
                            return ubicacionDatoSolicitado;
                        }
                    }
                    case "varValor" -> {
                        if (simboloActual.getVariable().getVarValor() == Integer.valueOf(limite)) {
                            return ubicacionDatoSolicitado;
                        }
                    }
                }
            } catch (Exception e) {
                continue;
            }
        }
        return -1; //si no encuentra nada retorna -1
    }

    //metodo para retroceder por toda la tabla hasta algun limite
    public static int iterarHaciaAtrasHastaQue(ArrayList<Simbolo> tablaSimbolos, int posicionInicio, String modo, String limite) {
        Simbolo simboloActual;
        int ubicacionDatoSolicitado;

        for (ubicacionDatoSolicitado = posicionInicio; ubicacionDatoSolicitado != -1; ubicacionDatoSolicitado--) {
            simboloActual = getSimbolo(tablaSimbolos, ubicacionDatoSolicitado);

            try {
                switch (modo) {
                    case "Id" -> {
                        if (simboloActual.getId() == Integer.valueOf(limite)) {
                            return ubicacionDatoSolicitado;
                        }
                    }
                    case "tipo" -> {
                        if (simboloActual.getTipo().matches(limite)) {
                            return ubicacionDatoSolicitado;
                        }
                    }
                    case "lexema" -> {
                        if (simboloActual.getToken().matches(limite)) {
                            return ubicacionDatoSolicitado;
                        }
                    }
                    case "posicionLinea" -> {
                        if (simboloActual.getPosicionLinea() == Integer.valueOf(limite)) {
                            return ubicacionDatoSolicitado;
                        }
                    }
                    case "posicionColumna" -> {
                        if (simboloActual.getPosicionColumna() == Integer.valueOf(limite)) {
                            return ubicacionDatoSolicitado;
                        }
                    }
                    case "varDeclarada" -> {
                        if (Boolean.valueOf(limite)) {
                            if (simboloActual.getVariable().isVarDeclarada()) {
                                return ubicacionDatoSolicitado;
                            }

                        } else if (!Boolean.valueOf(limite)) {
                            if (!simboloActual.getVariable().isVarDeclarada()) {
                                return ubicacionDatoSolicitado;
                            }
                        }
                    }
                    case "varTipoDato" -> {
                        if (simboloActual.getVariable().getVarTipoDeDato().matches(limite)) {
                            return ubicacionDatoSolicitado;
                        }
                    }
                    case "varValor" -> {
                        if (simboloActual.getVariable().getVarValor() == Integer.valueOf(limite)) {
                            return ubicacionDatoSolicitado;
                        }
                    }
                }
            } catch (Exception e) {
                continue;
            }
        }
        return -1; //si no encuentra nada retorna -1
    }

    public static int[] buscarDesdeHasta(ArrayList<Simbolo> tablaSimbolos, int posInicio, int posFin, String ptrnInicio, String ptrnFin) {
        int iterador1;
        int iterador2;
        int limiteIterador;
        Simbolo[] simbolos;
        Simbolo simboloActual;

        iterador1 = 0;
        iterador2 = 0;
        simbolos = null;
        simboloActual = null;

        String patronInicio;
        String patronFin;
        int ubicacionPatron[] = {0, 0, 1}; //Posicion Inicio, Posicion Fin, Tiene Fin?
        int lineaDelInicio;
        limiteIterador = posFin;
        patronInicio = ptrnInicio;
        patronFin = ptrnFin;

        //CICLO 1: BUSQUEDA PATRON INICIO
        for (iterador1 = posInicio; iterador1 <= limiteIterador; iterador1++) {
            //si no se encontro nada, retorna nulo
            if (iterador1 == limiteIterador) {
                return null;
            }

            simbolos = getContextoSimbolo(tablaSimbolos, iterador1);
            simboloActual = simbolos[1];

            //si se encuentra patron de inicio
            if (simboloActual.getToken().matches(patronInicio)) {
                ubicacionPatron[0] = iterador1;
                lineaDelInicio = simboloActual.getPosicionLinea();

                //CICLO 2: BUSQUEDA PATRON FIN
                for (iterador2 = iterador1 + 1; iterador2 <= limiteIterador; iterador2++) {

                    //si no se encontro limite final, se deja en iterador 2.
                    //mas una señal que indica el suceso
                    if (iterador2 == limiteIterador) {
                        ubicacionPatron[1] = iterador2;
                        ubicacionPatron[2] = 0;
                        return ubicacionPatron;
                    }

                    iterador1 = iterador2;
                    simbolos = getContextoSimbolo(tablaSimbolos, iterador2);
                    simboloActual = simbolos[1];

                    //EXCEPCION ESPECIAL PARA LITERALES
                    if (patronFin.equals("\"")) {
                        //SI NO ENCUENTRA EL LIMITE EN LA MISMA LINEA, ROMPE.
                        if (simboloActual.getPosicionLinea() != lineaDelInicio) {
                            ubicacionPatron[1] = iterador2 - 1;
                            ubicacionPatron[2] = 0;
                            return ubicacionPatron;
                        }
                    }

                    //si se encuentra el patron de fin
                    if (simboloActual.getToken().matches(patronFin)) {
                        //se añade a la lista
                        ubicacionPatron[1] = iterador2;
                        return ubicacionPatron;
                    }
                }
            }
        }

        return ubicacionPatron;
    }

    //metodo que devuelve todas las ubicaciones de una parte especifica del codigo fuente, de acuerdo con limites dados
    public static ArrayList<int[]> listarTodasLasUbicacionesDe(ArrayList<Simbolo> tablaSimbolos, String modo, int posInicio, int posFin) {
        int iterador;
        int limiteIterador;
        int posInicialUltimoPatron;
        int posFinalUltimoPatron;
        limiteIterador = posFin;
        ArrayList<int[]> listaTodasLasUbicaciones = new ArrayList<>();
        int ubicacionPatron[] = null;

        for (iterador = posInicio; iterador <= posFin; iterador++) {

            if (iterador == posFin) {
                break;
            }

            switch (modo) {
                case "COMMENT":
                    ubicacionPatron = buscarDesdeHasta(tablaSimbolos, iterador, posFin, "COMMENT", "COMMENT");
                    break;
                case "CO":
                    ubicacionPatron = buscarDesdeHasta(tablaSimbolos, iterador, posFin, "CO", "CO");
                    break;
                case "#":
                    ubicacionPatron = buscarDesdeHasta(tablaSimbolos, iterador, posFin, "#", "#");
                    break;
                case "PRAGMAT":
                    ubicacionPatron = buscarDesdeHasta(tablaSimbolos, iterador, posFin, "PRAGMAT", "PRAGMAT");
                    break;
                case "\"":
                    ubicacionPatron = buscarDesdeHasta(tablaSimbolos, iterador, posFin, "\"", "\"");
                    break;
                case "Agrupacion":
                    ubicacionPatron = buscarDesdeHasta(tablaSimbolos, iterador, posFin, "\\(", "(\\)|;|read|print|FOR|FROM|BY|TO|DO|OD|IF|OR|AND|THEN|ELSE|FI|GOTO|SKIP)");
                    break;
                case "Declaracion":
                    String tipoDato = Diccionario.REGEX[13];
                    ubicacionPatron = buscarDesdeHasta(tablaSimbolos, iterador, posFin, tipoDato, ";");
                    break;
                case "Asignacion":
                    ubicacionPatron = buscarDesdeHasta(tablaSimbolos, iterador, posFin, ":=", ";");
                    break;
                case "IF":
                    ubicacionPatron = buscarDesdeHasta(tablaSimbolos, iterador, posFin, "IF", "FI");
                    break;
                case "FOR":
                    ubicacionPatron = buscarDesdeHasta(tablaSimbolos, iterador, posFin, "FOR", "OD");
                    break;
                case "read":
                    ubicacionPatron = buscarDesdeHasta(tablaSimbolos, iterador, posFin, "read", "^(;|read|print|FOR|FROM|BY|TO|DO|OD|IF|OR|AND|THEN|ELSE|FI|GOTO|SKIP)$");
                    break;
                case "print":
                    ubicacionPatron = buscarDesdeHasta(tablaSimbolos, iterador, posFin, "print", "^(;|print|read|FOR|FROM|BY|TO|DO|OD|IF|OR|AND|THEN|ELSE|FI|GOTO|SKIP)$");
                    break;
            }

            //Final (-1): Cuando no encuentra limite
            if (ubicacionPatron == null) {
                break;
            }

            //Cuando encuentra un fin que es igual al de inicio, retrocede el fin para separarlos
            if (!modo.matches("^(PRAGMAT|COMMENT|CO|#|\")$")) {
                while (true) {
                    if (ubicacionPatron[1] == ubicacionPatron[0]) {
                        break;
                    } else if (tablaSimbolos.get(ubicacionPatron[1]).getToken().matches(modo)) {
                        ubicacionPatron[1]--;
                    } else {
                        break;
                    }
                }
            }

            //si modo era asignacion al principio de la ubicacion del patron le restamos uno
            //para obtener la instruccion completa
            if (modo == "Asignacion") {
                if (tablaSimbolos.get(ubicacionPatron[0] - 1).getTipo().matches("Identificador")) {
                    ubicacionPatron[0]--;
                }
            }

            //si modo era agrupacion hay que verificar que hayan parentesis anidados (como en print)
            if (modo == "Agrupacion") {
                while (true) {
                    if (tablaSimbolos.get(ubicacionPatron[1] + 1).getToken().matches("\\)")) {
                        ubicacionPatron[1]++;
                    } else if (tablaSimbolos.get(ubicacionPatron[0] - 1).getToken().matches("\\(")) {
                        ubicacionPatron[0]--;
                    } else {
                        break;
                    }
                }
            }

            listaTodasLasUbicaciones.add(ubicacionPatron);
            iterador = ubicacionPatron[1];  //se avanza el iterador para buscar mas, desde la ultima posicion
        }
        return listaTodasLasUbicaciones;
    }

    //devuelve todos los simbolos que encuentra con base en los parametros
    public static ArrayList<Simbolo> encontrarTodos(ArrayList<Simbolo> tablaSimbolos, String modo, String elPatron, int posInicio, int posFin) {
        ArrayList<Simbolo> todasLasCoincidencias = new ArrayList<>();
        for (int iterador = posInicio; iterador < posFin; iterador++) {
            int coincidencia = iterarHaciaAdelanteHastaQue(tablaSimbolos, iterador, modo, elPatron);
            if (coincidencia == -1) {
                break;
            }
            Simbolo simbolo = tablaSimbolos.get(coincidencia);
            todasLasCoincidencias.add(simbolo);
            iterador = tablaSimbolos.indexOf(simbolo);
        }
        return todasLasCoincidencias;
    }

    //eliminador que obtiene todos los simbolos con la misma posicion de linea y los borra.
    public static void borrarLineaFisica(ArrayList<Simbolo> tablaSimbolos, Simbolo simboloBorrar) {

        int posLineaBorrar;
        int iterador;
        posLineaBorrar = simboloBorrar.getPosicionLinea();
        Simbolo simboloActual;

        for (iterador = 0; iterador < tablaSimbolos.size(); iterador++) {
            iterador = iterarHaciaAdelanteHastaQue(tablaSimbolos, iterador, "posLinea", String.valueOf(posLineaBorrar));
            simboloActual = tablaSimbolos.get(iterador);

            if (simboloActual.getPosicionLinea() == simboloBorrar.getPosicionLinea()) {
                tablaSimbolos.remove(simboloActual);
            }

        }
    }

    //eliminador que borra toda una instruccion logica (desde un simbolo determinado hasta ";")
    public static void borrarLineaLogica(ArrayList<Simbolo> tablaSimbolos, Simbolo simboloBorrar) {

        int posInicio;
        int posFinal;
        int cantidadBorrados;

        posInicio = tablaSimbolos.indexOf(simboloBorrar);
        posFinal = iterarHaciaAdelanteHastaQue(tablaSimbolos, posInicio, "lexema", ";");
        cantidadBorrados = posFinal - posInicio;

        while (cantidadBorrados != -1) {
            tablaSimbolos.remove(posInicio);
            cantidadBorrados--;
        }

    }

    //eliminador de simbolos con posiciones determinadas
    public static void borrarSimbolosDesdeHasta(ArrayList<Simbolo> tablaSimbolos, int inicio, int fin) {
        int cantidadBorrados;
        cantidadBorrados = fin - inicio;
        while (cantidadBorrados != -1) {
            tablaSimbolos.remove(inicio);
            cantidadBorrados--;
        }

    }

    //eliminador de simbolos exactos
    public static void borrarListaSimbolos(ArrayList<Simbolo> tablaSimbolos, ArrayList<Simbolo> listaSimbolos) {
        for (Simbolo simbolo : listaSimbolos) {
            tablaSimbolos.remove(simbolo);
        }
    }

    public static ArrayList<Simbolo> borrarSiEncuentra(ArrayList<Simbolo> tablaSimbolos, String modo, String elPatron, int posInicio, int posFin) {
        ArrayList<Simbolo> nuevaTabla = new ArrayList<>();
        ArrayList<Simbolo> borrarEsto = new ArrayList<>();

        borrarEsto = encontrarTodos(tablaSimbolos, modo, elPatron, posInicio, posFin);

        for (int iterador = posInicio; iterador != posFin; iterador++) {
            Simbolo simboloActual = tablaSimbolos.get(iterador);
            if (!borrarEsto.contains(simboloActual)) {
                nuevaTabla.add(simboloActual);
            }
        }

        return nuevaTabla;
    }

    //recorre la tabla y devulve un vector con simbolos especificos
    public static ArrayList<Simbolo> reconstruirInstruccion(ArrayList<Simbolo> tablaSimbolos, Simbolo simboloInicio, String limite) {
        ArrayList<Simbolo> Simbolos = new ArrayList<>();
        int[] limitesTabla = buscarDesdeHasta(tablaSimbolos, simboloInicio.getPosicionLinea(), tablaSimbolos.size(), simboloInicio.getToken(), limite);

        for (int iterador = limitesTabla[0]; iterador < limitesTabla[1]; iterador++) {
            Simbolos.add(tablaSimbolos.get(iterador));
        }

        return Simbolos;
    }

    //crea un string tratando de recrear una instruccion del codigo fuente (limpia)
    public static String instruccionToString(ArrayList<Simbolo> conjuntoSimbolos) {
        String laLinea;
        laLinea = null;

        for (int iterador = 0; iterador < conjuntoSimbolos.size(); iterador++) {
            if (iterador == 0) {
                laLinea = conjuntoSimbolos.get(iterador).getToken().toString();
            } else {
                laLinea += " " + conjuntoSimbolos.get(iterador).getToken().toString();
            }
        }

        return laLinea;
    }
    
    //para que todos los identificadores tengan el objeto variable
    public static ArrayList<Simbolo> distribuirDeclaraciones(ArrayList<Simbolo> tablaSimbolos) {

        ArrayList<Simbolo> listaIdentificadoresSinDeclarar = new ArrayList<>();
        ArrayList<Simbolo> listaIdentificadoresDeclarados = new ArrayList<>();
        listaIdentificadoresSinDeclarar = Tabla.encontrarTodos(tablaSimbolos, "varDeclarada", "false", 0, tablaSimbolos.size());
        listaIdentificadoresDeclarados = Tabla.encontrarTodos(tablaSimbolos, "varDeclarada", "true", 0, tablaSimbolos.size());

        System.out.println("\nDistribuyendo variables declaradas a los demas identificadores...");
        int indiceReal;

        for (int iterador = 0; iterador < listaIdentificadoresDeclarados.size(); iterador++) {

            indiceReal = tablaSimbolos.indexOf(listaIdentificadoresDeclarados.get(iterador));
            Simbolo simboloObjetivo = Tabla.getSimbolo(tablaSimbolos, indiceReal);

            for (int iterador2 = 0; iterador2 < listaIdentificadoresSinDeclarar.size(); iterador2++) {

                indiceReal = tablaSimbolos.indexOf(listaIdentificadoresSinDeclarar.get(iterador2));
                Simbolo simboloActual = Tabla.getSimbolo(tablaSimbolos, indiceReal);

                if (simboloActual.getToken().equals(simboloObjetivo.getToken())) {
                    simboloActual.setVariable(simboloObjetivo.getVariable());
                }
            }
        }
        
        return tablaSimbolos;
    }

    public static ArrayList<Simbolo> encontrarDuplicados(ArrayList<Simbolo> listaSimbolos) {
        final ArrayList<Simbolo> listaDuplicados = new ArrayList<>();
        final Set<String> listaAuxiliar = new HashSet<>();

        for (Simbolo simbolo : listaSimbolos) {
            String lexema = simbolo.getToken();

            if (!listaAuxiliar.add(lexema)) //este tipo de lista no permite duplicados
            {
                listaDuplicados.add(simbolo); //si la adicion falla, se añade a la lista duplicados
            }
        }
        return listaDuplicados;
    }

    //encuentra todos los simbolos de tipo Algol
    public static ArrayList<Simbolo> encontrarAlgol(ArrayList<Simbolo> tablaSimbolos) {
        ArrayList<Simbolo> simbolosAlgol = new ArrayList<>();
        for (int iterador = 0; iterador < tablaSimbolos.size(); iterador++) {
            Simbolo simboloActual = tablaSimbolos.get(iterador);
            if (Diccionario.esAlgol(simboloActual.getToken())) {
                simbolosAlgol.add(simboloActual);
            }
        }
        return simbolosAlgol;
    }

    //lista todas las lineas en donde hay un comando algol
    public static ArrayList<Integer> lineasAlgol(ArrayList<Simbolo> tablaSimbolos) {
        ArrayList<Integer> lineasAlgol = new ArrayList<>();
        for (int iterador = 0; iterador < tablaSimbolos.size(); iterador++) {
            Simbolo simboloActual = tablaSimbolos.get(iterador);
            if (Diccionario.esAlgol(simboloActual.getToken())) {
                lineasAlgol.add(simboloActual.getPosicionLinea());
            }
        }
        return lineasAlgol;
    }
}

/*
 «Copyright 2022 Dayron Antony Chaves Sandoval»

This file is part of ChavesDayron_Proyecto_3307.

ChavesDayron_Proyecto_3307 is open source software: you can redistribute it and/or modify it under the terms of the Apache 2.0 License as published by the Apache Foundation.

ChavesDayron_Proyecto_3307 is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the Apache 2.0 License for more details.

You should have received a copy of the Apache 2.0 License along with ChavesDayron_Proyecto_3307. If not, see <http://www.apache.org/licenses/LICENSE-2.0/>.
 */
