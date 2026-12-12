package it.unisa.diem.softeng.ui;

import it.unisa.diem.softeng.eccezioni.DatiNonValidiException;
import it.unisa.diem.softeng.eccezioni.GestionePrenotazioniException;
import it.unisa.diem.softeng.model.Aula;
import it.unisa.diem.softeng.model.Prenotazione;
import it.unisa.diem.softeng.servizi.ServizioAule;
import it.unisa.diem.softeng.servizi.ServizioPrenotazioni;
import java.util.List;
import javafx.collections.FXCollections;

/**
 * @brief Collega la sezione Aule ai servizi (UC1.1–UC1.6).
 *
 * Legge i campi della vista, crea gli oggetti Aula, chiama il servizio e
 * mostra esiti ed errori con Dialoghi. Prima di cancellare chiede le
 * prenotazioni non concluse dell'aula: se non ce ne sono basta una conferma
 * semplice, altrimenti mostra la finestra della cascata (UC1.3, UC1.4).
 */
public class ControllerAule {

    private static final String AULA_INSERITA = "Aula inserita.";
    private static final String AULA_MODIFICATA = "Aula modificata.";
    private static final String AULA_CANCELLATA = "Aula cancellata.";
    private static final String NESSUNA_SELEZIONE = "Selezionare un'aula nella tabella.";
    private static final String DOMANDA_CANCELLA = "Cancellare l'aula?";
    private static final String INTESTAZIONE_CASCATA = "Cancellare l'aula %s?";
    private static final String DESCRIZIONE_AULA = "Codice: %s\nNome: %s\nEdificio: %s\nPiano: %d\nCapienza: %d";
    private static final String ERRORE_PIANO = "Il piano deve essere un numero intero.";
    private static final String ERRORE_CAPIENZA = "La capienza deve essere un numero intero maggiore di zero.";
    private static final String ERRORE_CAPIENZA_MINIMA = "La capienza minima deve essere un numero intero.";

    private final ServizioAule servizioAule;
    private final ServizioPrenotazioni servizioPrenotazioni;
    private final VistaAule vista;
    // true quando il modulo mostra un elemento esistente: Salva fa una modifica, non un inserimento
    private boolean inModifica;

    /**
     * @brief Crea il controller e collega le azioni ai comandi della vista.
     *
     * @param[in] servizioAule servizio dell'area Aule.
     * @param[in] servizioPrenotazioni servizio da cui leggere le prenotazioni non concluse.
     * @param[in] vista sezione Aule.
     *
     * @pre nessun parametro è null.
     */
    public ControllerAule(ServizioAule servizioAule, ServizioPrenotazioni servizioPrenotazioni, VistaAule vista) {
        this.servizioAule = servizioAule;
        this.servizioPrenotazioni = servizioPrenotazioni;
        this.vista = vista;
        initAzioni();
        aggiorna();
    }

    /** @brief Restituisce la vista gestita, da inserire nella finestra principale. */
    public VistaAule getVista() { return vista; }

    /**
     * @brief Ricarica la lista completa delle aule (UC1.5).
     */
    public void aggiorna() {
        vista.getTabella().setItems(FXCollections.observableArrayList(servizioAule.getAule()));
    }

    private void initAzioni() {
        vista.getPulsanteCerca().setOnAction(evento -> cerca());
        vista.getPulsanteListaCompleta().setOnAction(evento -> aggiorna());
        vista.getPulsanteNuova().setOnAction(evento -> nuova());
        vista.getPulsanteModifica().setOnAction(evento -> modifica());
        vista.getPulsanteCancella().setOnAction(evento -> cancella());
        vista.getPulsanteSalva().setOnAction(evento -> salva());
        vista.getPulsanteAnnulla().setOnAction(evento -> nuova());
    }

    private void cerca() {
        String valore = vista.getCampoRicerca().getText();
        try {
            List<Aula> trovate;
            switch (vista.getSceltaCriterio().getValue()) {
                case VistaAule.CRITERIO_CODICE:
                    trovate = servizioAule.cercaPerCodice(valore);
                    break;
                case VistaAule.CRITERIO_CAPIENZA:
                    trovate = servizioAule.cercaPerCapienzaMinima(leggiCapienzaMinima(valore));
                    break;
                default:
                    trovate = servizioAule.cercaPerNome(valore);
            }
            vista.getTabella().setItems(FXCollections.observableArrayList(trovate));
        } catch (DatiNonValidiException ex) {
            Dialoghi.errore(ex.getMessage());
        }
    }

    private void salva() {
        try {
            Aula aula = leggiModulo();
            if (inModifica) {
                servizioAule.modificaAula(aula);
                Dialoghi.informa(AULA_MODIFICATA);
            } else {
                servizioAule.inserisciAula(aula);
                Dialoghi.informa(AULA_INSERITA);
            }
            nuova();
            aggiorna();
        } catch (GestionePrenotazioniException ex) {
            // il modulo resta compilato, così l'Operatore corregge solo quello che è sbagliato (IU4.6)
            Dialoghi.errore(ex.getMessage());
        }
    }

    private void cancella() {
        Aula aula = vista.getTabella().getSelectionModel().getSelectedItem();
        if (aula == null) {
            Dialoghi.errore(NESSUNA_SELEZIONE);
            return;
        }
        List<Prenotazione> nonConcluse = servizioPrenotazioni.getNonConcluse(aula.getCodice(), null);
        boolean confermata;
        if (nonConcluse.isEmpty()) {
            confermata = Dialoghi.conferma(DOMANDA_CANCELLA + "\n\n" + descrivi(aula));
        } else {
            confermata = Dialoghi.confermaCascata(String.format(INTESTAZIONE_CASCATA, aula), nonConcluse);
        }
        if (!confermata) {
            return;
        }
        try {
            servizioAule.cancellaAula(aula.getCodice());
            Dialoghi.informa(AULA_CANCELLATA);
            nuova();
            aggiorna();
        } catch (GestionePrenotazioniException ex) {
            Dialoghi.errore(ex.getMessage());
        }
    }

    private void nuova() {
        inModifica = false;
        vista.compilaModulo(null);
    }

    private void modifica() {
        Aula aula = vista.getTabella().getSelectionModel().getSelectedItem();
        if (aula == null) {
            Dialoghi.errore(NESSUNA_SELEZIONE);
            return;
        }
        inModifica = true;
        vista.compilaModulo(aula);
    }

    // piano e capienza si controllano prima, perché il costruttore di Aula riceve già degli int
    private Aula leggiModulo() throws DatiNonValidiException {
        StringBuilder errori = new StringBuilder();
        Integer piano = leggiIntero(vista.getCampoPiano().getText(), ERRORE_PIANO, errori);
        Integer capienza = leggiIntero(vista.getCampoCapienza().getText(), ERRORE_CAPIENZA, errori);
        if (errori.length() > 0) {
            throw new DatiNonValidiException(errori.toString().trim());
        }
        return new Aula(vista.getCampoCodice().getText(), vista.getCampoNome().getText(),
                vista.getCampoEdificio().getText(), piano, capienza);
    }

    private Integer leggiIntero(String testo, String errore, StringBuilder errori) {
        try {
            return Integer.valueOf(testo.trim());
        } catch (NumberFormatException ex) {
            errori.append(errore).append('\n');
            return null;
        }
    }

    private int leggiCapienzaMinima(String testo) throws DatiNonValidiException {
        try {
            return Integer.parseInt(testo.trim());
        } catch (NumberFormatException ex) {
            throw new DatiNonValidiException(ERRORE_CAPIENZA_MINIMA);
        }
    }

    private String descrivi(Aula aula) {
        return String.format(DESCRIZIONE_AULA, aula.getCodice(), aula.getNome(), aula.getEdificio(),
                aula.getPiano(), aula.getCapienza());
    }
}
