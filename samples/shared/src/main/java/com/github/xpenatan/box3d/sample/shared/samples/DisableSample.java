package com.github.xpenatan.box3d.sample.shared.samples;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import com.github.xpenatan.box3d.B3Body;
import com.github.xpenatan.box3d.B3BodyDef;
import com.github.xpenatan.box3d.B3Capsule;
import com.github.xpenatan.box3d.B3ShapeDef;
import com.github.xpenatan.box3d.B3Sphere;
import com.github.xpenatan.box3d.B3Vec3;
import com.github.xpenatan.box3d.B3WeldJointDef;

final class DisableSample extends AbstractBox3DSample {
    private static final int LINK_COUNT = 4;

    private final B3Body[] bodies = new B3Body[LINK_COUNT];
    DisableSample() {
        addGroundBox(20.0f);

        float linkRadius = 0.1f;
        float linkLength = 5.0f * linkRadius;
        B3ShapeDef shapeDef = shapeDef(1.0f, 0.6f, 0.0f, 0.0f);
        B3Vec3 center1 = box3d().createB3Vec3(0.0f, 0.0f, 0.0f);
        B3Vec3 center2 = box3d().createB3Vec3(0.0f, -linkLength, 0.0f);
        B3Capsule capsule = box3d().createB3Capsule(center1, center2, linkRadius);

        B3Body parent = null;
        for(int link = 0; link < LINK_COUNT; link++) {
            int bodyType = parent == null ? box3d().KinematicBody() : box3d().DynamicBody();
            B3BodyDef bodyDef = bodyDef(bodyType, 0.0f, (LINK_COUNT - link) * linkLength + 1.0f, 0.0f, null);
            B3Body child = world().CreateBody(bodyDef);
            dispose(child.CreateCapsuleShape(shapeDef, capsule));
            bodies[link] = child;

            if(parent != null) {
                B3WeldJointDef jointDef = box3d().createB3WeldJointDef();
                jointDef.SetBodyIdA(parent.GetId());
                jointDef.SetBodyIdB(child.GetId());
                setLocalPositionA(jointDef, 0.0f, -linkLength, 0.0f);
                jointDef.SetAngularHertz(10.0f);
                jointDef.SetAngularDampingRatio(1.0f);
                dispose(world().CreateWeldJoint(jointDef));
                dispose(jointDef);
            }

            parent = child;
            dispose(bodyDef);
        }

        B3BodyDef ballDef = bodyDef(box3d().DynamicBody(), 3.0f, 3.0f, 0.0f, null);
        B3Body ball = world().CreateBody(ballDef);
        B3Vec3 center = box3d().createB3Vec3(0.0f, 0.0f, 0.0f);
        B3Sphere sphere = box3d().createB3Sphere(center, 0.5f);
        dispose(ball.CreateSphereShape(shapeDef, sphere));
        dispose(sphere, center, ballDef, capsule, center2, center1, shapeDef);
    }

    @Override
    public void step(float deltaSeconds) {
        B3Vec3 impulse = box3d().createB3Vec3(0.0f, 0.1f, 0.0f);
        bodies[2].ApplyLinearImpulseToCenter(impulse, true);
        dispose(impulse);

        super.step(deltaSeconds);
    }

    private void setLocalPositionA(B3WeldJointDef jointDef, float x, float y, float z) {
        B3Vec3 position = box3d().createB3Vec3(x, y, z);
        jointDef.SetLocalPositionA(position);
        dispose(position);
    }

}
