package io.github.chakyl.plentifulponds.events;

import io.github.chakyl.heliolib.reload.DynamicHolder;
import io.github.chakyl.plentifulponds.registry.ModElements;
import io.github.chakyl.plentifulponds.PlentifulPonds;
import io.github.chakyl.plentifulponds.blockentity.renderer.FishPondBlockEntityRenderer;
import io.github.chakyl.plentifulponds.data.Pond;
import io.github.chakyl.plentifulponds.item.AgedRoeItem;
import io.github.chakyl.plentifulponds.item.RoeItem;
import io.github.chakyl.plentifulponds.model.ExclamationModel;
import io.github.chakyl.plentifulponds.screen.FishPondBasketScreen;
import io.github.chakyl.plentifulponds.screen.FishPondScreen;
import io.github.chakyl.plentifulponds.screen.RoeRecyclerScreen;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

import static io.github.chakyl.plentifulponds.PlentifulPonds.loc;


@EventBusSubscriber(value = Dist.CLIENT, modid = PlentifulPonds.MODID)
public class ClientModEvents {

    @SubscribeEvent
    public static void screens(RegisterMenuScreensEvent e) {
        e.register(ModElements.Menus.FISH_POND, FishPondScreen::new);
        e.register(ModElements.Menus.ROE_RECYCLER, RoeRecyclerScreen::new);
        e.register(ModElements.Menus.FISH_POND_BASKET, FishPondBasketScreen::new);
    }

    @SubscribeEvent
    public static void mrl(ModelEvent.RegisterAdditional e) {
        e.register(ModelResourceLocation.standalone(loc("item/roe")));
        e.register(ModelResourceLocation.standalone(loc("item/aged_roe")));
    }

    @SubscribeEvent
    public static void colors(RegisterColorHandlersEvent.Item e) {
        e.register((stack, tint) -> {
            DynamicHolder<Pond> model = RoeItem.getStoredFish(stack);
            int color = 0xFFFFFFFF;
            if (tint == 0) return color;
            if (model.isBound()) {
                color = model.get().color().getValue();
            }
            return 0xFF000000 | color;
        }, ModElements.Items.ROE.value());
        e.register((stack, tint) -> {
            DynamicHolder<Pond> model = AgedRoeItem.getStoredFish(stack);
            int color = 0xFFFFFFFF;
            if (tint == 0) return color;
            if (model.isBound()) {
                color = model.get().color().getValue();
            }
            return 0xFF000000 | color;
        }, ModElements.Items.AGED_ROE.value());
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModElements.BlockEntities.FISH_POND, FishPondBlockEntityRenderer::new);
    }

    public static final ModelLayerLocation EXCLAMATION_LAYER = new ModelLayerLocation(
            loc("exclamation"), "main"
    );

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(EXCLAMATION_LAYER, ExclamationModel::createBodyLayer);
    }
}