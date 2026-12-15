package z3roco01.quickvillagers.mixin;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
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
        if (entityType != EntityTypes.VILLAGER) {
            return;
        }
        TypedEntityData<EntityType<?>> data = stack.get(DataComponents.ENTITY_DATA);
        if (data == null || data.type() != EntityTypes.VILLAGER) {
            return;
        }

        data.loadInto(entity);
        CompoundTag tag = data.copyTagWithoutId();
        tag.remove("Pos");
        tag.remove("Motion");
        TypedEntityData.of(EntityTypes.VILLAGER, tag).loadInto(entity);
        stack.consume(1, player);

        cir.setReturnValue(Optional.of(entity));
        cir.cancel();
    }
}