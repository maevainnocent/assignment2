package org.howard.edu.lsp.finalexam.question2;

/**
 * Product abstraction of the Factory Method pattern: a document that can
 * be generated. Generation is represented by a descriptive string.
 */
public interface Document {

    /**
     * Generates this document.
     *
     * @return a message describing the generated document
     */
    String generate();
}
