package it.unisa.diem.softeng.ui;

import it.unisa.diem.softeng.model.Prenotazione;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;

/**
 * @brief Finestre di dialogo comuni a tutte le sezioni.
 *
 * Messaggi di esito, errori, conferme, la finestra della cascata e le scelte
 * tra più opzioni passano tutti da qui, così ogni sezione si comporta allo
 * stesso modo (minima sorpresa) e il codice delle finestre non è ripetuto nei
 * controller (DRY). I metodi sono statici perché la classe non ha stato.
 */
public final class Dialoghi {

    /** Titolo delle finestre di esito. */
    public static final String TITOLO_ESITO = "Operazione completata";
    /** Titolo delle finestre di errore. */
    public static final String TITOLO_ERRORE = "Errore";
    /** Titolo delle finestre di conferma. */
    public static final String TITOLO_CONFERMA = "Conferma";

    private static final String TESTO_CASCATA = "Verranno rimosse anche %d prenotazioni non concluse:";
    private static final double LARGHEZZA_ELENCO = 520;
    private static final double ALTEZZA_ELENCO = 220;
    private static final double SPAZIO = 8;
    // pulsanti in italiano (IU4.8), indipendenti dalla lingua del sistema
    private static final ButtonType CONFERMA = new ButtonType("Conferma", ButtonBar.ButtonData.OK_DONE);
    private static final ButtonType ANNULLA = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);

    private Dialoghi() {
    }

    /**
     * @brief Mostra il messaggio di esito di un'operazione (IU4.7).
     *
     * @param[in] messaggio testo da mostrare.
     */
    public static void informa(String messaggio) {
        mostra(Alert.AlertType.INFORMATION, TITOLO_ESITO, messaggio);
    }

    /**
     * @brief Mostra un errore, ad esempio i vincoli non rispettati (IU4.6) o il salvataggio non riuscito (ED4.4).
     *
     * @param[in] messaggio testo da mostrare.
     */
    public static void errore(String messaggio) {
        mostra(Alert.AlertType.ERROR, TITOLO_ERRORE, messaggio);
    }

    /**
     * @brief Chiede una conferma con i dati dell'elemento da cancellare (IU4.3).
     *
     * @param[in] messaggio domanda e dati dell'elemento.
     *
     * @return true se l'Operatore conferma, false se annulla o chiude la finestra.
     */
    public static boolean conferma(String messaggio) {
        Alert finestra = crea(Alert.AlertType.CONFIRMATION, messaggio, CONFERMA, ANNULLA);
        finestra.setTitle(TITOLO_CONFERMA);
        finestra.setHeaderText(null);
        return finestra.showAndWait().orElse(ANNULLA) == CONFERMA;
    }

    /**
     * @brief Mostra la finestra della cancellazione in cascata (IU4.4).
     *
     * Elenca in ordine cronologico le prenotazioni non concluse che verranno
     * rimosse, con il loro numero, e i comandi Conferma e Annulla.
     *
     * @param[in] intestazione testo sopra l'elenco (quale aula o docente si cancella).
     * @param[in] prenotazioni prenotazioni non concluse che verranno rimosse.
     *
     * @return true se l'Operatore conferma.
     */
    public static boolean confermaCascata(String intestazione, List<Prenotazione> prenotazioni) {
        List<Prenotazione> ordinate = new ArrayList<>(prenotazioni);
        Collections.sort(ordinate);
        ListView<Prenotazione> elenco = new ListView<>(FXCollections.observableArrayList(ordinate));
        elenco.setPrefSize(LARGHEZZA_ELENCO, ALTEZZA_ELENCO);
        Label totale = new Label(String.format(TESTO_CASCATA, ordinate.size()));

        Alert finestra = crea(Alert.AlertType.CONFIRMATION, null, CONFERMA, ANNULLA);
        finestra.setTitle(TITOLO_CONFERMA);
        finestra.setHeaderText(intestazione);
        finestra.getDialogPane().setContent(new VBox(SPAZIO, totale, elenco));
        return finestra.showAndWait().orElse(ANNULLA) == CONFERMA;
    }

    /**
     * @brief Chiede di scegliere tra più comandi.
     *
     * Serve per la finestra dei conflitti di una serie (IU3.3) e per la
     * cancellazione di un'occorrenza (IU4.5).
     *
     * @param[in] intestazione domanda da porre.
     * @param[in] dettagli testo più lungo sotto la domanda (es. l'elenco dei conflitti); può essere vuoto.
     * @param[in] opzioni etichette dei comandi, nell'ordine in cui compaiono; l'ultima è quella che annulla.
     *
     * @pre opzioni.length >= 2
     * @post se l'Operatore chiude la finestra (X o Esc) il risultato è l'indice dell'ultima opzione.
     *
     * @return indice dell'opzione scelta.
     */
    public static int scegli(String intestazione, String dettagli, String... opzioni) {
        List<ButtonType> pulsanti = new ArrayList<>();
        for (int i = 0; i < opzioni.length - 1; i++) {
            pulsanti.add(new ButtonType(opzioni[i], ButtonBar.ButtonData.OTHER));
        }
        // JavaFX lascia chiudere la finestra con la X solo se c'è un pulsante di annullamento
        ButtonType annulla = new ButtonType(opzioni[opzioni.length - 1], ButtonBar.ButtonData.CANCEL_CLOSE);
        pulsanti.add(annulla);
        Alert finestra = crea(Alert.AlertType.CONFIRMATION, null);
        finestra.setTitle(TITOLO_CONFERMA);
        finestra.setHeaderText(intestazione);
        finestra.getButtonTypes().setAll(pulsanti);
        for (ButtonType pulsante : pulsanti) {
            // larghezza in base al testo: con quella uniforme le etichette lunghe sono tagliate
            ButtonBar.setButtonUniformSize(finestra.getDialogPane().lookupButton(pulsante), false);
        }
        if (dettagli == null || dettagli.isEmpty()) {
            finestra.setContentText(null);
        } else {
            TextArea testo = new TextArea(dettagli);
            testo.setEditable(false);
            testo.setWrapText(true);
            testo.setPrefSize(LARGHEZZA_ELENCO, ALTEZZA_ELENCO);
            finestra.getDialogPane().setContent(testo);
        }
        return pulsanti.indexOf(finestra.showAndWait().orElse(annulla));
    }

    private static void mostra(Alert.AlertType tipo, String titolo, String messaggio) {
        Alert finestra = crea(tipo, messaggio, ButtonType.OK);
        finestra.setTitle(titolo);
        finestra.setHeaderText(null);
        finestra.showAndWait();
    }

    private static Alert crea(Alert.AlertType tipo, String messaggio, ButtonType... pulsanti) {
        Alert finestra = new Alert(tipo, messaggio, pulsanti);
        finestra.getDialogPane().getStylesheets().add(FinestraPrincipale.FOGLIO_STILE);
        return finestra;
    }
}
