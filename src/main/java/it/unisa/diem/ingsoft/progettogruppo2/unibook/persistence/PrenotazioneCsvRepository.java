/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 * @file PrenotazioneCsvRepository.java
 * @brief Implementazione della persistenza CSV per le entità Prenotazione.
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.persistence;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.PersistenzaException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Aula;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Docente;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Prenotazione;
import java.nio.file.Path;
import java.util.Map;

 /**
 *
 * @author marco
 */
public class PrenotazioneCsvRepository extends CsvRepository<Prenotazione> {

    private final Map<String, Aula> mappaAule;
    private final Map<String, Docente> mappaDocenti;

    /**
     * @brief Costruisce il repository prenotazioni risolvendo i riferimenti ad aule e docenti.
     * @param filePath Percorso del file CSV delle prenotazioni.
     * @param mappaAule Mappa delle aule indicizzata per codice.
     * @param mappaDocenti Mappa dei docenti indicizzata per matricola.
     */
    public PrenotazioneCsvRepository(Path filePath, Map<String, Aula> mappaAule, Map<String, Docente> mappaDocenti) {
        super(filePath);
        this.mappaAule = mappaAule;
        this.mappaDocenti = mappaDocenti;
    }

    @Override
    protected String getHeaderCsv() { throw new UnsupportedOperationException("Not supported yet."); }

    @Override
    protected String toCsvRow(Prenotazione elemento) { throw new UnsupportedOperationException("Not supported yet."); }

    @Override
    protected Prenotazione fromCsvRow(String riga) throws PersistenzaException {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}

