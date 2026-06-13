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

import Clases.Diccionario;
import Clases.Simbolo;
import java.util.ArrayList;


public class Tokenizador {
    
    static public final String PRESERVAR_SEPARADORES = "((?<=%1$s)|(?=%1$s))";
    public static Simbolo simbolo;
    
    public static ArrayList<Simbolo> tokenizarTodo(ArrayList<String> listaLineas)
    {   
        ArrayList<Simbolo> prototipoTablaSimbolos = new ArrayList<>();
        
        try 
        {
            //procedemos a separar la informacion, indicandole a 
            //la funcion nuestros delimitadores necesarios.
            
            //notese que se intenta preservar los delimitadores
            //algunos seran necesarios para analisis posteriores
            //\"*\\
            
            int iterador;
            int posLinea = 0; 
            
            for(iterador = 0; iterador < listaLineas.size(); iterador++)
            {
                posLinea++; //comenzamos a contar lineas desde 1, no 0.
                String linea = listaLineas.get(iterador);
                String[] vectorTokens = tokenizarLinea(linea);
                
                int posColumna = 0;
                int contador = 0;

                for (String token : vectorTokens) 
                {
                    if (contador != 0 && posColumna == 0) { //intenta evitar coincidencias con tokens identicos
                        posColumna = linea.indexOf(token, (posColumna + 1));
                    } else {
                        posColumna = linea.indexOf(token, posColumna);
                    }
                    prototipoTablaSimbolos = crearSimbolos(prototipoTablaSimbolos, token, posLinea, posColumna);
                    contador++;
                }
            }
            

        } 
        catch (Exception ex) 
        {
            System.out.println("\nAlgo no salio bien aqui: " + ex);
        }
        
        return prototipoTablaSimbolos;
    }
    
    public static String[] tokenizarLinea(String linea) 
    {
        String[] vectorTokens = linea.split(String.format(PRESERVAR_SEPARADORES, Diccionario.REGEX[8]));
        return vectorTokens;
    }
    
    
    public static ArrayList<Simbolo> crearSimbolos(ArrayList<Simbolo> lista, String token, int posLinea, int posColumna)
    {        
        simbolo = new Simbolo();
        simbolo.setToken(token);
        simbolo.setPosicionLinea(posLinea);
        simbolo.setPosicionColumna(posColumna);

        lista.add(simbolo);
        return lista;
    }
    
}

//StringTokenizer token = null;
//token = new StringTokenizer(linea, "\r\n,.;:()\"*\\+-= ", true);
//(linea, "\r\n,.;:()\"*\\+-= ", true);

/*
«Copyright 2022 Dayron Antony Chaves Sandoval»

This file is part of ChavesDayron_Proyecto_3307.

ChavesDayron_Proyecto_3307 is open source software: you can redistribute it and/or modify it under the terms of the Apache 2.0 License as published by the Apache Foundation.

ChavesDayron_Proyecto_3307 is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the Apache 2.0 License for more details.

You should have received a copy of the Apache 2.0 License along with ChavesDayron_Proyecto_3307. If not, see <http://www.apache.org/licenses/LICENSE-2.0/>.
 */
