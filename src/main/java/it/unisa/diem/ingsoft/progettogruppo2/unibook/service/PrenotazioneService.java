/**
 * @file PrenotazioneService.java
 * @brief Servizio centrale per creazione, modifica, cancellazione, filtro e ricerca disponibilità aule (requisiti BF03, BF04, UC3).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.service;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.ConflittoException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.PersistenzaException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.ValidazioneException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Aula;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Docente;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Prenotazione;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.TipologiaAttivita;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.TipologiaAula;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.persistence.Repository;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.recurrence.RecurrencePolicy;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.util.ValidatoriInput;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @brief Coordina la logica applicativa delle prenotazioni singole e ricorrenti e la ricerca delle aule libere.
 * @invariant `repository != null && conflictChecker != null && recurrencePolicy != null && prenotazioni != null`
 * @author Domenico Roseti
 */
public class PrenotazioneService {

    private final Repository<Prenotazione> repository;
    private final ConflictChecker conflictChecker;
    private final RecurrencePolicy recurrencePolicy;
    private final List<Prenotazione> prenotazioni;

    /**
     * @brief Costruisce il servizio prenotazioni iniettando repository, gestore conflitti e politica di ricorrenza.
     * @param[in] repository Repository utilizzato per la persistenza su file CSV delle prenotazioni.
     * @param[in] conflictChecker Componente incaricato della verifica dei conflitti temporali.
     * @param[in] recurrencePolicy Strategia di generazione delle occorrenze settimanali.
     * @pre `repository != null && conflictChecker != null && recurrencePolicy != null`
     * @post L'istanza è inizializzata con le dipendenze fornite e una lista in memoria vuota.
     */
    public PrenotazioneService(Repository<Prenotazione> repository,
                               ConflictChecker conflictChecker,
                               RecurrencePolicy recurrencePolicy) {
        if (repository == null || conflictChecker == null || recurrencePolicy == null) {
            throw new IllegalArgumentException("Repository, ConflictChecker e RecurrencePolicy non possono essere nulli.");
        }
        this.repository = repository;
        this.conflictChecker = conflictChecker;
        this.recurrencePolicy = recurrencePolicy;
        this.prenotazioni = new ArrayList<>();
    }

    /**
     * @brief Carica in memoria tutte le prenotazioni dall'archivio persistente (requisito FI5.2).
     * @post La collezione in memoria riflette il contenuto dell'archivio persistente.
     * @throws PersistenzaException Se si verifica un errore di lettura o parsing dal file CSV.
     */
    public void carica() throws PersistenzaException {
        List<Prenotazione> caricate = repository.caricaTutti();
        prenotazioni.clear();
        prenotazioni.addAll(caricate);
    }

    /**
     * @brief Salva sull'archivio persistente l'intero elenco delle prenotazioni in memoria (requisito FI5.1).
     * @post Tutte le prenotazioni in memoria risultano salvate in modo persistente.
     * @throws PersistenzaException Se si verifica un errore di scrittura su file CSV.
     */
    public void salva() throws PersistenzaException {
        repository.salvaTutti(prenotazioni);
    }

    /**
     * @brief Restituisce l'elenco completo delle prenotazioni registrate (requisito FI3.6).
     * @return Lista delle prenotazioni presenti in archivio.
     * @post Il valore restituito non è mai `null`.
     */
    public List<Prenotazione> getTutte() {
        return new ArrayList<>(prenotazioni);
    }

    /**
     * @brief Crea e salva una nuova prenotazione singola previa validazione formale e verifica conflitti (requisiti FI3.1–FI3.3).
     * @param[in] aula Aula selezionata per la prenotazione.
     * @param[in] docente Docente responsabile dell'attività.
     * @param[in] data Data della prenotazione (giorno lavorativo Lunedì–Venerdì).
     * @param[in] oraInizio Orario di inizio (allineato al 30° minuto nella fascia `08:30–18:30`).
     * @param[in] oraFine Orario di fine (allineato al 30° minuto nella fascia `08:30–18:30`).
     * @param[in] tipologia Tipologia dell'attività didattica o istituzionale.
     * @param[in] descrizione Denominazione dell'attività.
     * @return Istanza di `Prenotazione` creata e salvata.
     * @post La nuova prenotazione è aggiunta in memoria e salvata su file CSV.
     * @throws ValidazioneException Se uno dei parametri viola i vincoli formali o temporali di dominio.
     * @throws ConflittoException Se l'aula, il docente o il margine post-esame risultano occupati nella fascia richiesta.
     * @throws PersistenzaException Se fallisce il salvataggio automatico su file CSV.
     */
    public Prenotazione creaSingola(Aula aula, Docente docente, LocalDate data,
                                    LocalTime oraInizio, LocalTime oraFine,
                                    TipologiaAttivita tipologia, String descrizione)
            throws ValidazioneException, ConflittoException, PersistenzaException {
        if (aula == null) {
            throw new ValidazioneException("L'aula è obbligatoria.");
        }
        if (docente == null) {
            throw new ValidazioneException("Il docente è obbligatorio.");
        }
        if (tipologia == null) {
            throw new ValidazioneException("La tipologia di attività è obbligatoria.");
        }
        ValidatoriInput.validaGiornoLavorativo(data);
        ValidatoriInput.validaSlotOrario(oraInizio, oraFine);
        ValidatoriInput.validaStringaNonVuota(descrizione, "descrizione");
        ValidatoriInput.validaAssenzaDelimitatoreCsv(descrizione, "descrizione");
        if (data.isBefore(LocalDate.now())) {
            throw new ValidazioneException("Non è possibile effettuare prenotazioni in date passate.");
        }

        Prenotazione candidata = new Prenotazione(UUID.randomUUID().toString(), aula.getCodice(),
                docente.getEmail(), aula, docente, tipologia, descrizione, data, oraInizio, oraFine, null);

        conflictChecker.verificaConflitti(candidata, prenotazioni, null);

        prenotazioni.add(candidata);
        salva();
        return candidata;
    }

    /**
     * @brief Crea in modo atomico una serie di prenotazioni ricorrenti su base settimanale (requisiti FI3.1–FI3.3).
     * @param[in] aula Aula selezionata per la serie ricorrente.
     * @param[in] docente Docente responsabile dell'attività.
     * @param[in] dataInizio Data della prima occorrenza della serie.
     * @param[in] dataFineSerie Data limite entro cui generare le occorrenze settimanali.
     * @param[in] oraInizio Orario di inizio di ciascuna occorrenza.
     * @param[in] oraFine Orario di fine di ciascuna occorrenza.
     * @param[in] tipologia Tipologia dell'attività didattica o istituzionale.
     * @param[in] descrizione Denominazione dell'attività.
     * @return Lista delle prenotazioni generate appartenenti alla medesima serie ricorrente.
     * @post Se tutte le occorrenze sono prive di conflitti, l'intera serie è aggiunta in memoria e salvata su file CSV.
     * @throws ValidazioneException Se i parametri o l'intervallo di date violano i vincoli di dominio.
     * @throws ConflittoException Se almeno una delle date generate presenta conflitti (nessuna occorrenza viene salvata).
     * @throws PersistenzaException Se fallisce il salvataggio automatico su file CSV.
     */
    public List<Prenotazione> creaRicorrente(Aula aula, Docente docente, LocalDate dataInizio,
                                             LocalDate dataFineSerie, LocalTime oraInizio, LocalTime oraFine,
                                             TipologiaAttivita tipologia, String descrizione)
            throws ValidazioneException, ConflittoException, PersistenzaException {
        if (aula == null) {
            throw new ValidazioneException("L'aula è obbligatoria.");
        }
        if (docente == null) {
            throw new ValidazioneException("Il docente è obbligatorio.");
        }
        if (tipologia == null) {
            throw new ValidazioneException("La tipologia di attività è obbligatoria.");
        }
        ValidatoriInput.validaIntervalloDate(dataInizio, dataFineSerie);
        ValidatoriInput.validaGiornoLavorativo(dataInizio);
        ValidatoriInput.validaSlotOrario(oraInizio, oraFine);
        ValidatoriInput.validaStringaNonVuota(descrizione, "descrizione");
        ValidatoriInput.validaAssenzaDelimitatoreCsv(descrizione, "descrizione");
        if (dataInizio.isBefore(LocalDate.now())) {
            throw new ValidazioneException("Non è possibile effettuare prenotazioni in date passate.");
        }

        String idSerie = UUID.randomUUID().toString();
        List<LocalDate> date = recurrencePolicy.generaDate(dataInizio, dataFineSerie);
        List<Prenotazione> nuove = new ArrayList<>();
        List<LocalDate> dateInConflitto = new ArrayList<>();

        for (LocalDate d : date) {
            Prenotazione candidata = new Prenotazione(UUID.randomUUID().toString(), aula.getCodice(),
                    docente.getEmail(), aula, docente, tipologia, descrizione, d, oraInizio, oraFine, idSerie);
            try {
                conflictChecker.verificaConflitti(candidata, prenotazioni, null);
                nuove.add(candidata);
            } catch (ConflittoException e) {
                dateInConflitto.add(d);
            }
        }

        if (!dateInConflitto.isEmpty()) {
            throw new ConflittoException("La serie ricorrente presenta conflitti in " + dateInConflitto.size()
                    + " date: nessuna prenotazione è stata salvata.", dateInConflitto);
        }

        prenotazioni.addAll(nuove);
        salva();
        return nuove;
    }

    /**
     * @brief Modifica una singola prenotazione esistente verificando assenza di nuovi conflitti (requisito FI3.4).
     * @param[in] aggiornata Istanza di `Prenotazione` contenente l'ID esistente e i nuovi valori modificati.
     * @pre `aggiornata != null`
     * @post La prenotazione aggiornata sostituisce la precedente in memoria ed è salvata su file CSV.
     * @throws ValidazioneException Se la prenotazione non esiste o i campi aggiornati violano i vincoli di dominio.
     * @throws ConflittoException Se le modifiche causano conflitti con altre prenotazioni esistenti.
     * @throws PersistenzaException Se fallisce il salvataggio automatico su file CSV.
     */
    public void modificaSingola(Prenotazione aggiornata)
            throws ValidazioneException, ConflittoException, PersistenzaException {
        if (aggiornata == null) {
            throw new ValidazioneException("I dati della prenotazione non possono essere nulli.");
        }

        int indice = -1;
        for (int i = 0; i < prenotazioni.size(); i++) {
            if (prenotazioni.get(i).getId().equalsIgnoreCase(aggiornata.getId())) {
                indice = i;
                break;
            }
        }
        if (indice < 0) {
            throw new ValidazioneException("La prenotazione da modificare non esiste.");
        }

        ValidatoriInput.validaGiornoLavorativo(aggiornata.getData());
        ValidatoriInput.validaSlotOrario(aggiornata.getOraInizio(), aggiornata.getOraFine());
        ValidatoriInput.validaStringaNonVuota(aggiornata.getNomeAttivita(), "descrizione");
        ValidatoriInput.validaAssenzaDelimitatoreCsv(aggiornata.getNomeAttivita(), "descrizione");
        if (aggiornata.getData().isBefore(LocalDate.now())) {
            throw new ValidazioneException("Non è possibile effettuare prenotazioni in date passate.");
        }

        conflictChecker.verificaConflitti(aggiornata, prenotazioni, aggiornata.getId());

        prenotazioni.set(indice, aggiornata);
        salva();
    }

    /**
     * @brief Elimina una singola occorrenza di prenotazione dall'archivio (requisito FI3.5).
     * @param[in] idPrenotazione Identificativo univoco della prenotazione da rimuovere.
     * @pre `idPrenotazione != null && !idPrenotazione.trim().isEmpty()`
     * @post La prenotazione corrispondente è rimossa dalla memoria e l'archivio CSV è aggiornato.
     * @throws PersistenzaException Se fallisce il salvataggio automatico su file CSV.
     */
    public void eliminaSingola(String idPrenotazione) throws PersistenzaException {
        final String id = idPrenotazione.trim();
        prenotazioni.removeIf(p -> p.getId().equalsIgnoreCase(id));
        salva();
    }

    /**
     * @brief Elimina tutte le prenotazioni future appartenenti alla serie ricorrente specificata (requisito FI3.5).
     * @param[in] idSerie Identificativo univoco della serie ricorrente da rimuovere.
     * @pre `idSerie != null && !idSerie.trim().isEmpty()`
     * @post Tutte le prenotazioni future con `idSerieRicorrente` uguale a `idSerie` sono rimosse dalla memoria e dal file CSV, preservando lo storico passato.
     * @throws PersistenzaException Se fallisce il salvataggio automatico su file CSV.
     */
    public void eliminaSerie(String idSerie) throws PersistenzaException {
        final String id = idSerie.trim();
        final LocalDateTime adesso = LocalDateTime.now();
        prenotazioni.removeIf(p -> id.equalsIgnoreCase(p.getIdSerieRicorrente())
                && LocalDateTime.of(p.getData(), p.getOraInizio()).isAfter(adesso));
        salva();
    }

    /**
     * @brief Filtra l'elenco delle prenotazioni in base ai criteri opzionali specificati (requisito FI3.7).
     * @param[in] aula Filtro opzionale sull'aula (`null` per non filtrare per aula).
     * @param[in] docente Filtro opzionale sul docente (`null` per non filtrare per docente).
     * @param[in] tipologia Filtro opzionale sulla tipologia di attività (`null` per non filtrare per tipologia).
     * @param[in] dal Data iniziale inclusiva dell'intervallo di ricerca (`null` per nessun limite inferiore).
     * @param[in] al Data finale inclusiva dell'intervallo di ricerca (`null` per nessun limite superiore).
     * @return Lista delle prenotazioni che soddisfano congiuntamente tutti i filtri non nulli.
     * @post Il valore restituito non è mai `null`.
     */
    public List<Prenotazione> filtraPrenotazioni(Aula aula, Docente docente, TipologiaAttivita tipologia,
                                                 LocalDate dal, LocalDate al) {
        return prenotazioni.stream()
                .filter(p -> aula == null || p.getCodiceAula().equalsIgnoreCase(aula.getCodice().trim()))
                .filter(p -> docente == null || p.getEmailDocente().equalsIgnoreCase(docente.getEmail().trim()))
                .filter(p -> tipologia == null || p.getTipologiaAttivita() == tipologia)
                .filter(p -> dal == null || !p.getData().isBefore(dal))
                .filter(p -> al == null || !p.getData().isAfter(al))
                .collect(Collectors.toList());
    }

    /**
     * @brief Ricerca le aule disponibili su data singola o serie ricorrente settimanale rispettando vincoli strutturali e impegni del docente (requisiti BF04, FI4.1–FI4.3, UC3.1).
     * @param[in] catalogoAule Elenco completo delle aule censite nel sistema.
     * @param[in] dataInizio Data singola oppure data di inizio della serie ricorrente settimanale.
     * @param[in] dataFineSerie Data di fine serie per ricerca ricorrente (`null` se la ricerca riguarda la sola `dataInizio`).
     * @param[in] oraInizio Orario di inizio richiesto.
     * @param[in] oraFine Orario di fine richiesto.
     * @param[in] capienzaMinima Numero minimo di posti richiesti (`<= 0` se nessun vincolo).
     * @param[in] tipologia Tipologia di spazio richiesta (`null` per qualsiasi tipologia).
     * @param[in] soloElettrificate Se `true`, include esclusivamente le aule dotate di postazioni elettrificate.
     * @param[in] docenteDaVerificare Docente opzionale (`null` se non selezionato) di cui verificare l'assenza di conflitti nelle fasce richieste.
     * @return Lista delle aule libere e conformi a tutti i criteri impostati.
     * @pre `catalogoAule != null`
     * @post Ogni aula restituita soddisfa capienza, tipologia ed elettrificazione e non presenta conflitti su alcuna delle date verificate.
     * @throws ValidazioneException Se le date o la fascia oraria richiesta violano i vincoli di dominio.
     */
    public List<Aula> trovaAuleLibere(List<Aula> catalogoAule,
                                      LocalDate dataInizio,
                                      LocalDate dataFineSerie,
                                      LocalTime oraInizio,
                                      LocalTime oraFine,
                                      int capienzaMinima,
                                      TipologiaAula tipologia,
                                      boolean soloElettrificate,
                                      Docente docenteDaVerificare)
            throws ValidazioneException {
        ValidatoriInput.validaGiornoLavorativo(dataInizio);
        ValidatoriInput.validaSlotOrario(oraInizio, oraFine);
        if (dataInizio.isBefore(LocalDate.now())) {
            throw new ValidazioneException("Non è possibile effettuare ricerche in date passate.");
        }

        List<LocalDate> date;
        if (dataFineSerie == null) {
            date = Collections.singletonList(dataInizio);
        } else {
            ValidatoriInput.validaIntervalloDate(dataInizio, dataFineSerie);
            date = recurrencePolicy.generaDate(dataInizio, dataFineSerie);
        }

        // Se nessun docente è selezionato si usa un valore che non può coincidere con alcuna e-mail valida.
        String emailVerifica = (docenteDaVerificare != null)
                ? docenteDaVerificare.getEmail()
                : "nessun-docente-selezionato";

        List<Aula> auleLibere = new ArrayList<>();
        for (Aula aula : catalogoAule) {
            if (capienzaMinima > 0 && aula.getCapienza() < capienzaMinima) {
                continue;
            }
            if (tipologia != null && aula.getTipologia() != tipologia) {
                continue;
            }
            if (soloElettrificate && !aula.isElettrificata()) {
                continue;
            }

            boolean libera = true;
            for (LocalDate d : date) {
                Prenotazione prova = new Prenotazione("prova", aula.getCodice(), emailVerifica, aula,
                        docenteDaVerificare, TipologiaAttivita.LEZIONE, "Verifica disponibilità",
                        d, oraInizio, oraFine, null);
                try {
                    conflictChecker.verificaConflitti(prova, prenotazioni, null);
                } catch (ConflittoException e) {
                    libera = false;
                    break;
                }
            }
            if (libera) {
                auleLibere.add(aula);
            }
        }
        return auleLibere;
    }

    /**
     * @brief Verifica se esistono prenotazioni future associate all'aula specificata (requisito FI1.4, UC1.3).
     * @param[in] codiceAula Codice identificativo dell'aula da controllare (case-insensitive).
     * @param[in] adesso Istante temporale di riferimento rispetto al quale valutare le prenotazioni future.
     * @pre `codiceAula != null && adesso != null`
     * @return `true` se esiste almeno una prenotazione per l'aula con inizio successivo ad `adesso`, `false` altrimenti.
     */
    public boolean haPrenotazioniFuturePerAula(String codiceAula, LocalDateTime adesso) {
        final String codice = codiceAula.trim();
        return prenotazioni.stream()
                .anyMatch(p -> p.getCodiceAula().equalsIgnoreCase(codice)
                        && LocalDateTime.of(p.getData(), p.getOraInizio()).isAfter(adesso));
    }

    /**
     * @brief Verifica se esistono prenotazioni future assegnate al docente specificato (requisito FI2.4, UC2.3).
     * @param[in] emailDocente Indirizzo e-mail istituzionale del docente da controllare (case-insensitive).
     * @param[in] adesso Istante temporale di riferimento rispetto al quale valutare le prenotazioni future.
     * @pre `emailDocente != null && adesso != null`
     * @return `true` se esiste almeno una prenotazione per il docente con inizio successivo ad `adesso`, `false` altrimenti.
     */
    public boolean haPrenotazioniFuturePerDocente(String emailDocente, LocalDateTime adesso) {
        final String email = emailDocente.trim();
        return prenotazioni.stream()
                .anyMatch(p -> p.getEmailDocente().equalsIgnoreCase(email)
                        && LocalDateTime.of(p.getData(), p.getOraInizio()).isAfter(adesso));
    }
}
