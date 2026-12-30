#version 150

#moj_import <fog.glsl>

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;
uniform float GameTime;

in float vertexDistance;
in vec4 vertexColor;
in vec2 texCoord0;

out vec4 fragColor;

void main() {
    vec4 tex = texture(Sampler0, texCoord0);
    if (tex.a < 0.1) {
        discard;
    }
    float time = GameTime * 24000.0;
    float brightness = 0.65;
    float alpha = min(1.0, sin(time / 30.0) * 0.5 + 0.75);

    vec3 rgb = tex.rgb * vertexColor.rgb;
    rgb = min(rgb + rgb * rgb * 1.15 * brightness, vec3(1.0));

    if (tex.a > 0.35) {
        bool darkCore = dot(vertexColor.rgb, vec3(1.0 / 3.0)) < 0.2;
        rgb = darkCore ? rgb + 0.25 : rgb * 0.7;
    }

    vec4 color = vec4(rgb, alpha * vertexColor.a) * ColorModulator;
    fragColor = linear_fog(color, vertexDistance, FogStart, FogEnd, FogColor);
}