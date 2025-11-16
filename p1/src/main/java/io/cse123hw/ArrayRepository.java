/**
 * A rudimentary mock-up of a version control system, that can store and order
 * a collection of commits, with name and timestamp.
 * 
 * @author Kuan Dai
 *  CSE 123
 *  P1
 *  TA: Eeshani
 */

package io.cse123hw;
import java.util.*;
import java.text.SimpleDateFormat;

public class ArrayRepository {

    public static final int DEFAULT_CAPACITY = 10;
    private Commit[] log;
    private int top = 0; // Index of first unoccupied element
    private String name;
    
    /**
     * Constructs `ArrayRepository` with a specified name.
     * 
     * @param name Name to use, must not be null or empty
     * @throws IllegalArgumentException If `name` is null or empty
     */
    public ArrayRepository(String name) throws IllegalArgumentException {
        if (name == null || name.equals("")) {
            throw new IllegalArgumentException();
        }
        this.name = name;
        this.log = new Commit[DEFAULT_CAPACITY];
    }

    /**
     * Returns the ID of the most recent commit in the repository.
     * The head represents the latest commit added to the repository.
     * 
     * @return The ID of the most recent commit, or null if the repository is empty
     */
    public String getRepoHead() {
        if (this.top == 0) {
            return null;
        }
        return this.log[this.top - 1].id;
    }

    /**
     * Returns the number of commits currently in the repository.
     * 
     * @return The number of commits in the repository
     */
    public int getRepoSize() {
        return this.top;
    }

    /**
     * Returns a string representation of this repository.
     * Format: "<name> - Current head: <head>" if repository has commits
     * or "<name> - No commits" if repository is empty
     * 
     * @return A string representation of the repository
     */
    public String toString() {
        return String.format("%s - %s", this.name, this.top == 0 ?
                             "No commits" :
                             "Current head: " + this.log[this.top - 1].toString());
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
        for (int i = 0; i < this.top; i++) {
            if (this.log[i].id.equals(targetId)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns a string containing the n most recent commits in the repository.
     * If there are less than n commits, than all of them are returned.
     * Each commit is separated by a newline character.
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
        for (int i = this.top - 1; i >= 0 && i >= this.top - n; i--) {
            buf += String.format("%s\n", this.log[i].toString());
        }
        return buf;
        // Alternative approach: (No expensive string concatenation, at expense of memory)
        // if (this.top == 0) {
        //     return ""; // No object creation overhead of `history`
        // }
        // List<String> history = new ArrayList<>(n);
        // int length = 0;
        // for (int i = this.top - 1; i >= 0 && i >= this.top - n; i--) {
        //     // `Commit.toString` has nontrivial cost due to date string formatting,
        //     // call once per object.
        //     history.add(this.log[i].toString());
        //     length += history.get(history.size() - 1).length();
        // }
        // char[] buf = new char[length + history.size()]; // Account for newlines
        // int counter = 0;
        // for (String entry : history) {
        //     for (int i = 0; i < entry.length(); i++) {
        //         buf[counter] = entry.charAt(i);
        //         counter++;
        //     }
        //     buf[counter] = '\n';
        //     counter++;
        // }
        // return new String(buf);
    }

    /**
     * Creates a new commit with the given message and adds it to the repository,
     * timestamped at time of function call
     * 
     * @param message The commit message
     * @return The ID of the newly created commit
     * @throws IllegalArgumentException if message is null
     */
    public String commit(String message) throws IllegalArgumentException{
        if (message == null) {
            throw new IllegalArgumentException();
        }
        // Expand
        if (this.top == this.log.length) {
            Commit[] newLog = new Commit[this.log.length * 2];
            for (int i = 0; i < this.log.length; i++) {
                newLog[i] = this.log[i];
            }
            this.log = newLog;
        }
        return (this.log[this.top++] = new Commit(message)).id;
    }

    /**
     * Removes a commit with the specified ID from the repository, while
     * maintaining order of commits around the removed.
     * 
     * @param targetId The ID of the commit to remove
     * @return true if the commit was found and removed, false if not found
     * @throws IllegalArgumentException if targetId is null
     */
    public boolean drop(String targetId) throws IllegalArgumentException{
        if (targetId == null) {
            throw new IllegalArgumentException();
        }

        // Find index of target
        int targetIndex = -1;
        boolean halt = false;
        for (int i = 0; i < this.top && !halt; i++) {
            if (this.log[i].id.equals(targetId)) {
                targetIndex = i;
                halt = true;
            }
        }
        if (!halt) {
            return false;
        }

        // Overwrite
        for (int i = targetIndex; i < this.top - 1; i++) {
            this.log[i] = this.log[i + 1];
        }
        this.top--;
        return true;
    }

    /**
     * Merges commits from another repository into this one, maintaining chronological order.
     * After synchronization, the other repository becomes empty and all its commits
     * are moved into this repository.
     * 
     * @param other The repository to synchronize with
     * @throws IllegalArgumentException if other is null
     */
    public void synchronize(ArrayRepository other) throws IllegalArgumentException {
        if (other == null) {
            throw new IllegalArgumentException();
        }
        if (!(other.top == 0)) {
            Commit[] newLog = new Commit[this.top + other.top + DEFAULT_CAPACITY];
            int newTop = 0;
            int thisTop = 0,
                otherTop = 0;
            while (thisTop < this.top && otherTop < other.top) {
                // Copy the lowest one into new buffer && increment
                if (this.log[thisTop].timeStamp > other.log[otherTop].timeStamp) {
                    newLog[newTop++] = other.log[otherTop++];
                } else {
                    newLog[newTop++] = this.log[thisTop++];
                }
            }

            // Copy remaining buffer
            while (thisTop < this.top) {
                newLog[newTop++] = this.log[thisTop++];
            }
            while (otherTop < other.top) {
                newLog[newTop++] = other.log[otherTop++];
            }

            // Write to this.log
            this.log = newLog;
            this.top = newTop;
        }

        // Clear other
        other.top = 0;
    }

    /**
     * DO NOT MODIFY
     * A class that represents a single commit in the repository.
     * Commits are characterized by an identifier, a commit message,
     * and the time that the commit was made.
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
         * Constructs a commit object. The unique identifier and timestamp
         * are automatically generated.
         * @param message A message describing the changes made in this commit. Should be non-null.
         */
        public Commit(String message) {
            this.id = "" + currentCommitID++;
            this.message = message;
            this.timeStamp = System.currentTimeMillis();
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
