#version 120
#extension GL_ARB_shader_texture_lod : enable
// Dynamic Surroundings' window frost shader (MIT License, Copyright (c) OreCruncher), changed for 2P2R: the frost is
// drawn in 16 pixels per block like the blocks around it (2P2Rcompat, FrostPixels). DS loads this file instead of its
// own assets/dsurround/shaders/frost.frag.
//
// The frost texture spans 4 blocks (FrostRenderer), so a pixel of 1/16 block is a cell of 1/64 of it. FrostPixels
// moves each window's offset into the texture onto that grid, so the cells sit on the blocks' pixels. A cell shows
// the frost of its own texels (mip level 2, the thinnest of its four quarters) and grows by how far the frost has
// grown at its centre, so the whole cell frosts at once.

uniform sampler2D Sampler0;
uniform sampler2D Lightmap;
// x: the fog's mode: 0 none, 1 linear, 2 exp, 3 exp2
uniform vec4 Fog;

varying vec2 texCoord;
varying vec2 lightCoord;
varying vec4 vertexColor;

// How solid the haze and the brightest crystals are
const float HAZE_ALPHA = 0.3;
const float CRYSTAL_ALPHA = 0.85;
// Frost fades out toward the edge of its range (FrostField.RANGE)
const float FADE_DISTANCE = 32.0;
// Pixels across the texture: 4 blocks of 16
const float CELLS = 64.0;

vec4 cellFrost(vec2 cell) {
#ifdef GL_ARB_shader_texture_lod
    float q = 0.25 / CELLS;
    vec4 a = texture2DLod(Sampler0, cell + vec2(-q, -q), 2.0);
    vec4 b = texture2DLod(Sampler0, cell + vec2(q, -q), 2.0);
    vec4 c = texture2DLod(Sampler0, cell + vec2(-q, q), 2.0);
    vec4 d = texture2DLod(Sampler0, cell + vec2(q, q), 2.0);
    float r = max(max(a.r, b.r), max(c.r, d.r));
    return vec4(r, r, r, min(min(a.a, b.a), min(c.a, d.a)));
#else
    // The full-size texel at the cell's centre
    return texture2D(Sampler0, cell, -16.0);
#endif
}

void main() {
    vec2 cell = (floor(texCoord * CELLS) + 0.5) / CELLS;
    // How far the frost has grown at the cell's centre: step from here along the screen to the centre
    vec2 dx = dFdx(texCoord);
    vec2 dy = dFdy(texCoord);
    float gx = dFdx(vertexColor.a);
    float gy = dFdy(vertexColor.a);
    float grown = vertexColor.a;
    float det = dx.x * dy.y - dx.y * dy.x;
    if (abs(det) > 1.0e-14) {
        vec2 to = cell - texCoord;
        float sx = (to.x * dy.y - to.y * dy.x) / det;
        float sy = (dx.x * to.y - dx.y * to.x) / det;
        grown = clamp(grown + gx * sx + gy * sy, 0.0, 1.0);
    }
    if (grown <= 0.0)
        discard;
    vec4 frost = cellFrost(cell);
    float soft = 0.015;
    float cover = 1.0 - smoothstep(grown - soft, grown + soft, frost.a);
    // Where nothing has grown yet, no frost at all, however soft the edge
    cover *= smoothstep(0.0, 0.05, grown);
    float alpha = cover * mix(HAZE_ALPHA, CRYSTAL_ALPHA, smoothstep(0.3, 1.0, frost.r));
    float visible = 1.0;
    if (Fog.x > 2.5)
        visible = exp(-pow(gl_Fog.density * gl_FogFragCoord, 2.0));
    else if (Fog.x > 1.5)
        visible = exp(-gl_Fog.density * gl_FogFragCoord);
    else if (Fog.x > 0.5)
        visible = (gl_Fog.end - gl_FogFragCoord) * gl_Fog.scale;
    alpha *= clamp(visible, 0.0, 1.0);
    alpha *= 1.0 - smoothstep(FADE_DISTANCE * 0.75, FADE_DISTANCE, gl_FogFragCoord);
    if (alpha <= 0.004)
        discard;
    vec3 color = vertexColor.rgb * texture2D(Lightmap, lightCoord).rgb * mix(0.75, 1.0, frost.r);
    gl_FragColor = vec4(color * alpha, alpha);
}
