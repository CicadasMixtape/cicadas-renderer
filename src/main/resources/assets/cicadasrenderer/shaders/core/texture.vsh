#version 330

#moj_import <cicadasrenderer:vertices.glsl>
#moj_import <cicadasrenderer:projection_uniform.glsl>

in vec3 Position;
in vec2 UV0;
in vec2 Size;
in float Radius;
in float Squirt;
in vec4 Color;

out vec2 localCoord;
out vec2 vertexCoord;
out vec2 vertexSize;
out float vertexRadius;
out float vertexSquirt;
out vec4 vertexColor;

void main() {
    gl_Position = proj * modelView * vec4(Position, 1.0);
    localCoord = rvertexcoord(gl_VertexID);
    vertexCoord = UV0;
    vertexSize = Size;
    vertexRadius = Radius;
    vertexSquirt = Squirt;
    vertexColor = Color;
}