package rolano.totemcpm;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.IdentityHashMap;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Matrix4fc;

final class FrameContact {
    private final float x, y, z, plane, scale;
    private float bottom = Float.POSITIVE_INFINITY;

    private FrameContact(Matrix4fc pose) {
        float a = pose.m10(), b = pose.m11(), c = pose.m12();
        scale = (float) Math.sqrt(a * a + b * b + c * c);
        float inv = 1.0f / scale;
        x = a * inv;
        y = b * inv;
        z = c * inv;
        plane = x * pose.m30() + y * pose.m31() + z * pose.m32();
    }

    MultiBufferSource wrap(MultiBufferSource buffers) {
        var wrapped = new IdentityHashMap<VertexConsumer, VertexConsumer>();
        return type -> {
            VertexConsumer raw = buffers.getBuffer(type);
            return wrapped.computeIfAbsent(raw, this::measure);
        };
    }

    private VertexConsumer measure(VertexConsumer renderer) {
        return new VertexConsumer() {
            @Override
            public VertexConsumer addVertex(float vx, float vy, float vz) {
                bottom = Math.min(bottom, x * vx + y * vy + z * vz);
                renderer.addVertex(vx, vy, vz);
                return this;
            }

            @Override
            public VertexConsumer setColor(int r, int g, int b, int a) {
                renderer.setColor(r, g, b, a);
                return this;
            }

            @Override
            public VertexConsumer setUv(float u, float v) {
                renderer.setUv(u, v);
                return this;
            }

            @Override
            public VertexConsumer setUv1(int u, int v) {
                renderer.setUv1(u, v);
                return this;
            }

            @Override
            public VertexConsumer setUv2(int u, int v) {
                renderer.setUv2(u, v);
                return this;
            }

            @Override
            public VertexConsumer setNormal(float nx, float ny, float nz) {
                renderer.setNormal(nx, ny, nz);
                return this;
            }
        };
    }

    static final class Fit {
        float offset;
        private long nextCheck;
        FrameContact probe;

        void prepare(Matrix4fc pose) {
            long now = System.nanoTime();
            probe = now < nextCheck ? null : new FrameContact(pose);
            if (probe != null) nextCheck = now + 250_000_000L;
        }

        void update(FrameContact probe) {
            if (Float.isFinite(probe.bottom) && probe.scale > 0) {
                offset = Math.clamp(offset + (probe.plane - probe.bottom) / probe.scale, -1.5f, 1.2f);
            }
        }
    }
}
