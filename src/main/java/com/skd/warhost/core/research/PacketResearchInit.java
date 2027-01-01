package com.skd.warhost.core.research;

/**
 * 1.12 compatibility alias for the research initialisation packet. The payload now lives in
 * {@link com.skd.warhost.core.network.PacketResearchInit}.
 */
@Deprecated
public final class PacketResearchInit {
    public static com.skd.warhost.core.network.PacketResearchInit create(ResearchData data) {
        return new com.skd.warhost.core.network.PacketResearchInit(data);
    }

    private PacketResearchInit() {
    }
}
