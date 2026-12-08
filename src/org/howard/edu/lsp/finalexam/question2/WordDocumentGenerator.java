package org.howard.edu.lsp.finalexam.question2;

/**
 * Concrete creator that produces {@link WordDocument} objects.
 */
public class WordDocumentGenerator extends DocumentGenerator {

    /**
     * Creates a new Word document.
     *
     * @return a new {@link WordDocument}
     */
    @Override
    protected Document createDocument() {
        return new WordDocument();
    }
}
