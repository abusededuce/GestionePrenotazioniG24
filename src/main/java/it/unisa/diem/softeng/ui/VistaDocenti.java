package it.unisa.diem.softeng.ui;

import it.unisa.diem.softeng.model.Docente;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;

/**
 * @brief Sezione Docenti della finestra principale (IU2.1, IU2.2).
 *
 * Stessa disposizione della sezione Aule: tabella, ricerca e modulo per
 * inserimento e modifica. Le azioni le collega ControllerDocenti.
 */
public class VistaDocenti extends BorderPane {

    public static final String CRITERIO_COGNOME = "Cognome";
    public static final String CRITERIO_EMAIL = "E-mail";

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

    /**
     * @brief Crea la sezione con tabella (cognome, nome, e-mail), ricerca, comandi e modulo.
     */
    public VistaDocenti() {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Riempie il modulo con i dati di un docente da modificare, oppure lo svuota per un nuovo docente.
     *
     * In modifica l'e-mail è visibile ma non modificabile (IU2.2).
     *
     * @param[in] docente docente da modificare, oppure null per un nuovo docente.
     */
    public void compilaModulo(Docente docente) {
        throw new UnsupportedOperationException();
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
}
