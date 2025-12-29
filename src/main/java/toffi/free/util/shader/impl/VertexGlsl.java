package toffi.free.util.shader.impl;

/**
 * Create by Weximus
 *
 * @author Weximus
 * @version 1.0
 * @since 25.10.2025 9:50
 */

public class VertexGlsl implements IShader {

    @Override
    public String glsl() {
        return """
                #version 120
                 void main() {
                     gl_TexCoord[0] = gl_MultiTexCoord0;
                     gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;
                 }
                """;
    }
}
