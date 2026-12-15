package dev.fs53.mixin;
import net.minecraft.client.render.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
@Mixin(GameRenderer.class)
public interface GameRendererAccessor { @Invoker("getFov") float fs53$fov(Camera c, float d, boolean changing); }
