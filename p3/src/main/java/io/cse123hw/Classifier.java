/**
 * This class implements text classifier that can be trained from labeled data.
 * Trained models can be exported as serialized data, which can be reconstructed
 * back into a new `Classifier` object.
 * 
 * @author Kuan Dai
 *  CSE 123
 *  P3
 *  TA: Eeshani
 */

package io.cse123hw;
import java.io.*;
import java.util.*;

public class Classifier {
    private ClassifierNode root;

    /**
     * Constructs a new Classifier using serialized data, as per the specifications
     * documented by `save`
     * 
     * @param sc Scanner containing serialized data, used to reconstruct model
     * @throws IllegalArgumentException if `sc` is null
     * @throws IllegalStateException if `sc` is empty
     * @see save
     */
    public Classifier(Scanner sc) {
        if (sc == null) {
            throw new IllegalArgumentException();
        }
        if (!sc.hasNextLine()) {
            throw new IllegalStateException();
        }
        this.root = mkClassifierTree(sc);
    }

    /**
     * Internal method to recursively create a Classifier decision tree based on the input from
     * the provided Scanner. Reads lines from the Scanner to reconstruct the internal tree
     * structure as serialized by the `save` method.
     *
     * @param sc Serialized data for the classifier, Must not be null and must have at least one line.
     * @return Node of classifier tree created from the given scanner.
     */
    private ClassifierNode mkClassifierTree(Scanner sc) {
            String line = sc.nextLine();
            if (line.indexOf("Feature:") == 0) { // Feature node (assumption of nondegeneracy)
                String pivot = line.split(": ")[1];
                String threshold = sc.nextLine().split(": ")[1];
                ClassifierNode newNode = new ClassifierNode(pivot, Double.parseDouble(threshold));
                newNode.left = mkClassifierTree(sc);
                newNode.right = mkClassifierTree(sc);
                return newNode;
            } else { // Classification node
                return new ClassifierNode(line);
            }
    }

    /**
     * Constructs a Classifier through training with provided labeled data-result pairs.
     * Initializes the root node with the first data-result pair, then iteratively trains
     * the classifier with the remaining pairs, as per the specification.
     * Throws IllegalArgumentException if the input lists are null, empty, or of unequal length.
     *
     * @param data    the list of TextBlock instances to train on
     * @param results the list of classification results corresponding to each TextBlock
     * @throws IllegalArgumentException if data or results are null, empty, or of different sizes
     */
    public Classifier(List<TextBlock> data, List<String> results) {
        if (data == null || results == null || // Null
            data.size() != results.size() ||   // Mismatched
            data.size() == 0 || results.size() == 0) { // Empty
            throw new IllegalArgumentException();
        }
        
        // Populate root
        this.root = new ClassifierNode(results.get(0), data.get(0));

        for (int i = 1; i < data.size(); i++) {
            train(data.get(i), results.get(i), this.root);
        }
    }

    /**
     * Recursively trains a Classifier subtree from a given node, and a input-classification pair.
     * If the classification determined by the Classifier tree does not match the given from the
     * parameter list, the subtree will be updated by replacing the bottom-most element reached by
     * the given input with a new decision branch, with pivot decided by greatest difference, and
     * activation as the average of the thresholds of the current and previous `TextBlock` for said
     * pivot term.
     * 
     * @param input `TextBlock` data, matching the corresponding label.
     * @param classification Labeled classification string.
     * @param node `ClassificationNode` representing root of a Classifier tree or subtree.
     */
    private void train(TextBlock input, String classification, ClassifierNode node) {
        if (node.isTerminal) { // Terminal, update if incorrect
            if (!node.data.equals(classification)) {
                // Calculate new pivot and threshold
                String pivot = input.findBiggestDifference(node.textBlock);
                double threshold = midpoint(input.get(pivot), node.textBlock.get(pivot));
                ClassifierNode replacement = new ClassifierNode(pivot, threshold);

                // Populate children of replacement
                if (node.textBlock.get(pivot) < threshold) {
                    replacement.left = new ClassifierNode(node.data, node.textBlock);
                    replacement.left.parent = replacement;
                    replacement.right = new ClassifierNode(classification, input);
                    replacement.right.parent = replacement;
                } else {
                    replacement.right = new ClassifierNode(node.data, node.textBlock);
                    replacement.right.parent = replacement;
                    replacement.left = new ClassifierNode(classification, input);
                    replacement.left.parent = replacement;
                }

                // Update parent of node
                if (this.root != node) { // Has parent
                    if (node.parent.left == node) {
                        node.parent.left = replacement;
                    } else {
                        node.parent.right = replacement;
                    }
                } else { // No parent
                    this.root = replacement;
                }
            }
        } else { // Not terminal, continue
            if (input.get(node.data) < node.threshold) {
                train(input, classification, node.left);
            } else {
                train(input, classification, node.right);
            }
        }
    }

    /**
     * Issues a classification for the given `TextBlock`.
     * 
     * @param input text block to be classified
     * @return A label deemed to be most fitting for the given text block.
     */
    public String classify(TextBlock input) {
        if (input == null) {
            throw new IllegalArgumentException();
        }
        return classify(input, this.root);
    }

    /**
     * Recursively classifies the given `TextBlock` using the provided classifier node.
     *
     * @param input the text block to classify
     * @param node the current node in the classifier tree
     * @return the classification label for the input
     */
    private String classify(TextBlock input, ClassifierNode node) {
        if (node.isTerminal) { // Is a terminal node, return the classification
            return node.data;
        } else { // Not terminal, continue
            if (input.get(node.data) < node.threshold) {
                return classify(input, node.left);
            } else {
                return classify(input, node.right);
            }
        }
    }

    /**
     * Serializes the current model and emits it to a PrintStream. PrintStream
     * must not be null.
     * 
     * @param ps Stream serialized data should be issued to
     * @throws IllegalArgumentException if `ps` is null.
     */
    public void save(PrintStream ps) {
        if (ps == null) {
            throw new IllegalArgumentException();
        }
        save(ps, this.root);
    }

    /**
     * Serializes the classifier model subtree, with root `node`. Serialized data
     * is emitted to a PrintStream. Model tree is traversed pre-order, with nonterminal
     * nodes represented as two "Feature: " "Threshold: " lines, and terminal nodes as a
     * single line with a label.
     * 
     * @param ps Stream serialzed data should be issued to
     * @param node Root of tree/subtree to be serialized
     */
    private void save(PrintStream ps, ClassifierNode node) {
        if (node.isTerminal) {
            ps.println(node.data);
        } else {
            ps.println(String.format("Feature: %s", node.data));
            ps.println(String.format("Threshold: %s", Double.toString(node.threshold)));
            save(ps, node.left);
            save(ps, node.right);
        }
    }

    private static class ClassifierNode {
        public final String data;
        public final double threshold;
        public final boolean isTerminal;
        public final TextBlock textBlock;
        public ClassifierNode left = null,   // Left link
                              right = null,  // Right link
                              parent = null; // Back link

        /**
         * Constructs a new terminal ClassifierNode.
         * 
         * @param data Label issued to text blocks when traversed.
         */
        public ClassifierNode(String data) {
            this.isTerminal = true;
            this.data = data;
            this.threshold = -1;
            this.textBlock = null;
        }

        /**
         * Constructs a new terminal ClassifierNode, remembering the text block
         * that initiated its creation during training.
         * 
         * @param data Label issued to text blocks when traversed
         * @param textBlock Text block that triggered its creation
         */
        public ClassifierNode(String data, TextBlock textBlock) {
            this.isTerminal = true;
            this.data = data;
            this.threshold = -1;
            this.textBlock = textBlock;
        }

        /**
         * Constructs a new non-terminal ClassifierNode.
         * 
         * @param pivot Text label, relevance in bodies of text used to issue label
         * @param threshold Threshold the label's relevance must meet to pass
         */
        public ClassifierNode(String pivot, double threshold) {
            this.isTerminal = false;
            this.threshold = threshold;
            this.data = pivot;
            this.textBlock = null;
        }
    }


    ////////////////////////////////////////////////////////////////////
    // PROVIDED METHODS - **DO NOT MODIFY ANYTHING BELOW THIS LINE!** //
    ////////////////////////////////////////////////////////////////////

    // Helper method to calcualte the midpoint of two provided doubles.
    private static double midpoint(double one, double two) {
        return Math.min(one, two) + (Math.abs(one - two) / 2.0);
    }    

    // Behavior: Calculates the accuracy of this model on provided Lists of 
    //           testing 'data' and corresponding 'labels'. The label for a 
    //           datapoint at an index within 'data' should be found at the 
    //           same index within 'labels'.
    // Exceptions: IllegalArgumentException if the number of datapoints doesn't match the number 
    //             of provided labels
    // Returns: a map storing the classification accuracy for each of the encountered labels when
    //          classifying
    // Parameters: data - the list of TextBlock objects to classify. Should be non-null.
    //             labels - the list of expected labels for each TextBlock object. 
    //             Should be non-null.
    public Map<String, Double> calculateAccuracy(List<TextBlock> data, List<String> labels) {
        // Check to make sure the lists have the same size (each datapoint has an expected label)
        if (data.size() != labels.size()) {
            throw new IllegalArgumentException(
                    String.format("Length of provided data [%d] doesn't match provided labels [%d]",
                                  data.size(), labels.size()));
        }
        
        // Create our total and correct maps for average calculation
        Map<String, Integer> labelToTotal = new HashMap<>();
        Map<String, Double> labelToCorrect = new HashMap<>();
        labelToTotal.put("Overall", 0);
        labelToCorrect.put("Overall", 0.0);
        
        for (int i = 0; i < data.size(); i++) {
            String result = classify(data.get(i));
            String label = labels.get(i);

            // Increment totals depending on resultant label
            labelToTotal.put(label, labelToTotal.getOrDefault(label, 0) + 1);
            labelToTotal.put("Overall", labelToTotal.get("Overall") + 1);
            if (result.equals(label)) {
                labelToCorrect.put(result, labelToCorrect.getOrDefault(result, 0.0) + 1);
                labelToCorrect.put("Overall", labelToCorrect.get("Overall") + 1);
            }
        }

        // Turn totals into accuracy percentage
        for (String label : labelToCorrect.keySet()) {
            labelToCorrect.put(label, labelToCorrect.get(label) / labelToTotal.get(label));
        }
        return labelToCorrect;
    }
}
