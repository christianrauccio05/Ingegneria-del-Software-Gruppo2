/**
 * @file Prenotazione.java
 * @brief Rappresenta una prenotazione di un'aula su richiesta di un docente, inclusi i riferimenti storici (requisito ED3).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.model;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.util.CostantiUniBook;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * @brief Prenotazione singola o ricorrente di un'aula o laboratorio universitario.
 * @author Christian Rauccio
 * @invariant
 * Il campo relativo all'identificativo della prenotazione non può essere vuoto.
 * @invariant
 * Il campo relativo al codice dell'aula prenotata non può essere vuoto.
 * @invariant
 * Il campo relativo all'indirizzo email istituzionale del docente non può essere vuoto.
 * @invariant
 * Il campo relativo alla tipologia di attività non può essere vuoto.
 * @invariant
 * Il campo relativo al nome dell'attività non può essere vuoto.
 * @invariant
 * La data, l'ora di inizio e l'ora di fine non possono essere nulle, e l'ora di fine deve essere successiva all'ora di inizio.
 */
public class Prenotazione {

    private final String id;
    private String codiceAula;
    private String emailDocente;
    private Aula aula;
    private Docente docente;
    private TipologiaAttivita tipologiaAttivita;
    private String nomeAttivita;
    private LocalDate data;
    private LocalTime oraInizio;
    private LocalTime oraFine;
    private final String idSerieRicorrente;

    /**
     * @brief Costruisce una nuova istanza di Prenotazione.
     * @param[in] id Identificativo univoco della prenotazione.
     * @param[in] codiceAula Codice dell'aula prenotata (preservato anche in caso di successiva rimozione dall'anagrafica).
     * @param[in] emailDocente Indirizzo e-mail istituzionale del docente (preservato anche in caso di successiva rimozione dall'anagrafica).
     * @param[in] aula Riferimento all'aula prenotata (`null` se record storico di aula rimossa).
     * @param[in] docente Riferimento al docente richiedente (`null` se record storico di docente rimosso).
     * @param[in] tipologiaAttivita Tipologia dell'attività da svolgere.
     * @param[in] nomeAttivita Nome dell'attività da svolgere.
     * @param[in] data Giorno della prenotazione.
     * @param[in] oraInizio Orario di inizio dell'attività.
     * @param[in] oraFine Orario di fine dell'attività.
     * @param[in] idSerieRicorrente Identificativo univoco della serie ricorrente (`null` se prenotazione singola).
     * @pre `id != null && !id.trim().isEmpty()`
     * @pre `codiceAula != null && !codiceAula.trim().isEmpty()`
     * @pre `emailDocente != null && !emailDocente.trim().isEmpty()`
     * @pre `tipologiaAttivita != null`
     * @pre `nomeAttivita != null && !nomeAttivita.trim().isEmpty()`
     * @pre `data != null && oraInizio != null && oraFine != null && oraInizio.isBefore(oraFine)`
     * @post L'istanza è inizializzata con i valori forniti e rispetta tutte le invarianti di classe.
     */
    public Prenotazione(String id, String codiceAula, String emailDocente, Aula aula, Docente docente, TipologiaAttivita tipologiaAttivita, String nomeAttivita, LocalDate data, LocalTime oraInizio, LocalTime oraFine, String idSerieRicorrente) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("L'identificativo della prenotazione non può essere nullo o vuoto.");
        }

        if (codiceAula == null || codiceAula.trim().isEmpty()) {
            throw new IllegalArgumentException("Il codice dell'aula prenotata non può essere nullo o vuoto.");
        }

        if (emailDocente == null || emailDocente.trim().isEmpty()) {
            throw new IllegalArgumentException("L'indirizzo e-mail istituzionale del docente non può essere nullo o vuoto.");
        }

        if (tipologiaAttivita == null) {
            throw new IllegalArgumentException("La tipologia di attività non può essere nulla.");
        }

        if (nomeAttivita == null || nomeAttivita.trim().isEmpty()) {
            throw new IllegalArgumentException("Il nome dell'attività non può essere nullo o vuoto.");
        }

        if (data == null) {
            throw new IllegalArgumentException("La data della prenotazione non può essere nulla.");
        }

        if (oraInizio == null || oraFine == null) {
            throw new IllegalArgumentException("L'orario di inizio e l'orario di fine non possono essere nulli.");
        }

        if (!oraInizio.isBefore(oraFine)) {
            throw new IllegalArgumentException("L'orario di inizio deve essere precedente all'orario di fine.");
        }

        this.id = id.trim();
        this.codiceAula = codiceAula.trim();
        this.emailDocente = emailDocente.trim();
        this.aula = aula;
        this.docente = docente;
        this.tipologiaAttivita = tipologiaAttivita;
        this.nomeAttivita = nomeAttivita.trim();
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.idSerieRicorrente = (idSerieRicorrente == null || idSerieRicorrente.trim().isEmpty()) ? null : idSerieRicorrente.trim();
    }

    /**
     * @brief Restituisce il codice identificativo della prenotazione.
     * @return Identificativo univoco della prenotazione.
     */
    public String getId() {
        return id;
    }

    /**
     * @brief Restituisce il codice dell'aula prenotata.
     * @return Codice univoco dell'aula prenotata.
     */
    public String getCodiceAula() {
        return codiceAula;
    }

    /**
     * @brief Restituisce l'indirizzo e-mail istituzionale del docente che ha richiesto la prenotazione.
     * @return Indirizzo e-mail istituzionale univoco del docente.
     */
    public String getEmailDocente() {
        return emailDocente;
    }

    /**
     * @brief Restituisce il riferimento all'aula prenotata.
     * @return Riferimento all'aula prenotata (`null` se rimossa dall'anagrafica).
     */
    public Aula getAula() {
        return aula;
    }

    /**
     * @brief Imposta il riferimento all'aula prenotata, aggiornando il codice aula se non nullo.
     * @param[in] aula Nuova aula prenotata.
     */
    public void setAula(Aula aula) {
        this.aula = aula;
        if (aula != null) {
            this.codiceAula = aula.getCodice();
        }
    }

    /**
     * @brief Restituisce il riferimento al docente che ha richiesto la prenotazione.
     * @return Riferimento al docente (`null` se rimosso dall'anagrafica).
     */
    public Docente getDocente() {
        return docente;
    }

    /**
     * @brief Imposta il docente che ha richiesto la prenotazione, aggiornando l'e-mail docente se non nulla.
     * @param[in] docente Nuovo docente che ha richiesto la prenotazione.
     */
    public void setDocente(Docente docente) {
        this.docente = docente;
        if (docente != null) {
            this.emailDocente = docente.getEmail();
        }
    }

    /**
     * @brief Restituisce la tipologia di attività per cui è stata effettuata la prenotazione.
     * @return Tipologia di attività da svolgere.
     */
    public TipologiaAttivita getTipologiaAttivita() {
        return tipologiaAttivita;
    }

    /**
     * @brief Imposta il tipo di attività da svolgere per cui è stata effettuata la prenotazione.
     * @param[in] tipologiaAttivita Nuova tipologia di attività da svolgere.
     * @pre `tipologiaAttivita != null`
     * @post `getTipologiaAttivita() == tipologiaAttivita`
     */
    public void setTipologiaAttivita(TipologiaAttivita tipologiaAttivita) {
        if (tipologiaAttivita == null) {
            throw new IllegalArgumentException("La tipologia di attività non può essere nulla.");
        }

        this.tipologiaAttivita = tipologiaAttivita;
    }

    /**
     * @brief Restituisce il nome dell'attività per cui è stata prenotata l'aula.
     * @return Denominazione dell'attività.
     */
    public String getNomeAttivita() {
        return nomeAttivita;
    }

    /**
     * @brief Imposta il nome dell'attività da svolgere.
     * @param[in] nomeAttivita Nuova denominazione dell'attività.
     * @pre `nomeAttivita != null && !nomeAttivita.trim().isEmpty()`
     * @post `getNomeAttivita().equals(nomeAttivita.trim())`
     */
    public void setNomeAttivita(String nomeAttivita) {
        if (nomeAttivita == null || nomeAttivita.trim().isEmpty()) {
            throw new IllegalArgumentException("Il nome dell'attività non può essere nullo o vuoto.");
        }

        this.nomeAttivita = nomeAttivita.trim();
    }

    /**
     * @brief Restituisce la data della prenotazione.
     * @return Giorno della prenotazione.
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * @brief Imposta la data della prenotazione.
     * @param[in] data Nuova data della prenotazione.
     * @pre `data != null`
     * @post `getData().equals(data)`
     */
    public void setData(LocalDate data) {
        if (data == null) {
            throw new IllegalArgumentException("La data della prenotazione non può essere nulla.");
        }

        this.data = data;
    }

    /**
     * @brief Restituisce l'orario di inizio dell'attività.
     * @return Orario di inizio.
     */
    public LocalTime getOraInizio() {
        return oraInizio;
    }

    /**
     * @brief Imposta l'orario di inizio dell'attività.
     * @param[in] oraInizio Nuovo orario di inizio.
     * @pre `oraInizio != null`
     * @post `getOraInizio().equals(oraInizio)`
     */
    public void setOraInizio(LocalTime oraInizio) {
        if (oraInizio == null) {
            throw new IllegalArgumentException("L'orario di inizio della prenotazione non può essere nullo.");
        }

        this.oraInizio = oraInizio;
    }

    /**
     * @brief Restituisce l'orario di fine dell'attività.
     * @return Orario di fine.
     */
    public LocalTime getOraFine() {
        return oraFine;
    }

    /**
     * @brief Imposta l'orario di fine dell'attività.
     * @param[in] oraFine Nuovo orario di fine.
     * @pre `oraFine != null`
     * @post `getOraFine().equals(oraFine)`
     */
    public void setOraFine(LocalTime oraFine) {
        if (oraFine == null) {
            throw new IllegalArgumentException("L'orario di fine della prenotazione non può essere nullo.");
        }

        this.oraFine = oraFine;
    }

    /**
     * @brief Restituisce l'identificativo della serie ricorrente a cui appartiene la prenotazione.
     * @return Identificativo della serie ricorrente, oppure `null` se prenotazione singola.
     */
    public String getIdSerieRicorrente() {
        return idSerieRicorrente;
    }

    /**
     * @brief Indica se la prenotazione fa parte di una serie ricorrente.
     * @return `true` se `idSerieRicorrente != null`, `false` altrimenti.
     */
    public boolean isRicorrente() {
        return idSerieRicorrente != null && !idSerieRicorrente.trim().isEmpty();
    }

    /**
     * @brief Calcola e restituisce l'orario di fine effettivo dell'occupazione dell'aula, includendo l'eventuale margine di blocco post-esame (requisito FI4.7).
     * @return Orario di fine effettivo dell'occupazione dell'aula.
     * @post Se `tipologiaAttivita == TipologiaAttivita.ESAME`, restituisce `oraFine.plusMinutes(CostantiUniBook.MINUTI_BLOCCO_POST_ESAME)` (60 minuti aggiuntivi); altrimenti restituisce `oraFine`.
     */
    public LocalTime getOraFineEffettiva() {
        if (tipologiaAttivita == TipologiaAttivita.ESAME) {
            return oraFine.plusMinutes(CostantiUniBook.MINUTI_BLOCCO_POST_ESAME);
        }
        return oraFine;
    }

    /**
     * @brief Confronta due prenotazioni sulla base del codice identificativo (case-insensitive).
     * @param[in] o Oggetto da confrontare con la prenotazione corrente.
     * @return `true` se gli oggetti rappresentano la stessa prenotazione, `false` altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }

        Prenotazione other = (Prenotazione) o;

        return this.getId().equalsIgnoreCase(other.getId());
    }

    /**
     * @brief Calcola il codice hash della prenotazione coerentemente con il codice identificativo.
     * @return Valore hash dell'istanza.
     */
    @Override
    public int hashCode() {
        return this.getId().toLowerCase().hashCode();
    }

    /**
     * @brief Restituisce una rappresentazione testuale sintetica della prenotazione.
     * @return Stringa descrittiva della prenotazione (tipologia, denominazione, data, fascia oraria e aula).
     */
    @Override
    public String toString() {
        return "[" + tipologiaAttivita + "] " + nomeAttivita + " - " + data + " (" + oraInizio + "-" + oraFine + ") - Aula " + codiceAula;
    }
}