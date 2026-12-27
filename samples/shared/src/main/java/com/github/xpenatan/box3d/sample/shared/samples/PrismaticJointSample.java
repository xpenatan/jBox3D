package com.github.xpenatan.box3d.sample.shared.samples;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import com.github.xpenatan.box3d.B3Body;
import com.github.xpenatan.box3d.B3BodyDef;
import com.github.xpenatan.box3d.B3PrismaticJointDef;
import com.github.xpenatan.box3d.B3Shape;

final class PrismaticJointSample extends AbstractBox3DSample {
    PrismaticJointSample() {
        addGroundBox(20.0f);

        B3Body ground = createBody(box3d().StaticBody(), 0.0f, -1.0f, 0.0f, null);
        B3BodyDef bodyDef = bodyDef(box3d().DynamicBody(), 0.0f, 4.0f, 0.0f, null);
        bodyDef.SetGravityScale(0.0f);
        B3Body body = world().CreateBody(bodyDef);
        B3Shape shape = createBoxShape(body, 0.5f, 1.5f, 0.25f, 1.0f, 0.6f, 0.0f, 0.0f);

        B3PrismaticJointDef jointDef = box3d().createB3PrismaticJointDef();
        jointDef.SetBodyIdA(ground.GetId());
        jointDef.SetBodyIdB(body.GetId());
        JointSampleUtil.setLocalPositionA(jointDef, 0.0f, 6.5f, 0.0f);
        JointSampleUtil.setLocalPositionB(jointDef, 0.0f, 1.5f, 0.0f);
        jointDef.SetConstraintHertz(120.0f);
        jointDef.SetEnableSpring(true);
        jointDef.SetHertz(2.0f);
        jointDef.SetDampingRatio(0.7f);
        jointDef.SetLowerTranslation(-1.0f);
        jointDef.SetUpperTranslation(1.0f);
        jointDef.SetMaxMotorForce(20.0f);
        jointDef.SetMotorSpeed(0.0f);
        dispose(world().CreatePrismaticJoint(jointDef));

        dispose(jointDef, shape, bodyDef);
    }
}
