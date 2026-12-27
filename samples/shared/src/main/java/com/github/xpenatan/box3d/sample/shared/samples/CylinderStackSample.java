package com.github.xpenatan.box3d.sample.shared.samples;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import com.github.xpenatan.box3d.B3Body;
import com.github.xpenatan.box3d.B3Hull;
import com.github.xpenatan.box3d.B3Quat;
import com.github.xpenatan.box3d.B3ShapeDef;
import com.github.xpenatan.box3d.B3Transform;
import com.github.xpenatan.box3d.B3Vec3;

final class CylinderStackSample extends AbstractBox3DSample {
    CylinderStackSample() {
        addGroundBox(10.0f);

        B3Hull cylinder = box3d().CreateCylinder(1.0f, 0.5f, 0.0f, 15);
        B3ShapeDef shapeDef = box3d().createB3ShapeDef();
        B3Vec3 origin = box3d().createB3Vec3(0.0f, 0.0f, 0.0f);
        B3Quat identityRotation = box3d().createB3Quat();
        B3Transform identity = box3d().createB3Transform(origin, identityRotation);
        float[][] scales = {
                {1.0f, 1.0f, 1.0f},
                {-0.75f, 1.0f, 1.0f},
                {1.2f, 1.0f, -0.9f},
                {0.9f, 0.9f, 0.9f}
        };

        for(int i = 0; i < 10; i++) {
            B3Body body = createBody(box3d().DynamicBody(), 0.0f, 1.1f * i, 0.0f, null);
            float[] values = scales[i & 3];
            B3Vec3 scale = box3d().createB3Vec3(values[0], values[1], values[2]);
            dispose(body.CreateTransformedHullShape(shapeDef, cylinder, identity, scale), scale);
        }

        dispose(identity, identityRotation, origin, shapeDef, cylinder);
    }
}
