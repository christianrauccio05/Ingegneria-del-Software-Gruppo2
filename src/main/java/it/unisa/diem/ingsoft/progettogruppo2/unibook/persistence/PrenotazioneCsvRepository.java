/**
 * @file PrenotazioneCsvRepository.java
 * @brief Implementazione della persistenza CSV per le entità Prenotazione (requisiti ED3, FI2.4, FI5.2, IS1).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.persistence;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.PersistenzaException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Aula;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Docente;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Prenotazione;
import java.nio.file.Path;
import java.util.Map;

/**
 * @brief Repository concreto per la serializzazione e deserializzazione delle prenotazioni su file `prenotazioni.csv`.
 * @author marco
 * @invariant `filePath != null && mappaAule != null && mappaDocenti != null`
 */
public class PrenotazioneCsvRepository extends CsvRepository<Prenotazione> {

    private final Map<String, Aula> mappaAule;
    private final Map<String, Docente> mappaDocenti;

    /**
     * @brief Costruisce il repository prenotazioni risolvendo i riferimenti ad aule e docenti caricati in memoria.
     * @param[in] filePath Percorso del file CSV delle prenotazioni.
     * @param[in] mappaAule Mappa delle aule attive indicizzata per codice identificativo.
     * @param[in] mappaDocenti Mappa dei docenti attivi indicizzata per indirizzo e-mail istituzionale.
     * @pre `filePath != null && mappaAule != null && mappaDocenti != null`
     * @post L'istanza è inizializzata con il percorso e le mappe di lookup fornite.
     */
    public PrenotazioneCsvRepository(Path filePath, Map<String, Aula> mappaAule, Map<String, Docente> mappaDocenti) {
        super(filePath);
        this.mappaAule = mappaAule;
        this.mappaDocenti = mappaDocenti;
    }

    /**
     * @brief Restituisce l'intestazione CSV per l'archivio prenotazioni.
     * @return Riga di intestazione del file `prenotazioni.csv`.
     */
    @Override
    protected String getHeaderCsv() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Serializza un'istanza di `Prenotazione` in una riga CSV preservando anche i riferimenti storici.
     * @param[in] elemento Istanza di `Prenotazione` da serializzare.
     * @pre `elemento != null`
     * @return Riga CSV rappresentante la prenotazione (con campo `idSerieRicorrente` vuoto se singola).
     */
    @Override
    protected String toCsvRow(Prenotazione elemento) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Deserializza una riga del file `prenotazioni.csv` ricostruendo l'istanza di `Prenotazione` e collegandola ad `Aula` e `Docente` se presenti in anagrafica.
     * @param[in] riga Riga letta dal file CSV delle prenotazioni.
     * @pre `riga != null`
     * @return Istanza di `Prenotazione` ricostruita (con riferimento `aula` o `docente` eventualmente `null` per prenotazioni storiche).
     * @throws PersistenzaException Se la riga ha un numero di colonne errato oppure date, orari o tipologie malformate.
     */
    @Override
    protected Prenotazione fromCsvRow(String riga) throws PersistenzaException {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}