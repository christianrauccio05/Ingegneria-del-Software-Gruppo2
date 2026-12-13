/**
 * @file UniBookApp.java
 * @brief Classe principale di avvio dell'applicazione JavaFX UniBook (requisiti FI5.2, IU1).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.controller.MainController;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.exception.PersistenzaException;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Aula;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Docente;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.persistence.AulaCsvRepository;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.persistence.DocenteCsvRepository;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.persistence.PrenotazioneCsvRepository;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.recurrence.WeeklyRecurrence;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.AulaService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.ConflictChecker;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.DocenteService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.PrenotazioneService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.util.CostantiUniBook;
import java.io.InputStream;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * @brief Entry point dell'applicazione desktop UniBook.
 *
 * Inizializza i repository CSV, istanzia i servizi di business logic, carica i dati persistenti
 * all'avvio e configura lo stage principale caricando l'interfaccia grafica FXML.
 *
 * @author Christian Rauccio
 */
public class UniBookApp extends Application {

    private static final String VIEW_MAIN = "/it/unisa/diem/ingsoft/progettogruppo2/unibook/view/MainView.fxml";
    private static final String APP_ICON_PATH = "/it/unisa/diem/ingsoft/progettogruppo2/unibook/images/unibook_logo_1.png";

    /**
     * @brief Inizializza il livello di persistenza, i servizi applicativi e l'interfaccia grafica primaria.
     * @param[in] primaryStage Finestra principale fornita dal runtime JavaFX.
     * @pre `primaryStage != null`
     * @post L'archivio dati è caricato in memoria, i servizi sono collegati al controller principale e la finestra primaria è visualizzata.
     * @throws Exception Se si verifica un errore durante il caricamento della vista FXML o l'inizializzazione iniziale.
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        // 1. Inizializzazione anagrafiche Aule e Docenti
        AulaCsvRepository aulaRepo = new AulaCsvRepository(Paths.get(CostantiUniBook.FILE_AULE));
        DocenteCsvRepository docenteRepo = new DocenteCsvRepository(Paths.get(CostantiUniBook.FILE_DOCENTI));

        AulaService aulaService = new AulaService(aulaRepo);
        DocenteService docenteService = new DocenteService(docenteRepo);

        caricaConGestioneErrore("anagrafica aule", new CaricamentoAction() {
            @Override
            public void esegui() throws PersistenzaException {
                aulaService.carica();
            }
        });

        caricaConGestioneErrore("anagrafica docenti", new CaricamentoAction() {
            @Override
            public void esegui() throws PersistenzaException {
                docenteService.carica();
            }
        });

        // 2. Costruzione mappe di lookup per risolvere i riferimenti nelle prenotazioni
        Map<String, Aula> mappaAule = new HashMap<String, Aula>();
        for (Aula aula : aulaService.getTutte()) {
            mappaAule.put(aula.getCodice(), aula);
        }

        Map<String, Docente> mappaDocenti = new HashMap<String, Docente>();
        for (Docente docente : docenteService.getTutti()) {
            mappaDocenti.put(docente.getEmail(), docente);
        }

        // 3. Inizializzazione Prenotazioni
        PrenotazioneCsvRepository prenotazioneRepo = new PrenotazioneCsvRepository(
                Paths.get(CostantiUniBook.FILE_PRENOTAZIONI), mappaAule, mappaDocenti);
        PrenotazioneService prenotazioneService = new PrenotazioneService(
                prenotazioneRepo, new ConflictChecker(), new WeeklyRecurrence());

        caricaConGestioneErrore("archivio prenotazioni", new CaricamentoAction() {
            @Override
            public void esegui() throws PersistenzaException {
                prenotazioneService.carica();
            }
        });

        // 4. Caricamento vista principale e iniezione dei servizi
        FXMLLoader loader = new FXMLLoader(getClass().getResource(VIEW_MAIN));
        Parent root = loader.load();

        MainController mainController = loader.getController();
        mainController.initServices(aulaService, docenteService, prenotazioneService);

        Scene scene = new Scene(root);
        primaryStage.setTitle("UniBook - Gestione Aule e Prenotazioni DIEM");
        primaryStage.setMinWidth(1100.0);
        primaryStage.setMinHeight(720.0);

        InputStream iconStream = getClass().getResourceAsStream(APP_ICON_PATH);
        if (iconStream != null) {
            primaryStage.getIcons().add(new Image(iconStream));
        }

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * @brief Esegue il caricamento iniziale di un archivio intercettando eventuali errori di persistenza senza bloccare l'avvio (FI5.2, IU3).
     * @param[in] nomeArchivio Descrizione dell'archivio da mostrare nell'eventuale avviso.
     * @param[in] azione Operazione di caricamento da eseguire.
     */
    private void caricaConGestioneErrore(String nomeArchivio, CaricamentoAction azione) {
        try {
            azione.esegui();
        } catch (PersistenzaException ex) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Avviso caricamento dati");
            alert.setHeaderText("Problema durante la lettura di: " + nomeArchivio);
            alert.setContentText(ex.getMessage() + "\nL'applicazione verrà avviata con l'archivio vuoto.");
            alert.showAndWait();
        }
    }

    private interface CaricamentoAction {
        void esegui() throws PersistenzaException;
    }

    /**
     * @brief Punto di ingresso standard dell'applicazione Java.
     * @param[in] args Argomenti passati da riga di comando.
     */
    public static void main(String[] args) {
        launch(args);
    }
}