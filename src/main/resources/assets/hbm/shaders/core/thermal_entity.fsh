#version 150

uniform sampler2D Sampler0;
uniform vec3 ThermalTint;
in vec2 texCoord;
in vec4 vertexColor;
in float facing;
out vec4 fragColor;

void main() {
    vec4 texel = texture(Sampler0, texCoord);
    if (texel.a * vertexColor.a < 0.1) discard;
    float detail = dot(texel.rgb, vec3(0.299, 0.587, 0.114));
    float intensity = clamp(0.38 + 0.38 * detail + 0.24 * facing, 0.0, 1.0);
    fragColor = vec4(mix(ThermalTint * intensity, vec3(1.0), 0.16 * intensity * intensity), 1.0);
}
