package com.skd.warhost.vehicle.pathing;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

public class EntityPath {
    private final LinkedList<Node> path = new LinkedList<>();

    public EntityPath() {
    }

    public void setPath(List<Node> pathNodes) {
        this.clearPath();
        this.path.addAll(pathNodes);
    }

    public void clearPath() {
        this.path.clear();
    }

    public void addPath(PathWorldAccess world, List<Node> pathNodes) {
        Node start = null;
        if (!pathNodes.isEmpty()) {
            start = pathNodes.get(0);
        }
        if (start == null) {
            return;
        }
        Iterator<Node> it = this.path.iterator();
        boolean couldSee = false;
        while (it.hasNext()) {
            Node n = it.next();
            if (!couldSee) {
                if (PathUtils.canPathStraightToTarget(world, n.x, n.y, n.z, start.getPos())) {
                    couldSee = true;
                }
            } else {
                it.remove();
            }
        }
        this.path.addAll(pathNodes);
    }

    public boolean containsPoint(int x, int y, int z) {
        for (Node n : this.path) {
            if (n.equals(x, y, z)) {
                return true;
            }
        }
        return false;
    }

    public Node getEndNode() {
        return this.path.peekLast();
    }

    public Node getFirstNode() {
        return this.path.peekFirst();
    }

    public Node claimNode() {
        return this.path.poll();
    }

    public int getActivePathSize() {
        return this.path.size();
    }

    public float getActivePathLength() {
        if (this.path.isEmpty()) {
            return 0;
        }
        return this.path.get(path.size() - 1).getPathLength();
    }

    public List<Node> getActivePath() {
        return path;
    }
}
