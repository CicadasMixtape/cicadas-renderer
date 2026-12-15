#version 330

in vec2 vertexCoord;
in vec4 vertexColor;

uniform sampler2D Sampler0;

out vec4 fragColor;

void main() {
    vec4 color = texture(Sampler0, vertexCoord);

    if (color.a < 0.01) {
        discard;
    }

    fragColor = color * vertexColor;
}