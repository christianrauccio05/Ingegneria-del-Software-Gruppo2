/**
 * @file Prenotazione.java
 * @brief Rappresenta una prenotazione di un'aula su richiesta di un docente, inclusi i riferimenti storici (requisito ED3).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.model;

import java.time.LocalDate;
import java.time.LocalTime;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.util.CostantiUniBook;

/**
 * @brief Prenotazione singola o ricorrente di un'aula o laboratorio universitario.
 * @author Christian Rauccio
 * @invariant Il campo relativo all'identificativo della prenotazione non può essere vuoto.
 * @invariant Il campo relativo al codice dell'aula prenotata non può essere vuoto.
 * @invariant Il campo relativo all'indirizzo email istituzionale del docente non può essere vuoto.
 * @invariant Il campo relativo alla tipologia di attività non può essere vuoto.
 * @invariant Il campo relativo al nome dell'attività non può essere vuoto.
 * @invariant La data, l'ora di inizio e l'ora di fine non possono essere nulle, e l'ora di fine deve essere successiva all'ora di inizio.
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
     * @param[in] codiceAula Codice dell'aula prenotata.
     * @param[in] emailDocente Indirizzo email istituzionale del docente che ha richiesto la prenotazione.
     * @param[in] aula Riferimento all'aula prenotata (può essere null se l'aula è stata rimossa).
     * @param[in] docente Riferimento al docente che ha richiesto la prenotazione (può essere null se il docente è stato rimosso).
     * @param[in] tipologiaAttivita Tipologia dell'attività da svolgere.
     * @param[in] nomeAttivita Nome dell'attività da svolgere.
     * @param[in] data Giorno della prenotazione.
     * @param[in] oraInizio Orario di inizio dell'attività.
     * @param[in] oraFine Orario di fine dell'attività.
     * @param[in] idSerieRicorrente Identificativo univoco della serie ricorrente (null se prenotazione singola).
     * @pre `id != null && !id.trim().isEmpty()`
     * @pre `codiceAula != null && !codiceAula.trim().isEmpty()`
     * @pre `emailDocente != null && !emailDocente.trim().isEmpty()`
     * @pre `tipologiaAttivita != null`
     * @pre `nomeAttivita != null && !nomeAttivita.trim().isEmpty()`
     * @pre `data != null && oraInizio != null && oraFine != null && oraFine.isAfter(oraInizio)`
     * @post L'istanza è inizializzata con i valori forniti e rispetta tutte le invarianti di classe.
     * @throws IllegalArgumentException
     */
    public Prenotazione(String id, String codiceAula, String emailDocente, Aula aula, Docente docente, TipologiaAttivita tipologiaAttivita, String nomeAttivita, LocalDate data, LocalTime oraInizio, LocalTime oraFine, String idSerieRicorrente) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce il codice identificativo della prenotazione.
     * @return Identificativo univoco della prenotazione.
     */
    public String getId() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce il codice dell'aula prenotata.
     * @return Codice univoco dell'aula prenotata.
     */
    public String getCodiceAula() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce l'indirizzo email istituzionale del docente che ha richiesto la prenotazione.
     * @return Indirizzo email istituzionale univoco del docente.
     */
    public String getEmailDocente() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce il riferimento all'aula prenotata.
     * @return Riferimento all'aula prenotata, oppure null se l'aula non è più in anagrafica.
     */
    public Aula getAula() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Imposta il riferimento all'aula prenotata aggiornandone il codice.
     * @param[in] aula Nuova aula prenotata.
     * @pre `aula != null`
     * @post `getAula().equals(aula) && getCodiceAula().equals(aula.getCodice())`
     */
    public void setAula(Aula aula) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce il riferimento al docente che ha richiesto la prenotazione.
     * @return Riferimento al docente, oppure null se il docente non è più in anagrafica.
     */
    public Docente getDocente() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Imposta il docente che ha richiesto la prenotazione aggiornandone email e nominativo storico.
     * @param[in] docente Nuovo docente che ha richiesto la prenotazione.
     * @pre `docente != null`
     * @post `getDocente().equals(docente) && getEmailDocente().equals(docente.getEmail())`
     */
    public void setDocente(Docente docente) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce la tipologia di attività per cui è stata effettuata la prenotazione.
     * @return Tipologia di attività da svolgere.
     */
    public TipologiaAttivita getTipologiaAttivita() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Imposta il tipo di attività da svolgere per cui è stata effettuata la prenotazione.
     * @param[in] tipologiaAttivita Nuova tipologia di attività da svolgere.
     * @pre `tipologiaAttivita != null`
     * @post `getTipologiaAttivita() == tipologiaAttivita`
     */
    public void setTipologiaAttivita(TipologiaAttivita tipologiaAttivita) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce il nome dell'attività per cui è stata prenotata l'aula.
     * @return Nome dell'attività.
     */
    public String getNomeAttivita() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Imposta il nome dell'attività per cui è stata prenotata l'aula.
     * @param[in] nomeAttivita Nuovo nome dell'attività.
     * @pre `nomeAttivita != null && !nomeAttivita.trim().isEmpty()`
     * @post `getNomeAttivita().equals(nomeAttivita.trim())`
     */
    public void setNomeAttivita(String nomeAttivita) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce la data della prenotazione.
     * @return Data della prenotazione.
     */
    public LocalDate getData() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Imposta la data della prenotazione.
     * @param[in] data Nuova data della prenotazione.
     * @pre `data != null`
     * @post `getData().equals(data)`
     */
    public void setData(LocalDate data) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce l'ora di inizio della prenotazione.
     * @return Ora di inizio della prenotazione.
     */
    public LocalTime getOraInizio() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Imposta l'ora di inizio della prenotazione.
     * @param[in] oraInizio Nuovo orario di inizio della prenotazione.
     * @pre `oraInizio != null && oraInizio.isBefore(getOraFine())`
     * @post `getOraInizio().equals(oraInizio)`
     */
    public void setOraInizio(LocalTime oraInizio) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce l'ora di fine della prenotazione.
     * @return Ora di fine della prenotazione.
     */
    public LocalTime getOraFine() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Imposta l'ora di fine della prenotazione.
     * @param[in] oraFine Nuovo orario di fine della prenotazione.
     * @pre `oraFine != null && oraFine.isAfter(getOraInizio())`
     * @post `getOraFine().equals(oraFine)`
     */
    public void setOraFine(LocalTime oraFine) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce l'identificativo univoco della serie ricorrente.
     * @return Identificativo univoco della serie ricorrente (null se prenotazione singola).
     */
    public String getIdSerieRicorrente() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Verifica se la prenotazione effettuata appartiene a una serie ricorrente.
     * @return true se la prenotazione è ricorrente, false altrimenti.
     * @post Il valore restituito corrisponde a `getIdSerieRicorrente() != null && !getIdSerieRicorrente().trim().isEmpty()`.
     */
    public boolean isRicorrente() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Calcola e restituisce l'orario di fine effettivo dell'occupazione dell'aula, includendo l'eventuale margine di blocco post-esame (requisito FI4.7).
     * @return Orario di fine effettivo dell'occupazione dell'aula.
     * @post Se `tipologiaAttivita == TipologiaAttivita.ESAME`, restituisce `oraFine.plusMinutes(CostantiUniBook.MINUTI_BLOCCO_POST_ESAME)` (60 minuti aggiuntivi); altrimenti restituisce `oraFine`.
     */
    public LocalTime getOraFineEffettiva() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Confronta due prenotazioni sulla base del codice identificativo (case-insensitive).
     * @param[in] o Oggetto da confrontare con la prenotazione corrente.
     * @return true se i due oggetti rappresentano la stessa prenotazione, false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Calcola il codice hash della prenotazione coerentemente con il codice identificativo.
     * @return Valore hash dell'istanza.
     */
    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce una rappresentazione testuale sintetica della prenotazione.
     * @return Stringa descrittiva della prenotazione.
     */
    @Override
    public String toString() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}