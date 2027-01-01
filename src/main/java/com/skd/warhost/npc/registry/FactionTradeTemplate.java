package com.skd.warhost.npc.registry;

import com.skd.warhost.npc.trade.FactionTrade;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class FactionTradeTemplate {
    private final List<ItemStack> input;
    private final List<ItemStack> output;
    private final int refillFrequency;
    private final int maxTrades;

    public FactionTradeTemplate(List<ItemStack> input, List<ItemStack> output, int refillFrequency, int maxTrades) {
        this.input = input;
        this.output = output;
        this.refillFrequency = refillFrequency;
        this.maxTrades = maxTrades;
    }

    public List<ItemStack> getInput() {
        return input;
    }

    public List<ItemStack> getOutput() {
        return output;
    }

    public int getRefillFrequency() {
        return refillFrequency;
    }

    public int getMaxTrades() {
        return maxTrades;
    }

    public FactionTrade toTrade() {
        FactionTrade trade = new FactionTrade();
        trade.setMaxAvailable(maxTrades);
        trade.setRefillFrequency(refillFrequency);
        int slot = 0;
        for (ItemStack stack : input) {
            trade.setInputStack(slot++, stack);
        }
        slot = 0;
        for (ItemStack stack : output) {
            trade.setOutputStack(slot++, stack);
        }
        return trade;
    }

    public static FactionTradeTemplate fromTrade(FactionTrade trade) {
        return new FactionTradeTemplate(trade.getInput(), trade.getOutput(), trade.getRefillFrequency(), trade.getMaxAvailable());
    }
}
