package com.github.xpenatan.box3d.sample.shared.samples;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import com.github.xpenatan.box3d.B3Body;
import com.github.xpenatan.box3d.B3BodyDef;
import com.github.xpenatan.box3d.B3DistanceJointDef;
import com.github.xpenatan.box3d.B3Hull;
import com.github.xpenatan.box3d.B3PrismaticJointDef;
import com.github.xpenatan.box3d.B3RevoluteJointDef;
import com.github.xpenatan.box3d.B3ShapeDef;
import com.github.xpenatan.box3d.B3WeldJointDef;

final class MotionLocksSample extends AbstractBox3DSample {
    private final B3Body[] bodies = new B3Body[4];

    MotionLocksSample() {
        addGroundBox(20.0f);
        B3Body ground = createBody(box3d().StaticBody(), 0.0f, 0.0f, 0.0f, null);

        B3ShapeDef shapeDef = shapeDef(1.0f, 0.6f, 0.0f, 0.0f);
        B3Hull box = box3d().CreateBox(1.0f, 1.0f, 0.5f);

        createDistanceRow(ground, shapeDef, box, 0, -12.5f, 10.0f);
        createPrismaticRow(ground, shapeDef, box, 1, -7.5f, 10.0f);
        createRevoluteRow(ground, shapeDef, box, 2, -2.5f, 10.0f);
        createWeldRow(ground, shapeDef, box, 3, 2.5f, 10.0f);

        dispose(box, shapeDef);
    }

    private void createDistanceRow(B3Body ground, B3ShapeDef shapeDef, B3Hull box, int index, float x, float y) {
        B3Body body = createLockBody(shapeDef, box, index, x, y);
        B3DistanceJointDef jointDef = box3d().createB3DistanceJointDef();
        jointDef.SetBodyIdA(ground.GetId());
        jointDef.SetBodyIdB(body.GetId());
        JointSampleUtil.setLocalPositionA(jointDef, x, y + 3.0f, 0.0f);
        JointSampleUtil.setLocalPositionB(jointDef, 0.0f, 1.0f, 0.0f);
        jointDef.SetLength(2.0f);
        jointDef.SetForceThreshold(20000.0f);
        jointDef.SetTorqueThreshold(10000.0f);
        jointDef.SetCollideConnected(true);
        dispose(world().CreateDistanceJoint(jointDef));
        dispose(jointDef);
    }

    private void createPrismaticRow(B3Body ground, B3ShapeDef shapeDef, B3Hull box, int index, float x, float y) {
        B3Body body = createLockBody(shapeDef, box, index, x, y);
        B3PrismaticJointDef jointDef = box3d().createB3PrismaticJointDef();
        jointDef.SetBodyIdA(ground.GetId());
        jointDef.SetBodyIdB(body.GetId());
        JointSampleUtil.setLocalPositionA(jointDef, x - 1.0f, y, 0.0f);
        JointSampleUtil.setLocalPositionB(jointDef, -1.0f, 0.0f, 0.0f);
        jointDef.SetForceThreshold(20000.0f);
        jointDef.SetTorqueThreshold(10000.0f);
        jointDef.SetCollideConnected(true);
        dispose(world().CreatePrismaticJoint(jointDef));
        dispose(jointDef);
    }

    private void createRevoluteRow(B3Body ground, B3ShapeDef shapeDef, B3Hull box, int index, float x, float y) {
        B3Body body = createLockBody(shapeDef, box, index, x, y);
        B3RevoluteJointDef jointDef = box3d().createB3RevoluteJointDef();
        jointDef.SetBodyIdA(ground.GetId());
        jointDef.SetBodyIdB(body.GetId());
        JointSampleUtil.setLocalPositionA(jointDef, x - 1.0f, y, 0.0f);
        JointSampleUtil.setLocalPositionB(jointDef, -1.0f, 0.0f, 0.0f);
        jointDef.SetForceThreshold(20000.0f);
        jointDef.SetTorqueThreshold(10000.0f);
        jointDef.SetCollideConnected(true);
        dispose(world().CreateRevoluteJoint(jointDef));
        dispose(jointDef);
    }

    private void createWeldRow(B3Body ground, B3ShapeDef shapeDef, B3Hull box, int index, float x, float y) {
        B3Body body = createLockBody(shapeDef, box, index, x, y);
        B3WeldJointDef jointDef = box3d().createB3WeldJointDef();
        jointDef.SetBodyIdA(ground.GetId());
        jointDef.SetBodyIdB(body.GetId());
        JointSampleUtil.setLocalPositionA(jointDef, x - 1.0f, y, 0.0f);
        JointSampleUtil.setLocalPositionB(jointDef, -1.0f, 0.0f, 0.0f);
        jointDef.SetAngularHertz(2.0f);
        jointDef.SetAngularDampingRatio(0.5f);
        jointDef.SetForceThreshold(20000.0f);
        jointDef.SetTorqueThreshold(10000.0f);
        jointDef.SetCollideConnected(true);
        dispose(world().CreateWeldJoint(jointDef));
        dispose(jointDef);
    }

    private B3Body createLockBody(B3ShapeDef shapeDef, B3Hull box, int index, float x, float y) {
        B3BodyDef bodyDef = bodyDef(box3d().DynamicBody(), x, y, 0.0f, null);
        bodyDef.SetEnableSleep(false);
        B3Body body = world().CreateBody(bodyDef);
        dispose(body.CreateHullShape(shapeDef, box));
        bodies[index] = body;
        dispose(bodyDef);
        return body;
    }
}
