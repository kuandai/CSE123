/**
 * Class representation of a Book
 * Stores authors, ratings, and content of the text
 * Can be compared to other objects of same type
 *
 * @author Kuan Dai
 *     CSE 123
 *     C0
 *     TA: Eeshani
 */

package io.cse123hw;

import java.text.DecimalFormat;
import java.util.*;

public class Book implements Media, Comparable<Book> {
    // --- Members --- //
    private String title;
    private List<String> authors;
    private List<String> tokenBuf;
    private List<Integer> ratings;
    private int sumRatings;

    // --- Constructor --- //
    public Book(String title, List<String> authors, Scanner content) {
        // Initialize members
        this.title = title;
        this.authors = authors;
        this.tokenBuf = new LinkedList<>();
        this.ratings = new ArrayList<>();
        this.sumRatings = 0;

        // Drain the scanner
        while (content.hasNext()) {
            tokenBuf.add(content.next());
        }
    }

    // --- Methods --- //
    /**
     * Gets the title of the book
     * 
     * @return the title
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * Gets the list of authors of the book
     * 
     * @return list of authors
     */
    public List<String> getArtists() {
        return this.authors;
    }

    /**
     * Gets the content of the book
     * 
     * @return content of the book, as a list
     */
    public List<String> getContent() {
        return this.tokenBuf;
    }

    /**
     * Adds a rating score to this book
     * 
     * @param score the rating score to add
     */
    public void addRating(int score) {
        this.ratings.add(score);
        this.sumRatings += score;
    }

    /**
     * Gets the number of ratings for this book
     * 
     * @return the number of ratings
     */
    public int getNumRatings() {
        return this.ratings.size();
    }

    /**
     * Calculates and returns the average rating for this book
     * 
     * @return the average rating, or 0 if no ratings exist
     */
    public double getAverageRating() {
        return this.getNumRatings() == 0 ? 0 : (double) this.sumRatings / this.getNumRatings();
    }

    /**
     * Returns `Book` object as string, in form
     * "{title} by {artists}: {average rating} ({number of ratings} ratings)"
     * 
     * If there are no ratings, String is returned in form
     * "{title} by {artists}"
     * 
     * @return string representation of `Book`
     */
    @Override
    public String toString() {
        if (this.getNumRatings() != 0) {
            DecimalFormat truncatedFormat = new DecimalFormat("0.00");
            String avgStr = truncatedFormat.format(getAverageRating());
            return String.format("%s by %s: %s (%d ratings)",
                                 this.getTitle(),
                                 this.getArtists().toString(),
                                 avgStr,
                                 this.getNumRatings());
        }
        // Continues if false
        return String.format("%s by %s", this.getTitle(), this.getArtists().toString());
    }

    /**
     * Compares books based on their hash codes.
     *
     * @param other the Book to compare to
     * @return a negative integer, zero, or a positive integer as this object
     *         is less than, equal to, or greater than the specified object.
     */
    public int compareTo(Book other) {
        return Integer.compare(this.hashCode(), other.hashCode());
    }

    /**
     * Returns hash code value for this object.
     *
     * @return hash code value for this object
     */
    @Override
    public int hashCode() {
        return title.hashCode() ^ authors.hashCode() ^ tokenBuf.hashCode() ^ ratings.hashCode();
    }
}