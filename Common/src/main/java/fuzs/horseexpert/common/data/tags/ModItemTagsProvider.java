package fuzs.horseexpert.common.data.tags;

import eu.pb4.trinkets.api.DefaultTrinketSlotTags;
import fuzs.horseexpert.common.init.ModRegistry;
import fuzs.horseexpert.common.init.ModTags;
import fuzs.puzzleslib.common.api.core.v1.ModLoaderEnvironment;
import fuzs.puzzleslib.common.api.data.v3.core.DataProviderContext;
import fuzs.puzzleslib.common.api.data.v3.tags.AbstractTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;

public class ModItemTagsProvider extends AbstractTagsProvider<Item> {

    public ModItemTagsProvider(DataProviderContext context) {
        super(Registries.ITEM, context);
    }

    @Override
    public void addTags(HolderLookup.Provider provider) {
        this.tag(ModTags.Items.INSPECTION_EQUIPMENT_ITEM_TAG).add(ModRegistry.MONOCLE_ITEM);
        if (ModLoaderEnvironment.INSTANCE.isModLoaded("trinkets_updated")) {
            this.tag(DefaultTrinketSlotTags.HEAD_FACE).addTag(ModTags.Items.INSPECTION_EQUIPMENT_ITEM_TAG);
        }
    }
}
