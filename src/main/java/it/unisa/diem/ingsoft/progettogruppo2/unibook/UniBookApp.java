/**
 * @file UniBookApp.java
 * @brief Classe principale di avvio dell'applicazione JavaFX UniBook (requisiti FI5.2, IU1).
 */
package it.unisa.diem.ingsoft.progettogruppo2.unibook;

import javafx.application.Application;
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

    /**
     * @brief Inizializza il livello di persistenza, i servizi applicativi e l'interfaccia grafica primaria.
     * @param[in] primaryStage Finestra principale fornita dal runtime JavaFX.
     * @pre `primaryStage != null`
     * @post L'archivio dati è caricato in memoria, i servizi sono collegati al controller principale e la finestra primaria è visualizzata.
     * @throws Exception Se si verifica un errore durante il caricamento della vista FXML o l'inizializzazione iniziale.
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Punto di ingresso standard dell'applicazione Java.
     * @param[in] args Argomenti passati da riga di comando.
     */
    public static void main(String[] args) {
        launch(args);
    }
}