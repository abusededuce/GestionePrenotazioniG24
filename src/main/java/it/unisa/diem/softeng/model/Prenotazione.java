package it.unisa.diem.softeng.model;

import it.unisa.diem.softeng.eccezioni.DatiNonValidiException;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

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
 * @invariant codiceAula (in maiuscolo), emailDocente (in minuscolo), tipo, denominazione, data, oraInizio e oraFine non sono null.
 * @invariant denominazione non è vuota.
 * @invariant oraInizio < oraFine (ED3.4).
 * @invariant idSerie e dataTermine sono entrambi null oppure entrambi non null.
 */
public class Prenotazione implements Comparable<Prenotazione>, Serializable {

    /** Formato delle date mostrato all'Operatore (IU4.8). */
    public static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** Formato degli orari mostrato all'Operatore (IU4.8). */
    public static final DateTimeFormatter FORMATO_ORA = DateTimeFormatter.ofPattern("HH:mm");

    private static final long serialVersionUID = 1L;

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
     *         vuota o se oraFine non è successiva a oraInizio.
     */
    public Prenotazione(String codiceAula, String emailDocente, TipoAttivita tipo, String denominazione,
            LocalDate data, LocalTime oraInizio, LocalTime oraFine) throws DatiNonValidiException {
        throw new UnsupportedOperationException();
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
        throw new UnsupportedOperationException();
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
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Restituisce data e ora di inizio.
     */
    public LocalDateTime getInizio() {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Restituisce data e ora di fine.
     */
    public LocalDateTime getFine() {
        throw new UnsupportedOperationException();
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
        throw new UnsupportedOperationException();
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
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Dice se questa prenotazione non può coesistere con altra (FI3.4, FI3.5).
     *
     * @param[in] altra prenotazione da confrontare.
     *
     * @return true se le due si sovrappongono e hanno la stessa aula o lo stesso docente.
     */
    public boolean isInConflittoCon(Prenotazione altra) {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Due prenotazioni sono uguali se hanno stessa aula, data e ora di inizio.
     *
     * Nell'archivio non possono esisterne due così, perché si sovrapporrebbero.
     */
    @Override
    public boolean equals(Object other) {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Hash coerente con equals().
     */
    @Override
    public int hashCode() {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Ordinamento per data e ora di inizio, poi per codice dell'aula (FI4.1).
     */
    @Override
    public int compareTo(Prenotazione other) {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Restituisce data, orari, aula, docente, tipo e denominazione, usati negli elenchi delle finestre.
     */
    @Override
    public String toString() {
        throw new UnsupportedOperationException();
    }
}
