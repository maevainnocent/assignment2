package org.howard.edu.lsp.finalexam.question2;

/**
 * Concrete product representing a PDF document.
 */
public class PdfDocument implements Document {

    /**
     * Generates a PDF document.
     *
     * @return the message {@code "Generating PDF document"}
     */
    @Override
    public String generate() {
        return "Generating PDF document";
    }
}
