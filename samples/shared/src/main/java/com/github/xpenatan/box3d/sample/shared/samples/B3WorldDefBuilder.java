package com.github.xpenatan.box3d.sample.shared.samples;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import com.github.xpenatan.box3d.B3Vec3;

final class B3WorldDefBuilder {
    private B3WorldDefBuilder() {
    }

    static void disableGravity(com.github.xpenatan.box3d.B3World world) {
        B3Vec3 gravity = box3d().createB3Vec3(0.0f, 0.0f, 0.0f);
        world.SetGravity(gravity);
        AbstractBox3DSample.dispose(gravity);
    }
}
