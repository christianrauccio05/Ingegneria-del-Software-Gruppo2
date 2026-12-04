package it.unisa.diem.ingsoft.progettogruppo2.unibook.controller;

import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.AulaService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.DocenteService;
import it.unisa.diem.ingsoft.progettogruppo2.unibook.service.PrenotazioneService;
import javafx.fxml.FXML;

/**
 *
 * @author andre
 */
public class AuleController {
    private AulaService aulaService;
    private DocenteService docenteService;
    private PrenotazioneService prenotazioneService;

    public void initServices(AulaService aulaService, DocenteService docenteService, PrenotazioneService prenotazioneService) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @FXML
    private void mostraCalendario() { throw new UnsupportedOperationException("Not supported yet."); }

    @FXML
    private void mostraAule() { throw new UnsupportedOperationException("Not supported yet."); }

    @FXML
    private void mostraDocenti() { throw new UnsupportedOperationException("Not supported yet."); }

    @FXML
    private void mostraRicercaDisponibilita() { throw new UnsupportedOperationException("Not supported yet."); }
}
