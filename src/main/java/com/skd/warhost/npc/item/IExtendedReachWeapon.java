package com.skd.warhost.npc.item;

/**
 * Marker for the long-reach weapons of the original NPC module. The server-side reach check and
 * the client attack packet preserve the 1.12 behaviour without the old MouseEvent handler.
 */
public interface IExtendedReachWeapon {
    float getReach();
}
