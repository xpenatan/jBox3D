package com.github.xpenatan.box3d.sample.shared.samples;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import com.github.xpenatan.box3d.B3Body;
import com.github.xpenatan.box3d.B3BodyDef;
import com.github.xpenatan.box3d.B3Hull;
import com.github.xpenatan.box3d.B3Mesh;
import com.github.xpenatan.box3d.B3ShapeDef;
import com.github.xpenatan.box3d.B3Vec3;

/** Exact default scene from {@code BenchmarkExplosion}; C does not explode automatically. */
final class BenchmarkExplosionSample extends AbstractBox3DSample {
    private B3Mesh gridMesh;
    private B3Hull cylinder;

    BenchmarkExplosionSample() {
        B3ShapeDef shapeDef = box3d().createB3ShapeDef();
        gridMesh = box3d().CreateGrid(40, 40, 1.0f, 0, true);
        B3Body ground = createBody(box3d().StaticBody(), 0.0f, 0.0f, 0.0f, null);
        B3Vec3 unitScale = box3d().createB3Vec3(1.0f, 1.0f, 1.0f);
        dispose(ground.CreateMeshShape(shapeDef, gridMesh, unitScale));
        addBoxShape(ground, 20.0f, 1.0f, 0.1f, 0.0f, 1.0f, -20.0f, null,
                0.0f, 0.6f, 0.0f, 0.0f);
        addBoxShape(ground, 20.0f, 1.0f, 0.1f, 0.0f, 1.0f, 20.0f, null,
                0.0f, 0.6f, 0.0f, 0.0f);
        addBoxShape(ground, 0.1f, 1.0f, 20.0f, -20.0f, 1.0f, 0.0f, null,
                0.0f, 0.6f, 0.0f, 0.0f);
        addBoxShape(ground, 0.1f, 1.0f, 20.0f, 20.0f, 1.0f, 0.0f, null,
                0.0f, 0.6f, 0.0f, 0.0f);
        dispose(ground, unitScale);

        cylinder = box3d().CreateCylinder(0.5f, 0.2f, 0.0f, 15);
        B3BodyDef bodyDef = box3d().createB3BodyDef();
        bodyDef.SetType(box3d().DynamicBody());
        shapeDef.SetExplosionScale(2.0f);
        B3Vec3 position = box3d().createB3Vec3();
        for(int i = -16; i <= 16; ++i) {
            for(int k = -16; k <= 16; ++k) {
                position.Set(i, 0.0f, k);
                bodyDef.SetPosition(position);
                B3Body body = world().CreateBody(bodyDef);
                dispose(body.CreateHullShape(shapeDef, cylinder), body);
            }
        }
        dispose(position, bodyDef, shapeDef);
    }

    @Override
    public void dispose() {
        super.dispose();
        dispose(cylinder, gridMesh);
    }
}
