/**
 * @file CsvRepository.java
 * @brief Classe astratta che implementa la persistenza su file CSV in codifica UTF-8 (requisiti FI5.1, FI5.2, NF2, IS1).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.persistence;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.PersistenzaException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @brief Implementazione base astratta del pattern Repository su file di testo CSV con delimitatore `;` e codifica UTF-8.
 * @param <T> Tipo dell'entità serializzata nel file CSV.
 * @author marco
 * @invariant `filePath != null`
 */
public abstract class CsvRepository<T> implements Repository<T> {

    protected final Path filePath;

    /**
     * @brief Costruisce un repository CSV associato al percorso specificato.
     * @param[in] filePath Percorso del file CSV su file system locale.
     * @pre `filePath != null`
     * @post L'istanza è inizializzata con il percorso `filePath` fornito.
     */
    protected CsvRepository(Path filePath) {
        this.filePath = Objects.requireNonNull(filePath, "Il percorso del file CSV non può essere nullo.");
    }

    /**
     * @brief Carica tutti i record dal file CSV in codifica UTF-8 saltando la riga di intestazione.
     * @return Lista delle entità deserializzate dal file CSV (vuota se il file non esiste ancora).
     * @post Il valore restituito non è mai `null`.
     * @throws PersistenzaException Se si verifica un errore di lettura I/O oppure una riga del file risulta malformata o corrotta.
     */
    @Override
    public List<T> caricaTutti() throws PersistenzaException {
        // 1. Se il file non esiste ancora (es. primo avvio), lo creiamo vuoto e restituiamo una lista vuota
        if (!Files.exists(filePath)) {
            inizializzaFileVuoto();
            return new ArrayList<>();
        }

        List<T> elementiCaricati = new ArrayList<>();
        int numeroRiga = 0;

        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            // 2. Leggiamo e controlliamo la prima riga (l'intestazione delle colonne)
            String intestazione = reader.readLine();
            numeroRiga = 1;

            if (intestazione == null) {
                // File completamente vuoto: restituiamo lista vuota
                return elementiCaricati;
            }

            // Rimuove eventuale carattere invisibile BOM (tipico dei CSV salvati da Excel)
            if (intestazione.startsWith("\uFEFF")) {
                intestazione = intestazione.substring(1);
            }

            if (!intestazione.trim().equals(getHeaderCsv())) {
                throw new PersistenzaException(
                        "Intestazione CSV non valida in " + filePath.getFileName()
                        + ". Attesa: '" + getHeaderCsv() + "', trovata: '" + intestazione + "'."
                );
            }

            // 3. Leggiamo tutte le righe successive una per una
            String riga;
            while ((riga = reader.readLine()) != null) {
                numeroRiga++;

                // Ignoriamo eventuali righe vuote (ad esempio una riga vuota a fine file)
                if (riga.trim().isEmpty()) {
                    continue;
                }

                // Chiediamo alla sottoclasse (Aula, Docente o Prenotazione) di trasformare la riga in oggetto
                T elemento = fromCsvRow(riga);
                elementiCaricati.add(elemento);
            }

            return elementiCaricati;

        } catch (PersistenzaException e) {
            // Il reader è già stato chiuso dal try-with-resources: possiamo fare il backup del file corrotto
            salvaCopiaDiSicurezza();
            throw new PersistenzaException(
                    "File CSV corrotto (" + filePath.getFileName() + ") alla riga " + numeroRiga + ": " + e.getMessage(),
                    e
            );
        } catch (IOException e) {
            throw new PersistenzaException("Errore durante la lettura del file: " + filePath, e);
        }
    }

    /**
     * @brief Salva in modo atomico l'intera collezione di entità sul file CSV in codifica UTF-8.
     * @param[in] elementi Lista delle entità da serializzare e scrivere su file.
     * @pre `elementi != null`
     * @post Il file CSV contiene la riga di intestazione seguita da una riga per ciascun elemento della lista.
     * @throws PersistenzaException Se si verifica un errore di scrittura su file system.
     */
    @Override
    public void salvaTutti(List<T> elementi) throws PersistenzaException {
        Objects.requireNonNull(elementi, "La lista degli elementi da salvare non può essere nulla.");

        // Creiamo un file temporaneo nella stessa cartella (es. aule.csv.tmp)
        Path fileTemporaneo = filePath.resolveSibling(filePath.getFileName().toString() + ".tmp");

        try {
            creaCartellaSeMancante();

            // 1. Scriviamo prima tutto sul file temporaneo
            try (BufferedWriter writer = Files.newBufferedWriter(fileTemporaneo, StandardCharsets.UTF_8)) {
                writer.write(getHeaderCsv());
                writer.newLine();

                for (T elemento : elementi) {
                    if (elemento == null) {
                        throw new PersistenzaException("Impossibile salvare un elemento nullo nel file CSV.");
                    }
                    writer.write(toCsvRow(elemento));
                    writer.newLine();
                }
            }

            // 2. Sostituiamo il file originale con quello temporaneo in un colpo solo (salvataggio atomico)
            spostaFileAtomicamente(fileTemporaneo, filePath);

        } catch (IOException e) {
            eliminaFileSenzaErrori(fileTemporaneo);
            throw new PersistenzaException("Errore durante il salvataggio del file: " + filePath, e);
        }
    }


    /**
     * Crea la cartella padre del file CSV (es. "data/") se non esiste ancora.
     */
    private void creaCartellaSeMancante() throws IOException {
        Path cartellaPadre = filePath.getParent();
        if (cartellaPadre != null) {
            Files.createDirectories(cartellaPadre);
        }
    }

    /**
     * Crea un nuovo file CSV contenente solo la riga di intestazione.
     */
    private void inizializzaFileVuoto() throws PersistenzaException {
        try {
            creaCartellaSeMancante();
            try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
                writer.write(getHeaderCsv());
                writer.newLine();
            }
        } catch (IOException e) {
            throw new PersistenzaException("Impossibile creare il file CSV iniziale: " + filePath, e);
        }
    }

    /**
     * Salva una copia di backup con data e ora se il file CSV risulta corrotto (requisito FI5.2).
     */
    private void salvaCopiaDiSicurezza() {
        if (!Files.exists(filePath)) {
            return;
        }
        try {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String nomeBackup = filePath.getFileName().toString() + ".corrotto_" + timestamp + ".bak";
            Path percorsoBackup = filePath.resolveSibling(nomeBackup);
            Files.copy(filePath, percorsoBackup, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ignored) {
            // Se il backup fallisce, non blocchiamo la segnalazione dell'errore principale
        }
    }

    /**
     * Sposta il file temporaneo sopra quello definitivo in modo atomico (requisito NF2).
     */
    private void spostaFileAtomicamente(Path sorgente, Path destinazione) throws IOException {
        try {
            Files.move(sorgente, destinazione, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            // Fallback se il sistema operativo/disco non supporta ATOMIC_MOVE
            Files.move(sorgente, destinazione, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /**
     * Rimuove un eventuale file temporaneo rimasto dopo un errore di scrittura.
     */
    private void eliminaFileSenzaErrori(Path percorso) {
        try {
            Files.deleteIfExists(percorso);
        } catch (IOException ignored) {
        }
    }

    
    /**
     * @brief Restituisce la riga di intestazione del file CSV.
     * @return Stringa contenente i nomi delle colonne separati dal delimitatore `;`.
     * @post Il valore restituito non è nullo né vuoto.
     */
    protected abstract String getHeaderCsv();

    /**
     * @brief Serializza un'entità in una riga CSV.
     * @param[in] elemento Entità da convertire in formato testuale CSV.
     * @pre `elemento != null`
     * @return Riga formattata con i campi dell'entità separati dal delimitatore `;`.
     */
    protected abstract String toCsvRow(T elemento);

    /**
     * @brief Deserializza una riga CSV nella corrispondente entità di dominio.
     * @param[in] riga Riga letta dal file CSV.
     * @pre `riga != null`
     * @return Istanza dell'entità ricostruita a partire dai campi della riga.
     * @throws PersistenzaException Se il numero di colonne o il formato dei campi nella riga non è valido.
     */
    protected abstract T fromCsvRow(String riga) throws PersistenzaException;
}