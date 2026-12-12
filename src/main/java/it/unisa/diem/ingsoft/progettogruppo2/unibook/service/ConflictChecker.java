/**
* @file ConflictChecker.java
* @brief Componente dedicato al rilevamento di conflitti temporali su aule, docenti e blocchi post-esame (requisiti FI4.5, FI4.6, FI4.7, UC3.4).
*/
package it.unisa.diem.ingsoft.progettogruppo2.unibook.service;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.ConflittoException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Prenotazione;
import java.util.List;

/**
* @brief Verifica l'assenza di sovrapposizioni orarie su aula, docente e margine post-esame di 60 minuti.
* @author Domenico Roseti
*/
public class ConflictChecker {

    /**     
    * @brief Verifica che la prenotazione candidata non generi conflitti con le prenotazioni già registrate.
    * @param[in] candidata Nuova prenotazione o prenotazione modificata da verificare.
    * @param[in] esistenti Elenco delle prenotazioni già presenti in archivio.
    * @param[in] idDaIgnorare Identificativo della prenotazione in corso di modifica da escludere dal controllo (null in fase di nuova creazione).
    * @pre candidata != null && esistenti != null
    * @post Nessuna eccezione sollevata se e solo se nella data della candidata non sussistono sovrapposizioni sulla stessa aula (tenendo conto del blocco post-esame di 60 minuti) né sullo stesso docente.
    * @throws ConflittoException Se si rileva sovrapposizione di aula, indisponibilità del docente o violazione del blocco post-esame.
    */
    public void verificaConflitti(Prenotazione candidata, List<Prenotazione> esistenti, String idDaIgnorare)
            throws ConflittoException {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}