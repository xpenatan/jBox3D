package com.github.xpenatan.box3d.sample.shared.samples;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import com.github.xpenatan.box3d.B3Body;
import com.github.xpenatan.box3d.B3BodyDef;
import com.github.xpenatan.box3d.B3Filter;
import com.github.xpenatan.box3d.B3Hull;
import com.github.xpenatan.box3d.B3Mesh;
import com.github.xpenatan.box3d.B3Quat;
import com.github.xpenatan.box3d.B3ShapeDef;
import com.github.xpenatan.box3d.B3Transform;
import com.github.xpenatan.box3d.B3Vec3;

final class ContinuousMeshDropSample extends AbstractBox3DSample {
    private static final int GRID_COUNT = 32;

    private B3Mesh groundMesh;

    ContinuousMeshDropSample() {
        createGround();
        generateBoxes();
    }

    @Override
    public void dispose() {
        super.dispose();
        dispose(groundMesh);
    }

    private void createGround() {
        B3Body ground = createBody(box3d().StaticBody(), 0.0f, 0.0f, 0.0f, null);
        groundMesh = box3d().CreateWave(40, 40, 1.0f, 0.5f, 0.1f, 0.2f);
        B3ShapeDef shapeDef = box3d().createB3ShapeDef();
        B3Filter filter = box3d().createB3Filter();
        filter.SetCategoryBits(1L);
        shapeDef.SetFilter(filter);
        B3Vec3 scale = box3d().createB3Vec3(1.0f, 1.0f, 1.0f);
        dispose(ground.CreateMeshShape(shapeDef, groundMesh, scale));

        float extent = 20.0f;
        float halfHeight = 1.0f;
        addWall(ground, shapeDef, 0.0f, halfHeight, -extent, extent, halfHeight, 0.1f);
        addWall(ground, shapeDef, 0.0f, halfHeight, extent, extent, halfHeight, 0.1f);
        addWall(ground, shapeDef, -extent, halfHeight, 0.0f, 0.1f, halfHeight, extent);
        addWall(ground, shapeDef, extent, halfHeight, 0.0f, 0.1f, halfHeight, extent);
        dispose(scale, filter, shapeDef);
    }

    private void generateBoxes() {
        SampleRandom random = new SampleRandom((int)System.nanoTime());
        B3Hull box = box3d().CreateBox(0.02f, 0.2f, 0.04f);
        B3ShapeDef shapeDef = shapeDef(1.0f, 0.6f, 0.0f, 0.1f);
        B3BodyDef bodyDef = box3d().createB3BodyDef();
        bodyDef.SetType(box3d().DynamicBody());
        B3Vec3 position = box3d().createB3Vec3();
        B3Vec3 linearVelocity = box3d().createB3Vec3();
        B3Vec3 angularVelocity = box3d().createB3Vec3();
        for(int i = 0; i < GRID_COUNT; i++) {
            for(int j = 0; j < GRID_COUNT; j++) {
                linearVelocity.Set(random.nextFloat(-1.0f, 1.0f), random.nextFloat(-1.0f, 1.0f),
                        random.nextFloat(-1.0f, 1.0f));
                angularVelocity.Set(random.nextFloat(-5.0f, 5.0f), random.nextFloat(-5.0f, 5.0f),
                        random.nextFloat(-5.0f, 5.0f));
                position.Set(0.5f * (i - 0.5f * GRID_COUNT), 5.0f,
                        0.5f * (j - 0.5f * GRID_COUNT));
                bodyDef.SetPosition(position);
                bodyDef.SetLinearVelocity(linearVelocity);
                bodyDef.SetAngularVelocity(angularVelocity);
                B3Body body = world().CreateBody(bodyDef);
                dispose(body.CreateHullShape(shapeDef, box), body);
            }
        }
        dispose(angularVelocity, linearVelocity, position, bodyDef, shapeDef, box);
    }

    private static void addWall(B3Body body, B3ShapeDef shapeDef, float x, float y, float z, float halfWidth,
            float halfHeight, float halfDepth) {
        B3Vec3 position = box3d().createB3Vec3(x, y, z);
        B3Quat rotation = box3d().createB3Quat();
        B3Transform transform = box3d().createB3Transform(position, rotation);
        B3Hull wall = box3d().CreateTransformedBox(halfWidth, halfHeight, halfDepth, transform);
        dispose(body.CreateHullShape(shapeDef, wall), wall, transform, rotation, position);
    }
}
