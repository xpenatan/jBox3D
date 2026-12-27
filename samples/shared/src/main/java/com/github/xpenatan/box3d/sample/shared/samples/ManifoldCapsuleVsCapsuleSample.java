package com.github.xpenatan.box3d.sample.shared.samples;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import com.github.xpenatan.box3d.B3Capsule;
import com.github.xpenatan.box3d.B3LocalManifold;
import com.github.xpenatan.box3d.B3Quat;
import com.github.xpenatan.box3d.B3Transform;
import com.github.xpenatan.box3d.B3Vec3;

/** Exact default port of Manifold / Capsule vs Capsule. */
final class ManifoldCapsuleVsCapsuleSample extends ManifoldSampleBase {
    private final B3Capsule capsule;

    ManifoldCapsuleVsCapsuleSample() {
        B3Vec3 center1 = box3d().createB3Vec3(-2.0f, 0.0f, 0.0f);
        B3Vec3 center2 = box3d().createB3Vec3(2.0f, 0.0f, 0.0f);
        capsule = box3d().createB3Capsule(center1, center2, 1.0f);
        B3Quat identity = box3d().createB3Quat();
        setTransform(transformA, 1.0f, 1.0f, 0.0f, identity);
        setTransform(transformB, -4.0f, 1.0f, 0.0f, identity);
        dispose(identity, center2, center1);
        drawFrame();
    }

    @Override
    public void step(float deltaSeconds) {
        drawFrame();
    }

    @Override
    public void dispose() {
        super.dispose();
        dispose(capsule);
    }

    private void drawFrame() {
        clearFrame();
        B3Transform transformBtoA = box3d().InvMul(transformA, transformB);
        B3LocalManifold manifold = box3d().CollideCapsules(64, capsule, capsule, transformBtoA);
        drawCapsule(transformA, capsule, 0x008000, 1.0f);
        drawCapsule(transformB, capsule, 0x00FFFF, 1.0f);
        drawRegularManifold(manifold);
        dispose(manifold, transformBtoA);
    }
}
