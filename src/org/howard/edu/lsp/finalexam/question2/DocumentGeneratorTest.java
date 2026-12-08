package org.howard.edu.lsp.finalexam.question2;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 tests for the refactored document generators and the shared
 * {@link DocumentRegistry}. Because the registry is a singleton shared by
 * all tests, counts are verified relative to an initial value.
 */
public class DocumentGeneratorTest {

    /** Verifies generating PDF produces the expected message. */
    @Test void testPDFGeneration() {
        DocumentGenerator generator = new PdfDocumentGenerator();
        String result = generator.generate();
        assertEquals("Generating PDF document", result);
    }

    /** Verifies generating Word produces the expected message. */
    @Test void testWordGeneration() {
        DocumentGenerator generator = new WordDocumentGenerator();
        String result = generator.generate();
        assertEquals("Generating Word document", result);
    }

    /** Verifies generating Text produces the expected message. */
    @Test void testTextGeneration() {
        DocumentGenerator generator = new TextDocumentGenerator();
        String result = generator.generate();
        assertEquals("Generating Text document", result);
    }

    /** Verifies repeated requests for the registry return the same object. */
    @Test void testSharedRegistryIdentity() {
        DocumentRegistry registry1 = DocumentRegistry.getInstance();
        DocumentRegistry registry2 = DocumentRegistry.getInstance();
        assertNotNull(registry1);
        assertSame(registry1, registry2);
    }

    /** Verifies three documents through different generators increment
     * the shared count by exactly three. Do not assume initial count zero.
     */
    @Test void testApplicationWideDocumentCount() {
        DocumentGenerator generator1 = new PdfDocumentGenerator();
        DocumentGenerator generator2 = new WordDocumentGenerator();
        DocumentGenerator generator3 = new TextDocumentGenerator();

        int initialCount = DocumentRegistry.getInstance().getDocumentCount();
        generator1.generate();
        generator2.generate();
        generator3.generate();
        int finalCount = DocumentRegistry.getInstance().getDocumentCount();

        assertEquals(3, finalCount - initialCount);
        assertEquals(finalCount, generator1.getDocumentCount());
        assertEquals(generator1.getDocumentCount(), generator2.getDocumentCount());
        assertEquals(generator2.getDocumentCount(), generator3.getDocumentCount());
    }

}
