package it.unisa.diem.softeng.ui;

import it.unisa.diem.softeng.model.Docente;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * @brief Sezione Docenti della finestra principale (IU2.1, IU2.2).
 *
 * Stessa disposizione della sezione Aule: tabella, ricerca e modulo per
 * inserimento e modifica. Le azioni le collega ControllerDocenti.
 */
public class VistaDocenti extends BorderPane {

    /** Criterio di ricerca per cognome (FI2.6). */
    public static final String CRITERIO_COGNOME = "Cognome";
    /** Criterio di ricerca per e-mail (FI2.7). */
    public static final String CRITERIO_EMAIL = "E-mail";

    private static final double SPAZIO = 10;
    private static final String NESSUN_DOCENTE = "Nessun docente da mostrare";
    private static final String TITOLO_NUOVO = "Nuovo docente";
    private static final String TITOLO_MODIFICA = "Modifica docente %s";

    private final TableView<Docente> tabella = new TableView<>();
    private final ComboBox<String> sceltaCriterio = new ComboBox<>();
    private final TextField campoRicerca = new TextField();
    private final Button pulsanteCerca = new Button("Cerca");
    private final Button pulsanteListaCompleta = new Button("Lista completa");
    private final Button pulsanteNuovo = new Button("Nuovo docente");
    private final Button pulsanteModifica = new Button("Modifica");
    private final Button pulsanteCancella = new Button("Cancella");

    private final TextField campoEmail = new TextField();
    private final TextField campoNome = new TextField();
    private final TextField campoCognome = new TextField();
    private final Button pulsanteSalva = new Button("Salva");
    private final Button pulsanteAnnulla = new Button("Annulla");
    private final Label titoloModulo = new Label();

    /**
     * @brief Crea la sezione con tabella (cognome, nome, e-mail), ricerca, comandi e modulo.
     */
    public VistaDocenti() {
        aggiungiColonna("Cognome", Docente::getCognome);
        aggiungiColonna("Nome", Docente::getNome);
        aggiungiColonna("E-mail", Docente::getEmail);
        tabella.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabella.setPlaceholder(new Label(NESSUN_DOCENTE));

        sceltaCriterio.getItems().addAll(CRITERIO_COGNOME, CRITERIO_EMAIL);
        sceltaCriterio.setValue(CRITERIO_COGNOME);
        HBox ricerca = new HBox(SPAZIO, new Label("Cerca per"), sceltaCriterio, campoRicerca, pulsanteCerca,
                pulsanteListaCompleta);
        HBox comandi = new HBox(SPAZIO, pulsanteNuovo, pulsanteModifica, pulsanteCancella);

        GridPane campi = new GridPane();
        campi.setHgap(SPAZIO);
        campi.setVgap(SPAZIO);
        campi.addRow(0, new Label("E-mail"), campoEmail);
        campi.addRow(1, new Label("Nome"), campoNome);
        campi.addRow(2, new Label("Cognome"), campoCognome);
        campoEmail.setPromptText("nome" + Docente.DOMINIO_EMAIL);
        VBox modulo = new VBox(SPAZIO, titoloModulo, campi,
                new HBox(SPAZIO, pulsanteSalva, pulsanteAnnulla));
        modulo.setPadding(new Insets(0, 0, 0, SPAZIO));

        titoloModulo.getStyleClass().add(FinestraPrincipale.STILE_TITOLO);
        pulsanteSalva.getStyleClass().add(FinestraPrincipale.STILE_PRIMARIO);
        pulsanteCancella.getStyleClass().add(FinestraPrincipale.STILE_PERICOLO);

        setTop(ricerca);
        setCenter(tabella);
        setBottom(comandi);
        setRight(modulo);
        setPadding(new Insets(SPAZIO));
        BorderPane.setMargin(tabella, new Insets(SPAZIO, 0, SPAZIO, 0));
        compilaModulo(null);
    }

    /**
     * @brief Riempie il modulo con i dati di un docente da modificare, oppure lo svuota per un nuovo docente.
     *
     * In modifica l'e-mail è visibile ma non modificabile (IU2.2). Il titolo del
     * modulo dice quale delle due operazioni è in corso.
     *
     * @param[in] docente docente da modificare, oppure null per un nuovo docente.
     */
    public void compilaModulo(Docente docente) {
        boolean nuovo = docente == null;
        campoEmail.setText(nuovo ? "" : docente.getEmail());
        campoNome.setText(nuovo ? "" : docente.getNome());
        campoCognome.setText(nuovo ? "" : docente.getCognome());
        // l'e-mail è la chiave: in modifica si vede ma non si cambia (ED2.2)
        campoEmail.setDisable(!nuovo);
        titoloModulo.setText(nuovo ? TITOLO_NUOVO : String.format(TITOLO_MODIFICA, docente.getEmail()));
        // il cursore va sul primo campo da compilare, così il comando ha un effetto visibile
        (nuovo ? campoEmail : campoNome).requestFocus();
    }

    /** @brief Restituisce la tabella dei docenti. */
    public TableView<Docente> getTabella() { return tabella; }

    /** @brief Restituisce la scelta del criterio di ricerca. */
    public ComboBox<String> getSceltaCriterio() { return sceltaCriterio; }

    /** @brief Restituisce il campo con il valore da cercare. */
    public TextField getCampoRicerca() { return campoRicerca; }

    /** @brief Restituisce il comando Cerca. */
    public Button getPulsanteCerca() { return pulsanteCerca; }

    /** @brief Restituisce il comando per tornare alla lista completa. */
    public Button getPulsanteListaCompleta() { return pulsanteListaCompleta; }

    /** @brief Restituisce il comando Nuovo docente. */
    public Button getPulsanteNuovo() { return pulsanteNuovo; }

    /** @brief Restituisce il comando Modifica. */
    public Button getPulsanteModifica() { return pulsanteModifica; }

    /** @brief Restituisce il comando Cancella. */
    public Button getPulsanteCancella() { return pulsanteCancella; }

    /** @brief Restituisce il campo dell'e-mail nel modulo. */
    public TextField getCampoEmail() { return campoEmail; }

    /** @brief Restituisce il campo del nome nel modulo. */
    public TextField getCampoNome() { return campoNome; }

    /** @brief Restituisce il campo del cognome nel modulo. */
    public TextField getCampoCognome() { return campoCognome; }

    /** @brief Restituisce il comando Salva del modulo. */
    public Button getPulsanteSalva() { return pulsanteSalva; }

    /** @brief Restituisce il comando Annulla del modulo. */
    public Button getPulsanteAnnulla() { return pulsanteAnnulla; }

    private void aggiungiColonna(String titolo, Function<Docente, Object> valore) {
        TableColumn<Docente, Object> colonna = new TableColumn<>(titolo);
        colonna.setCellValueFactory(cella -> new ReadOnlyObjectWrapper<>(valore.apply(cella.getValue())));
        tabella.getColumns().add(colonna);
    }
}
