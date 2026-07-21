package com.itzsplicez.modid.items;

import net.minecraft.item.ItemFood;

public class ItemCircuitBread extends ItemFood {

    public ItemCircuitBread() {
        super(5, 0.6F, false);
        this.setUnlocalizedName("circuit_bread");
        this.setMaxStackSize(64);
    }
}