package com.github.xpenatan.box3d;

/** Owns a native debug draw and forwards its callbacks to the renderer. */
public class B3DebugRenderer implements B3DebugDrawImplCustom {
    public final B3DebugDrawEm debugDraw = JBox3DLoader.box3d().createB3DebugDrawEm();

    public B3DebugRenderer() {
        debugDraw.SetListener(this);
    }

    public final void dispose() {
        if(!debugDraw.isDisposed()) {
            debugDraw.dispose();
            onNativeDispose();
        }
    }

    protected void onNativeDispose() {}

    @Override public void DrawShape(B3DebugShape shape, B3Transform transform, int color) {}
    @Override public void DrawSegment(B3Vec3 p1, B3Vec3 p2, int color) {}
    @Override public void DrawTransform(B3Transform transform) {}
    @Override public void DrawPoint(B3Vec3 point, float size, int color) {}
    @Override public void DrawSphere(B3Vec3 point, float radius, int color, float alpha) {}
    @Override public void DrawCapsule(B3Vec3 p1, B3Vec3 p2, float radius, int color, float alpha) {}
    @Override public void DrawBounds(B3AABB bounds, int color) {}
    @Override public void DrawBox(B3Vec3 extents, B3Transform transform, int color) {}
}
