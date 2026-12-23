package info.mudbourn.mmsgameplay.mixin.horse;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import info.mudbourn.mmsgameplay.horse.UndeadHorses;
import info.mudbourn.mmsgameplay.horse.UndeadTaming;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.ZombieHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ZombieHorse.class)
public abstract class ZombieHorseMixin {

    @ModifyReturnValue(
        method = "createAttributes",
        at = @At("RETURN")
    )
    private static AttributeSupplier.Builder mmsGameplay$tuneAttributes(AttributeSupplier.Builder attributes) {
        return attributes.add(Attributes.MAX_HEALTH, UndeadHorses.ZOMBIE_HEALTH);
    }

    @Inject(
        method = "mobInteract",
        at = @At("HEAD"),
        cancellable = true
    )
    private void mmsGameplay$eatRawMeat(
        Player player,
        InteractionHand hand,
        CallbackInfoReturnable<InteractionResult> cir
    ) {
        ZombieHorse horse = (ZombieHorse) (Object) this;
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(ConventionalItemTags.RAW_MEAT_FOODS) && UndeadTaming.wantsTreat(horse)) {
            cir.setReturnValue(UndeadTaming.feed(
                horse,
                player,
                stack,
                SoundEvents.ZOMBIE_HORSE_EAT
            ));
        }
    }
}
