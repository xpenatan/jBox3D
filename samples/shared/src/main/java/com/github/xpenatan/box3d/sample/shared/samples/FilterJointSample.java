package com.github.xpenatan.box3d.sample.shared.samples;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import com.github.xpenatan.box3d.B3Body;
import com.github.xpenatan.box3d.B3FilterJointDef;

final class FilterJointSample extends AbstractBox3DSample {
    FilterJointSample() {
        addGroundBox(20.0f);

        B3Body body1 = addDynamicBox(2.0f, 4.0f, 0.0f, 0.5f, 0.5f, 0.5f);
        B3Body body2 = addDynamicBox(-2.0f, 4.0f, 0.0f, 0.5f, 0.5f, 0.5f);

        B3FilterJointDef jointDef = box3d().createB3FilterJointDef();
        jointDef.SetBodyIdA(body1.GetId());
        jointDef.SetBodyIdB(body2.GetId());
        dispose(world().CreateFilterJoint(jointDef));
        dispose(jointDef);
    }
}
