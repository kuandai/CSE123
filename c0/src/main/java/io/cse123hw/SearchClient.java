/**
 * Simple CLI interface with unigram indexer.
 *
 * @author Kuan Dai
 *     CSE 123
 *     C0
 *     TA: Eeshani
 */

package io.cse123hw;

import java.io.*;
import java.util.*;

// This class allows users to find and rate books within BOOK_DIRECTORY
// containing certain terms
public class SearchClient {
    public static final String BOOK_DIRECTORY = "./books";
    private static final Random RAND = new Random();

    // Some class constants you can play around with to give random ratings to the
    // uploaded books!
    public static final int MIN_RATING = 1;
    public static final int MAX_RATING = 5;
    public static final int MIN_NUM_RATINGS = 1;
    public static final int MAX_NUM_RATINGS = 100;

    // Entry point
    public static void main(String[] args) throws FileNotFoundException {
        Scanner console = new Scanner(System.in);
        List<Media> media = new ArrayList<>(loadBooks());

        Map<String, Set<Media>> index = createIndex(media);

        System.out.println("Welcome to the CSE 123 Search Engine!");
        String command = "";
        while (!command.equalsIgnoreCase("quit")) {
            System.out.println("What would you like to do? [Search, Rate, Quit]");
            System.out.print("> ");
            command = console.nextLine();

            if (command.equalsIgnoreCase("search")) {
                searchQuery(console, index);
            } else if (command.equalsIgnoreCase("rate")) {
                addRating(console, media);
            } else if (!command.equalsIgnoreCase("quit")) {
                System.out.println("Invalid command, please try again.");
            }
        }
        System.out.println("See you next time!");
    }

    /**
     * Generates an in-memory unigram reverse index given a collection of documents.
     * Tokens are case-insensitive.
     *
     * @param documents input collection of documents
     * @return Reverse index of token -> documents
     */
    public static Map<String, Set<Media>> createIndex(List<Media> documents) {
        Map<String, Set<Media>> index = new TreeMap<>();
        for (Media document : documents) {
            List<String> content = document.getContent();
            for (String rawToken : content) {
                String token = rawToken.toLowerCase();
                if (!index.containsKey(token)) { // Add new pair if not present
                    index.put(token, new HashSet<Media>(Set.of(document)));
                } else { // Insert into existing pair
                    Set<Media> target = index.get(token);
                    target.add(document);
                }
            }
        }
        return index;
    }

    /**
     * Search a reverse index for a list of applicable documents.
     *
     * @param index Reverse index
     * @param query target string
     * @return Set of documents containing the string.
     */
    public static Set<Media> search(Map<String, Set<Media>> index, String query) {
        Scanner queryTokenScanner = new Scanner(query);
        Set<Media> searchResults;
        if (queryTokenScanner.hasNext()) {
            String token = queryTokenScanner.next();
            if (!index.containsKey(token)) {
                queryTokenScanner.close();
                return new TreeSet<>();
            }
            searchResults = new TreeSet<>(index.get(token));
        } else {
            queryTokenScanner.close();
            return new TreeSet<>();
        }
        while (queryTokenScanner.hasNext()) { // Intersection of all sets
            String token = queryTokenScanner.next();
            if (!index.containsKey(token)) {
                queryTokenScanner.close();
                return new TreeSet<>();
            }
            searchResults.retainAll(index.get(token));
        }

        queryTokenScanner.close();
        return searchResults;
    }

    // Allows the user to search a specific query using the provided 'index' to find
    // appropraite
    // Media entries.
    //
    // Parameters:
    // console - the Scanner to get user input from. Should be non-null
    // index - an inverted index mapping terms to the Set of media containing those
    // terms.
    // Should be non-null
    public static void searchQuery(Scanner console, Map<String, Set<Media>> index) {
        System.out.println("Enter query:");
        System.out.print("> ");
        String query = console.nextLine();

        Set<Media> result = search(index, query);

        if (result.isEmpty()) {
            System.out.println("\tNo results!");
        } else {
            for (Media m : result) {
                System.out.println("\t" + m.toString());
            }
        }
    }

    // Allows the user to add a rating to one of the options wthin 'media'
    //
    // Parameters:
    // console - the Scanner to get user input from. Should be non-null.
    // media - list of all media options loaded into the search engine. Should be
    // non-null.
    public static void addRating(Scanner console, List<Media> media) {
        for (int i = 0; i < media.size(); i++) {
            System.out.println("\t" + i + ": " + media.get(i).toString());
        }
        System.out.println("What would you like to rate (enter index)?");
        System.out.print("> ");
        int choice = Integer.parseInt(console.nextLine());
        if (choice < 0 || choice >= media.size()) {
            System.out.println("Invalid choice");
        } else {
            System.out.println("Rating [" + media.get(choice).getTitle() + "]");
            System.out.println("What rating would you give?");
            System.out.print("> ");
            int rating = Integer.parseInt(console.nextLine());
            media.get(choice).addRating(rating);
        }
    }

    // Loads all books from BOOK_DIRECTORY. Assumes that each book starts with two
    // lines -
    // "Title: " which is followed by the book's title
    // "Author: " which is followed by the book's author
    //
    // Returns:
    // A list of all book objects corresponding to the ones located in
    // BOOK_DIRECTORY
    public static List<Media> loadBooks() throws FileNotFoundException {
        List<Media> ret = new ArrayList<>();

        File dir = new File(BOOK_DIRECTORY);
        for (File f : dir.listFiles()) {
            Scanner sc = new Scanner(f, "utf-8");
            String title = sc.nextLine().substring("Title: ".length());
            List<String> author = List.of(sc.nextLine().substring("Author: ".length()));

            Media book = new Book(title, author, sc);

            // Adds random ratings to 'book' based on the class constants.
            // Feel free to comment this out.
            int minRating = RAND.nextInt(MAX_RATING - MIN_RATING + 1) + MIN_RATING;
            addRatings(minRating, 
                    Math.min(MAX_RATING, RAND.nextInt(MAX_RATING - minRating + 1) + minRating),
                    RAND.nextInt(MAX_NUM_RATINGS - MIN_NUM_RATINGS) + MIN_NUM_RATINGS, book);
            ret.add(book);
        }

        return ret;
    }

    // Adds ratings to the provided media numRatings amount of times. Each rating is
    // a random int
    // between minRating and maxRating (inclusive).
    private static void addRatings(int minRating, int maxRating, int numRatings, Media media) {
        for (int i = 0; i < numRatings; i++) {
            media.addRating(RAND.nextInt(maxRating - minRating + 1) + minRating);
        }
    }
}
