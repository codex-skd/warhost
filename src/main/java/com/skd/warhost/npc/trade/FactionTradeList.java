package com.skd.warhost.npc.trade;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.Iterator;

public final class FactionTradeList extends TradeList<FactionTrade> {
    private long totalWorldTime = 0;

    @Override
    protected FactionTrade getNewTrade() {
        return new FactionTrade();
    }

    public void tick(Level level) {
        totalWorldTime = level.getGameTime();
    }

    public void updateTradesForView() {
        for (FactionTrade aTrade : points) {
            aTrade.updateTrade(totalWorldTime);
        }
    }

    public void removeEmptyTrades() {
        Iterator<FactionTrade> it = points.iterator();
        FactionTrade t;
        while (it.hasNext() && (t = it.next()) != null) {
            if (!t.hasItems()) {
                it.remove();
            }
        }
    }

    public boolean performTrade(Player player, int tradeNum) {
        return get(tradeNum).performTrade(player, null);
    }
}
