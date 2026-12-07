package it.unisa.diem.softeng;

import javafx.application.Application;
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
        throw new UnsupportedOperationException();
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
