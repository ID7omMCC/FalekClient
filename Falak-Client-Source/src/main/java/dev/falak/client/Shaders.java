package dev.falak.client;

/** Switches Iris shaders on and off. Iris is optional, so it is reached by name. */
public final class Shaders {
    private static Object config() throws ReflectiveOperationException {
        Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
        Object instance = api.getMethod("getInstance").invoke(null);
        return api.getMethod("getConfig").invoke(instance);
    }

    private static Class<?> configType() throws ClassNotFoundException {
        return Class.forName("net.irisshaders.iris.api.v0.IrisApiConfig");
    }

    public static String label() {
        try {
            boolean on = (boolean) configType().getMethod("areShadersEnabled").invoke(config());
            return "Water Shader: " + (on ? "\u00A7aON" : "\u00A7cOFF");
        } catch (ReflectiveOperationException e) {
            return "Water Shader: install Iris + Sodium";
        }
    }

    public static void toggle() {
        try {
            Object config = config();
            boolean on = (boolean) configType().getMethod("areShadersEnabled").invoke(config);
            configType().getMethod("setShadersEnabledAndApply", boolean.class).invoke(config, !on);
        } catch (ReflectiveOperationException ignored) {
            // Iris is not installed; the button label already says so
        }
    }
}
