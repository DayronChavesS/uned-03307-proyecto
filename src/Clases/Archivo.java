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
package Clases;

import java.io.File;
import java.util.ArrayList;

//tipo de objeto que almancena informacion sobre los archivos manipulados
public class Archivo {

    /*
    [VARIABLES DE LA CLASE]
    o archivo: Objeto de tipo File que contiene el archivo
    o nombre: nombre del archivo
    o datos: los datos leidos y extraidos del archivo
    o listaLineas: (datos) pero divididos en lineas
    o tablaSimbolos: contiene la lista de Tokens del archivo debidamente identificados.
    o seccionVariables: establece los limites de inicio y fin de la seccion de variables.
    o seccionComandos: establece los limites de inicio y fin de la seccion de comandos.
     */
    
    private File archivo;
    private String nombre;
    private String datos;
    private ArrayList<String> listaLineas;
    private ArrayList<Simbolo> tablaSimbolos;
    private int seccionVariables[];
    private int seccionComandos[];

    public File getArchivo() {
        return archivo;
    }

    public void setArchivo(File archivo) {
        this.archivo = archivo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDatos() {
        return datos;
    }

    public void setDatos(String datos) {
        this.datos = datos;
    }

    public ArrayList<String> getListaLineas() {
        return listaLineas;
    }

    public void setListaLineas(ArrayList<String> listaLineas) {
        this.listaLineas = listaLineas;
    }

    public ArrayList<Simbolo> getTablaSimbolos() {
        return tablaSimbolos;
    }

    public void setTablaSimbolos(ArrayList<Simbolo> tablaSimbolos) {
        this.tablaSimbolos = tablaSimbolos;
    }

    public int[] getSeccionVariables() {
        return seccionVariables;
    }

    public void setSeccionVariables(int[] seccionVariables) {
        this.seccionVariables = seccionVariables;
    }

    public int[] getSeccionComandos() {
        return seccionComandos;
    }

    public void setSeccionComandos(int[] seccionComandos) {
        this.seccionComandos = seccionComandos;
    }

    @Override
    public String toString() {
        return "Archivo{" + "archivo=" + archivo + ", nombre=" + nombre + ", datos=" + datos + ", listaLineas=" + listaLineas + ", tablaSimbolos=" + tablaSimbolos + ", seccionVariables=" + seccionVariables + ", seccionComandos=" + seccionComandos + '}';
    }

    public void imprimirTablaSimbolos() {
        int iterador;
        String tabla = "\n[TABLA DE SIMBOLOS]\n";
        for (iterador = 0; iterador < tablaSimbolos.size(); iterador++) {
            tabla += ("\n" + tablaSimbolos.get(iterador).toString() + "\n");
        }
        tabla += "\n\n";
        System.out.println(tabla);
    }
}

/*
 «Copyright 2022 Dayron Antony Chaves Sandoval»

This file is part of ChavesDayron_Proyecto_3307.

ChavesDayron_Proyecto_3307 is open source software: you can redistribute it and/or modify it under the terms of the Apache 2.0 License as published by the Apache Foundation.

ChavesDayron_Proyecto_3307 is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the Apache 2.0 License for more details.

You should have received a copy of the Apache 2.0 License along with ChavesDayron_Proyecto_3307. If not, see <http://www.apache.org/licenses/LICENSE-2.0/>.
*/
