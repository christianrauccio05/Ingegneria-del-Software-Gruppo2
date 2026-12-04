package it.unisa.diem.ingsoft.progettogruppo2.unibook.controller;
/**
 *
 * @author andre
 */
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.AulaService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.DocenteService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.PrenotazioneService;
import javafx.fxml.FXML;

public class CalendarioController {

    private AulaService aulaService;
    private DocenteService docenteService;
    private PrenotazioneService prenotazioneService;

    public void initServices(AulaService aulaService, DocenteService docenteService, PrenotazioneService prenotazioneService) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @FXML
    private void onNuovaPrenotazione() { throw new UnsupportedOperationException("Not supported yet."); }

    @FXML
    private void onModificaPrenotazione() { throw new UnsupportedOperationException("Not supported yet."); }

    @FXML
    private void onEliminaPrenotazione() { throw new UnsupportedOperationException("Not supported yet."); }

    @FXML
    private void onApplicaFiltri() { throw new UnsupportedOperationException("Not supported yet."); }

    @FXML
    private void onResetFiltri() { throw new UnsupportedOperationException("Not supported yet."); }
}

