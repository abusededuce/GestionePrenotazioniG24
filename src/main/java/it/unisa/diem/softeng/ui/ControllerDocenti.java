package it.unisa.diem.softeng.ui;

import it.unisa.diem.softeng.eccezioni.DatiNonValidiException;
import it.unisa.diem.softeng.eccezioni.GestionePrenotazioniException;
import it.unisa.diem.softeng.model.Docente;
import it.unisa.diem.softeng.model.Prenotazione;
import it.unisa.diem.softeng.servizi.ServizioDocenti;
import it.unisa.diem.softeng.servizi.ServizioPrenotazioni;
import java.util.List;
import javafx.collections.FXCollections;

/**
 * @brief Collega la sezione Docenti ai servizi (UC2.1–UC2.5).
 *
 * Funziona come ControllerAule: crea gli oggetti Docente dai campi del modulo,
 * chiama il servizio, e prima di cancellare sceglie tra conferma semplice e
 * finestra della cascata in base alle prenotazioni non concluse (UC2.3, UC1.4).
 */
public class ControllerDocenti {

    private static final String DOCENTE_INSERITO = "Docente inserito.";
    private static final String DOCENTE_MODIFICATO = "Docente modificato.";
    private static final String DOCENTE_CANCELLATO = "Docente cancellato.";
    private static final String NESSUNA_SELEZIONE = "Selezionare un docente nella tabella.";
    private static final String DOMANDA_CANCELLA = "Cancellare il docente?";
    private static final String INTESTAZIONE_CASCATA = "Cancellare il docente %s?";
    private static final String DESCRIZIONE_DOCENTE = "Cognome: %s\nNome: %s\nE-mail: %s";

    private final ServizioDocenti servizioDocenti;
    private final ServizioPrenotazioni servizioPrenotazioni;
    private final VistaDocenti vista;
    private boolean inModifica;

    /**
     * @brief Crea il controller e collega le azioni ai comandi della vista.
     *
     * @param[in] servizioDocenti servizio dell'area Docenti.
     * @param[in] servizioPrenotazioni servizio da cui leggere le prenotazioni non concluse.
     * @param[in] vista sezione Docenti.
     *
     * @pre nessun parametro è null.
     */
    public ControllerDocenti(ServizioDocenti servizioDocenti, ServizioPrenotazioni servizioPrenotazioni,
            VistaDocenti vista) {
        this.servizioDocenti = servizioDocenti;
        this.servizioPrenotazioni = servizioPrenotazioni;
        this.vista = vista;
        initAzioni();
        aggiorna();
    }

    /** @brief Restituisce la vista gestita, da inserire nella finestra principale. */
    public VistaDocenti getVista() { return vista; }

    /**
     * @brief Ricarica la lista completa dei docenti (UC2.4).
     */
    public void aggiorna() {
        vista.getTabella().setItems(FXCollections.observableArrayList(servizioDocenti.getDocenti()));
    }

    private void initAzioni() {
        vista.getPulsanteCerca().setOnAction(evento -> cerca());
        vista.getPulsanteListaCompleta().setOnAction(evento -> aggiorna());
        vista.getPulsanteNuovo().setOnAction(evento -> nuovo());
        vista.getPulsanteModifica().setOnAction(evento -> modifica());
        vista.getPulsanteCancella().setOnAction(evento -> cancella());
        vista.getPulsanteSalva().setOnAction(evento -> salva());
        vista.getPulsanteAnnulla().setOnAction(evento -> nuovo());
    }

    private void cerca() {
        String valore = vista.getCampoRicerca().getText();
        try {
            List<Docente> trovati;
            if (VistaDocenti.CRITERIO_EMAIL.equals(vista.getSceltaCriterio().getValue())) {
                trovati = servizioDocenti.cercaPerEmail(valore);
            } else {
                trovati = servizioDocenti.cercaPerCognome(valore);
            }
            vista.getTabella().setItems(FXCollections.observableArrayList(trovati));
        } catch (DatiNonValidiException ex) {
            Dialoghi.errore(ex.getMessage());
        }
    }

    private void salva() {
        try {
            Docente docente = new Docente(vista.getCampoEmail().getText(), vista.getCampoNome().getText(),
                    vista.getCampoCognome().getText());
            if (inModifica) {
                servizioDocenti.modificaDocente(docente);
                Dialoghi.informa(DOCENTE_MODIFICATO);
            } else {
                servizioDocenti.inserisciDocente(docente);
                Dialoghi.informa(DOCENTE_INSERITO);
            }
            nuovo();
            aggiorna();
        } catch (GestionePrenotazioniException ex) {
            // il modulo resta compilato (IU4.6)
            Dialoghi.errore(ex.getMessage());
        }
    }

    private void cancella() {
        Docente docente = vista.getTabella().getSelectionModel().getSelectedItem();
        if (docente == null) {
            Dialoghi.errore(NESSUNA_SELEZIONE);
            return;
        }
        List<Prenotazione> nonConcluse = servizioPrenotazioni.getNonConcluse(null, docente.getEmail());
        boolean confermata;
        if (nonConcluse.isEmpty()) {
            confermata = Dialoghi.conferma(DOMANDA_CANCELLA + "\n\n" + descrivi(docente));
        } else {
            confermata = Dialoghi.confermaCascata(String.format(INTESTAZIONE_CASCATA, docente), nonConcluse);
        }
        if (!confermata) {
            return;
        }
        try {
            servizioDocenti.cancellaDocente(docente.getEmail());
            Dialoghi.informa(DOCENTE_CANCELLATO);
            nuovo();
            aggiorna();
        } catch (GestionePrenotazioniException ex) {
            Dialoghi.errore(ex.getMessage());
        }
    }

    private void nuovo() {
        inModifica = false;
        vista.compilaModulo(null);
    }

    private void modifica() {
        Docente docente = vista.getTabella().getSelectionModel().getSelectedItem();
        if (docente == null) {
            Dialoghi.errore(NESSUNA_SELEZIONE);
            return;
        }
        inModifica = true;
        vista.compilaModulo(docente);
    }

    private String descrivi(Docente docente) {
        return String.format(DESCRIZIONE_DOCENTE, docente.getCognome(), docente.getNome(), docente.getEmail());
    }
}
