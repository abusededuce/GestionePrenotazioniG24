package it.unisa.diem.softeng.persistenza;

import it.unisa.diem.softeng.eccezioni.ArchivioException;
import it.unisa.diem.softeng.model.Archivio;
import it.unisa.diem.softeng.model.Persistenza;
import java.io.File;

/**
 * @brief Salva e carica l'archivio su un file locale con la serializzazione Java (ED4.1).
 *
 * L'intero oggetto Archivio viene scritto con ObjectOutputStream e riletto con
 * ObjectInputStream: non serve inventare un formato né scrivere un parser
 * (KISS). Il file non è pensato per essere letto o modificato a mano.
 */
public class ArchivioFile implements Persistenza {

    private final File file;

    /**
     * @brief Crea la persistenza su un file.
     *
     * @param[in] file file dell'archivio; può non esistere ancora.
     *
     * @pre file != null
     */
    public ArchivioFile(File file) {
        this.file = file;
    }

    /** @brief Restituisce il file dell'archivio. */
    public File getFile() { return file; }

    /**
     * @brief Legge l'archivio dal file.
     *
     * @return l'archivio letto, oppure un archivio vuoto se il file non esiste (ED4.2).
     *
     * @throws ArchivioException se il file esiste ma non si può leggere o non
     *         contiene un archivio (ED4.5); il file non viene modificato.
     */
    @Override
    public Archivio carica() throws ArchivioException {
        throw new UnsupportedOperationException();
    }

    /**
     * @brief Scrive l'archivio sul file, sostituendo il contenuto precedente.
     *
     * @param[in] archivio archivio da salvare.
     *
     * @throws ArchivioException se il file non si può scrivere.
     */
    @Override
    public void salva(Archivio archivio) throws ArchivioException {
        throw new UnsupportedOperationException();
    }
}
