package dev.scopelens;

import com.mojang.logging.LogUtils;
import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

/**
 * Связь с TaCZ через рефлексию: так мод собирается без самого TaCZ
 * и не ломается, если внутри TaCZ что-то переименуют.
 */
final class TaczBridge {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static boolean tried;
    private static boolean apiWorks;
    private static Method fromLocalPlayer;
    private static Method getAimingProgress;

    private TaczBridge() {}

    /** 0 = не целимся, 1 = полностью прицелились. */
    static float aimProgress(Minecraft mc, LocalPlayer player, float partial) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(player.getMainHandItem().getItem());
        if (!"tacz".equals(id.getNamespace())) {
            return 0f;
        }

        if (!tried) {
            tried = true;
            try {
                Class<?> operator = Class.forName("com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator");
                fromLocalPlayer = operator.getMethod("fromLocalPlayer", LocalPlayer.class);
                getAimingProgress = operator.getMethod("getClientAimingProgress", float.class);
                apiWorks = true;
                LOGGER.info("[TaCZ Scope Lens] TaCZ aiming API found");
            } catch (Throwable t) {
                apiWorks = false;
                LOGGER.warn("[TaCZ Scope Lens] TaCZ aiming API not found, using right mouse button instead");
            }
        }

        if (apiWorks) {
            try {
                Object operator = fromLocalPlayer.invoke(null, player);
                return (Float) getAimingProgress.invoke(operator, partial);
            } catch (Throwable t) {
                apiWorks = false;
                LOGGER.warn("[TaCZ Scope Lens] TaCZ aiming API call failed, using right mouse button instead", t);
            }
        }

        return mc.options.keyUse.isDown() ? 1f : 0f;
    }
}
