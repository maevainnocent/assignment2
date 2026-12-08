package org.howard.edu.lsp.finalexam.question2;

/**
 * Concrete creator that produces {@link PdfDocument} objects.
 */
public class PdfDocumentGenerator extends DocumentGenerator {

    /**
     * Creates a new PDF document.
     *
     * @return a new {@link PdfDocument}
     */
    @Override
    protected Document createDocument() {
        return new PdfDocument();
    }
}
