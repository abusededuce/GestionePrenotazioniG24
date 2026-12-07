package it.unisa.diem.softeng.ui;

import it.unisa.diem.softeng.servizi.ServizioAule;
import it.unisa.diem.softeng.servizi.ServizioPrenotazioni;

/**
 * @brief Collega la sezione Aule ai servizi (UC1.1–UC1.6).
 *
 * Legge i campi della vista, crea gli oggetti Aula, chiama il servizio e
 * mostra esiti ed errori con Dialoghi. Prima di cancellare chiede le
 * prenotazioni non concluse dell'aula: se non ce ne sono basta una conferma
 * semplice, altrimenti mostra la finestra della cascata (UC1.3, UC1.4).
 */
public class ControllerAule {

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
        throw new UnsupportedOperationException();
    }

    /** @brief Restituisce la vista gestita, da inserire nella finestra principale. */
    public VistaAule getVista() { return vista; }

    /**
     * @brief Ricarica la lista completa delle aule (UC1.5).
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
