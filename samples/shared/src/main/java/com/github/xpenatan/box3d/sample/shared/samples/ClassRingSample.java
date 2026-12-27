package com.github.xpenatan.box3d.sample.shared.samples;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import com.github.xpenatan.box3d.B3Body;
import com.github.xpenatan.box3d.B3BodyDef;
import com.github.xpenatan.box3d.B3Capsule;
import com.github.xpenatan.box3d.B3Quat;
import com.github.xpenatan.box3d.B3ShapeDef;
import com.github.xpenatan.box3d.B3Sphere;
import com.github.xpenatan.box3d.B3Vec3;
import com.github.xpenatan.box3d.sample.shared.Box3DSampleSettings;

final class ClassRingSample extends AbstractBox3DSample {
    private static final float TIME_STEP = 1.0f / 960.0f;
    private static final int SUB_STEP_COUNT = 8;
    private static final int STEP_MULTIPLIER = 16;

    ClassRingSample() {
        addGroundBox(100.0f);

        int count = 24;
        float radius = 1.0f;
        float tubeRadius = 0.1f * radius;
        float axisRadius = radius - tubeRadius;
        float tilt = 13.0f * (float)Math.PI / 180.0f;
        B3Quat rotation = rotationX(tilt);
        B3BodyDef bodyDef = bodyDef(box3d().DynamicBody(), 0.0f, radius, 0.0f, rotation);
        bodyDef.SetAllowFastRotation(true);
        bodyDef.SetEnableContactRecycling(false);
        B3Body ring = world().CreateBody(bodyDef);
        B3ShapeDef shapeDef = box3d().createB3ShapeDef();
        shapeDef.SetDensity(1.0f);

        B3Vec3[] vertices = new B3Vec3[count];
        float deltaAngle = 2.0f * (float)Math.PI / count;
        long cosSin = SampleMath.computeCosSin(deltaAngle);
        float cosine = SampleMath.cosine(cosSin);
        float sine = SampleMath.sine(cosSin);
        float x = axisRadius;
        float y = 0.0f;
        for(int i = 0; i < count; i++) {
            vertices[i] = box3d().createB3Vec3(x, y, 0.0f);
            float nextX = cosine * x - sine * y;
            float nextY = sine * x + cosine * y;
            x = nextX;
            y = nextY;
        }
        for(int i = 0; i < count; i++) {
            B3Capsule capsule = box3d().createB3Capsule(vertices[i], vertices[(i + 1) % count], tubeRadius);
            dispose(ring.CreateCapsuleShape(shapeDef, capsule), capsule);
        }

        shapeDef.SetDensity(2.0f);
        B3Vec3 gemCenter = box3d().createB3Vec3(0.0f, -0.65f * radius, 0.0f);
        B3Sphere gem = box3d().createB3Sphere(gemCenter, 0.3f);
        dispose(ring.CreateSphereShape(shapeDef, gem));
        B3Vec3 localAngularVelocity = box3d().createB3Vec3(0.0f, 100.0f, 0.0f);
        B3Vec3 angularVelocity = rotatedVector(rotation, localAngularVelocity);
        ring.SetAngularVelocity(angularVelocity);

        for(B3Vec3 vertex : vertices) {
            dispose(vertex);
        }
        dispose(angularVelocity, localAngularVelocity, gem, gemCenter, shapeDef, bodyDef, rotation);
    }

    @Override
    public void step(float deltaSeconds) {
        for(int i = 0; i < STEP_MULTIPLIER; i++) {
            world().Step(TIME_STEP, SUB_STEP_COUNT);
        }
    }

    @Override
    public void step(float deltaSeconds, Box3DSampleSettings settings) {
        for(int i = 0; i < STEP_MULTIPLIER - 1; i++) {
            world().Step(TIME_STEP, SUB_STEP_COUNT);
        }
        world().EnableSleeping(settings.sleepEnabled());
        world().EnableWarmStarting(settings.warmStartingEnabled());
        world().EnableContinuous(settings.continuousEnabled());
        world().SetContactRecycleDistance(settings.recycleDistance());
        world().Step(TIME_STEP, SUB_STEP_COUNT);
    }
}
