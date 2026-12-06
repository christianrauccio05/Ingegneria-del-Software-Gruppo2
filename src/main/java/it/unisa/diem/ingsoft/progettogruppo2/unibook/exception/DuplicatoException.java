/**
 * @file DuplicatoException.java
 * @brief Eccezione lanciata quando si tenta di inserire un'entità con identificativo già esistente.
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.exception;

/**
 * @brief Eccezione checked che segnala la violazione del vincolo di univocità (codice aula o email docente).
 * @author Christian Rauccio
 */
public class DuplicatoException extends Exception {

    /**
     * @brief Costruisce l'eccezione con un messaggio descrittivo.
     * @param[in] message Messaggio di errore descrittivo.
     * @post `getMessage().equals(message)`
     */
    public DuplicatoException(String message) {
        super(message);
    }

    /**
     * @brief Costruisce l'eccezione con un messaggio descrittivo e la causa originale.
     * @param[in] message Messaggio di errore descrittivo.
     * @param[in] cause Eccezione originale che ha causato l'errore.
     * @post `getMessage().equals(message) && getCause() == cause`
     */
    public DuplicatoException(String message, Throwable cause) {
        super(message, cause);
    }
}


