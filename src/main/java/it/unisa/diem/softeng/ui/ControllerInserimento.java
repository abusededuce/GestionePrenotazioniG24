package it.unisa.diem.softeng.ui;

import it.unisa.diem.softeng.eccezioni.DatiNonValidiException;
import it.unisa.diem.softeng.eccezioni.GestionePrenotazioniException;
import it.unisa.diem.softeng.eccezioni.SovrapposizioneException;
import it.unisa.diem.softeng.model.Aula;
import it.unisa.diem.softeng.model.Docente;
import it.unisa.diem.softeng.model.Prenotazione;
import it.unisa.diem.softeng.servizi.ServizioAule;
import it.unisa.diem.softeng.servizi.ServizioDocenti;
import it.unisa.diem.softeng.servizi.ServizioPrenotazioni;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Gestisce l'inserimento delle prenotazioni e la ricerca delle aule disponibili (UC3.1–UC3.5).
 *
 * Collega i comandi Nuova prenotazione, Cerca aule disponibili e Prenota
 * della sezione Prenotazioni e la finestra ModuloPrenotazione. Per una serie
 * genera le occorrenze, cerca i conflitti di ciascuna e, se ce ne sono, mostra
 * la finestra dei conflitti con le tre scelte di FI3.6. È separato da
 * ControllerPrenotazioni perché riguarda un'altra area (inserimento invece di
 * consultazione): ognuno dei due ha un solo compito.
 */
public class ControllerInserimento {

    private static final String MOTIVO_AULA = "aula occupata";
    private static final String MOTIVO_DOCENTE = "docente impegnato";
    // in lettura si accetta anche l'ora con una cifra (9:00), in uscita si usa sempre hh:mm
    private static final DateTimeFormatter FORMATO_ORA_INSERITA = DateTimeFormatter.ofPattern("H:mm");
    private static final String ERRORE_ORA_INIZIO = "L'ora di inizio deve essere nel formato hh:mm.";
    private static final String ERRORE_ORA_FINE = "L'ora di fine deve essere nel formato hh:mm.";
    private static final String NESSUNA_SELEZIONE = "Selezionare un'aula tra quelle disponibili.";
    private static final String PRENOTAZIONE_INSERITA = "Prenotazione inserita.";
    private static final String SERIE_INSERITA = "Serie inserita: %d occorrenze registrate.";
    private static final String INTESTAZIONE_CONFLITTI =
            "%d occorrenze su %d sono in conflitto con prenotazioni esistenti.";
    private static final String CONFLITTO = "%s: %s con %s";
    private static final String SALVA_LIBERE = "Salva solo le date libere";
    private static final String MODIFICA_DATI = "Modifica dati";
    private static final String ANNULLA = "Annulla";

    private final ServizioPrenotazioni servizioPrenotazioni;
    private final ServizioAule servizioAule;
    private final ServizioDocenti servizioDocenti;
    private final ControllerPrenotazioni controllerPrenotazioni;
    private final VistaPrenotazioni vista;

    /**
     * @brief Crea il controller e collega i comandi di inserimento della sezione Prenotazioni.
     *
     * @param[in] servizioPrenotazioni servizio delle prenotazioni.
     * @param[in] servizioAule servizio da cui leggere le aule per il modulo.
     * @param[in] servizioDocenti servizio da cui leggere i docenti per il modulo.
     * @param[in] controllerPrenotazioni controller della sezione: fornisce la vista e la aggiorna dopo un inserimento.
     *
     * @pre nessun parametro è null.
     */
    public ControllerInserimento(ServizioPrenotazioni servizioPrenotazioni, ServizioAule servizioAule,
            ServizioDocenti servizioDocenti, ControllerPrenotazioni controllerPrenotazioni) {
        this.servizioPrenotazioni = servizioPrenotazioni;
        this.servizioAule = servizioAule;
        this.servizioDocenti = servizioDocenti;
        this.controllerPrenotazioni = controllerPrenotazioni;
        this.vista = controllerPrenotazioni.getVista();
        initAzioni();
    }

    private void initAzioni() {
        vista.getPulsanteNuova().setOnAction(evento -> apriModulo());
        vista.getPulsanteCercaDisponibili().setOnAction(evento -> cercaDisponibili());
        vista.getPulsantePrenota().setOnAction(evento -> prenotaDisponibile());
    }

    private void cercaDisponibili() {
        StringBuilder errori = new StringBuilder();
        LocalTime oraInizio = leggiOra(vista.getCampoOraInizio().getText(), ERRORE_ORA_INIZIO, errori);
        LocalTime oraFine = leggiOra(vista.getCampoOraFine().getText(), ERRORE_ORA_FINE, errori);
        if (errori.length() > 0) {
            Dialoghi.errore(errori.toString().trim());
            return;
        }
        try {
            List<Aula> disponibili = servizioPrenotazioni.cercaAuleDisponibili(vista.getCampoData().getValue(),
                    oraInizio, oraFine);
            vista.getTabellaDisponibili().getItems().setAll(disponibili);
        } catch (DatiNonValidiException ex) {
            Dialoghi.errore(ex.getMessage());
        }
    }

    private void apriModulo() {
        creaModulo().show();
    }

    private void salva(ModuloPrenotazione modulo) {
        Prenotazione prima;
        try {
            prima = leggiModulo(modulo);
        } catch (DatiNonValidiException ex) {
            Dialoghi.errore(ex.getMessage());
            return;
        }
        if (modulo.getSceltaRicorrente().isSelected()) {
            salvaSerie(modulo, prima);
            return;
        }
        try {
            servizioPrenotazioni.inserisciPrenotazione(prima);
            Dialoghi.informa(PRENOTAZIONE_INSERITA);
            chiudi(modulo);
        } catch (SovrapposizioneException ex) {
            // UC3.2, 6a: si mostrano le prenotazioni in conflitto con il motivo, il modulo resta aperto
            Dialoghi.errore(ex.getMessage() + "\n" + descriviConflitti(prima, ex.getConflitti()));
        } catch (GestionePrenotazioniException ex) {
            Dialoghi.errore(ex.getMessage());
        }
    }

    private void salvaSerie(ModuloPrenotazione modulo, Prenotazione prima) {
        try {
            List<Prenotazione> occorrenze = servizioPrenotazioni.creaOccorrenze(prima,
                    modulo.getCampoDataTermine().getValue());
            List<Prenotazione> libere = new ArrayList<>();
            StringBuilder riepilogo = new StringBuilder();
            for (Prenotazione occorrenza : occorrenze) {
                List<Prenotazione> conflitti = servizioPrenotazioni.trovaConflitti(occorrenza);
                if (conflitti.isEmpty()) {
                    libere.add(occorrenza);
                } else {
                    riepilogo.append(descriviConflitti(occorrenza, conflitti));
                }
            }
            if (libere.size() == occorrenze.size()) {
                registraSerie(modulo, occorrenze);
                return;
            }
            String intestazione = String.format(INTESTAZIONE_CONFLITTI, occorrenze.size() - libere.size(),
                    occorrenze.size());
            // IU3.3: se tutte le date sono occupate "Salva solo le date libere" non si propone
            if (libere.isEmpty()) {
                if (Dialoghi.scegli(intestazione, riepilogo.toString(), MODIFICA_DATI, ANNULLA) != 0) {
                    modulo.close();
                }
                return;
            }
            int scelta = Dialoghi.scegli(intestazione, riepilogo.toString(), SALVA_LIBERE, MODIFICA_DATI, ANNULLA);
            if (scelta == 0) {
                registraSerie(modulo, libere);
            } else if (scelta != 1) {
                modulo.close();
            }
        } catch (GestionePrenotazioniException ex) {
            Dialoghi.errore(ex.getMessage());
        }
    }

    private void registraSerie(ModuloPrenotazione modulo, List<Prenotazione> occorrenze)
            throws GestionePrenotazioniException {
        servizioPrenotazioni.inserisciOccorrenze(occorrenze);
        Dialoghi.informa(String.format(SERIE_INSERITA, occorrenze.size()));
        chiudi(modulo);
    }

    // FI3.7: aula, data e fascia oraria arrivano già compilate dalla ricerca
    private void prenotaDisponibile() {
        Aula aula = vista.getTabellaDisponibili().getSelectionModel().getSelectedItem();
        if (aula == null) {
            Dialoghi.errore(NESSUNA_SELEZIONE);
            return;
        }
        StringBuilder errori = new StringBuilder();
        LocalTime oraInizio = leggiOra(vista.getCampoOraInizio().getText(), ERRORE_ORA_INIZIO, errori);
        LocalTime oraFine = leggiOra(vista.getCampoOraFine().getText(), ERRORE_ORA_FINE, errori);
        ModuloPrenotazione modulo = creaModulo();
        if (errori.length() == 0 && vista.getCampoData().getValue() != null) {
            modulo.precompila(aula, vista.getCampoData().getValue(), oraInizio, oraFine);
        } else {
            modulo.getSceltaAula().setValue(aula);
        }
        modulo.show();
    }

    private ModuloPrenotazione creaModulo() {
        ModuloPrenotazione modulo = new ModuloPrenotazione(servizioAule.getAule(), servizioDocenti.getDocenti());
        modulo.getPulsanteSalva().setOnAction(evento -> salva(modulo));
        modulo.getPulsanteAnnulla().setOnAction(evento -> modulo.close());
        return modulo;
    }

    private void chiudi(ModuloPrenotazione modulo) {
        modulo.close();
        controllerPrenotazioni.aggiorna();
        vista.getTabellaDisponibili().getItems().clear();
    }

    // gli orari si controllano qui perché il costruttore di Prenotazione riceve già dei LocalTime
    private Prenotazione leggiModulo(ModuloPrenotazione modulo) throws DatiNonValidiException {
        StringBuilder errori = new StringBuilder();
        LocalTime oraInizio = leggiOra(modulo.getCampoOraInizio().getText(), ERRORE_ORA_INIZIO, errori);
        LocalTime oraFine = leggiOra(modulo.getCampoOraFine().getText(), ERRORE_ORA_FINE, errori);
        if (errori.length() > 0) {
            throw new DatiNonValidiException(errori.toString().trim());
        }
        Aula aula = modulo.getSceltaAula().getValue();
        Docente docente = modulo.getSceltaDocente().getValue();
        return new Prenotazione(aula == null ? null : aula.getCodice(), docente == null ? null : docente.getEmail(),
                modulo.getSceltaTipo().getValue(), modulo.getCampoDenominazione().getText(),
                modulo.getCampoData().getValue(), oraInizio, oraFine);
    }

    // un campo vuoto diventa null: sarà il costruttore di Prenotazione a dire che è obbligatorio
    private LocalTime leggiOra(String testo, String errore, StringBuilder errori) {
        if (testo == null || testo.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalTime.parse(testo.trim(), FORMATO_ORA_INSERITA);
        } catch (DateTimeParseException ex) {
            errori.append(errore).append('\n');
            return null;
        }
    }

    private String descriviConflitti(Prenotazione nuova, List<Prenotazione> conflitti) {
        StringBuilder testo = new StringBuilder();
        for (Prenotazione esistente : conflitti) {
            testo.append(String.format(CONFLITTO, nuova.getData().format(Prenotazione.FORMATO_DATA),
                    motivo(nuova, esistente), esistente)).append('\n');
        }
        return testo.toString();
    }

    private String motivo(Prenotazione nuova, Prenotazione esistente) {
        boolean stessaAula = nuova.getCodiceAula().equals(esistente.getCodiceAula());
        boolean stessoDocente = nuova.getEmailDocente().equals(esistente.getEmailDocente());
        if (stessaAula && stessoDocente) {
            return MOTIVO_AULA + " e " + MOTIVO_DOCENTE;
        }
        return stessaAula ? MOTIVO_AULA : MOTIVO_DOCENTE;
    }
}
