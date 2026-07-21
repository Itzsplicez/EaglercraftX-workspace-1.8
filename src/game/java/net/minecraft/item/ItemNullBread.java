package com.itzsplicez.modid.items;

import net.minecraft.item.ItemFood;

public class ItemNullBread extends ItemFood {

    public ItemNullBread() {
        super(5, 0.6F, false);
        this.setUnlocalizedName("null_bread");
        this.setMaxStackSize(64);
    }
}