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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Regex {

    /*
    [VARIABLES DE LA CLASE]
    o patron: Contiene informacion sobre un regex, que debe ser pasado por parametro.
    o igualarA: Objeto que se encargar de verificar si "la_solicitud" coincide con "patron".
     */
    static Pattern patron;
    static Matcher igualarA;

    public static boolean checkUno(String la_solicitud, int ID_Regex) {
        patron = Pattern.compile(Diccionario.REGEX[ID_Regex]);
        igualarA = patron.matcher(la_solicitud);
        return igualarA.matches();
    }

    public static boolean[] checkVarios(String la_solicitud, int[] All_IDs) {
        //se crea un vector de booleanos para guardar varios resultados
        boolean resultados[] = new boolean[All_IDs.length];

        //se recorre el vector de IDs de Regex solicitados, pasado por parametro
        for (int iterator = 0; iterator < All_IDs.length; iterator++) {
            //se checkea indivitualmente cada ID y se guarda el resultado
            //hasta el fin del vector
            resultados[iterator] = checkUno(la_solicitud, All_IDs[iterator]);
        }

        //se retorna el resultado
        return resultados;
    }
}

/*
 «Copyright 2022 Dayron Antony Chaves Sandoval»

This file is part of ChavesDayron_Proyecto_3307.

ChavesDayron_Proyecto_3307 is open source software: you can redistribute it and/or modify it under the terms of the Apache 2.0 License as published by the Apache Foundation.

ChavesDayron_Proyecto_3307 is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the Apache 2.0 License for more details.

You should have received a copy of the Apache 2.0 License along with ChavesDayron_Proyecto_3307. If not, see <http://www.apache.org/licenses/LICENSE-2.0/>.
*/
