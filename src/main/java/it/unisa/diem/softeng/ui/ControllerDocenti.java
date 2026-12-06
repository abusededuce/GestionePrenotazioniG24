package it.unisa.diem.softeng.ui;

import it.unisa.diem.softeng.servizi.ServizioDocenti;
import it.unisa.diem.softeng.servizi.ServizioPrenotazioni;

/**
 * @brief Collega la sezione Docenti ai servizi (UC2.1–UC2.5).
 *
 * Funziona come ControllerAule: crea gli oggetti Docente dai campi del modulo,
 * chiama il servizio, e prima di cancellare sceglie tra conferma semplice e
 * finestra della cascata in base alle prenotazioni non concluse (UC2.3, UC1.4).
 */
public class ControllerDocenti {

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
        throw new UnsupportedOperationException();
    }

    /** @brief Restituisce la vista gestita, da inserire nella finestra principale. */
    public VistaDocenti getVista() { return vista; }

    /**
     * @brief Ricarica la lista completa dei docenti (UC2.4).
     */
    public void aggiorna() {
        throw new UnsupportedOperationException();
    }

    private void initAzioni() {
        throw new UnsupportedOperationException();
    }

    private void cerca() {
        throw new UnsupportedOperationException();
    }

    private void salva() {
        throw new UnsupportedOperationException();
    }

    private void cancella() {
        throw new UnsupportedOperationException();
    }
}
