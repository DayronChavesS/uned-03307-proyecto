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
package Sintactico;

import Clases.Archivo;
import Clases.Diccionario;
import Clases.Simbolo;
import Utilidades.Tabla;
import java.util.ArrayList;

public class AnalizadorSintactico {

    public static void run(Archivo archivoMingol) {
        AnalizadorSintactico sintactico = new AnalizadorSintactico();
        ArrayList<Simbolo> tablaSimbolos;
        int seccionComandos[];
        int seccionVariables[];

        tablaSimbolos = archivoMingol.getTablaSimbolos();
        seccionVariables = archivoMingol.getSeccionVariables();
        seccionComandos = archivoMingol.getSeccionComandos();
        sintactico.analizarTabla(tablaSimbolos, seccionVariables, seccionComandos);
    }

    private void analizarTabla(ArrayList<Simbolo> tablaSimbolos, int[] seccionVariables, int[] seccionComandos) {
        validarLimites(tablaSimbolos, "INICIO_PROGRAMA");
        validarLimites(tablaSimbolos, "FIN_PROGRAMA");
        encontrarDeclaraciones(tablaSimbolos, seccionVariables);
        encontrarDeclaracionesDespuesDeSeccionVariables(tablaSimbolos, seccionComandos);
        encontrarEtiquetas(tablaSimbolos, seccionComandos);
        validarIdentificadores(tablaSimbolos);
        encontrarIdentificadoresDuplicados(tablaSimbolos);
        tablaSimbolos = Tabla.distribuirDeclaraciones(tablaSimbolos);
        validarComparadores(tablaSimbolos);
        validarRead(tablaSimbolos);
        validarIF(tablaSimbolos);
        validarFOR(tablaSimbolos);
        validarPrint(tablaSimbolos);
        validarGOTO(tablaSimbolos);
        validarSKIP(tablaSimbolos);
        validarNumeros(tablaSimbolos);
        validarComandosSolitarios(tablaSimbolos, seccionComandos);
        validarComa(tablaSimbolos);
        validarPuntoYComa(tablaSimbolos);
        validarUnComandoPorLinea(tablaSimbolos);
        //validarMultilinea; (SIEMPRE VALIDO, NO EVALUADO)
        //validarAgrupaciones(tablaSimbolos); (SE ASUME SIEMPRE VALIDO, NO EVALUADO)
        //validarAritmestico(tablaSimbolos); //SE ASUME SIEMPRE VALIDO.
    }

    private void validarLimites(ArrayList<Simbolo> tablaSimbolos, String elPatron) {
        ArrayList<Simbolo> antesDeBegin = new ArrayList<>();
        ArrayList<Simbolo> despuesDeEnd = new ArrayList<>();

        int iterador;
        int numeroLimites;
        Simbolo primerLimite;
        Simbolo simbolo;
        String tipo;

        numeroLimites = 0;
        simbolo = null;
        primerLimite = null;

        //SE DETERMINA LA CANTIDAD DE LIMITE
        for (iterador = 0; iterador < tablaSimbolos.size(); iterador++) {
            simbolo = tablaSimbolos.get(iterador);
            tipo = simbolo.getTipo();

            if (tipo.equals(elPatron)) {
                if (numeroLimites == 0) {
                    primerLimite = simbolo;
                }
                numeroLimites++;
                if (numeroLimites != 1) //LIMITE DUPLICADO
                {
                    if (elPatron.contains("INICIO")) {
                        Utilidades.Errores.crearErrorSintactico(9, simbolo);
                    } else if (elPatron.contains("FIN")) {
                        Utilidades.Errores.crearErrorSintactico(77, simbolo);
                    }
                }
            }
        }

        if (numeroLimites == 0) //LIMITE NO EXISTE
        {
            if (elPatron.contains("INICIO")) {
                Utilidades.Errores.crearErrorSintactico(7, 1);
            } else if (elPatron.contains("FIN")) {
                int posUltimaLinea = tablaSimbolos.get(tablaSimbolos.size() - 1).getPosicionLinea();
                Utilidades.Errores.crearErrorSintactico(76, posUltimaLinea);
            }
        } else {
            //COMANDOS ANTES DE BEGIN
            if (elPatron.contains("INICIO")) {
                antesDeBegin = Tabla.buscarComandosAntesDe(tablaSimbolos, primerLimite);
                if (antesDeBegin.size() != 0) {
                    for (int i = 0; i < antesDeBegin.size(); i++) {
                        simbolo = antesDeBegin.get(i);
                        String lexema = simbolo.getToken();
                        if (!lexema.matches(Diccionario.REGEX[10])) //SOLO SE ACEPTA COMENTARIOS
                        {
                            if (lexema.matches(Diccionario.REGEX[14])) {
                                //SI ES COMANDO
                                Utilidades.Errores.crearErrorSintactico(8, simbolo);
                            }
                            //SI ES TIPO DE DATO O VARIABLE
                            if (simbolo.getTipo().matches("Tipo_Dato") || simbolo.getTipo().matches("Identificador")) {
                                Utilidades.Errores.crearErrorSintactico(10, simbolo);
                            }
                        }
                    }
                }
            }

            //COMANDOS DESPUES DE END
            if (elPatron.contains("FIN")) {
                despuesDeEnd = Tabla.buscarComandosDespuesDe(tablaSimbolos, primerLimite);
                if (despuesDeEnd.size() != 0) {
                    for (int i = 0; i < despuesDeEnd.size(); i++) {
                        simbolo = despuesDeEnd.get(i);
                        String lexema = simbolo.getToken();
                        if (!lexema.matches(Diccionario.REGEX[10])) //SOLO SE ACEPTA COMENTARIOS
                        {
                            //solo crea errores para comandos exactos
                            if (lexema.matches(Diccionario.REGEX[14])) {
                                Utilidades.Errores.crearErrorSintactico(78, simbolo);
                            }
                            if (simbolo.getTipo().matches("Tipo_Dato") || simbolo.getTipo().matches("Identificador")) {
                                Utilidades.Errores.crearErrorSintactico(79, simbolo);
                            }
                        }
                    }
                }
            }
        }

    }
    
        //Todo lo no identificado se vuelve un identificador automaticamente
    //con el objetivo de validar con mayor rigor estos identificadores aqui
    //si se detecta error se remueve de la tabla de simbolos y no podra ser usado
    //para asignar valores.
    private void validarIdentificadores(ArrayList<Simbolo> tablaSimbolos) {
        System.out.println("\nValidando identificadores...");

        ArrayList<Simbolo> simbolosIdentificador = new ArrayList<>();
        simbolosIdentificador = Tabla.encontrarTodos(tablaSimbolos, "tipo", "Identificador", 0, tablaSimbolos.size());

        int iterador;
        int indiceReal;
        Simbolo simbolo;
        String lexema;

        for (iterador = 0; iterador < simbolosIdentificador.size(); iterador++) {
            simbolo = simbolosIdentificador.get(iterador);
            lexema = simbolo.getToken();
            indiceReal = tablaSimbolos.indexOf(simbolo);

            //si falla, crea el error, ademas se setea la variable en nula para que no
            //almacene ninguna informacion durante posteriores validaciones
            if (!lexema.matches(Diccionario.REGEX[0]))//mas 20 caracteres
            {
                Utilidades.Errores.crearErrorSintactico(25, simbolo);
                simbolo.setVariable(null);
            } else if (lexema.matches(Diccionario.REGEX[23]))//letras en mayuscula
            {
                Utilidades.Errores.crearErrorSintactico(26, simbolo);
                simbolo.setVariable(null);
            } else if (!lexema.matches(Diccionario.REGEX[1]))//no empieza con letra
            {
                Utilidades.Errores.crearErrorSintactico(27, simbolo);
                simbolo.setVariable(null);

            } else if (!lexema.matches(Diccionario.REGEX[4]))//usa caracteres especiales
            {
                Utilidades.Errores.crearErrorSintactico(28, simbolo);
                simbolo.setVariable(null);

            } else if (!lexema.matches(Diccionario.REGEX[2]))//comienza con guion bajo
            {
                Utilidades.Errores.crearErrorSintactico(29, simbolo);
                simbolo.setVariable(null);
            } else if (!lexema.matches(Diccionario.REGEX[3]))//termina con guion bajo
            {
                Utilidades.Errores.crearErrorSintactico(82, simbolo);
                simbolo.setVariable(null);

                //simbolo.setTipo("Unknow");
                //tablaSimbolos.remove(indiceReal);
                //iterador = 0;
            }
            //ES PALABRA RESERVADA: SE VALIDA EN DECLARACION DE VARIABLES.
        }
    }
    
    
    //Esta validacion solo se hace en la seccion de variables
    private void encontrarIdentificadoresDuplicados(ArrayList<Simbolo> tablaSimbolos) {
        System.out.println("\nBuscando identificadores duplicados...");

        //busca todos los identificadores SOLO en la seccion de variables
        ArrayList<Simbolo> identificadoresTODO = new ArrayList<>();
        identificadoresTODO = Tabla.encontrarTodos(tablaSimbolos, "varDeclarada", "True", 0, tablaSimbolos.size());

        //se aplica la tecnica para encontrar simbolos duplicados
        //NO ES VALIDO QUE SE REPITA EL IDENTIFICADOR DE UNA VARIABLE Y UNA ETIQUETA TAMBIEN
        ArrayList<Simbolo> variablesDuplicadas = new ArrayList<>();
        variablesDuplicadas = Tabla.encontrarDuplicados(identificadoresTODO);

        for (int iterador = 0; iterador < variablesDuplicadas.size(); iterador++) {
            Simbolo simbolo = variablesDuplicadas.get(iterador);
            int indiceReal = tablaSimbolos.indexOf(simbolo);
            Simbolo contextoSimbolo[] = Tabla.getContextoSimbolo(tablaSimbolos, indiceReal);
            Simbolo simboloSiguiente = contextoSimbolo[2];

            if (simboloSiguiente.getToken().equals(":")) {
                Utilidades.Errores.crearErrorSintactico(35, simbolo);
            } else {
                Utilidades.Errores.crearErrorSintactico(33, simbolo);
            }

            //se le remueve su estatus de identificador y variable
            tablaSimbolos.get(indiceReal).setTipo("Unknow");
            tablaSimbolos.get(indiceReal).setVariable(null);
        }
    }

    //validar todos aquellos comandos que no deben llevar nada mas en la linea
    private void validarComandosSolitarios(ArrayList<Simbolo> tablaSimbolos, int seccionComandos[]) {
        //si no hay seccion de comandos se retorna de inmediato
        if (seccionComandos[0] == -1) {
            return;
        }

        System.out.println("\nValidando comandos solitarios...");

        Simbolo[] contextoSimbolo;
        Simbolo simboloAnterior;
        Simbolo simboloActual;
        Simbolo simboloSiguiente;

        ArrayList<Simbolo> simbolosSolitarios = new ArrayList<>();
        simbolosSolitarios = Tabla.encontrarTodos(tablaSimbolos, "lexema", Diccionario.REGEX[29], 0, tablaSimbolos.size());

        for (int iterador = 0; iterador < simbolosSolitarios.size(); iterador++) {
            int indiceReal = tablaSimbolos.indexOf(simbolosSolitarios.get(iterador));

            contextoSimbolo = Tabla.getContextoSimbolo(tablaSimbolos, indiceReal);
            simboloAnterior = contextoSimbolo[0];
            simboloActual = contextoSimbolo[1];
            simboloSiguiente = contextoSimbolo[2];

            //si algun simbolo es nulo el valor (-1) vuelve imposible la coincidencia
            int lineaActual = -1;
            int lineaAnterior = -1;
            int lineaSiguiente = -1;

            lineaActual = contextoSimbolo[1].getPosicionLinea();
            if (simboloAnterior != null) {
                lineaAnterior = contextoSimbolo[0].getPosicionLinea();
            }
            if (simboloSiguiente != null) {
                lineaSiguiente = contextoSimbolo[2].getPosicionLinea();
            }

            switch (simboloActual.getToken()) {
                case "BEGIN" -> {
                    if (lineaAnterior == lineaActual) {
                        Utilidades.Errores.crearErrorSintactico(83, simboloAnterior);
                    }
                    if (lineaSiguiente == lineaActual) {
                        Utilidades.Errores.crearErrorSintactico(83, simboloSiguiente);
                    }
                }
                case "END" -> {
                    if (lineaAnterior == lineaActual) {
                        Utilidades.Errores.crearErrorSintactico(84, simboloAnterior);
                    }
                    if (lineaSiguiente == lineaActual) {
                        Utilidades.Errores.crearErrorSintactico(84, simboloSiguiente);
                    }
                }
                case "ELSE" -> {
                    if (lineaAnterior == lineaActual) {
                        Utilidades.Errores.crearErrorSintactico(86, simboloAnterior);
                    }
                    if (lineaSiguiente == lineaActual) {
                        Utilidades.Errores.crearErrorSintactico(86, simboloSiguiente);
                    }
                }
                case "THEN" -> {
                    if (lineaSiguiente == lineaActual) {
                        Utilidades.Errores.crearErrorSintactico(87, simboloSiguiente);
                    }
                }
                case "DO" -> {
                    if (lineaSiguiente == lineaActual) {
                        Utilidades.Errores.crearErrorSintactico(88, simboloSiguiente);
                    }
                }
                case ":" -> {
                    if (lineaAnterior == lineaActual) {
                        //tambien se valida que lo anterior no sea identificador
                        if (Diccionario.esPalabraReservada(simboloAnterior.getToken())) {
                            Utilidades.Errores.crearErrorSintactico(85, simboloAnterior);
                        }
                    }
                    if (lineaSiguiente == lineaActual) {
                        Utilidades.Errores.crearErrorSintactico(85, simboloSiguiente);
                    }
                }
            }

        }
    }
    
        private ArrayList<Simbolo> encontrarDeclaraciones(ArrayList<Simbolo> tablaSimbolos, int seccionVariables[]) {
        //si no hay seccion de variables se retorna de inmediato
        if (seccionVariables[0] == -1) {
            return tablaSimbolos;
        }
        System.out.println("\nGuardando variables declaradas...");

        ArrayList<int[]> listaDeclaraciones = new ArrayList<>();
        ArrayList<Simbolo> laDeclaracion = new ArrayList<>();
        if (seccionVariables[1] != -1) {
            listaDeclaraciones = Tabla.listarTodasLasUbicacionesDe(tablaSimbolos, "Declaracion", 0, seccionVariables[1]);
        }
        if (seccionVariables[1] == -1) {
            listaDeclaraciones = Tabla.listarTodasLasUbicacionesDe(tablaSimbolos, "Declaracion", 0, tablaSimbolos.size() - 1);
        }

        ArrayList<Integer> lineasAlgol = Tabla.lineasAlgol(tablaSimbolos);

        Simbolo[] contextoSimbolo;
        Simbolo simboloAnterior;
        Simbolo simboloActual;
        Simbolo simboloSiguiente;
        int[] ubicacionDeclaracion = {0, 0, 0};
        String tipoDatoDeclarado;
        boolean declaracionValida = true;

        //se itera por la lista de todas las declaraciones encontradas
        for (int iterador = 0; iterador < listaDeclaraciones.size(); iterador++) {
            ubicacionDeclaracion = listaDeclaraciones.get(iterador);
            laDeclaracion = Tabla.getSimbolosDesdeHasta(tablaSimbolos, ubicacionDeclaracion[0], ubicacionDeclaracion[1]);

            //se itera por la declaracion encontrada
            for (int iterador2 = 0; iterador2 < laDeclaracion.size(); iterador2++) {
                tipoDatoDeclarado = laDeclaracion.get(0).getToken();
                int indiceReal = tablaSimbolos.indexOf(laDeclaracion.get(iterador2));
                contextoSimbolo = Tabla.getContextoSimbolo(tablaSimbolos, indiceReal);
                simboloAnterior = contextoSimbolo[0];
                simboloActual = contextoSimbolo[1];
                simboloSiguiente = contextoSimbolo[2];

                if (!lineasAlgol.contains(simboloActual.getPosicionLinea())) {
                    switch (simboloActual.getTipo()) {
                        //si se encuentra tipo de dato
                        case "Tipo_Dato" -> {
                            if (simboloAnterior != null) {
                                //se valida que atras NO haya identificador (deberia haber un punto y coma antes)
                                if (simboloAnterior.getTipo().matches("Identificador")) {
                                    Utilidades.Errores.crearErrorSintactico(2, simboloActual);
                                }

                                //se valida que atras NO haya tipo de dato (deberia haber punto y coma)
                                if (simboloAnterior.getTipo().matches("Tipo_Dato")) {
                                    Utilidades.Errores.crearErrorSintactico(2, simboloActual);
                                }
                            }
                            if (simboloSiguiente != null) {
                                //se valida que adelante NO haya otro tipo de dato (deberia haber punto y coma antes)
                                if (simboloSiguiente.getTipo().matches("Tipo_Dato")) {
                                    Utilidades.Errores.crearErrorSintactico(30, simboloActual);
                                }

                            }

                        }
                        //si se encuentra identificador
                        case "Identificador" -> {
                            //Se setea el objeto variable como declarado y se guarda el tipo de dato.
                            simboloActual.getVariable().setVarDeclarada(true);
                            simboloActual.getVariable().setVarTipoDeDato(tipoDatoDeclarado);
                        }
                        default -> {
                            //si encuentra palabra reservada Mingol o Algol es error
                            if (simboloActual.getTipo().matches("(Mingol|Algol|INICIO_PROGRAMA|FIN_PROGRAMA|Bloque_IF|Bloque_FOR)")) {
                                Utilidades.Errores.crearErrorSintactico(30, simboloActual);
                            }
                        }
                    }
                }
            }
        }

        return tablaSimbolos;
    }

    private ArrayList<Simbolo> encontrarEtiquetas(ArrayList<Simbolo> tablaSimbolos, int[] seccionComandos) {
        //si no hay seccion de comandos se retorna de inmediato
        if (seccionComandos[0] == -1) {
            return tablaSimbolos;
        }

        System.out.println("\nGuardando etiquetas declaradas...");

        ArrayList<Simbolo> listaEtiquetas = new ArrayList<>();
        if (seccionComandos[1] != -1) {
            listaEtiquetas = Tabla.encontrarTodos(tablaSimbolos, "tipo", "Etiqueta", seccionComandos[0], seccionComandos[1]);
            if (seccionComandos[1] == -1) {
                listaEtiquetas = Tabla.encontrarTodos(tablaSimbolos, "tipo", "Etiqueta", seccionComandos[0], tablaSimbolos.size());
            }

            ArrayList<Integer> lineasAlgol = Tabla.lineasAlgol(tablaSimbolos);

            Simbolo[] contextoSimbolo;
            Simbolo simboloAnterior;
            Simbolo simboloActual;
            Simbolo simboloSiguiente;

            for (int iterador1 = 0; iterador1 < listaEtiquetas.size(); iterador1++) {
                simboloActual = listaEtiquetas.get(iterador1);
                int indiceRealActual = tablaSimbolos.indexOf(simboloActual);
                contextoSimbolo = Tabla.getContextoSimbolo(tablaSimbolos, indiceRealActual);
                simboloAnterior = contextoSimbolo[0];
                int indiceRealAnterior = tablaSimbolos.indexOf(simboloAnterior);

                if (simboloAnterior.getTipo().matches("Identificador")) {
                    tablaSimbolos.get(indiceRealAnterior).getVariable().setVarDeclarada(true);
                    tablaSimbolos.get(indiceRealAnterior).getVariable().setVarTipoDeDato("Etiqueta");

                    //se valida que no hayan mas identficadores en la misma linea
                    int posLineaIdentificador = simboloAnterior.getPosicionLinea();
                    contextoSimbolo = Tabla.iterarContextoSimbolo(tablaSimbolos, indiceRealAnterior, -1);
                    simboloAnterior = contextoSimbolo[0];
                    if (simboloAnterior != null) {
                        if (simboloAnterior.getPosicionLinea() == posLineaIdentificador) {
                            Utilidades.Errores.crearErrorSintactico(98, simboloAnterior);
                        }
                    }

                } else { //si el simbolo anterior a una etiqueta no es identificador, es error
                    if (!simboloAnterior.getTipo().matches("Unknow")) {
                        Utilidades.Errores.crearErrorSintactico(30, simboloAnterior);
                    }
                }

            }

        }
        return tablaSimbolos;
    }

    private void encontrarDeclaracionesDespuesDeSeccionVariables(ArrayList<Simbolo> tablaSimbolos, int[] seccionComandos) {
        //si no hay seccion de comandos se retorna de inmediato
        if (seccionComandos[0] == -1) {
            return;
        }

        System.out.println("\nBuscando declaraciones de variables despues de seccion de variables...");

        ArrayList<Simbolo> listaMalasDeclaraciones = new ArrayList<>();
        listaMalasDeclaraciones = Tabla.encontrarTodos(tablaSimbolos, "tipo", "Tipo_Dato", seccionComandos[0], seccionComandos[1]);

        int indiceReal;
        String lexemaObjetivo;
        String lexemaActual;

        for (int iterador = 0; iterador < listaMalasDeclaraciones.size(); iterador++) {

            indiceReal = tablaSimbolos.indexOf(listaMalasDeclaraciones.get(iterador));
            Simbolo simboloActual = Tabla.getSimbolo(tablaSimbolos, indiceReal);
            Utilidades.Errores.crearErrorSintactico(11, simboloActual);

            if (tablaSimbolos.get(indiceReal + 1).getTipo().matches("Identificador")) {
                tablaSimbolos.get(indiceReal + 1).setVariable(null);//se remueve su variable como signo de declaracion invalida.
            }
        }
    }

    private void validarNumeros(ArrayList<Simbolo> tablaSimbolos) {

        System.out.println("\nValidando enteros y decimales...");

        ArrayList<Simbolo> listaNumeros = new ArrayList<>();
        listaNumeros = Tabla.encontrarTodos(tablaSimbolos, "tipo", "(Entero|Decimal)", 0, tablaSimbolos.size() - 1);

        int indiceReal;

        for (int iterador = 0; iterador < listaNumeros.size(); iterador++) {

            indiceReal = tablaSimbolos.indexOf(listaNumeros.get(iterador));
            Simbolo[] contextoSimbolo = Tabla.getContextoSimbolo(tablaSimbolos, indiceReal);
            Simbolo simboloAnterior = contextoSimbolo[0];
            Simbolo simboloActual = contextoSimbolo[1];
            Simbolo simboloSiguiente = contextoSimbolo[2];

            switch (simboloActual.getTipo()) {
                case "Entero" -> {
                    //validar rango
                    try {
                        int valorSimbolo = Integer.valueOf(simboloActual.getToken());
                        if (valorSimbolo > 32767 || valorSimbolo < -32768) {
                            Utilidades.Errores.crearErrorSintactico(19, simboloActual);
                        }
                    } catch (Exception e) //si el casteo falla, el numero esta fuera de los limites igualmente.
                    {
                        Utilidades.Errores.crearErrorSintactico(19, simboloActual);
                    }

                    if (simboloSiguiente != null) {
                        //Siendo entero validar que no tenga "," al lado
                        if (simboloSiguiente.getToken().equals(",") || simboloAnterior.getToken().equals(",")) {
                            Utilidades.Errores.crearErrorSintactico(18, simboloSiguiente);
                        }
                    }
                }

                case "Decimal" -> {
                    //validar rango
                    try {

                        if (simboloActual.getToken().matches(Diccionario.REGEX[34])) {
                            Utilidades.Errores.crearErrorSintactico(21, simboloActual);
                        }

                        double valorDecimalSimbolo = Double.valueOf(simboloActual.getToken());
                        if (valorDecimalSimbolo > 32767.99 || valorDecimalSimbolo < -32768.00) {
                            Utilidades.Errores.crearErrorSintactico(20, simboloActual);
                        }
                    } catch (Exception e) //si el casteo falla, el numero esta fuera de los limites igualmente.
                    {
                        Utilidades.Errores.crearErrorSintactico(20, simboloActual);
                    }
                }
            }

        }
    }
    
    


    private void validarGOTO(ArrayList<Simbolo> tablaSimbolos) {
        
        System.out.println("\nValidando comando GOTO...");

        ArrayList<Simbolo> listaGOTOs = new ArrayList<>();
        listaGOTOs = Tabla.encontrarTodos(tablaSimbolos, "lexema", "GOTO", 0, tablaSimbolos.size() - 1);

        int indiceReal;
        for (int iterador = 0; iterador < listaGOTOs.size(); iterador++) {

            indiceReal = tablaSimbolos.indexOf(listaGOTOs.get(iterador));
            Simbolo[] contextoSimbolo = Tabla.getContextoSimbolo(tablaSimbolos, indiceReal);
            Simbolo simboloSiguiente = contextoSimbolo[2];
            Simbolo simboloAuxiliar = Tabla.getSimbolo(tablaSimbolos, indiceReal + 2);

            try {
                String tipoSimbolo = simboloSiguiente.getVariable().getVarTipoDeDato();
                boolean estaDeclarada = simboloSiguiente.getVariable().isVarDeclarada();

                //se valida que este declarada y el identificador corresponda a una etiqueta
                if (estaDeclarada == false || !tipoSimbolo.matches("Etiqueta")) {
                    Utilidades.Errores.crearErrorSintactico(74, simboloSiguiente);
                }

                //se valida que contenga ";"
                if (!simboloAuxiliar.getToken().matches(";")) {
                    //a menos que este detras de un comando que lo prohiba
                    if (!simboloAuxiliar.getToken().matches(Diccionario.REGEX[30])) {
                        Utilidades.Errores.crearErrorSintactico(2, simboloSiguiente);
                    }
                }

            } catch (Exception e) {
                if (simboloSiguiente != null) {
                    Utilidades.Errores.crearErrorSintactico(74, simboloSiguiente);
                } else {
                    Utilidades.Errores.crearErrorSintactico(99, simboloSiguiente);
                }
            }
        }
    }

    private void validarSKIP(ArrayList<Simbolo> tablaSimbolos) {
        System.out.println("\nValidando comando SKIP...");
        ArrayList<Simbolo> listaIguales = new ArrayList<>();
        listaIguales = Tabla.encontrarTodos(tablaSimbolos, "lexema", "SKIP", 0, tablaSimbolos.size() - 1);

        int indiceReal;
        Simbolo simboloActual = null;
        Simbolo simboloSiguiente = null;
        String lexemaSig = null;

        for (int iterador = 0; iterador < listaIguales.size(); iterador++) {
            try {
                indiceReal = tablaSimbolos.indexOf(listaIguales.get(iterador));
                simboloActual = Tabla.getSimbolo(tablaSimbolos, indiceReal);
                simboloSiguiente = Tabla.getSimbolo(tablaSimbolos, indiceReal + 1);
                lexemaSig = simboloSiguiente.getToken();

                if (lexemaSig.matches(Diccionario.REGEX[30])) {
                    continue; //si este skip contiene un comando que no debe llevar ; despues, se ignora.
                } else {
                    //caso contrario, si este skip no contiene ;
                    if (!lexemaSig.matches(";")) {
                        Utilidades.Errores.crearErrorSintactico(75, simboloActual);
                    }
                }
            } catch (Exception e) {
                Utilidades.Errores.crearErrorSintactico(75, simboloActual);
            }
        }
    }

    private void validarRead(ArrayList<Simbolo> tablaSimbolos) {
        System.out.println("\nValidando comando read...");

        ArrayList<int[]> listaReads = new ArrayList<>();
        ArrayList<Simbolo> elRead = new ArrayList<>();
        listaReads = Tabla.listarTodasLasUbicacionesDe(tablaSimbolos, "read", 0, tablaSimbolos.size() - 1);

        int indiceReal;
        for (int iterador = 0; iterador < listaReads.size(); iterador++) {
            elRead = Tabla.getSimbolosDesdeHasta(tablaSimbolos, listaReads.get(iterador)[0], listaReads.get(iterador)[1]);

            for (int iterador2 = 0; iterador2 < elRead.size(); iterador2++) {

                indiceReal = tablaSimbolos.indexOf(elRead.get(iterador2));
                Simbolo[] contextoSimbolo = Tabla.getContextoSimbolo(tablaSimbolos, indiceReal);
                Simbolo simboloAnterior = contextoSimbolo[0];
                Simbolo simboloActual = contextoSimbolo[1];
                Simbolo simboloSiguiente = contextoSimbolo[2];

                try {
                    switch (simboloActual.getToken()) {
                        case "read" -> {
                            if (!simboloSiguiente.getToken().matches("\\(")) {
                                Utilidades.Errores.crearErrorSintactico(37, simboloActual);
                            }
                        }
                        case "(" -> {
                            if (!simboloSiguiente.getTipo().matches("Identificador")) {
                                Utilidades.Errores.crearErrorSintactico(100, simboloActual);
                            }
                        }
                        case ")" -> {
                            if (!simboloAnterior.getTipo().matches("Identificador")) {
                                Utilidades.Errores.crearErrorSintactico(100, simboloActual);
                            }
                            if (!simboloSiguiente.getToken().matches(";")) {
                                //se valida que no sean comados sin punto y coma antes
                                if (simboloSiguiente.getToken().matches(Diccionario.REGEX[30])) {
                                    continue;
                                }
                                Utilidades.Errores.crearErrorSintactico(2, simboloActual);
                            }
                        }
                        case ";" -> {
                            if (!simboloAnterior.getToken().matches("\\)")) {
                                Utilidades.Errores.crearErrorSintactico(37, simboloActual);
                            }
                        }
                        default -> {
                            if (simboloActual.getTipo().matches("Identificador")) {

                                //se verifica si esta declarada
                                if (simboloActual.getVariable().isVarDeclarada() == false) {
                                    Utilidades.Errores.crearErrorSintactico(38, simboloActual);
                                }

                                //lo unico que puede estar a los lados de la variable es el parentesis, cualquier otra cosa es error
                                if (!simboloSiguiente.getTipo().matches("Agrupacion") || !simboloAnterior.getTipo().matches("Agrupacion")) {

                                    if (simboloSiguiente.getToken().matches(";") || simboloAnterior.getToken().matches("read")) {
                                        Utilidades.Errores.crearErrorSintactico(37, simboloActual);
                                    } else {
                                        Utilidades.Errores.crearErrorSintactico(36, simboloActual);
                                    }
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    continue;
                }
            }
        }
    }

    private void validarPrint(ArrayList<Simbolo> tablaSimbolos) {

        System.out.println("\nValidando comando print...");

        ArrayList<int[]> listaPrints = new ArrayList<>();
        ArrayList<Simbolo> elPrint = new ArrayList<>();
        listaPrints = Tabla.listarTodasLasUbicacionesDe(tablaSimbolos, "print", 0, tablaSimbolos.size() - 1);

        int indiceReal = -1;
        int mode = 0;
        for (int iterador = 0; iterador < listaPrints.size(); iterador++) {
            elPrint = Tabla.getSimbolosDesdeHasta(tablaSimbolos, listaPrints.get(iterador)[0], listaPrints.get(iterador)[1]);

            //PRIMER PASO: INTENTAR DETERMINAR EL MODO DEL PRINT.
            int numeroLiterales = -1;
            int numeroNewlines = -1;
            int numeroIdentificadores = -1;

            numeroLiterales = Tabla.getNumeroSimbolos(elPrint, "lexema", "\"", 0, elPrint.size());
            numeroNewlines = Tabla.getNumeroSimbolos(elPrint, "lexema", "newline", 0, elPrint.size());
            numeroIdentificadores = Tabla.getNumeroSimbolos(elPrint, "tipo", "Identificador", 0, elPrint.size());

            //se detectan combinaciones de modos para descartarlos de inmediato
            if (numeroLiterales != 0 && (numeroNewlines != 0 || numeroIdentificadores != 0)) {
                mode = -1;
            }
            if (numeroNewlines != 0 && (numeroLiterales != 0 || numeroIdentificadores != 0)) {
                mode = -1;
            }
            if (numeroIdentificadores != 0 && (numeroLiterales != 0 || numeroNewlines != 0)) {
                mode = -1;
            }

            for (int iterador2 = 0; iterador2 < elPrint.size(); iterador2++) {

                indiceReal = tablaSimbolos.indexOf(elPrint.get(iterador2));
                Simbolo simboloActual = Tabla.getSimbolo(tablaSimbolos, indiceReal);

                if (mode == -1) {
                    Utilidades.Errores.crearErrorSintactico(106, simboloActual);
                    mode = -2; //no volver a entrar
                    break;
                }

                if (numeroLiterales == 0 && numeroNewlines == 0 && numeroIdentificadores == 0) {
                    Utilidades.Errores.crearErrorSintactico(105, simboloActual);
                    break;
                }

                if (numeroLiterales > 0) {
                    mode = 1;
                } else {
                    if (numeroNewlines > 0) {
                        mode = 2;
                    } else {
                        if (numeroIdentificadores > 0) {
                            mode = 3;
                        }
                    }
                }

                Simbolo[] contextoSimbolo = Tabla.getContextoSimbolo(elPrint, iterador2);
                Simbolo simboloAnterior = contextoSimbolo[0];
                Simbolo simboloSiguiente = contextoSimbolo[2];

                //se realizaran evaluaciones un tanto diferentes dependiendo
                //del modo del print.
                try {
                    switch (mode) {

                        case 1 -> {//modo de literales

                            switch (simboloActual.getToken()) {

                                case "print" -> {
                                    if (!simboloSiguiente.getToken().matches("\\(")) {
                                        Utilidades.Errores.crearErrorSintactico(42, simboloSiguiente);
                                    }
                                }
                                case "(" -> {
                                    if (simboloSiguiente.getToken().matches("\\)")) {
                                        Utilidades.Errores.crearErrorSintactico(105, simboloSiguiente);
                                    } else {
                                        if (simboloAnterior.getToken().matches("\\(") || simboloSiguiente.getToken().matches("\\(")) {
                                            Utilidades.Errores.crearErrorSintactico(107, simboloActual);
                                        }
                                    }
                                }
                                
                                case "\"" -> {
                                    if (!simboloSiguiente.getToken().matches("\"")) {
                                        if (!simboloAnterior.getToken().matches("\"")) {
                                            Utilidades.Errores.crearErrorSintactico(45, simboloSiguiente);
                                        }
                                    }
                                }
                                
                                case ")" -> {
                                    if (simboloSiguiente == null) {
                                        Utilidades.Errores.crearErrorSintactico(2, simboloActual);
                                    } else {

                                        if (simboloSiguiente.getToken().matches("\\)") || simboloAnterior.getToken().matches("\\)")) {
                                            Utilidades.Errores.crearErrorSintactico(107, simboloActual);
                                        } else {
                                            //si no aparecen los dos puntos, debemos validar que 
                                            //sea por los comandos que lo prohiben
                                            if (!simboloSiguiente.getToken().matches(";")) {
                                                if (!simboloSiguiente.getToken().matches(Diccionario.REGEX[30])) {
                                                    Utilidades.Errores.crearErrorSintactico(2, simboloActual);
                                                }
                                            }

                                        }
                                    }
                                    if (simboloAnterior.getToken().matches("\\(")) {
                                        Utilidades.Errores.crearErrorSintactico(105, simboloAnterior);
                                    }
                                }
                                case ";" -> {
                                    if (!simboloAnterior.getToken().matches("\\)")) {
                                        Utilidades.Errores.crearErrorSintactico(42, simboloActual);
                                    }
                                }

                            }

                        }

                        case 2 -> {//modo de newlines

                            switch (simboloActual.getToken()) {
                                case "print" -> {
                                    if (!simboloSiguiente.getToken().matches("\\(")) {
                                        Utilidades.Errores.crearErrorSintactico(42, simboloSiguiente);
                                    }
                                }
                                case "(" -> {
                                    if (simboloAnterior.getToken().matches("\\(")) {
                                        Utilidades.Errores.crearErrorSintactico(108, simboloAnterior);
                                    } else {

                                        if (simboloSiguiente.getToken().matches("\\(")) {
                                            Utilidades.Errores.crearErrorSintactico(108, simboloSiguiente);
                                        } else {

                                            if (!simboloSiguiente.getToken().matches("newline")) {
                                                Utilidades.Errores.crearErrorSintactico(46, simboloSiguiente);
                                            }

                                        }

                                    }
                                    if (simboloSiguiente.getToken().matches("\\)")) {
                                        Utilidades.Errores.crearErrorSintactico(105, simboloSiguiente);
                                    }
                                }
                                case ")" -> {
                                    if (simboloSiguiente == null) {
                                        Utilidades.Errores.crearErrorSintactico(2, simboloActual);
                                    } else {
                                        if (simboloAnterior.getToken().matches("\\)") || simboloSiguiente.getToken().matches("\\)")) {
                                            Utilidades.Errores.crearErrorSintactico(108, simboloActual);
                                        } else {

                                            if (!simboloSiguiente.getToken().matches(";")) {
                                                if (!simboloSiguiente.getToken().matches(Diccionario.REGEX[30])) {
                                                    Utilidades.Errores.crearErrorSintactico(2, simboloActual);
                                                }
                                            } else {
                                                if (!simboloAnterior.getToken().matches("newline")) {
                                                    Utilidades.Errores.crearErrorSintactico(46, simboloAnterior);
                                                }
                                            }
                                        }
                                    }

                                    if (simboloAnterior.getToken().matches("\\(")) {
                                        Utilidades.Errores.crearErrorSintactico(105, simboloAnterior);
                                    }
                                }
                                case ";" -> {
                                    if (!simboloAnterior.getToken().matches("\\)")) {
                                        Utilidades.Errores.crearErrorSintactico(42, simboloAnterior);
                                    }
                                }
                            }

                        }

                        case 3 -> {//modo de variables

                            switch (simboloActual.getToken()) {
                                case "print" -> {
                                    if (!simboloSiguiente.getToken().matches("\\(")) {
                                        Utilidades.Errores.crearErrorSintactico(42, simboloSiguiente);
                                    }
                                }
                                case "(" -> {
                                    if (!simboloSiguiente.getToken().matches("\\(")) {
                                        if (!simboloAnterior.getToken().matches("\\(")) {
                                            Utilidades.Errores.crearErrorSintactico(103, simboloSiguiente);
                                        }
                                    }
                                }
                                case ")" -> {
                                    if (!simboloSiguiente.getToken().matches("\\)")) {
                                        if (!simboloAnterior.getToken().matches("\\)")) {
                                            Utilidades.Errores.crearErrorSintactico(103, simboloSiguiente);
                                        } else {
                                            if (!simboloSiguiente.getToken().matches(";")) {
                                                if (!simboloSiguiente.getToken().matches(Diccionario.REGEX[30])) {
                                                    Utilidades.Errores.crearErrorSintactico(2, simboloActual);
                                                }
                                            }

                                        }
                                    }

                                    if (simboloAnterior.getToken().matches("\\(")) {
                                        Utilidades.Errores.crearErrorSintactico(105, simboloAnterior);
                                    }
                                }
                                case ";" -> {
                                    if (!simboloAnterior.getToken().matches("\\)")) {
                                        Utilidades.Errores.crearErrorSintactico(42, simboloAnterior);
                                    }
                                }

                                default -> {
                                    if (simboloActual.getTipo().matches("Identificador")) {
                                        //se valida la declaracion de todos los identificadores
                                        if (simboloActual.getVariable() == null) {
                                            Utilidades.Errores.crearErrorSintactico(38, simboloActual);
                                        } else if (simboloActual.getVariable().isVarDeclarada() == false) {
                                            Utilidades.Errores.crearErrorSintactico(38, simboloActual);
                                        }
                                    }
                                }
                            }
                        }
                    }

                } catch (Exception e) {
                    continue;
                }
            }

        }
    }

    private void validarIF(ArrayList<Simbolo> tablaSimbolos) {
        System.out.println("\nValidando comando IF...");

        ArrayList<Simbolo> listaIF = new ArrayList<>();
        listaIF = Tabla.encontrarTodos(tablaSimbolos, "tipo", "Bloque_IF", 0, tablaSimbolos.size());

        int indiceBloque;
        int indiceReal;
        Simbolo simboloActual = null;
        Simbolo simboloAnterior = null;
        Simbolo simboloSiguiente = null;
        Simbolo simboloAux = null;

        Simbolo[] contextoBloque = null;
        //CICLO 1: VALIDES DEL BLOQUE.
        //Valida que si hay THEN, haya IF, o si hay IF haya FI, etc.
        for (int iterador = 0; iterador < listaIF.size(); iterador++) {

            contextoBloque = Tabla.getContextoSimbolo(listaIF, iterador);
            simboloAnterior = contextoBloque[0];
            simboloActual = contextoBloque[1];
            simboloSiguiente = contextoBloque[2];
            indiceBloque = listaIF.indexOf(simboloActual);
            indiceReal = tablaSimbolos.indexOf(simboloActual);

            iterador = indiceBloque;

            try {
                switch (simboloActual.getToken()) {

                    case "IF" -> {
                        if (simboloSiguiente == null ||!simboloSiguiente.getToken().matches("THEN")) {
                            Utilidades.Errores.crearErrorSintactico(66, simboloActual);
                        }

                        //se valida que IF tenga un FI.
                        simboloAux = Tabla.getSimbolo(listaIF, (indiceBloque + 2));
                        if (simboloAux == null || simboloAux.getToken().matches("ELSE")) {
                            simboloAux = Tabla.getSimbolo(listaIF, (indiceBloque + 3));
                        }

                        if (simboloAux == null || !simboloAux.getToken().matches("FI")) {
                            Utilidades.Errores.crearErrorSintactico(67, simboloActual);
                        }
                    }

                    case "THEN" -> {
                        if (simboloAnterior == null || !simboloAnterior.getToken().matches("IF")) {
                            Utilidades.Errores.crearErrorSintactico(73, simboloActual);

                        }

                        if (simboloSiguiente == null || !simboloSiguiente.getToken().matches("ELSE")) {
                            //ignoramos la falta the ELSE ya que es opcional, buscamos FI.
                            if (simboloSiguiente == null || !simboloSiguiente.getToken().matches("FI")) {
                                Utilidades.Errores.crearErrorSintactico(109, simboloActual);
                            }
                        }
                    }

                    case "ELSE" -> {
                        if (simboloAnterior == null || !simboloAnterior.getToken().matches("THEN")) {
                            Utilidades.Errores.crearErrorSintactico(110, simboloActual);
                        }

                        if (simboloSiguiente == null || !simboloSiguiente.getToken().matches("FI")) {
                            Utilidades.Errores.crearErrorSintactico(112, simboloActual);

                        }

                        //nos aseguramos que este ELSE pertenezca a un IF
                        simboloAux = Tabla.getSimbolo(listaIF, (indiceBloque - 2));
                        if (simboloAux == null || !simboloAux.getToken().matches("IF")) {
                            Utilidades.Errores.crearErrorSintactico(111, simboloActual);

                        }
                    }

                    case "FI" -> {
                        if (simboloAnterior == null || !simboloAnterior.getToken().matches("THEN")) {
                            //entonces podria haber un ELSE
                            simboloAux = Tabla.getSimbolo(listaIF, (indiceBloque - 2));
                            if (simboloAux == null || !simboloAux.getToken().matches("THEN")) {
                                Utilidades.Errores.crearErrorSintactico(113, simboloActual);
                            }
                        }

                        //validamos que contenga punto y coma, o que despues haya un comando que la prohiba.
                        simboloAux = Tabla.getSimbolo(tablaSimbolos, (indiceReal + 1));
                        if (simboloAux == null || !simboloAux.getToken().matches("(;|END)")) {
                            Utilidades.Errores.crearErrorSintactico(2, simboloActual);
                        }

                        //nos aseguramos de que este FI pertenezca a un IF
                        simboloAux = Tabla.getSimbolo(listaIF, (indiceBloque - 2));
                        if (simboloAux == null || simboloAux.getToken().matches("THEN")) { //Probablemente habia un else
                            simboloAux = Tabla.getSimbolo(listaIF, (indiceBloque - 3));
                        }

                        if (simboloAux == null || !simboloAux.getToken().matches("IF")) {
                            Utilidades.Errores.crearErrorSintactico(114, simboloActual);
                        }
                    }
                    default -> {
                        continue;
                    }
                }
            } catch (Exception e) {
                continue;
            }
        }

        Simbolo[] contextoTotal = null;
        //CICLO 2: Validez con contexto total
        //Valida la condicion (IF (VALIDA_AQUI) THEN).
        //Valida que entre THEN-FI o ELSE-FI haya al menos un comando
        for (int iterador = 0; iterador < listaIF.size(); iterador++) {

            Simbolo simboloInicio = Tabla.getSimbolo(listaIF, iterador);
            Simbolo simboloFin = Tabla.getSimbolo(listaIF, iterador + 1);
            int posInicio = tablaSimbolos.indexOf(simboloInicio);
            int posFin = tablaSimbolos.indexOf(simboloFin);

            for (int iterador2 = posInicio; iterador2 <= posFin; iterador2++) {
                simboloActual = Tabla.getSimbolo(tablaSimbolos, iterador2);
                indiceReal = tablaSimbolos.indexOf(simboloActual);

                contextoTotal = Tabla.getContextoSimbolo(tablaSimbolos, indiceReal);
                simboloAnterior = contextoTotal[0];
                simboloSiguiente = contextoTotal[2];

                try {
                    switch (simboloActual.getToken()) {

                        case "IF" -> {
                            if (simboloSiguiente == null || !simboloSiguiente.getToken().matches("\\(")) {
                                Utilidades.Errores.crearErrorSintactico(64, simboloSiguiente);
                            }
                        }
                        case "(" -> {
                            if(simboloAnterior.getToken().matches("IF"))
                            {
                                if (!simboloSiguiente.getTipo().matches("Algol|Identificador|Entero|Decimal|Literal")) {
                                    Utilidades.Errores.crearErrorSintactico(65, simboloSiguiente);
                                }
                            }
                        }

                        case ")" -> {
                            if(simboloSiguiente.getToken().matches("THEN"))
                            {
                                if (!simboloAnterior.getTipo().matches("Algol|Identificador|Entero|Decimal|Literal")) {
                                    Utilidades.Errores.crearErrorSintactico(65, simboloAnterior);
                                }
                            }
                        }
                        case "THEN" -> {
                            if (simboloAnterior == null || !simboloAnterior.getToken().matches("\\)")) {
                                Utilidades.Errores.crearErrorSintactico(64, simboloAnterior);
                            }
                            if (simboloSiguiente == null || !simboloSiguiente.getTipo().matches("^(Algol|Mingol|Identificador)$")) {
                                if (simboloSiguiente.getToken().matches("FI")) {
                                    Utilidades.Errores.crearErrorSintactico(70, simboloSiguiente);
                                } else {
                                    if (simboloSiguiente.getToken().matches("ELSE")) {
                                        Utilidades.Errores.crearErrorSintactico(140, simboloSiguiente);
                                    }
                                }
                            }
                            iterador2 = posFin;
                        }

                        case "ELSE" -> {
                            if (simboloSiguiente == null || !simboloSiguiente.getTipo().matches("^(Algol|Mingol|Identificador)$")) {
                                    if (simboloSiguiente.getToken().matches("FI")) {
                                        Utilidades.Errores.crearErrorSintactico(71, simboloSiguiente);
                                    }
                            }
                            iterador2 = posFin;
                        }

                        case "FI" -> {
                            if (simboloAnterior == null || !simboloAnterior.getTipo().matches("^(Mingol|Identificador|Agrupacion|;)$")) {
                                if (simboloAnterior.getToken().matches("THEN")) {
                                    Utilidades.Errores.crearErrorSintactico(70, simboloAnterior);
                                } else {
                                    if (simboloAnterior.getToken().matches("ELSE")) {
                                        Utilidades.Errores.crearErrorSintactico(71, simboloAnterior);
                                    }
                                }
                            }
                        }
                        default -> {
                            if (simboloActual.getTipo().matches("Identificador")) {
                                //se valida la declaracion de todos los identificadores
                                if (simboloActual.getVariable() == null) {
                                    Utilidades.Errores.crearErrorSintactico(38, simboloActual);
                                } else if (simboloActual.getVariable().isVarDeclarada() == false) {
                                    Utilidades.Errores.crearErrorSintactico(38, simboloActual);
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    continue;
                }

            }
        }
    }

    private void validarFOR(ArrayList<Simbolo> tablaSimbolos) {
        System.out.println("\nValidando comando FOR...");

        ArrayList<Simbolo> listaFOR = new ArrayList<>();
        listaFOR = Tabla.encontrarTodos(tablaSimbolos, "tipo", "Bloque_FOR", 0, tablaSimbolos.size());

        int indiceReal;
        Simbolo simboloActual = null;
        Simbolo simboloAnterior = null;
        Simbolo simboloSiguiente = null;
        Simbolo simboloAux = null;

        Simbolo[] contextoBloque = null;
        //CICLO 1: VALIDES DEL BLOQUE.
        //Valida que si hay FOR, hay BY delante, que si hay BY hay FROM detras, etc.
        for (int iterador = 0; iterador < listaFOR.size(); iterador++) {

            contextoBloque = Tabla.getContextoSimbolo(listaFOR, iterador);
            simboloAnterior = contextoBloque[0];
            simboloActual = contextoBloque[1];
            simboloSiguiente = contextoBloque[2];
            indiceReal = listaFOR.indexOf(simboloActual);
            iterador = indiceReal;

            //se ha hecho uso de IFs anidados de esta forma para evitar spamear errores.
            //ya que una sola parte del ciclo mal escrita, rompe toda la estructura valida
            //del bloque.
            try {
                switch (simboloActual.getToken()) {

                    case "FOR" -> {
                        //se valida que FOR tenga un FROM
                        if (simboloSiguiente == null || !simboloSiguiente.getToken().matches("FROM")) {
                            Utilidades.Errores.crearErrorSintactico(59, simboloActual);
                        }
                        //se valida que FOR tenga un BY.
                        simboloAux = Tabla.getSimbolo(listaFOR, (indiceReal + 2));
                        if (simboloAux == null || !simboloAux.getToken().matches("BY")) {
                            Utilidades.Errores.crearErrorSintactico(60, simboloActual);
                        }

                        //se valida que FOR tenga un TO
                        simboloAux = Tabla.getSimbolo(listaFOR, (indiceReal + 3));
                        if (simboloAux == null || !simboloAux.getToken().matches("TO")) {
                            Utilidades.Errores.crearErrorSintactico(61, simboloActual);
                        }

                        //se valida que FOR tenga un DO
                        simboloAux = Tabla.getSimbolo(listaFOR, (indiceReal + 4));
                        if (simboloAux == null || !simboloAux.getToken().matches("DO")) {
                            Utilidades.Errores.crearErrorSintactico(62, simboloActual);
                        }

                        //se valida que FOR tenga un OD
                        simboloAux = Tabla.getSimbolo(listaFOR, (indiceReal + 5));
                        if (simboloAux == null || !simboloAux.getToken().matches("OD")) {
                            Utilidades.Errores.crearErrorSintactico(63, simboloActual);
                        }

                    }

                    case "FROM" -> {
                        //se valida que FROM tenga un FOR
                        if (simboloAnterior == null || !simboloAnterior.getToken().matches("FOR")) {
                            Utilidades.Errores.crearErrorSintactico(115, simboloActual);
                        }
                        if (simboloSiguiente == null || !simboloSiguiente.getToken().matches("BY")) {
                            Utilidades.Errores.crearErrorSintactico(116, simboloActual);
                        }
                        simboloAux = Tabla.getSimbolo(listaFOR, (indiceReal + 2));
                        if (simboloAux == null || !simboloAux.getToken().matches("TO")) {
                            Utilidades.Errores.crearErrorSintactico(117, simboloActual);
                        }

                        simboloAux = Tabla.getSimbolo(listaFOR, (indiceReal + 3));
                        if (simboloAux == null || !simboloAux.getToken().matches("DO")) {
                            Utilidades.Errores.crearErrorSintactico(118, simboloActual);
                        }

                        simboloAux = Tabla.getSimbolo(listaFOR, (indiceReal + 4));
                        if (simboloAux == null || !simboloAux.getToken().matches("OD")) {
                            Utilidades.Errores.crearErrorSintactico(119, simboloActual);
                        }

                    }

                    case "BY" -> {
                        simboloAux = Tabla.getSimbolo(listaFOR, (indiceReal - 2));
                        if (simboloAux == null || !simboloAux.getToken().matches("FOR")) {
                            Utilidades.Errores.crearErrorSintactico(120, simboloActual);
                        }

                        if (simboloAnterior == null || !simboloAnterior.getToken().matches("FROM")) {
                            Utilidades.Errores.crearErrorSintactico(121, simboloActual);
                        }

                        if (simboloSiguiente == null || !simboloSiguiente.getToken().matches("TO")) {
                            Utilidades.Errores.crearErrorSintactico(122, simboloActual);
                        }
                        simboloAux = Tabla.getSimbolo(listaFOR, (indiceReal + 2));
                        if (simboloAux == null || !simboloAux.getToken().matches("DO")) {
                            Utilidades.Errores.crearErrorSintactico(123, simboloActual);
                        }

                        simboloAux = Tabla.getSimbolo(listaFOR, (indiceReal + 3));
                        if (simboloAux == null || !simboloAux.getToken().matches("OD")) {
                            Utilidades.Errores.crearErrorSintactico(124, simboloActual);
                        }

                    }

                    case "TO" -> {
                        simboloAux = Tabla.getSimbolo(listaFOR, (indiceReal - 3));
                        if (simboloAux == null || !simboloAux.getToken().matches("FOR")) {
                            Utilidades.Errores.crearErrorSintactico(125, simboloActual);
                        }

                        simboloAux = Tabla.getSimbolo(listaFOR, (indiceReal - 2));
                        if (simboloAux == null || !simboloAux.getToken().matches("FROM")) {
                            Utilidades.Errores.crearErrorSintactico(126, simboloActual);
                        }

                        if (simboloAnterior == null || !simboloAnterior.getToken().matches("BY")) {
                            Utilidades.Errores.crearErrorSintactico(127, simboloActual);
                        }

                        if (simboloSiguiente == null || !simboloSiguiente.getToken().matches("DO")) {
                            Utilidades.Errores.crearErrorSintactico(128, simboloActual);
                        }

                        simboloAux = Tabla.getSimbolo(listaFOR, (indiceReal + 2));
                        if (simboloAux == null || !simboloAux.getToken().matches("OD")) {
                            Utilidades.Errores.crearErrorSintactico(129, simboloActual);
                        }

                    }

                    case "DO" -> {
                        simboloAux = Tabla.getSimbolo(listaFOR, (indiceReal - 4));
                        if (simboloAux == null || !simboloAux.getToken().matches("FOR")) {
                            Utilidades.Errores.crearErrorSintactico(130, simboloActual);
                        }
                        simboloAux = Tabla.getSimbolo(listaFOR, (indiceReal - 3));
                        if (simboloAux == null || !simboloAux.getToken().matches("FROM")) {
                            Utilidades.Errores.crearErrorSintactico(131, simboloActual);
                        }
                        simboloAux = Tabla.getSimbolo(listaFOR, (indiceReal - 2));
                        if (simboloAux == null || !simboloAux.getToken().matches("BY")) {
                            Utilidades.Errores.crearErrorSintactico(132, simboloActual);
                        }
                        if (simboloAnterior == null || !simboloAnterior.getToken().matches("TO")) {
                            Utilidades.Errores.crearErrorSintactico(133, simboloActual);

                        }
                        if (simboloSiguiente == null || !simboloSiguiente.getToken().matches("OD")) {
                            Utilidades.Errores.crearErrorSintactico(134, simboloActual);
                        }

                    }

                    case "OD" -> {
                        simboloAux = Tabla.getSimbolo(listaFOR, (indiceReal - 5));
                        if (simboloAux == null || !simboloAux.getToken().matches("FOR")) {
                            Utilidades.Errores.crearErrorSintactico(135, simboloActual);
                        }
                        simboloAux = Tabla.getSimbolo(listaFOR, (indiceReal - 4));
                        if (simboloAux == null || !simboloAux.getToken().matches("FROM")) {
                            Utilidades.Errores.crearErrorSintactico(136, simboloActual);
                        }
                        simboloAux = Tabla.getSimbolo(listaFOR, (indiceReal - 3));
                        if (simboloAux == null || !simboloAux.getToken().matches("BY")) {
                            Utilidades.Errores.crearErrorSintactico(137, simboloActual);
                        }
                        simboloAux = Tabla.getSimbolo(listaFOR, (indiceReal - 2));
                        if (simboloAux == null || !simboloAux.getToken().matches("TO")) {
                            Utilidades.Errores.crearErrorSintactico(138, simboloActual);
                        }
                        if (simboloAnterior == null || !simboloAnterior.getToken().matches("DO")) {
                            Utilidades.Errores.crearErrorSintactico(139, simboloActual);
                        }

                    }
                    default -> {
                        continue;
                    }
                }
            } catch (Exception e) {
                continue;
            }
        }

        Simbolo[] contextoTotal = null;
        //CICLO 2: Validez con contexto total
        //Valida los identificadores en el FOR
        for (int iterador = 0; iterador < listaFOR.size(); iterador++) {

            Simbolo simboloInicio = Tabla.getSimbolo(listaFOR, iterador);
            Simbolo simboloFin = Tabla.getSimbolo(listaFOR, iterador + 1);
            int posInicio = tablaSimbolos.indexOf(simboloInicio);
            int posFin = tablaSimbolos.indexOf(simboloFin);

            for (int iterador2 = posInicio; iterador2 <= posFin; iterador2++) {
                simboloActual = Tabla.getSimbolo(tablaSimbolos, iterador2);
                indiceReal = tablaSimbolos.indexOf(simboloActual);

                contextoTotal = Tabla.getContextoSimbolo(tablaSimbolos, indiceReal);
                simboloAnterior = contextoTotal[0];
                simboloSiguiente = contextoTotal[2];

                try {
                    switch (simboloActual.getToken()) {

                        case "FOR" -> { //validacion de variable_ciclo (NO HAY CONSTANTE AQUI NUNCA)
                            if (simboloSiguiente.getTipo().matches("Identificador")) {

                                if (simboloSiguiente.getVariable() != null) {
                                    //Definida
                                    if (simboloSiguiente.getVariable().isVarDeclarada() == false) {
                                        Utilidades.Errores.crearErrorSintactico(47, simboloSiguiente);
                                    }

                                    //Tipo Integer
                                    if (!simboloSiguiente.getVariable().getVarTipoDeDato().matches("INT")) {
                                        Utilidades.Errores.crearErrorSintactico(48, simboloSiguiente);
                                    }
                                } else {
                                    Utilidades.Errores.crearErrorSintactico(47, simboloSiguiente);
                                }
                            } else {
                                Utilidades.Errores.crearErrorSintactico(47, simboloSiguiente);
                            }
                        }

                        case "FROM" -> {//validacion de constante/variable minima
                            if (simboloSiguiente.getTipo().matches("Identificador")) { //modo variable

                                if (simboloSiguiente.getVariable() != null) {
                                    //Definida
                                    if (simboloSiguiente.getVariable().isVarDeclarada() == false) {
                                        Utilidades.Errores.crearErrorSintactico(50, simboloSiguiente);
                                    }

                                    //Tipo Integer
                                    if (!simboloSiguiente.getVariable().getVarTipoDeDato().matches("INT")) {
                                        Utilidades.Errores.crearErrorSintactico(51, simboloSiguiente);
                                    }
                                } else {
                                    Utilidades.Errores.crearErrorSintactico(50, simboloSiguiente);
                                }
                            } else { //modo constante
                                if (!simboloSiguiente.getTipo().matches("Entero")) {
                                    Utilidades.Errores.crearErrorSintactico(49, simboloSiguiente);
                                }
                            }
                        }

                        case "BY" -> {//validacion de constante/variable incremento
                            if (simboloSiguiente.getTipo().matches("Identificador")) { //modo variable

                                if (simboloSiguiente.getVariable() != null) {
                                    //Definida
                                    if (simboloSiguiente.getVariable().isVarDeclarada() == false) {
                                        Utilidades.Errores.crearErrorSintactico(53, simboloSiguiente);
                                    }

                                    //Tipo Integer
                                    if (!simboloSiguiente.getVariable().getVarTipoDeDato().matches("INT")) {
                                        Utilidades.Errores.crearErrorSintactico(54, simboloSiguiente);
                                    }
                                } else {
                                    Utilidades.Errores.crearErrorSintactico(53, simboloSiguiente);
                                }
                            } else { //modo constante
                                if (!simboloSiguiente.getTipo().matches("Entero")) {
                                    Utilidades.Errores.crearErrorSintactico(52, simboloSiguiente);

                                }
                            }
                        }

                        case "TO" -> {//validacion de constante/variable maxima
                            if (simboloSiguiente.getTipo().matches("Identificador")) { //modo variable

                                if (simboloSiguiente.getVariable() != null) {
                                    //Definida
                                    if (simboloSiguiente.getVariable().isVarDeclarada() == false) {
                                        Utilidades.Errores.crearErrorSintactico(56, simboloSiguiente);
                                    }

                                    //Tipo Integer
                                    if (!simboloSiguiente.getVariable().getVarTipoDeDato().matches("INT")) {
                                        Utilidades.Errores.crearErrorSintactico(57, simboloSiguiente);
                                    }
                                } else {
                                    Utilidades.Errores.crearErrorSintactico(56, simboloSiguiente);
                                }
                            } else { //modo constante
                                if (!simboloSiguiente.getTipo().matches("Entero")) {
                                    Utilidades.Errores.crearErrorSintactico(55, simboloSiguiente);

                                }
                            }
                        }

                        case "OD" -> {//validacion de punto y coma
                            if (!simboloSiguiente.getToken().matches(";|END")) {
                                Utilidades.Errores.crearErrorSintactico(2, simboloActual);
                            }
                        }
                    }
                } catch (Exception e) {
                    continue;
                }

            }
        }
    }

    private void validarComa(ArrayList<Simbolo> tablaSimbolos) {
        System.out.println("\nProcesando comas...");

        ArrayList<Simbolo> listaComas = new ArrayList<>();
        listaComas = Tabla.encontrarTodos(tablaSimbolos, "lexema", ",", 0, tablaSimbolos.size());

        int indiceReal;
        //CICLO 1: VALIDEZ DE COMA
        for (int iterador = 0; iterador < listaComas.size(); iterador++) {
            indiceReal = tablaSimbolos.indexOf(listaComas.get(iterador));
            Simbolo[] contextoSimbolo = Tabla.getContextoSimbolo(tablaSimbolos, indiceReal);
            Simbolo simboloAnterior = contextoSimbolo[0];
            Simbolo simboloActual = contextoSimbolo[1];
            Simbolo simboloSiguiente = contextoSimbolo[2];

            try {
                //se valida que adelante HAYA otro identificador
                if (!simboloSiguiente.getTipo().matches("Identificador")) {
                    Utilidades.Errores.crearErrorSintactico(32, simboloActual);
                } //se valida que atras HAYA otro identificador
                else if (!simboloAnterior.getTipo().matches("Identificador")) {
                    Utilidades.Errores.crearErrorSintactico(32, simboloActual);
                }

            } catch (Exception e) { //si alguno de los simbolos centinela es nulo, definitivamente hay coma colgando.
                Utilidades.Errores.crearErrorSintactico(32, simboloActual);
            }
        }

        //CICLO 2: Ausencia de comas
        //Obtener todos los identificadores y verificar su contexto,
        //Que no esten rodeados de otros identificadores
        ArrayList<Simbolo> listaIdentificadores = new ArrayList<>();
        listaIdentificadores = Tabla.encontrarTodos(tablaSimbolos, "tipo", "(Identificador|Unknow)", 0, tablaSimbolos.size());

        for (int iterador = 0; iterador < listaIdentificadores.size(); iterador++) {
            indiceReal = tablaSimbolos.indexOf(listaIdentificadores.get(iterador));
            Simbolo[] contextoSimbolo = Tabla.getContextoSimbolo(tablaSimbolos, indiceReal);
            Simbolo simboloAnterior = contextoSimbolo[0];
            Simbolo simboloActual = contextoSimbolo[1];
            Simbolo simboloSiguiente = contextoSimbolo[2];

            try {
                //se valida que adelante NO haya otro identificador
                if (simboloSiguiente.getTipo().matches("Identificador")) {
                    Utilidades.Errores.crearErrorSintactico(31, simboloActual);
                } //se valida que atras NO haya otro identificador
                else if (simboloAnterior.getTipo().matches("Identificador")) {
                    Utilidades.Errores.crearErrorSintactico(31, simboloActual);
                }

            } catch (Exception e) {
                continue;
            }
        }

    }

    //Valida que el punto y coma no este detras de los comandos que prohiben esto
    private void validarPuntoYComa(ArrayList<Simbolo> tablaSimbolos) {
        //ID 1 y ID 2
        System.out.println("\nValidando los \";\"...");

        ArrayList<Simbolo> listaPuntoYComa = new ArrayList<>();
        listaPuntoYComa = Tabla.encontrarTodos(tablaSimbolos, "lexema", ";", 0, tablaSimbolos.size());

        Simbolo[] contextoSimbolo;
        Simbolo simboloAnterior;
        Simbolo simboloActual;
        Simbolo simboloSiguiente;

        //SI UN PUNTO Y COMA ESTA EN UNA LINEA ALGOL, NO SE EVALUA.
        ArrayList<Simbolo> lineasAlgol = new ArrayList<>();
        lineasAlgol = Tabla.encontrarAlgol(tablaSimbolos);

        for (int iterador = 0; iterador < lineasAlgol.size(); iterador++) {
            int lineaAlgol = lineasAlgol.get(iterador).getPosicionLinea();
            for (int iterador2 = 0; iterador2 < listaPuntoYComa.size(); iterador2++) {
                int lineaPuntoYComa = listaPuntoYComa.get(iterador2).getPosicionLinea();
                if (lineaPuntoYComa == lineaAlgol) {
                    listaPuntoYComa.remove(iterador2);
                }
            }
        }

        //CICLO 1: VALIDACION DE PUNTO Y COMA EXISTENTE
        for (int iterador = 0; iterador < listaPuntoYComa.size(); iterador++) {
            int indiceReal = tablaSimbolos.indexOf(listaPuntoYComa.get(iterador));
            contextoSimbolo = Tabla.getContextoSimbolo(tablaSimbolos, indiceReal);
            simboloAnterior = contextoSimbolo[0];
            simboloActual = contextoSimbolo[1];
            simboloSiguiente = contextoSimbolo[2];

            if (simboloSiguiente != null) {
                //Se valida si despues de ; existe...
                switch (simboloSiguiente.getToken()) {
                    case "END":
                        Utilidades.Errores.crearErrorSintactico(89, simboloActual);
                        break;
                    case "ELSE":
                        Utilidades.Errores.crearErrorSintactico(92, simboloActual);
                        break;
                    case "FI":
                        Utilidades.Errores.crearErrorSintactico(90, simboloActual);
                        break;
                    case "OD":
                        Utilidades.Errores.crearErrorSintactico(91, simboloActual);
                        break;
                }
            }

            //se valida si antes de ; no existe...
            if (simboloAnterior != null) {
                if (!simboloAnterior.getTipo().matches("(Identificador|Entero|Decimal)")) //si no encontro alguno de los anteriores...
                {   //y aun asi no es...
                    if (!simboloAnterior.getToken().matches("(SKIP|OD|FI|\\)|\")")) {
                        Utilidades.Errores.crearErrorSintactico(1, simboloActual); //ERROR
                    }
                }
            }

            //situacion muy concreta, un literal antes de un parentesis. La ";" 
            //debe ir al final del parentesis
            if (simboloAnterior != null) {
                if (simboloAnterior.getTipo().matches("Literal")) {
                    if (simboloSiguiente.getToken().matches("\\)")) {
                        Utilidades.Errores.crearErrorSintactico(1, simboloActual);
                    }
                }
            }
        }
    }
    
    
    private void validarComparadores(ArrayList<Simbolo> tablaSimbolos) {
        System.out.println("\nValidando operadores relacionales...");

        //ETAPA 1: SIMBOLOS
        ArrayList<Simbolo> listaIguales = new ArrayList<>();
        listaIguales = Tabla.encontrarTodos(tablaSimbolos, "lexema", "=", 0, tablaSimbolos.size() - 1);

        int indiceReal;
        for (int iterador = 0; iterador < listaIguales.size(); iterador++) {

            indiceReal = tablaSimbolos.indexOf(listaIguales.get(iterador));
            Simbolo[] contextoSimbolo = Tabla.getContextoSimbolo(tablaSimbolos, indiceReal);
            Simbolo simboloAnterior = contextoSimbolo[0];
            Simbolo simboloActual = contextoSimbolo[1];

            //se validan todos los igual con espacio, separados por el tokenizador
            switch (simboloAnterior.getToken()) {
                case ":" -> {
                    Utilidades.Errores.crearErrorSintactico(34, simboloActual);
                }
                case "<" -> {
                    Utilidades.Errores.crearErrorSintactico(24, simboloActual);
                }
                case ">" -> {
                    Utilidades.Errores.crearErrorSintactico(24, simboloActual);
                }
                case "/" -> {
                    Utilidades.Errores.crearErrorSintactico(24, simboloActual);
                }
            }
        }

        //ETAPA 2: LETRAS
        ArrayList<Simbolo> listaLetras = new ArrayList<>();
        listaLetras = Tabla.encontrarTodos(tablaSimbolos, "lexema", "^(E|Q|N|L|T|G|T)$", 0, tablaSimbolos.size() - 1);

        for (int iterador = 0; iterador < listaLetras.size(); iterador++) {

            indiceReal = tablaSimbolos.indexOf(listaLetras.get(iterador));
            Simbolo[] contextoSimbolo = Tabla.getContextoSimbolo(tablaSimbolos, indiceReal);
            Simbolo simboloAnterior = contextoSimbolo[0];
            Simbolo simboloActual = contextoSimbolo[1];
            Simbolo simboloSiguiente = contextoSimbolo[2];

            //se validan todos las letras con espacio, separados por el tokenizador
            switch (simboloActual.getToken()) {
                case "E" -> {
                    if (simboloSiguiente.getToken().matches("Q")) {
                        Utilidades.Errores.crearErrorSintactico(24, simboloActual);
                    }
                }
                case "N" -> {
                    if (simboloSiguiente.getToken().matches("E")) {
                        Utilidades.Errores.crearErrorSintactico(24, simboloActual);
                    }

                }
                case "L" -> {
                    if (simboloSiguiente.getToken().matches("T")) {
                        Utilidades.Errores.crearErrorSintactico(24, simboloActual);
                    }
                    if (simboloSiguiente.getToken().matches("E")) {
                        Utilidades.Errores.crearErrorSintactico(24, simboloActual);
                    }
                }
                case "G" -> {
                    if (simboloSiguiente.getToken().matches("T")) {
                        Utilidades.Errores.crearErrorSintactico(24, simboloActual);
                    }
                    if (simboloSiguiente.getToken().matches("E")) {
                        Utilidades.Errores.crearErrorSintactico(24, simboloActual);
                    }
                }
            }
        }
    }
    
    //intenta descubrir si se ha escrito mas de un comando en la misma linea logica (antes de ; o hasta 5 lineas despues)
    private void validarUnComandoPorLinea(ArrayList<Simbolo> tablaSimbolos) {
        System.out.println("\nValidando un comando por linea...");
        
        for (Simbolo comandoActual : tablaSimbolos) {
            //si se obtuvo un comando que no debe llevar nada mas ni punto y coma, se ignora.
            if (comandoActual.getToken().matches(Diccionario.REGEX[29])) {
                continue;
            }
            
            //Nota: Bloque IF y Bloque FOR si tienen permitido que esten en la misma linea
            if (comandoActual.getTipo().matches("(Mingol)")) {
                
                //se obtiene la posicion del comando en la tabla
                int indiceActual = tablaSimbolos.indexOf(comandoActual);
                
                //se obtiene la posicion del siguiente comando que aparece en la tabla de simbolos
                int indiceSiguiente = Tabla.iterarHaciaAdelanteHastaQue(tablaSimbolos, indiceActual+1, "tipo", "(Mingol)");
                if (indiceSiguiente == -1){ //si llegamos al final, rompemos el ciclo.
                    break;
                }
                
                Simbolo comandoSiguiente = Tabla.getSimbolo(tablaSimbolos, indiceSiguiente);
                
                //si es print y newline, se ignora.
                if(comandoActual.getToken().matches("print") && comandoSiguiente.getToken().matches("newline")){
                    continue;
                }
                
                //se obtienen todos los simbolos que hay entre el comando actual y el comando siguiente
                ArrayList<Simbolo> listaSimbolos = new ArrayList<>();
                listaSimbolos = Tabla.getSimbolosDesdeHasta(tablaSimbolos, indiceActual+1, indiceSiguiente);
                
                //se recorre la lista de simbolos
                boolean contienePuntoYComa = false;
                for (Simbolo simboloIntermedio : listaSimbolos) {
                    //si el simbolo coincide con cualquier comando que prohibe ";", se entiende que es valido.
                    if (simboloIntermedio.getToken().matches(Diccionario.REGEX[30]) || simboloIntermedio.getToken().matches(Diccionario.REGEX[29])) {
                        contienePuntoYComa = true;
                    }

                    //De otro modo, si cualquier elemento de esta lista es un ";"...
                    if (simboloIntermedio.getToken().matches(";")) {
                        contienePuntoYComa = true; //se setea la bandera.
                    }
                }

                if (contienePuntoYComa == false) {
                    Utilidades.Errores.crearErrorSintactico(16, comandoSiguiente);
                }

            } else {
                continue;
            }
        }
        
    }

    /*
    Valida que los parentesis tengan cierre
    COMENTADO: ASUMIDO COMO SIEMPRE VALIDO.
    private void validarAgrupaciones(ArrayList<Simbolo> tablaSimbolos) {
        System.out.println("\nProcesando agrupaciones...");

        ArrayList<int[]> listaAgrupaciones = new ArrayList<>();
        listaAgrupaciones = Tabla.listarTodasLasUbicacionesDe(tablaSimbolos, "Agrupacion", 0, tablaSimbolos.size());
        ArrayList<Simbolo> laAgrupacion = new ArrayList<>();

        int[] ubicacion;
        int indiceReal;
        int indiceCulpable;
        int cantidadAbierto = 0;
        int cantidadCerrado = 0;
        int resultado = 0;
        //Se recorre la lista obtenida
        for (int iterador = 0; iterador < listaAgrupaciones.size(); iterador++) {
            ubicacion = listaAgrupaciones.get(iterador);

            laAgrupacion = Tabla.getSimbolosDesdeHasta(tablaSimbolos, ubicacion[0], ubicacion[1]);
            laAgrupacion = Tabla.borrarSiEncuentra(laAgrupacion, "tipo", "\\w+\\b(?<!\\bAgrupacion)", 0, laAgrupacion.size());
            cantidadAbierto = Tabla.getNumeroSimbolos(laAgrupacion, "lexema", "\\(", 0, laAgrupacion.size());
            cantidadCerrado = Tabla.getNumeroSimbolos(laAgrupacion, "lexema", "\\)", 0, laAgrupacion.size());
            resultado = cantidadAbierto - cantidadCerrado;

            if (resultado != 0) {
                if (cantidadAbierto > cantidadCerrado) {
                    Simbolo simbolo = Tabla.getSimbolo(tablaSimbolos, ubicacion[0]);
                    Utilidades.Errores.crearErrorSintactico(102, simbolo);
                } else if (cantidadCerrado > cantidadAbierto) {
                    Simbolo simbolo = Tabla.getSimbolo(tablaSimbolos, ubicacion[1]);
                    Utilidades.Errores.crearErrorSintactico(101, simbolo);
                }
            }
        }
    }
     */

}

/*
«Copyright 2022 Dayron Antony Chaves Sandoval»

This file is part of ChavesDayron_Proyecto_3307.

ChavesDayron_Proyecto_3307 is open source software: you can redistribute it and/or modify it under the terms of the Apache 2.0 License as published by the Apache Foundation.

ChavesDayron_Proyecto_3307 is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the Apache 2.0 License for more details.

You should have received a copy of the Apache 2.0 License along with ChavesDayron_Proyecto_3307. If not, see <http://www.apache.org/licenses/LICENSE-2.0/>.
 */
