package com.github.tartaricacid.touhoulittlemaid.inventory.tooltip;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import com.github.tartaricacid.touhoulittlemaid.inventory.transfer.IItemHandler;

public record ItemContainerTooltip(IItemHandler handler) implements TooltipComponent {
}
