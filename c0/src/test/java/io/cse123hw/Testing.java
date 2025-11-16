/**
 * @author Kuan Dai
 * CSE 123
 * C0
 * TA: Eeshani
 */

package io.cse123hw;
import org.junit.jupiter.api.*;

import io.cse123hw.SearchClient;

import static org.junit.jupiter.api.Assertions.*;

import java.io.FileNotFoundException;
import java.util.*;

public class Testing {

    @Test
    @DisplayName("Book string, list constructor")
    public void testBookStringList() {
        Book book = new Book("Title", List.of("Author 1", "Author 2"), new Scanner("Content"));

        assertEquals("Title", book.getTitle());
        assertEquals(List.of("Author 1", "Author 2"), book.getArtists());
        assertEquals("Title by [Author 1, Author 2]", book.toString());
        assertEquals(List.of("Content"), book.getContent());
    }

    @Test
    @DisplayName("getNumRatings")
    public void testNumRatings() {
        Book book = new Book("Title", List.of("Author"), new Scanner("Content"));
        
        assertEquals(0, book.getNumRatings());

        book.addRating(1);
        assertEquals(1, book.getNumRatings());

        book.addRating(1);
        assertEquals(2, book.getNumRatings());

        
    }

    @Test
    @DisplayName("getAvgRating")
    public void testAvgRatings() {
        Book book = new Book("Title", List.of("Author"), new Scanner("Content"));
        assertEquals(0d, book.getAverageRating());

        book.addRating(4);
        assertEquals(4d, book.getAverageRating());

        book.addRating(5);
        assertEquals(4.5d, book.getAverageRating());

        
    }

    @Test
    @DisplayName("createIndex tests")
    public void testInvertedIndex() {
        Book mistborn = new Book("Mistborn", List.of("Brandon Sanderson"),
                                 new Scanner("Epic fantasy worldbuildling content"));
        Book farenheit = new Book("Farenheit 451", List.of("Ray Bradbury"),
                                  new Scanner("Realistic \"sci-fi\" content"));
        Book hobbit = new Book("The Hobbit", List.of("J.R.R. Tolkein"),
                               new Scanner("Epic fantasy quest content"));
        
        List<Media> books = List.of(mistborn, farenheit, hobbit);
        Map<String, Set<Media>> index = SearchClient.createIndex(books);
        
        assertTrue(index.containsKey("\"sci-fi\""));
        assertFalse(index.containsKey("sci-fi"));

        Set<Book> expected = Set.of(mistborn, hobbit);
        assertEquals(expected, index.get("fantasy"));
    }

    
    @Test
    @DisplayName("largeInvertedIndex")
    public void testLargeInvertedIndex() throws FileNotFoundException {
        List<Media> media = new ArrayList<>(SearchClient.loadBooks());
        Map<String, Set<Media>> index = SearchClient.createIndex(media);
        
        Media gatsby = null,
              doriangray = null,
              waroftheworlds = null;
        for (Media document : media) {
            if (document.getTitle().equals("The Great Gatsby")) {
                gatsby = document;
            } else if (document.getTitle().equals("The Picture of Dorian Gray")) {
                doriangray = document;
            } else if (document.getTitle().equals("The War of the Worlds")) {
                waroftheworlds = document;
            }
        }
        
        Set<Media> expectedResult = new HashSet<>();

        expectedResult.add(gatsby);
        expectedResult.add(doriangray);
        assertEquals(expectedResult, SearchClient.search(index, "sentinel0"));
    }
}
