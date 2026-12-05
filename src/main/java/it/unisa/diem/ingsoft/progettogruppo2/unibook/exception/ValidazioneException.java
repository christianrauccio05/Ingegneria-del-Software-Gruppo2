/**
 * @file ValidazioneException.java
 * @brief Eccezione lanciata quando i dati in ingresso violano i vincoli formali o di dominio.
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.exception;

/**
 * @brief Eccezione checked che segnala il fallimento della validazione di dati o regole di business.
 * @author Christian Rauccio
 */
public class ValidazioneException extends Exception {

    /**
     * @brief Costruisce l'eccezione con un messaggio descrittivo.
     * @param[in] message Messaggio di errore descrittivo.
     * @post `getMessage().equals(message)`
     */
    public ValidazioneException(String message) {
        super(message);
    }

    /**
     * @brief Costruisce l'eccezione con un messaggio descrittivo e la causa originale.
     * @param[in] message Messaggio di errore descrittivo.
     * @param[in] cause Eccezione originale che ha causato l'errore.
     * @post `getMessage().equals(message) && getCause() == cause`
     */
    public ValidazioneException(String message, Throwable cause) {
        super(message, cause);
    }
}


