package com.github.xpenatan.box3d.sample.shared.samples;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import com.github.xpenatan.box3d.B3Body;
import com.github.xpenatan.box3d.B3Compound;
import com.github.xpenatan.box3d.B3CompoundDef;
import com.github.xpenatan.box3d.B3Hull;
import com.github.xpenatan.box3d.B3Quat;
import com.github.xpenatan.box3d.B3ShapeDef;
import com.github.xpenatan.box3d.B3SurfaceMaterial;
import com.github.xpenatan.box3d.B3Transform;
import com.github.xpenatan.box3d.B3Vec3;

final class CompoundHullsSample extends AbstractBox3DSample {
    private static final int COUNT = 20;

    private B3Compound compound;

    CompoundHullsSample() {
        SampleRandom random = new SampleRandom();
        B3CompoundDef compoundDef = box3d().createB3CompoundDef(0, COUNT, 0, 0);
        B3SurfaceMaterial material = box3d().createB3SurfaceMaterial();
        B3Hull[] hulls = new B3Hull[COUNT];
        for(int i = 0; i < COUNT; i++) {
            float extentX = random.nextFloat(0.1f, 0.5f);
            float extentY = random.nextFloat(0.1f, 0.5f);
            float extentZ = random.nextFloat(0.1f, 0.5f);
            B3Vec3 position = box3d().createB3Vec3(random.nextFloat(-10.0f, 10.0f), random.nextFloat(-10.0f, 10.0f),
                    random.nextFloat(-10.0f, 10.0f));
            B3Quat rotation = random.nextQuaternion();
            B3Transform transform = box3d().createB3Transform(position, rotation);
            hulls[i] = box3d().CreateBox(extentX, extentY, extentZ);
            compoundDef.AddHull(hulls[i], transform, material);
            dispose(transform, rotation, position);
        }
        compound = box3d().CreateFromDef(compoundDef);
        B3Body ground = createBody(box3d().StaticBody(), 0.0f, 0.0f, 0.0f, null);
        B3ShapeDef shapeDef = box3d().createB3ShapeDef();
        dispose(ground.CreateBakedCompoundShape(shapeDef, compound));
        for(B3Hull hull : hulls) {
            dispose(hull);
        }
        dispose(shapeDef, material, compoundDef);
    }

    @Override
    public void dispose() {
        super.dispose();
        dispose(compound);
    }
}
