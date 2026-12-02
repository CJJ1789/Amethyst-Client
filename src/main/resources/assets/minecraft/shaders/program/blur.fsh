#version 120

// 1.0.3：原版这张 blur.fsh 里用了 `sample` 当变量名。`sample` 在 GLSL 里是保留字，
// Mesa（Linux 桌面、Zink/Adreno 这类 GL-on-Vulkan 转译层）会直接拒绝编译：
//   Invalid shaders/program/blur.fsh: syntax error, unexpected SAMPLE
// 结果就是实体描边/后处理那套 blur 完全跑不起来。这里换成 texel，其余算法照旧。

uniform sampler2D DiffuseSampler;

varying vec2 texCoord;
varying vec2 oneTexel;

uniform vec2 InSize;

uniform vec2 BlurDir;
uniform float Radius;

void main() {
    vec4 blurred = vec4(0.0);
    float totalStrength = 0.0;
    float totalAlpha = 0.0;
    float totalSamples = 0.0;
    for(float r = -Radius; r <= Radius; r += 1.0) {
        vec4 texel = texture2D(DiffuseSampler, texCoord + oneTexel * r * BlurDir);

		// Accumulate average alpha
        totalAlpha = totalAlpha + texel.a;
        totalSamples = totalSamples + 1.0;

		// Accumulate smoothed blur
        float strength = 1.0 - abs(r / Radius);
        totalStrength = totalStrength + strength;
        blurred = blurred + texel;
    }
    gl_FragColor = vec4(blurred.rgb / (Radius * 2.0 + 1.0), totalAlpha);
}
