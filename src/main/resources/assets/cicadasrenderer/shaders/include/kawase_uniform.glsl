#version 330

layout(std140) uniform Kawase {
    vec2 halfPixel;
    float offset;
    float saturation;
};