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
package Lexico;

import Clases.Archivo;
import Clases.Diccionario;
import Clases.Simbolo;
import Clases.Variable;
import Utilidades.Archivos;
import Utilidades.Tabla;
import java.util.ArrayList;

//su roll principal es crear la tabla de simbolos y un contexto general del programa
//sus errores incluyen ser incapaz de identificar algun token.
//algunos errores importantes que afectan a esta tabla fueron manejados
//aqui directamente. (Comentarios, literales, estructura archivo.)
public class AnalizadorLexico {

    public static void run(Archivo archivoMingol) {
        AnalizadorLexico analizador = new AnalizadorLexico();
        analizador.crearTablaSimbolos(archivoMingol);
        analizador.analizarTablaSimbolos(archivoMingol);
    }

    private void crearTablaSimbolos(Archivo archivoMingol) {
        System.out.println("\nCreando tabla de simbolos...");

        ArrayList<String> listaLineas;
        ArrayList<Simbolo> tablaSimbolos;
        listaLineas = new ArrayList<>();
        tablaSimbolos = new ArrayList<>();

        listaLineas = Archivos.leerLineaPorLinea(archivoMingol, listaLineas);
        validarLongitudLineas(listaLineas);
        tablaSimbolos = tokenizar(tablaSimbolos, listaLineas);
        tablaSimbolos = asignarIDs(tablaSimbolos);
        tablaSimbolos = asignarTipo(tablaSimbolos);
        procesarLiterales(tablaSimbolos);
        limpiarComentarios(tablaSimbolos);
        tablaSimbolos = limpiarEspacios(tablaSimbolos);
        archivoMingol.setListaLineas(listaLineas);
        archivoMingol.setTablaSimbolos(tablaSimbolos);
    }

    private void analizarTablaSimbolos(Archivo archivoMingol) {
        ArrayList<Simbolo> tablaSimbolos = archivoMingol.getTablaSimbolos();
        int seccionVariables[] = encontrarSeccionVariables(tablaSimbolos);
        int seccionComandos[] = encontrarSeccionComandos(tablaSimbolos, seccionVariables[1]);
        validarSecciones(seccionVariables, seccionComandos);
        tablaSimbolos = advertirAlgol(tablaSimbolos);
        archivoMingol.setTablaSimbolos(tablaSimbolos);
        archivoMingol.setSeccionVariables(seccionVariables);
        archivoMingol.setSeccionComandos(seccionComandos);
    }

    private ArrayList<Simbolo> tokenizar(ArrayList<Simbolo> tablaSimbolos, ArrayList<String> listaLineas) {
        System.out.println("\nTokenizando...");

        tablaSimbolos = Tokenizador.tokenizarTodo(listaLineas);

        return tablaSimbolos;
    }

    private void validarLongitudLineas(ArrayList<String> listaLineas) {
        System.out.println("\nValidando longitud de lineas...");

        int iterador;
        String la_linea;

        la_linea = null;

        for (iterador = 0; iterador < listaLineas.size(); iterador++) {
            la_linea = listaLineas.get(iterador);
            if (la_linea.length() > 80) {
                Utilidades.Errores.crearErrorLexico(0, iterador + 1);
            }
        }
    }

    /* Con fines de analisis del print, este metodo mantiene los delimitadores del literal */
    private void procesarLiterales(ArrayList<Simbolo> tablaSimbolos) {
        System.out.println("\nProcesando constantes literales...");

        ArrayList<int[]> ubicacionLiterales = new ArrayList<>();
        ubicacionLiterales = Tabla.listarTodasLasUbicacionesDe(tablaSimbolos, "\"", 0, tablaSimbolos.size());
        Simbolo simboloCulpable;
        int[] ubicacion;
        int posicionInicio = -1;
        int posicionFin = -1;
        int tieneFin;
        int longitudLiteral;

        //Se recorre la lista obtenida
        for (int iterador = 0; iterador < ubicacionLiterales.size(); iterador++) {
            ubicacion = ubicacionLiterales.get(iterador);
            posicionInicio = tablaSimbolos.get(ubicacion[0]).getPosicionColumna();
            tieneFin = ubicacion[2];

            if (tieneFin != 0) {
                if (ubicacion[1] != -1) {
                    posicionFin = tablaSimbolos.get(ubicacion[1]).getPosicionColumna();
                }
            }

            //se valida si tiene cierre
            if (tieneFin != 0) {
                //se valida la longitud
                longitudLiteral = (posicionFin - posicionInicio) - 1;
                if (longitudLiteral > 30) {
                    simboloCulpable = tablaSimbolos.get(ubicacion[1]);
                    Utilidades.Errores.crearErrorLexico(17, simboloCulpable);
                }
            } else if (tieneFin == 0) {
                simboloCulpable = tablaSimbolos.get(ubicacion[0]);
                System.out.println("\n\n---ADVERTENCIA---\n");
                System.out.println("Se detecto un literal sin cierre en la linea "
                        + simboloCulpable.getPosicionLinea()
                        + ". \nTodo en la misma linea de este literal no ha sido procesado.");
                System.out.println("\n---ADVERTENCIA---\n\n");
                
                Utilidades.Errores.crearErrorLexico(81, simboloCulpable);
            }
        }

        //finalmente se borra de la tabla de simbolos el elemento del literal
        //el proceso se hace desde el fin hacia el principio.
        for (int iterador = ubicacionLiterales.size() - 1; iterador >= 0; iterador--) {
            ubicacion = ubicacionLiterales.get(iterador);
            if (ubicacion[2] == 0) //si se habia detectado uno sin cierre
            {
                Tabla.borrarSimbolosDesdeHasta(tablaSimbolos, (ubicacion[0] + 1), (ubicacion[1]));
            } else {
                Tabla.borrarSimbolosDesdeHasta(tablaSimbolos, (ubicacion[0] + 1), (ubicacion[1] - 1));
            }

        }

    }

    //limpia todos los espacios vacios de la tabla de simbolos para procesamiento multilinea
    private ArrayList<Simbolo> limpiarEspacios(ArrayList<Simbolo> tablaSimbolos) {
        System.out.println("\nLimpiando espacios...");

        ArrayList<Simbolo> simbolosEspacio = new ArrayList<>();

        simbolosEspacio = Tabla.encontrarTodos(tablaSimbolos, "lexema", Diccionario.REGEX[26], 0, tablaSimbolos.size());
        Tabla.borrarListaSimbolos(tablaSimbolos, simbolosEspacio);

        return tablaSimbolos;
    }

    private void limpiarComentarios(ArrayList<Simbolo> tablaSimbolos) {

        System.out.println("\nLimpiando comentarios...");

        ArrayList<Simbolo> listaComentarios = new ArrayList<>();
        listaComentarios = Tabla.encontrarTodos(tablaSimbolos, "tipo", "Comentario", 0, tablaSimbolos.size());

        Simbolo[] contextoSimbolo;
        Simbolo simboloAnterior;
        Simbolo simboloActual;
        Simbolo simboloSiguiente;

        for (int iterador = 0; iterador < listaComentarios.size(); iterador++) {
            contextoSimbolo = Tabla.getContextoSimbolo(listaComentarios, iterador);
            simboloAnterior = contextoSimbolo[0];
            simboloActual = contextoSimbolo[1];
            simboloSiguiente = contextoSimbolo[2];

            //Se validan delimitadores
            switch (simboloActual.getToken()) {
                case "COMMENT" -> {
                    if (simboloSiguiente != null) {
                        if (!simboloSiguiente.getToken().matches("COMMENT")) {
                            //si el siguiente token comentario hallado no coincide con el actual, hay malos delimitadores
                            if (simboloAnterior == null) {
                                Utilidades.Errores.crearErrorLexico(6, simboloSiguiente);
                                //si los delimitadores no coinciden nos saltamos un comentario para no crear parejas erroneas
                                listaComentarios.remove(simboloSiguiente);
                            } else if (!simboloAnterior.getToken().matches("COMMENT")) //nos aseguramos de ser el ultimo 
                            {
                                Utilidades.Errores.crearErrorLexico(6, simboloSiguiente);
                                listaComentarios.remove(simboloSiguiente);
                            }
                        } else {//si descubre una pareja, se guarda.

                        }
                    } else {
                        if(simboloAnterior != null){
                            if (!simboloAnterior.getToken().matches("COMMENT")) {
                                Utilidades.Errores.crearErrorLexico(80, simboloActual);
                            }
                        }
                    }

                }
                case "CO" -> {
                    if (simboloSiguiente != null) {
                        if (!simboloSiguiente.getToken().matches("CO")) {
                            if (simboloAnterior == null) {
                                Utilidades.Errores.crearErrorLexico(6, simboloSiguiente);
                                listaComentarios.remove(simboloSiguiente);
                            } else if (!simboloAnterior.getToken().matches("CO")) {
                                Utilidades.Errores.crearErrorLexico(6, simboloSiguiente);
                                listaComentarios.remove(simboloSiguiente);

                            }
                        } else {

                        }
                    } else {
                        if (!simboloAnterior.getToken().matches("CO")) {
                            Utilidades.Errores.crearErrorLexico(80, simboloActual);
                        }
                    }

                }
                case "#" -> {
                    if (simboloSiguiente != null) {
                        if (!simboloSiguiente.getToken().matches("#")) {
                            if (simboloAnterior == null) {
                                Utilidades.Errores.crearErrorLexico(6, simboloSiguiente);
                                listaComentarios.remove(simboloSiguiente);

                            } else if (!simboloAnterior.getToken().matches("#")) {
                                Utilidades.Errores.crearErrorLexico(6, simboloSiguiente);
                                listaComentarios.remove(simboloSiguiente);

                            }
                        } else {

                        }
                    } else {
                        if (!simboloAnterior.getToken().matches("#")) {
                            Utilidades.Errores.crearErrorLexico(80, simboloActual);
                        }
                    }

                }
            }
        }

        //se vuelve a recuperar la lista completa de comentarios
        listaComentarios = Tabla.encontrarTodos(tablaSimbolos, "tipo", "Comentario", 0, tablaSimbolos.size());
        
        /*
        //Evaluar que todos los comentarios esten al principio de la linea.
        //COMENTADO: ASUMIDO COMO SIEMPRE VALIDO.
        for (Simbolo comentarioActual : listaComentarios) {

            int indiceReal = tablaSimbolos.indexOf(comentarioActual);
            simboloAnterior = Tabla.getSimbolo(tablaSimbolos, (indiceReal - 1));

            if(simboloAnterior != null){
                if (comentarioActual.getPosicionLinea() == simboloAnterior.getPosicionLinea()) {
                    Utilidades.Errores.crearErrorLexico(5, comentarioActual);
                }
            }
        }
        */
        
        //A continuacion se borra el comentario
        //Este proceso se realiza en pares, sin importar si su delimitador es valido o no
        //Ya que si no se elimina un "supuesto comentario" los errores podrian dispararse.
        //Haremos caso a la voluntad del usuario de tratar aquello como "comentario"
        //A pesar de que lo haya indicado mal. Nos limitaremos a solo indicarle que lo hizo mal.
        //Un comentario sin cierre o dispar provocara que borremos 5 lineas fisicas automaticamente
        while (listaComentarios.size() != 0) {
            Simbolo simbolo1 = null;
            Simbolo simbolo2 = null;
            simbolo1 = listaComentarios.get(0);
            if (listaComentarios.size() > 1) {
                simbolo2 = listaComentarios.get(1);
            }
            int inicioComentario = -1;
            int finComentario = -1;

            inicioComentario = tablaSimbolos.indexOf(simbolo1);
            if (simbolo2 != null) {
                finComentario = tablaSimbolos.indexOf(simbolo2);
            } else {

                System.out.println("\n\n---ADVERTENCIA---\n");
                System.out.println("Se detecto un comentario sin cierre en la linea "
                        + simbolo1.getPosicionLinea()
                        + ". \nLas cinco lineas posteriores no han sido procesadas.");
                System.out.println("\n---ADVERTENCIA---\n\n");

                
                String masCinco = String.valueOf(simbolo1.getPosicionLinea() + 5);
                finComentario = Tabla.iterarHaciaAdelanteHastaQue(tablaSimbolos, inicioComentario, "posicionLinea", masCinco);
                if (finComentario == -1) {
                    finComentario = tablaSimbolos.size() - 1;
                }
            }

            Tabla.borrarSimbolosDesdeHasta(tablaSimbolos, inicioComentario, finComentario);
            //siempre se actualiza la lista de comentarios por cada ciclo
            listaComentarios = Tabla.encontrarTodos(tablaSimbolos, "tipo", "Comentario", 0, tablaSimbolos.size());
        }
        
    }

    //Todas las lineas con palabras reservadas de ALGOL deben ser IGNORADAS
    //Tambien se crea la respectiva advertencia
    private ArrayList<Simbolo> advertirAlgol(ArrayList<Simbolo> tablaSimbolos) {
        System.out.println("\nDeterminando palabras reservadas de Algol...");

        //busca todas las palabras reservadas de Algol en la tabla
        ArrayList<Simbolo> simbolosAlgol = new ArrayList<>();
        simbolosAlgol = Tabla.encontrarAlgol(tablaSimbolos);

        if (!simbolosAlgol.isEmpty()) {
            //Se crean las advertencias
            for (int iterador = 0; iterador < simbolosAlgol.size(); iterador++) {
                Utilidades.Errores.crearErrorLexico(14, simbolosAlgol.get(iterador));
            }

            /*
            //Para remover los lexemas Algol, ES NECESARIO IGNORAR TODA LA LINEA.
            //YA QUE PUEDE HABER MULTINEAS, SIEMPRE SE ELIMINA HASTA ENCONTRAR ";"
            //A esto se le conoce como linea logica.
            for (int iterador = 0; iterador < simbolosAlgol.size(); iterador++) {
                Tabla.borrarLineaLogica(tablaSimbolos, simbolosAlgol.get(iterador)); //se borra la linea logica
                simbolosAlgol = Tabla.encontrarAlgol(tablaSimbolos); //se actualiza la lista
                iterador = -1;
            }
             */
        }

        return tablaSimbolos;
    }

    //Asigna una ID unico a todos los tokens con base en su token.
    private ArrayList<Simbolo> asignarIDs(ArrayList<Simbolo> tablaSimbolos) {
        System.out.println("\nAsignando IDs a simbolos...");

        int elID = -1;
        int indiceReal;
        for (int iterador = 0; iterador < tablaSimbolos.size(); iterador++) {

            Simbolo simbolo = tablaSimbolos.get(iterador);
            indiceReal = tablaSimbolos.indexOf(simbolo);

            switch (simbolo.getToken()) {
                case "BEGIN" -> {
                    elID = 1;
                }
                case "INT" -> {
                    elID = 2;
                }
                case "REAL" -> {
                    elID = 3;
                }
                case "CHAR" -> {
                    elID = 4;
                }
                case "IF" -> {
                    elID = 5;
                }
                case "THEN" -> {
                    elID = 6;
                }
                case "ELSE" -> {
                    elID = 7;
                }
                case "FI" -> {
                    elID = 8;
                }
                case "FOR" -> {
                    elID = 9;
                }
                case "FROM" -> {
                    elID = 10;
                }
                case "BY" -> {
                    elID = 11;
                }
                case "TO" -> {
                    elID = 12;
                }
                case "DO" -> {
                    elID = 13;
                }
                case "OD" -> {
                    elID = 14;
                }
                case "print" -> {
                    elID = 15;
                }
                case "read" -> {
                    elID = 16;
                }
                case "newline" -> {
                    elID = 17;
                }
                case "GOTO" -> {
                    elID = 18;
                }
                case "SKIP" -> {
                    elID = 19;
                }
                case "END" -> {
                    elID = 20;
                }
                case "(" -> {
                    elID = 21;
                }
                case ")" -> {
                    elID = 22;
                }
                case "EQ" -> {
                    elID = 23;
                }
                case "=" -> {
                    elID = 24;
                }
                case "NE" -> {
                    elID = 25;
                }
                case "/=" -> {
                    elID = 26;
                }
                case "LT" -> {
                    elID = 27;
                }
                case "<" -> {
                    elID = 28;
                }
                case "GT" -> {
                    elID = 29;
                }
                case ">" -> {
                    elID = 30;
                }
                case "LE" -> {
                    elID = 31;
                }
                case "<=" -> {
                    elID = 32;
                }
                case "GE" -> {
                    elID = 33;
                }
                case ">=" -> {
                    elID = 33;
                }
                case ":=" -> {
                    elID = 34;
                }
                case "+" -> {
                    elID = 35;
                }
                case "-" -> {
                    elID = 36;
                }
                case "*" -> {
                    elID = 37;
                }
                case "/" -> {
                    elID = 38;
                }
                case "," -> {
                    elID = 39;
                }
                case ":" -> {
                    elID = 40;
                }
                case ";" -> {
                    elID = 41;
                }
                case "\"" -> {
                    elID = 42;
                }
                case "COMMENT" -> {
                    elID = 43;
                }
                case "CO" -> {
                    elID = 44;
                }
                case "#" -> {
                    elID = 45;
                }
                default -> {
                    //ID PARA CUALQUIER TOKEN ALGOL
                    if (Diccionario.esAlgol(simbolo.getToken())) {
                        elID = 46;
                    } else if (simbolo.getToken().matches(Diccionario.REGEX[26])) //si es espacio se ignora
                    {
                        continue;
                    } else { //todo lo no identificado, se vuelve identificador
                        //ID PARA IDENTIFICADORES        
                        elID = 47;
                    }
                }
            }
            tablaSimbolos.get(indiceReal).setId(elID);
        }

        return tablaSimbolos;
    }

    //Metodo que identifica todos los tokens y asignarles el tipo
    private ArrayList<Simbolo> asignarTipo(ArrayList<Simbolo> tablaSimbolos) {
        System.out.println("\nIdentificando simbolos...");

        int iterador;
        for (iterador = 0; iterador < tablaSimbolos.size(); iterador++) {
            String token = (tablaSimbolos.get(iterador).getToken());

            if (token.matches(Diccionario.REGEX[7])) {
                tablaSimbolos.get(iterador).setTipo("INICIO_PROGRAMA");
            } else if (token.matches(Diccionario.REGEX[10])) {
                tablaSimbolos.get(iterador).setTipo("Comentario");
            } else if (token.matches(Diccionario.REGEX[11]) || token.matches(Diccionario.REGEX[34])) {
                tablaSimbolos.get(iterador).setTipo("Decimal");
            } else if (token.matches(Diccionario.REGEX[12])) {
                tablaSimbolos.get(iterador).setTipo("Entero");
            } else if (token.matches(Diccionario.REGEX[13])) {
                tablaSimbolos.get(iterador).setTipo("Tipo_Dato");
            } else if (token.matches(Diccionario.REGEX[32])) {
                tablaSimbolos.get(iterador).setTipo("Bloque_IF");
            } else if (token.matches(Diccionario.REGEX[33])) {
                tablaSimbolos.get(iterador).setTipo("Bloque_FOR");
            } else if (token.matches(Diccionario.REGEX[14])) {
                tablaSimbolos.get(iterador).setTipo("Mingol");
            } else if (token.matches(Diccionario.REGEX[15])) {
                tablaSimbolos.get(iterador).setTipo("Aritmetico");
            } else if (token.matches(Diccionario.REGEX[22])) {
                tablaSimbolos.get(iterador).setTipo("Comparacion");
            } else if (token.matches(Diccionario.REGEX[16])) {
                tablaSimbolos.get(iterador).setTipo("Puntuacion");
            } else if (token.matches(Diccionario.REGEX[17])) {
                tablaSimbolos.get(iterador).setTipo("Literal");
            } else if (token.matches(Diccionario.REGEX[18])) {
                tablaSimbolos.get(iterador).setTipo("FIN_PROGRAMA");
            } else if (token.matches(Diccionario.REGEX[19])) {
                tablaSimbolos.get(iterador).setTipo("Asignacion");
            } else if (token.matches(Diccionario.REGEX[20])) {
                tablaSimbolos.get(iterador).setTipo("Etiqueta");
            } else if (token.matches(Diccionario.REGEX[24])) {
                tablaSimbolos.get(iterador).setTipo("Agrupacion");
            } else if (token.matches(Diccionario.REGEX[25])) //si el lexema es ASCII pero no es un simbolo con funcion en Mingol, se crea error y se elimina
            {
                Simbolo simbolo = tablaSimbolos.get(iterador);
                Utilidades.Errores.crearErrorLexico(15, simbolo);
                tablaSimbolos.remove(iterador);
                iterador = 0;
            } else if (token.matches(Diccionario.REGEX[9]))//si el lexema no es ASCII, se crea un error y se elimina de la tabla
            {
                Simbolo simbolo = tablaSimbolos.get(iterador);
                Utilidades.Errores.crearErrorLexico(4, simbolo);
                tablaSimbolos.remove(iterador);
                iterador = 0;
            } else if (token.matches(Diccionario.REGEX[26])) //si es espacio se ignora
            {
                continue;
            } else if (Diccionario.esAlgol(token)) { //se revisa si es algun token de Algol
                tablaSimbolos.get(iterador).setTipo("Algol");
            } else //TODO LO NO IDENTIFICADO SE VUELVE IDENTIFICADOR
            {
                tablaSimbolos.get(iterador).setTipo("Identificador");
                //Todos los identificadores automaticamente reciben un objeto "variable"
                //Que almacena informacion de tipo de dato, declaracion y valor.
                Variable variable = new Variable();
                tablaSimbolos.get(iterador).setVariable(variable);
            }
        }
        return tablaSimbolos;
    }




    //Intenta encontrar los limites de la seccion de variables
    //CUALQUIER COMANDO QUE NO ES TIPO DATO
    private int[] encontrarSeccionVariables(ArrayList<Simbolo> tablaSimbolos) {
        System.out.println("\nDeterminando seccion de variables del codigo fuente...");

        int[] ubicacionSeccionVariables = {0, 0};
        ubicacionSeccionVariables[0] = Tabla.iterarHaciaAdelanteHastaQue(tablaSimbolos, 0, "tipo", "Tipo_Dato");

        //se itera hasta que el tipo de dato no este en una linea de algol
        ArrayList<Integer> lineasAlgol = Tabla.lineasAlgol(tablaSimbolos);
        if (lineasAlgol.size() != 0) {
            for (int iterador = ubicacionSeccionVariables[0]; iterador < tablaSimbolos.size(); iterador++) {
                ubicacionSeccionVariables[0] = Tabla.iterarHaciaAdelanteHastaQue(tablaSimbolos, iterador, "tipo", "Tipo_Dato");
                if (ubicacionSeccionVariables[0] == -1) {
                    break;
                }
                else if (!lineasAlgol.contains(tablaSimbolos.get(ubicacionSeccionVariables[0]).getPosicionLinea())) {
                    break;
                }
            }
        }

        if (ubicacionSeccionVariables[0] != -1) {

            ubicacionSeccionVariables[1] = Tabla.iterarHaciaAdelanteHastaQue(tablaSimbolos, ubicacionSeccionVariables[0], "tipo", Diccionario.REGEX[28]);

            if (lineasAlgol.size() != 0) {
                for (int iterador = ubicacionSeccionVariables[1]; iterador < tablaSimbolos.size(); iterador++) {
                    if (ubicacionSeccionVariables[1] == -1) {
                        break;
                    } else if (!lineasAlgol.contains(tablaSimbolos.get(ubicacionSeccionVariables[1]).getPosicionLinea())) {
                        break;
                    }
                    ubicacionSeccionVariables[1] = Tabla.iterarHaciaAdelanteHastaQue(tablaSimbolos, iterador, "tipo", Diccionario.REGEX[28]);
                }
            }

            while (true) {
                if (ubicacionSeccionVariables[1] != -1) {

                    Simbolo[] contextoSimbolo = Tabla.getContextoSimbolo(tablaSimbolos, ubicacionSeccionVariables[1]);
                    try {
                        //Si encontro cualquier tipo de comando (no exactamente Mingol), retrocede hasta ultima coma.
                        if (contextoSimbolo[1].getTipo().matches("(Asignacion|Aritmetico|Comparacion|Agrupacion|Etiqueta)")) {
                            ubicacionSeccionVariables[1] = Tabla.iterarHaciaAtrasHastaQue(tablaSimbolos, ubicacionSeccionVariables[1], "lexema", "(;|INT|CHAR|REAL)");
                            break;
                        }

                        //en un intento de encontrar declaraciones con identificadores como palabras reservadas
                        //se busca tipo de dato, coma o identificador alrededor de la palabra reservada encontrada
                        //se avanza aun mas hacia adelante hasta encontrar otra palabra reservada si esto sucede
                        if ((contextoSimbolo[0].getTipo().matches("(Tipo_Dato|Identificador)") || contextoSimbolo[0].getToken().matches(","))) {

                            ubicacionSeccionVariables[1] = Tabla.iterarHaciaAdelanteHastaQue(tablaSimbolos, ubicacionSeccionVariables[1] + 1, "tipo", "(Mingol|Bloque_IF|Bloque_FOR)");

                        } else if ((contextoSimbolo[2].getToken().matches(",") || contextoSimbolo[2].getTipo().matches("Identificador"))) {

                            ubicacionSeccionVariables[1] = Tabla.iterarHaciaAdelanteHastaQue(tablaSimbolos, ubicacionSeccionVariables[1] + 1, "tipo", "(Mingol|Bloque_IF|Bloque_FOR)");

                        } else { //caso contrario, se avanza hacia atras hasta el ultimo ";"
                            ubicacionSeccionVariables[1] = Tabla.iterarHaciaAtrasHastaQue(tablaSimbolos, ubicacionSeccionVariables[1], "lexema", ";");
                            break;
                        }
                    } catch (Exception e) {
                        break;
                    }
                } else {
                    break;
                }
            }
        }

        return ubicacionSeccionVariables;
    }

    //Intenta encontrar los limites de la seccion de comandos (Mingol a END)
    private int[] encontrarSeccionComandos(ArrayList<Simbolo> tablaSimbolos, int posicionInicio) {
        int[] ubicacionSeccionComandos = {0, 0};
        /*if (posicionInicio == -1) {
            return ubicacionSeccionComandos;
        }*/

        System.out.println("\nDeterminando seccion de comandos del codigo fuente...");

        ubicacionSeccionComandos[0] = Tabla.iterarHaciaAdelanteHastaQue(tablaSimbolos, 0, "tipo", Diccionario.REGEX[31]);
        ArrayList<Integer> lineasAlgol = Tabla.lineasAlgol(tablaSimbolos);
        if (lineasAlgol.size() != 0) {
            for (int iterador = ubicacionSeccionComandos[0]; iterador < tablaSimbolos.size(); iterador++) {
                if (ubicacionSeccionComandos[0] == -1) {
                    break;
                } else if (!lineasAlgol.contains(tablaSimbolos.get(ubicacionSeccionComandos[0]).getPosicionLinea())) {
                    break;
                }
                ubicacionSeccionComandos[0] = Tabla.iterarHaciaAdelanteHastaQue(tablaSimbolos, iterador, "tipo", Diccionario.REGEX[28]);
            }
        }

        if (ubicacionSeccionComandos[0] != -1) {

            //si el primer comando encontrado fue un simbolo, retroce -1;
            if (tablaSimbolos.get(ubicacionSeccionComandos[0]).getTipo().matches("^(Etiqueta|Aritmetico|Comparacion|Agrupacion)$")) {
                ubicacionSeccionComandos[0] = ubicacionSeccionComandos[0] - 1;
            }

            ubicacionSeccionComandos[1] = Tabla.iterarHaciaAdelanteHastaQue(tablaSimbolos, ubicacionSeccionComandos[0], "tipo", "FIN_PROGRAMA");
            if (lineasAlgol.size() != 0) {
                for (int iterador = ubicacionSeccionComandos[1]; iterador < tablaSimbolos.size(); iterador++) {
                    if (ubicacionSeccionComandos[0] == -1) {
                        break;
                    }else if (!lineasAlgol.contains(tablaSimbolos.get(ubicacionSeccionComandos[0]).getPosicionLinea())) {
                        break;
                    }
                    ubicacionSeccionComandos[1] = Tabla.iterarHaciaAdelanteHastaQue(tablaSimbolos, iterador, "tipo", "FIN_PROGRAMA");
                }
            }

            if (ubicacionSeccionComandos[1] != -1) {
                ubicacionSeccionComandos[1] = ubicacionSeccionComandos[1] - 1;
            }
        }

        return ubicacionSeccionComandos;
    }

    private void validarSecciones(int[] seccionVariables, int[] seccionComandos) {
        System.out.println("\nValidando secciones encontradas...");

        //seccion de variables no existe = valido
        //seccion de variables no tiene fin = ERROR
        //seccion de comandos no existe = ERROR
        //seccion de comandos no tiene fin = ERROR (SE VALIDA EN OTRO LADO)
        if (seccionVariables[1] == -1 || seccionComandos[0] == -1) {
            Utilidades.Errores.crearErrorLexico(12, 1);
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

 /*
int contador = 0;
do
{
    ArrayList<Simbolo> test = Tabla.getSimbolosDesdeHasta(tablaSimbolos, listaPrints.get(contador)[0], listaPrints.get(contador)[1]);
    String test1 = Tabla.instruccionToString(test);
    System.out.println("\n"+test1);
    contador++;
}
while(contador != listaPrints.size());
 */
