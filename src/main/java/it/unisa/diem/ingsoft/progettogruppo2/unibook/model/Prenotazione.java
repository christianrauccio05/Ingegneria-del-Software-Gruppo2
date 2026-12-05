/**
 * @file Prenotazione.java
 * @brief Rappresenta una prenotazione di un'aula su richiesta di un docente, inclusi i riferimenti storici (requisito ED3).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.model;

import java.time.*;

/**
 *
 * @author chris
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
     * @param id Identificativo univoco della prenotazione.
     * @param codiceAula Codice dell'aula prenotata.
     * @param emailDocente Indirizzo email istituzionale del docente che ha richiesto la prenotazione.
     * @param aula Riferimento all'aula prenotata.
     * @param docente Riferimento al docente che ha richiesto la prenotazione.
     * @param tipologiaAttivita Tipologia dell'attività da svolgere.
     * @param nomeAttivita Nome dell'attività da svolgere.
     * @param data Giorno della prenotazione.
     * @param oraInizio Orario di inizio dell'attività.
     * @param oraFine Orario di fine dell'attività.
     * @param idSerieRicorrente Identificativo univoco della prenotazione ricorrente (null se si tratta di una prenotazione singola).
     */
    public Prenotazione(String id, String codiceAula, String emailDocente, String nominativoDocenteStorico, Aula aula, Docente docente, TipologiaAttivita tipologiaAttivita, String nomeAttivita, LocalDate data, LocalTime oraInizio, LocalTime oraFine, String idSerieRicorrente) {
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
     * @return Indirizzo email istituzionale univoco del docente che ha richiesto la prenotazione.
     */
    public String getEmailDocente() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    /**
     * @brief Restituisce il riferimento all'aula prenotata.
     * @return Riferimento all'aula prenotata.
     */
    public Aula getAula() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    /**
     * @brief Imposta il riferimento all'aula prenotata.
     * @param aula Nuova aula prenotata.
     */
    public void setAula(Aula aula) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce il riferimento al docente che ha richiesto la prenotazione.
     * @return Riferimento al docente che ha richiesto la prenotazione.
     */
    public Docente getDocente() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    /**
     * @brief Imposta il docente che ha richiesto la prenotazione.
     * @param docente Nuovo docente che ha richiesto la prenotazione.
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
     * @param tipologiaAttivita Nuova tipologia di attività da svolgere.
     */
    public void setTipologiaAttivita(TipologiaAttivita tipologiaAttivita) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce il nome dell'attività per cui è stata prenotata l'aula.
     * @return Nome dell'attività per cui è stata prenotata l'aula.
     */
    public String getNomeAttivita() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    /**
     * @brief Imposta il nome dell'attività per cui è stata prenotata l'aula.
     * @param nomeAttivita Nuovo nome dell'attività per cui è stata prenotata l'aula.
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
     * @param data Nuova data della prenotazione.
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
     * @param oraInizio Nuovo orario di inizio della prenotazione.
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
     * @param oraFine Nuovo orario di fine della prenotazione.
     */
    public void setOraFine(LocalTime oraFine) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce l'identificativo univoco della prenotazione ricorrente.
     * @return Identificativo univoco della prenotazione ricorrente (null se si tratta di una prenotazione singola).
     */
    public String getIdSerieRicorrente() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    /**
     * @brief Imposta l'identificativo della prenotazione ricorrente.
     * @param idSerieRicorrente Nuovo identificativo univoco della prenotazione ricorrente.
     */
    public void setIdSerieRicorrente(String idSerieRicorrente) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Verifica se la prenotazione effettuata è ricorrente o meno.
     * @return true se la prenotazione è ricorrente, false altrimenti.
     */
    public boolean isRicorrente() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    /**
     * 
     * @return 
     */
    public LocalTime getOraFineEffettiva() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Confronta due prenotazioni sulla base del codice identificativo (case-insensitive).
     * @param o Oggetto da confrontare con l'aula corrente.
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
     * @return Stringa descrittiva della prenotazione (id, aula, docente, tipologiaAttivita, nomeAttivita, data, oraInizio, oraFine, idSerieRicorrente).
     */
    @Override
    public String toString() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
