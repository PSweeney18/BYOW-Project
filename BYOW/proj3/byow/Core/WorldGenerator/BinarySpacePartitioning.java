package byow.Core.WorldGenerator;

import java.util.ArrayList;
import java.util.Random;

public class BinarySpacePartitioning {

    // The binary space tree depth is 5 -- this holds true for recursive depth as well
    private final int divisionDepth = 5;
    // 0192847312d
    private int maxWidth = 78;
    private int maxHeight = 33;

    private BSPNode root;

    private Random random;

    private ArrayList<BSPNode> partitions; // ArrayList for the nodes in the BSP tree

    private final int optimalPartitionSize = 20;

    private int nodeCounter;

    public BinarySpacePartitioning(Random Random) {
        random = Random;
        nodeCounter = 0;
        partitions = new ArrayList<BSPNode>();
        Position start = new Position(1, 1);
        Position dimensions = new Position(maxWidth, maxHeight);
        root = new BSPNode(null, null, dimensions, start);
        RecursivelyDivide();
        traverseBinarySpaceTree(getRoot(), 0);
    }

    /** Method simply calls the division constructor */
    public void RecursivelyDivide() {
        sectorDivisionHelper(root, 0, "Vertical");
    }

    /** Helper method that allows for sector division */
    public void sectorDivisionHelper(BSPNode current, int counter, String direction) {

        if (counter == divisionDepth) {
            return;
        }

        Position splitPoint = getRandomSectorPoint(current, direction);
        current.left = createChildNode(current, splitPoint,"Left", direction);
        current.right = createChildNode(current, splitPoint, "Right", direction);
        storeOptimalSpacePartitions(current.left, counter);
        storeOptimalSpacePartitions(current.right, counter);

    }

    /** Method that stops procedure of space partitioning when room conditions are met */
    public void storeOptimalSpacePartitions(BSPNode childNode, int counter) {

        // Partition the space again if the room size is too large
        if (!isRoomDimensionSmallEnough(childNode.dimensions)) {
            String direction = getOptimalDirection(childNode, counter);
            sectorDivisionHelper(childNode, counter + 1, direction);
        }


    }

    /** Preorder traverse the Binary Space Partitioning Tree */
    public void traverseBinarySpaceTree(BSPNode node, int counter) {

        if (node != null) {

            // Only store leaf node partitions
            if (node.left == null && node.right == null && isRoomDimensionsPerfect(node.dimensions))  {
                partitions.add(node);
                nodeCounter++;
            }

            // Traverse left subtree
            traverseBinarySpaceTree(node.left, 2 * counter + 1);

            // Traverse right subtree
            traverseBinarySpaceTree(node.right, 2 * counter + 2);

        }    }



    /** Determines if the specific room dimensions are NOT within the desired range
     * -- NOTE: This method has a IMMENSE impact on the program, as it is prone to being tweaked
     */
    public boolean isRoomDimensionSmallEnough(Position dimensions) {
        return dimensions.x <= optimalPartitionSize && dimensions.y <= optimalPartitionSize;
    }


    /** Final boolean check to make sure that the partition is in the optimal size range */
    public boolean isRoomDimensionsPerfect(Position dimensions) {
        boolean isSmallEnough = dimensions.x <= optimalPartitionSize && dimensions.y <= optimalPartitionSize;
        boolean isBigEnough = dimensions.x >= 7 && dimensions.y >= 7;
        return isSmallEnough && isBigEnough;
    }

    /** Picks the best direction to split for optimal room sizes */
    public String getOptimalDirection(BSPNode current, int counter) {

        // Just switch directions if both dimension are not optimal
        if (current.dimensions.x > optimalPartitionSize && current.dimensions.y > optimalPartitionSize) {
            return getNextDirection(counter);
        }
        // Otherwise pick optimal room slice based on which dimension is bad
        else if (current.dimensions.x <= optimalPartitionSize) {
            // X dimension is optimal
            return "Horizontal";
        }
        else {
            // Y dimension is optimal
            return "Vertical";
        }


    }

    /** Switches direction every time the depth of the tree increases */
    public String getNextDirection(int count) {
        if (count % 2 == 0) {
            return "Vertical"; // split x coordinate with vertical divide
        } else {
            return "Horizontal"; // split y coordinate with horizontal divide
        }
    }

    /** Method creates child node for parent node */
    public BSPNode createChildNode(BSPNode parent, Position split, String type, String direction) {
        Position start = getNodeStartPoint(split, type, parent);
        Position dimensions = getSectorDimensions(parent, split, type, direction);
        return new BSPNode(null, null, dimensions, start);

    }

    /** Method is used to determine the new Position of the split point in the BSP sector
     * -- Maximum values are equal to the current sector dimensions
     * -- Minimum values are equal to the Sector StartPoints
     * -- NOTE: The Type/String at the end IS THE RANDOM SLICE DIRECTION
     */
    public Position getRandomSectorPoint(BSPNode sector, String sliceDirection) {

        // Adjust the values to control the offset
        int xOffset = sector.dimensions.x / 4;
        int yOffset = sector.dimensions.y / 4;

        return Position.getRandomPosition(random, sector.dimensions.x - xOffset,
                sector.dimensions.y - yOffset, sector.StartPoint.x + xOffset,
                sector.StartPoint.y + yOffset, sliceDirection);
    }




    /** Helper method that determines the location of the new BSP nodes start point
     * -- NOTE: Left or right refers to the parent BSP having a left/right pointer
     */

    public Position getNodeStartPoint(Position sectorPoint, String leftOrRight, BSPNode parent) {
        // Quick case check -- (left node && vertical slice) || (right Node && horizontal slice)
        Boolean leftAndVertical = leftOrRight.equals("Left") && sectorPoint.direction.equals("Vertical");
        Boolean rightAndHorizontal = leftOrRight.equals("Right") && sectorPoint.direction.equals("Horizontal");

        if (leftAndVertical || rightAndHorizontal) {
            return parent.StartPoint;
        } else {
            if (sectorPoint.direction.equals("Horizontal")) {
                // Horizontal slice and leftNode
                Position newPos = new Position(parent.StartPoint.x, sectorPoint.y);
                newPos.setDirection("Horizontal");
                return newPos;
            } else {
                // Vertical slice and rightNode
                Position newPos = new Position(sectorPoint.x, parent.StartPoint.y);
                newPos.setDirection("Vertical");
                return newPos;

            }
        }
    }

    /** Method that determines the dimensions of the particular (left or right) node */
    public Position getSectorDimensions(BSPNode current, Position randomPoint, String leftOrRight, String direction) {

        boolean isLeftNode = leftOrRight.equals("Left");
        if (direction.equals("Horizontal")) {
            if (isLeftNode) {
                int y = Math.abs(current.dimensions.y - randomPoint.y);
                Position newPos = new Position(current.dimensions.x, y);
                newPos.setDirection(direction);
                return newPos;
            } else {
                int y = Math.abs(current.StartPoint.y - randomPoint.y);
                Position newPos = new Position(current.dimensions.x, y);
                newPos.setDirection(direction);
                return newPos;
            }
        } else {
            if (isLeftNode) {
                int x = Math.abs(current.StartPoint.x - randomPoint.x);
                Position newPos = new Position(x, current.dimensions.y);
                newPos.setDirection(direction);
                return newPos;
            } else {
                int x = Math.abs(current.dimensions.x - randomPoint.x);
                Position newPos = new Position(x, current.dimensions.y);
                newPos.setDirection(direction);
                return newPos;

            }
        }


    }


    /** All methods below are just class getter methods */

    public ArrayList<BSPNode> getNodes() {
        return this.partitions;
    }

    public int getNodeCount() {
        return this.nodeCounter;
    }

    public BSPNode getRoot() {
        return this.root;
    }


}



