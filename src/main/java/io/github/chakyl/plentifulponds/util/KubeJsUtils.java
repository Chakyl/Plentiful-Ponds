package io.github.chakyl.plentifulponds.util;

import dev.latvian.mods.kubejs.core.PlayerKJS;
import io.github.chakyl.plentifulponds.PlentifulPonds;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.ArrayList;
import java.util.List;

import static io.github.chakyl.plentifulponds.util.GeneralUtils.playerHasStage;

public class KubeJsUtils {

    public static boolean kjsPlayerHasStage(ServerPlayer pPlayer, ModConfigSpec.ConfigValue<String> configStage) {
        return ((PlayerKJS) pPlayer).kjs$getStages().has(configStage.get());
    }

    public static List<String> getRelevantPlayerStages(ServerPlayer pPlayer) {
        List<String> stages = new ArrayList<>();
        if (playerHasStage(pPlayer, PlentifulPonds.CONFIG.scum_collector_stage)) stages.add("scum_collector");
        if (playerHasStage(pPlayer, PlentifulPonds.CONFIG.mitosis_stage)) stages.add("mitosis");
        if (playerHasStage(pPlayer, PlentifulPonds.CONFIG.hot_hands_stage)) stages.add("hot_hands");
        return stages;
    }
}
