package com.github.xpenatan.box3d.sample.shared.samples;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import com.github.xpenatan.box3d.B3Body;
import com.github.xpenatan.box3d.B3BodyDef;
import com.github.xpenatan.box3d.B3Capsule;
import com.github.xpenatan.box3d.B3QueryFilter;
import com.github.xpenatan.box3d.B3RayResult;
import com.github.xpenatan.box3d.B3ShapeDef;
import com.github.xpenatan.box3d.B3Transform;
import com.github.xpenatan.box3d.B3Vec3;

/** Exact port of Collision / Capsule Cast Ray. */
final class CapsuleCastRaySample extends AbstractBox3DSample {
    CapsuleCastRaySample() {
        B3BodyDef bodyDef = box3d().createB3BodyDef();
        bodyDef.SetType(box3d().KinematicBody());
        B3Body body = world().CreateBody(bodyDef);
        B3ShapeDef shapeDef = box3d().createB3ShapeDef();
        B3Vec3 center1 = box3d().createB3Vec3(0.0f, 0.0f, 0.0f);
        B3Vec3 center2 = box3d().createB3Vec3(0.0f, 1.0f, 0.0f);
        B3Capsule capsule = box3d().createB3Capsule(center1, center2, 0.5f);
        dispose(body.CreateCapsuleShape(shapeDef, capsule));

        addDebugGroundGrid(10);
        addDebugAxes(0.0f, 0.0f, 0.0f, 0.4f);
        B3Vec3 origin = box3d().createB3Vec3(-1.0f, 0.5f, 0.0f);
        B3Vec3 translation = box3d().createB3Vec3(2.0f, 0.0f, 0.0f);
        B3Vec3 end = box3d().createB3Vec3(1.0f, 0.5f, 0.0f);
        B3QueryFilter filter = box3d().createB3QueryFilter();
        B3Transform identity = box3d().createB3Transform();
        B3RayResult result = body.CastRay(origin, translation, filter, 1.0f, identity);
        world().AddDebugSegment(origin, end, 0x808080);
        world().AddDebugPoint(origin, 4.0f, 0x008000);
        world().AddDebugPoint(end, 4.0f, 0xFF0000);
        if(result.GetHit()) {
            B3Vec3 point = result.GetPoint();
            world().AddDebugPoint(point, 4.0f, 0xFFA500);
            dispose(point);
        }
        dispose(result, identity, filter, end, translation, origin, capsule, center2, center1, shapeDef, body,
                bodyDef);
    }
}
