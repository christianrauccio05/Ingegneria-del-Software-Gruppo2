/**
 * @file PrenotazioneCsvRepository.java
 * @brief Implementazione della persistenza CSV per le entità Prenotazione (requisiti ED3, FI2.4, FI5.2, IS1).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.persistence;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.PersistenzaException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Aula;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Docente;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Prenotazione;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.TipologiaAttivita;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.Objects;

/**
 * @brief Repository concreto per la serializzazione e deserializzazione delle prenotazioni su file `prenotazioni.csv`.
 * @author marco
 * @invariant `filePath != null && mappaAule != null && mappaDocenti != null`
 */
public class PrenotazioneCsvRepository extends CsvRepository<Prenotazione> {

    private static final String HEADER = "id;codiceAula;emailDocente;tipologiaAttivita;nomeAttivita;data;oraInizio;oraFine;idSerieRicorrente";
    private static final int NUMERO_COLONNE = 9;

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
        this.mappaAule = Objects.requireNonNull(mappaAule, "mappaAule non può essere null.");
        this.mappaDocenti = Objects.requireNonNull(mappaDocenti, "mappaDocenti non può essere null.");
    }

    /**
     * @brief Restituisce l'intestazione CSV per l'archivio prenotazioni.
     * @return Riga di intestazione del file `prenotazioni.csv`.
     */
    @Override
    protected String getHeaderCsv() {
        return HEADER;
    }

    /**
     * @brief Serializza un'istanza di `Prenotazione` in una riga CSV preservando anche i riferimenti storici.
     * @param[in] elemento Istanza di `Prenotazione` da serializzare.
     * @pre `elemento != null`
     * @return Riga CSV rappresentante la prenotazione (con campo `idSerieRicorrente` vuoto se singola).
     */
    @Override
    protected String toCsvRow(Prenotazione elemento) {
        if (elemento == null) {
            throw new IllegalArgumentException("La prenotazione da serializzare non può essere null.");
        }

        String idSerie = (elemento.getIdSerieRicorrente() != null) ? elemento.getIdSerieRicorrente() : "";

        return String.join(";",
                elemento.getId(),
                elemento.getCodiceAula(),
                elemento.getEmailDocente(),
                elemento.getTipologiaAttivita().name(),
                elemento.getNomeAttivita(),
                elemento.getData().toString(),
                elemento.getOraInizio().toString(),
                elemento.getOraFine().toString(),
                idSerie
        );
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
        if (riga == null || riga.trim().isEmpty()) {
            throw new PersistenzaException("Riga CSV prenotazione vuota o nulla.");
        }

        String[] colonne = riga.split(";", -1);
        if (colonne.length != NUMERO_COLONNE) {
            throw new PersistenzaException("Formato riga prenotazione non valido (attese "
                    + NUMERO_COLONNE + " colonne, trovate " + colonne.length + "): " + riga);
        }

        try {
            String id = colonne[0].trim();
            String codiceAula = colonne[1].trim();
            String emailDocente = colonne[2].trim();
            TipologiaAttivita tipologia = TipologiaAttivita.valueOf(colonne[3].trim().toUpperCase());
            String nomeAttivita = colonne[4].trim();
            LocalDate data = LocalDate.parse(colonne[5].trim());
            LocalTime oraInizio = LocalTime.parse(colonne[6].trim());
            LocalTime oraFine = LocalTime.parse(colonne[7].trim());
            String idSerie = colonne[8].trim().isEmpty() ? null : colonne[8].trim();

            Aula aula = mappaAule.get(codiceAula);
            Docente docente = mappaDocenti.get(emailDocente);

            return new Prenotazione(id, codiceAula, emailDocente, aula, docente,
                    tipologia, nomeAttivita, data, oraInizio, oraFine, idSerie);
        } catch (DateTimeParseException | IllegalArgumentException e) {
            throw new PersistenzaException("Dati malformati nella riga prenotazione: " + riga, e);
        }
    }
}