package com.github.xpenatan.box3d.sample.shared.samples;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import com.github.xpenatan.box3d.B3Body;
import com.github.xpenatan.box3d.B3Hull;
import com.github.xpenatan.box3d.B3Quat;
import com.github.xpenatan.box3d.B3Vec3;

final class KinematicSample extends AbstractBox3DSample {
    private final B3Body body;
    private float time;

    KinematicSample() {
        addGroundBox(20.0f);

        B3Hull hull = box3d().CreateBox(0.1f, 1.0f, 0.2f);
        body = addHull(hull, box3d().KinematicBody(), 4.0f, 3.0f, 0.0f, null, 0.0f, 0.6f, 0.0f, 0.0f);
        dispose(hull);
    }

    @Override
    public void step(float deltaSeconds) {
        float timeStep = Math.max(1.0f / 240.0f, Math.min(deltaSeconds, 1.0f / 30.0f));
        float delay = 2.0f;
        if(time > delay) {
            float t = time - delay;
            float amplitude = 2.0f;
            B3Vec3 position = box3d().createB3Vec3(2.0f * amplitude * (float)Math.cos(t),
                    amplitude * ((float)Math.sin(2.0f * t) + 1.0f) + 1.0f, 0.0f);
            B3Quat rotation = rotationZ(2.0f * t);
            body.SetTargetTransform(position, rotation, timeStep, true);
            dispose(rotation, position);
        }
        super.step(deltaSeconds);
        time += timeStep;
    }
}
