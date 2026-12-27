package com.github.xpenatan.box3d.sample.shared.samples;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import com.github.xpenatan.box3d.B3Body;
import com.github.xpenatan.box3d.B3MotorJointDef;
import com.github.xpenatan.box3d.B3Quat;
import com.github.xpenatan.box3d.B3Vec3;

final class MotorJointSample extends AbstractBox3DSample {
    private final B3Body target;
    MotorJointSample() {
        addGroundBox(20.0f);

        B3Body ground = createBody(box3d().StaticBody(), 0.0f, -1.0f, 0.0f, null);
        target = createBody(box3d().KinematicBody(), 0.0f, 10.0f, 0.0f, null);

        B3Body body = addDynamicBox(0.0f, 10.0f, 0.0f, 1.0f, 0.25f, 0.25f);

        B3MotorJointDef motorDef = box3d().createB3MotorJointDef();
        motorDef.SetBodyIdA(target.GetId());
        motorDef.SetBodyIdB(body.GetId());
        motorDef.SetLinearHertz(4.0f);
        motorDef.SetLinearDampingRatio(0.7f);
        motorDef.SetAngularHertz(4.0f);
        motorDef.SetAngularDampingRatio(0.7f);
        motorDef.SetMaxSpringForce(400000.0f);
        motorDef.SetMaxSpringTorque(500000.0f);
        dispose(world().CreateMotorJoint(motorDef));

        B3Body springBody = addDynamicBox(-2.0f, 2.0f, 0.0f, 0.5f, 0.5f, 0.5f);
        B3MotorJointDef springDef = box3d().createB3MotorJointDef();
        springDef.SetBodyIdA(ground.GetId());
        springDef.SetBodyIdB(springBody.GetId());
        JointSampleUtil.setLocalPositionA(springDef, -1.75f, 3.25f, 0.0f);
        JointSampleUtil.setLocalPositionB(springDef, 0.25f, 0.25f, 0.0f);
        springDef.SetCollideConnected(true);
        springDef.SetLinearHertz(7.5f);
        springDef.SetLinearDampingRatio(0.7f);
        springDef.SetAngularHertz(7.5f);
        springDef.SetAngularDampingRatio(0.7f);
        springDef.SetMaxSpringForce(200000.0f);
        springDef.SetMaxSpringTorque(10000.0f);
        dispose(world().CreateMotorJoint(springDef));

        dispose(springDef, motorDef);
    }

    @Override
    public void step(float deltaSeconds) {
        B3Vec3 position = box3d().createB3Vec3(0.0f, 10.0f, 0.0f);
        B3Quat rotation = box3d().createB3Quat();
        target.SetTargetTransform(position, rotation, deltaSeconds, true);
        dispose(rotation, position);
        super.step(deltaSeconds);
    }
}
