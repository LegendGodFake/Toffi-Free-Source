package toffi.free.util.shader.exception;

/**
 * Create by Weximus
 *
 * @author Weximus
 * @version 1.0
 * @since 25.10.2025 9:48
 */

public class UndefinedShader extends Throwable {

    private String shader;

    @Override
    public String getMessage() {
        return shader;
    }

    public UndefinedShader(String shader) {
        this.shader = shader;
    }
}
