package it.unisa.diem.softeng.ui;

import it.unisa.diem.softeng.servizi.ServizioAule;
import it.unisa.diem.softeng.servizi.ServizioDocenti;
import it.unisa.diem.softeng.servizi.ServizioPrenotazioni;

/**
 * @brief Collega la consultazione e la cancellazione delle prenotazioni ai servizi (UC4.1–UC4.3).
 *
 * Applica i filtri per aula e docente, e per cancellare un'occorrenza chiede
 * se cancellare solo quella o anche le successive (IU4.5). I servizi di aule
 * e docenti servono a riempire gli elenchi dei filtri.
 */
public class ControllerPrenotazioni {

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
        throw new UnsupportedOperationException();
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
        throw new UnsupportedOperationException();
    }

    private void initAzioni() {
        throw new UnsupportedOperationException();
    }

    private void rimuoviFiltri() {
        throw new UnsupportedOperationException();
    }

    private void cancella() {
        throw new UnsupportedOperationException();
    }
}
