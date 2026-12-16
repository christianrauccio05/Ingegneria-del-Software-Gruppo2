## Gruppo 2 — Sviluppatori

- **Rauccio Christian**
- **Monaco Marco**
- **Roseti Domenico**
- **Savignano Andrea**

# UniBook

Applicazione desktop per la gestione e la prenotazione delle aule universitarie del **Dipartimento di Ingegneria dell’Informazione ed Elettrica e Matematica Applicata (DIEM)** dell’**Università degli Studi di Salerno**.

Progetto sviluppato per il corso di **Ingegneria del Software** (Project Assignment — A.A. 2026/2027).

---

## Funzionalità principali

- **Gestione Anagrafiche (Aule e Docenti):** inserimento, modifica, eliminazione vincolata (con salvaguardia dello storico delle prenotazioni passate), ricerca e ordinamento dinamico.
- **Gestione Prenotazioni:** creazione di prenotazioni singole e ricorrenti su base settimanale, modifica di singole occorrenze e cancellazione singola o dell'intera serie futura.
- **Controllo Automatico dei Conflitti:** prevenzione delle sovrapposizioni temporali su aule e docenti nella fascia di apertura (`08:30 – 18:30`, slot da 60 minuti) e gestione automatica del margine di tolleranza di **60 minuti post-esame**.
- **Ricerca Disponibilità:** individuazione rapida delle aule libere per data singola o serie ricorrente con filtri su capienza, tipologia (Aula/Laboratorio), postazioni elettrificate e disponibilità del docente.
- **Calendario Interattivo:** consultazione grafica tramite vista **giornaliera** (tutte le aule o filtrate per edificio/piano) e vista **settimanale** (Lunedì–Venerdì per singola aula).
- **Persistenza su File Locale:** salvataggio atomico e caricamento automatico dell'archivio su file CSV (`UTF-8`, delimitatore `;`).

---

## Architettura e Tecnologie

Il progetto è strutturato con **Apache Maven** e adotta il pattern architetturale **MVC (Model-View-Controller)** stratificato per disaccoppiare completamente la logica applicativa dall'interfaccia grafica:

- **Linguaggio e UI:** Java 8 (`JDK 1.8`), JavaFX e FXML (SceneBuilder)
- **Build Automation:** Apache Maven `3.10.1` tramite Maven Wrapper (`mvnw` / `mvnw.cmd`)
- **Testing:** JUnit 5 (`src/test/java` — 109 test unitari automatizzati)
- **Documentazione:** Doxygen (`Doxyfile` / `docs/design`)
- **Persistenza:** File system locale in formato CSV (`data/*.csv`)

---

## Struttura del Repository

```text
Ingegneria-del-Software-Gruppo2/
├── .mvn/
│   └── wrapper/
│       └── maven-wrapper.properties   # Configurazione Maven Wrapper (Apache Maven 3.10.1)
├── data/                              # Archivi CSV (aule.csv, docenti.csv, prenotazioni.csv)
├── docs/                              # Documentazione di requisiti, progettazione (UML) e Doxygen
├── src/
│   ├── main/
│   │   ├── java/it/unisa/diem/ingsoft/progettogruppo2/unibook/
│   │   │   ├── controller/            # Controller JavaFX delle viste FXML
│   │   │   ├── exception/             # Eccezioni personalizzate di dominio e persistenza
│   │   │   ├── model/                 # Entità del dominio ed enumerazioni
│   │   │   ├── persistence/           # Repository generici e implementazioni CSV atomiche
│   │   │   ├── recurrence/            # Politiche di ricorrenza settimanale
│   │   │   ├── service/               # Logica di business e verifica conflitti
│   │   │   ├── util/                  # Costanti regolamentari e validatori di input
│   │   │   └── UniBookApp.java        # Entry point dell'applicazione JavaFX
│   │   └── resources/                 # File .fxml, fogli di stile CSS e risorse grafiche
│   └── test/                          # Suite di test unitari JUnit 5
├── av