package com.skd.warhost.vehicle.pathing;

import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class PathFinderCrawler {
    private final ArrayList<CrawlNode> allNodes = new ArrayList<>();
    private CrawlNode currentNode;
    final LinkedList<Node> path = new LinkedList<>();

    int sx;
    int sy;
    int sz;
    int tx;
    int ty;
    int tz;
    int maxRange;
    PathWorldAccess world;

    public List<Node> findPath(PathWorldAccess world, int x, int y, int z, BlockPos target, int maxRange) {
        this.world = world;
        this.sx = this.cx = x;
        this.sy = this.cy = y;
        this.sz = this.cz = z;
        this.tx = target.getX();
        this.ty = target.getY();
        this.tz = target.getZ();
        this.maxRange = maxRange;
        this.currentNode = getOrMakeNode(sx, sy, sz, null);
        this.path.clear();
        this.searchLoop();
        LinkedList<Node> foundPath = new LinkedList<>();
        for (int i = 0; i < this.path.size(); i++) {
            Node n = this.path.get(i);
            for (int k = this.path.size() - 1; k > i; k--) {
                Node p = this.path.get(k);
                if (PathUtils.canPathStraightToTarget(world, n.x, n.y, n.z, new BlockPos(p.x, p.y, p.z))) {
                    i = k - 1;
                    break;
                }
            }
            foundPath.add(new Node(n.x, n.y, n.z));
        }
        if (cx == tx && cy == ty && cz == tz) {
            foundPath.add(new Node(tx, ty, tz));
        }
        this.currentNode = null;
        this.world = null;
        this.allNodes.clear();
        this.path.clear();
        return foundPath;
    }

    int cx;
    int cy;
    int cz;
    int dx;
    int dy;
    int dz;
    int pdx;
    int pdy;
    int pdz;
    int pcx;
    int pcy;
    int pcz;
    int gx;
    int gy;
    int gz;
    int xDiff;
    int yDiff;
    int zDiff;
    boolean followingWall = false;
    int turnDir = 1;

    protected void setInitialDirection() {
        if (Math.abs(xDiff) > Math.abs(zDiff)) {
            dx = gx;
            dz = 0;
            if (!world.isWalkable(cx + dx, cy, cz) && !world.isWalkable(cx + dx, cy + 1, cz) && !world.isWalkable(cx, cy - 1, cz)) {
                dx = 0;
                dz = gz;
            }
        } else {
            dz = gz;
            dx = 0;
            if (!world.isWalkable(cx, cy, cz + dz) && !world.isWalkable(cx, cy + 1, cz + dz) && !world.isWalkable(cx, cy - 1, cz + dz)) {
                dz = 0;
                dx = gx;
            }
        }
    }

    protected void searchLoop() {
        calcTargetDirection();
        this.setInitialDirection();
        dy = 0;
        if (dx == 0 && dz == 0) {
            this.path.add(currentNode);
            return;
        }
        for (int i = 0; i < this.maxRange && (cx != tx || cy != ty || cz != tz); i++) {
            this.path.add(currentNode);
            pdx = dx;
            pdy = dy;
            pdz = dz;
            pcx = cx;
            pcy = cy;
            pcz = cz;
            if (tryPathDirectlyToTarget()) {
                break;
            }
            if (tryMoveTowardsGoal()) {
                continue;
            }
            if (tryFollowWall()) {
                continue;
            }
            dx = pdx;
            dz = pdz;
            dy = pdy;
            if (tryMoveStraight()) {
                continue;
            }
            if (tryTurn()) {
                continue;
            }
            if (!tryFindLastTurn()) {
                break;
            }
            if (dx == 0 && dy == 0 && dz == 0) {
                break;
            }
            if (pcx == cx && pcy == cy && pcz == cz) {
                break;
            }
        }
        if (cx == tx && cy == ty && cz == tz) {
            path.add(new Node(tx, ty, tz));
        }
    }

    protected boolean tryMoveTowardsGoal() {
        this.calcTargetDirection();
        if (Math.abs(xDiff) > Math.abs(zDiff)) {
            dx = gx;
            dz = 0;
            if (dx != 0 && tryMoveStraight()) {
                return true;
            }
        } else {
            dz = gz;
            dx = 0;
            if (dz != 0 && tryMoveStraight()) {
                return true;
            }
        }
        return false;
    }

    protected boolean tryFollowWall() {
        return false;
    }

    protected boolean tryMoveStraight() {
        if (world.isWalkable(cx, cy + 1, cz) && ty > cy) {
            dy = 1;
            cy += dy;
            this.currentNode = getOrMakeNode(cx, cy, cz, currentNode);
            return true;
        }
        if (world.isWalkable(cx, cy - 1, cz) && ty < cy) {
            dy = -1;
            cy += dy;
            this.currentNode = getOrMakeNode(cx, cy, cz, currentNode);
            return true;
        }
        if (world.isWalkable(cx + dx, cy, cz + dz)) {
            dy = 0;
            cx += dx;
            cz += dz;
            cy += dy;
            this.currentNode = getOrMakeNode(cx, cy, cz, currentNode);
            return true;
        }
        if (world.isWalkable(cx + dx, cy + 1, cz + dz) && !world.checkBlockBounds(cx, cy + 2, cz)) {
            dy = 1;
            cx += dx;
            cz += dz;
            cy += dy;
            this.currentNode = getOrMakeNode(cx, cy, cz, currentNode);
            return true;
        }
        if (world.isWalkable(cx + dx, cy - 1, cz + dz) && !world.checkBlockBounds(cx + dx, cy + 1, cz + dz)) {
            dy = -1;
            cx += dx;
            cz += dz;
            cy += dy;
            this.currentNode = getOrMakeNode(cx, cy, cz, currentNode);
            return true;
        }
        return false;
    }

    protected boolean tryTurn() {
        dx = pdx;
        dz = pdz;
        if (dx != 0) {
            dx = 0;
            dz = getZforTurn(dz);
            if (tryMoveStraight()) {
                followingWall = true;
                return true;
            }
        } else if (dz != 0) {
            dz = 0;
            dx = getXforTurn(dx);
            if (tryMoveStraight()) {
                followingWall = true;
                return true;
            }
        }
        return false;
    }

    protected int getXforTurn(int dx) {
        if (pcz < cz) {
            dx = turnDir;
        } else if (pcz > cz) {
            dx = -turnDir;
        } else {
            dx = 0;
        }
        return dx;
    }

    protected int getZforTurn(int dz) {
        if (pcx < cx) {
            dz = turnDir;
        } else if (pcx > cx) {
            dz = -turnDir;
        } else {
            dz = 0;
        }
        return dz;
    }

    protected boolean tryFindLastTurn() {
        return false;
    }

    protected boolean tryPathDirectlyToTarget() {
        return false;
    }

    protected void calcTargetDirection() {
        gx = tx - cx;
        gy = ty - cy;
        gz = tz - cz;
        xDiff = gx;
        yDiff = gy;
        zDiff = gz;
        gx = gx < 0 ? -1 : gx > 0 ? 1 : 0;
        gy = gy < 0 ? -1 : gy > 0 ? 1 : 0;
        gz = gz < 0 ? -1 : gz > 0 ? 1 : 0;
    }

    private CrawlNode getOrMakeNode(int x, int y, int z, Node p) {
        for (CrawlNode c : this.allNodes) {
            if (c.equals(x, y, z)) {
                return c;
            }
        }
        CrawlNode n = new CrawlNode(x, y, z);
        allNodes.add(n);
        return n;
    }

    private static class CrawlNode extends Node {
        public CrawlNode(int bX, int bY, int bZ) {
            super(bX, bY, bZ);
        }
    }
}
