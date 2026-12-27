package com.github.xpenatan.box3d.sample.shared.samples;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import com.github.xpenatan.box3d.B3Body;
import com.github.xpenatan.box3d.B3Vec3;

final class SpinningStickSample extends AbstractBox3DSample {
    SpinningStickSample() {
        addGroundBox(10.0f);

        B3Body wallBody = createBody(box3d().StaticBody(), 0.0f, 0.5f, 0.0f, null);
        addBoxShape(wallBody, 0.125f, 0.5f, 10.0f, 0.0f, 0.0f, 0.0f, null, 0.0f, 0.6f, 0.0f, 0.0f);

        SampleRandom random = new SampleRandom();
        B3Vec3 linearVelocity = box3d().createB3Vec3(0.0f, -100.0f, 0.0f);
        B3Vec3 angularVelocity = box3d().createB3Vec3(random.nextFloat(-50.0f, 50.0f),
                random.nextFloat(-50.0f, 50.0f), random.nextFloat(-50.0f, 50.0f));
        addDynamicBox(0.0f, 20.0f, 0.5f, 2.0f, 0.1f, 0.1f, null, 1.0f, 0.6f, 0.0f, 0.1f,
                linearVelocity, angularVelocity);
        dispose(angularVelocity, linearVelocity);
    }
}
