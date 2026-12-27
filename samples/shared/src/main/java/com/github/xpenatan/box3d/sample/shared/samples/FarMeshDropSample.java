package com.github.xpenatan.box3d.sample.shared.samples;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import com.github.xpenatan.box3d.B3Body;
import com.github.xpenatan.box3d.B3BodyDef;
import com.github.xpenatan.box3d.B3Filter;
import com.github.xpenatan.box3d.B3Hull;
import com.github.xpenatan.box3d.B3Mesh;
import com.github.xpenatan.box3d.B3ShapeDef;
import com.github.xpenatan.box3d.B3SurfaceMaterial;
import com.github.xpenatan.box3d.B3Vec3;

/** Exact CreateMeshDrop scene from shared/stability.c at the World/Far Mesh Drop origin. */
final class FarMeshDropSample extends AbstractBox3DSample {
    private static final float OFFSET = 1_000_000.0f;
    private B3Mesh mesh;

    FarMeshDropSample() {
        B3Body ground = createBody(box3d().StaticBody(), OFFSET, 0.0f, OFFSET, null);
        mesh = box3d().CreateWave(40, 40, 1.0f, 0.5f, 0.1f, 0.2f);
        B3ShapeDef groundShapeDef = box3d().createB3ShapeDef();
        B3Filter groundFilter = box3d().createB3Filter();
        groundFilter.SetCategoryBits(1L);
        groundShapeDef.SetFilter(groundFilter);
        B3Vec3 scale = box3d().createB3Vec3(1.0f, 1.0f, 1.0f);
        dispose(ground.CreateMeshShape(groundShapeDef, mesh, scale), scale, groundFilter, groundShapeDef, ground);

        SampleRandom random = new SampleRandom((int)3963634789L);
        B3Hull box = box3d().CreateBox(0.02f, 0.2f, 0.04f);
        B3BodyDef bodyDef = box3d().createB3BodyDef();
        bodyDef.SetType(box3d().DynamicBody());
        B3ShapeDef shapeDef = box3d().createB3ShapeDef();
        B3SurfaceMaterial material = shapeDef.GetBaseMaterial();
        material.SetRollingResistance(0.1f);
        shapeDef.SetBaseMaterial(material);
        B3Filter filter = box3d().createB3Filter();
        filter.SetCategoryBits(2L);
        filter.SetMaskBits(1L);
        shapeDef.SetFilter(filter);
        B3Vec3 position = box3d().createB3Vec3();
        B3Vec3 linearVelocity = box3d().createB3Vec3();
        B3Vec3 angularVelocity = box3d().createB3Vec3();
        for(int i = 0; i < 20; i++) {
            for(int j = 0; j < 20; j++) {
                linearVelocity.Set(random.nextFloat(-1.0f, 1.0f), random.nextFloat(-1.0f, 1.0f),
                        random.nextFloat(-1.0f, 1.0f));
                angularVelocity.Set(random.nextFloat(-5.0f, 5.0f), random.nextFloat(-5.0f, 5.0f),
                        random.nextFloat(-5.0f, 5.0f));
                position.Set(OFFSET + 0.5f * (i - 10.0f), 5.0f, OFFSET + 0.5f * (j - 10.0f));
                bodyDef.SetPosition(position);
                bodyDef.SetLinearVelocity(linearVelocity);
                bodyDef.SetAngularVelocity(angularVelocity);
                B3Body body = world().CreateBody(bodyDef);
                dispose(body.CreateHullShape(shapeDef, box), body);
            }
        }
        dispose(angularVelocity, linearVelocity, position, filter, material, shapeDef, bodyDef, box);
    }

    @Override
    public void dispose() {
        super.dispose();
        dispose(mesh);
    }
}
