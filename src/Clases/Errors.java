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

//tipo de objeto que almacena informacion sobre errores
public class Errors implements Comparable<Errors> {

    /*
    [VARIABLES DE LA CLASE]
    o lexema: simbolo culpable de generar el error
    o id: id del error, usado para buscar la descripcion del error en diccionario
    o descripcion: descripcion detallada de porque ocurrio el error
    o ubicacion: posicion de linea del archivo mingol que genero el problema
     */
    private String lexema;
    private int id;
    private String descripcion;
    private int ubicacion;

    public Errors() {
    }

    public Errors(int id) {
        this.id = id;
        this.descripcion = Diccionario.ERRORES[id];
    }

    public Errors(String lexema, int id, String descripcion, int ubicacion) {
        this.lexema = lexema;
        this.id = id;
        this.descripcion = descripcion;
        this.ubicacion = ubicacion;
    }

    public String getLexema() {
        return lexema;
    }

    public void setLexema(String lexema) {
        this.lexema = lexema;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(int ubicacion) {
        this.ubicacion = ubicacion;
    }

    @Override
    public String toString() {
        String idFormateado = String.format("%03d", id);

        if (id == 0 || id == 7 || id == 76 || id == 12) {//para lineas donde no hay lexema culpable
            return "        " + "ERROR " + idFormateado + ": " + descripcion;
        } else if (id == 14) { //para advertencias [no se escribe ERROR]
            return "        " + descripcion;
        } else {
            return "        " + "ERROR " + idFormateado + ": " + descripcion + " [" + lexema + "]";
        }
    }

    //Este metodo permite ordenar los errores por ubicacion.
    //De ese modo se facilita el proceso de escritura.
    @Override
    public int compareTo(Errors o) {
        int compareUbicacion = ((Errors) o).getUbicacion();

        //  Ascendente
        return this.ubicacion - compareUbicacion;

        // Descendente
        // return compareUbicacion - this.Ubicacion;
    }
}

/*
 «Copyright 2022 Dayron Antony Chaves Sandoval»

This file is part of ChavesDayron_Proyecto_3307.

ChavesDayron_Proyecto_3307 is open source software: you can redistribute it and/or modify it under the terms of the Apache 2.0 License as published by the Apache Foundation.

ChavesDayron_Proyecto_3307 is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the Apache 2.0 License for more details.

You should have received a copy of the Apache 2.0 License along with ChavesDayron_Proyecto_3307. If not, see <http://www.apache.org/licenses/LICENSE-2.0/>.
*/
