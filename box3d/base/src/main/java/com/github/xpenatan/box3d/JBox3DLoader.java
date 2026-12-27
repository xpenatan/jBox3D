package com.github.xpenatan.box3d;

import com.github.xpenatan.jparser.loader.JParserLibraryLoader;

public final class JBox3DLoader {
    public interface OnLoad {
        void onLoad(boolean success, Throwable failure);
    }

    private JBox3DLoader() {}

    private static final class Holder {
        static final JBox3D INSTANCE = new JBox3D();
    }

    /** Shared stateless facade. On the web, call this after init has completed. */
    public static JBox3D box3d() {
        return Holder.INSTANCE;
    }

    public static void init(OnLoad listener) {
        JParserLibraryLoader.loadAsync("box3d", () -> listener.onLoad(true, null),
                failure -> listener.onLoad(false, failure));
    }
}
