package com.github.xpenatan.jparser.api;

/** Shared only by samples and tests. NativeObject exposes dispose to its package. */
public final class Box3DDisposer {
    private Box3DDisposer() {}

    public static void disposeOwned(NativeObject... objects) {
        if(objects == null) return;
        for(NativeObject object : objects) {
            if(object != null && object.native_hasOwnership()) object.dispose();
        }
    }
}
