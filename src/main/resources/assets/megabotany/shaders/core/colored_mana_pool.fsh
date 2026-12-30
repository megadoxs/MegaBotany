#version 150
// [VanillaCopy] position_color_tex_lightmap.fsh, changes noted

uniform sampler2D Sampler0;

uniform vec4 ColorModulator;

in vec4 vertexColor;
in vec2 texCoord0;
in vec2 texCoord2;

out vec4 fragColor;

uniform float GameTime;
void main() {
    vec4 color = texture(Sampler0, texCoord0) * vertexColor;
    if (color.a < 0.1) {
        discard;
    }
    // Botania - adjust color
    // GameTime is in [0, 1) over course of the day, turn it back into ticks
    float time = GameTime * 24000.0;
    float c = sin(time / 80.0 + sin(texCoord0.x / 5.0 + (texCoord0.y - cos(time / 300.0) * 0.25) /
               ((1.0 - sin(time / 200.0) / 10.0) * 5.0)) * sin(time / 600.0) * 1000.0) * 0.5 + 0.5;

    // Base colour without the wave
    vec3 finalColor = clamp(color.rgb + vec3(0.0, 0.7, 0.9) * 0.3, 0.0, 1.0);

    float midpoint = 0.5;
    float darkAmount = 4.0;
    float lightAmount = 4.0;

    float lum = dot(finalColor, vec3(0.299, 0.587, 0.114));
    float diff = lum - midpoint;

    finalColor = diff < 0.0
        ? mix(finalColor, vec3(0.16, 0.04, 0.24), clamp(-diff * darkAmount, 0.0, 1.0))
        : mix(finalColor, vec3(1.0), clamp(diff * lightAmount, 0.0, 1.0));

    float waveStrength = 0.12; // higher = more visible wave

    finalColor = mix(vec3(waveStrength * 0.5), vec3(1.0 - waveStrength * 0.5), finalColor);
    finalColor += (0.5 - c) * waveStrength;

    fragColor = vec4(finalColor, color.a) * ColorModulator;
}