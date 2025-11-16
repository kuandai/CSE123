/**
 * Representation of a BuzzFeed style quiz, in which the user can make selections that
 * will be used to determine a result. The quiz is created from serialized data, and can
 * be modified after creation. Points are awarded per choice the user makes when taking the
 * quiz.
 * 
 * @author Kuan Dai
 *  CSE 123
 *  C3
 *  TA: Eeshani
 */

package io.cse123hw;

import java.io.PrintStream;
import java.util.*;

public class QuizTree {
    public QuizTreeNode root;
    // Global flag to determine if `addQuestion` is finished
    private boolean treeAddNodeIsFinished;

    /**
     * Constructs a QuizTree based on serialized data from a scanner.
     * Each line represents one node. Format documented below:
     * 
     * "Choice" nodes (i.e., nodes that represent a choice between two options) will be written
     * with the two choices separated by a single slash (/) character. When taking the quiz,
     * choosing the option before the slash will move to the left child of the node, whereas
     * choosing the option after the slash will move the right child of the node.
     * For example, red/blue  represents a choice between red and blue, where red is the "left"
     * choice and blue is the "right" choice.
     * No choice will contain a slash.
     * "Result" nodes will be written as the result option, prefixed with the text END:.
     * For example, END:froot loops represents a result node for the result "froot loops"
     * No result will contain the exact text END:. 
     * Both kinds of nodes will have a dash (-) followed by an integer representing the score for that
     * node.
     * None of the questions/answers will ever contain `-` as a character.
     * 
     * Scanner must not be null, lest an exception be thrown
     * 
     * @param inputFile Input scanner
     * @throws IllegalArgumentException if `inputFile` is null
     */
    public QuizTree(Scanner inputFile) {
        if (inputFile == null) {
            throw new IllegalArgumentException();
        }

        this.root = mkQuizTree(inputFile);
    }

    /**
     * Generates a subtree from a scanner. Returns when all nodes are saturated/has a terminal child.
     * 
     * @param in Input scanner
     * @return Tree node generated using scanner
     * @see QuizTree for scanner input format
     */
    private QuizTreeNode mkQuizTree(Scanner in) {
        String next = in.nextLine();

        // Parse line
        String data = next.substring(0, next.indexOf("-"));
        int value = Integer.valueOf(next.substring(next.indexOf("-") + 1));

        QuizTreeNode node = new QuizTreeNode(data, next.indexOf("END") == 0, value);
        
        // Descend if not terminal
        if (!node.isTerminal) {
            node.left = mkQuizTree(in);
            node.right = mkQuizTree(in);
        }

        return node;
    }

    /**
     * Interactive session to take quiz. Each question is presented, differing depending on
     * the users' choices. When the user arrives at a result, the result is printed along with
     * a score.
     * 
     * Scanner must not be null, lest an exception be thrown.
     * 
     * @param console User input
     * @throws IllegalArgumentException if `console` is null
     */
    public void takeQuiz(Scanner console) {
        if (console == null) {
            throw new IllegalArgumentException();
        }
        takeQuiz(console, this.root, 0);
    }

    /**
     * Interactive session to take quiz, starting from any question node. The resulting score is
     * the sum of `score` and any accumulated points.When the user arrives at a result, the result is 
     * printed along with a score.
     * 
     * @param console User input
     * @param question Question node
     * @param score preload score
     */
    private void takeQuiz(Scanner console, QuizTreeNode question, int score) {
        if (!question.isTerminal) {
            String[] choices = question.data.split("/");
            System.out.print(String.format("Do you prefer %s or %s? ",
                               choices[0], choices[1]));
            
            // Fetch choice
            String in = console.nextLine().toLowerCase();
            while(!in.equals(choices[0].toLowerCase()) &&
                  !in.equals(choices[1].toLowerCase())) {
                System.out.println("  Invalid response; try again.");
                System.out.print(String.format("Do you prefer %s or %s? ",
                                choices[0], choices[1]));
                in = console.nextLine().toLowerCase();
            }
            
            
            // Next question
            takeQuiz(console, in.equals(choices[0].toLowerCase()) ?
                     question.left :  // Choice index 0
                     question.right, // Choice index 1;
                     score+=question.value);
        } else { // Quiz ended
            System.out.println(String.format("Your result is: %s", question.data.split(":")[1]));
            // Since `score` only include question values, it is necessary to add outcome value
            System.out.println(String.format("Your score is: %d", score + question.value));
        }
    }

    /**
     * Export the quiz into a stream
     * 
     * @param outputFile Stream to which the result should be given to
     * @see QuizTree for stream format
     */
    public void export(PrintStream outputFile) {
        for (String line : export(this.root)) {
            outputFile.println(line);
        }
    }

    /**
     * Generate a list of node representations, children to a given node.
     * 
     * @param node Given node
     * @return List containing each of the children of the given node
     * @see QuizTree for format specification
     */
    private List<String> export(QuizTreeNode node) {
        List<String> result = new ArrayList<>();
        result.add(String.format("%s-%d", node.data, node.value));
        if (!node.isTerminal) {
            result.addAll(export(node.left));
            result.addAll(export(node.right));
        }
        return result;
    }

    /**
     * Replace a result with a question, along with two results depending on which answer was
     * selected. If a matching result is not found, nothing is done.
     * 
     * @param toReplace Result to be replaced
     * @param choices Choices for the new question that replaces `toReplace`
     * @param leftResult Result given for the first answer
     * @param rightResult Result given for the second answer
     */
    public void addQuestion(String toReplace, String choices,
                        String leftResult, String rightResult) {
        // Edge case: `this.root` is terminal, and one to replace
        if (this.root.isTerminal && this.root.data.split(":")[1].toLowerCase().equals(toReplace.toLowerCase())) {
            // Replace root node
            String data = choices.split("-")[0];
            int value = Integer.valueOf(choices.split("-")[1]);
            this.root = new QuizTreeNode(data, false, value);

            // Make children
            String leftData = leftResult.split("-")[0];
            String rightData = rightResult.split("-")[0];
            int leftValue = Integer.valueOf(leftResult.split("-")[1]);
            int rightValue = Integer.valueOf(rightResult.split("-")[1]);
            this.root.left = new QuizTreeNode(String.format("END:%s", leftData),
                                                    true, leftValue);
            this.root.right = new QuizTreeNode(String.format("END:%s", rightData),
                                                    true, rightValue);
        } else {
            this.treeAddNodeIsFinished = false;
            addQuestion(toReplace, choices, leftResult, rightResult, this.root);
        }
    }

    /**
     * Replace a result child to a given node with a question, along
     * with two results depending on which answer was selected. If 
     * a matching result is not found, nothing is done.
     * 
     * @param toReplace Result to be replaced
     * @param choices Choices for the new question that replaces `toReplace`
     * @param leftResult Result given for the first answer
     * @param rightResult Result given for the second answer
     * @param node Tree node under which to act on
     */
    private void addQuestion(String toReplace, String choices,
                        String leftResult, String rightResult,
                        QuizTreeNode node) {
        if (!this.treeAddNodeIsFinished) {
            String data = choices.split("-")[0];
            int value = Integer.valueOf(choices.split("-")[1]);
            if (!node.isTerminal) { // Stops at second-to-last layer from bottom, guarantees children
                if (node.left.isTerminal) {
                    if (node.left.data.toLowerCase().split(":")[1].equals(toReplace.toLowerCase())) {
                        // Target aquired, replace
                        node.left = new QuizTreeNode(data, false, value);
                        String leftData = leftResult.split("-")[0];
                        String rightData = rightResult.split("-")[0];
                        int leftValue = Integer.valueOf(leftResult.split("-")[1]);
                        int rightValue = Integer.valueOf(rightResult.split("-")[1]);
                        node.left.left = new QuizTreeNode(String.format("END:%s", leftData),
                                                            true, leftValue);
                        node.left.right = new QuizTreeNode(String.format("END:%s", rightData),
                                                            true, rightValue);
                        this.treeAddNodeIsFinished = true; // kill recursive execution (no return from void)
                    }
                } else { // Not terminal, propagate
                    addQuestion(toReplace, choices, leftResult, rightResult, node.left);
                }
                if (node.right.isTerminal) {
                    if (node.right.data.toLowerCase().split(":")[1].equals(toReplace.toLowerCase())) {
                        // Target aquired, replace
                        node.right = new QuizTreeNode(data, false, value);
                        String leftData = leftResult.split("-")[0];
                        String rightData = rightResult.split("-")[0];
                        int leftValue = Integer.valueOf(leftResult.split("-")[1]);
                        int rightValue = Integer.valueOf(rightResult.split("-")[1]);
                        node.right.left = new QuizTreeNode(String.format("END:%s", leftData),
                                                            true, leftValue);
                        node.right.right = new QuizTreeNode(String.format("END:%s", rightData),
                                                            true, rightValue);
                        this.treeAddNodeIsFinished = true; // kill recursive execution (no return from void)
                    }
                } else { // Not terminal, propagate
                    addQuestion(toReplace, choices, leftResult, rightResult, node.right);
                }
            }
        }
    }

    /**
     * Interactive session to take quiz with creative extension 1 applied. Each question is
     * presented, differing depending on the users' choices. When the user arrives at a result,
     * the result is printed along with a score.
     * 
     * Scanner must not be null, lest an exception be thrown.
     * 
     * @param console User input
     * @throws IllegalArgumentException if `console` is null
     */
    public void creativeExtension(Scanner console) {
        System.out.print("What is your cutoff? ");
        while (!console.hasNextInt()) {
            System.out.print("\nPlease enter a valid number. ");
        }
        int cutoff = console.nextInt();
        console.nextLine(); // Consume the newline
        creativeExtension(console, this.root, 0, cutoff);
    }

    /**
     * Interactive session to take quiz, starting from any question node. The resulting score is
     * the sum of `score` and any accumulated points.When the user arrives at a result, the result
     * is printed along with a score. The user can make `questionsLeft` selections, after which
     * selections will be made automatically. If `questionsLeft` is less than 0, the user cannot
     * make selections.
     * 
     * @param console User input
     * @param question Question node
     * @param score preload score
     * @param questionsLeft number of questions user can answer. Equivalent to 0 if less than 0
     */
    private void creativeExtension(Scanner console, QuizTreeNode question, int score, int questionsLeft) {
        if (!question.isTerminal) {
            if (questionsLeft == 0) { // Cutoff message
                System.out.println("You have reached the cutoff.");
            }
            String[] choices = question.data.split("/");
            String in;
            if (questionsLeft > 0) {
                System.out.print(String.format("Do you prefer %s or %s? ",
                                   choices[0], choices[1]));
                in = console.nextLine().toLowerCase();
            } else { // Cutoff reached, choose randomly
                in = Math.random() < 0.5 ? choices[0].toLowerCase() : choices[1].toLowerCase();
            }
            while(!in.equals(choices[0].toLowerCase()) &&
                  !in.equals(choices[1].toLowerCase())) {
                System.out.println("  Invalid response; try again.");
                System.out.print(String.format("Do you prefer %s or %s? ",
                                   choices[0], choices[1]));
                in = console.nextLine().toLowerCase();
            }
            
            
            // Next question
            creativeExtension(console, in.equals(choices[0].toLowerCase()) ?
                     question.left :  // Choice index 0
                     question.right, // Choice index 1;
                     score+=question.value,
                     questionsLeft - 1);
        } else { // Quiz ended
            String resultTemplate = questionsLeft > 0 ? "Your result is: %s" : "Your randomized result is: %s";
            System.out.println(String.format(resultTemplate, question.data.split(":")[1]));
            // Since `score` only include question values, it is necessary to add outcome value
            System.out.println(String.format("Your score is: %d", score + question.value));
        }
    }

    public static class QuizTreeNode {
        public final String data;
        public final boolean isTerminal;
        public final int value;
        public QuizTreeNode left,
                            right;

        public QuizTreeNode(String data, boolean isTerminal, int value) {
            if (data == null) {
                throw new IllegalArgumentException();
            }
            this.data = data;
            this.isTerminal = isTerminal;
            this.value = value;
        }
    }
}
