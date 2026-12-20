package org.lwjgl.opengl;

public class GL11 {
    public static final int GL_CURRENT_BIT = 0x1;
    public static final int GL_LIGHTING_BIT = 0x40;
    public static final int GL_DEPTH_BUFFER_BIT = 0x100;
    public static final int GL_ENABLE_BIT = 0x2000;
    public static final int GL_COLOR_BUFFER_BIT = 0x4000;
    public static final int GL_TRIANGLES = 4;
    public static final int GL_QUADS = 7;
    public static final int GL_ONE = 1;
    public static final int GL_SRC_ALPHA = 0x302;
    public static final int GL_ONE_MINUS_SRC_ALPHA = 0x303;
    public static final int GL_EXP = 0x800;
    public static final int GL_CULL_FACE = 0xB44;
    public static final int GL_LIGHTING = 0xB50;
    public static final int GL_ALPHA_TEST = 0xBC0;
    public static final int GL_BLEND = 0xBE2;
    public static final int GL_TEXTURE_2D = 0xDE1;
    public static void glPushAttrib(int a0) { }
    public static void glPopAttrib() { }
    public static void glPushMatrix() { }
    public static void glPopMatrix() { }
    public static void glColor4f(float a0, float a1, float a2, float a3) { }
    public static void glRotatef(float a0, float a1, float a2, float a3) { }
    public static void glEnable(int a0) { }
    public static void glDisable(int a0) { }
    public static void glBlendFunc(int a0, int a1) { }
    public static void glDepthMask(boolean a0) { }
    public static void glAlphaFunc(int a0, float a1) { }
}
