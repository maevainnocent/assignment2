package org.howard.edu.lsp.finalexam.question2;

/**
 * Abstract creator of the Factory Method pattern. Defines the document
 * generation workflow and defers the choice of which {@link Document} to
 * create to subclasses through {@link #createDocument()}.
 * <p>
 * All generators record successful generations in the single shared
 * {@link DocumentRegistry}.
 */
public abstract class DocumentGenerator {

    /**
     * Factory method that creates the document produced by this generator.
     *
     * @return a new document
     */
    protected abstract Document createDocument();

    /**
     * Generates a document and records it in the shared registry. The
     * count is incremented exactly once, and only after the document has
     * been generated successfully.
     *
     * @return a message describing the generated document
     */
    public String generate() {
        String result = createDocument().generate();
        DocumentRegistry.getInstance().recordDocument();
        return result;
    }

    /**
     * Returns the application-wide number of generated documents, which is
     * the same for every generator.
     *
     * @return the shared document count
     */
    public int getDocumentCount() {
        return DocumentRegistry.getInstance().getDocumentCount();
    }
}
