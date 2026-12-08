package it.unisa.diem.softeng.model;

import it.unisa.diem.softeng.eccezioni.ArchivioException;
import it.unisa.diem.softeng.eccezioni.DatiNonValidiException;
import it.unisa.diem.softeng.eccezioni.SovrapposizioneException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @brief Aule, docenti e prenotazioni registrati, con i vincoli di integrità (NF7).
 *
 * È l'unica classe che modifica i dati, quindi è anche l'unica che li salva:
 * ogni metodo di modifica controlla i vincoli, cambia lo stato e chiama la
 * Persistenza. Se il salvataggio non riesce rimette i dati come erano
 * prima dell'operazione. I controlli si fanno tutti prima di
 * modificare, così un'eccezione lascia l'archivio invariato.
 *
 * Aule e docenti stanno in mappe con la chiave (codice, e-mail), che rendono
 * immediato il controllo dei duplicati. Tutto l'oggetto viene salvato su file;
 * la persistenza è transient perché non fa parte dei dati.
 *
 * @invariant non ci sono due aule con lo stesso codice né due docenti con la stessa e-mail.
 * @invariant ogni prenotazione si riferisce a un'aula e a un docente registrati (ED3.2).
 * @invariant non ci sono due prenotazioni in conflitto tra loro (FI3.4, FI3.5).
 */
public class Archivio implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final String ERRORE_AULA_DUPLICATA = "Esiste già un'aula con codice %s.";
    private static final String ERRORE_AULA_ASSENTE = "Nessuna aula registrata con codice %s.";
    private static final String ERRORE_DOCENTE_DUPLICATO = "Esiste già un docente con e-mail %s.";
    private static final String ERRORE_DOCENTE_ASSENTE = "Nessun docente registrato con e-mail %s.";
    private static final String ERRORE_PRENOTAZIONE_ASSENTE = "Prenotazione non registrata: %s.";
    private static final String ERRORE_SOVRAPPOSIZIONE = "La prenotazione si sovrappone ad altre prenotazioni.";

    private Map<String, Aula> aule = new HashMap<>();
    private Map<String, Docente> docenti = new HashMap<>();
    private List<Prenotazione> prenotazioni = new ArrayList<>();
    private transient Persistenza persistenza;

    /**
     * @brief Crea un archivio vuoto, senza persistenza.
     *
     * @post getAule(), getDocenti() e getPrenotazioni() sono vuote.
     */
    public Archivio() {
    }

    /**
     * @brief Imposta dove salvare l'archivio dopo ogni modifica.
     *
     * Finché la persistenza non è impostata (o è null) le modifiche restano
     * solo in memoria: è comodo nei test.
     *
     * @param[in] persistenza supporto su cui salvare.
     */
    public void setPersistenza(Persistenza persistenza) { this.persistenza = persistenza; }

    /**
     * @brief Restituisce tutte le aule ordinate per codice (FI1.5).
     *
     * @return nuova lista; modificarla non cambia l'archivio.
     */
    public List<Aula> getAule() {
        List<Aula> lista = new ArrayList<>(aule.values());
        Collections.sort(lista);
        return lista;
    }

    /**
     * @brief Restituisce l'aula con il codice indicato, senza distinguere maiuscole e minuscole.
     *
     * @param[in] codice codice da cercare.
     *
     * @return l'aula, oppure null se non è registrata.
     */
    public Aula getAula(String codice) {
        if (codice == null) {
            return null;
        }
        return aule.get(codice.trim().toUpperCase());
    }

    /**
     * @brief Restituisce tutti i docenti ordinati per cognome, nome ed e-mail (FI2.5).
     *
     * @return nuova lista; modificarla non cambia l'archivio.
     */
    public List<Docente> getDocenti() {
        List<Docente> lista = new ArrayList<>(docenti.values());
        Collections.sort(lista);
        return lista;
    }

    /**
     * @brief Restituisce il docente con l'e-mail indicata, senza distinguere maiuscole e minuscole.
     *
     * @param[in] email e-mail da cercare.
     *
     * @return il docente, oppure null se non è registrato.
     */
    public Docente getDocente(String email) {
        if (email == null) {
            return null;
        }
        return docenti.get(email.trim().toLowerCase());
    }

    /**
     * @brief Restituisce tutte le prenotazioni, comprese le concluse , ordinate per data e ora.
     *
     * @return nuova lista; modificarla non cambia l'archivio.
     */
    public List<Prenotazione> getPrenotazioni() {
        List<Prenotazione> lista = new ArrayList<>(prenotazioni);
        Collections.sort(lista);
        return lista;
    }

    /**
     * @brief Cerca le prenotazioni registrate in conflitto con quella indicata.
     *
     * @param[in] nuova prenotazione da controllare (di solito non ancora registrata).
     *
     * @return prenotazioni p con nuova.isInConflittoCon(p), ordinate; lista vuota se non ce ne sono.
     */
    public List<Prenotazione> trovaConflitti(Prenotazione nuova) {
        List<Prenotazione> conflitti = new ArrayList<>();
        for (Prenotazione registrata : prenotazioni) {
            if (nuova.isInConflittoCon(registrata)) {
                conflitti.add(registrata);
            }
        }
        Collections.sort(conflitti);
        return conflitti;
    }

    /**
     * @brief Registra una nuova  aula e salva (FI1.1).
     *
     * @param[in] aula aula da registrare.
     *
     * @pre aula != null
     * @post getAula(aula.getCodice()) == aula
     *
     * @throws DatiNonValidiException se esiste già un'aula con lo stesso codice.
     * @throws ArchivioException se il salvataggio non riesce; l'archivio resta invariato.
     */
    public void aggiungiAula(Aula aula) throws DatiNonValidiException, ArchivioException {
        if (aule.containsKey(aula.getCodice())) {
            throw new DatiNonValidiException(String.format(ERRORE_AULA_DUPLICATA, aula.getCodice()));
        }
        Map<String, Aula> copiaAule = new HashMap<>(aule);
        Map<String, Docente> copiaDocenti = new HashMap<>(docenti);
        List<Prenotazione> copiaPrenotazioni = new ArrayList<>(prenotazioni);
        aule.put(aula.getCodice(), aula);
        salva(copiaAule, copiaDocenti, copiaPrenotazioni);
    }

    /**
     * @brief Sostituisce l'aula con lo stesso codice con i nuovi dati e salva (FI1.2).
     *
     * @param[in] aula nuovi dati, con il codice dell'aula da modificare.
     *
     * @pre aula != null
     * @post getAula(aula.getCodice()) == aula
     *
     * @throws DatiNonValidiException se nessuna aula ha quel codice.
     * @throws ArchivioException se il salvataggio non riesce; l'archivio resta invariato.
     */
    public void modificaAula(Aula aula) throws DatiNonValidiException, ArchivioException {
        controllaAula(aula.getCodice());
        Map<String, Aula> copiaAule = new HashMap<>(aule);
        Map<String, Docente> copiaDocenti = new HashMap<>(docenti);
        List<Prenotazione> copiaPrenotazioni = new ArrayList<>(prenotazioni);
        aule.put(aula.getCodice(), aula);
        salva(copiaAule, copiaDocenti, copiaPrenotazioni);
    }

    /**
     * @brief Cancella un'aula con tutte le sue prenotazioni e salva (FI1.3, FI1.4).
     *
     * La cascata è qui perché lasciare prenotazioni senza aula violerebbe
     * l'invariante; chiedere conferma all'Operatore è compito della grafica.
     *
     * @param[in] codice codice dell'aula da cancellare.
     *
     * @post getAula(codice) == null e nessuna prenotazione si riferisce a codice.
     *
     * @throws DatiNonValidiException se nessuna aula ha quel codice.
     * @throws ArchivioException se il salvataggio non riesce; l'archivio resta invariato.
     */
    public void rimuoviAula(String codice) throws DatiNonValidiException, ArchivioException {
        Aula aula = controllaAula(codice);
        Map<String, Aula> copiaAule = new HashMap<>(aule);
        Map<String, Docente> copiaDocenti = new HashMap<>(docenti);
        List<Prenotazione> copiaPrenotazioni = new ArrayList<>(prenotazioni);
        aule.remove(aula.getCodice());
        prenotazioni.removeIf(prenotazione -> prenotazione.getCodiceAula().equals(aula.getCodice()));
        salva(copiaAule, copiaDocenti, copiaPrenotazioni);
    }

    /**
     * @brief Registra un nuovo docente e salva (FI2.1).
     *
     * @param[in] docente docente da registrare.
     *
     * @pre docente != null
     * @post getDocente(docente.getEmail()) == docente
     *
     * @throws DatiNonValidiException se esiste già un docente con la stessa e-mail.
     * @throws ArchivioException se il salvataggio non riesce; l'archivio resta invariato.
     */
    public void aggiungiDocente(Docente docente) throws DatiNonValidiException, ArchivioException {
        if (docenti.containsKey(docente.getEmail())) {
            throw new DatiNonValidiException(String.format(ERRORE_DOCENTE_DUPLICATO, docente.getEmail()));
        }
        Map<String, Aula> copiaAule = new HashMap<>(aule);
        Map<String, Docente> copiaDocenti = new HashMap<>(docenti);
        List<Prenotazione> copiaPrenotazioni = new ArrayList<>(prenotazioni);
        docenti.put(docente.getEmail(), docente);
        salva(copiaAule, copiaDocenti, copiaPrenotazioni);
    }

    /**
     * @brief Sostituisce il docente con la stessa e-mail con i nuovi dati e salva (FI2.2).
     *
     * @param[in] docente nuovi dati, con l'e-mail del docente da modificare.
     *
     * @pre docente != null
     * @post getDocente(docente.getEmail()) == docente
     *
     * @throws DatiNonValidiException se nessun docente ha quell'e-mail.
     * @throws ArchivioException se il salvataggio non riesce; l'archivio resta invariato.
     */
    public void modificaDocente(Docente docente) throws DatiNonValidiException, ArchivioException {
        controllaDocente(docente.getEmail());
        Map<String, Aula> copiaAule = new HashMap<>(aule);
        Map<String, Docente> copiaDocenti = new HashMap<>(docenti);
        List<Prenotazione> copiaPrenotazioni = new ArrayList<>(prenotazioni);
        docenti.put(docente.getEmail(), docente);
        salva(copiaAule, copiaDocenti, copiaPrenotazioni);
    }

    /**
     * @brief Cancella un docente con tutte le sue prenotazioni e salva (FI2.3, FI2.4).
     *
     * @param[in] email e-mail del docente da cancellare.
     *
     * @post getDocente(email) == null e nessuna prenotazione si riferisce a email.
     *
     * @throws DatiNonValidiException se nessun docente ha quell'e-mail.
     * @throws ArchivioException se il salvataggio non riesce; l'archivio resta invariato.
     */
    public void rimuoviDocente(String email) throws DatiNonValidiException, ArchivioException {
        Docente docente = controllaDocente(email);
        Map<String, Aula> copiaAule = new HashMap<>(aule);
        Map<String, Docente> copiaDocenti = new HashMap<>(docenti);
        List<Prenotazione> copiaPrenotazioni = new ArrayList<>(prenotazioni);
        docenti.remove(docente.getEmail());
        prenotazioni.removeIf(prenotazione -> prenotazione.getEmailDocente().equals(docente.getEmail()));
        salva(copiaAule, copiaDocenti, copiaPrenotazioni);
    }

    /**
     * @brief Registra una o più prenotazioni insieme e salva una sola volta (FI3.2, FI3.3).
     *
     * O vengono registrate tutte o nessuna: per una serie, le occorrenze sono
     * un'unica operazione.
     *
     * @param[in] nuove prenotazioni da registrare.
     *
     * @pre nuove != null && !nuove.isEmpty()
     * @post getPrenotazioni() contiene tutte le prenotazioni di nuove.
     *
     * @throws DatiNonValidiException se una prenotazione si riferisce a un'aula o a un docente non registrati (ED3.2).
     * @throws SovrapposizioneException se una prenotazione è in conflitto con una registrata o con un'altra di nuove.
     * @throws ArchivioException se il salvataggio non riesce; l'archivio resta invariato.
     */
    public void aggiungiPrenotazioni(List<Prenotazione> nuove)
            throws DatiNonValidiException, SovrapposizioneException, ArchivioException {
        for (Prenotazione nuova : nuove) {
            controllaAula(nuova.getCodiceAula());
            controllaDocente(nuova.getEmailDocente());
        }
        List<Prenotazione> conflitti = new ArrayList<>();
        for (int i = 0; i < nuove.size(); i++) {
            conflitti.addAll(trovaConflitti(nuove.get(i)));
            // anche le prenotazioni della lista non devono sovrapporsi tra loro
            for (int j = i + 1; j < nuove.size(); j++) {
                if (nuove.get(i).isInConflittoCon(nuove.get(j))) {
                    conflitti.add(nuove.get(j));
                }
            }
        }
        if (!conflitti.isEmpty()) {
            throw new SovrapposizioneException(ERRORE_SOVRAPPOSIZIONE, conflitti);
        }
        Map<String, Aula> copiaAule = new HashMap<>(aule);
        Map<String, Docente> copiaDocenti = new HashMap<>(docenti);
        List<Prenotazione> copiaPrenotazioni = new ArrayList<>(prenotazioni);
        prenotazioni.addAll(nuove);
        salva(copiaAule, copiaDocenti, copiaPrenotazioni);
    }

    /**
     * @brief cancella una o più prenotazioni insieme e salva una sola volta (FI4.4, FI4.5).
     *
     * @param[in] daRimuovere prenotazioni da cancellare.
     *
     * @pre daRimuovere != null && !daRimuovere.isEmpty()
     * @post getPrenotazioni() non contiene nessuna prenotazione di daRimuovere.
     *
     * @throws DatiNonValidiException se una prenotazione non è registrata.
     * @throws ArchivioException se il salvataggio non riesce; l'archivio resta invariato.
     */
    public void rimuoviPrenotazioni(List<Prenotazione> daRimuovere)
            throws DatiNonValidiException, ArchivioException {
        for (Prenotazione prenotazione : daRimuovere) {
            if (!prenotazioni.contains(prenotazione)) {
                throw new DatiNonValidiException(String.format(ERRORE_PRENOTAZIONE_ASSENTE, prenotazione));
            }
        }
        Map<String, Aula> copiaAule = new HashMap<>(aule);
        Map<String, Docente> copiaDocenti = new HashMap<>(docenti);
        List<Prenotazione> copiaPrenotazioni = new ArrayList<>(prenotazioni);
        prenotazioni.removeAll(daRimuovere);
        salva(copiaAule, copiaDocenti, copiaPrenotazioni);
    }

    private Aula controllaAula(String codice) throws DatiNonValidiException {
        Aula aula = getAula(codice);
        if (aula == null) {
            throw new DatiNonValidiException(String.format(ERRORE_AULA_ASSENTE, codice));
        }
        return aula;
    }

    private Docente controllaDocente(String email) throws DatiNonValidiException {
        Docente docente = getDocente(email);
        if (docente == null) {
            throw new DatiNonValidiException(String.format(ERRORE_DOCENTE_ASSENTE, email));
        }
        return docente;
    }

    // se il salvataggio fallisce rimette le copie fatte prima della modifica (ED4.3, ED4.4)
    private void salva(Map<String, Aula> copiaAule, Map<String, Docente> copiaDocenti,
            List<Prenotazione> copiaPrenotazioni) throws ArchivioException {
        if (persistenza == null) {
            return;
        }
        try {
            persistenza.salva(this);
        } catch (ArchivioException ex) {
            aule = copiaAule;
            docenti = copiaDocenti;
            prenotazioni = copiaPrenotazioni;
            throw ex;
        }
    }
}
