package it.unisa.diem.softeng.ui;

import it.unisa.diem.softeng.model.Aula;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;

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

    /**
     * @brief Crea la sezione con tabella (codice, nome, edificio, piano, capienza), ricerca, comandi e modulo.
     */
    public VistaAule() {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Riempie il modulo con i dati di un'aula da modificare, oppure lo svuota per una nuova aula.
     *
     * In modifica il codice è visibile ma non modificabile (IU1.2).
     *
     * @param[in] aula aula da modificare, oppure null per una nuova aula.
     */
    public void compilaModulo(Aula aula) {
        throw new UnsupportedOperationException();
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
}
