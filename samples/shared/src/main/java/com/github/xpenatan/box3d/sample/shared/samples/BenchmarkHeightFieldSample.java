package com.github.xpenatan.box3d.sample.shared.samples;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import com.github.xpenatan.box3d.B3Body;
import com.github.xpenatan.box3d.B3HeightField;
import com.github.xpenatan.box3d.B3ShapeDef;
import com.github.xpenatan.box3d.B3Vec3;

/** Exact default geometry from {@code BenchmarkHeightField}. */
final class BenchmarkHeightFieldSample extends AbstractBox3DSample {
    private B3HeightField heightField;

    BenchmarkHeightFieldSample() {
        B3Body body = createBody(box3d().StaticBody(), -25.0f, 0.0f, -25.0f, null);
        B3Vec3 scale = box3d().createB3Vec3(1.0f, 1.0f, 1.0f);
        heightField = box3d().CreateWave(50, 50, scale, 0.02f, 0.04f, true);
        B3ShapeDef shapeDef = box3d().createB3ShapeDef();
        dispose(body.CreateHeightFieldShape(shapeDef, heightField), body, shapeDef, scale);
    }

    @Override
    public void dispose() {
        super.dispose();
        dispose(heightField);
    }
}
