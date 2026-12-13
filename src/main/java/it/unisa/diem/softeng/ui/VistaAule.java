package it.unisa.diem.softeng.ui;

import it.unisa.diem.softeng.model.Aula;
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
 * @brief Sezione Aule della finestra principale (IU1.1, IU1.2).
 *
 * Al centro la tabella, sopra l'area di ricerca, a destra il modulo usato sia
 * per l'inserimento sia per la modifica. Costruisce solo i controlli e li
 * espone con i getter: le azioni le collega ControllerAule (MVC).
 */
public class VistaAule extends BorderPane {

    /** Criterio di ricerca per nome (FI1.6). */
    public static final String CRITERIO_NOME = "Nome";
    /** Criterio di ricerca per codice (FI1.7). */
    public static final String CRITERIO_CODICE = "Codice";
    /** Criterio di ricerca per capienza minima (FI1.8). */
    public static final String CRITERIO_CAPIENZA = "Capienza minima";

    private static final double SPAZIO = 10;
    private static final String NESSUNA_AULA = "Nessuna aula da mostrare";
    private static final String TITOLO_NUOVA = "Nuova aula";
    private static final String TITOLO_MODIFICA = "Modifica aula %s";

    private final TableView<Aula> tabella = new TableView<>();
    private final ComboBox<String> sceltaCriterio = new ComboBox<>();
    private final TextField campoRicerca = new TextField();
    private final Button pulsanteCerca = new Button("Cerca");
    private final Button pulsanteListaCompleta = new Button("Lista completa");
    private final Button pulsanteNuova = new Button("Nuova aula");
    private final Button pulsanteModifica = new Button("Modifica");
    private final Button pulsanteCancella = new Button("Cancella");

    private final TextField campoCodice = new TextField();
    private final TextField campoNome = new TextField();
    private final TextField campoEdificio = new TextField();
    private final TextField campoPiano = new TextField();
    private final TextField campoCapienza = new TextField();
    private final Button pulsanteSalva = new Button("Salva");
    private final Button pulsanteAnnulla = new Button("Annulla");
    private final Label titoloModulo = new Label();

    /**
     * @brief Crea la sezione con tabella (codice, nome, edificio, piano, capienza), ricerca, comandi e modulo.
     */
    public VistaAule() {
        aggiungiColonna("Codice", Aula::getCodice);
        aggiungiColonna("Nome", Aula::getNome);
        aggiungiColonna("Edificio", Aula::getEdificio);
        aggiungiColonna("Piano", Aula::getPiano);
        aggiungiColonna("Capienza", Aula::getCapienza);
        tabella.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabella.setPlaceholder(new Label(NESSUNA_AULA));

        sceltaCriterio.getItems().addAll(CRITERIO_NOME, CRITERIO_CODICE, CRITERIO_CAPIENZA);
        sceltaCriterio.setValue(CRITERIO_NOME);
        HBox ricerca = new HBox(SPAZIO, new Label("Cerca per"), sceltaCriterio, campoRicerca, pulsanteCerca,
                pulsanteListaCompleta);
        HBox comandi = new HBox(SPAZIO, pulsanteNuova, pulsanteModifica, pulsanteCancella);

        GridPane campi = new GridPane();
        campi.setHgap(SPAZIO);
        campi.setVgap(SPAZIO);
        campi.addRow(0, new Label("Codice"), campoCodice);
        campi.addRow(1, new Label("Nome"), campoNome);
        campi.addRow(2, new Label("Edificio"), campoEdificio);
        campi.addRow(3, new Label("Piano"), campoPiano);
        campi.addRow(4, new Label("Capienza"), campoCapienza);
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
     * @brief Riempie il modulo con i dati di un'aula da modificare, oppure lo svuota per una nuova aula.
     *
     * In modifica il codice è visibile ma non modificabile (IU1.2). Il titolo del
     * modulo dice quale delle due operazioni è in corso.
     *
     * @param[in] aula aula da modificare, oppure null per una nuova aula.
     */
    public void compilaModulo(Aula aula) {
        boolean nuova = aula == null;
        campoCodice.setText(nuova ? "" : aula.getCodice());
        campoNome.setText(nuova ? "" : aula.getNome());
        campoEdificio.setText(nuova ? "" : aula.getEdificio());
        campoPiano.setText(nuova ? "" : String.valueOf(aula.getPiano()));
        campoCapienza.setText(nuova ? "" : String.valueOf(aula.getCapienza()));
        // il codice è la chiave: in modifica si vede ma non si cambia (ED1.2)
        campoCodice.setDisable(!nuova);
        titoloModulo.setText(nuova ? TITOLO_NUOVA : String.format(TITOLO_MODIFICA, aula.getCodice()));
        // il cursore va sul primo campo da compilare, così il comando ha un effetto visibile
        (nuova ? campoCodice : campoNome).requestFocus();
    }

    /** @brief Restituisce la tabella delle aule. */
    public TableView<Aula> getTabella() { return tabella; }

    /** @brief Restituisce la scelta del criterio di ricerca. */
    public ComboBox<String> getSceltaCriterio() { return sceltaCriterio; }

    /** @brief Restituisce il campo con il valore da cercare. */
    public TextField getCampoRicerca() { return campoRicerca; }

    /** @brief Restituisce il comando Cerca. */
    public Button getPulsanteCerca() { return pulsanteCerca; }

    /** @brief Restituisce il comando per tornare alla lista completa. */
    public Button getPulsanteListaCompleta() { return pulsanteListaCompleta; }

    /** @brief Restituisce il comando Nuova aula. */
    public Button getPulsanteNuova() { return pulsanteNuova; }

    /** @brief Restituisce il comando Modifica. */
    public Button getPulsanteModifica() { return pulsanteModifica; }

    /** @brief Restituisce il comando Cancella. */
    public Button getPulsanteCancella() { return pulsanteCancella; }

    /** @brief Restituisce il campo del codice nel modulo. */
    public TextField getCampoCodice() { return campoCodice; }

    /** @brief Restituisce il campo del nome nel modulo. */
    public TextField getCampoNome() { return campoNome; }

    /** @brief Restituisce il campo dell'edificio nel modulo. */
    public TextField getCampoEdificio() { return campoEdificio; }

    /** @brief Restituisce il campo del piano nel modulo. */
    public TextField getCampoPiano() { return campoPiano; }

    /** @brief Restituisce il campo della capienza nel modulo. */
    public TextField getCampoCapienza() { return campoCapienza; }

    /** @brief Restituisce il comando Salva del modulo. */
    public Button getPulsanteSalva() { return pulsanteSalva; }

    /** @brief Restituisce il comando Annulla del modulo. */
    public Button getPulsanteAnnulla() { return pulsanteAnnulla; }

    private void aggiungiColonna(String titolo, Function<Aula, Object> valore) {
        TableColumn<Aula, Object> colonna = new TableColumn<>(titolo);
        colonna.setCellValueFactory(cella -> new ReadOnlyObjectWrapper<>(valore.apply(cella.getValue())));
        tabella.getColumns().add(colonna);
    }
}
