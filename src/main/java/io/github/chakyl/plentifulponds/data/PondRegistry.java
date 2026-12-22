package io.github.chakyl.plentifulponds.data;

import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonElement;
import io.github.chakyl.heliolib.reload.DynamicRegistry;
import io.github.chakyl.plentifulponds.PlentifulPonds;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;

import java.util.HashMap;
import java.util.Map;

import static io.github.chakyl.plentifulponds.PlentifulPonds.loc;

public class PondRegistry extends DynamicRegistry<Pond> {
    public static final PondRegistry INSTANCE = new PondRegistry();
    private Map<String, Pond> pondTypes = new HashMap<>();

    public PondRegistry() {
        super(PlentifulPonds.LOGGER, PlentifulPonds.MODID + "/ponds", true, true);
    }

    @Override
    protected void registerBuiltinCodecs() {
        this.registerDefaultCodec(loc("ponds"), Pond.CODEC);
    }

    @Override
    protected void beginReload(ReloadType type) {
        super.beginReload(type);
        this.pondTypes = new HashMap<>();
    }

    @Override
    protected void onReload(ReloadType type) {
        super.onReload(type);
        this.pondTypes = ImmutableMap.copyOf(this.pondTypes);
    }

    @Override
    protected void validateItem(ResourceLocation key, Pond pond) {
        pond.validate(key);
        String fishId = BuiltInRegistries.ITEM.getKey(pond.fish()).toString();
        if (this.pondTypes.containsKey(fishId)) {
            String msg = "Attempted to register two ponds (%s and %s) for pond IDs %s!";
            throw new UnsupportedOperationException(String.format(msg, key, this.getKey(this.pondTypes.get(fishId)), pond.fish()));
        }
        this.pondTypes.put(fishId, pond);
    }

    public boolean isPondFish(Item item) {
        if (item == null) return false;
        return this.pondTypes.get(BuiltInRegistries.ITEM.getKey(item).toString()) != null;
    }

    public Pond getForItem(Item item) {
        if (item == null) return null;
        return this.pondTypes.get(BuiltInRegistries.ITEM.getKey(item).toString());
    }

    @Override
    public Map<ResourceLocation, JsonElement> prepare(ResourceManager pResourceManager, ProfilerFiller pProfiler) {
        return super.prepare(pResourceManager, pProfiler);
    }

}