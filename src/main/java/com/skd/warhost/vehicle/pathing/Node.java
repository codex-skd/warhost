package com.skd.warhost.vehicle.pathing;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

public class Node implements Comparable<Node> {
    public float goalLenght;
    public float travelCost = 10;

    public Node parentNode = null;
    public float g = Float.POSITIVE_INFINITY;
    public float f;

    public int x;
    public int y;
    public int z;
    public boolean obstacle = false;
    public boolean closed = false;

    public Node(BlockPos pos) {
        this(pos.getX(), pos.getY(), pos.getZ());
    }

    public Node(int bX, int bY, int bZ) {
        this.x = bX;
        this.y = bY;
        this.z = bZ;
    }

    public Node(int x, int y, int z, Node parent, Node goal, float g) {
        this(x, y, z);
        this.parentNode = parent;
        this.g = g;
        this.f = this.getH(goal) + this.g;
    }

    public Node reassign(BlockPos pos) {
        return reassign(pos.getX(), pos.getY(), pos.getZ());
    }

    public Node reassign(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
        return this;
    }

    public void calcTraveCost(PathWorldAccess world, Node parentNode) {
        if (world == null) {
            return;
        }
        this.obstacle = false;
        this.travelCost = 10;
        this.obstacle = !world.isWalkable(x, y, z, parentNode);
    }

    protected float getH(Node b) {
        return getDistanceFrom(b) * 10 + travelCost;
    }

    protected float getH(int tx, int ty, int tz) {
        return getDistanceFrom(tx, ty, tz) * 10 + travelCost;
    }

    @Override
    public int compareTo(Node other) {
        if (this.f < other.f) {
            return -1;
        } else if (this.f > other.f) {
            return 1;
        }
        return 0;
    }

    @Override
    public boolean equals(Object checkagainst) {
        if (checkagainst instanceof Node check) {
            return check.x == x && check.y == y && check.z == z;
        }
        return false;
    }

    public boolean equals(int x, int y, int z) {
        return this.x == x && this.y == y && this.z == z;
    }

    public float getDistanceFrom(Node node) {
        if (node == null) {
            return 0;
        }
        float x = this.x - node.x;
        float y = this.y - node.y;
        float z = this.z - node.z;
        return Mth.sqrt(x * x + y * y + z * z);
    }

    public float getDistanceFrom(int x, int y, int z) {
        float x1 = this.x - x;
        float y1 = this.y - y;
        float z1 = this.z - z;
        return Mth.sqrt(x1 * x1 + y1 * y1 + z1 * z1);
    }

    public float getPathLength() {
        float len = 0;
        if (this.parentNode != null) {
            len += this.getDistanceFrom(parentNode);
            len += this.parentNode.getPathLength();
        }
        return len;
    }

    public BlockPos getPos() {
        return new BlockPos(x, y, z);
    }

    @Override
    public int hashCode() {
        return (x << 16) ^ z ^ (y << 24);
    }

    @Override
    public String toString() {
        return "Node: " + x + "," + y + "," + z + " TC: " + travelCost + " F: " + f;
    }
}
