/**
* @file ConflictChecker.java
* @brief Componente dedicato al rilevamento di conflitti temporali su aule, docenti e blocchi post-esame (requisiti FI4.5, FI4.6, FI4.7, UC3.4).
*/
package it.unisa.diem.ingsoft.progettogruppo2.unibook.service;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.ConflittoException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Prenotazione;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.util.CostantiUniBook;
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
        for (Prenotazione esistente : esistenti) {
            if (idDaIgnorare != null && idDaIgnorare.equalsIgnoreCase(esistente.getId())) {
                continue;
            }
            if (!candidata.getData().equals(esistente.getData())) {
                continue;
            }

            boolean stessaAula = candidata.getCodiceAula().equalsIgnoreCase(esistente.getCodiceAula());
            boolean stessoDocente = candidata.getEmailDocente().equalsIgnoreCase(esistente.getEmailDocente());
            if (!stessaAula && !stessoDocente) {
                continue;
            }

            // Le fasce sono semiaperte [inizio, fine): due prenotazioni consecutive non si sovrappongono.
            // Per le fasce "effettive" si include il blocco post-esame di entrambe le prenotazioni.
            boolean sovrapposizioneEffettiva =
                    candidata.getOraInizio().isBefore(esistente.getOraFineEffettiva())
                    && esistente.getOraInizio().isBefore(candidata.getOraFineEffettiva());
            if (!sovrapposizioneEffettiva) {
                continue;
            }

            boolean sovrapposizioneReale =
                    candidata.getOraInizio().isBefore(esistente.getOraFine())
                    && esistente.getOraInizio().isBefore(candidata.getOraFine());

            if (sovrapposizioneReale && stessaAula) {
                throw new ConflittoException("L'aula " + esistente.getCodiceAula() + " è già occupata il "
                        + esistente.getData() + " dalle " + esistente.getOraInizio()
                        + " alle " + esistente.getOraFine() + ".");
            }
            if (sovrapposizioneReale) {
                throw new ConflittoException("Il docente " + esistente.getEmailDocente() + " è già impegnato il "
                        + esistente.getData() + " dalle " + esistente.getOraInizio()
                        + " alle " + esistente.getOraFine() + ".");
            }

            String risorsa = stessaAula
                    ? "l'aula " + esistente.getCodiceAula()
                    : "il docente " + esistente.getEmailDocente();
            throw new ConflittoException("Violazione del blocco post-esame di "
                    + CostantiUniBook.MINUTI_BLOCCO_POST_ESAME + " minuti: " + risorsa
                    + " non è disponibile il " + candidata.getData() + " dalle " + candidata.getOraInizio()
                    + " alle " + candidata.getOraFine() + ".");
        }
    }
}
