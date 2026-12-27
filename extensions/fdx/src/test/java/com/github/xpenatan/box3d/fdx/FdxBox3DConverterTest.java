package com.github.xpenatan.box3d.fdx;

import static com.github.xpenatan.box3d.JBox3DLoader.box3d;

import io.github.libfdx.math.Matrix4;
import io.github.libfdx.math.Quaternion;
import io.github.libfdx.math.Vector3;
import com.github.xpenatan.box3d.B3Quat;
import com.github.xpenatan.box3d.B3Transform;
import com.github.xpenatan.box3d.B3Vec3;
import com.github.xpenatan.box3d.JBox3DLoader;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class FdxBox3DConverterTest {
    private static final float EPSILON = 0.00001f;

    @BeforeClass
    public static void loadBox3D() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Throwable> error = new AtomicReference<Throwable>();
        JBox3DLoader.init((success, failure) -> {
            if(!success) {
                error.set(failure != null ? failure : new IllegalStateException("Box3D initialization failed"));
            }
            latch.countDown();
        });
        assertTrue("Box3D loader did not finish", latch.await(10, TimeUnit.SECONDS));
        if(error.get() != null) {
            throw new AssertionError("Box3D loader failed", error.get());
        }
    }

    @Test
    public void convertsVectorsBothWaysIntoReusableOutputs() {
        B3Vec3 box3dSource = box3d().createB3Vec3(1.25f, -2.5f, 3.75f);
        Vector3 fdxOut = new Vector3();
        B3Vec3 box3dOut = box3d().createB3Vec3();

        try {
            assertSame(fdxOut, FdxBox3DConverter.toFdx(box3dSource, fdxOut));
            assertVector(1.25f, -2.5f, 3.75f, fdxOut);
            assertSame(box3dOut, FdxBox3DConverter.toBox3D(new Vector3(-4.0f, 5.0f, 6.0f), box3dOut));
            assertVector(-4.0f, 5.0f, 6.0f, box3dOut);
        }
        finally {
            box3dOut.dispose();
            box3dSource.dispose();
        }
    }

    @Test
    public void convertsQuaternionsBothWaysIntoReusableOutputs() {
        B3Quat box3dSource = box3d().createB3Quat(0.1f, 0.2f, 0.3f, 0.9f);
        Quaternion fdxOut = new Quaternion();
        B3Quat box3dOut = box3d().createB3Quat();

        try {
            assertSame(fdxOut, FdxBox3DConverter.toFdx(box3dSource, fdxOut));
            assertQuaternion(0.1f, 0.2f, 0.3f, 0.9f, fdxOut);
            assertSame(box3dOut,
                    FdxBox3DConverter.toBox3D(new Quaternion(-0.2f, 0.4f, -0.1f, 0.85f), box3dOut));
            assertQuaternion(-0.2f, 0.4f, -0.1f, 0.85f, box3dOut);
        }
        finally {
            box3dOut.dispose();
            box3dSource.dispose();
        }
    }

    @Test
    public void convertsRigidTransformsBothWaysIntoReusableOutputs() {
        float halfSqrt = (float)Math.sqrt(0.5);
        B3Vec3 sourcePosition = box3d().createB3Vec3(2.0f, 3.0f, 4.0f);
        B3Quat sourceRotation = box3d().createB3Quat(0.0f, 0.0f, halfSqrt, halfSqrt);
        B3Transform box3dSource = box3d().createB3Transform(sourcePosition, sourceRotation);
        Matrix4 fdxOut = new Matrix4();
        B3Transform box3dOut = box3d().createB3Transform();

        try {
            assertSame(fdxOut, FdxBox3DConverter.toFdx(box3dSource, fdxOut));
            Vector3 transformed = fdxOut.transformPosition(new Vector3(1.0f, 0.0f, 0.0f), new Vector3());
            assertVector(2.0f, 4.0f, 4.0f, transformed);

            Vector3 position = new Vector3(-3.0f, 7.0f, 1.5f);
            Quaternion rotation = new Quaternion(0.25f, -0.5f, 0.1f, 0.75f);
            assertSame(box3dOut, FdxBox3DConverter.toBox3D(position, rotation, box3dOut));
            B3Vec3 resultPosition = box3dOut.GetP();
            B3Quat resultRotation = box3dOut.GetQ();
            try {
                assertVector(position.x(), position.y(), position.z(), resultPosition);
                assertQuaternion(rotation.x(), rotation.y(), rotation.z(), rotation.w(), resultRotation);
            }
            finally {
                resultRotation.dispose();
                resultPosition.dispose();
            }
        }
        finally {
            box3dOut.dispose();
            box3dSource.dispose();
            sourceRotation.dispose();
            sourcePosition.dispose();
        }
    }

    private static void assertVector(float x, float y, float z, Vector3 actual) {
        assertEquals(x, actual.x(), EPSILON);
        assertEquals(y, actual.y(), EPSILON);
        assertEquals(z, actual.z(), EPSILON);
    }

    private static void assertVector(float x, float y, float z, B3Vec3 actual) {
        assertEquals(x, actual.GetX(), EPSILON);
        assertEquals(y, actual.GetY(), EPSILON);
        assertEquals(z, actual.GetZ(), EPSILON);
    }

    private static void assertQuaternion(float x, float y, float z, float w, Quaternion actual) {
        assertEquals(x, actual.x(), EPSILON);
        assertEquals(y, actual.y(), EPSILON);
        assertEquals(z, actual.z(), EPSILON);
        assertEquals(w, actual.w(), EPSILON);
    }

    private static void assertQuaternion(float x, float y, float z, float w, B3Quat actual) {
        B3Vec3 vector = actual.GetV();
        try {
            assertVector(x, y, z, vector);
            assertEquals(w, actual.GetS(), EPSILON);
        }
        finally {
            vector.dispose();
        }
    }
}
