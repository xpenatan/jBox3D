package com.github.xpenatan.box3d.sample.shared.samples;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import com.github.xpenatan.box3d.B3Body;
import com.github.xpenatan.box3d.B3BodyDef;
import com.github.xpenatan.box3d.B3Quat;
import com.github.xpenatan.box3d.B3RevoluteJointDef;
import com.github.xpenatan.box3d.B3Shape;

final class DoorSample extends AbstractBox3DSample {
    private final B3Body door;

    DoorSample() {
        B3Body ground = addGroundBox(20.0f);
        B3BodyDef bodyDef = bodyDef(box3d().DynamicBody(), 0.0f, 1.5f, 0.0f, null);
        bodyDef.SetGravityScale(2.0f);
        door = world().CreateBody(bodyDef);
        B3Shape doorShape = createBoxShape(door, 0.75f, 1.5f, 0.1f, 1000.0f, 0.6f, 0.0f, 0.0f);

        B3Quat axis = rotationX(-0.5f * (float)Math.PI);
        createDoorJoint(ground, door, -0.75f, 1.0f, -0.75f, -1.5f, axis);
        createDoorJoint(ground, door, -0.75f, 4.0f, -0.75f, 1.5f, axis);

        dispose(axis, doorShape, bodyDef);
    }

    private void createDoorJoint(B3Body ground, B3Body door, float ax, float ay, float bx, float by, B3Quat axis) {
        B3RevoluteJointDef jointDef = box3d().createB3RevoluteJointDef();
        jointDef.SetBodyIdA(ground.GetId());
        jointDef.SetBodyIdB(door.GetId());
        JointSampleUtil.setLocalFrameA(jointDef, ax, ay, 0.0f, axis);
        JointSampleUtil.setLocalFrameB(jointDef, bx, by, 0.0f, axis);
        jointDef.SetConstraintHertz(120.0f);
        jointDef.SetConstraintDampingRatio(0.0f);
        jointDef.SetEnableLimit(true);
        jointDef.SetLowerAngle(degreesToRadians(-90.0f));
        jointDef.SetUpperAngle(degreesToRadians(90.0f));
        jointDef.SetEnableSpring(true);
        jointDef.SetHertz(1.0f);
        jointDef.SetDampingRatio(0.5f);
        jointDef.SetMaxMotorTorque(100.0f);
        jointDef.SetDrawScale(2.0f);
        dispose(world().CreateRevoluteJoint(jointDef));
        dispose(jointDef);
    }

    private float degreesToRadians(float degrees) {
        return (float)(degrees * Math.PI / 180.0);
    }
}
