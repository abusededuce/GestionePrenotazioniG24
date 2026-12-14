package it.unisa.diem.softeng.servizi;

import it.unisa.diem.softeng.eccezioni.ArchivioException;
import it.unisa.diem.softeng.eccezioni.DatiNonValidiException;
import it.unisa.diem.softeng.eccezioni.SovrapposizioneException;
import it.unisa.diem.softeng.model.Archivio;
import it.unisa.diem.softeng.model.Aula;
import it.unisa.diem.softeng.model.Prenotazione;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * @brief Operazioni sulle prenotazioni: inserimento (area 3), consultazione e cancellazione (area 4).
 *
 * Contiene le regole che valgono al momento dell'operazione e non sono
 * vincoli permanenti dell'archivio: niente prenotazioni nel passato (ED3.5),
 * generazione delle occorrenze di una serie (ED3.6), cancellazione solo delle
 * prenotazioni non concluse (C16). Il momento attuale è LocalDateTime.now().
 */
public class ServizioPrenotazioni {

    /** Giorni tra due occorrenze di una serie settimanale (ED3.6). */
    public static final int GIORNI_RICORRENZA = 7;

    private static final String ERRORE_PASSATO = "Data e ora di inizio non possono essere nel passato.";
    private static final String ERRORE_FASCIA =
            "Indicare data, ora di inizio e ora di fine, con la fine successiva all'inizio.";
    private static final String ERRORE_DATA_TERMINE = "La data di termine deve essere almeno "
            + GIORNI_RICORRENZA + " giorni dopo la data della prima occorrenza.";
    private static final String ERRORE_NESSUNA_OCCORRENZA = "Nessuna occorrenza da registrare.";
    private static final String ERRORE_CONCLUSA = "Non si può cancellare una prenotazione conclusa.";
    private static final String ERRORE_NON_RICORRENTE = "La prenotazione non fa parte di una serie.";
    private static final String ERRORE_NON_REGISTRATA = "La prenotazione non è registrata.";

    private final Archivio archivio;

    /**
     * @brief Crea il servizio sull'archivio indicato.
     *
     * @param[in] archivio archivio condiviso con gli altri servizi.
     *
     * @pre archivio != null
     */
    public ServizioPrenotazioni(Archivio archivio) {
        this.archivio = archivio;
    }

    /**
     * @brief Restituisce le prenotazioni ordinate per data e ora, filtrate per aula e/o docente (FI4.1–FI4.3).
     *
     * @param[in] codiceAula codice dell'aula da filtrare, oppure null per tutte le aule.
     * @param[in] emailDocente e-mail del docente da filtrare, oppure null per tutti i docenti.
     *
     * @return prenotazioni che rispettano entrambi i filtri, comprese le concluse.
     */
    public List<Prenotazione> getPrenotazioni(String codiceAula, String emailDocente) {
        List<Prenotazione> filtrate = new ArrayList<>();
        for (Prenotazione prenotazione : archivio.getPrenotazioni()) {
            if (rispettaFiltri(prenotazione, codiceAula, emailDocente)) {
                filtrate.add(prenotazione);
            }
        }
        return filtrate;
    }

    /**
     * @brief Come getPrenotazioni(), ma solo le prenotazioni non concluse.
     *
     * Serve alla grafica prima di cancellare un'aula o un docente, per scegliere
     * tra conferma semplice e finestra della cascata (FI1.4, FI2.4, IU4.4).
     *
     * @param[in] codiceAula codice dell'aula, oppure null.
     * @param[in] emailDocente e-mail del docente, oppure null.
     */
    public List<Prenotazione> getNonConcluse(String codiceAula, String emailDocente) {
        LocalDateTime adesso = LocalDateTime.now();
        List<Prenotazione> nonConcluse = new ArrayList<>();
        for (Prenotazione prenotazione : getPrenotazioni(codiceAula, emailDocente)) {
            if (!prenotazione.isConclusa(adesso)) {
                nonConcluse.add(prenotazione);
            }
        }
        return nonConcluse;
    }

    /**
     * @brief Cerca le aule senza prenotazioni sovrapposte alla fascia indicata (FI3.1).
     *
     * @param[in] data data della fascia.
     * @param[in] oraInizio ora di inizio.
     * @param[in] oraFine ora di fine.
     *
     * @return aule libere ordinate per codice.
     *
     * @throws DatiNonValidiException se un parametro è null, se oraFine non è successiva a oraInizio
     *         o se la fascia è fuori dall'orario di apertura (ED3.9).
     */
    public List<Aula> cercaAuleDisponibili(LocalDate data, LocalTime oraInizio, LocalTime oraFine)
            throws DatiNonValidiException {
        if (data == null || oraInizio == null || oraFine == null || !oraFine.isAfter(oraInizio)) {
            throw new DatiNonValidiException(ERRORE_FASCIA);
        }
        if (!Prenotazione.isInOrarioApertura(oraInizio, oraFine)) {
            throw new DatiNonValidiException(Prenotazione.ERRORE_ORARIO_APERTURA);
        }
        List<Aula> disponibili = new ArrayList<>();
        for (Aula aula : archivio.getAule()) {
            if (isLibera(aula, data, oraInizio, oraFine)) {
                disponibili.add(aula);
            }
        }
        return disponibili;
    }

    /**
     * @brief Registra una prenotazione singola (FI3.2).
     *
     * @param[in] prenotazione prenotazione da registrare.
     *
     * @throws DatiNonValidiException se inizia nel passato (ED3.5) o se aula o docente non sono registrati.
     * @throws SovrapposizioneException se è in conflitto con prenotazioni esistenti (FI3.4, FI3.5).
     * @throws ArchivioException se il salvataggio non riesce.
     */
    public void inserisciPrenotazione(Prenotazione prenotazione)
            throws DatiNonValidiException, SovrapposizioneException, ArchivioException {
        controllaNonNelPassato(prenotazione);
        archivio.aggiungiPrenotazioni(Collections.singletonList(prenotazione));
    }

    /**
     * @brief Genera le occorrenze di una serie settimanale, senza registrarle (FI3.3).
     *
     * Le occorrenze hanno i dati di prima, un nuovo identificativo di serie
     * comune e le date prima.getData(), +7, +14, ... fino a dataTermine inclusa.
     *
     * @param[in] prima prima occorrenza, creata come prenotazione singola.
     * @param[in] dataTermine data di termine della serie.
     *
     * @return almeno due occorrenze in ordine di data, tutte con isRicorrente() vero.
     *
     * @throws DatiNonValidiException se dataTermine è prima di prima.getData() + 7 giorni (ED3.6, C18)
     *         o se la prima occorrenza inizia nel passato (ED3.5).
     */
    public List<Prenotazione> creaOccorrenze(Prenotazione prima, LocalDate dataTermine)
            throws DatiNonValidiException {
        controllaNonNelPassato(prima);
        if (dataTermine == null || dataTermine.isBefore(prima.getData().plusDays(GIORNI_RICORRENZA))) {
            throw new DatiNonValidiException(ERRORE_DATA_TERMINE);
        }
        String idSerie = UUID.randomUUID().toString();
        List<Prenotazione> occorrenze = new ArrayList<>();
        LocalDate data = prima.getData();
        while (!data.isAfter(dataTermine)) {
            occorrenze.add(new Prenotazione(prima.getCodiceAula(), prima.getEmailDocente(), prima.getTipo(),
                    prima.getDenominazione(), data, prima.getOraInizio(), prima.getOraFine(), idSerie, dataTermine));
            data = data.plusDays(GIORNI_RICORRENZA);
        }
        return occorrenze;
    }

    /**
     * @brief Restituisce le prenotazioni registrate in conflitto con quella indicata (FI3.6).
     *
     * Il motivo (aula occupata o docente impegnato) si ricava confrontando aula
     * e docente delle due prenotazioni.
     *
     * @param[in] prenotazione prenotazione da controllare.
     *
     * @return prenotazioni in conflitto; lista vuota se non ce ne sono.
     */
    public List<Prenotazione> trovaConflitti(Prenotazione prenotazione) {
        return archivio.trovaConflitti(prenotazione);
    }

    /**
     * @brief Registra insieme le occorrenze scelte di una serie (FI3.3, FI3.6).
     *
     * Si usa con tutte le occorrenze, se non ci sono conflitti, oppure con le
     * sole occorrenze libere, se l'Operatore sceglie "Salva solo le date libere".
     *
     * @param[in] occorrenze occorrenze da registrare.
     *
     * @throws DatiNonValidiException se la lista è vuota o se un'occorrenza inizia nel passato.
     * @throws SovrapposizioneException se un'occorrenza è in conflitto; non viene registrata nessuna occorrenza.
     * @throws ArchivioException se il salvataggio non riesce.
     */
    public void inserisciOccorrenze(List<Prenotazione> occorrenze)
            throws DatiNonValidiException, SovrapposizioneException, ArchivioException {
        if (occorrenze == null || occorrenze.isEmpty()) {
            throw new DatiNonValidiException(ERRORE_NESSUNA_OCCORRENZA);
        }
        for (Prenotazione occorrenza : occorrenze) {
            controllaNonNelPassato(occorrenza);
        }
        archivio.aggiungiPrenotazioni(occorrenze);
    }

    /**
     * @brief Cancella una sola prenotazione; le altre occorrenze della serie restano (FI4.4).
     *
     * @param[in] prenotazione prenotazione da cancellare.
     *
     * @throws DatiNonValidiException se la prenotazione è conclusa o non è registrata.
     * @throws ArchivioException se il salvataggio non riesce.
     */
    public void cancellaPrenotazione(Prenotazione prenotazione) throws DatiNonValidiException, ArchivioException {
        controllaNonConclusa(prenotazione);
        archivio.rimuoviPrenotazioni(Collections.singletonList(prenotazione));
    }

    /**
     * @brief Cancella un'occorrenza e tutte le successive della stessa serie (FI4.5).
     *
     * Le occorrenze precedenti restano invariate.
     *
     * @param[in] occorrenza occorrenza da cui partire (inclusa).
     *
     * @return numero di occorrenze cancellate, per il messaggio di esito (IU4.7).
     *
     * @throws DatiNonValidiException se l'occorrenza è conclusa, non è registrata o non fa parte di una serie.
     * @throws ArchivioException se il salvataggio non riesce.
     */
    public int cancellaOccorrenzeSuccessive(Prenotazione occorrenza) throws DatiNonValidiException, ArchivioException {
        if (!occorrenza.isRicorrente()) {
            throw new DatiNonValidiException(ERRORE_NON_RICORRENTE);
        }
        controllaNonConclusa(occorrenza);
        List<Prenotazione> registrate = archivio.getPrenotazioni();
        if (!registrate.contains(occorrenza)) {
            throw new DatiNonValidiException(ERRORE_NON_REGISTRATA);
        }
        List<Prenotazione> successive = new ArrayList<>();
        for (Prenotazione prenotazione : registrate) {
            if (occorrenza.getIdSerie().equals(prenotazione.getIdSerie())
                    && !prenotazione.getInizio().isBefore(occorrenza.getInizio())) {
                successive.add(prenotazione);
            }
        }
        archivio.rimuoviPrenotazioni(successive);
        return successive.size();
    }

    private boolean rispettaFiltri(Prenotazione prenotazione, String codiceAula, String emailDocente) {
        boolean aulaOk = codiceAula == null || prenotazione.getCodiceAula().equalsIgnoreCase(codiceAula.trim());
        boolean docenteOk = emailDocente == null
                || prenotazione.getEmailDocente().equalsIgnoreCase(emailDocente.trim());
        return aulaOk && docenteOk;
    }

    private boolean isLibera(Aula aula, LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        for (Prenotazione prenotazione : archivio.getPrenotazioni()) {
            if (prenotazione.getCodiceAula().equals(aula.getCodice())
                    && prenotazione.siSovrappone(data, oraInizio, oraFine)) {
                return false;
            }
        }
        return true;
    }

    private void controllaNonNelPassato(Prenotazione prenotazione) throws DatiNonValidiException {
        if (prenotazione.getInizio().isBefore(LocalDateTime.now())) {
            throw new DatiNonValidiException(ERRORE_PASSATO);
        }
    }

    // C16: si cancellano solo le prenotazioni non concluse, anche se la grafica non le propone
    private void controllaNonConclusa(Prenotazione prenotazione) throws DatiNonValidiException {
        if (prenotazione.isConclusa(LocalDateTime.now())) {
            throw new DatiNonValidiException(ERRORE_CONCLUSA);
        }
    }
}
