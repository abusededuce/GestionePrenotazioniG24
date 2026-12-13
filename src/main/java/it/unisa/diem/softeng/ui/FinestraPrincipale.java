package it.unisa.diem.softeng.ui;

import javafx.scene.Node;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

/**
 * @brief Finestra principale divisa nelle sezioni Aule, Docenti e Prenotazioni (IU4.1).
 *
 * Quando si passa a una sezione chiama aggiorna() del suo controller, così
 * ogni sezione mostra sempre i dati correnti.
 */
public class FinestraPrincipale extends TabPane {

    /** Titolo della sezione Aule. */
    public static final String SEZIONE_AULE = "Aule";
    /** Titolo della sezione Docenti. */
    public static final String SEZIONE_DOCENTI = "Docenti";
    /** Titolo della sezione Prenotazioni. */
    public static final String SEZIONE_PRENOTAZIONI = "Prenotazioni";
    /** Foglio di stile comune a tutte le finestre dell'applicazione. */
    public static final String FOGLIO_STILE = FinestraPrincipale.class.getResource("stile.css").toExternalForm();
    /** Classe di stile del comando principale di un riquadro. */
    public static final String STILE_PRIMARIO = "primario";
    /** Classe di stile dei comandi che cancellano dati. */
    public static final String STILE_PERICOLO = "pericolo";
    /** Classe di stile dei titoli dei riquadri. */
    public static final String STILE_TITOLO = "titolo";

    /**
     * @brief Crea le tre schede con le viste dei controller.
     *
     * @param[in] controllerAule controller della sezione Aule.
     * @param[in] controllerDocenti controller della sezione Docenti.
     * @param[in] controllerPrenotazioni controller della sezione Prenotazioni.
     *
     * @pre nessun parametro è null.
     */
    public FinestraPrincipale(ControllerAule controllerAule, ControllerDocenti controllerDocenti,
            ControllerPrenotazioni controllerPrenotazioni) {
        Tab schedaAule = creaScheda(SEZIONE_AULE, controllerAule.getVista());
        Tab schedaDocenti = creaScheda(SEZIONE_DOCENTI, controllerDocenti.getVista());
        Tab schedaPrenotazioni = creaScheda(SEZIONE_PRENOTAZIONI, controllerPrenotazioni.getVista());
        getTabs().addAll(schedaAule, schedaDocenti, schedaPrenotazioni);

        getSelectionModel().selectedItemProperty().addListener((osservato, vecchia, nuova) -> {
            if (nuova == schedaAule) {
                controllerAule.aggiorna();
            } else if (nuova == schedaDocenti) {
                controllerDocenti.aggiorna();
            } else if (nuova == schedaPrenotazioni) {
                controllerPrenotazioni.aggiorna();
            }
        });
    }

    private Tab creaScheda(String titolo, Node contenuto) {
        Tab scheda = new Tab(titolo, contenuto);
        scheda.setClosable(false);
        return scheda;
    }
}
