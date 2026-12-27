package com.github.xpenatan.box3d.sample.shared.samples;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import com.github.xpenatan.box3d.B3Body;
import com.github.xpenatan.box3d.B3BodyDef;
import com.github.xpenatan.box3d.B3DistanceJointDef;
import com.github.xpenatan.box3d.B3ShapeDef;
import com.github.xpenatan.box3d.B3Sphere;
import com.github.xpenatan.box3d.B3Vec3;

final class DistanceJointSample extends AbstractBox3DSample {
    private static final int COUNT = 1;

    DistanceJointSample() {
        addGroundBox(20.0f);

        B3Body ground = createBody(box3d().StaticBody(), 0.0f, 0.0f, 0.0f, null);
        B3ShapeDef shapeDef = shapeDef(20.0f, 0.6f, 0.0f, 0.0f);
        B3Vec3 center = box3d().createB3Vec3(0.0f, 0.0f, 0.0f);
        B3Sphere sphere = box3d().createB3Sphere(center, 0.25f);

        B3DistanceJointDef jointDef = box3d().createB3DistanceJointDef();
        jointDef.SetLength(1.0f);
        jointDef.SetHertz(5.0f);
        jointDef.SetDampingRatio(0.5f);
        jointDef.SetLowerSpringForce(-2000.0f);
        jointDef.SetUpperSpringForce(100.0f);
        jointDef.SetMinLength(1.0f);
        jointDef.SetMaxLength(1.0f);
        jointDef.SetEnableSpring(false);
        jointDef.SetEnableLimit(false);

        B3Body previous = ground;
        for(int i = 0; i < COUNT; i++) {
            B3BodyDef bodyDef = bodyDef(box3d().DynamicBody(), i + 1.0f, 20.0f, 0.0f, null);
            bodyDef.SetAngularDamping(1.0f);
            B3Body body = world().CreateBody(bodyDef);
            dispose(body.CreateSphereShape(shapeDef, sphere));

            jointDef.SetBodyIdA(previous.GetId());
            jointDef.SetBodyIdB(body.GetId());
            JointSampleUtil.setLocalPositionA(jointDef, previous == ground ? i : 0.0f, previous == ground ? 20.0f : 0.0f, 0.0f);
            JointSampleUtil.setLocalPositionB(jointDef, 0.0f, 0.0f, 0.0f);
            dispose(world().CreateDistanceJoint(jointDef));

            previous = body;
            dispose(bodyDef);
        }

        dispose(jointDef, sphere, center, shapeDef);
    }
}
