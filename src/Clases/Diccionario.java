/*
UNIVERSIDAD ESTATAL A DISTANCIA
VICERRECTORIA ACADÉMICA
ESCUELA DE CIENCIAS EXACTAS Y NATURALES
CARR

ASIGNATURA: COMPILADORES
CÓDIGO: 03ERA DE INGENIERÍA INFORMÁTICA
307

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
package Clases;

//esta clase contiene los diccionarios del programa
//datos quemados en el codigo para que todo pueda funcionar correctamente
public class Diccionario {

    //contiene todos los patrones regex para verificar todo tipo de informacion
    final public static String REGEX[]
            = {
                "^(\\W|\\w){0,20}$", //ID 0: Palabra [letras y digitos] de longitud maxima de 20
                "^[A-Za-z].*$", //ID: 1. Empieza solo con letras, despues puede venir cualquier cosa
                "^[^_].*$", //ID 2: No empieza con guion bajo
                "^.*[^_]$", //ID 3: No termina con guion bajo
                "^[^;:!¡?¿\"#$%&/=\\+\\-\\(\\)\\[\\]\\{\\}]*$", //ID 4: No tiene caracteres especiales
                "^.*(?i)(\\.MINGOL)$", //ID 5: Detectar si termina en .MINGOL, ignorando mayusculas
                "^\\.{1}$", //ID 6: Permitir solo un punto
                "^(BEGIN)$", //ID 7: Identificar begin
                "(^$)|([\\s]+)|([\"\\-\\+\\*\\(\\),;#]+)|(?<![<>:/])(=)|(:)(?![=])|(<)(?![=])|(>)(?![=])|(/)(?![=])|(:=|<=|>=|/=)", //ID 8: Delimitadores para tokenizar lineas
                "[^\\p{ASCII}]", //ID 9: No coincide con ningun caracter de tabla ASCII
                "^(COMMENT|CO|#)$", //ID 10: Identificar comentarios
                "^(\\d+)\\.(\\d+)$", ////ID 11: Identificar numero decimal
                "^(\\d+)$", ////ID 12: Identificar numeros enteros
                "^(INT|REAL|CHAR)$", //ID 13: Identificar tipo de dato
                "^(read|print|FOR|FROM|BY|TO|DO|OD|IF|THEN|ELSE|FI|GOTO|SKIP|newline)$", //ID 14: Identificar palabra reservada MINGOL
                "^(\\*|\\/|\\+|\\-)$", //ID 15: Identificar operadores aritmeticos
                "^(\\,|\\;)$", //ID 16: Identificar simbolos puntuacion
                "\"", //ID 17: Identificar literales
                "^(END)$", //ID 18: Identificar end
                "^(:=)$",//ID 19: Identificar asignar
                "^(:)$", //ID 20: identificar etiquetas
                "^[a-zA-Z][a-zA-Z0-9_]*$", //ID 21: Identificar identificadores (AMBIGUO, SE VALIDA CON MAS PRECISION LUEGO)
                "^(\\=|EQ|NE|/=|LT|<|GT|>|LE|<=|GE|>=)$", //ID 22: Identificar operadores relacionales
                "^.*[A-Z].*$", //ID 23: Determinar si hay mayusculas en cualquier parte
                "^(\\(|\\))$",//ID 24: Simbolos de agrupacion
                "^(\\{|\\}|\\[|\\]|\\%|\\$|\\^|\\!|\\?|\\&|\\'|\\@|\\_|\\`|\\~|\\u005C|\\u007C)$", //ID 25: Simbolos ASCII invalidos o que no cumplen ningun proposito en Mingol
                "([\\s]+)|(^$)", //ID 26: Todos los espacios y lineas en blanco
                ".*", //ID 27: Identificar "cualquier cosa";
                "\\w+\\b(?<!\\bTipo_Dato|Identificador|Entero|Decimal|Literal|Puntuacion)", //ID 28: Cualquier tipo que no sean esas (Limite seccion variable)
                "^(BEGIN|END|ELSE|THEN|DO|:)$", //ID 29: Comandos solitarios, que no deben llevar nada mas en la misma linea.
                "^(END|ELSE|FI|DO|OD)$", //ID 30: Comandos que antes de ellos no debe venir punto y coma
                "^(Algol|Mingol|Bloque_IF|Bloque_FOR|Etiqueta|Aritmetico|Comparacion|Agrupacion)$", //ID 31: Tipos de simbolos que pueden representar el principio de la seccion de comandos.
                "^(IF|THEN|ELSE|FI)$", //ID 32: Regex para identificar comandos que forman parte del bloque IF
                "^(FOR|FROM|BY|TO|DO|OD)$", //ID 33: Regex para identificar comandos que forman parte del bloque FOR
                "^(\\d+)\\.$", //ID 34: Intentos invalidos de crear reales
            };

    //contiene todas las descripciones de los errores que podria encontrar el programa
    final public static String ERRORES[] /*125 Vs*/ /*5 Xs*/ /*10 Cs*/
            = { //2.4.1 FORMATO DEL ARCHIVO
                /*V*/"Esta linea excede el numero de caracteres permitidos (80).", //ID 0
                /*V*/ "\";\" en posicion ilegal.", //ID 1 (BAJA CALIDAD DE ERROR?)
                //no se pone punto y coma antes de END, OD, ELSE o FI, 
                //ni despues de BEGIN, END, FI, THEN, ELSE, COMENTARIOS, TIPOS DE DATOS, ETIQUETAS(":")
                /*V*/ "Expresion no contiene el \";\"", //ID 2
                /*C*/ "Expresion excede el limite de multilineas permitido (5).", //ID 3 (SE ASUME COMO SIEMPRE VALIDA)
                /*V*/ "Caracter invalido, no forma parte de ASCII.", //ID 4
                //2.4.2 COMENTARIOS
                /*C*/ "Los comentarios deben ser declarados solo al principio de la linea.", //ID 5 (SE ASUME COMO SIEMPRE VALIDA)
                /*V*/ "Los delimitadores del comentario no coinciden.", //ID 6
                //2.4.3.1 BEGIN
                /*V*/ "No existe el comando BEGIN.", //ID 7
                /*V*/ "Comando antes de BEGIN.", //ID 8
                /*V*/ "BEGIN duplicado.", //ID 9
                /*V*/ "Variable antes de BEGIN", //ID 10
                //2.4.3.2 SECCIÓN DE VARIABLES
                /*V*/ "Variable declarada en seccion de comandos.", //ID 11 (JUSTO DESPUES DE BEGIN BUSCAR TIPO DE DATOS, SI HAY CUALQUIER OTRO COMANDO, SE CIERRA LA SECCION DE VARIABLES)
                //2.4.3.3 SECCIÓN DE COMANDOS
                /*V*/ "El programa no contiene ningun comando.", //ID 12
                /*C*/ "Comando declarado antes de seccion de variables.", //ID 13 (CONFLICTO CON ID 11, IGNORAR Y DAR PRIORIDAD A SECCION DE VARIABLES)
                //2.4.3.4 PALABRAS RESERVADAS DE ALGOL
                //AL DETECTARLAS SE DEBE IGNORAR EL RESTO DE LA LINEA
                /*V*/ "Advertencia: instruccion no es soportada por esta version.", //ID 14
                /*V*/ "No es un comando válido de MINGOL ni de ALGOL.", //ID 15 (CONFLICTO CON ID 34, IMPOSIBLE DETERMINAR SI ES VARIABLE O COMANDO NO RECONOCIDO)
                //2.4.3.6 MAYUSCULAS/MINUSCULAS
                //VER ID 30
                //2.4.3.7 UN COMANDO POR LÍNEA
                /*C*/ "Se ha declarado mas de un comando por linea.", //ID 16 (CONFLICTO CON ID 2, DAR PRIORIDAD)
                //2.5.2 CONSTANTES
                /*V*/ "Constante literal excede el numero de caracteres permitido (30).", //ID 17 (SE ASUME QUE LA CONSTANTE LITERAL SIEMPRE ESTA EN LA MISMA LINEA)
                /*V*/ "Constante decimal debe declararse con \".\", no \",\".", //ID 18
                /*V*/ "Constante entera excede el rango permitido (-32768, +32767).", //ID 19
                /*V*/ "Constante decimal excede el rango permitido (-32768.00, +32767.99).", //ID 20
                /*V*/ "Constante deciminal no contiene deciminales, escriba un numero despues de \".\".", //ID 21
                //2.5.3 OPERADORES ARITMÉTICOS
                /*C*/ "Imposible hacer operacion aritmetica con variables de tipos de datos no numericos", //ID 22 (NO EVALUADO)
                /*C*/ "Uso incorrecto de parentesis para modificar precedencia.", //ID 23 (NO EVALUADO)
                //2.5.4. OPERADORES RELACIONALES
                /*V*/ "Operador relacional contiene espacios.", //ID 24 (LOS ESPACIOS SE PURGAN, DETERMINAR MEDIANTE TOKENS SEPARADOS Y CENTINELAS)
                //2.5.5 IDENTIFICADORES
                /*V*/ "Identificador excede el limite de caracteres permitido (20).", //ID 25
                /*V*/ "Identificador contiene letras en mayuscula.", //ID 26
                /*V*/ "Identificador no empieza con una letra.", //ID 27
                /*V*/ "Identificador usa caracteres especiales.", //ID 28
                /*V*/ "Identificador comienza con un guion bajo", //ID 29
                /*V*/ "Identificador coincide con palabra reservada.", //ID 30 (SOLO ES POSIBLE VERIFICAR EN DECLARACION: TIPO DE DATO + PALABRA RESERVADA = PROHIBIDO, SENSIBLE A MAYUSCULA Y MINUSCULAS)
                //2.5.6 DEFINICIÓN DE VARIABLES
                //SE DEBE VALIDAR EL TIPO DE DATO
                /*V*/ "Multiples identificadores sin separar por \",\".", //ID 31
                /*V*/ "\",\" sin un identificador al lado.", //ID 32
                /*V*/ "Identificador de variable duplicado.", //ID 33 (ERROR INCLUSO CON TIPO DIFERENTE)
                //2.5.7 CALIDAD DE LOS ERRORES
                //NULL//
                //2.5.8 ASIGNACIÓN DE VARIABLES
                /*V*/ "Comando ASIGNAR contiene espacios.", //ID 34
                //2.5.9 ETIQUETAS
                /*V*/ "Identificador de etiqueta duplicada.", //ID 35 (LA ETIQUETA SE DIFERENCIA DE LA VARIABLE MEDIANTE DOS PUNTOS)
                //2.6.1 READ
                /*V*/ "Comando read excede el numero de variables permitido (1).", //ID 36
                /*V*/ "Comando read no contiene los parentesis obligatorios.", //ID 37
                /*V*/ "Variable no definida.", //ID 38
                //2.6.2 ASIGNAR
                /*V*/ "Comando ASIGNAR contra variable no definida.", //ID 39
                /*V*/ "Comando ASIGNAR contra palabra reservada de MINGOL. Solo se permite ALGOL.", //ID 40
                /*V*/ "Comando ASIGNAR entre tipo CHAR y tipo INT.", //ID 41 (INT Y REAL SON COMPATIBLES ENTRE SI)
                //NOTA: LOS ERRORES DEBEN APARECER EN ORDEN = LEXICO -> SINTACTICO -> SEMANTICO
                //2.6.3 PRINT
                //SE DEBE DISERNIR ENTRE TRES VERSIONES DIFERENTES DE ESTE COMANDO:
                //1: CON IDENTIFICADORES
                //2: CON TEXTO LITERAL
                //3: CON "newline"
                /*V*/ "Comando print no contiene los parentesis obligatorios.", //ID 42
                /*V*/ "Comando print con parentesis anidados, debe haber al menos una variable.", //ID 43
                /*V*/ "Variable no definida.", //ID 44
                /*V*/ "Constante literal sin cierre.", //ID 45
                /*V*/ "La unica palabra reservada aceptada en el comando print es \"newline\"", //ID 46
                //2.6.4 FOR
                /*V*/ "variable_ciclo no definida", //ID 47
                /*V*/ "variable_ciclo debe ser de tipo INTEGER.", //ID 48
                /*V*/ "constante_mínima debe ser de tipo INTEGER.", //ID 49
                /*V*/ "variable_mínima no definida", //ID 50
                /*V*/ "variable_mínima debe ser de tipo INTEGER.", //ID 51
                /*V*/ "La constante_incremento debe ser de tipo INTEGER.", //ID 52
                /*V*/ "variable_incremento no definida", //ID 53
                /*V*/ "variable_incremento debe ser de tipo INTEGER.", //ID 54
                /*V*/ "La constante_máxima debe ser de tipo INTEGER.", //ID 55
                /*V*/ "variable_máxima no definida", //ID 56
                /*V*/ "variable_máxima debe ser de tipo INTEGER.", //ID 57
                /*C*/ "No se permiten FORs anidados en esta version de MINGOL.", //ID 58 (ASUMIDA COMO SIEMPRE VALIDA)
                /*V*/ "Comando FOR sin FROM en posicion necesaria.", //ID 59
                /*V*/ "Comando FOR sin BY en posicion necesaria.", //ID 60
                /*V*/ "Comando FOR sin TO en posicion necesaria.", //ID 61
                /*V*/ "Comando FOR sin DO en posicion necesaria.", //ID 62
                /*V*/ "Comando FOR sin OD en posicion necesaria.", //ID 63
                //2.6.5 IF
                /*V*/ "Comando IF no contiene los parentesis obligatorios.", //ID 64
                /*V*/ "Debe haber al menos una condicion dentro de los parentesis.", //ID 65
                /*V*/ "Comando IF sin THEN en posicion necesaria.", //ID 66
                /*V*/ "Comando IF sin FI en posicion necesaria.", //ID 67
                /*V*/ "Variable no definida.", //ID 68
                /*V*/ "Sentencia no es una palabra reservada de ALGOL.", //ID 69
                /*V*/ "El bloque IF-FI debe contener al menos un comando.", //ID 70
                /*V*/ "El bloque ELSE-FI debe contener al menos un comando.", //ID 71
                /*C*/ "No se permiten IFs anidados en esta version de MINGOL.", //ID 72 (ASUMIDA COMO SIEMPRE VALIDA)
                /*V*/ "Comando THEN sin IF en posicion necesaria.", //ID 73
                //2.6.6 GOTO
                /*V*/ "Etiqueta no definida.", //ID 74
                //2.6.7 SKIP
                /*V*/ "Comando SKIP sin \";\".", //ID 75
                //2.6.8 END
                /*V*/ "No existe el comando END.", //ID 76
                /*V*/ "END duplicado.", //ID 77
                /*V*/ "Comando despues de END.", //ID 78
                /*V*/ "Variable despues de END", //ID 79
                //OTROS
                /*V*/ "Comentario no tiene cierre.", //ID 80
                /*V*/ "Constante literal no tiene cierre.",//ID 81
                /*V*/ "Identificador termina con un guion bajo", //ID 82
                /*V*/ "Si la linea es BEGIN no debe llevar nada mas.", //ID 83
                /*V*/ "Si la linea es END no debe llevar nada mas.", //ID 84
                /*V*/ "Si la linea es \"etiqueta:\" no debe llevar nada mas.", //ID 85
                /*V*/ "Si la linea es ELSE no debe llevar nada mas.", //ID 86
                /*V*/ "Si la linea termina en THEN no debe llevar nada mas.", //ID 87
                /*V*/ "Si la linea termina en DO no debe llevar nada mas.", //ID 88
                /*V*/ "Antes de END no debe haber punto y coma.", //ID 89
                /*V*/ "Antes de FI no debe haber punto y coma.", //ID 90
                /*V*/ "Antes de OD no debe haber punto y coma.", //ID 91
                /*V*/ "Antes de ELSE no debe haber punto y coma.", //ID 92
                /*V*/ "Declaracion sin ningun un identificador.", //ID 93
                /*V*/ "Comando ASIGNAR entre tipo CHAR y tipo REAL.", //ID 94
                /*V*/ "Comando ASIGNAR entre tipo REAL y tipo CHAR.", //ID 95
                /*V*/ "Comando ASIGNAR entre tipo INT y tipo CHAR.", //ID 96
                /*V*/ "Identificador sin tipo de dato declarado.", //ID 97
                /*V*/ "Declaracion multiple de etiquetas.", //ID 98
                /*V*/ "Comando GOTO sin etiqueta.", //ID 99
                /*V*/ "Comando read sin variable.", //ID 100
                //2.5.1 AGRUPACIÓN
                /*C*/ "Agrupacion sin parentesis izquierdo.", //ID 101 (NO EVALUADO)
                /*C*/ "Agrupacion sin parentesis derecho.", //ID 102 (NO EVALUADO)
                //OTROS
                /*V*/ "Comando print en modo de Variables, es necesario los parentesis anidados.", //ID 103
                /*V*/ "Cantidad de parentesis anidados excede el limite permitido. (2)", //ID 104
                /*V*/ "Comando print sin nada que imprimir.", //ID 105
                /*V*/ "Combinaciones de modos en print no es soportada por esta version.", //ID 106
                /*V*/ "Comando print en modo Literal, no pueden haber parentesis anidados.", //ID 107
                /*V*/ "Comando print en modo Newline, no pueden haber parentesis anidados.", //ID 108
                /*V*/ "Comando THEN sin FI en posicion necesaria.", //ID 109
                /*V*/ "Comando ELSE sin THEN en posicion necesaria.", //ID 110
                /*V*/ "Comando ELSE sin IF en posicion necesaria.", //ID 111
                /*V*/ "Comando ELSE sin FI en posicion necesaria.", //ID 112
                /*V*/ "Comando FI sin THEN en posicion necesaria.", //ID 113
                /*V*/ "Comando FI sin IF en posicion necesaria.", //ID 114
                /*V*/ "Comando FROM sin FOR en posicion necesaria.", //ID 115
                /*V*/ "Comando FROM sin BY en posicion necesaria.", //ID 116
                /*V*/ "Comando FROM sin TO en posicion necesaria.", //ID 117
                /*V*/ "Comando FROM sin DO en posicion necesaria.", //ID 118
                /*V*/ "Comando FROM sin OD en posicion necesaria.", //ID 119
                /*V*/ "Comando BY sin FOR en posicion necesaria.", //ID 120
                /*V*/ "Comando BY sin FROM en posicion necesaria.", //ID 121
                /*V*/ "Comando BY sin TO en posicion necesaria.", //ID 122
                /*V*/ "Comando BY sin DO en posicion necesaria.", //ID 123
                /*V*/ "Comando BY sin OD en posicion necesaria.", //ID 124
                /*V*/ "Comando TO sin FOR en posicion necesaria.", //ID 125
                /*V*/ "Comando TO sin FROM en posicion necesaria.", //ID 126
                /*V*/ "Comando TO sin BY en posicion necesaria.", //ID 127
                /*V*/ "Comando TO sin DO en posicion necesaria.", //ID 128
                /*V*/ "Comando TO sin OD en posicion necesaria.", //ID 129
                /*V*/ "Comando DO sin FOR en posicion necesaria.", //ID 130
                /*V*/ "Comando DO sin FROM en posicion necesaria.", //ID 131
                /*V*/ "Comando DO sin BY en posicion necesaria.", //ID 132
                /*V*/ "Comando DO sin TO en posicion necesaria.", //ID 133
                /*V*/ "Comando DO sin OD en posicion necesaria.", //ID 134
                /*V*/ "Comando OD sin FOR en posicion necesaria.", //ID 135
                /*V*/ "Comando OD sin FROM en posicion necesaria.", //ID 136
                /*V*/ "Comando OD sin BY en posicion necesaria.", //ID 137
                /*V*/ "Comando OD sin TO en posicion necesaria.", //ID 138
                /*V*/ "Comando OD sin DO en posicion necesaria.", //ID 139
                /*V*/ "El bloque IF-ELSE debe contener al menos un comando.", //ID 140
            };

    //contiene todas las palabras reservadas del lenguaje de programacion ALGOL, extraida del anexo del proyecto.
    //se han comentado aquellas que si son compatibles con MINGOL.
    final public static String ALGOL[]
            = {
                "MODE",
                "ABS",
                "AND",
                "ARG",
                //"BEGIN",
                "BIN",
                "BITS",
                "BOOL",
                "BYTES",
                "CHANNEL",
                //"CHAR",
                //"COMMENT",
                "COMPL",
                "COMPLEX",
                "CONJ",
                "DET",
                "DIVAB",
                //"DO",
                "DOUBLE",
                "DOWN",
                "DYAD",
                "ELEM",
                "ELSIF",
                //"END",
                "ENTIER",
                //"EQ",
                "FALSE",
                "FILE",
                "FLEX",
                "FORMAT",
                //"GE",
                //"GT",
                "IM",
                //"INT",
                "INV",
                //"LE",
                "LENG",
                "LIBRARY",
                "LONG",
                //"LT",
                "LWB",
                "MINUSAB",
                "MOD",
                "MODAB",
                //"NE",
                "NIL",
                "NORM",
                "NOT",
                "ODD",
                "OP",
                "OR",
                "OVER",
                "OVERAB",
                "PIPE",
                "PLUSAB",
                "PLUSTO",
                "PR",
                "PRAGMAT",
                "PRELUDE",
                "PRIO",
                "PROC",
                "RE",
                //"REAL",
                "REF",
                "REPEAT",
                "REPR",
                "ROUND",
                "ROW",
                "RETURN",
                "SEMA",
                "SHL",
                "SHORT",
                "SHORTEN",
                "SHR",
                "SIGN",
                //"SKIP",
                "SOUND",
                "STANDARD",
                "STRING",
                "STRUCT",
                "TIMESAB",
                "TRACE",
                "TRUE",
                "TRANSPUT",
                "UP",
                "UPB",
                "VOID",
                "WHILE",
                "XOR",
                "a68g",
                "abend",
                "abort",
                "abs",
                "airy",
                "alnum",
                "alpha",
                "angle",
                "arccos",
                "arccosh",
                "arcsin",
                "arcsinh",
                "arctan",
                "arctan2",
                "arctanh",
                "argc",
                "argv",
                "aspect",
                "associate",
                "back",
                "background",
                "backspace",
                "bessel",
                "beta",
                "bin",
                "blank",
                "break",
                "channel",
                "cholesky",
                "circle",
                "clear",
                "clock",
                "close",
                "cntrl",
                "collect",
                "collections",
                "colour",
                "columns",
                "cos",
                "cosh",
                "cpu",
                "create",
                "curses",
                "curt",
                "debug",
                "digit",
                "draw",
                "elliptic",
                "eof",
                "eoln",
                "erase",
                "erf",
                "error",
                "establish",
                "evaluate",
                "execve",
                "exp",
                "factorial",
                "fft",
                "fill",
                "fixed",
                "flip",
                "float",
                "flop",
                "font",
                "fork",
                "format",
                "gamma",
                "garbage",
                "gc",
                "get",
                "getchar",
                "getf",
                "graph",
                "grep",
                "halt",
                "heap",
                "http",
                "idf",
                "in",
                "incomplete",
                "integral",
                "inverse",
                "is",
                "last",
                "lengths",
                "line",
                "linestyle",
                "linewidth",
                "ln",
                "local",
                "lock",
                "log",
                "lower",
                "lu",
                "make",
                "max",
                "min",
                "mksa",
                "modes",
                "move",
                "name",
                "new",
                "null",
                "num",
                "on",
                "open",
                "out",
                "pack",
                "page",
                "pi",
                "point",
                "pointer",
                "possible",
                "preemptive",
                //"print",
                "printf",
                "punct",
                "put",
                "putchar",
                "putf",
                "qr",
                "random",
                //"read",
                "rect",
                "refresh",
                "reidf",
                "reset",
                "resolution",
                "return",
                "routine",
                "scratch",
                "seconds",
                "set",
                "shorths",
                "show",
                "sin",
                "sinh",
                "size",
                "size = INT",
                "small",
                "sound",
                "space",
                "sqrt",
                "stack",
                "stand",
                "stop",
                "style",
                "sub",
                "sv",
                "sweep",
                "system",
                "tan",
                "tanh",
                "tcp",
                "term",
                "text",
                "time",
                "upper",
                "value",
                "wait",
                "whole",
                "width",
                "will",
                "window",
                "write",
                "xdigit"
            };

    //contiene todas las palabras reservadas que solo son compatibles con MINGOL
    final public static String MINGOL[]
            = {
                "BEGIN",
                "read",
                "print",
                "FOR",
                "FROM",
                "BY",
                "TO",
                "DO",
                "OD",
                "IF",
                "THEN",
                "ELSE",
                "FI",
                "GOTO",
                "SKIP",
                "INT",
                "REAL",
                "CHAR",
                "END",
                "newline",
                "EQ",
                "NE",
                "LT",
                "GT",
                "LE",
                "GE"
            };

    public static boolean esAlgol(String solicitud) {
        for (String keyword : ALGOL) {
            if (solicitud.equals(keyword)) {
                return true;
            }
        }
        return false;
    }

    public static boolean esMingol(String solicitud) {
        for (String keyword : MINGOL) {
            if (solicitud.equals(keyword)) {
                return true;
            }
        }
        return false;
    }

    public static boolean esPalabraReservada(String solicitud) {
        return (esAlgol(solicitud) || esMingol(solicitud));
    }
}
//NOTAS REGEX:
//(^x$): SOLO MATCH UNA LINEA A LA VEZ
//(.*): TODO DESPUES O DETRAS DE...
//(?i): IGNORAR MAYUSCULAS
//(\d): digito
//(\w): palabra
//(\D): no digito
//(\W): no palabra
//(?=): MATCHEAR OPERADORES RELACIONES ENTEROS SI HAY "=" DELANTE DE [<>:/]
//(?!): SOLO MATCHEAR ":" Y NADA MAS ":" SI NO HAY "=" DELANTE DE EL
//(?<!): SOLO MATCHEAR "=" Y NADA MAS "=" SI NO HAY [<>:/] TRAS EL
//(?<=): SOLO MATCHEAR X Y NADA MAS X SI NO HAY [X] TRAS EL
//EL ORDEN IMPORTA (LOOKFORWARD DEBE IR DELANTE DEL MATCH, BACKWARD DETRAS DEL MATCH)


/*
 «Copyright 2022 Dayron Antony Chaves Sandoval»

This file is part of ChavesDayron_Proyecto_3307.

ChavesDayron_Proyecto_3307 is open source software: you can redistribute it and/or modify it under the terms of the Apache 2.0 License as published by the Apache Foundation.

ChavesDayron_Proyecto_3307 is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the Apache 2.0 License for more details.

You should have received a copy of the Apache 2.0 License along with ChavesDayron_Proyecto_3307. If not, see <http://www.apache.org/licenses/LICENSE-2.0/>.
*/
