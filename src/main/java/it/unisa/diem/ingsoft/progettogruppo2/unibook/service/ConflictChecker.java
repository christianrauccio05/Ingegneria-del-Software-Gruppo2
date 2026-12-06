/**
 * @file ConflictChecker.java
 * @brief Componente dedicato al rilevamento di conflitti temporali su aule, docenti e blocchi post-esame.
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.service;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.ConflittoException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Prenotazione;
import java.util.List;

public class ConflictChecker {

    /**
     * @brief Verifica che la prenotazione candidata non generi conflitti con le prenotazioni esistenti.
     * @param candidata Nuova prenotazione o prenotazione modificata da verificare.
     * @param esistenti Elenco delle prenotazioni già registrate.
     * @param idDaIgnorare ID eventuale della prenotazione in corso di modifica (null per nuova creazione).
     * @throws ConflittoException Se si rileva sovrapposizione di aula, docente o blocco post-esame.
     */
    public void verificaConflitti(Prenotazione candidata, List<Prenotazione> esistenti, String idDaIgnorare)
            throws ConflittoException {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
