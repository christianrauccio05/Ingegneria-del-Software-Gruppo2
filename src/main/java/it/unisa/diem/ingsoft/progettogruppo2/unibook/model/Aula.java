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
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza, TipologiaAula tipologia, boolean elettrificata) {
        if (codice == null || codice.trim().isEmpty()) {
            throw new IllegalArgumentException("Il codice dell'aula non può essere nullo o vuoto.");
        }
        
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Il nome dell'aula non può essere nullo o vuoto.");
        }
        
        if (edificio == null || edificio.trim().isEmpty()) {
            throw new IllegalArgumentException("L'edificio dell'aula non può essere nullo o vuoto.");
        }
        
        if (capienza <= 0) {
            throw new IllegalArgumentException("La capienza dell'aula deve essere un numero positivo.");
        }
        
        if (tipologia == null) {
            throw new IllegalArgumentException("La tipologia dell'aula non può essere nulla.");
        }
        
        this.codice = codice.trim();
        this.nome = nome.trim();
        this.edificio = edificio.trim();
        this.piano = piano;
        this.capienza = capienza;
        this.tipologia = tipologia;
        this.elettrificata = elettrificata;
    }

    /**
     * @brief Restituisce il codice identificativo dell'aula.
     * @return Codice univoco dell'aula.
     */
    public String getCodice() {
        return codice;
    }

    /**
     * @brief Restituisce il nome descrittivo dell'aula.
     * @return Nome dell'aula.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Imposta il nome descrittivo dell'aula.
     * @param[in] nome Nuovo nome dell'aula.
     * @pre `nome != null && !nome.trim().isEmpty()`
     * @post `getNome().equals(nome)`
     */
    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Il nome dell'aula non può essere nullo o vuoto.");
        }
        
        this.nome = nome.trim();
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula.
     * @return Nome o sigla dell'edificio.
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Imposta l'edificio in cui si trova l'aula.
     * @param[in] edificio Nuovo edificio dell'aula.
     * @pre `edificio != null && !edificio.trim().isEmpty()`
     * @post `getEdificio().equals(edificio)`
     */
    public void setEdificio(String edificio) {
        if (edificio == null || edificio.trim().isEmpty()) {
            throw new IllegalArgumentException("L'edificio dell'aula non può essere nullo o vuoto.");
        }
        
        this.edificio = edificio.trim();
    }

    /**
     * @brief Restituisce il piano in cui è ubicata l'aula.
     * @return Numero del piano.
     */
    public int getPiano() {
        return piano;
    }

    /**
     * @brief Imposta il piano in cui è ubicata l'aula.
     * @param[in] piano Nuovo numero di piano.
     * @post `getPiano() == piano`
     */
    public void setPiano(int piano) {
        this.piano = piano;
    }

    /**
     * @brief Restituisce la capienza massima dell'aula.
     * @return Numero massimo di posti.
     */
    public int getCapienza() {
        return capienza;
    }

    /**
     * @brief Imposta la capienza massima dell'aula.
     * @param[in] capienza Nuovo numero massimo di posti.
     * @pre `capienza > 0`
     * @post `getCapienza() == capienza`
     */
    public void setCapienza(int capienza) {
        if (capienza <= 0) {
            throw new IllegalArgumentException("La capienza dell'aula deve essere un numero positivo.");
        }
        
        this.capienza = capienza;
    }

    /**
     * @brief Restituisce la tipologia dell'aula.
     * @return Tipologia dell'aula (AULA o LABORATORIO).
     */
    public TipologiaAula getTipologia() {
        return tipologia;
    }

    /**
     * @brief Imposta la tipologia dell'aula.
     * @param[in] tipologia Nuova tipologia dell'aula.
     * @pre `tipologia != null`
     * @post `getTipologia() == tipologia`
     */
    public void setTipologia(TipologiaAula tipologia) {
        if (tipologia == null) {
            throw new IllegalArgumentException("La tipologia dell'aula non può essere nulla.");
        }
        
        this.tipologia = tipologia;
    }

    /**
     * @brief Verifica se l'aula dispone di prese elettriche ai banchi.
     * @return true se l'aula è elettrificata, false altrimenti.
     */
    public boolean isElettrificata() {
        return elettrificata;
    }

    /**
     * @brief Imposta la presenza di elettrificazione nell'aula.
     * @param[in] elettrificata true se l'aula è elettrificata, false altrimenti.
     * @post `isElettrificata() == elettrificata`
     */
    public void setElettrificata(boolean elettrificata) {
        this.elettrificata = elettrificata;
    }

    /**
     * @brief Confronta due aule sulla base del codice identificativo (case-insensitive).
     * @param[in] o Oggetto da confrontare con l'aula corrente.
     * @return true se gli oggetti rappresentano la stessa aula, false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        
        Aula other = (Aula) o;
        
        return this.getCodice().equalsIgnoreCase(other.getCodice());
    }

    /**
     * @brief Calcola il codice hash dell'aula coerentemente con il codice identificativo.
     * @return Valore hash dell'istanza.
     */
    @Override
    public int hashCode() {
        return this.getCodice().toLowerCase().hashCode();
    }

    /**
     * @brief Restituisce una rappresentazione testuale sintetica dell'aula.
     * @return Stringa descrittiva dell'aula (codice, nome, edificio e piano).
     */
    @Override
    public String toString() {
        return codice + " - " + nome + " (" + edificio + ", piano " + piano + ")";
    }
}