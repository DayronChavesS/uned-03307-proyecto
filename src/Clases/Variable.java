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

public class Variable {

    /*
    [VARIABLES DE LA CLASE]
    o varDeclarada: indica si la variable fue declarada o no.
    o varTipoDeDato: indica el tipo de dato de la variable (INT, REAL, CHAR, ETIQUETA)
    o varValor: indica el valor de la variable
     */
    private boolean varDeclarada;
    private String varTipoDeDato;
    private int varValor;

    public Variable() {
    }

    public Variable(boolean varDeclarada, String varTipoDeDato, int varValor) {
        this.varDeclarada = varDeclarada;
        this.varTipoDeDato = varTipoDeDato;
        this.varValor = varValor;
    }

    public boolean isVarDeclarada() {
        return varDeclarada;
    }

    public void setVarDeclarada(boolean varDeclarada) {
        this.varDeclarada = varDeclarada;
    }

    public String getVarTipoDeDato() {
        return varTipoDeDato;
    }

    public void setVarTipoDeDato(String varTipoDeDato) {
        this.varTipoDeDato = varTipoDeDato;
    }

    public int getVarValor() {
        return varValor;
    }

    public void setVarValor(int varValor) {
        this.varValor = varValor;
    }

    @Override
    public String toString() {
        return "Variable{" + "varDeclarada=" + varDeclarada + ", varTipoDeDato=" + varTipoDeDato + ", varValor=" + varValor + '}';
    }

}

/*
 «Copyright 2022 Dayron Antony Chaves Sandoval»

This file is part of ChavesDayron_Proyecto_3307.

ChavesDayron_Proyecto_3307 is open source software: you can redistribute it and/or modify it under the terms of the Apache 2.0 License as published by the Apache Foundation.

ChavesDayron_Proyecto_3307 is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the Apache 2.0 License for more details.

You should have received a copy of the Apache 2.0 License along with ChavesDayron_Proyecto_3307. If not, see <http://www.apache.org/licenses/LICENSE-2.0/>.
*/
