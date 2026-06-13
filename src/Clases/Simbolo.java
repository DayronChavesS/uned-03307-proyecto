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

//estructura de datos que almacena informacion sobre el codigo fuente
//utitlizada por el analizador lexico y sintactico
public class Simbolo {

    /*
    [VARIABLES DE LA CLASE]
    o id: Codigo unico que identifica al simbolo, generado automaticamente.
    o tipo: Identifica la clase de simbolo (identificador, simbolo, keyword, etc.)
    o token: almacena el patronn de lexema exacto que hizo match con los patrones para crear simbolos
    o posicionLinea: Indica la linea en donde se encuentra el lexema
    o posicionColumna: Indica la columna exacta en donde se encuentra el lexema
    o variable: Objeto que almacena informacion extra, solo deberia crearse si el tipo es identificador.
     */
    private int id;
    private String tipo;
    private String token;
    //Atributos Generales
    private int posicionLinea;
    private int posicionColumna;
    private Variable variable;

    public Simbolo() {
    }

    public Simbolo(int id, String tipo, String lexema, int posicionLinea, int posicionColumna, Variable variable) {
        this.id = id;
        this.tipo = tipo;
        this.token = lexema;
        this.posicionLinea = posicionLinea;
        this.posicionColumna = posicionColumna;
        this.variable = variable;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public int getPosicionLinea() {
        return posicionLinea;
    }

    public void setPosicionLinea(int posicionLinea) {
        this.posicionLinea = posicionLinea;
    }

    public int getPosicionColumna() {
        return posicionColumna;
    }

    public void setPosicionColumna(int posicionColumna) {
        this.posicionColumna = posicionColumna;
    }

    public Variable getVariable() {
        return variable;
    }

    public void setVariable(Variable variable) {
        this.variable = variable;
    }

    @Override
    public String toString() {
        return "Simbolo{" + "id=" + id + ", tipo=" + tipo + ", token=" + token + ", posicionLinea=" + posicionLinea + ", posicionColumna=" + posicionColumna + ", variable=" + variable + '}';
    }
}

/*
 «Copyright 2022 Dayron Antony Chaves Sandoval»

This file is part of ChavesDayron_Proyecto_3307.

ChavesDayron_Proyecto_3307 is open source software: you can redistribute it and/or modify it under the terms of the Apache 2.0 License as published by the Apache Foundation.

ChavesDayron_Proyecto_3307 is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the Apache 2.0 License for more details.

You should have received a copy of the Apache 2.0 License along with ChavesDayron_Proyecto_3307. If not, see <http://www.apache.org/licenses/LICENSE-2.0/>.
*/
