package com.github.tartaricacid.touhoulittlemaid.compat.rei.altar;

import com.github.tartaricacid.touhoulittlemaid.crafting.AltarRecipe;
import com.github.tartaricacid.touhoulittlemaid.client.event.AltarRecipesReceivedEvent;
import com.github.tartaricacid.touhoulittlemaid.util.JERIUtil;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;

public final class ReiAltarRecipeMaker {
    public static void registerAltarRecipes(DisplayRegistry registry) {
        List<RecipeHolder<AltarRecipe>> allRecipesFor = AltarRecipesReceivedEvent.getRecipes();
        JERIUtil.recipeWarpHolder(allRecipesFor, ((recipeId, inputs, output, powerCost, langKey) -> {
            List<EntryIngredient> inputs1 = inputs.stream()
                    .filter(it -> !it.isEmpty())
                    .map(ingredient -> {
                        return EntryIngredient.of(ingredient.items().map(holder -> EntryStacks.of(holder.value())).toList());
                    })
                    .toList();

            List<EntryIngredient> outputs = List.of(EntryIngredient.of(EntryStacks.of(output)));
            registry.add(new ReiAltarRecipeDisplay(recipeId, inputs1, outputs, powerCost, langKey));
        }));
    }
}