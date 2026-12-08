package org.howard.edu.lsp.finalexam.question2;

/**
 * Concrete product representing a Word document.
 */
public class WordDocument implements Document {

    /**
     * Generates a Word document.
     *
     * @return the message {@code "Generating Word document"}
     */
    @Override
    public String generate() {
        return "Generating Word document";
    }
}
