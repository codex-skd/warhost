package com.skd.warhost.automation.tile.warehouse2;

import java.util.Optional;

public interface IControlledTile {
    Optional<IControllerTile> getController();

    void setController(IControllerTile controller);

    default boolean isValidController(IControllerTile controller) {
        return true;
    }
}
