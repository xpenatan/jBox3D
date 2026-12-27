package com.github.xpenatan.box3d.gdx;

import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Quaternion;
import com.badlogic.gdx.math.Vector3;
import com.github.xpenatan.box3d.B3Quat;
import com.github.xpenatan.box3d.B3Transform;
import com.github.xpenatan.box3d.B3Vec3;

/**
 * Conversions between Box3D and libGDX math types.
 * <p>
 * Every method writes into a caller-owned output object and returns that same object for chaining.
 */
public final class GdxBox3DConverter {

    private GdxBox3DConverter() {
    }

    /** Converts a Box3D vector into a reusable libGDX vector. */
    public static Vector3 toGdx(B3Vec3 source, Vector3 out) {
        requireNonNull(source, "source");
        requireNonNull(out, "out");
        return out.set(source.GetX(), source.GetY(), source.GetZ());
    }

    /** Converts a libGDX vector into a reusable Box3D vector. */
    public static B3Vec3 toBox3D(Vector3 source, B3Vec3 out) {
        requireNonNull(source, "source");
        requireNonNull(out, "out");
        out.Set(source.x, source.y, source.z);
        return out;
    }

    /** Converts a Box3D quaternion into a reusable libGDX quaternion. */
    public static Quaternion toGdx(B3Quat source, Quaternion out) {
        requireNonNull(source, "source");
        requireNonNull(out, "out");
        B3Vec3 vector = source.GetV();
        try {
            return out.set(vector.GetX(), vector.GetY(), vector.GetZ(), source.GetS());
        }
        finally {
            vector.dispose();
        }
    }

    /** Converts a libGDX quaternion into a reusable Box3D quaternion. */
    public static B3Quat toBox3D(Quaternion source, B3Quat out) {
        requireNonNull(source, "source");
        requireNonNull(out, "out");
        out.Set(source.x, source.y, source.z, source.w);
        return out;
    }

    /** Converts a rigid Box3D transform into a reusable libGDX matrix. */
    public static Matrix4 toGdx(B3Transform source, Matrix4 out) {
        requireNonNull(source, "source");
        requireNonNull(out, "out");
        B3Vec3 position = source.GetP();
        B3Quat rotation = source.GetQ();
        B3Vec3 vector = rotation.GetV();
        try {
            return out.set(
                    position.GetX(), position.GetY(), position.GetZ(),
                    vector.GetX(), vector.GetY(), vector.GetZ(), rotation.GetS(),
                    1.0f, 1.0f, 1.0f);
        }
        finally {
            vector.dispose();
            rotation.dispose();
            position.dispose();
        }
    }

    /** Writes a libGDX position and rotation into a reusable Box3D transform. */
    public static B3Transform toBox3D(Vector3 position, Quaternion rotation, B3Transform out) {
        requireNonNull(position, "position");
        requireNonNull(rotation, "rotation");
        requireNonNull(out, "out");
        B3Vec3 outPosition = out.GetP();
        outPosition.Set(position.x, position.y, position.z);
        out.SetP(outPosition);
        outPosition.dispose();

        B3Quat outRotation = out.GetQ();
        outRotation.Set(rotation.x, rotation.y, rotation.z, rotation.w);
        out.SetQ(outRotation);
        outRotation.dispose();
        return out;
    }

    private static void requireNonNull(Object value, String name) {
        if(value == null) {
            throw new IllegalArgumentException(name + " cannot be null");
        }
    }
}
