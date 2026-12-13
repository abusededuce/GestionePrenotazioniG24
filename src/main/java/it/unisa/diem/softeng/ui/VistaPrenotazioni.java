package it.unisa.diem.softeng.ui;

import it.unisa.diem.softeng.model.Aula;
import it.unisa.diem.softeng.model.Docente;
import it.unisa.diem.softeng.model.Prenotazione;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.converter.LocalDateStringConverter;

/**
 * @brief Sezione Prenotazioni della finestra principale (IU4.1, IU4.2, IU3.2).
 *
 * Contiene la tabella delle prenotazioni con i filtri per aula e docente, i
 * comandi Nuova prenotazione e Cancella, e un riquadro per la ricerca delle
 * aule disponibili con il comando Prenota. I comandi di consultazione e
 * cancellazione li collega ControllerPrenotazioni, quelli di inserimento e
 * ricerca ControllerInserimento.
 */
public class VistaPrenotazioni extends BorderPane {

    /** Testo di aiuto dei campi orario (IU4.8). */
    public static final String FORMATO_ORARIO = "hh:mm";

    private static final double SPAZIO = 10;
    private static final double LARGHEZZA_RICERCA = 380;
    private static final String RICORRENTE = "Sì";
    private static final String TUTTE_LE_AULE = "Tutte le aule";
    private static final String TUTTI_I_DOCENTI = "Tutti i docenti";
    private static final String NESSUNA_PRENOTAZIONE = "Nessuna prenotazione da mostrare";
    private static final String NESSUNA_DISPONIBILE = "Nessuna aula da mostrare";
    private static final String TITOLO_RICERCA = "Aule disponibili";

    private final ComboBox<Aula> filtroAula = new ComboBox<>();
    private final ComboBox<Docente> filtroDocente = new ComboBox<>();
    private final Button pulsanteRimuoviFiltri = new Button("Rimuovi filtri");
    private final TableView<Prenotazione> tabella = new TableView<>();
    private final Button pulsanteNuova = new Button("Nuova prenotazione");
    private final Button pulsanteCancella = new Button("Cancella");

    private final DatePicker campoData = new DatePicker();
    private final TextField campoOraInizio = new TextField();
    private final TextField campoOraFine = new TextField();
    private final Button pulsanteCercaDisponibili = new Button("Cerca aule disponibili");
    private final TableView<Aula> tabellaDisponibili = new TableView<>();
    private final Button pulsantePrenota = new Button("Prenota");

    /**
     * @brief Crea la sezione con filtri, tabella delle prenotazioni e ricerca delle aule disponibili.
     *
     * Colonne della tabella: data, inizio, fine, aula, docente, tipo, denominazione, ricorrente.
     */
    public VistaPrenotazioni() {
        aggiungiColonna(tabella, "Data", p -> p.getData().format(Prenotazione.FORMATO_DATA));
        aggiungiColonna(tabella, "Inizio", p -> p.getOraInizio().format(Prenotazione.FORMATO_ORA));
        aggiungiColonna(tabella, "Fine", p -> p.getOraFine().format(Prenotazione.FORMATO_ORA));
        aggiungiColonna(tabella, "Aula", Prenotazione::getCodiceAula);
        aggiungiColonna(tabella, "Docente", Prenotazione::getEmailDocente);
        aggiungiColonna(tabella, "Tipo", Prenotazione::getTipo);
        aggiungiColonna(tabella, "Denominazione", Prenotazione::getDenominazione);
        aggiungiColonna(tabella, "Ricorrente", p -> p.isRicorrente() ? RICORRENTE : "");
        tabella.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabella.setPlaceholder(new Label(NESSUNA_PRENOTAZIONE));

        aggiungiColonna(tabellaDisponibili, "Codice", Aula::getCodice);
        aggiungiColonna(tabellaDisponibili, "Nome", Aula::getNome);
        aggiungiColonna(tabellaDisponibili, "Edificio", Aula::getEdificio);
        aggiungiColonna(tabellaDisponibili, "Piano", Aula::getPiano);
        aggiungiColonna(tabellaDisponibili, "Capienza", Aula::getCapienza);
        tabellaDisponibili.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabellaDisponibili.setPlaceholder(new Label(NESSUNA_DISPONIBILE));

        filtroAula.setPromptText(TUTTE_LE_AULE);
        filtroDocente.setPromptText(TUTTI_I_DOCENTI);
        campoData.setConverter(new LocalDateStringConverter(Prenotazione.FORMATO_DATA, Prenotazione.FORMATO_DATA));
        campoOraInizio.setPromptText(FORMATO_ORARIO);
        campoOraFine.setPromptText(FORMATO_ORARIO);

        HBox filtri = new HBox(SPAZIO, new Label("Aula"), filtroAula, new Label("Docente"), filtroDocente,
                pulsanteRimuoviFiltri);
        HBox comandi = new HBox(SPAZIO, pulsanteNuova, pulsanteCancella);

        GridPane campiRicerca = new GridPane();
        campiRicerca.setHgap(SPAZIO);
        campiRicerca.setVgap(SPAZIO);
        campiRicerca.addRow(0, new Label("Data"), campoData);
        campiRicerca.addRow(1, new Label("Ora di inizio"), campoOraInizio);
        campiRicerca.addRow(2, new Label("Ora di fine"), campoOraFine);
        Label titoloRicerca = new Label(TITOLO_RICERCA);
        titoloRicerca.getStyleClass().add(FinestraPrincipale.STILE_TITOLO);
        pulsanteNuova.getStyleClass().add(FinestraPrincipale.STILE_PRIMARIO);
        pulsanteCancella.getStyleClass().add(FinestraPrincipale.STILE_PERICOLO);
        VBox ricerca = new VBox(SPAZIO, titoloRicerca, campiRicerca, pulsanteCercaDisponibili,
                tabellaDisponibili, pulsantePrenota);
        ricerca.setPadding(new Insets(0, 0, 0, SPAZIO));
        ricerca.setPrefWidth(LARGHEZZA_RICERCA);

        setTop(filtri);
        setCenter(tabella);
        setBottom(comandi);
        setRight(ricerca);
        setPadding(new Insets(SPAZIO));
        BorderPane.setMargin(tabella, new Insets(SPAZIO, 0, SPAZIO, 0));
    }

    /** @brief Restituisce il filtro per aula (FI4.2). */
    public ComboBox<Aula> getFiltroAula() { return filtroAula; }

    /** @brief Restituisce il filtro per docente (FI4.3). */
    public ComboBox<Docente> getFiltroDocente() { return filtroDocente; }

    /** @brief Restituisce il comando per rimuovere i filtri. */
    public Button getPulsanteRimuoviFiltri() { return pulsanteRimuoviFiltri; }

    /** @brief Restituisce la tabella delle prenotazioni. */
    public TableView<Prenotazione> getTabella() { return tabella; }

    /** @brief Restituisce il comando Nuova prenotazione. */
    public Button getPulsanteNuova() { return pulsanteNuova; }

    /** @brief Restituisce il comando Cancella. */
    public Button getPulsanteCancella() { return pulsanteCancella; }

    /** @brief Restituisce il campo data della ricerca delle aule disponibili. */
    public DatePicker getCampoData() { return campoData; }

    /** @brief Restituisce il campo dell'ora di inizio della ricerca (formato hh:mm). */
    public TextField getCampoOraInizio() { return campoOraInizio; }

    /** @brief Restituisce il campo dell'ora di fine della ricerca (formato hh:mm). */
    public TextField getCampoOraFine() { return campoOraFine; }

    /** @brief Restituisce il comando che avvia la ricerca delle aule disponibili. */
    public Button getPulsanteCercaDisponibili() { return pulsanteCercaDisponibili; }

    /** @brief Restituisce la tabella delle aule disponibili. */
    public TableView<Aula> getTabellaDisponibili() { return tabellaDisponibili; }

    /** @brief Restituisce il comando Prenota per l'aula disponibile selezionata (FI3.7). */
    public Button getPulsantePrenota() { return pulsantePrenota; }

    // generico perché serve sia per la tabella delle prenotazioni sia per quella delle aule
    private static <T> void aggiungiColonna(TableView<T> tabella, String titolo, Function<T, Object> valore) {
        TableColumn<T, Object> colonna = new TableColumn<>(titolo);
        colonna.setCellValueFactory(cella -> new ReadOnlyObjectWrapper<>(valore.apply(cella.getValue())));
        tabella.getColumns().add(colonna);
    }
}
