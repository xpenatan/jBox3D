package com.github.xpenatan.box3d.sample.shared.samples;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import com.github.xpenatan.box3d.B3Body;
import com.github.xpenatan.box3d.B3Mesh;
import com.github.xpenatan.box3d.B3Quat;
import com.github.xpenatan.box3d.B3ShapeDef;
import com.github.xpenatan.box3d.B3Vec3;

/** Exact default scene from Mesh/Box. */
final class MeshBoxSample extends AbstractBox3DSample {
    private final B3Mesh boxMesh;

    MeshBoxSample() {
        addGroundBox(20.0f);
        B3Quat rotation = rotationY(0.25f * (float)Math.PI);
        B3Body meshBody = createBody(box3d().StaticBody(), 0.0f, -1.0f, 0.0f, rotation);
        B3Vec3 center = box3d().createB3Vec3(0.0f, 1.0f, 0.0f);
        B3Vec3 extents = box3d().createB3Vec3(1.0f, 1.0f, 1.0f);
        B3Vec3 one = box3d().createB3Vec3(1.0f, 1.0f, 1.0f);
        boxMesh = box3d().CreateBox(center, extents, true);
        B3ShapeDef shapeDef = box3d().createB3ShapeDef();
        dispose(meshBody.CreateMeshShape(shapeDef, boxMesh, one), meshBody, shapeDef);
        addDynamicBox(0.0f, 1.5f, 0.0f, 0.5f, 0.5f, 0.5f);
        dispose(one, extents, center, rotation);
    }

    @Override
    public void dispose() {
        super.dispose();
        dispose(boxMesh);
    }
}
