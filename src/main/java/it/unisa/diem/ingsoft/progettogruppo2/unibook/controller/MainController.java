/**
 * @file MainController.java
 * @brief Controller principale dell'applicazione incaricato della navigazione tra le viste FXML (requisito IU1).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.controller;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.AulaService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.DocenteService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.PrenotazioneService;
import java.io.IOException;
import java.util.Objects;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * @brief Gestisce la finestra principale e il cambio dinamico delle sezioni funzionali (Calendario, Aule, Docenti, Ricerca).
 * @author Andrea
 */
public class MainController {

    private static final String VIEW_BASE_PATH = "/it/unisa/diem/ingsoft/progettogruppo2/unibook/view/";

    private AulaService aulaService;
    private DocenteService docenteService;
    private PrenotazioneService prenotazioneService;

    @FXML
    private BorderPane rootPane;

    @FXML
    private Label lblStato;

    /**
     * @brief Inietta i servizi di business logic nel controller principale e inizializza la vista predefinita.
     * @param[in] aulaService Servizio per la gestione dell'anagrafica aule.
     * @param[in] docenteService Servizio per la gestione dell'anagrafica docenti.
     * @param[in] prenotazioneService Servizio per la gestione delle prenotazioni e della disponibilità.
     * @pre `aulaService != null && docenteService != null && prenotazioneService != null`
     * @post I riferimenti ai servizi sono inizializzati e viene caricata la vista iniziale del calendario.
     */
    public void initServices(AulaService aulaService, DocenteService docenteService, PrenotazioneService prenotazioneService) {
        this.aulaService = Objects.requireNonNull(aulaService, "aulaService non può essere null");
        this.docenteService = Objects.requireNonNull(docenteService, "docenteService non può essere null");
        this.prenotazioneService = Objects.requireNonNull(prenotazioneService, "prenotazioneService non può essere null");
        mostraCalendario();
    }

    /**
     * @brief Carica e visualizza nell'area centrale la vista dedicata al calendario e alle prenotazioni (UC3).
     */
    @FXML
    private void mostraCalendario() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(VIEW_BASE_PATH + "CalendarioView.fxml"));
            Parent view = loader.load();
            CalendarioController controller = loader.getController();
            controller.initServices(aulaService, docenteService, prenotazioneService);
            impostaVistaCentrale(view);
            aggiornaBarraStato();
        } catch (IOException e) {
            mostraErrore("Errore di navigazione", "Impossibile caricare la vista Calendario: " + e.getMessage());
        }
    }

    /**
     * @brief Carica e visualizza nell'area centrale la vista dedicata alla gestione dell'anagrafica aule (UC1).
     */
    @FXML
    private void mostraAule() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(VIEW_BASE_PATH + "AuleView.fxml"));
            Parent view = loader.load();
            AuleController controller = loader.getController();
            controller.initServices(aulaService, prenotazioneService);
            impostaVistaCentrale(view);
            aggiornaBarraStato();
        } catch (IOException e) {
            mostraErrore("Errore di navigazione", "Impossibile caricare la vista Aule: " + e.getMessage());
        }
    }

    /**
     * @brief Carica e visualizza nell'area centrale la vista dedicata alla gestione dell'anagrafica docenti (UC2).
     */
    @FXML
    private void mostraDocenti() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(VIEW_BASE_PATH + "DocentiView.fxml"));
            Parent view = loader.load();
            DocentiController controller = loader.getController();
            controller.initServices(docenteService, prenotazioneService);
            impostaVistaCentrale(view);
            aggiornaBarraStato();
        } catch (IOException e) {
            mostraErrore("Errore di navigazione", "Impossibile caricare la vista Docenti: " + e.getMessage());
        }
    }

    /**
     * @brief Carica e visualizza la finestra modale dedicata alla ricerca rapida delle aule libere (UC3.1).
     */
    @FXML
    private void mostraRicercaDisponibilita() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(VIEW_BASE_PATH + "RicercaDisponibilitaDialog.fxml"));
            Parent root = loader.load();
            RicercaDisponibilitaController controller = loader.getController();
            controller.initServices(aulaService, docenteService, prenotazioneService);

            Stage dialog = new Stage();
            if (rootPane != null && rootPane.getScene() != null) {
                Window owner = rootPane.getScene().getWindow();
                dialog.initOwner(owner);
                if (owner instanceof Stage) {
                    dialog.getIcons().addAll(((Stage) owner).getIcons());
                }
            }
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle("Ricerca Disponibilità Aule");
            dialog.setScene(new Scene(root));
            dialog.showAndWait();

            mostraCalendario();
        } catch (IOException e) {
            mostraErrore("Errore di navigazione", "Impossibile aprire la finestra Ricerca Disponibilità: " + e.getMessage());
        }
    }

    /**
     * @brief Aggiorna i contatori sintetici nella barra di stato inferiore della finestra principale.
     */
    private void aggiornaBarraStato() {
        if (lblStato != null && aulaService != null && docenteService != null && prenotazioneService != null) {
            lblStato.setText("Aule: " + aulaService.getTutte().size()
                    + " | Docenti: " + docenteService.getTutti().size()
                    + " | Prenotazioni: " + prenotazioneService.getTutte().size());
        }
    }

    /**
     * @brief Sostituisce il nodo centrale del layout principale con la vista caricata.
     * @param[in] view Nodo radice della sotto-vista FXML da mostrare.
     */
    private void impostaVistaCentrale(Parent view) {
        if (rootPane != null) {
            rootPane.setCenter(view);
        }
    }

    /**
     * @brief Mostra una finestra modale di errore in caso di fallimento nel caricamento FXML.
     * @param[in] titolo Titolo della finestra di avviso.
     * @param[in] messaggio Descrizione dell'errore.
     */
    private void mostraErrore(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        if (rootPane != null && rootPane.getScene() != null) {
            alert.initOwner(rootPane.getScene().getWindow());
        }
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }
}