package org.howard.edu.lsp.finalexam.question2;

/**
 * Concrete product representing a Text document.
 */
public class TextDocument implements Document {

    /**
     * Generates a Text document.
     *
     * @return the message {@code "Generating Text document"}
     */
    @Override
    public String generate() {
        return "Generating Text document";
    }
}
