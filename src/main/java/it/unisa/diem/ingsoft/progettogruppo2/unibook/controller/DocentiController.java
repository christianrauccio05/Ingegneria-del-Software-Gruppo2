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

        aggiornaTabella(docenteService.getTutti());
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
            mostraAlert(Alert.AlertType.ERROR, "