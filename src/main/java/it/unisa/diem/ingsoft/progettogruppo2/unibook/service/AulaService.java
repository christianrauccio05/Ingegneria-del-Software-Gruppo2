/**
 * @file AulaService.java
 * @brief Servizio di business logic per la gestione dell'anagrafica delle aule (requisiti BF01, FI1.1–FI1.7, UC1).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.service;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.DuplicatoException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.PersistenzaException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.ValidazioneException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Aula;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.TipologiaAula;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.persistence.Repository;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.util.ValidatoriInput;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @brief Gestisce le operazioni CRUD, la ricerca e la persistenza dell'anagrafica delle aule.
 * @invariant `repository != null && aule != null`
 * @author Domenico Roseti
 */
public class AulaService {

    private final Repository<Aula> repository;
    private final List<Aula> aule;

    /**
     * @brief Costruisce il servizio di gestione aule collegandolo al relativo repository.
     * @param[in] repository Repository utilizzato per caricare e salvare l'anagrafica delle aule.
     * @pre `repository != null`
     * @post L'istanza è inizializzata con una lista in memoria vuota e pronta al caricamento.
     */
    public AulaService(Repository<Aula> repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Il repository delle aule non può essere nullo.");
        }
        this.repository = repository;
        this.aule = new ArrayList<>();
    }

    /**
     * @brief Carica in memoria tutte le aule dall'archivio persistente (requisito FI5.2).
     * @post La collezione in memoria riflette il contenuto dell'archivio persistente.
     * @throws PersistenzaException Se si verifica un errore di lettura o parsing dal file CSV.
     */
    public void carica() throws PersistenzaException {
        List<Aula> caricate = repository.caricaTutti();
        aule.clear();
        aule.addAll(caricate);
    }

    /**
     * @brief Salva sull'archivio persistente l'intera anagrafica delle aule in memoria (requisito FI5.1).
     * @post Tutte le aule in memoria risultano salvate in modo persistente.
     * @throws PersistenzaException Se si verifica un errore di scrittura su file CSV.
     */
    public void salva() throws PersistenzaException {
        repository.salvaTutti(aule);
    }

    /**
     * @brief Restituisce l'elenco completo delle aule registrate (requisito FI1.5).
     * @return Lista delle aule presenti in anagrafica.
     * @post Il valore restituito non è mai `null`.
     */
    public List<Aula> getTutte() {
        return new ArrayList<>(aule);
    }

    /**
     * @brief Ricerca un'aula tramite il suo codice identificativo univoco (case-insensitive).
     * @param[in] codice Codice identificativo dell'aula da cercare.
     * @return `Optional` contenente l'aula trovata, oppure `Optional.empty()` se assente o codice non valido.
     */
    public Optional<Aula> cercaPerCodice(String codice) {
        if (codice == null || codice.trim().isEmpty()) {
            return Optional.empty();
        }
        String codiceCercato = codice.trim();
        return aule.stream()
                .filter(a -> a.getCodice().trim().equalsIgnoreCase(codiceCercato))
                .findFirst();
    }

    /**
     * @brief Aggiunge una nuova aula all'anagrafica verificando validità formale e univocità del codice (requisiti FI1.1, FI1.2).
     * @param[in] aula Nuova istanza di `Aula` da registrare.
     * @pre `aula != null`
     * @post L'aula è aggiunta all'elenco in memoria e l'archivio è aggiornato su file.
     * @throws ValidazioneException Se i dati dell'aula sono nulli, vuoti, contengono `;` o hanno capienza non valida.
     * @throws DuplicatoException Se esiste già un'aula con lo stesso codice identificativo (case-insensitive).
     * @throws PersistenzaException Se fallisce il salvataggio automatico su file CSV.
     */
    public void aggiungi(Aula aula) throws ValidazioneException, DuplicatoException, PersistenzaException {
        if (aula == null) {
            throw new ValidazioneException("I dati dell'aula non possono essere nulli.");
        }

        ValidatoriInput.validaStringaNonVuota(aula.getCodice(), "codice");
        ValidatoriInput.validaAssenzaDelimitatoreCsv(aula.getCodice(), "codice");
        ValidatoriInput.validaStringaNonVuota(aula.getNome(), "nome");
        ValidatoriInput.validaAssenzaDelimitatoreCsv(aula.getNome(), "nome");
        ValidatoriInput.validaStringaNonVuota(aula.getEdificio(), "edificio");
        ValidatoriInput.validaAssenzaDelimitatoreCsv(aula.getEdificio(), "edificio");
        ValidatoriInput.validaInteroPositivo(aula.getCapienza(), "capienza");
        if (aula.getTipologia() == null) {
            throw new ValidazioneException("La tipologia dell'aula è obbligatoria.");
        }

        if (cercaPerCodice(aula.getCodice()).isPresent()) {
            throw new DuplicatoException("Esiste già un'aula con codice '" + aula.getCodice().trim() + "'.");
        }

        aule.add(aula);
        salva();
    }

    /**
     * @brief Aggiorna i dati modificabili di un'aula esistente mantenendone invariato il codice identificativo (requisito FI1.3).
     * @param[in] aulaModificata Istanza di `Aula` contenente il codice esistente e i nuovi valori aggiornati.
     * @pre `aulaModificata != null`
     * @post I dati dell'aula corrispondente sono aggiornati in memoria e salvati su file.
     * @throws ValidazioneException Se l'aula non esiste in anagrafica oppure i nuovi campi violano i vincoli di dominio.
     * @throws PersistenzaException Se fallisce il salvataggio automatico su file CSV.
     */
    public void modifica(Aula aulaModificata) throws ValidazioneException, PersistenzaException {
        if (aulaModificata == null) {
            throw new ValidazioneException("I dati dell'aula non possono essere nulli.");
        }

        ValidatoriInput.validaStringaNonVuota(aulaModificata.getNome(), "nome");
        ValidatoriInput.validaAssenzaDelimitatoreCsv(aulaModificata.getNome(), "nome");
        ValidatoriInput.validaStringaNonVuota(aulaModificata.getEdificio(), "edificio");
        ValidatoriInput.validaAssenzaDelimitatoreCsv(aulaModificata.getEdificio(), "edificio");
        ValidatoriInput.validaInteroPositivo(aulaModificata.getCapienza(), "capienza");
        if (aulaModificata.getTipologia() == null) {
            throw new ValidazioneException("La tipologia dell'aula è obbligatoria.");
        }

        Optional<Aula> esistente = cercaPerCodice(aulaModificata.getCodice());
        if (!esistente.isPresent()) {
            throw new ValidazioneException("Non esiste alcuna aula con codice '" + aulaModificata.getCodice() + "'.");
        }

        // Si aggiorna l'istanza già presente in anagrafica, così i riferimenti delle prenotazioni restano validi.
        Aula aula = esistente.get();
        aula.setNome(aulaModificata.getNome());
        aula.setEdificio(aulaModificata.getEdificio());
        aula.setPiano(aulaModificata.getPiano());
        aula.setCapienza(aulaModificata.getCapienza());
        aula.setTipologia(aulaModificata.getTipologia());
        aula.setElettrificata(aulaModificata.isElettrificata());
        salva();
    }

    /**
     * @brief Elimina un'aula dall'anagrafica solo se non risultano prenotazioni future a suo carico (requisito FI1.4).
     * @param[in] codice Codice identificativo dell'aula da rimuovere.
     * @param[in] haPrenotazioniFuture `true` se esistono prenotazioni future associate all'aula, `false` altrimenti.
     * @pre `codice != null && !codice.trim().isEmpty()`
     * @post L'aula è rimossa dall'anagrafica in memoria e su file, preservando eventuali prenotazioni passate storiche.
     * @throws ValidazioneException Se il codice è invalido, l'aula non esiste oppure `haPrenotazioniFuture` è `true`.
     * @throws PersistenzaException Se fallisce il salvataggio automatico su file CSV.
     */
    public void elimina(String codice, boolean haPrenotazioniFuture) throws ValidazioneException, PersistenzaException {
        ValidatoriInput.validaStringaNonVuota(codice, "codice");

        Optional<Aula> esistente = cercaPerCodice(codice);
        if (!esistente.isPresent()) {
            throw new ValidazioneException("Non esiste alcuna aula con codice '" + codice.trim() + "'.");
        }
        if (haPrenotazioniFuture) {
            throw new ValidazioneException("L'aula '" + codice.trim() + "' non può essere eliminata perché ha prenotazioni future.");
        }

        aule.remove(esistente.get());
        salva();
    }
    
    /**
     * @brief Filtra le aule in anagrafica secondo criteri combinabili di testo, tipologia, capienza ed elettrificazione (requisito FI1.7, UC1.5).
     * @param[in] filtroTesto Testo da ricercare nel codice o nel nome dell'aula (case-insensitive; ignorato se `null` o vuoto).
     * @param[in] tipologia Tipologia di spazio didattico richiesta (`null` per includere tutte le tipologie).
     * @param[in] capienzaMinima Numero minimo di posti richiesto (`null` per nessun vincolo di capienza).
     * @param[in] soloElettrificate Se `true`, restituisce esclusivamente le aule dotate di postazioni elettrificate.
     * @return Lista delle aule che soddisfano tutti i criteri impostati.
     * @post Il valore restituito non è mai `null`.
     */
    public List<Aula> cerca(String filtroTesto, TipologiaAula tipologia, Integer capienzaMinima, boolean soloElettrificate) {
        final boolean filtraTesto = filtroTesto != null && !filtroTesto.trim().isEmpty();
        final String testo = filtraTesto ? filtroTesto.trim().toLowerCase() : "";

        return aule.stream()
                .filter(a -> !filtraTesto
                        || a.getCodice().toLowerCase().contains(testo)
                        || a.getNome().toLowerCase().contains(testo))
                .filter(a -> tipologia == null || a.getTipologia() == tipologia)
                .filter(a -> capienzaMinima == null || a.getCapienza() >= capienzaMinima)
                .filter(a -> !soloElettrificate || a.isElettrificata())
                .collect(Collectors.toList());
    }
}
