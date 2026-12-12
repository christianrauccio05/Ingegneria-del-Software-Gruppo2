/**
 * @file ValidatoriInput.java
 * @brief Metodi statici di supporto per la validazione sintattica e semantica dei dati in ingresso (requisiti ED1-ED3, FI1.1, FI2.1, FI5.1).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.util;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.ValidazioneException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.regex.Pattern;

/**
 * @brief Classe di utilità non istanziabile per la verifica dei vincoli di dominio sugli input.
 * @author Christian Rauccio
 */
public final class ValidatoriInput {

    /** @brief Espressione regolare precompilata per la verifica sintattica degli indirizzi e-mail istituzionali. */
    private static final Pattern PATTERN_EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    /**
     * @brief Costruttore privato per impedire l'istanziazione della classe di utilità.
     */
    private ValidatoriInput() {
    }

    /**
     * @brief Verifica che una stringa non sia nulla né composta esclusivamente da spazi bianchi.
     * @param[in] valore Stringa da controllare.
     * @param[in] nomeCampo Nome descrittivo del campo da includere nell'eventuale messaggio di errore.
     * @pre `nomeCampo != null && !nomeCampo.trim().isEmpty()`
     * @post Nessuna eccezione sollevata se e solo se `valore != null && !valore.trim().isEmpty()`.
     * @throws ValidazioneException Se `valore` è null o vuoto dopo `trim()`.
     */
    public static void validaStringaNonVuota(String valore, String nomeCampo) throws ValidazioneException {
        if (valore == null || valore.trim().isEmpty()) {
            throw new ValidazioneException("Il campo '" + nomeCampo + "' non può essere vuoto.");
        }
    }

    /**
     * @brief Verifica che una stringa non contenga il carattere delimitatore CSV (`;`).
     * @param[in] valore Stringa da controllare.
     * @param[in] nomeCampo Nome descrittivo del campo da includere nell'eventuale messaggio di errore.
     * @pre `nomeCampo != null && !nomeCampo.trim().isEmpty()`
     * @post Nessuna eccezione sollevata se e solo se `valore == null || !valore.contains(CostantiUniBook.DELIMITATORE_CSV)`.
     * @throws ValidazioneException Se `valore` contiene il carattere `;`.
     */
    public static void validaAssenzaDelimitatoreCsv(String valore, String nomeCampo) throws ValidazioneException {
        if (valore != null && valore.contains(CostantiUniBook.DELIMITATORE_CSV)) {
            throw new ValidazioneException("Il campo '" + nomeCampo + "' non può contenere il carattere '" + CostantiUniBook.DELIMITATORE_CSV + "'.");
        }
    }

    /**
     * @brief Verifica la validità sintattica di un indirizzo e-mail istituzionale.
     * @param[in] email Indirizzo e-mail da validare.
     * @post Nessuna eccezione sollevata se e solo se `email` non è vuota e rispetta il formato e-mail istituzionale atteso.
     * @throws ValidazioneException Se `email` è nulla, vuota o sintatticamente non valida.
     */
    public static void validaEmail(String email) throws ValidazioneException {
        if (email == null || email.trim().isEmpty()) {
            throw new ValidazioneException("L'indirizzo e-mail istituzionale non può essere vuoto.");
        }
        if (!PATTERN_EMAIL.matcher(email.trim()).matches()) {
            throw new ValidazioneException("Il formato dell'indirizzo e-mail istituzionale non è valido.");
        }
    }

    /**
     * @brief Verifica che un valore intero sia strettamente positivo.
     * @param[in] valore Numero intero da controllare.
     * @param[in] nomeCampo Nome descrittivo del campo da includere nell'eventuale messaggio di errore.
     * @pre `nomeCampo != null && !nomeCampo.trim().isEmpty()`
     * @post Nessuna eccezione sollevata se e solo se `valore > 0`.
     * @throws ValidazioneException Se `valore <= 0`.
     */
    public static void validaInteroPositivo(int valore, String nomeCampo) throws ValidazioneException {
        if (valore <= 0) {
            throw new ValidazioneException("Il campo '" + nomeCampo + "' deve essere un numero intero positivo.");
        }
    }

    /**
     * @brief Verifica che la data ricada in un giorno lavorativo (dal lunedì al venerdì).
     * @param[in] data Data da controllare.
     * @post Nessuna eccezione sollevata se e solo se `data != null` e il giorno della settimana è compreso tra lunedì e venerdì.
     * @throws ValidazioneException Se `data` è nulla oppure corrisponde a sabato o domenica.
     */
    public static void validaGiornoLavorativo(LocalDate data) throws ValidazioneException {
        if (data == null) {
            throw new ValidazioneException("La data non può essere nulla.");
        }
        DayOfWeek giorno = data.getDayOfWeek();
        if (giorno == DayOfWeek.SATURDAY || giorno == DayOfWeek.SUNDAY) {
            throw new ValidazioneException("Le prenotazioni sono consentite esclusivamente nei giorni lavorativi (dal lunedì al venerdì).");
        }
    }

    /**
     * @brief Verifica che l'intervallo orario sia valido, allineato allo scoccare del 30° minuto e compreso nella fascia di apertura.
     * @param[in] oraInizio Orario di inizio della prenotazione.
     * @param[in] oraFine Orario di fine della prenotazione.
     * @post Nessuna eccezione sollevata se e solo se `oraInizio != null`, `oraFine != null`, `oraInizio.isBefore(oraFine)`, entrambi gli orari hanno minuto pari a `30`, `oraInizio >= CostantiUniBook.ORA_APERTURA` e `oraFine <= CostantiUniBook.ORA_CHIUSURA`.
     * @throws ValidazioneException Se gli orari sono nulli, invertiti, fuori fascia `08:30–18:30` o non allineati al 30° minuto.
     */
    public static void validaSlotOrario(LocalTime oraInizio, LocalTime oraFine) throws ValidazioneException {
        if (oraInizio == null || oraFine == null) {
            throw new ValidazioneException("L'orario di inizio e l'orario di fine non possono essere nulli.");
        }
        if (!oraInizio.isBefore(oraFine)) {
            throw new ValidazioneException("L'orario di inizio deve essere precedente all'orario di fine.");
        }
        if (oraInizio.getMinute() != 30 || oraInizio.getSecond() != 0 || oraInizio.getNano() != 0 || oraFine.getMinute() != 30 || oraFine.getSecond() != 0 || oraFine.getNano() != 0) {
            throw new ValidazioneException("Gli orari di inizio e fine devono essere allineati al 30° minuto di ogni ora (es. 08:30, 09:30).");
        }
        if (oraInizio.isBefore(CostantiUniBook.ORA_APERTURA) || oraFine.isAfter(CostantiUniBook.ORA_CHIUSURA)) {
            throw new ValidazioneException("Gli orari devono rientrare nella fascia di apertura del dipartimento (" + CostantiUniBook.ORA_APERTURA + " - " + CostantiUniBook.ORA_CHIUSURA + ").");
        }
    }

    /**
     * @brief Verifica che l'intervallo di date di una prenotazione ricorrente sia coerente.
     * @param[in] dataInizio Data di inizio della ricorrenza.
     * @param[in] dataFine Data di termine della ricorrenza.
     * @post Nessuna eccezione sollevata se e solo se `dataInizio != null`, `dataFine != null` e `!dataInizio.isAfter(dataFine)`.
     * @throws ValidazioneException Se una delle date è nulla oppure `dataInizio` è successiva a `dataFine`.
     */
    public static void validaIntervalloDate(LocalDate dataInizio, LocalDate dataFine) throws ValidazioneException {
        if (dataInizio == null || dataFine == null) {
            throw new ValidazioneException("La data di inizio e la data di fine ricorrenza non possono essere nulle.");
        }
        if (dataInizio.isAfter(dataFine)) {
            throw new ValidazioneException("La data di inizio ricorrenza non può essere successiva alla data di fine.");
        }
    }
}