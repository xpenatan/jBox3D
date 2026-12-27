package com.github.xpenatan.box3d.sample.shared.samples;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import com.github.xpenatan.box3d.B3Body;
import com.github.xpenatan.box3d.B3BodyDef;
import com.github.xpenatan.box3d.B3Mesh;
import com.github.xpenatan.box3d.B3ShapeDef;
import com.github.xpenatan.box3d.B3Sphere;
import com.github.xpenatan.box3d.B3Vec3;

final class PersistentContactSample extends AbstractBox3DSample {
    private B3Mesh mesh;

    PersistentContactSample() {
        B3Body ground = createBody(box3d().StaticBody(), 0.0f, 0.0f, 0.0f, null);
        mesh = box3d().CreateGrid(20, 20, 2.0f, 2, true);
        B3ShapeDef groundShapeDef = box3d().createB3ShapeDef();
        B3Vec3 scale = box3d().createB3Vec3(1.0f, 1.0f, 1.0f);
        dispose(ground.CreateMeshShape(groundShapeDef, mesh, scale));

        B3BodyDef bodyDef = bodyDef(box3d().DynamicBody(), -18.0f, 1.0f, 0.5f, null);
        B3Vec3 velocity = box3d().createB3Vec3(4.0f, 0.0f, 0.0f);
        bodyDef.SetLinearVelocity(velocity);
        B3Body body = world().CreateBody(bodyDef);
        B3ShapeDef shapeDef = shapeDef(20.0f, 0.6f, 0.0f, 0.01f);
        shapeDef.SetEnableContactEvents(true);
        B3Vec3 center = box3d().createB3Vec3(0.0f, 0.0f, 0.0f);
        B3Sphere sphere = box3d().createB3Sphere(center, 0.5f);
        dispose(body.CreateSphereShape(shapeDef, sphere));
        dispose(sphere, center, shapeDef, velocity, bodyDef, scale, groundShapeDef, ground);
    }

    @Override
    public void dispose() {
        super.dispose();
        dispose(mesh);
    }
}
