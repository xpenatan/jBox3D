package com.github.xpenatan.box3d.sample.shared.samples;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import com.github.xpenatan.box3d.B3Hull;
import com.github.xpenatan.box3d.B3Quat;
import com.github.xpenatan.box3d.B3Transform;
import com.github.xpenatan.box3d.B3Vec3;
import com.github.xpenatan.box3d.B3Vec3Array;

/** Exact Benchmark/Hull scene and per-step hull workload. */
final class BenchmarkHullSample extends AbstractBox3DSample {
    private final B3Vec3Array points;
    private final B3Hull hull;
    private final B3Transform identityTransform;
    private final B3Vec3 reflectionScale;

    BenchmarkHullSample() {
        SampleRandom random = new SampleRandom(42);
        points = box3d().createB3Vec3Array(64);
        for(int i = 0; i < 64; i++) {
            B3Vec3 point = box3d().createB3Vec3(random.nextFloat(-1.0f, 1.0f), random.nextFloat(-1.0f, 1.0f),
                    random.nextFloat(-1.0f, 1.0f));
            points.SetValue(i, point);
            dispose(point);
        }
        hull = box3d().CreateFromPoints(points, 64);
        reflectionScale = box3d().createB3Vec3(-1.0f, 1.0f, 1.0f);
        B3Vec3 zero = box3d().createB3Vec3(0.0f, 0.0f, 0.0f);
        B3Quat identity = box3d().createB3Quat();
        identityTransform = box3d().createB3Transform(zero, identity);
        B3Hull transformed = box3d().CloneAndTransform(hull, identityTransform, reflectionScale);

        B3Vec3 one = box3d().createB3Vec3(1.0f, 1.0f, 1.0f);
        B3Vec3 left = box3d().createB3Vec3(-2.0f, 0.0f, 0.0f);
        B3Vec3 right = box3d().createB3Vec3(2.0f, 0.0f, 0.0f);
        B3Transform transform1 = box3d().createB3Transform(left, identity);
        B3Transform transform2 = box3d().createB3Transform(right, identity);
        world().AddDebugHull(hull, transform1, one, 0x008000);
        world().AddDebugHull(transformed, transform2, one, 0xFFFF00);
        dispose(transform2, transform1, right, left, one, transformed, identity, zero);
    }

    @Override
    public void step(float deltaSeconds) {
        for(int i = 0; i < 2000; i++) {
            B3Hull created = box3d().CreateFromPoints(points, 64);
            B3Hull cloned = box3d().CloneAndTransform(hull, identityTransform, reflectionScale);
            dispose(cloned, created);
        }
        super.step(deltaSeconds);
    }

    @Override
    public void dispose() {
        super.dispose();
        dispose(reflectionScale, identityTransform, hull, points);
    }
}
