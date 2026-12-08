package org.howard.edu.lsp.finalexam.question2;

/**
 * Singleton that maintains the application-wide count of generated
 * documents. The constructor is private, so the only instance is the one
 * returned by {@link #getInstance()}; every document generator shares it.
 */
public final class DocumentRegistry {

    /** The single, eagerly created registry instance. */
    private static final DocumentRegistry INSTANCE = new DocumentRegistry();

    /** Number of documents successfully generated in the application. */
    private int documentCount = 0;

    /**
     * Private constructor prevents application code from creating
     * additional registry instances.
     */
    private DocumentRegistry() {
    }

    /**
     * Returns the single application-wide registry instance.
     *
     * @return the shared {@code DocumentRegistry}
     */
    public static DocumentRegistry getInstance() {
        return INSTANCE;
    }

    /**
     * Records that one document has been successfully generated.
     */
    public synchronized void recordDocument() {
        documentCount++;
    }

    /**
     * Returns the application-wide number of generated documents.
     *
     * @return the document count
     */
    public synchronized int getDocumentCount() {
        return documentCount;
    }
}
