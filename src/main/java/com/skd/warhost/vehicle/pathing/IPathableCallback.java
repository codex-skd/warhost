package com.skd.warhost.vehicle.pathing;

import java.util.List;

public interface IPathableCallback {
    void onPathFound(List<Node> pathNodes);
}
