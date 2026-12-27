package com.github.xpenatan.box3d.sample.shared.samples;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import com.github.xpenatan.box3d.B3Body;
import com.github.xpenatan.box3d.B3BodyDef;
import com.github.xpenatan.box3d.B3Shape;
import com.github.xpenatan.box3d.B3Vec3;
import com.github.xpenatan.box3d.B3WeldJointDef;

final class WeldJointSample extends AbstractBox3DSample {
    WeldJointSample() {
        addGroundBox(20.0f);

        B3Body ground = createBody(box3d().StaticBody(), 0.0f, -1.0f, 0.0f, null);

        B3BodyDef bodyDef = bodyDef(box3d().DynamicBody(), 0.0f, 4.0f, 0.0f, null);
        bodyDef.SetGravityScale(0.0f);
        B3Body body = world().CreateBody(bodyDef);
        B3Shape shape = createBoxShape(body, 0.5f, 1.5f, 0.25f, 1.0f, 0.6f, 0.0f, 0.0f);

        B3WeldJointDef jointDef = box3d().createB3WeldJointDef();
        jointDef.SetBodyIdA(ground.GetId());
        jointDef.SetBodyIdB(body.GetId());
        jointDef.SetConstraintHertz(240.0f);
        jointDef.SetLinearHertz(0.0f);
        jointDef.SetLinearDampingRatio(0.0f);
        jointDef.SetAngularHertz(2.0f);
        jointDef.SetAngularDampingRatio(0.7f);
        jointDef.SetDrawScale(2.0f);
        setLocalPositionA(jointDef, 0.0f, 6.5f, 0.0f);
        setLocalPositionB(jointDef, 0.0f, 1.5f, 0.0f);
        dispose(world().CreateWeldJoint(jointDef));
        dispose(jointDef, shape, bodyDef);
    }

    private void setLocalPositionA(B3WeldJointDef jointDef, float x, float y, float z) {
        B3Vec3 position = box3d().createB3Vec3(x, y, z);
        jointDef.SetLocalPositionA(position);
        dispose(position);
    }

    private void setLocalPositionB(B3WeldJointDef jointDef, float x, float y, float z) {
        B3Vec3 position = box3d().createB3Vec3(x, y, z);
        jointDef.SetLocalPositionB(position);
        dispose(position);
    }
}
