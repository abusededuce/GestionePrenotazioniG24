package it.unisa.diem.softeng;

import it.unisa.diem.softeng.eccezioni.ArchivioException;
import it.unisa.diem.softeng.model.Archivio;
import it.unisa.diem.softeng.persistenza.ArchivioFile;
import it.unisa.diem.softeng.servizi.ServizioAule;
import it.unisa.diem.softeng.servizi.ServizioDocenti;
import it.unisa.diem.softeng.servizi.ServizioPrenotazioni;
import it.unisa.diem.softeng.ui.ControllerAule;
import it.unisa.diem.softeng.ui.ControllerDocenti;
import it.unisa.diem.softeng.ui.ControllerInserimento;
import it.unisa.diem.softeng.ui.ControllerPrenotazioni;
import it.unisa.diem.softeng.ui.Dialoghi;
import it.unisa.diem.softeng.ui.FinestraPrincipale;
import it.unisa.diem.softeng.ui.VistaAule;
import it.unisa.diem.softeng.ui.VistaDocenti;
import it.unisa.diem.softeng.ui.VistaPrenotazioni;
import java.io.File;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * @brief Punto di avvio dell'applicazione.
 *
 * È l'unica classe che crea gli oggetti e li collega: la persistenza su file,
 * l'archivio, i servizi, i controller e la finestra principale. Le altre
 * classi ricevono quello che usano dal costruttore, quindi non dipendono da
 * come sono create le loro dipendenze.
 *
 * All'avvio carica l'archivio (ED4.2); se il file è danneggiato mostra
 * l'errore e chiude l'applicazione senza modificare il file (ED4.5).
 */
public class Main extends Application {

    /** File dell'archivio, nella cartella da cui si avvia l'applicazione. */
    public static final String FILE_ARCHIVIO = "archivio.dat";
    /** Titolo della finestra principale. */
    public static final String TITOLO = "Prenotazione aule - G24";
    /** Larghezza iniziale della finestra. */
    public static final double LARGHEZZA = 1100;
    /** Altezza iniziale della finestra. */
    public static final double ALTEZZA = 700;

    /**
     * @brief Carica l'archivio, crea servizi e controller e mostra la finestra principale.
     *
     * @param[in] finestra finestra principale fornita da JavaFX.
     */
    @Override
    public void start(Stage finestra) {
        ArchivioFile file = new ArchivioFile(new File(FILE_ARCHIVIO));
        Archivio archivio;
        try {
            archivio = file.carica();
        } catch (ArchivioException ex) {
            // ED4.5: si chiude senza salvare, così il file resta com'è
            Dialoghi.errore(ex.getMessage());
            Platform.exit();
            return;
        }
        archivio.setPersistenza(file);

        ServizioAule servizioAule = new ServizioAule(archivio);
        ServizioDocenti servizioDocenti = new ServizioDocenti(archivio);
        ServizioPrenotazioni servizioPrenotazioni = new ServizioPrenotazioni(archivio);

        ControllerAule controllerAule = new ControllerAule(servizioAule, servizioPrenotazioni, new VistaAule());
        ControllerDocenti controllerDocenti = new ControllerDocenti(servizioDocenti, servizioPrenotazioni,
                new VistaDocenti());
        ControllerPrenotazioni controllerPrenotazioni = new ControllerPrenotazioni(servizioPrenotazioni,
                servizioAule, servizioDocenti, new VistaPrenotazioni());
        new ControllerInserimento(servizioPrenotazioni, servizioAule, servizioDocenti, controllerPrenotazioni);

        FinestraPrincipale principale = new FinestraPrincipale(controllerAule, controllerDocenti,
                controllerPrenotazioni);
        finestra.setTitle(TITOLO);
        Scene scena = new Scene(principale, LARGHEZZA, ALTEZZA);
        scena.getStylesheets().add(FinestraPrincipale.FOGLIO_STILE);
        finestra.setScene(scena);
        finestra.show();
    }

    /**
     * @brief Avvia l'applicazione JavaFX.
     *
     * @param[in] args argomenti da riga di comando (non usati).
     */
    public static void main(String[] args) {
        launch(args);
    }
}
