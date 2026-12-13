/**
 * @file DocenteService.java
 * @brief Servizio di business logic per la gestione dell'anagrafica dei docenti (requisiti BF02, FI2.1–FI2.7, UC2).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.service;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.DuplicatoException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.PersistenzaException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.ValidazioneException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Docente;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.persistence.Repository;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Prenotazione;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.TipologiaAttivita;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.util.CostantiUniBook;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.util.ValidatoriInput;
import java.time.Duration;
import java.time.LocalDate;
import java.time.MonthDay;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @brief Gestisce le operazioni CRUD, la ricerca e la persistenza dell'anagrafica dei docenti.
 * @invariant `repository != null && docenti != null`
 * @author Domenico Roseti
 */
public class DocenteService {

    private final Repository<Docente> repository;
    private final List<Docente> docenti;

    /**
     * @brief Costruisce il servizio di gestione docenti collegandolo al relativo repository.
     * @param[in] repository Repository utilizzato per caricare e salvare l'anagrafica dei docenti.
     * @pre `repository != null`
     * @post L'istanza è inizializzata con una lista in memoria vuota e pronta al caricamento.
     */
    public DocenteService(Repository<Docente> repository) {
        if (repository == null) {
            throw new IllegalArgumentException("Il repository dei docenti non può essere nullo.");
        }
        this.repository = repository;
        this.docenti = new ArrayList<>();
    }

    /**
     * @brief Carica in memoria tutti i docenti dall'archivio persistente (requisito FI5.2).
     * @post La collezione in memoria riflette il contenuto dell'archivio persistente.
     * @throws PersistenzaException Se si verifica un errore di lettura o parsing dal file CSV.
     */
    public void carica() throws PersistenzaException {
        List<Docente> caricati = repository.caricaTutti();
        docenti.clear();
        docenti.addAll(caricati);
    }

    /**
     * @brief Salva sull'archivio persistente l'intera anagrafica dei docenti in memoria (requisito FI5.1).
     * @post Tutti i docenti in memoria risultano salvati in modo persistente.
     * @throws PersistenzaException Se si verifica un errore di scrittura su file CSV.
     */
    public void salva() throws PersistenzaException {
        repository.salvaTutti(docenti);
    }

    /**
     * @brief Restituisce l'elenco completo dei docenti registrati (requisito FI2.5).
     * @return Lista dei docenti presenti in anagrafica.
     * @post Il valore restituito non è mai `null`.
     */
    public List<Docente> getTutti() {
        return new ArrayList<>(docenti);
    }

    /**
     * @brief Ricerca un docente tramite il suo indirizzo e-mail istituzionale univoco (case-insensitive) (requisito FI2.7).
     * @param[in] email Indirizzo e-mail istituzionale del docente da cercare.
     * @return `Optional` contenente il docente trovato, oppure `Optional.empty()` se assente o e-mail non valida.
     */
    public Optional<Docente> cercaPerEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return Optional.empty();
        }
        String emailCercata = email.trim();
        return docenti.stream()
                .filter(d -> d.getEmail().trim().equalsIgnoreCase(emailCercata))
                .findFirst();
    }

    /**
     * @brief Registra un nuovo docente in anagrafica verificando validità sintattica e univocità dell'e-mail (requisiti FI2.1, FI2.2).
     * @param[in] docente Nuova istanza di `Docente` da registrare.
     * @pre `docente != null`
     * @post Il docente è aggiunto all'elenco in memoria e l'archivio è aggiornato su file.
     * @throws ValidazioneException Se i campi sono vuoti, contengono `;` o l'e-mail non rispetta il formato istituzionale.
     * @throws DuplicatoException Se esiste già un docente registrato con lo stesso indirizzo e-mail (case-insensitive).
     * @throws PersistenzaException Se fallisce il salvataggio automatico su file CSV.
     */
    public void aggiungi(Docente docente) throws ValidazioneException, DuplicatoException, PersistenzaException {
        if (docente == null) {
            throw new ValidazioneException("I dati del docente non possono essere nulli.");
        }

        ValidatoriInput.validaEmail(docente.getEmail());
        ValidatoriInput.validaAssenzaDelimitatoreCsv(docente.getEmail(), "e-mail");
        ValidatoriInput.validaStringaNonVuota(docente.getNome(), "nome");
        ValidatoriInput.validaAssenzaDelimitatoreCsv(docente.getNome(), "nome");
        ValidatoriInput.validaStringaNonVuota(docente.getCognome(), "cognome");
        ValidatoriInput.validaAssenzaDelimitatoreCsv(docente.getCognome(), "cognome");

        if (cercaPerEmail(docente.getEmail()).isPresent()) {
            throw new DuplicatoException("Esiste già un docente con e-mail '" + docente.getEmail().trim() + "'.");
        }

        docenti.add(docente);
        salva();
    }

    /**
     * @brief Aggiorna nome e/o cognome di un docente esistente mantenendone invariata l'e-mail istituzionale (requisito FI2.3).
     * @param[in] docenteModificato Istanza di `Docente` contenente l'e-mail esistente e i dati anagrafici aggiornati.
     * @pre `docenteModificato != null`
     * @post I dati del docente corrispondente sono aggiornati in memoria e salvati su file.
     * @throws ValidazioneException Se il docente non esiste in anagrafica oppure nome/cognome violano i vincoli di dominio.
     * @throws PersistenzaException Se fallisce il salvataggio automatico su file CSV.
     */
    public void modifica(Docente docenteModificato) throws ValidazioneException, PersistenzaException {
        if (docenteModificato == null) {
            throw new ValidazioneException("I dati del docente non possono essere nulli.");
        }

        ValidatoriInput.validaStringaNonVuota(docenteModificato.getNome(), "nome");
        ValidatoriInput.validaAssenzaDelimitatoreCsv(docenteModificato.getNome(), "nome");
        ValidatoriInput.validaStringaNonVuota(docenteModificato.getCognome(), "cognome");
        ValidatoriInput.validaAssenzaDelimitatoreCsv(docenteModificato.getCognome(), "cognome");

        Optional<Docente> esistente = cercaPerEmail(docenteModificato.getEmail());
        if (!esistente.isPresent()) {
            throw new ValidazioneException("Non esiste alcun docente con e-mail '" + docenteModificato.getEmail() + "'.");
        }

        // Si aggiorna l'istanza già presente in anagrafica, così i riferimenti delle prenotazioni restano validi.
        Docente docente = esistente.get();
        docente.setNome(docenteModificato.getNome());
        docente.setCognome(docenteModificato.getCognome());
        salva();
    }

    /**
     * @brief Elimina un docente dall'anagrafica solo se non risultano prenotazioni future a suo carico (requisito FI2.4).
     * @param[in] email Indirizzo e-mail istituzionale del docente da rimuovere.
     * @param[in] haPrenotazioniFuture `true` se esistono prenotazioni future associate al docente, `false` altrimenti.
     * @pre `email != null && !email.trim().isEmpty()`
     * @post Il docente è rimosso dall'anagrafica in memoria e su file, preservando eventuali prenotazioni passate storiche.
     * @throws ValidazioneException Se l'e-mail è invalida, il docente non esiste oppure `haPrenotazioniFuture` è `true`.
     * @throws PersistenzaException Se fallisce il salvataggio automatico su file CSV.
     */
    public void elimina(String email, boolean haPrenotazioniFuture) throws ValidazioneException, PersistenzaException {
        ValidatoriInput.validaStringaNonVuota(email, "e-mail");

        Optional<Docente> esistente = cercaPerEmail(email);
        if (!esistente.isPresent()) {
            throw new ValidazioneException("Non esiste alcun docente con e-mail '" + email.trim() + "'.");
        }
        if (haPrenotazioniFuture) {
            throw new ValidazioneException("Il docente '" + email.trim() + "' non può essere eliminato perché ha prenotazioni future.");
        }

        docenti.remove(esistente.get());
        salva();
    }

    /**
     * @brief Filtra i docenti in anagrafica per cognome o indirizzo e-mail istituzionale (requisito FI2.7, UC2.5).
     * @param[in] queryCognomeOEmail Testo da ricercare nel cognome o nell'e-mail (case-insensitive; se `null` o vuoto restituisce tutti i docenti).
     * @return Lista dei docenti che soddisfano il criterio di ricerca.
     * @post Il valore restituito non è mai `null`.
     */
    public List<Docente> cerca(String queryCognomeOEmail) {
        if (queryCognomeOEmail == null || queryCognomeOEmail.trim().isEmpty()) {
            return new ArrayList<>(docenti);
        }

        final String testo = queryCognomeOEmail.trim().toLowerCase();
        return docenti.stream()
                .filter(d -> d.getCognome().toLowerCase().contains(testo)
                        || d.getEmail().toLowerCase().contains(testo))
                .collect(Collectors.toList());
    }

    /**
     * @brief Calcola il carico didattico semestrale (in ore) di un docente per il semestre accademico della data indicata (requisiti FI2.5, ED2, UC2.4).
     * @param[in] emailDocente Indirizzo e-mail istituzionale del docente.
     * @param[in] dataRiferimento Data di riferimento utilizzata per determinare il semestre accademico corrente (I Semestre: 1 Set – 31 Gen; II Semestre: 1 Feb – 31 Lug).
     * @param[in] prenotazioni Elenco completo delle prenotazioni su cui aggregare le ore di lezione.
     * @pre `emailDocente != null && dataRiferimento != null && prenotazioni != null`
     * @return Numero totale di ore di attività di tipo `LEZIONE` assegnate al docente nel semestre di riferimento (`>= 0`).
     */
    public int calcolaCaricoDidatticoSemestrale(String emailDocente, LocalDate dataRiferimento, List<Prenotazione> prenotazioni) {
        MonthDay giornoRiferimento = MonthDay.from(dataRiferimento);
        int anno = dataRiferimento.getYear();
        LocalDate inizioSemestre;
        LocalDate fineSemestre;

        if (!giornoRiferimento.isBefore(CostantiUniBook.INIZIO_PRIMO_SEMESTRE)) {
            // Da settembre a dicembre: il I semestre termina a gennaio dell'anno successivo.
            inizioSemestre = CostantiUniBook.INIZIO_PRIMO_SEMESTRE.atYear(anno);
            fineSemestre = CostantiUniBook.FINE_PRIMO_SEMESTRE.atYear(anno + 1);
        } else if (!giornoRiferimento.isAfter(CostantiUniBook.FINE_PRIMO_SEMESTRE)) {
            // A gennaio: il I semestre è iniziato a settembre dell'anno precedente.
            inizioSemestre = CostantiUniBook.INIZIO_PRIMO_SEMESTRE.atYear(anno - 1);
            fineSemestre = CostantiUniBook.FINE_PRIMO_SEMESTRE.atYear(anno);
        } else if (!giornoRiferimento.isBefore(CostantiUniBook.INIZIO_SECONDO_SEMESTRE)
                && !giornoRiferimento.isAfter(CostantiUniBook.FINE_SECONDO_SEMESTRE)) {
            inizioSemestre = CostantiUniBook.INIZIO_SECONDO_SEMESTRE.atYear(anno);
            fineSemestre = CostantiUniBook.FINE_SECONDO_SEMESTRE.atYear(anno);
        } else {
            // Agosto: nessun semestre attivo, non sono ammesse prenotazioni.
            return 0;
        }

        final String email = emailDocente.trim();
        long minutiTotali = 0;
        for (Prenotazione p : prenotazioni) {
            if (p.getTipologiaAttivita() == TipologiaAttivita.LEZIONE
                    && p.getEmailDocente().equalsIgnoreCase(email)
                    && !p.getData().isBefore(inizioSemestre)
                    && !p.getData().isAfter(fineSemestre)) {
                minutiTotali += Duration.between(p.getOraInizio(), p.getOraFine()).toMinutes();
            }
        }
        return (int) (minutiTotali / 60);
    }
}
