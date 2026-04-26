package io.github.startsmercury.simply_no_shading;

import java.util.regex.Pattern;
import org.slf4j.LoggerFactory;

/**
 * Patches Minecraft's {@code light.glsl} shader so that
 * {@code minecraft_mix_light} becomes a no-op that returns the colour
 * unchanged, disabling directional lighting on entities and block entities.
 */
public final class ShaderPreprocessor {

    /** The system moj_import path for the lighting include. */
    public static final String TARGET_FILE = "light.glsl";

    /**
     * Matches the {@code minecraft_mix_light} function signature so we can
     * rename it to {@code minecraft_mix_light_ignored} and add a macro that
     * replaces every call site with just {@code color}.
     */
    private static final Pattern FUNCTION_PATTERN = Pattern.compile(
        "(vec4\\s+minecraft_mix_light)\\("
    );

    private ShaderPreprocessor() {}

    /**
     * Processes the resolved source of {@code light.glsl}: renames the real
     * function to {@code _ignored} and inserts a macro that forwards every
     * call site to just return the colour value, skipping all lighting math.
     *
     * @param source the resolved GLSL source of {@code light.glsl}
     * @return the patched GLSL source
     */
    public static String process(final String source) {
        final var matcher = FUNCTION_PATTERN.matcher(source);
        if (!matcher.find()) {
            // Shader source doesn't look as expected; leave it untouched.
            LoggerFactory.getLogger("simply_no_shading").warn(
                "[ShaderPreprocessor] FUNCTION_PATTERN '{}' did not match light.glsl source. Entity shading will NOT be disabled. Source snippet: {}",
                FUNCTION_PATTERN.pattern(),
                source.substring(0, Math.min(source.length(), 300))
            );
            return source;
        }

        // Count lines before the match so we can restore correct #line info.
        final int linesBefore = countLines(source, matcher.start());

        final var before = source.substring(0, matcher.start());
        final var afterReturnType = source.substring(matcher.end(1)); // after "vec4 minecraft_mix_light"

        return before
            + "\n#line 0\n"
            + "#define minecraft_mix_light(lightDir0, lightDir1, normal, color) (color)\n"
            + "\n#line " + linesBefore + "\n"
            + "vec4 minecraft_mix_light_ignored"
            + afterReturnType;
    }

    private static int countLines(final String text, final int end) {
        int count = 0;
        for (int i = 0; i < end; i++) {
            if (text.charAt(i) == '\n') {
                count++;
            }
        }
        return count;
    }
}
