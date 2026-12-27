package com.github.xpenatan.box3d.sample.shared.samples;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import com.github.xpenatan.box3d.B3Body;
import com.github.xpenatan.box3d.B3Hull;
import com.github.xpenatan.box3d.B3ShapeDef;
import com.github.xpenatan.box3d.B3Vec3;

final class MoveEventSample extends AbstractBox3DSample {
    MoveEventSample() {
        addGroundBox(40.0f);
        B3Body body = createBody(box3d().DynamicBody(), 0.0f, 1.0f, 0.0f, null);
        B3ShapeDef shapeDef = shapeDef(1.0f, 0.6f, 0.0f, 0.0f);
        shapeDef.SetEnableHitEvents(true);
        B3Vec3 offset = box3d().createB3Vec3(0.0f, 10.0f, 0.0f);
        B3Hull hull = box3d().CreateOffsetBox(0.5f, 10.0f, 0.5f, offset);
        dispose(body.CreateHullShape(shapeDef, hull));
        B3Vec3 angularVelocity = box3d().createB3Vec3(0.0f, 0.0f, 1.0f);
        B3Vec3 linearVelocity = box3d().createB3Vec3(-10.0f, 0.0f, 0.0f);
        body.SetAngularVelocity(angularVelocity);
        body.SetLinearVelocity(linearVelocity);
        dispose(linearVelocity, angularVelocity, hull, offset, shapeDef);
    }
}
