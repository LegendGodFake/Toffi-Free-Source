package toffi.free.util.shader;

import toffi.free.util.shader.impl.*;

/**
 * Create by Weximus
 *
 * @author Weximus
 * @version 1.0
 * @since 25.10.2025 9:50
 */

public class Shaders {

    public static Shaders instance = new Shaders();

    public IShader vertex = new VertexGlsl();
    public IShader smooth = new SmoothGlsl();
    public IShader roundedHead = new RoundedHeadGlsl();
    public IShader roundedImage = new RoundedImageGlsl();
    public IShader rounded = new RoundedGlsl();
}
