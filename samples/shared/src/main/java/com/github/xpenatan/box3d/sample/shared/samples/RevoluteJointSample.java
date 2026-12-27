package com.github.xpenatan.box3d.sample.shared.samples;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import com.github.xpenatan.box3d.B3Body;
import com.github.xpenatan.box3d.B3RevoluteJointDef;
import com.github.xpenatan.box3d.B3Vec3;

final class RevoluteJointSample extends AbstractBox3DSample {
    RevoluteJointSample() {
        addGroundBox(20.0f);

        B3Body ground = createBody(box3d().StaticBody(), 0.0f, -1.0f, 0.0f, null);
        B3Body body = addDynamicBox(0.0f, 4.0f, 0.0f, 0.5f, 1.5f, 0.25f);

        B3RevoluteJointDef jointDef = box3d().createB3RevoluteJointDef();
        jointDef.SetBodyIdA(ground.GetId());
        jointDef.SetBodyIdB(body.GetId());
        jointDef.SetDrawScale(2.0f);
        jointDef.SetEnableLimit(false);
        jointDef.SetLowerAngle(degreesToRadians(-35.0f));
        jointDef.SetUpperAngle(degreesToRadians(35.0f));
        jointDef.SetEnableSpring(false);
        jointDef.SetHertz(2.0f);
        jointDef.SetDampingRatio(0.7f);
        setLocalPositionA(jointDef, 0.0f, 6.5f, 0.0f);
        setLocalPositionB(jointDef, 0.0f, 1.5f, 0.0f);
        dispose(world().CreateRevoluteJoint(jointDef));
        dispose(jointDef);
    }

    private void setLocalPositionA(B3RevoluteJointDef jointDef, float x, float y, float z) {
        B3Vec3 position = box3d().createB3Vec3(x, y, z);
        jointDef.SetLocalPositionA(position);
        dispose(position);
    }

    private void setLocalPositionB(B3RevoluteJointDef jointDef, float x, float y, float z) {
        B3Vec3 position = box3d().createB3Vec3(x, y, z);
        jointDef.SetLocalPositionB(position);
        dispose(position);
    }

    private float degreesToRadians(float degrees) {
        return (float)(degrees * Math.PI / 180.0);
    }
}
