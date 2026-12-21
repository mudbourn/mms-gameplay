package info.mudbourn.mmsgameplay.mixin.advancement;

import com.google.common.collect.ImmutableMap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import info.mudbourn.mmsgameplay.advancement.AdvancementRewrites;
import info.mudbourn.mmsgameplay.advancement.AdvancementLayout;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.ServerAdvancementManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerAdvancementManager.class)
public abstract class ServerAdvancementManagerMixin {

    @WrapOperation(
        method = "lambda$new$0",
        at = @At(
            value = "INVOKE",
            target = "Lcom/google/common/collect/ImmutableMap$Builder;put(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;"
        )
    )
    private static ImmutableMap.Builder<Object, Object> mms_gameplay$layout(
        ImmutableMap.Builder<Object, Object> builder,
        Object key,
        Object value,
        Operation<ImmutableMap.Builder<Object, Object>> original,
        @Local(argsOnly = true) HolderLookup.Provider registries
    ) {
        AdvancementHolder holder = (AdvancementHolder) value;
        Advancement source = AdvancementRewrites.apply(registries, holder.id(), holder.value());
        Advancement laid = AdvancementLayout.apply(holder.id(), source);
        if (laid == null) {
            return builder;
        }
        return original.call(
            builder,
            key,
            laid == holder.value() ? holder : new AdvancementHolder(holder.id(), laid)
        );
    }
}
