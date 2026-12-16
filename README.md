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
├── avvia.bat                          # Script Windows per esecuzione test e avvio rapido GUI
├── avvia.sh                           # Script macOS/Linux per esecuzione test e avvio rapido GUI
├── Doxyfile                           # Configurazione per la generazione della documentazione Doxygen
├── mvnw                               # Maven Wrapper per macOS/Linux con rilevamento automatico JDK 1.8
├── mvnw.cmd                           # Maven Wrapper per Windows con rilevamento automatico JDK 1.8
└── pom.xml                            # Configurazione del progetto Maven
```

---

## Compilazione, Test e Avvio (Multipiattaforma)

### Prerequisiti
- **Java Development Kit (JDK) 1.8 con JavaFX integrato** (es. Oracle JDK 8 oppure Azul Zulu FX 8 su macOS Apple Silicon).
- **Nessuna configurazione manuale richiesta:** il repository include il **Maven Wrapper** (`mvnw` e `mvnw.cmd`) e gli script di avvio (`avvia.bat` e `avvia.sh`), rendendo il progetto compilabile, testabile ed eseguibile su **Windows, macOS e Linux** (requisito **NF4**, vincolo **VP1**) anche su postazioni prive di Apache Maven preinstallato o con `JAVA_HOME` non impostata.

### Gestione automatica del JDK 1.8
- **Windows (`mvnw.cmd`):** su Windows, l'installer standard di Java 8 aggiunge al `PATH` globale esclusivamente il runtime **JRE** (`java.exe`), privo del compilatore **`javac.exe`**. Se `JAVA_HOME` non è impostata o non contiene `javac.exe`, `mvnw.cmd` individua automaticamente il JDK 1.8 installato nel sistema per la sola sessione corrente, senza richiedere privilegi di amministratore.
- **macOS e Linux (`mvnw`):** se `JAVA_HOME` non è esportata nel terminale corrente, `mvnw` individua automaticamente il JDK 1.8 tramite `/usr/libexec/java_home -v 1.8` (su macOS) oppure risolvendo il percorso di `javac` nel `PATH` (su Linux).

### 1. Avvio rapido (Test unitari + Interfaccia Grafica)
Gli script nella radice del progetto eseguono l'intera suite di **109 test JUnit 5** e, al loro superamento, avviano automaticamente `UniBookApp`:

- **Windows:** fare doppio clic su `avvia.bat` oppure eseguire da terminale:
  ```powershell
  .\avvia.bat
  ```
- **macOS / Linux:** eseguire da terminale nella cartella del progetto:
  ```bash
  ./avvia.sh
  ```

### 2. Compilazione, Test ed Esecuzione da terminale con Maven Wrapper
Per eseguire singolarmente la build con i test o avviare direttamente l'interfaccia grafica da riga di comando:

- **Windows (PowerShell / Prompt dei comandi):**
  ```powershell
  .\mvnw.cmd clean test
  .\mvnw.cmd exec:java "-Dexec.mainClass=it.unisa.diem.ingsoft.progettogruppo2.unibook.UniBookApp" "-Dexec.cleanupDaemonThreads=false"
  ```
- **macOS / Linux (Terminale):**
  ```bash
  ./mvnw clean test
  ./mvnw exec:java -Dexec.mainClass="it.unisa.diem.ingsoft.progettogruppo2.unibook.UniBookApp" -Dexec.cleanupDaemonThreads=false
  ```

*(Nota: sui dispositivi in cui Apache Maven è già installato nel `PATH` e `JAVA_HOME` punta al JDK 1.8 restano comunque utilizzabili anche i comandi standard `mvn clean test` e `mvn exec:java ...`).*

### 3. Esecuzione tramite IDE (Apache NetBeans)
Aprendo il progetto in **NetBeans**, l'IDE utilizza direttamente la piattaforma JDK configurata internamente:

- **Esecuzione della suite JUnit 5:** tasto destro sul progetto → **Test** (`Alt + F6`).
- **Avvio dell'applicazione:** tasto destro su `UniBookApp.java` → **Run File** (`Maiusc + F6`).