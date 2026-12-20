package info.mudbourn.mmsgameplay.mixin.glider;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.util.datafix.schemas.V1460;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(V1460.class)
public abstract class V1460Mixin {

    @Inject(
        method = "registerEntities",
        at = @At("RETURN")
    )
    private void mmsGameplay$registerGlider(Schema schema, CallbackInfoReturnable<Map<String, Supplier<TypeTemplate>>> cir) {
        schema.register(
            cir.getReturnValue(),
            "mms_gameplay:hang_glider",
            name -> DSL.optionalFields(
                "stack",
                References.ITEM_STACK.in(schema)
            )
        );
    }
}
