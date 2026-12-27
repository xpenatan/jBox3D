package com.github.xpenatan.box3d.sample.shared.samples;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import com.github.xpenatan.box3d.B3Hull;
import com.github.xpenatan.box3d.B3LocalManifold;
import com.github.xpenatan.box3d.B3Quat;
import com.github.xpenatan.box3d.B3Transform;
import com.github.xpenatan.box3d.B3Vec3;

/** Exact default port of Manifold / Hull vs Hull. */
final class ManifoldHullVsHullSample extends ManifoldSampleBase {
    private final B3Hull hullA;
    private final B3Hull hullB;

    ManifoldHullVsHullSample() {
        B3Vec3 localPosition = box3d().createB3Vec3(1.0f, 0.5f, 0.0f);
        B3Quat identity = box3d().createB3Quat();
        B3Transform localTransform = box3d().createB3Transform(localPosition, identity);
        hullA = box3d().CreateTransformedBox(0.5f, 1.0f, 1.0f, localTransform);
        hullB = box3d().CreateBox(0.5f, 0.5f, 0.5f);
        setTransform(transformA, 0.0f, 0.0f, 0.0f, identity);
        setTransform(transformB, 0.0f, 0.0f, 0.0f, identity);
        dispose(localTransform, identity, localPosition);
        drawFrame();
    }

    @Override
    public void step(float deltaSeconds) {
        drawFrame();
    }

    @Override
    public void dispose() {
        super.dispose();
        dispose(hullB, hullA);
    }

    private void drawFrame() {
        clearFrame();
        B3Transform transformBtoA = box3d().InvMul(transformA, transformB);
        B3LocalManifold manifold = box3d().CollideHulls(64, hullA, hullB, transformBtoA);
        drawHull(transformA, hullA, 0x008000);
        drawHull(transformB, hullB, 0x00FFFF);
        drawRegularManifold(manifold);
        dispose(manifold, transformBtoA);
    }
}
