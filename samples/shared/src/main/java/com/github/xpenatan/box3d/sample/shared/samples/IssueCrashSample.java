package com.github.xpenatan.box3d.sample.shared.samples;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import com.github.xpenatan.box3d.B3Body;
import com.github.xpenatan.box3d.B3BodyDef;
import com.github.xpenatan.box3d.B3Hull;
import com.github.xpenatan.box3d.B3Mesh;
import com.github.xpenatan.box3d.B3ShapeDef;
import com.github.xpenatan.box3d.B3Vec3;

/** Exact initial physical scene from Issues/Crash. */
final class IssueCrashSample extends AbstractBox3DSample {
    private B3Mesh gridMesh;

    IssueCrashSample() {
        B3BodyDef groundDef = bodyDef(box3d().StaticBody(), 0.0f, -1.0f, 0.0f, null);
        B3Body ground = world().CreateBody(groundDef);
        B3ShapeDef shapeDef = box3d().createB3ShapeDef();
        gridMesh = box3d().CreateGrid(20, 20, 2.0f, 0, true);
        B3Vec3 scale = box3d().createB3Vec3(1.0f, 1.0f, 1.0f);
        dispose(ground.CreateMeshShape(shapeDef, gridMesh, scale), scale, ground, groundDef);

        B3Hull box = box3d().CreateBox(0.5f, 0.5f, 0.5f);
        B3Body body1 = createBody(box3d().DynamicBody(), 2.0f, 4.0f, 0.0f, null);
        B3Body body2 = createBody(box3d().DynamicBody(), -2.0f, 4.0f, 0.0f, null);
        dispose(body1.CreateHullShape(shapeDef, box), body2.CreateHullShape(shapeDef, box));
        dispose(body2, body1, box, shapeDef);
    }

    @Override
    public void dispose() {
        super.dispose();
        dispose(gridMesh);
    }
}
