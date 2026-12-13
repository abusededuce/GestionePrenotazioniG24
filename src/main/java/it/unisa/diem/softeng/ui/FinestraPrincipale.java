package it.unisa.diem.softeng.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

/**
 * @brief Finestra principale divisa nelle sezioni Aule, Docenti e Prenotazioni (IU4.1).
 *
 * Quando si passa a una sezione chiama aggiorna() del suo controller, così
 * ogni sezione mostra sempre i dati correnti. Il logo dell'Ateneo sta in alto
 * a destra, sopra la fascia delle schede.
 */
public class FinestraPrincipale extends StackPane {

    public static final String SEZIONE_AULE = "Aule";

    public static final String SEZIONE_DOCENTI = "Docenti";

    public static final String SEZIONE_PRENOTAZIONI = "Prenotazioni";

    public static final String FOGLIO_STILE = FinestraPrincipale.class.getResource("stile.css").toExternalForm();

    public static final String STILE_PRIMARIO = "primario";

    public static final String STILE_PERICOLO = "pericolo";

    public static final String STILE_TITOLO = "titolo";

    public static final String LOGO = "logo-unisa.png";

    public static final double ALTEZZA_LOGO = 38;

    public static final double MARGINE_LOGO = 6;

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
        TabPane schede = new TabPane(schedaAule, schedaDocenti, schedaPrenotazioni);

        schede.getSelectionModel().selectedItemProperty().addListener((osservato, vecchia, nuova) -> {
            if (nuova == schedaAule) {
                controllerAule.aggiorna();
            } else if (nuova == schedaDocenti) {
                controllerDocenti.aggiorna();
            } else if (nuova == schedaPrenotazioni) {
                controllerPrenotazioni.aggiorna();
            }
        });

        getChildren().addAll(schede, creaLogo());
    }

    // il logo non deve intercettare i clic
    private ImageView creaLogo() {
        ImageView logo = new ImageView(new Image(FinestraPrincipale.class.getResourceAsStream(LOGO)));
        logo.setFitHeight(ALTEZZA_LOGO);
        logo.setPreserveRatio(true);
        logo.setSmooth(true);
        logo.setMouseTransparent(true);
        StackPane.setAlignment(logo, Pos.TOP_RIGHT);
        StackPane.setMargin(logo, new Insets(MARGINE_LOGO, MARGINE_LOGO * 2, 0, 0));
        return logo;
    }

    private Tab creaScheda(String titolo, Node contenuto) {
        Tab scheda = new Tab(titolo, contenuto);
        scheda.setClosable(false);
        return scheda;
    }
}
