package com.github.xpenatan.box3d.sample.shared.samples;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import com.github.xpenatan.box3d.B3Body;
import com.github.xpenatan.box3d.B3BodyDef;
import com.github.xpenatan.box3d.B3Hull;
import com.github.xpenatan.box3d.B3ShapeDef;
import com.github.xpenatan.box3d.B3SphericalJointDef;

final class BridgeSample extends AbstractBox3DSample {
    private static final int COUNT = 150;

    BridgeSample() {
        addGroundBox(60.0f);
        B3Body ground = createBody(box3d().StaticBody(), 0.0f, 0.0f, 0.0f, null);

        float a = 0.125f;
        float xBase = -160.0f * a;
        B3ShapeDef shapeDef = shapeDef(20.0f, 0.6f, 0.0f, 0.0f);
        B3Hull box = box3d().CreateBox(a, 0.125f, 0.5f);

        B3SphericalJointDef jointDef = box3d().createB3SphericalJointDef();
        jointDef.SetConstraintHertz(1000.0f);
        jointDef.SetEnableSpring(true);
        jointDef.SetHertz(2.0f);
        jointDef.SetDampingRatio(1.0f);

        B3Body previous = ground;
        float previousX = 0.0f;
        float previousY = 0.0f;
        for(int i = 0; i < COUNT; i++) {
            float bodyX = xBase + a * (1.0f + 2.0f * i);
            float bodyY = 20.0f;
            B3BodyDef bodyDef = bodyDef(box3d().DynamicBody(), bodyX, bodyY, 0.0f, null);
            bodyDef.SetLinearDamping(0.1f);
            bodyDef.SetAngularDamping(0.1f);
            B3Body body = world().CreateBody(bodyDef);
            dispose(body.CreateHullShape(shapeDef, box));

            createBridgeJoint(jointDef, previous, body, xBase + 2.0f * a * i, 20.0f, -0.5f, previousX, previousY, bodyX, bodyY);
            createBridgeJoint(jointDef, previous, body, xBase + 2.0f * a * i, 20.0f, 0.5f, previousX, previousY, bodyX, bodyY);

            previous = body;
            previousX = bodyX;
            previousY = bodyY;
            dispose(bodyDef);
        }

        createBridgeJoint(jointDef, previous, ground, xBase + 2.0f * a * COUNT, 20.0f, -0.5f, previousX, previousY, 0.0f, 0.0f);
        createBridgeJoint(jointDef, previous, ground, xBase + 2.0f * a * COUNT, 20.0f, 0.5f, previousX, previousY, 0.0f, 0.0f);

        dispose(jointDef, box, shapeDef);
    }

    private void createBridgeJoint(B3SphericalJointDef jointDef, B3Body bodyA, B3Body bodyB, float pivotX,
            float pivotY, float pivotZ, float bodyAX, float bodyAY, float bodyBX, float bodyBY) {
        jointDef.SetBodyIdA(bodyA.GetId());
        jointDef.SetBodyIdB(bodyB.GetId());
        JointSampleUtil.setLocalPositionA(jointDef, pivotX - bodyAX, pivotY - bodyAY, pivotZ);
        JointSampleUtil.setLocalPositionB(jointDef, pivotX - bodyBX, pivotY - bodyBY, pivotZ);
        dispose(world().CreateSphericalJoint(jointDef));
    }
}
