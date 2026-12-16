package fuzs.horseexpert.common.init;

import fuzs.horseexpert.common.HorseExpert;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;

public class ModTags {
    public static class Items {
        public static final TagKey<Item> INSPECTION_EQUIPMENT_ITEM_TAG = register("inspection_equipment");

        private static TagKey<Item> register(String name) {
            return TagKey.create(Registries.ITEM, HorseExpert.id(name));
        }
    }

    public static class EntityTypes {
        public static final TagKey<EntityType<?>> INSPECTABLE_ENTITY_TYPE_TAG = register("inspectable");

        private static TagKey<EntityType<?>> register(String name) {
            return TagKey.create(Registries.ENTITY_TYPE, HorseExpert.id(name));
        }
    }
}
