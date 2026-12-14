/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 * @file PersistenzaException.java
 * @brief Eccezione lanciata in caso di errori di lettura, scrittura o parsing sui file CSV.
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.exception;

/**
 *
 * @author Christian Rauccio
 */
public class PersistenzaException extends Exception {
    /**
     * @brief Costruisce l'eccezione con un messaggio descrittivo.
     * @param[in] message Messaggio di errore.
     */
    public PersistenzaException(String message) {
        super(message);
    }

    /**
     * @brief Costruisce l'eccezione con un messaggio e la causa originale.
     * @param[in] message Messaggio di errore.
     * @param[in] cause Eccezione originale.
     */
    public PersistenzaException(String message, Throwable cause) {
        super(message, cause);
    }
}


