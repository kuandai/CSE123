/**
 * A rudimentary mock-up of a version control system, that can store and order
 * a collection of commits, with name and timestamp.
 * 
 * @author Kuan Dai
 *  CSE 123
 *  P2
 *  TA: Eeshani
 */

package io.cse123hw;
import java.util.*;
import java.text.SimpleDateFormat;

public class LinkedRepository {
    private Commit head;
    private String name;

    /**
     * Constructs `LinkedRepository` with a specified name.
     * 
     * @param name Name to use, must not be null or empty
     * @throws IllegalArgumentException If `name` is null or empty
     */
    public LinkedRepository(String name) {
        if (name == null || name.equals("")) {
            throw new IllegalArgumentException();
        }
        this.name = name;
        this.head = null;
    }

    /**
     * Returns the ID of the most recent commit in the repository.
     * The head represents the latest commit added to the repository.
     * 
     * @return The ID of the most recent commit, or null if the repository is empty
     */
    public String getRepoHead() {
        if (this.head == null) {
            return null;
        } else {
            return this.head.id;
        }
    }

    /**
     * Returns the number of commits currently in the repository.
     * 
     * @return The number of commits in the repository
     */
    public int getRepoSize() {
        int sum = 0;
        for (Commit i = this.head; i != null; i = i.past) {
            sum++;
        }
        return sum;
    }

    /**
     * Returns a string representation of this repository.
     * Format: "<name> - Current head: <head>" if repository has commits
     * or "<name> - No commits" if repository is empty
     * 
     * @return A string representation of the repository
     */
    public String toString() {
        return String.format("%s - %s", this.name, this.head == null ?
                             "No commits" :
                             "Current head: " + this.head.toString());
    }

    /**
     * Checks if a commit with the given ID exists in the repository.
     * 
     * @param targetId The ID to search for
     * @return true if a commit with the given ID exists, false otherwise
     * @throws IllegalArgumentException if targetId is null
     */
    public boolean contains(String targetId) throws IllegalArgumentException{
        if (targetId == null) {
            throw new IllegalArgumentException();
        }
        for (Commit i = this.head; i != null; i = i.past) {
            if (i.id.equals(targetId)) {
                return true; // Match found
            }
        }
        return false; // Match not found
    }

    /**
     * Returns a string containing the n most recent commits in the repository.
     * Each commit is separated by a newline character. If there are less than
     * n commits, all will be returned.
     * 
     * @param n The number of recent commits to return
     * @return A string of the n most recent commits, empty string if repository is empty
     * @throws IllegalArgumentException if n is non-positive
     */
    public String getHistory(int n) throws IllegalArgumentException {
        if (!(n > 0)) {
            throw new IllegalArgumentException();
        }
        String buf = "";
        Commit c = this.head;
        for (int i = 0; i < n && c != null; i++, c = c.past) {
            buf += String.format("%s\n", c.toString());
        }
        return buf;
    }

    /**
     * Creates a new commit with the given message and adds it to the repository.
     * 
     * @param message The commit message
     * @return The ID of the newly created commit
     * @throws IllegalArgumentException if message is null
     */
    public String commit(String message) throws IllegalArgumentException{
        if (message == null) {
            throw new IllegalArgumentException();
        }
        return (this.head = new Commit(message, this.head)).id;
    }

    /**
     * Removes a commit with the specified ID from the repository.
     * Maintains the order of remaining commits by shifting elements.
     * 
     * @param targetId The ID of the commit to remove
     * @return true if the commit was found and removed, false if not found
     * @throws IllegalArgumentException if targetId is null
     */
    public boolean drop(String targetId) throws IllegalArgumentException{
        if (targetId == null) {
            throw new IllegalArgumentException();
        }

        // Repository is empty
        if (this.head == null) {
            return false;
        }

        // Special case: first term is target
        if (this.head.id.equals(targetId)) {
            this.head = this.head.past;
            return true;
        }

        for (Commit i = this.head; i.past != null; i = i.past) {
            if (i.past.id.equals(targetId)) {
                i.past = i.past.past; // Match found, fold list over itself
                return true;
            }
        }
        return false; // Match not found
    }

    /**
     * Merges commits from another repository into this one, maintaining chronological order.
     * After synchronization, the other repository becomes empty and all its commits
     * are moved into this repository. The commits are ordered by their timestamps with
     * the most recent commits first (newer timestamps have higher values).
     * 
     * @param other The repository to synchronize with
     * @throws IllegalArgumentException if other is null
     */
    public void synchronize(LinkedRepository other) throws IllegalArgumentException {
        if (other == null) {
            throw new IllegalArgumentException();
        }
        Commit newHead = null,
               tail = null;

        /**
         * Merge up to an equal length
         *         ╔═══════╗
         * `this`  ║ 0,1,2 ║
         * `other` ║ 0,1,2 ║,3,4
         *         ╚═══════╝
         */
        while (this.head != null && other.head != null) { // Skipped if either is empty
            if (this.head.timeStamp > other.head.timeStamp) { // `this` head newer than `other`
                if (tail == null || newHead == null) { // Uninitialized
                    newHead = this.head;
                    tail = this.head;
                } else { // Tack on to end, move tail up
                    tail.past = (tail = this.head);
                }
                this.head = this.head.past; // Remove top
            } else { // `other` head new than `this` head
                if (tail == null || newHead == null) { // Uninitialized
                    newHead = other.head;
                    tail = other.head;
                } else { // Tack on to end, move tail up
                    tail.past = (tail = other.head);
                }
                other.head = other.head.past; // Remove top
            }
        }

        /**
         * Merge everything else
         *         ╔═══════╗
         * `this`  ║ 0,1,2 ║
         * `other` ║ 0,1,2 ║,3,4 <-- leftovers
         *         ╚═══════╝
         */
        while (this.head != null) {
            if (tail == null || newHead == null) { // Uninitialized
                newHead = this.head;
                tail = this.head;
            } else { // Tack on to end, move tail up
                tail.past = (tail = this.head);
            }
            this.head = this.head.past;
        }
        while (other.head != null) {
            if (tail == null || newHead == null) { // Uninitialized
                newHead = other.head;
                tail = other.head;
            } else { // Tack on to end, move tail up
                tail.past = (tail = other.head);
            }
            other.head = other.head.past;
        }

        // Set `this.head` (`other.head` is already null)
        this.head = newHead;
    }

    /**
     * DO NOT MODIFY
     * A class that represents a single commit in the repository.
     * Commits are characterized by an identifier, a commit message,
     * and the time that the commit was made. A commit also stores
     * a reference to the immediately previous commit if it exists.
     *
     * Staff Note: You may notice that the comments in this 
     * class openly mention the fields of the class. This is fine 
     * because the fields of the Commit class are public. In general, 
     * be careful about revealing implementation details!
     */
    public static class Commit {

        private static int currentCommitID;

        /**
         * The time, in milliseconds, at which this commit was created.
         */
        public final long timeStamp;

        /**
         * A unique identifier for this commit.
         */
        public final String id;

        /**
         * A message describing the changes made in this commit.
         */
        public final String message;

        /**
         * A reference to the previous commit, if it exists. Otherwise, null.
         */
        public Commit past;

        /**
         * Constructs a commit object. The unique identifier and timestamp
         * are automatically generated.
         * @param message A message describing the changes made in this commit. Should be non-null.
         * @param past A reference to the commit made immediately before this
         *             commit.
         */
        public Commit(String message, Commit past) {
            this.id = "" + currentCommitID++;
            this.message = message;
            this.timeStamp = System.currentTimeMillis();
            this.past = past;
        }

        /**
         * Constructs a commit object with no previous commit. The unique
         * identifier and timestamp are automatically generated.
         * @param message A message describing the changes made in this commit. Should be non-null.
         */
        public Commit(String message) {
            this(message, null);
        }

        /**
         * Returns a string representation of this commit. The string
         * representation consists of this commit's unique identifier,
         * timestamp, and message, in the following form:
         *      "[identifier] at [timestamp]: [message]"
         * @return The string representation of this collection.
         */
        @Override
        public String toString() {
            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd 'at' HH:mm:ss z");
            Date date = new Date(timeStamp);

            return id + " at " + formatter.format(date) + ": " + message;
        }

        /**
        * Resets the IDs of the commit nodes such that they reset to 0.
        * Primarily for testing purposes.
        */
        public static void resetIds() {
            Commit.currentCommitID = 0;
        }
    }
}
