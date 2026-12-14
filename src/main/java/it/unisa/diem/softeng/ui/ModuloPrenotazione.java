package it.unisa.diem.softeng.ui;

import it.unisa.diem.softeng.model.Aula;
import it.unisa.diem.softeng.model.Docente;
import it.unisa.diem.softeng.model.Prenotazione;
import it.unisa.diem.softeng.model.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.converter.LocalDateStringConverter;

/**
 * @brief Finestra per inserire una prenotazione singola o ricorrente (IU3.1).
 *
 * Aula, docente e tipo si scelgono da elenchi, la data da un calendario. La
 * data di termine è abilitata solo se è spuntata "Ricorrenza settimanale"
 * (con un binding). Come le altre viste, espone i controlli e non contiene
 * logica: il salvataggio lo gestisce ControllerInserimento.
 */
public class ModuloPrenotazione extends Stage {

    private static final String TITOLO = "Nuova prenotazione";
    private static final double SPAZIO = 10;

    private final ComboBox<Aula> sceltaAula = new ComboBox<>();
    private final ComboBox<Docente> sceltaDocente = new ComboBox<>();
    private final ComboBox<TipoAttivita> sceltaTipo = new ComboBox<>();
    private final TextField campoDenominazione = new TextField();
    private final DatePicker campoData = new DatePicker();
    private final TextField campoOraInizio = new TextField();
    private final TextField campoOraFine = new TextField();
    private final CheckBox sceltaRicorrente = new CheckBox("Ricorrenza settimanale");
    private final DatePicker campoDataTermine = new DatePicker();
    private final Button pulsanteSalva = new Button("Salva");
    private final Button pulsanteAnnulla = new Button("Annulla");

    /**
     * @brief Crea la finestra con gli elenchi di aule e docenti registrati.
     *
     * @param[in] aule aule tra cui scegliere.
     * @param[in] docenti docenti tra cui scegliere.
     */
    public ModuloPrenotazione(List<Aula> aule, List<Docente> docenti) {
        sceltaAula.getItems().setAll(aule);
        sceltaDocente.getItems().setAll(docenti);
        sceltaTipo.getItems().setAll(TipoAttivita.values());
        campoData.setConverter(new LocalDateStringConverter(Prenotazione.FORMATO_DATA, Prenotazione.FORMATO_DATA));
        campoDataTermine.setConverter(new LocalDateStringConverter(Prenotazione.FORMATO_DATA,
                Prenotazione.FORMATO_DATA));
        campoOraInizio.setPromptText(VistaPrenotazioni.FORMATO_ORARIO);
        campoOraFine.setPromptText(VistaPrenotazioni.FORMATO_ORARIO);
        // la data di termine serve solo per una serie (IU3.1)
        campoDataTermine.disableProperty().bind(sceltaRicorrente.selectedProperty().not());

        GridPane campi = new GridPane();
        campi.setHgap(SPAZIO);
        campi.setVgap(SPAZIO);
        campi.addRow(0, new Label("Aula"), sceltaAula);
        campi.addRow(1, new Label("Docente"), sceltaDocente);
        campi.addRow(2, new Label("Tipo di attività"), sceltaTipo);
        campi.addRow(3, new Label("Denominazione"), campoDenominazione);
        campi.addRow(4, new Label("Data"), campoData);
        campi.addRow(5, new Label("Ora di inizio"), campoOraInizio);
        campi.addRow(6, new Label("Ora di fine"), campoOraFine);
        campi.addRow(7, new Label(""), sceltaRicorrente);
        campi.addRow(8, new Label("Data di termine"), campoDataTermine);

        VBox contenuto = new VBox(SPAZIO, campi, new HBox(SPAZIO, pulsanteSalva, pulsanteAnnulla));
        contenuto.setPadding(new Insets(SPAZIO));
        setTitle(TITOLO);
        initModality(Modality.APPLICATION_MODAL);
        pulsanteSalva.getStyleClass().add(FinestraPrincipale.STILE_PRIMARIO);
        Scene scena = new Scene(contenuto);
        scena.getStylesheets().add(FinestraPrincipale.FOGLIO_STILE);
        setScene(scena);
        // JavaFX calcola l'altezza prima di applicare il foglio di stile: senza questa riga i pulsanti sono tagliati
        setOnShown(evento -> sizeToScene());
    }

    /**
     * @brief Compila aula, data e orari, quando si prenota dai risultati della ricerca (FI3.7).
     *
     * @param[in] aula aula scelta.
     * @param[in] data data della ricerca.
     * @param[in] oraInizio ora di inizio della ricerca.
     * @param[in] oraFine ora di fine della ricerca.
     */
    public void precompila(Aula aula, LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        sceltaAula.setValue(aula);
        campoData.setValue(data);
        campoOraInizio.setText(oraInizio.format(Prenotazione.FORMATO_ORA));
        campoOraFine.setText(oraFine.format(Prenotazione.FORMATO_ORA));
    }

    /** @brief Restituisce l'elenco delle aule. */
    public ComboBox<Aula> getSceltaAula() { return sceltaAula; }

    /** @brief Restituisce l'elenco dei docenti. */
    public ComboBox<Docente> getSceltaDocente() { return sceltaDocente; }

    /** @brief Restituisce l'elenco dei tipi di attività. */
    public ComboBox<TipoAttivita> getSceltaTipo() { return sceltaTipo; }

    /** @brief Restituisce il campo della denominazione. */
    public TextField getCampoDenominazione() { return campoDenominazione; }

    /** @brief Restituisce il calendario della data. */
    public DatePicker getCampoData() { return campoData; }

    /** @brief Restituisce il campo dell'ora di inizio (formato hh:mm). */
    public TextField getCampoOraInizio() { return campoOraInizio; }

    /** @brief Restituisce il campo dell'ora di fine (formato hh:mm). */
    public TextField getCampoOraFine() { return campoOraFine; }

    /** @brief Restituisce l'opzione Ricorrenza settimanale. */
    public CheckBox getSceltaRicorrente() { return sceltaRicorrente; }

    /** @brief Restituisce il calendario della data di termine. */
    public DatePicker getCampoDataTermine() { return campoDataTermine; }

    /** @brief Restituisce il comando Salva. */
    public Button getPulsanteSalva() { return pulsanteSalva; }

    /** @brief Restituisce il comando Annulla. */
    public Button getPulsanteAnnulla() { return pulsanteAnnulla; }
}
