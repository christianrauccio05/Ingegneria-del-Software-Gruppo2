/**
 * @file DocentiController.java
 * @brief Controller JavaFX per la gestione grafica dell'anagrafica dei docenti e del carico didattico (requisiti BF02, UC2, IU2).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook.controller;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.model.Docente;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.DocenteService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.PrenotazioneService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.beans.property.SimpleStringProperty;

/**
 * @brief Gestisce la tabella dei docenti, il calcolo del carico didattico semestrale e le operazioni CRUD.
 * @author Andrea
 */
public class DocentiController {

    private DocenteService docenteService;
    private PrenotazioneService prenotazioneService;

    @FXML
    private TableView<Docente> tableDocenti;

    @FXML
    private TableColumn<Docente, Number> colCaricoDidattico;
    
    @FXML
    private TableColumn<Docente, String> colCognome;

    @FXML
    private TableColumn<Docente, String> colNome;

    @FXML
    private TableColumn<Docente, String> colEmail;

    @FXML
    private TextField txtFiltroRicerca;

    @FXML
    private TextField txtNome;

    @FXML
    private TextField txtCognome;

    @FXML
    private TextField txtEmail;

    private final ObservableList<Docente> listaDocenti = FXCollections.observableArrayList();

    /**
     * @brief Inietta i servizi necessari al controller e popola la tabella dei docenti con il relativo carico didattico.
     * @param[in] docenteService Servizio per la gestione dell'anagrafica docenti.
     * @param[in] prenotazioneService Servizio prenotazioni utilizzato per calcolare le ore di lezione semestrali e verificare prenotazioni future.
     * @pre `docenteService != null && prenotazioneService != null`
     * @post I servizi sono inizializzati e l'elenco dei docenti è caricato nella vista.
     */
    public void initServices(DocenteService docenteService, PrenotazioneService prenotazioneService) {
        this.docenteService = Objects.requireNonNull(docenteService, "docenteService non può essere null");
        this.prenotazioneService = Objects.requireNonNull(prenotazioneService, "prenotazioneService non può essere null");

        inizializzaTabella();
        aggiornaTabella(docenteService.getTutti());
    }

    /**
     * @brief Configura le colonne della tabella docenti, il carico didattico semestrale e il listener di selezione riga.
     */
    private void inizializzaTabella() {
        if (colCognome != null) {
            colCognome.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCognome()));
        }
        if (colNome != null) {
            colNome.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getNome()));
        }
        if (colEmail != null) {
            colEmail.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getEmail()));
        }
        if (colCaricoDidattico != null) {
            colCaricoDidattico.setCellValueFactory(cellData -> {
                Docente docente = cellData.getValue();
                int oreSemestrali = docenteService.calcolaCaricoDidatticoSemestrale(
                        docente.getEmail(),
                        LocalDate.now(),
                        prenotazioneService.getTutte()
                );
                return new SimpleIntegerProperty(oreSemestrali);
            });
        }

        if (tableDocenti != null) {
            tableDocenti.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
            tableDocenti.getSelectionModel().selectedItemProperty().addListener((obs, vecchio, selezionato) -> {
                if (selezionato != null) {
                    if (txtCognome != null) txtCognome.setText(selezionato.getCognome());
                    if (txtNome != null) txtNome.setText(selezionato.getNome());
                    if (txtEmail != null) txtEmail.setText(selezionato.getEmail());
                }
            });
        }
    }

    /**
     * @brief Gestisce l'inserimento di un nuovo docente previa validazione dell'e-mail istituzionale (UC2.1).
     */
    @FXML
    private void onAggiungiDocente() {
        try {
            String nome = txtNome.getText().trim();
            String cognome = txtCognome.getText().trim();
            String email = txtEmail.getText().trim();

            Docente nuovoDocente = new Docente(email, nome, cognome);
            docenteService.aggiungi(nuovoDocente);
            docenteService.salva();

            pulisciCampiForm();
            aggiornaTabella(docenteService.getTutti());
            mostraAlert(Alert.AlertType.INFORMATION, "Operazione completata", "Docente inserito con successo.");
        } catch (Exception e) {
            mostraAlert(Alert.AlertType.ERROR, "Errore inserimento docente", e.getMessage());
        }
    }

    /**
     * @brief Gestisce la modifica di nome e/o cognome del docente selezionato nella tabella (UC2.2).
     */
    @FXML
    private void onModificaDocente() {
        Docente selezionato = (tableDocenti != null) ? tableDocenti.getSelectionModel().getSelectedItem() : null;
        if (selezionato == null) {
            mostraAlert(Alert.AlertType.WARNING, "Nessuna selezione", "Seleziona un docente dall'elenco per modificarlo.");
            return;
        }

        try {
            String nome = txtNome.getText().trim();
            String cognome = txtCognome.getText().trim();

            Docente docenteModificato = new Docente(selezionato.getEmail(), nome, cognome);
            docenteService.modifica(docenteModificato);
            docenteService.salva();

            aggiornaTabella(docenteService.getTutti());
            mostraAlert(Alert.AlertType.INFORMATION, "Operazione completata", "Dati del docente aggiornati con successo.");
        } catch (Exception e) {
            mostraAlert(Alert.AlertType.ERROR, "Errore modifica docente", e.getMessage());
        }
    }

    /**
     * @brief Gestisce l'eliminazione del docente selezionato verificando l'assenza di prenotazioni future (UC2.3).
     */
    @FXML
    private void onEliminaDocente() {
        Docente selezionato = (tableDocenti != null) ? tableDocenti.getSelectionModel().getSelectedItem() : null;
        if (selezionato == null) {
            mostraAlert(Alert.AlertType.WARNING, "Nessuna selezione", "Seleziona un docente dall'elenco da eliminare.");
            return;
        }

        Alert conferma = new Alert(Alert.AlertType.CONFIRMATION,
                "Confermi l'eliminazione definitiva del docente " + selezionato.getCognome() + " " + selezionato.getNome() + "?",
                ButtonType.YES, ButtonType.NO);
        conferma.setTitle("Conferma eliminazione");
        conferma.setHeaderText(null);

        if (conferma.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }

        try {
            boolean haPrenotazioniFuture = prenotazioneService.haPrenotazioniFuturePerDocente(
                    selezionato.getEmail(), LocalDateTime.now());
            docenteService.elimina(selezionato.getEmail(), haPrenotazioniFuture);
            docenteService.salva();

            pulisciCampiForm();
            aggiornaTabella(docenteService.getTutti());
            mostraAlert(Alert.AlertType.INFORMATION, "Operazione completata", "Docente eliminato con successo.");
        } catch (Exception e) {
            mostraAlert(Alert.AlertType.ERROR, "Eliminazione non consentita", e.getMessage());
        }
    }

    /**
     * @brief Filtra dinamicamente l'elenco dei docenti per cognome o indirizzo e-mail istituzionale (UC2.5).
     */
    @FXML
    private void onFiltraDocenti() {
        String query = (txtFiltroRicerca != null) ? txtFiltroRicerca.getText().trim() : "";
        List<Docente> risultati = docenteService.cerca(query);
        aggiornaTabella(risultati);
    }

    /**
     * @brief Aggiorna i record visualizzati nella tabella dei docenti.
     * @param[in] docenti Lista di docenti da mostrare.
     */
    private void aggiornaTabella(List<Docente> docenti) {
        listaDocenti.setAll(docenti);
        if (tableDocenti != null) {
            tableDocenti.setItems(listaDocenti);
        }
    }

    /**
     * @brief Ripristina i campi del modulo di inserimento/modifica.
     */
    private void pulisciCampiForm() {
        if (txtNome != null) txtNome.clear();
        if (txtCognome != null) txtCognome.clear();
        if (txtEmail != null) txtEmail.clear();
    }

    /**
     * @brief Visualizza una finestra modale di notifica all'operatore (requisito IU3).
     * @param[in] tipo Tipologia di alert (INFO, WARNING, ERROR).
     * @param[in] titolo Titolo della finestra.
     * @param[in] messaggio Testo descrittivo da mostrare.
     */
    private void mostraAlert(Alert.AlertType tipo, String titolo, String messaggio) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }
}