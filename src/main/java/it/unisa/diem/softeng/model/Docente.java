package it.unisa.diem.softeng.model;

import it.unisa.diem.softeng.eccezioni.DatiNonValidiException;
import java.io.Serializable;

/**
 * @brief Docente responsabile delle prenotazioni (ED2.1).
 *
 * Come Aula, la classe è immutabile: la modifica di nome e cognome (FI2.2)
 * crea un nuovo oggetto con la stessa e-mail.
 *
 * @invariant email, nome e cognome non sono null né vuoti (ED2.1).
 * @invariant email è in minuscolo e termina con DOMINIO_EMAIL (ED2.2, ED2.3).
 */
public class Docente implements Comparable<Docente>, Serializable {

    /** Dominio istituzionale con cui deve terminare l'e-mail (ED2.3). */
    public static final String DOMINIO_EMAIL = "@unisa.it";

    private static final long serialVersionUID = 1L;

    private static final String ERRORE_EMAIL = "L'e-mail è obbligatoria.";
    private static final String ERRORE_FORMATO_EMAIL = "L'e-mail deve avere la forma nome" + DOMINIO_EMAIL
            + ", senza spazi.";
    private static final String ERRORE_NOME = "Il nome è obbligatorio.";
    private static final String ERRORE_COGNOME = "Il cognome è obbligatorio.";

    private final String email;
    private final String nome;
    private final String cognome;

    /**
     * @brief Crea un docente controllando tutti i vincoli sui dati.
     *
     * @param[in] email e-mail istituzionale; spazi iniziali e finali tolti, convertita in minuscolo.
     * @param[in] nome nome del docente.
     * @param[in] cognome cognome del docente.
     *
     * @post getEmail().equals(email.trim().toLowerCase())
     *
     * @throws DatiNonValidiException se un campo è null o vuoto, oppure se l'e-mail
     *         non ha la forma parte-locale@unisa.it con parte locale senza spazi.
     */
    public Docente(String email, String nome, String cognome) throws DatiNonValidiException {
        StringBuilder errori = new StringBuilder();
        if (isVuoto(email)) {
            errori.append(ERRORE_EMAIL).append('\n');
        } else if (!isEmailIstituzionale(email.trim().toLowerCase())) {
            errori.append(ERRORE_FORMATO_EMAIL).append('\n');
        }
        if (isVuoto(nome)) {
            errori.append(ERRORE_NOME).append('\n');
        }
        if (isVuoto(cognome)) {
            errori.append(ERRORE_COGNOME).append('\n');
        }
        if (errori.length() > 0) {
            throw new DatiNonValidiException(errori.toString().trim());
        }
        this.email = email.trim().toLowerCase();
        this.nome = nome.trim();
        this.cognome = cognome.trim();
    }

    /** @brief Restituisce l'e-mail del docente, in minuscolo. */
    public String getEmail() { return email; }

    /** @brief Restituisce il nome del docente. */
    public String getNome() { return nome; }

    /** @brief Restituisce il cognome del docente. */
    public String getCognome() { return cognome; }

    /**
     * @brief Due docenti sono uguali se hanno la stessa e-mail (ED2.2).
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (other == null || getClass() != other.getClass()) return false;
        Docente docente = (Docente) other;
        return email.equals(docente.email);
    }

    /**
     * @brief Hash coerente con equals(), calcolato sull'e-mail.
     */
    @Override
    public int hashCode() {
        return email.hashCode();
    }

    /**
     * @brief Ordinamento  per cognome, poi nome (senza distinguere maiuscole), poi e-mail (FI2.5).
     */
    @Override
    public int compareTo(Docente other) {
        int confronto = cognome.compareToIgnoreCase(other.cognome);
        if (confronto == 0) {
            confronto = nome.compareToIgnoreCase(other.nome);
        }
        if (confronto == 0) {
            confronto = email.compareTo(other.email);
        }
        return confronto;
    }

    /**
     * @brief Restituisce "Cognome Nome (email)", usato negli elenchi a scelta della GUI.
     */
    @Override
    public String toString() {
        return cognome + " " + nome + " (" + email + ")";
    }

    // la parte locale deve esserci e non avere spazi né altre @ (ED2.3)
    private static boolean isEmailIstituzionale(String email) {
        if (!email.endsWith(DOMINIO_EMAIL)) {
            return false;
        }
        String parteLocale = email.substring(0, email.length() - DOMINIO_EMAIL.length());
        return !parteLocale.isEmpty() && !parteLocale.matches(".*[\\s@].*");
    }

    private static boolean isVuoto(String testo) {
        return testo == null || testo.trim().isEmpty();
    }
}
