/**
 * The Mondrian class randomly generates artwork in the style of Piet Mondrian.
 * 
 * @author Kuan Dai
 *  CSE 123
 *  C2
 *  TA: Eeshani
 */

package io.cse123hw;
import java.util.*;
import java.awt.*;
public class Mondrian {
    // Class constants for color palette and splitting constraints
    private static final Color[] BASIC_COLORS = {Color.RED, Color.YELLOW, Color.CYAN, Color.WHITE};
    private static final int MIN_SPLIT_MARGIN = 10; // Minimum pixels from edge when splitting
    private static final int SPLIT_BUFFER = 20; // Total buffer needed for split (2 * MIN_SPLIT_MARGIN)
    
    private Random rand;
    
    /**
     * Constructs a new `Mondrian` artwork generator.
     */
    public Mondrian() {
        this.rand = new Random();
    }
    
    /**
     * Fills a 2D pixel array with colors to create Mondrian-style artwork.
     * The canvas will be divided into rectangular regions and filled with colors
     * from the palette: red, yellow, cyan, and white.
     * 
     * @param pixels the 2D Color array representing the canvas to be painted
     * @throws IllegalArgumentException if pixels is null or if the canvas dimensions 
     *                                  are less than 300x300 pixels
     */
    public void paintBasicMondrian(Color[][] pixels) {
        // Null pixel
        if (pixels == null) {
            throw new IllegalArgumentException("pixels cannot be null");
        }
        
        // Invalid dimensions
        if (pixels.length < 300 || pixels[0].length < 300) {
            throw new IllegalArgumentException("pixels must be at least 300x300");
        }
        
        int height = pixels.length;
        int width = pixels[0].length;
        
        // Start the recursive splitting process
        splitRegion(pixels, 0, 0, width, height);
    }
    
    /**
     * Recursively splits a rectangular region of the canvas based on size thresholds
     * and fills regions that are too small to split with random colors.
     * 
     * @param pixels the 2D Color array representing the canvas
     * @param x the x-coordinate of the region's top-left corner
     * @param y the y-coordinate of the region's top-left corner  
     * @param width the width of the current region
     * @param height the height of the current region
     */
    private void splitRegion(Color[][] pixels, int x, int y, int width, int height) {
        // Minimum thresholds (derive canvas dimensions from pixels array)
        int canvasWidth = pixels[0].length;
        int canvasHeight = pixels.length;
        int minWidth = canvasWidth / 4;
        int minHeight = canvasHeight / 4;
        
        // Reused comparison
        boolean canSplitHorizontally = height >= minHeight;
        boolean canSplitVertically = width >= minWidth;
        
        if (canSplitHorizontally && canSplitVertically) { // Split into 4 regions
            int verticalSplit = rand.nextInt(width - SPLIT_BUFFER) + MIN_SPLIT_MARGIN;
            int horizontalSplit = rand.nextInt(height - SPLIT_BUFFER) + MIN_SPLIT_MARGIN;
            
            // Recursively split the four quadrants
            splitRegion(pixels, x, y, verticalSplit, horizontalSplit);
            splitRegion(pixels, x + verticalSplit, y, width - verticalSplit, horizontalSplit);
            splitRegion(pixels, x, y + horizontalSplit, verticalSplit, height - horizontalSplit);
            splitRegion(pixels, x + verticalSplit, y + horizontalSplit, width - verticalSplit, height - horizontalSplit);
            
        } else if (canSplitHorizontally) { // Horizontal split only
            int horizontalSplit = rand.nextInt(height - SPLIT_BUFFER) + MIN_SPLIT_MARGIN;
            
            splitRegion(pixels, x, y, width, horizontalSplit);
            splitRegion(pixels, x, y + horizontalSplit, width, height - horizontalSplit);
        } else if (canSplitVertically) { // Vertical split only
            int verticalSplit = rand.nextInt(width - SPLIT_BUFFER) + MIN_SPLIT_MARGIN;
            
            splitRegion(pixels, x, y, verticalSplit, height);
            splitRegion(pixels, x + verticalSplit, y, width - verticalSplit, height);
            
        } else {
            // Region is too small, fill with color
            fillRegion(pixels, x, y, width, height);
        }
    }
    
    /**
     * Fills a rectangular region with a randomly selected color from the basic
     * pallete, and leaves a 1-pixel border around the edge uncolored to create
     * the appearance of black lines separating colored regions.
     * 
     * @param pixels the 2D Color array representing the canvas
     * @param x the x-coordinate of the region's top-left corner
     * @param y the y-coordinate of the region's top-left corner
     * @param width the width of the region to fill
     * @param height the height of the region to fill
     */
    private void fillRegion(Color[][] pixels, int x, int y, int width, int height) {
        Color fillColor = BASIC_COLORS[rand.nextInt(BASIC_COLORS.length)];
        
        // Fill the region
        for (int row = y + 1; row < y + height - 1; row++) {
            for (int col = x + 1; col < x + width - 1; col++) {
                if (row >= 0 && row < pixels.length && col >= 0 && col < pixels[0].length) {
                    pixels[row][col] = fillColor;
                }
            }
        }
    }

    /**
     * Fills a 2D pixel array with colors to create complex Mondrian-style artwork.
     * The canvas will be divided into rectangular regions and filled with colors
     * from the palette: red, yellow, cyan, and white. Unlike basic Mondrian art,
     * the complex Mondrian-style art will have positional-biases, with certain
     * positions more likely to be certain colors.
     * 
     * @param pixels the 2D Color array representing the canvas to be painted
     * @throws IllegalArgumentException if pixels is null or if the canvas dimensions 
     *                                  are less than 300x300 pixels
     */
    public void paintComplexMondrian(Color[][] pixels) {
        // Null pixels
        if (pixels == null) {
            throw new IllegalArgumentException("pixels cannot be null");
        }
        
        // Too small
        if (pixels.length < 300 || pixels[0].length < 300) {
            throw new IllegalArgumentException("pixels must be at least 300x300");
        }
        
        int height = pixels.length;
        int width = pixels[0].length;
        
        // Start the recursive splitting process with location-based coloring
        splitRegionComplex(pixels, 0, 0, width, height);
    }
    
    /**
     * Recursively splits a rectangular region of the canvas based on size thresholds
     * and fills regions that are too small to split with random colors.
     * Uses location-aware filling for regions that are too small to split
     * 
     * @param pixels the 2D Color array representing the canvas
     * @param x the x-coordinate of the region's top-left corner
     * @param y the y-coordinate of the region's top-left corner
     * @param width the width of the current region
     * @param height the height of the current region
     */
    private void splitRegionComplex(Color[][] pixels, int x, int y, int width, int height) {
        // Minimum thresholds (derive canvas dimensions from pixels array)
        int canvasWidth = pixels[0].length;
        int canvasHeight = pixels.length;
        int minWidth = canvasWidth / 4;
        int minHeight = canvasHeight / 4;
        
        boolean canSplitHorizontally = height >= minHeight;
        boolean canSplitVertically = width >= minWidth;
        
        if (canSplitHorizontally && canSplitVertically) { // Split
            int verticalSplit = rand.nextInt(width - SPLIT_BUFFER) + MIN_SPLIT_MARGIN; // Vertical divide
            int horizontalSplit = rand.nextInt(height - SPLIT_BUFFER) + MIN_SPLIT_MARGIN; // Horizontal divide
            
            splitRegionComplex(pixels, x, y, verticalSplit, horizontalSplit);
            splitRegionComplex(pixels, x + verticalSplit, y, width - verticalSplit, horizontalSplit);
            splitRegionComplex(pixels, x, y + horizontalSplit, verticalSplit, height - horizontalSplit);
            splitRegionComplex(pixels, x + verticalSplit, y + horizontalSplit, width - verticalSplit, height - horizontalSplit);
            
        } else if (canSplitHorizontally) { // Horizontal only
            int horizontalSplit = rand.nextInt(height - SPLIT_BUFFER) + MIN_SPLIT_MARGIN;
            
            splitRegionComplex(pixels, x, y, width, horizontalSplit);
            splitRegionComplex(pixels, x, y + horizontalSplit, width, height - horizontalSplit);
        } else if (canSplitVertically) { // Vertical only
            int verticalSplit = rand.nextInt(width - SPLIT_BUFFER) + MIN_SPLIT_MARGIN;
            
            splitRegionComplex(pixels, x, y, verticalSplit, height);
            splitRegionComplex(pixels, x + verticalSplit, y, width - verticalSplit, height);
            
        } else { // Region is too small to split, fill with location-based color
            fillRegionComplex(pixels, x, y, width, height);
        }
    }
    
    /**
     * Fills a rectangular regions. The color is randomly chosen, with weights based
     * on the region's location. Higher regions favor warm colors, while lower regions
     * favor cooler colors. Leaves a 1 px uncolored boarder around the region.
     * 
     * @param pixels the 2D Color array representing the canvas
     * @param x the x-coordinate of the region's top-left corner
     * @param y the y-coordinate of the region's top-left corner
     * @param width the width of the region to fill
     * @param height the height of the region to fill
     */
    private void fillRegionComplex(Color[][] pixels, int x, int y, int width, int height) {
        // Derive canvas dimensions from pixels array
        int canvasWidth = pixels[0].length;
        int canvasHeight = pixels.length;
        
        // Calculate normalized coordinates of the center of the region
        double centerX = (x + width / 2.0) / canvasWidth;   // 0.0 to 1.0 (left to right)
        double centerY = (y + height / 2.0) / canvasHeight; // 0.0 to 1.0 (top to bottom)
        
        double[] weights = new double[4];
        
        // Red: favored in upper-left
        weights[0] = (1.0 - centerX) * (1.0 - centerY) + 0.1; // base 0.1 probability
        
        // Yellow - favored in upper-right
        weights[1] = centerX * (1.0 - centerY) + 0.1;
        
        // Cyan - favored in lower-left
        weights[2] = (1.0 - centerX) * centerY + 0.1;
        
        // White - favored in center
        double distanceFromCenter = Math.abs(centerX - 0.5) + Math.abs(centerY - 0.5);
        weights[3] = (1.0 - distanceFromCenter) * 0.5 + 0.15; // higher base probability
        
        // Choose color
        Color fillColor = selectWeightedColor(BASIC_COLORS, weights);
        
        // Fill the region
        for (int row = y + 1; row < y + height - 1; row++) {
            for (int col = x + 1; col < x + width - 1; col++) {
                if (row >= 0 && row < pixels.length && col >= 0 && col < pixels[0].length) {
                    pixels[row][col] = fillColor;
                }
            }
        }
    }
    
    /**
     * Selects a color from an array using weighted random selection. Each color
     * has an associated weight that determines its probability of being selected.
     * Higher weights correspond to higher selection probabilities.
     * 
     * @param colors array of Color objects to choose from
     * @param weights array of weights corresponding to each color, where higher
     *                values indicate greater selection probability
     * @return the selected Color object based on weighted random selection
     */
    private Color selectWeightedColor(Color[] colors, double[] weights) {
        double totalWeight = 0.0;
        for (double weight : weights) {
            totalWeight += weight;
        }
        
        // Generate random color
        double randomValue = rand.nextDouble() * totalWeight;
        double currentSum = 0.0;
        for (int i = 0; i < colors.length; i++) {
            currentSum += weights[i];
            if (randomValue <= currentSum) {
                return colors[i];
            }
        }
        
        // Fallback (satisfy intellisense)
        return colors[colors.length - 1];
    }

}
