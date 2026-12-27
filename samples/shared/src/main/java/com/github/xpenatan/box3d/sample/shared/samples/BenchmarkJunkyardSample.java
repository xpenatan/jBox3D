package com.github.xpenatan.box3d.sample.shared.samples;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import com.github.xpenatan.box3d.B3Body;
import com.github.xpenatan.box3d.B3BodyDef;
import com.github.xpenatan.box3d.B3Hull;
import com.github.xpenatan.box3d.B3Quat;
import com.github.xpenatan.box3d.B3ShapeDef;
import com.github.xpenatan.box3d.B3Vec3;

/** Exact release-build port of the Junkyard benchmark in {@code shared/benchmarks.c}. */
final class BenchmarkJunkyardSample extends AbstractBox3DSample {
    private static final float TIME_STEP = 1.0f / 60.0f;
    private static final float RADIUS = 35.0f;

    private long pusherId;
    private float degrees;

    BenchmarkJunkyardSample() {
        super(16, 20 * 20 * 24 + 1, 16, 20 * 20 * 24 + 1, 250 * 1024);
        B3Body ground = createBody(box3d().StaticBody(), 0.0f, -1.0f, 0.0f, null);
        addBoxShape(ground, 120.0f, 1.0f, 120.0f, 0.0f, 0.6f, 0.0f, 0.0f);
        addBoxShape(ground, 1.0f, 8.0f, 50.0f, -50.0f, 8.0f, 0.0f, null,
                0.0f, 0.6f, 0.0f, 0.0f);
        addBoxShape(ground, 1.0f, 8.0f, 50.0f, 50.0f, 8.0f, 0.0f, null,
                0.0f, 0.6f, 0.0f, 0.0f);
        addBoxShape(ground, 50.0f, 8.0f, 1.0f, 0.0f, 8.0f, -50.0f, null,
                0.0f, 0.6f, 0.0f, 0.0f);
        addBoxShape(ground, 50.0f, 8.0f, 1.0f, 0.0f, 8.0f, 50.0f, null,
                0.0f, 0.6f, 0.0f, 0.0f);
        dispose(ground);

        B3Hull rock = box3d().CreateRock(1.5f);
        B3BodyDef bodyDef = box3d().createB3BodyDef();
        bodyDef.SetType(box3d().DynamicBody());
        B3ShapeDef shapeDef = box3d().createB3ShapeDef();
        B3Vec3 position = box3d().createB3Vec3();
        for(int y = 0; y < 24; ++y) {
            for(int x = 0; x <= 20; ++x) {
                for(int z = 0; z <= 20; ++z) {
                    position.Set(-40.0f + 4.0f * x, 4.0f * y + 25.0f, -40.0f + 4.0f * z);
                    bodyDef.SetPosition(position);
                    B3Body body = world().CreateBody(bodyDef);
                    dispose(body.CreateHullShape(shapeDef, rock), body);
                }
            }
        }
        dispose(rock);

        B3Hull pusherHull = box3d().CreateCylinder(24.0f, 4.0f, 0.0f, 16);
        bodyDef.SetType(box3d().KinematicBody());
        position.Set(RADIUS, 0.0f, 0.0f);
        bodyDef.SetPosition(position);
        B3Body pusher = world().CreateBody(bodyDef);
        pusherId = pusher.GetId();
        dispose(pusher.CreateHullShape(shapeDef, pusherHull), pusher, pusherHull,
                position, shapeDef, bodyDef);
    }

    @Override
    public void step(float deltaSeconds) {
        degrees += -6.0f * TIME_STEP;
        float radians = degrees * (float)Math.PI / 180.0f;
        long cosSin = SampleMath.computeCosSin(radians);
        B3Vec3 targetPosition = box3d().createB3Vec3(RADIUS * SampleMath.cosine(cosSin), 0.0f,
                RADIUS * SampleMath.sine(cosSin));
        B3Quat targetRotation = box3d().createB3Quat();
        B3Body pusher = box3d().createB3Body(pusherId);
        pusher.SetTargetTransform(targetPosition, targetRotation, TIME_STEP, false);
        dispose(pusher, targetRotation, targetPosition);
        super.step(deltaSeconds);
    }
}
