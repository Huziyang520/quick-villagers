package z3roco01.quickvillagers.mixin;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.storage.TagValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(Villager.class)
public abstract class VillagerEntityMixin {
    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void quickvillagers$interactMob(Player player, InteractionHand hand,
                                            CallbackInfoReturnable<InteractionResult> ci) {
        if (!player.isShiftKeyDown()) {
            return;
        }

        Villager self = (Villager) (Object) this;

        TagValueOutput output = TagValueOutput.createWithContext(
                ProblemReporter.DISCARDING, player.registryAccess());
        self.save(output);
        CompoundTag tag = output.buildResult();
        tag.remove("Pos");
        tag.remove("Motion");
        tag.putBoolean("quick_villagers:stored", true);
        ItemStack egg = new ItemStack(Items.VILLAGER_SPAWN_EGG);
        EntityType<?> villagerType = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.withDefaultNamespace("villager"));
        egg.set(DataComponents.ENTITY_DATA, TypedEntityData.of(villagerType, tag));

        VillagerData data = self.getVillagerData();
        String profession = data.profession().getRegisteredName();
        String type = data.type().getRegisteredName();
        String professionPath = profession.substring(profession.indexOf(':') + 1);
        String typePath = type.substring(type.indexOf(':') + 1);

        Component loreText = Component.literal(
                Component.translatable("biome.minecraft." + typePath).getString()
                        + " "
                        + Component.translatable("entity.minecraft.villager." + professionPath).getString()
        ).withStyle(Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(false));

        egg.set(DataComponents.LORE, new ItemLore(List.of(loreText)));
        player.getInventory().placeItemBackInInventory(egg);

        self.discard();

        ci.setReturnValue(InteractionResult.SUCCESS);
        ci.cancel();
    }
}