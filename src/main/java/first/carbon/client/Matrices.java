package first.carbon.client;

import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

// com.mojang.math 的矩阵没有带绝对偏移的写入方法，这里按列主序补上（与原版 Uniform#set 的 store 一致）。
final class Matrices {
    private Matrices() {
    }

    // store 使用绝对下标写入，不推进 position，因此不能用 flip 界定范围。
    static FloatBuffer columnMajor(Matrix4f matrix, FloatBuffer buffer) {
        buffer.clear();
        matrix.store(buffer);
        buffer.position(0).limit(16);
        return buffer;
    }

    static void store(Matrix4f matrix, ByteBuffer data, int offset) {
        matrix.store(view(data, offset));
    }

    static void store(Matrix3f matrix, ByteBuffer data, int offset) {
        matrix.store(view(data, offset));
    }

    private static FloatBuffer view(ByteBuffer data, int offset) {
        ByteBuffer slice = data.duplicate();
        slice.position(offset);
        return slice.slice().order(ByteOrder.nativeOrder()).asFloatBuffer();
    }
}