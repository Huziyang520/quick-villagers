package z3roco01.quickvillagers.mixin;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(SpawnEggItem.class)
public abstract class SpawnEggItemMixin {
    @Inject(method = "spawnOffspringFromSpawnEgg", at = @At("HEAD"), cancellable = true)
    private static void quickvillagers$placeVillager(Player player, Mob entity,
                                                     EntityType<? extends Mob> entityType,
                                                     ServerLevel world, Vec3 pos, ItemStack stack,
                                                     CallbackInfoReturnable<Optional<Mob>> cir) {
        EntityType<?> villagerType = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("villager"));

        if (entityType != villagerType) {
            return;
        }
        TypedEntityData<EntityType<?>> data = stack.get(DataComponents.ENTITY_DATA);
        if (data == null || data.type() != villagerType) {
            return;
        }

        CompoundTag tag = data.copyTagWithoutId();
        if (!tag.getBooleanOr("quick_villagers:stored", false)) {
            return;
        }

        tag.remove("Pos");
        tag.remove("Motion");

        Villager villager = (Villager) villagerType.create(world, EntitySpawnReason.SPAWN_ITEM_USE);
        if (villager == null) {
            return;
        }

        villager.snapTo(pos.x, pos.y, pos.z, player.getYRot(), 0.0F);
        TypedEntityData.of(villagerType, tag).loadInto(villager);

        world.addFreshEntityWithPassengers(villager);
        stack.consume(1, player);

        cir.setReturnValue(Optional.of(villager));
        cir.cancel();
    }
}