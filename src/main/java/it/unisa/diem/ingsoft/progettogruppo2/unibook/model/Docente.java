/**
 * @file Docente.java
 * @brief Rappresenta un docente universitario che richiede le prenotazioni (requisito ED2).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.model;

/**
 * @brief Docente universitario abilitato a richiedere la prenotazione di aule e laboratori.
 * @author Christian Rauccio
 * @invariant
 * Il campo relativo all'indirizzo email istituzionale del docente non può essere vuoto e deve rispettare un formato email valido.
 * @invariant
 * Il campo relativo al nome del docente non può essere vuoto.
 * @invariant
 * Il campo relativo al cognome del docente non può essere vuoto.
 */
public class Docente {

    private final String email;
    private String nome;
    private String cognome;

    /**
     * @brief Costruisce una nuova istanza di Docente.
     * @param[in] email Indirizzo e-mail istituzionale univoco del docente. 
     * @param[in] nome Nome del docente.
     * @param[in] cognome Cognome del docente.
     * @pre `email != null && !email.trim().isEmpty()` (formato email istituzionale valido)
     * @pre `nome != null && !nome.trim().isEmpty()`
     * @pre `cognome != null && !cognome.trim().isEmpty()`
     * @post L'istanza è inizializzata con i valori forniti e rispetta tutte le invarianti di classe.
     */
    public Docente(String email, String nome, String cognome) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("L'indirizzo e-mail istituzionale del docente non può essere nullo o vuoto.");
        }
        
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Il nome del docente non può essere nullo o vuoto.");
        }
        
        if (cognome == null || cognome.trim().isEmpty()) {
            throw new IllegalArgumentException("Il cognome del docente non può essere nullo o vuoto.");
        }
        
        this.email = email.trim();
        this.nome = nome.trim();
        this.cognome = cognome.trim();
    }

    /**
     * @brief Restituisce l'indirizzo email del docente.
     * @return Email istituzionale univoca del docente.
     */
    public String getEmail() {
        return email;
    }

    /**
     * @brief Restituisce il nome del docente.
     * @return Nome del docente.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Imposta il nome del docente.
     * @param[in] nome Nuovo nome del docente.
     * @pre `nome != null && !nome.trim().isEmpty()`
     * @post `getNome().equals(nome)`
     */
    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Il nome del docente non può essere nullo o vuoto.");
        }
        
        this.nome = nome.trim();
    }

    /**
     * @brief Restituisce il cognome del docente.
     * @return Cognome del docente.
     */
    public String getCognome() {
        return cognome;
    }

    /**
     * @brief Imposta il cognome del docente.
     * @param[in] cognome Nuovo cognome del docente.
     * @pre `cognome != null && !cognome.trim().isEmpty()`
     * @post `getCognome().equals(cognome)`
     */
    public void setCognome(String cognome) {
        if (cognome == null || cognome.trim().isEmpty()) {
            throw new IllegalArgumentException("Il cognome del docente non può essere nullo o vuoto.");
        }
        
        this.cognome = cognome.trim();
    }

    /**
     * @brief Restituisce nome e cognome concatenati.
     * @return Stringa nel formato "Nome Cognome".
     * @post Il valore restituito corrisponde a `getNome() + " " + getCognome()`.
     */
    public String getNomeCompleto() {
        return getNome() + " " + getCognome();
    }

    /**
     * @brief Confronta due docenti sulla base dell'indirizzo email istituzionale (case-insensitive).
     * @param[in] o Oggetto da confrontare con il docente corrente.
     * @return true se gli oggetti rappresentano lo stesso docente, false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        
        Docente other = (Docente) o;
        
        return this.getEmail().equalsIgnoreCase(other.getEmail());
    }

    /**
     * @brief Calcola il codice hash del docente coerentemente con l'indirizzo email istituzionale.
     * @return Valore hash dell'istanza.
     */
    @Override
    public int hashCode() {
        return this.getEmail().toLowerCase().hashCode();
    }

    /**
     * @brief Restituisce una rappresentazione testuale sintetica del docente.
     * @return Stringa descrittiva del docente (indirizzo email istituzionale, nome e cognome).
     */
    @Override
    public String toString() {
        return getNomeCompleto() + " (" + email + ")";
    }
}