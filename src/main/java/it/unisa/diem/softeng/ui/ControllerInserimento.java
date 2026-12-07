package it.unisa.diem.softeng.ui;

import it.unisa.diem.softeng.servizi.ServizioAule;
import it.unisa.diem.softeng.servizi.ServizioDocenti;
import it.unisa.diem.softeng.servizi.ServizioPrenotazioni;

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

    private final ServizioPrenotazioni servizioPrenotazioni;
    private final ServizioAule servizioAule;
    private final ServizioDocenti servizioDocenti;
    private final ControllerPrenotazioni controllerPrenotazioni;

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
        throw new UnsupportedOperationException();
    }

    private void initAzioni() {
        throw new UnsupportedOperationException();
    }

    private void cercaDisponibili() {
        throw new UnsupportedOperationException();
    }

    private void apriModulo() {
        throw new UnsupportedOperationException();
    }

    private void salva(ModuloPrenotazione modulo) {
        throw new UnsupportedOperationException();
    }

    private void salvaSerie(ModuloPrenotazione modulo) {
        throw new UnsupportedOperationException();
    }
}
