package com.skd.warhost.core.interfaces;

import com.skd.warhost.core.interfaces.IWorkSite.WorkType;

public interface IWorker {
    float getWorkEffectiveness(WorkType type);

    boolean canWorkAt(WorkType type);

    double getWorkRangeSq();
}
