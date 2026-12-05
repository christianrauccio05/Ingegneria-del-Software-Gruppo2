/**
 * @file Aula.java
 * @brief Rappresenta un'aula o un laboratorio universitario (requisito ED1).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.model;

/**
 * @brief Aula o Laboratorio universitario che può essere prenotato.
 * @author Christian Rauccio
 * @invariant
 * Il campo relativo al codice identificativo dell'aula non può essere vuoto.
 * @invariant
 * Il campo relativo al nome dell'aula non può essere vuoto.
 * @invariant
 * Il campo relativo all'edificio dell'aula non può essere vuoto.
 * @invariant
 * La capienza dell'aula deve essere un numero positivo.
 * @invariant
 * Il campo relativo alla tipologia dell'aula non può essere vuoto.
 */
public class Aula {
    private final String codice;
    private String nome;
    private String edificio;
    private int piano;
    private int capienza;
    private TipologiaAula tipologia;
    private boolean elettrificata;

    /**
     * @brief Costruisce una nuova istanza di Aula.
     * @param[in] codice Codice identificativo univoco dell'aula.
     * @param[in] nome Nome descrittivo dell'aula.
     * @param[in] edificio Edificio in cui è situata l'aula.
     * @param[in] piano Piano dell'edificio in cui è situata l'aula.
     * @param[in] capienza Numero massimo di posti disponibili.
     * @param[in] tipologia Tipologia dello spazio didattico (AULA o LABORATORIO).
     * @param[in] elettrificata Indica se l'aula è dotata di postazioni elettrificate.
     * @pre `codice != null && !codice.trim().isEmpty()`
     * @pre `nome != null && !nome.trim().isEmpty()`
     * @pre `edificio != null && !edificio.trim().isEmpty()`
     * @pre `capienza > 0`
     * @pre `tipologia != null`
     * @post L'istanza è inizializzata con i valori forniti e rispetta tutte le invarianti di classe.
     * @throws IllegalArgumentException
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza, TipologiaAula tipologia, boolean elettrificata) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce il codice identificativo dell'aula.
     * @return Codice univoco dell'aula.
     */
    public String getCodice() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce il nome descrittivo dell'aula.
     * @return Nome dell'aula.
     */
    public String getNome() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Imposta il nome descrittivo dell'aula.
     * @param[in] nome Nuovo nome dell'aula.
     * @pre `nome != null && !nome.isBlank()`
     * @post `getNome().equals(nome)`
     */
    public void setNome(String nome) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula.
     * @return Nome o sigla dell'edificio.
     */
    public String getEdificio() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Imposta l'edificio in cui si trova l'aula.
     * @param[in] edificio Nuovo edificio dell'aula.
     * @pre `edificio != null && !edificio.isBlank()`
     * @post `getEdificio().equals(edificio)`
     */
    public void setEdificio(String edificio) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce il piano in cui è ubicata l'aula.
     * @return Numero del piano.
     */
    public int getPiano() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Imposta il piano in cui è ubicata l'aula.
     * @param[in] piano Nuovo numero di piano.
     * @post `getPiano() == piano`
     */
    public void setPiano(int piano) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce la capienza massima dell'aula.
     * @return Numero massimo di posti.
     */
    public int getCapienza() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Imposta la capienza massima dell'aula.
     * @param[in] capienza Nuovo numero massimo di posti.
     * @pre `capienza > 0`
     * @post `getCapienza() == capienza`
     */
    public void setCapienza(int capienza) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce la tipologia dell'aula.
     * @return Tipologia dell'aula (AULA o LABORATORIO).
     */
    public TipologiaAula getTipologia() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Imposta la tipologia dell'aula.
     * @param[in] tipologia Nuova tipologia dell'aula.
     * @pre `tipologia != null`
     * @post `getTipologia() == tipologia`
     */
    public void setTipologia(TipologiaAula tipologia) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Verifica se l'aula dispone di prese elettriche ai banchi.
     * @return true se l'aula è elettrificata, false altrimenti.
     */
    public boolean isElettrificata() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Imposta la presenza di elettrificazione nell'aula.
     * @param[in] elettrificata true se l'aula è elettrificata, false altrimenti.
     * @post `isElettrificata() == elettrificata`
     */
    public void setElettrificata(boolean elettrificata) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Confronta due aule sulla base del codice identificativo (case-insensitive).
     * @param[in] o Oggetto da confrontare con l'aula corrente.
     * @return true se gli oggetti rappresentano la stessa aula, false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Calcola il codice hash dell'aula coerentemente con il codice identificativo.
     * @return Valore hash dell'istanza.
     */
    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce una rappresentazione testuale sintetica dell'aula.
     * @return Stringa descrittiva dell'aula (codice, nome ed edificio).
     */
    @Override
    public String toString() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}