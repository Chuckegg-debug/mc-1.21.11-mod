#version 330

uniform sampler2D InSampler;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

layout(std140) uniform OutlineConfig {
    float Thickness;
    vec4 ItemFill;
    vec4 ItemOutline;
};

in vec2 texCoord;

out vec4 fragColor;

void main(){
    vec2 oneTexel = 1.0 / InSize;
    int r = int(clamp(Thickness, 1.0, 8.0));

    vec4 center = texture(InSampler, texCoord);
    float maxAlpha = center.a;
    vec3 weighted = vec3(0.0);
    float weight = 0.0;

    for (int x = -r; x <= r; x++) {
        for (int y = -r; y <= r; y++) {
            vec4 s = texture(InSampler, texCoord + vec2(float(x), float(y)) * oneTexel);
            maxAlpha = max(maxAlpha, s.a);
            weighted += s.rgb * s.a;
            weight += s.a;
        }
    }

    float edge = maxAlpha - center.a;
    vec3 outColor = weight > 0.0 ? weighted / weight : vec3(0.0);

    if (edge > 0.001) {
        fragColor = vec4(outColor, 1.0);
    } else if (center.a > 0.5 && distance(center.rgb, ItemOutline.rgb) < 0.05) {
        fragColor = vec4(ItemFill.rgb, ItemFill.a);
    } else {
        fragColor = vec4(0.0);
    }
}
