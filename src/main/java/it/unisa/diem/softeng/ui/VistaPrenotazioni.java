package it.unisa.diem.softeng.ui;

import it.unisa.diem.softeng.model.Aula;
import it.unisa.diem.softeng.model.Docente;
import it.unisa.diem.softeng.model.Prenotazione;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;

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
     * @brief Crea la sezione con filtri, tabella (data, inizio, fine, aula, docente, tipo, denominazione, ricorrente) e ricerca delle aule disponibili.
     */
    public VistaPrenotazioni() {
        throw new UnsupportedOperationException();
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
}
