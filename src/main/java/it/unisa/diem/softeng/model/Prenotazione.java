package it.unisa.diem.softeng.model;

import it.unisa.diem.softeng.eccezioni.DatiNonValidiException;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * @brief Assegnazione di un'aula a un docente per un'attività in una data e fascia oraria (ED3.1).
 *
 * Aula e docente sono indicati con le loro chiavi (codice ed e-mail), così la
 * modifica di un'aula o di un docente non tocca le prenotazioni. Che le chiavi
 * siano registrate (ED3.2) lo controlla l'Archivio.
 *
 * Un'occorrenza di una serie ricorrente è una prenotazione con identificativo
 * di serie e data di termine (ED3.6, ED3.7); per una prenotazione singola i due
 * campi sono null. La classe è immutabile.
 *
 * @invariant codiceAula (in maiuscolo), emailDocente (in minuscolo), tipo, denominazione, data,
 *            oraInizio e oraFine non sono null.
 * @invariant denominazione non è vuota.
 * @invariant oraInizio < oraFine (ED3.4).
 * @invariant la fascia oraria è compresa tra ORA_APERTURA e ORA_CHIUSURA (ED3.9).
 * @invariant idSerie e dataTermine sono entrambi null oppure entrambi non null.
 */
public class Prenotazione implements Comparable<Prenotazione>, Serializable {

    /** Formato delle date mostrato all'Operatore (IU4.8). */
    public static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Formato degli orari mostrato all'Operatore (IU4.8). */
    public static final DateTimeFormatter FORMATO_ORA = DateTimeFormatter.ofPattern("HH:mm");

    /** Ora di apertura delle aule: prima non si può prenotare (ED3.9). */
    public static final LocalTime ORA_APERTURA = LocalTime.of(8, 0);

    /** Ora di chiusura delle aule: una prenotazione finisce al più tardi a quest'ora (ED3.9). */
    public static final LocalTime ORA_CHIUSURA = LocalTime.of(19, 0);

    /** Messaggio per una fascia fuori dall'orario di apertura, usato anche dalla ricerca delle aule (ED3.9). */
    public static final String ERRORE_ORARIO_APERTURA = "Le aule si possono prenotare solo dalle "
            + FORMATO_ORA.format(ORA_APERTURA) + " alle " + FORMATO_ORA.format(ORA_CHIUSURA) + ".";

    private static final long serialVersionUID = 1L;

    private static final String ERRORE_AULA = "L'aula è obbligatoria.";
    private static final String ERRORE_DOCENTE = "Il docente è obbligatorio.";
    private static final String ERRORE_TIPO = "Il tipo di attività è obbligatorio.";
    private static final String ERRORE_DENOMINAZIONE = "La denominazione è obbligatoria.";
    private static final String ERRORE_DATA = "La data è obbligatoria.";
    private static final String ERRORE_ORA_INIZIO = "L'ora di inizio è obbligatoria.";
    private static final String ERRORE_ORA_FINE = "L'ora di fine è obbligatoria.";
    private static final String ERRORE_ORARI = "L'ora di fine deve essere successiva all'ora di inizio.";
    private static final String ERRORE_SERIE = "L'identificativo della serie è obbligatorio.";
    private static final String ERRORE_DATA_TERMINE = "La data di termine è obbligatoria.";

    private final String codiceAula;
    private final String emailDocente;
    private final TipoAttivita tipo;
    private final String denominazione;
    private final LocalDate data;
    private final LocalTime oraInizio;
    private final LocalTime oraFine;
    private final String idSerie;
    private final LocalDate dataTermine;

    /**
     * @brief Crea una prenotazione singola.
     *
     * @param[in] codiceAula codice dell'aula; viene convertito in maiuscolo.
     * @param[in] emailDocente e-mail del docente responsabile; viene convertita in minuscolo.
     * @param[in] tipo tipo di attività.
     * @param[in] denominazione nome del corso, titolo del seminario, ecc.
     * @param[in] data giorno della prenotazione.
     * @param[in] oraInizio ora di inizio.
     * @param[in] oraFine ora di fine.
     *
     * @post !isRicorrente()
     *
     * @throws DatiNonValidiException se un parametro è null, se la denominazione è
     *         vuota, se oraFine non è successiva a oraInizio o se la fascia è fuori
     *         dall'orario di apertura.
     */
    public Prenotazione(String codiceAula, String emailDocente, TipoAttivita tipo, String denominazione,
            LocalDate data, LocalTime oraInizio, LocalTime oraFine) throws DatiNonValidiException {
        this(codiceAula, emailDocente, tipo, denominazione, data, oraInizio, oraFine, null, null, false);
    }

    /**
     * @brief Crea un'occorrenza di una serie ricorrente.
     *
     * @param[in] codiceAula codice dell'aula; viene convertito in maiuscolo.
     * @param[in] emailDocente e-mail del docente responsabile; viene convertita in minuscolo.
     * @param[in] tipo tipo di attività.
     * @param[in] denominazione nome del corso, titolo del seminario, ecc.
     * @param[in] data giorno di questa occorrenza.
     * @param[in] oraInizio ora di inizio.
     * @param[in] oraFine ora di fine.
     * @param[in] idSerie identificativo comune a tutte le occorrenze della serie.
     * @param[in] dataTermine ultima data possibile della serie.
     *
     * @post isRicorrente()
     *
     * @throws DatiNonValidiException negli stessi casi del costruttore della
     *         prenotazione singola, oppure se idSerie o dataTermine sono null.
     */
    public Prenotazione(String codiceAula, String emailDocente, TipoAttivita tipo, String denominazione,
            LocalDate data, LocalTime oraInizio, LocalTime oraFine, String idSerie, LocalDate dataTermine)
            throws DatiNonValidiException {
        this(codiceAula, emailDocente, tipo, denominazione, data, oraInizio, oraFine, idSerie, dataTermine, true);
    }

    // i due costruttori pubblici fanno gli stessi controlli: li scriviamo una volta sola
    private Prenotazione(String codiceAula, String emailDocente, TipoAttivita tipo, String denominazione,
            LocalDate data, LocalTime oraInizio, LocalTime oraFine, String idSerie, LocalDate dataTermine,
            boolean ricorrente) throws DatiNonValidiException {
        StringBuilder errori = new StringBuilder();
        aggiungiErroreSe(isVuoto(codiceAula), ERRORE_AULA, errori);
        aggiungiErroreSe(isVuoto(emailDocente), ERRORE_DOCENTE, errori);
        aggiungiErroreSe(tipo == null, ERRORE_TIPO, errori);
        aggiungiErroreSe(isVuoto(denominazione), ERRORE_DENOMINAZIONE, errori);
        aggiungiErroreSe(data == null, ERRORE_DATA, errori);
        aggiungiErroreSe(oraInizio == null, ERRORE_ORA_INIZIO, errori);
        aggiungiErroreSe(oraFine == null, ERRORE_ORA_FINE, errori);
        aggiungiErroreSe(oraInizio != null && oraFine != null && !oraFine.isAfter(oraInizio), ERRORE_ORARI, errori);
        aggiungiErroreSe(oraInizio != null && oraFine != null && !isInOrarioApertura(oraInizio, oraFine),
                ERRORE_ORARIO_APERTURA, errori);
        if (ricorrente) {
            aggiungiErroreSe(isVuoto(idSerie), ERRORE_SERIE, errori);
            aggiungiErroreSe(dataTermine == null, ERRORE_DATA_TERMINE, errori);
        }
        if (errori.length() > 0) {
            throw new DatiNonValidiException(errori.toString().trim());
        }
        this.codiceAula = codiceAula.trim().toUpperCase();
        this.emailDocente = emailDocente.trim().toLowerCase();
        this.tipo = tipo;
        this.denominazione = denominazione.trim();
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.idSerie = idSerie;
        this.dataTermine = dataTermine;
    }

    /**
     * @brief Dice se una fascia oraria è compresa nell'orario di apertura, estremi inclusi (ED3.9).
     *
     * @param[in] inizio ora di inizio della fascia.
     * @param[in] fine ora di fine della fascia.
     *
     * @pre inizio e fine non sono null.
     */
    public static boolean isInOrarioApertura(LocalTime inizio, LocalTime fine) {
        return !inizio.isBefore(ORA_APERTURA) && !fine.isAfter(ORA_CHIUSURA);
    }

    /** @brief Restituisce il codice dell'aula prenotata. */
    public String getCodiceAula() { return codiceAula; }

    /** @brief Restituisce l'e-mail del docente responsabile. */
    public String getEmailDocente() { return emailDocente; }

    /** @brief Restituisce il tipo di attività. */
    public TipoAttivita getTipo() { return tipo; }

    /** @brief Restituisce la denominazione dell'attività. */
    public String getDenominazione() { return denominazione; }

    /** @brief Restituisce la data della prenotazione. */
    public LocalDate getData() { return data; }

    /** @brief Restituisce l'ora di inizio. */
    public LocalTime getOraInizio() { return oraInizio; }

    /** @brief Restituisce l'ora di fine. */
    public LocalTime getOraFine() { return oraFine; }

    /** @brief Restituisce l'identificativo della serie, null per una prenotazione singola. */
    public String getIdSerie() { return idSerie; }

    /** @brief Restituisce la data di termine della serie, null per una prenotazione singola. */
    public LocalDate getDataTermine() { return dataTermine; }

    /**
     * @brief Dice se la prenotazione è un'occorrenza di una serie ricorrente.
     */
    public boolean isRicorrente() {
        return idSerie != null;
    }

    /**
     * @brief Restituisce data e ora di inizio.
     */
    public LocalDateTime getInizio() {
        return LocalDateTime.of(data, oraInizio);
    }

    /**
     * @brief Restituisce data e ora di fine.
     */
    public LocalDateTime getFine() {
        return LocalDateTime.of(data, oraFine);
    }

    /**
     * @brief Dice se la prenotazione è conclusa, cioè se la sua fine non è dopo adesso (glossario).
     *
     * Il momento attuale è un parametro, così nei test si possono provare i casi limite.
     *
     * @param[in] adesso momento di riferimento.
     *
     * @return true se getFine() non è successiva ad adesso.
     */
    public boolean isConclusa(LocalDateTime adesso) {
        return !getFine().isAfter(adesso);
    }

    /**
     * @brief Dice se la prenotazione occupa una parte della fascia indicata (ED3.8).
     *
     * È l'unico punto in cui è definita la sovrapposizione: stessa data e
     * oraInizio < fine e inizio < oraFine. Le fasce consecutive non si sovrappongono.
     * Si usa sia per i conflitti sia per la ricerca delle aule disponibili (FI3.1).
     *
     * @param[in] data data della fascia.
     * @param[in] inizio ora di inizio della fascia.
     * @param[in] fine ora di fine della fascia.
     *
     * @pre nessun parametro è null.
     */
    public boolean siSovrappone(LocalDate data, LocalTime inizio, LocalTime fine) {
        return this.data.equals(data) && oraInizio.isBefore(fine) && inizio.isBefore(oraFine);
    }

    /**
     * @brief Dice se questa prenotazione non può coesistere con altra (FI3.4, FI3.5).
     *
     * @param[in] altra prenotazione da confrontare.
     *
     * @return true se le due si sovrappongono e hanno la stessa aula o lo stesso docente.
     */
    public boolean isInConflittoCon(Prenotazione altra) {
        boolean stessaAula = codiceAula.equals(altra.codiceAula);
        boolean stessoDocente = emailDocente.equals(altra.emailDocente);
        return (stessaAula || stessoDocente) && siSovrappone(altra.data, altra.oraInizio, altra.oraFine);
    }

    /**
     * @brief Due prenotazioni sono uguali se hanno stessa aula, data e ora di inizio.
     *
     * Nell'archivio non possono esisterne due così, perché si sovrapporrebbero.
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (other == null || getClass() != other.getClass()) return false;
        Prenotazione prenotazione = (Prenotazione) other;
        return codiceAula.equals(prenotazione.codiceAula) && data.equals(prenotazione.data)
                && oraInizio.equals(prenotazione.oraInizio);
    }

    /**
     * @brief Hash coerente con equals().
     */
    @Override
    public int hashCode() {
        return Objects.hash(codiceAula, data, oraInizio);
    }

    /**
     * @brief Ordinamento per data e ora di inizio, poi per codice dell'aula (FI4.1).
     */
    @Override
    public int compareTo(Prenotazione other) {
        int confronto = getInizio().compareTo(other.getInizio());
        if (confronto == 0) {
            confronto = codiceAula.compareTo(other.codiceAula);
        }
        return confronto;
    }

    /**
     * @brief Restituisce data, orari, aula, docente, tipo e denominazione, usati negli elenchi delle finestre.
     */
    @Override
    public String toString() {
        return data.format(FORMATO_DATA) + " " + oraInizio.format(FORMATO_ORA) + "-" + oraFine.format(FORMATO_ORA)
                + ", aula " + codiceAula + ", " + emailDocente + ", " + tipo + ": " + denominazione;
    }

    private static void aggiungiErroreSe(boolean condizione, String errore, StringBuilder errori) {
        if (condizione) {
            errori.append(errore).append('\n');
        }
    }

    private static boolean isVuoto(String testo) {
        return testo == null || testo.trim().isEmpty();
    }
}
