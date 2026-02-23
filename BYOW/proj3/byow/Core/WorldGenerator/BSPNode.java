package byow.Core.WorldGenerator;

public class BSPNode {

    public BSPNode left;
    public BSPNode right;
    public Position dimensions;
    public Position StartPoint; // bottom left corner of each BSP "slice"

    public BSPNode(BSPNode left, BSPNode right, Position dimensions, Position StartPoint) {
        this.left = left;
        this.right = right;
        this.dimensions = dimensions;
        this.StartPoint = StartPoint;
    }
}



