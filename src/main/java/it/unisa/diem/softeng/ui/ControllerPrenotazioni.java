package it.unisa.diem.softeng.ui;

import it.unisa.diem.softeng.eccezioni.ArchivioException;
import it.unisa.diem.softeng.eccezioni.DatiNonValidiException;
import it.unisa.diem.softeng.eccezioni.GestionePrenotazioniException;
import it.unisa.diem.softeng.model.Aula;
import it.unisa.diem.softeng.model.Docente;
import it.unisa.diem.softeng.model.Prenotazione;
import it.unisa.diem.softeng.servizi.ServizioAule;
import it.unisa.diem.softeng.servizi.ServizioDocenti;
import it.unisa.diem.softeng.servizi.ServizioPrenotazioni;
import java.util.List;

/**
 * @brief Collega la consultazione e la cancellazione delle prenotazioni ai servizi (UC4.1–UC4.3).
 *
 * Applica i filtri per aula e docente, e per cancellare un'occorrenza chiede
 * se cancellare solo quella o anche le successive (IU4.5). I servizi di aule
 * e docenti servono a riempire gli elenchi dei filtri.
 */
public class ControllerPrenotazioni {

    private static final String NESSUNA_SELEZIONE = "Selezionare una prenotazione nella tabella.";
    private static final String DOMANDA_CANCELLA = "Cancellare la prenotazione?";
    private static final String DOMANDA_OCCORRENZA = "La prenotazione fa parte di una serie. Cosa vuoi cancellare?";
    private static final String SOLO_QUESTA = "Solo questa occorrenza";
    private static final String ANCHE_SUCCESSIVE = "Questa e tutte le successive";
    private static final String ANNULLA = "Annulla";
    private static final String PRENOTAZIONE_CANCELLATA = "Prenotazione cancellata.";
    private static final String OCCORRENZE_CANCELLATE = "Occorrenze cancellate: %d.";

    private final ServizioPrenotazioni servizioPrenotazioni;
    private final ServizioAule servizioAule;
    private final ServizioDocenti servizioDocenti;
    private final VistaPrenotazioni vista;

    /**
     * @brief Crea il controller e collega le azioni di filtro e cancellazione.
     *
     * @param[in] servizioPrenotazioni servizio delle prenotazioni.
     * @param[in] servizioAule servizio da cui leggere le aule per il filtro.
     * @param[in] servizioDocenti servizio da cui leggere i docenti per il filtro.
     * @param[in] vista sezione Prenotazioni.
     *
     * @pre nessun parametro è null.
     */
    public ControllerPrenotazioni(ServizioPrenotazioni servizioPrenotazioni, ServizioAule servizioAule,
            ServizioDocenti servizioDocenti, VistaPrenotazioni vista) {
        this.servizioPrenotazioni = servizioPrenotazioni;
        this.servizioAule = servizioAule;
        this.servizioDocenti = servizioDocenti;
        this.vista = vista;
        initAzioni();
        aggiorna();
    }

    /** @brief Restituisce la vista gestita, da inserire nella finestra principale. */
    public VistaPrenotazioni getVista() { return vista; }

    /**
     * @brief Ricarica gli elenchi dei filtri e la tabella, mantenendo i filtri scelti (UC4.1).
     *
     * Si chiama anche dopo un inserimento e quando si torna alla sezione, così
     * compaiono le modifiche fatte da Aule o Docenti (es. una cascata).
     */
    public void aggiorna() {
        Aula aulaScelta = vista.getFiltroAula().getValue();
        Docente docenteScelto = vista.getFiltroDocente().getValue();
        List<Aula> aule = servizioAule.getAule();
        List<Docente> docenti = servizioDocenti.getDocenti();
        vista.getFiltroAula().getItems().setAll(aule);
        vista.getFiltroDocente().getItems().setAll(docenti);
        // un filtro resta solo se l'aula o il docente esistono ancora (potrebbero essere stati cancellati)
        vista.getFiltroAula().setValue(aule.contains(aulaScelta) ? aulaScelta : null);
        vista.getFiltroDocente().setValue(docenti.contains(docenteScelto) ? docenteScelto : null);
        aggiornaTabella();
    }

    private void initAzioni() {
        vista.getFiltroAula().setOnAction(evento -> aggiornaTabella());
        vista.getFiltroDocente().setOnAction(evento -> aggiornaTabella());
        vista.getPulsanteRimuoviFiltri().setOnAction(evento -> rimuoviFiltri());
        vista.getPulsanteCancella().setOnAction(evento -> cancella());
    }

    private void rimuoviFiltri() {
        vista.getFiltroAula().setValue(null);
        vista.getFiltroDocente().setValue(null);
        aggiornaTabella();
    }

    private void cancella() {
        Prenotazione prenotazione = vista.getTabella().getSelectionModel().getSelectedItem();
        if (prenotazione == null) {
            Dialoghi.errore(NESSUNA_SELEZIONE);
            return;
        }
        try {
            if (prenotazione.isRicorrente()) {
                cancellaOccorrenza(prenotazione);
            } else if (Dialoghi.conferma(DOMANDA_CANCELLA + "\n\n" + prenotazione)) {
                servizioPrenotazioni.cancellaPrenotazione(prenotazione);
                Dialoghi.informa(PRENOTAZIONE_CANCELLATA);
            }
        } catch (GestionePrenotazioniException ex) {
            Dialoghi.errore(ex.getMessage());
        }
        aggiornaTabella();
    }

    private void aggiornaTabella() {
        Aula aula = vista.getFiltroAula().getValue();
        Docente docente = vista.getFiltroDocente().getValue();
        String codiceAula = aula == null ? null : aula.getCodice();
        String emailDocente = docente == null ? null : docente.getEmail();
        vista.getTabella().getItems().setAll(servizioPrenotazioni.getPrenotazioni(codiceAula, emailDocente));
    }

    // IU4.5: per un'occorrenza si sceglie se cancellare solo quella o anche le successive
    private void cancellaOccorrenza(Prenotazione occorrenza) throws DatiNonValidiException, ArchivioException {
        int scelta = Dialoghi.scegli(DOMANDA_OCCORRENZA, occorrenza.toString(), SOLO_QUESTA, ANCHE_SUCCESSIVE, ANNULLA);
        if (scelta == 0) {
            servizioPrenotazioni.cancellaPrenotazione(occorrenza);
            Dialoghi.informa(PRENOTAZIONE_CANCELLATA);
        } else if (scelta == 1) {
            int cancellate = servizioPrenotazioni.cancellaOccorrenzeSuccessive(occorrenza);
            Dialoghi.informa(String.format(OCCORRENZE_CANCELLATE, cancellate));
        }
    }
}
