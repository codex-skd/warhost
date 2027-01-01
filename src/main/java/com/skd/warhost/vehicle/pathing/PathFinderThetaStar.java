package com.skd.warhost.vehicle.pathing;

import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.PriorityQueue;

public class PathFinderThetaStar {
    private final PriorityQueue<Node> qNodes = new PriorityQueue<>();
    private final ArrayList<Node> allNodes = new ArrayList<>();
    private final ArrayList<Node> searchNodes = new ArrayList<>();
    private Node currentNode;

    int sx;
    int sy;
    int sz;
    int tx;
    int ty;
    int tz;
    int minx;
    int miny;
    int minz;
    int maxx;
    int maxy;
    int maxz;
    int searchBufferRange = 40;
    int maxRange = 80;
    PathWorldAccess world;
    long startTime;
    long runTime;
    public long maxRunTime = 20000000L;
    public long maxSearchIterations = 1200;

    private Node bestEndNode = null;
    private float bestPathLength = 0.f;
    private float bestPathDist = Float.POSITIVE_INFINITY;
    private int searchIteration;

    IPathableCallback caller = null;

    public void findPath(PathWorldAccess world, int x, int y, int z, BlockPos target, int maxRange, IPathableCallback caller, boolean instant) {
        this.allNodes.clear();
        this.qNodes.clear();
        this.searchNodes.clear();
        this.world = world;
        this.caller = caller;
        this.instantSearch = instant;
        this.isSearching = true;
        this.sx = x;
        this.sy = y;
        this.sz = z;
        this.tx = target.getX();
        this.ty = target.getY();
        this.tz = target.getZ();
        this.maxRange = maxRange;
        minx = Math.min(x, tx) - searchBufferRange;
        maxx = Math.max(x, tx) + searchBufferRange;
        miny = Math.min(y, ty) - searchBufferRange;
        maxy = Math.max(y, ty) + searchBufferRange;
        minz = Math.min(z, tz) - searchBufferRange;
        maxz = Math.max(z, tz) + searchBufferRange;
        this.startTime = System.nanoTime();
        this.currentNode = getOrMakeNode(sx, sy, sz, null);
        this.currentNode.g = 0;
        this.currentNode.f = this.currentNode.getH(tx, ty, tz);
        this.qNodes.offer(this.currentNode);
        this.bestEndNode = this.currentNode;
        this.bestPathLength = 0;
        this.bestPathDist = Float.POSITIVE_INFINITY;
        this.searchIteration = 0;
        this.runTime = 0;
    }

    protected void onPathFound() {
        LinkedList<Node> path = new LinkedList<>();
        Node n = this.currentNode;
        Node c = null;
        Node p = null;
        while (n != null) {
            p = c;
            c = new Node(n.x, n.y, n.z);
            c.parentNode = p;
            path.push(c);
            n = n.parentNode;
        }
        if (this.caller != null) {
            this.caller.onPathFound(path);
        }
        this.currentNode = null;
        this.world = null;
        this.bestEndNode = null;
        this.allNodes.clear();
        this.qNodes.clear();
        this.searchNodes.clear();
        this.isSearching = false;
    }

    public boolean isSearching = false;
    protected boolean instantSearch = false;

    public void doSearchIterations(int num) {
        this.startTime = System.nanoTime();
        if (!isSearching) {
            return;
        }
        for (int i = 0; i < num; i++) {
            if (this.searchLoop()) {
                this.onPathFound();
                this.isSearching = false;
                break;
            }
        }
        this.runTime += System.nanoTime() - this.startTime;
    }

    private boolean searchLoop() {
        boolean isDoor;
        boolean isPDoor;
        boolean goalWalkable = world.isWalkable(tx, ty, tz) && world.isWalkable(tx, ty + 1, tz);
        this.searchIteration++;
        if (this.qNodes.isEmpty()) {
            return true;
        }
        this.currentNode = this.qNodes.poll();
        this.allNodes.add(currentNode);
        if (currentNode.equals(tx, ty, tz)) {
            return true;
        } else if (!goalWalkable) {
            if (currentNode.getDistanceFrom(tx, ty, tz) <= 2.d) {
                return true;
            }
        }
        if (shouldTerminateEarly()) {
            return true;
        }
        currentNode.closed = true;
        this.findNeighbors(currentNode);
        isDoor = world.isDoor(currentNode.getPos());
        isPDoor = currentNode.parentNode != null && world.isDoor(currentNode.parentNode.getPos());
        for (Node n : this.searchNodes) {
            boolean isNDoor = world.isDoor(n.getPos());
            float tent = currentNode.g + currentNode.getDistanceFrom(n);
            if (n.closed && tent > n.g) {
                continue;
            }
            if (!qNodes.contains(n) || tent < n.g) {
                if (!isPDoor && !isDoor && !isNDoor && canSeeParent(n, currentNode.parentNode)) {
                    n.parentNode = currentNode.parentNode;
                    n.g = n.parentNode.g + n.getDistanceFrom(n.parentNode);
                    n.f = n.g + n.getH(tx, ty, tz);
                } else {
                    n.parentNode = currentNode;
                    n.g = tent;
                    n.f = n.g + n.getH(tx, ty, tz);
                }
                if (!qNodes.contains(n)) {
                    qNodes.offer(n);
                }
                n.closed = false;
            }
        }
        return false;
    }

    private boolean shouldTerminateEarly() {
        if (runTime > maxRunTime) {
            return true;
        }
        if (this.searchIteration > this.maxSearchIterations) {
            return true;
        }
        float dist = this.currentNode.getDistanceFrom(tx, ty, tz);
        float len = this.currentNode.getPathLength();
        if (dist < bestPathDist) {
            this.bestEndNode = this.currentNode;
            this.bestPathDist = dist;
            this.bestPathLength = len;
        }
        return len > maxRange;
    }

    private boolean canSeeParent(Node n, Node p) {
        if (p == null || n == null) {
            return false;
        }
        return PathUtils.canPathStraightToTargetLevel(world, n.x, n.y, n.z, p.x, p.y, p.z);
    }

    private void findNeighbors(Node n) {
        this.searchNodes.clear();
        tryAddSearchNode(n.x - 1, n.y, n.z, n);
        tryAddSearchNode(n.x + 1, n.y, n.z, n);
        tryAddSearchNode(n.x, n.y, n.z - 1, n);
        tryAddSearchNode(n.x, n.y, n.z + 1, n);

        if (world.isWalkable(n.x, n.y, n.z + 1) && world.isWalkable(n.x - 1, n.y, n.z)) {
            tryAddSearchNode(n.x - 1, n.y, n.z + 1, n);
        }
        if (world.isWalkable(n.x, n.y, n.z + 1) && world.isWalkable(n.x + 1, n.y, n.z)) {
            tryAddSearchNode(n.x + 1, n.y, n.z + 1, n);
        }
        if (world.isWalkable(n.x + 1, n.y, n.z) && world.isWalkable(n.x, n.y, n.z - 1)) {
            tryAddSearchNode(n.x + 1, n.y, n.z - 1, n);
        }
        if (world.isWalkable(n.x - 1, n.y, n.z) && world.isWalkable(n.x, n.y, n.z - 1)) {
            tryAddSearchNode(n.x - 1, n.y, n.z - 1, n);
        }

        tryAddSearchNode(n.x, n.y + 1, n.z, n);
        tryAddSearchNode(n.x, n.y - 1, n.z, n);

        tryAddSearchNode(n.x - 1, n.y + 1, n.z, n);
        tryAddSearchNode(n.x + 1, n.y + 1, n.z, n);
        tryAddSearchNode(n.x, n.y + 1, n.z - 1, n);
        tryAddSearchNode(n.x, n.y + 1, n.z + 1, n);

        tryAddSearchNode(n.x - 1, n.y - 1, n.z, n);
        tryAddSearchNode(n.x + 1, n.y - 1, n.z, n);
        tryAddSearchNode(n.x, n.y - 1, n.z - 1, n);
        tryAddSearchNode(n.x, n.y - 1, n.z + 1, n);

        if (world.canDrop) {
            tryAddSearchNode(n.x - 1, n.y - 2, n.z, n);
            tryAddSearchNode(n.x + 1, n.y - 2, n.z, n);
            tryAddSearchNode(n.x, n.y - 2, n.z - 1, n);
            tryAddSearchNode(n.x, n.y - 2, n.z + 1, n);
        }
    }

    private void tryAddSearchNode(int x, int y, int z, Node p) {
        if (x < minx || x > maxx || y < miny || y > maxy || z < minz || z > maxz) {
            return;
        }
        if (world.isWalkable(x, y, z)) {
            if (p != null && p.y != y && (p.z != z || p.x != x)) {
                if (p.y > y) {
                    if (!world.checkBlockBounds(x, y + 2, z)) {
                        return;
                    }
                } else if (p.y < y) {
                    if (world.isPartialBlock(p.getPos().below())) {
                        return;
                    }
                    if (!world.checkBlockBounds(p.x, p.y + 2, p.z)) {
                        return;
                    }
                }
            }
            searchNodes.add(getOrMakeNode(x, y, z, p));
        }
    }

    private Node getOrMakeNode(int x, int y, int z, Node p) {
        for (Node c : this.allNodes) {
            if (c.equals(x, y, z)) {
                return c;
            }
        }
        Node n = new Node(x, y, z);
        if (p != null) {
            n.travelCost = world.getTravelCost(new BlockPos(x, y, z));
            n.parentNode = p;
            n.g = p.g + n.getDistanceFrom(p) + n.travelCost;
            n.f = n.g + n.getDistanceFrom(tx, ty, tz);
        }
        allNodes.add(n);
        return n;
    }
}
