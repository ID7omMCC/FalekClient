package dev.falak.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;

/** Saves work you can hardly see, and restores your settings when turned off. */
public final class FpsBooster {

    public static void set(boolean enable) {
        Options o = Minecraft.getInstance().options;
        if (enable) {
            remember("ao", o.ambientOcclusion().get());
            remember("blur", o.menuBackgroundBlurriness().get());
            remember("render", o.renderDistance().get());
            remember("simulation", o.simulationDistance().get());
            remember("blend", o.biomeBlendRadius().get());
            remember("entities", o.entityDistanceScaling().get());
            remember("shadows", o.entityShadows().get());
            remember("vsync", o.enableVsync().get());
            remember("particles", o.particles().get().ordinal());
            remember("clouds", o.cloudStatus().get().ordinal());

            // only things you can hardly notice; view distance, particles and lighting stay
            o.simulationDistance().set(Math.min(o.simulationDistance().get(), 5));
            o.biomeBlendRadius().set(Math.min(o.biomeBlendRadius().get(), 1));
            o.menuBackgroundBlurriness().set(0);
            o.enableVsync().set(false);
        } else {
            o.ambientOcclusion().set(Boolean.parseBoolean(old("ao", "true")));
            o.menuBackgroundBlurriness().set(Integer.parseInt(old("blur", "5")));
            o.renderDistance().set(Integer.parseInt(old("render", "12")));
            o.simulationDistance().set(Integer.parseInt(old("simulation", "12")));
            o.biomeBlendRadius().set(Integer.parseInt(old("blend", "2")));
            o.entityDistanceScaling().set(Double.parseDouble(old("entities", "1.0")));
            o.entityShadows().set(Boolean.parseBoolean(old("shadows", "true")));
            o.enableVsync().set(Boolean.parseBoolean(old("vsync", "true")));
            choose(o.particles(), Integer.parseInt(old("particles", "0")));
            choose(o.cloudStatus(), Integer.parseInt(old("clouds", "2")));
        }
        o.save();
    }

    private static <E extends Enum<E>> void choose(OptionInstance<E> option, int index) {
        E[] values = option.get().getDeclaringClass().getEnumConstants();
        option.set(values[Math.max(0, Math.min(index, values.length - 1))]);
    }

    private static void remember(String key, Object value) {
        Config.set("old_" + key, String.valueOf(value));
    }

    private static String old(String key, String fallback) {
        return Config.get("old_" + key, fallback);
    }
}
