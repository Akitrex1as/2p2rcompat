package p2rcompat.shader;

/**
 * What {@link PlanetSky} changes in Complementary shaders (written for Reimagined r5.10.1). The first changes, light and
 * glowing textures, work in every world. The rest sit behind P2R_AIRLESS (worlds without air) or P2R_OWN_SKY (Venus,
 * Titan and Proxima b) or P2R_OWN_BODIES (the other worlds with air), which only the programs for those worlds define, so the sky of the
 * Earth stays as it is. P2R_STORM_FOG is for Mars: only its moons and its dust storms differ there from the pack's own look.
 * Brightness here is the pack's own: 1.0 is the plain texture colour, above that it glows.
 */
final class PackEdits {

    private PackEdits() {
    }

    /** Takes the light level out of the opacity of a face, see EmissiveTextures. */
    private static final String HELD_GLOW_READ =
            "    vec4 p2rTint = glColor;\n"
                    + "    float p2rGlow = 0.0;\n"
                    + "    if (p2rTint.a > 0.775 && p2rTint.a < 0.965) {\n"
                    + "        p2rGlow = floor((p2rTint.a * 255.0 - 198.5) / 3.0) / 15.0;\n"
                    + "        p2rTint.a = 1.0;\n"
                    + "    }\n"
                    + "    color *= p2rTint;\n";
    private static final String HELD_GLOW_USE =
            "        if (p2rGlow > 0.0) {\n"
                    + "            emission = 1.6 * p2rGlow;\n"
                    + "            lmCoordM = vec2(0.0);\n"
                    + "        }\n\n";

    /** File, the one place to find in it, what to put there. */
    static final String[][] EDITS = {
            // Weak block light (a redstone torch in the hand, the far edge of a torch's light) was several times darker than
            // without shaders. This lifts the levels below about 10, the more the higher the player's brightness setting.
            {"lib/lighting/smoothLighting.glsl",
                    "    return pow(lightmapSteep + lightmapCalm, 2.25);\n",
                    "    return pow(lightmapSteep + lightmapCalm, 2.25) + 5.0 * vsBrightness * light * pow2(1.0 - light);\n"},
            // Emissive textures: EmissiveTextures marks their faces by the opacity of the vertices, 200 + 3 * light level
            // of 255. They get their brightness here, whatever the light around.
            {"program/gbuffers_terrain.glsl",
                    "\nin vec4 glColorRaw;\n",
                    "\nin vec4 glColorRaw;\nflat in float p2rGlow;\n"},
            {"program/gbuffers_terrain.glsl",
                    "    #include \"/lib/materials/materialHandling/terrainMaterials.glsl\"\n",
                    "    #include \"/lib/materials/materialHandling/terrainMaterials.glsl\"\n"
                            + "\n"
                            + "    if (p2rGlow > 0.0) {\n"
                            + "        emission = 1.6 * p2rGlow;\n"
                            + "        lmCoordM = vec2(0.0);\n"
                            + "        smoothnessG = 0.0;\n"
                            + "    }\n"},
            {"program/gbuffers_terrain.glsl",
                    "\nout vec4 glColorRaw;\n",
                    "\nout vec4 glColorRaw;\nflat out float p2rGlow;\n"},
            {"program/gbuffers_terrain.glsl",
                    "    glColorRaw = gl_Color;\n",
                    "    glColorRaw = gl_Color;\n"
                            + "    p2rGlow = 0.0;\n"
                            + "    if (glColorRaw.a > 0.775 && glColorRaw.a < 0.965) {\n"
                            + "        p2rGlow = floor((glColorRaw.a * 255.0 - 198.5) / 3.0) / 15.0;\n"
                            + "        glColorRaw.a = 1.0;\n"
                            + "    }\n"},
            // Held and dropped items have the same marks on faces that glow, see LitItemModel.
            {"program/gbuffers_hand.glsl",
                    "        color *= glColor;\n",
                    HELD_GLOW_READ},
            {"program/gbuffers_hand.glsl",
                    "        #ifdef IRIS_INLINE_GLINT\n",
                    HELD_GLOW_USE + "        #ifdef IRIS_INLINE_GLINT\n"},
            {"program/gbuffers_entities.glsl",
                    "    color *= glColor;\n",
                    HELD_GLOW_READ},
            {"program/gbuffers_entities.glsl",
                    "        #ifdef IRIS_INLINE_GLINT\n",
                    HELD_GLOW_USE + "        #ifdef IRIS_INLINE_GLINT\n"},
            // The pack knows the redstone torch of newer versions of the game. The yellow, orange and white heart of 1.12's was
            // left dark or dim in the middle of a glowing flame.
            {"lib/materials/specificMaterials/terrain/redstoneTorch.glsl",
                    "if (color.r > 0.65 && abs(color.g - color.b) < 0.1) {\n",
                    "if (color.r > 0.9 && color.g > 0.5) {\n"
                            + "    emission = 2.4;\n"
                            + "    color.rgb *= color.rgb;\n"
                            + "} else if (color.r > 0.65 && abs(color.g - color.b) < 0.1) {\n"},
            // The game's own fog, which the pack does not look at: GameFog gives its numbers. Dynamic Surroundings brings it
            // closer in rain, snow and dust storms; on some planets their mod sets a haze, thicker by the blocks (density).
            {"lib/uniforms.glsl",
                    "uniform float rainFactor;\n",
                    "uniform float rainFactor;\nuniform float p2rFogStart;\nuniform float p2rFogEnd;\nuniform float p2rFogDensity;\n"},
            {"lib/atmospherics/fog/mainFog.glsl",
                    "void DoFog(inout vec4 color, inout float skyFade, float lViewPos, vec3 playerPos, float VdotU, float VdotS, float dither, bool isReflection, float lBlockPos) {\n",
                    "#if defined OVERWORLD && defined ATMOSPHERIC_FOG && defined BORDER_FOG\n"
                            + "    #define P2R_GAME_FOG\n"
                            // the haze counts in any weather where the planet's set asks for it, all the rest only in the rain
                            + "    void p2rDoGameFog(inout vec4 color, float dist, float VdotU, float VdotS, float dither) {\n"
                            + "        if (isEyeInWater != 0) return;\n"
                            + "        float fog = 0.0;\n"
                            + "        if (p2rFogDensity > 0.0005) {\n"
                            + "            fog = 1.0 - exp(-p2rFogDensity * dist);\n"
                            + "            #if !defined P2R_GAME_HAZE && !defined P2R_STORM_FOG\n"
                            + "                fog *= rainFactor;\n"
                            + "            #endif\n"
                            + "        } else if (p2rFogEnd > p2rFogStart) {\n"
                            + "            fog = clamp((dist - p2rFogStart) / (p2rFogEnd - p2rFogStart), 0.0, 1.0);\n"
                            // not in caves
                            + "            fog *= rainFactor * min(2.0 * eyeBrightnessM, 1.0);\n"
                            + "        }\n"
                            + "        if (fog < 0.004) return;\n"
                            + "        #if defined P2R_OWN_SKY || defined P2R_STORM_FOG\n"
                            + "            vec3 fogColorM = p2rShow(fogColor);\n"
                            + "        #else\n"
                            + "            vec3 fogColorM = GetSky(VdotU, VdotS, dither, true, false);\n"
                            + "        #endif\n"
                            + "        color = mix(color, vec4(fogColorM, 0.0), fog);\n"
                            + "    }\n"
                            + "#endif\n\n"
                            + "void DoFog(inout vec4 color, inout float skyFade, float lViewPos, vec3 playerPos, float VdotU, float VdotS, float dither, bool isReflection, float lBlockPos) {\n"},
            {"lib/atmospherics/fog/mainFog.glsl",
                    "        DoAtmosphericFog(color, playerPos, lViewPosAtm, VdotS, dither);\n",
                    "        #ifdef P2R_GAME_HAZE\n"
                            + "            if (p2rFogDensity <= 0.0005)\n"
                            + "        #endif\n"
                            + "        DoAtmosphericFog(color, playerPos, lViewPosAtm, VdotS, dither);\n"
                            + "        #if defined P2R_GAME_FOG && !defined P2R_STORM_FOG\n"
                            + "            p2rDoGameFog(color, lViewPosAtm, VdotU, VdotS, dither);\n"
                            + "        #endif\n"},
            // A dust storm also hides the edge of the world, the sky with its clouds and the light shafts. Its haze over the sky
            // is counted as the game does, see p2rSkyOnScreen. Sunlight gets weaker, the dust flies as dense as in the game.
            {"lib/atmospherics/fog/mainFog.glsl",
                    "    if (isEyeInWater == 1) DoWaterFog(color, lViewPos);\n",
                    "    #if defined P2R_GAME_FOG && defined P2R_STORM_FOG\n"
                            + "        p2rDoGameFog(color, isReflection ? lViewPos * max0(1.0 - lBlockPos / lViewPos) : lViewPos, VdotU, VdotS, dither);\n"
                            + "    #endif\n\n"
                            + "    if (isEyeInWater == 1) DoWaterFog(color, lViewPos);\n"},
            {"program/deferred1.glsl",
                    "    float cloudLinearDepth = 1.0;\n",
                    "    #ifdef P2R_STORM_FOG\n"
                            + "        bool p2rStorm = isEyeInWater == 0 && p2rFogDensity > 0.0005;\n"
                            + "        float p2rSkyWay = 13.6 / max(VdotU, 0.0001);\n"
                            + "        if (p2rStorm && z0 >= 1.0) color.rgb = mix(p2rShow(fogColor), color.rgb, exp(-p2rFogDensity * p2rSkyWay));\n"
                            + "    #endif\n\n"
                            + "    float cloudLinearDepth = 1.0;\n"},
            // the clouds get their dust before they are laid over the land, or they shine through at their thin edges
            {"program/deferred1.glsl",
                    "            color = mix(color, vec4(clouds.rgb, 0.0), clouds.a);\n",
                    "            #ifdef P2R_STORM_FOG\n"
                            + "                if (p2rStorm) clouds.rgb = mix(p2rShow(fogColor), clouds.rgb, exp(-p2rFogDensity * max(p2rSkyWay, 80.0)));\n"
                            + "            #endif\n"
                            + "            color = mix(color, vec4(clouds.rgb, 0.0), clouds.a);\n"},
            {"program/composite1.glsl",
                    "    #ifdef NETHER_STORM\n"
                            + "        volumetricEffect = GetNetherStorm(",
                    "    #ifdef P2R_STORM_FOG\n"
                            + "        volumetricEffect.rgb *= exp(-p2rFogDensity * 40.0);\n"
                            + "    #endif\n\n"
                            + "    #ifdef NETHER_STORM\n"
                            + "        volumetricEffect = GetNetherStorm("},
            // no clouds, fog, light shafts, aurora or rainbow
            {"lib/common.glsl",
                    "    #if defined WAVING_FOLIAGE || defined WAVING_LEAVES || defined WAVING_LAVA || defined WAVING_LILY_PAD\n",
                    "    #ifdef P2R_AIRLESS\n"
                            + "        #undef VL_CLOUDS_ACTIVE\n"
                            + "        #undef CLOUDS_REIMAGINED\n"
                            + "        #undef CLOUDS_UNBOUND\n"
                            + "        #undef CLOUD_SHADOWS\n"
                            + "        #undef ATMOSPHERIC_FOG\n"
                            + "        #undef CAVE_FOG\n"
                            + "        #undef BLOOM_FOG\n"
                            + "        #undef BLOOM_FOG_COMPOSITE1\n"
                            + "        #undef BLOOM_FOG_COMPOSITE3\n"
                            + "        #undef MOTION_BLUR_BLOOM_FOG_FIX\n"
                            + "        #undef LIGHTSHAFTS_ACTIVE\n"
                            + "        #undef LIGHTSHAFT_SMOKE\n"
                            + "        #undef RAINBOWS\n"
                            + "        #define RAINBOWS 0\n"
                            + "        #undef NIGHT_NEBULAE\n"
                            + "        #define NIGHT_NEBULAE 0\n"
                            + "        #undef AURORA_STYLE\n"
                            + "        #define AURORA_STYLE 0\n"
                            // the pack's own round Sun and Moon would be drawn over the planet's sky
                            + "        #undef SUN_MOON_STYLE\n"
                            + "        #define SUN_MOON_STYLE 1\n"
                            + "    #endif\n"
                            // the air is too thick for light shafts
                            + "    #ifdef P2R_OWN_SKY\n"
                            + "        #undef CLOUD_SHADOWS\n"
                            + "        #undef LIGHTSHAFTS_ACTIVE\n"
                            + "        #undef LIGHTSHAFT_SMOKE\n"
                            + "        #undef RAINBOWS\n"
                            + "        #define RAINBOWS 0\n"
                            + "        #undef NIGHT_NEBULAE\n"
                            + "        #define NIGHT_NEBULAE 0\n"
                            + "        #undef AURORA_STYLE\n"
                            + "        #define AURORA_STYLE 0\n"
                            + "        #undef SUN_MOON_STYLE\n"
                            + "        #define SUN_MOON_STYLE 1\n"
                            + "    #endif\n\n"
                            + "    #if defined WAVING_FOLIAGE || defined WAVING_LEAVES || defined WAVING_LAVA || defined WAVING_LILY_PAD\n"},
            // the light shaft value is kept between frames only while there are light shafts
            {"program/composite1.glsl",
                    "    #if LIGHTSHAFT_QUALI_DEFINE > 0 && LIGHTSHAFT_BEHAVIOUR == 1 && SHADOW_QUALITY >= 1 && defined OVERWORLD || defined END\n",
                    "    #if LIGHTSHAFT_QUALI_DEFINE > 0 && LIGHTSHAFT_BEHAVIOUR == 1 && SHADOW_QUALITY >= 1 && defined OVERWORLD && !defined P2R_AIRLESS && !defined P2R_OWN_SKY || defined END\n"},
            // black sky, also for reflections and for the fog that hides the edge of the loaded world
            {"lib/atmospherics/sky.glsl",
                    "    vec3 GetSky(float VdotU, float VdotS, float dither, bool doGlare, bool doGround) {\n",
                    "    vec3 GetSky(float VdotU, float VdotS, float dither, bool doGlare, bool doGround) {\n"
                            + "        #ifdef P2R_AIRLESS\n"
                            + "            if (isEyeInWater != 1) return vec3(0.0);\n"
                            + "        #endif\n"},
            {"lib/atmospherics/sky.glsl",
                    "    vec3 GetLowQualitySky(float VdotU, float VdotS, float dither, bool doGlare, bool doGround) {\n",
                    "    vec3 GetLowQualitySky(float VdotU, float VdotS, float dither, bool doGlare, bool doGround) {\n"
                            + "        #ifdef P2R_AIRLESS\n"
                            + "            if (isEyeInWater != 1) return vec3(0.0);\n"
                            + "        #endif\n"},
            // stars do not fade by day or near the horizon
            {"lib/atmospherics/stars.glsl",
                    "    star *= min1(VdotU * 3.0) * max0(1.0 - pow(abs(VdotS) * 1.002, 100.0));\n",
                    "    #ifdef P2R_AIRLESS\n"
                            + "        star *= min1(VdotU * 30.0) * max0(1.0 - pow(abs(VdotS) * 1.002, 100.0));\n"
                            + "    #else\n"
                            + "    star *= min1(VdotU * 3.0) * max0(1.0 - pow(abs(VdotS) * 1.002, 100.0));\n"
                            + "    #endif\n"},
            {"lib/atmospherics/stars.glsl",
                    "    star *= invRainFactor * pow2(pow2(invNoonFactor2)) * (1.0 - 0.5 * sunVisibility);\n",
                    "    #ifndef P2R_AIRLESS\n"
                            + "        star *= invRainFactor * pow2(pow2(invNoonFactor2)) * (1.0 - 0.5 * sunVisibility);\n"
                            + "    #endif\n"
                            + "    #if defined P2R_OWN_SKY && !defined P2R_OWN_BODIES\n"
                            + "        star *= 0.3;\n"
                            + "    #endif\n"},
            // white Sun at any hour; shadows get only what the ground reflects
            {"lib/colors/lightAndAmbientColors.glsl",
                    "        vec3 lightColor   = mix(clearLightColor, rainLightColor, rainFactor);\n",
                    "        #ifdef P2R_AIRLESS\n"
                            + "            vec3 lightColor   = mix(vec3(0.07, 0.08, 0.11), vec3(1.50, 1.45, 1.36), sunVisibility2);\n"
                            + "        #elif defined P2R_OWN_SKY\n"
                            // the light takes half of the sky's colour; rain leaves little of the Sun
                            + "            vec3 p2rTint = mix(vec3(1.0), skyColor / max(GetLuminance(skyColor), 0.02), 0.5);\n"
                            + "            vec3 lightColor   = p2rTint * mix(0.05, 1.0, sunVisibility2) * (1.0 - 0.88 * rainFactor);\n"
                            + "        #elif defined P2R_STORM_FOG\n"
                            + "            vec3 lightColor   = mix(clearLightColor, rainLightColor, rainFactor) * (1.0 - 0.7 * min(p2rFogDensity * 6.0, 1.0));\n"
                            + "        #else\n"
                            + "        vec3 lightColor   = mix(clearLightColor, rainLightColor, rainFactor);\n"
                            + "        #endif\n"},
            {"lib/colors/lightAndAmbientColors.glsl",
                    "        vec3 ambientColor = mix(clearAmbientColor, rainAmbientColor, rainFactor);\n",
                    "        #ifdef P2R_AIRLESS\n"
                            + "            vec3 ambientColor = mix(vec3(0.13, 0.14, 0.18), vec3(0.24, 0.25, 0.27), sunVisibility2);\n"
                            + "        #elif defined P2R_OWN_SKY\n"
                            + "            vec3 ambientColor = p2rTint * mix(0.28, 0.85, sunVisibility2) * (1.0 - 0.4 * rainFactor);\n"
                            + "        #else\n"
                            + "        vec3 ambientColor = mix(clearAmbientColor, rainAmbientColor, rainFactor);\n"
                            + "        #endif\n"},
            // pictures in the sky: see-through pixels are dropped (the game's alpha test does not reach this program, and
            // they would show as a white square), a sunlit planet glows softly, the Milky Way stays dim, the white of the
            // Sun glows most. Galacticraft draws the Earth under its station at half brightness; most of that is undone.
            // The black film over a whole planet (alpha 0.4-0.55, drawn with the planet's texture on) is dropped, the
            // pack's tonemap is dark enough.
            {"program/gbuffers_skytextured.glsl",
                    "        if (isSun || isMoon) {\n",
                    "        #ifdef P2R_AIRLESS\n"
                            + "            if (color.a < 0.02) discard;\n"
                            + "            float p2rTint = max(glColor.r, max(glColor.g, glColor.b));\n"
                            + "            if (p2rTint < 0.01 && glColor.a > 0.35 && glColor.a < 0.6) discard;\n"
                            + "            color.rgb /= clamp(p2rTint, 0.7, 1.0);\n"
                            + "            float p2rWhite = smoothstep(0.6, 0.95, min(color.r, min(color.g, color.b)));\n"
                            + "            p2rWhite *= smoothstep(0.9, 0.97, VdotS);\n"
                            + "            float p2rLit = smoothstep(0.1, 0.4, max(color.r, max(color.g, color.b)));\n"
                            + "            gl_FragData[0] = vec4(color.rgb * (1.1 + 0.3 * p2rLit + 3.4 * p2rWhite), color.a * clamp(glColor.a, 0.0, 1.0));\n"
                            + "            return;\n"
                            + "        #endif\n\n"
                            // Venus and Titan: the mod's own small Sun; Saturn shows through the haze
                            + "        #if defined P2R_OWN_SKY && !defined P2R_OWN_BODIES\n"
                            + "            if (color.a < 0.02) discard;\n"
                            + "            bool p2rSun = VdotS > 0.95;\n"
                            + "            gl_FragData[0] = vec4(color.rgb * (p2rSun ? 1.6 : 0.8), color.a * clamp(glColor.a, 0.0, 1.0) * (p2rSun ? 1.0 : 0.7));\n"
                            + "            return;\n"
                            + "        #endif\n\n"
                            // Other worlds with air. The pack takes every picture on the Sun's side for the Sun and every other for
                            // the Moon: the stars of Alpha Centauri turned orange, of the galaxies only crumbs were left. Here the
                            // pictures keep their colours and fade by day as the mod wants. The Sun's picture is at most 32 pixels
                            // high, the galaxies' are bigger; the pictures of stars are 8 or 12, of moons 16.
                            + "        #ifdef P2R_OWN_BODIES\n"
                            + "            if (color.a < 0.02 || glColor.a < 0.004 || VdotU < -0.08) discard;\n"
                            + "            float p2rAlpha = color.a * clamp(glColor.a, 0.0, 1.0);\n"
                            + "            if (tSize.y < 12.5 || VdotS > 0.985 && (tSize.y < 32.5 || glColor.a > 0.95)) {\n"
                            + "                color.rgb *= color.rgb * 2.4;\n"
                            + "            } else {\n"
                            + "                color.rgb *= 1.1 + 0.3 * smoothstep(0.1, 0.4, max(color.r, max(color.g, color.b)));\n"
                            + "                if (tSize.y > 32.5) p2rAlpha *= GetHorizonFactor(VdotU) * (1.0 - rainFactor);\n"
                            + "            }\n"
                            + "            gl_FragData[0] = vec4(color.rgb, p2rAlpha);\n"
                            + "            return;\n"
                            + "        #endif\n\n"
                            // Mars: the pack's own sky, but Deimos and the galaxies on the Sun's side were golden like the Sun, and the
                            // galaxies did not fade by day. Moons are told by the size of their pictures; they cover the sky, see
                            // MarsMoonsMixin, only their dark parts let it through.
                            + "        #ifdef P2R_STORM_FOG\n"
                            + "            if (tSize == vec2(45.0) || tSize == vec2(48.0)) {\n"
                            + "                if (color.a < 0.02) discard;\n"
                            + "                color.a *= mix(0.3, 0.92, smoothstep(0.05, 0.4, GetLuminance(color.rgb)));\n"
                            + "                color.a *= clamp(glColor.a, 0.0, 1.0) * GetHorizonFactor(VdotU) * (1.0 - rainFactor);\n"
                            + "                gl_FragData[0] = vec4(color.rgb * 1.15, color.a);\n"
                            + "                return;\n"
                            + "            } else if (tSize.y > 32.5) {\n"
                            + "                isMoon = isSun || isMoon;\n"
                            + "                isSun = false;\n"
                            + "                color.a *= clamp(glColor.a * 4.0, 0.0, 1.0);\n"
                            + "            }\n"
                            + "        #endif\n\n"
                            + "        if (isSun || isMoon) {\n"},
            // plain shapes in the sky: the black dome gets the pack's stars in place of the planet's white ones, coloured
            // shapes stay, see-through black ones (a planet's night side) stay black.
            // AsmodeusCore's haze (8 layers, alpha 0.09) is dark grey towards evening and dimmed the planet, so its
            // brightness is moved into alpha: a weak haze is thin, not dark, and what there is of it glows.
            {"program/gbuffers_skybasic.glsl",
                    "        if (vanillaStars > 0.5) {\n",
                    "        #ifdef P2R_AIRLESS\n"
                            + "            float p2rMax = max(glColor.r, max(glColor.g, glColor.b));\n"
                            + "            float p2rMin = min(glColor.r, min(glColor.g, glColor.b));\n"
                            // the white glow and rays around the small Sun of Triton, Pluto, Haumea and the Kuiper belt: white
                            // like the stars, but fading outwards
                            + "            if (fwidth(glColor.a) > 0.00005 && p2rMin > 0.9 * p2rMax) {\n"
                            + "                gl_FragData[0] = vec4(glColor.rgb * 1.2, glColor.a * 0.8);\n"
                            + "                return;\n"
                            + "            }\n"
                            + "            if (p2rMin > 0.9) discard;\n"
                            + "            if (p2rMax > 0.02 && abs(glColor.a - 0.09) < 0.004) {\n"
                            + "                gl_FragData[0] = vec4(glColor.rgb / p2rMax * 1.4, glColor.a * p2rMax);\n"
                            + "                return;\n"
                            + "            }\n"
                            + "            if (p2rMax > 0.15 && p2rMax - p2rMin > 0.004 || glColor.a < 0.99) {\n"
                            + "                gl_FragData[0] = clamp(glColor, 0.0, 1.0) * vec4(1.4, 1.4, 1.4, 1.0);\n"
                            + "                return;\n"
                            + "            }\n"
                            + "            const bool p2rKeep = true;\n"
                            + "        #elif defined P2R_OWN_SKY\n"
                            // see-through shapes are the glow of the mod's Sun, the sky has its own
                            + "            if (glColor.a < 0.99) discard;\n"
                            + "            const bool p2rKeep = false;\n"
                            + "        #elif defined P2R_OWN_BODIES\n"
                            // the same, but the haze around a moon (alpha 0.09) stays
                            + "            float p2rMax = max(glColor.r, max(glColor.g, glColor.b));\n"
                            + "            if (p2rMax > 0.02 && abs(glColor.a - 0.09) < 0.004) {\n"
                            + "                gl_FragData[0] = vec4(glColor.rgb / p2rMax * 1.4, glColor.a * p2rMax);\n"
                            + "                return;\n"
                            + "            }\n"
                            + "            if (glColor.a < 0.99) discard;\n"
                            + "            const bool p2rKeep = false;\n"
                            + "        #else\n"
                            + "            const bool p2rKeep = false;\n"
                            + "        #endif\n"
                            + "        if (vanillaStars > 0.5 && !p2rKeep) {\n"},
            // the colour of a sky shape may change across it (the rays of the far Sun)
            {"program/gbuffers_skybasic.glsl",
                    "flat in vec4 glColor;\n",
                    "#ifdef P2R_AIRLESS\n"
                            + "    in vec4 glColor;\n"
                            + "#else\n"
                            + "    flat in vec4 glColor;\n"
                            + "#endif\n"},
            {"program/gbuffers_skybasic.glsl",
                    "flat out vec4 glColor;\n",
                    "#ifdef P2R_AIRLESS\n"
                            + "    out vec4 glColor;\n"
                            + "#else\n"
                            + "    flat out vec4 glColor;\n"
                            + "#endif\n"},
            // Venus and Titan: the colours of the game's own sky and fog. p2rShow turns a colour of the screen into the pack's brightness,
            // it undoes the pack's tonemap (the Lottes curve with the pack's default settings); without it yellow comes out sandy.
            // The brightest channel stops at 0.9, or the whole sky would glow.
            {"lib/colors/skyColors.glsl",
                    "    #ifdef OVERWORLD\n",
                    "    #if defined P2R_OWN_SKY || defined P2R_STORM_FOG\n"
                            + "        vec3 p2rShow(vec3 c) {\n"
                            + "            c *= min(1.0, 0.9 / max(max(c.r, max(c.g, c.b)), 0.001));\n"
                            + "            vec3 lin = mix(pow((c + 0.055) / 1.055, vec3(2.4)), c / 12.92, vec3(lessThan(c, vec3(0.04045))));\n"
                            + "            vec3 g = pow(max(lin * 0.71866 / (1.0 - lin * 0.91904), vec3(0.0)), vec3(0.4329));\n"
                            + "            return mix(g, c, 0.75 * smoothstep(0.1, 0.0, GetLuminance(pow(c, vec3(2.2)))));\n"
                            + "        }\n"
                            + "\n"
                            + "        // how the game draws it: a flat ceiling 16 blocks above the eyes, lost in fog at the view distance\n"
                            + "        vec3 p2rSkyOnScreen(float VdotU) {\n"
                            + "            vec3 sky = skyColor;\n"
                            + "            #ifdef P2R_SKY_DARKER_UPWARDS\n"
                            + "                sky = max(sky - cameraPosition.y / 400.0, vec3(0.0));\n"
                            + "            #endif\n"
                            + "            #ifdef P2R_GAME_HAZE\n"
                            // 13.6 and not 16: the game measures fog straight ahead, which is shorter at the edges of the screen
                            + "                if (p2rFogDensity > 0.0005) return mix(fogColor, sky, exp(-p2rFogDensity * 13.6 / max(VdotU, 0.0001)));\n"
                            + "            #endif\n"
                            + "            return mix(sky, fogColor, clamp(16.0 / (max(VdotU, 0.0001) * far), 0.0, 1.0));\n"
                            + "        }\n"
                            + "\n"
                            + "        vec3 p2rSky(float VdotU) {\n"
                            + "            return p2rShow(p2rSkyOnScreen(VdotU));\n"
                            + "        }\n"
                            + "    #endif\n"
                            + "\n"
                            + "    #ifdef OVERWORLD\n"},
            {"lib/atmospherics/sky.glsl",
                    "        // Sky Ground\n"
                            + "        if (doGround)\n",
                    "        #ifdef P2R_OWN_SKY\n"
                            + "            finalSky = p2rSky(VdotU);\n"
                            + "        #endif\n"
                            + "\n"
                            + "        // Sky Ground\n"
                            + "        if (doGround)\n"},
            {"lib/atmospherics/sky.glsl",
                    "        // Sky Ground\n"
                            + "        finalSky *= pow2(pow2(1.0 + min(VdotU, 0.0)));\n",
                    "        #ifdef P2R_OWN_SKY\n"
                            + "            finalSky = p2rSky(VdotU);\n"
                            + "        #endif\n"
                            + "\n"
                            + "        // Sky Ground\n"
                            + "        finalSky *= pow2(pow2(1.0 + min(VdotU, 0.0)));\n"},
            {"lib/atmospherics/sky.glsl",
                    "        float VdotSM3 = pow2(pow2(max(-VdotS, 0.0)));\n",
                    "        #ifdef P2R_OWN_BODIES\n"
                            + "            float VdotSM3 = 0.0;\n"
                            + "        #else\n"
                            + "        float VdotSM3 = pow2(pow2(max(-VdotS, 0.0)));\n"
                            + "        #endif\n"},
            // a soft glow around the Sun in the colour of the sky; neither planet has a moon
            {"lib/atmospherics/sky.glsl",
                    "                finalSky += glareColor * glare * shadowTime;\n",
                    "                #ifdef P2R_OWN_SKY\n"
                            + "                    glareColor = mix(vec3(1.0), skyColor / max(GetLuminance(skyColor), 0.02), 0.5) * 0.7 * sunVisibility;\n"
                            + "                    #ifdef P2R_GLOW\n"
                            + "                        glareColor = P2R_GLOW * sunVisibility;\n"
                            + "                    #endif\n"
                            + "                #elif defined P2R_OWN_BODIES\n"
                            // no moon opposite the Sun, so no glow there
                            + "                    glareColor *= sunVisibility;\n"
                            + "                #endif\n"
                            + "                finalSky += glareColor * glare * shadowTime;\n"},
            {"lib/atmospherics/fog/mainFog.glsl",
                    "        vec3 GetAtmFogColor(float altitudeFactorRaw, float VdotS) {\n",
                    "        vec3 GetAtmFogColor(float altitudeFactorRaw, float VdotS) {\n"
                            + "            #ifdef P2R_OWN_SKY\n"
                            + "                return p2rShow(fogColor);\n"
                            + "            #endif\n"},
            // The pack's clouds on other planets, all four styles of drawing included (far, near, above and in reflections). On Venus
            // and Titan they get the colours of the planet, elsewhere the light of the planet's star.
            {"lib/atmospherics/clouds/mainClouds.glsl",
                    "#ifdef CLOUDS_REIMAGINED\n"
                            + "    #include \"/lib/atmospherics/clouds/reimaginedClouds.glsl\"\n",
                    "#ifdef P2R_OWN_SKY\n"
                            + "    vec3 p2rCloud(float light, float dist) {\n"
                            + "        vec3 color = mix(P2R_CLOUD_DARK, P2R_CLOUD_LIGHT, clamp(light, 0.0, 1.0));\n"
                            + "        return p2rShow(P2R_HAZE(color, dist));\n"
                            + "    }\n"
                            + "#endif\n\n"
                            + "#ifdef CLOUDS_REIMAGINED\n"
                            + "    #include \"/lib/atmospherics/clouds/reimaginedClouds.glsl\"\n"},
            {"lib/atmospherics/clouds/mainClouds.glsl",
                    "    float thresholdF = 4000.0;\n",
                    "    float thresholdF = 4000.0;\n"
                            + "    #ifdef P2R_CLOUD_REACH\n"
                            + "        thresholdF = min(thresholdF, far * P2R_CLOUD_REACH);\n"
                            + "    #endif\n"
                            + "    #ifdef P2R_TWO_LAYERS\n"
                            + "        cloudAlt2i = cloudAlt1i + P2R_TWO_LAYERS;\n"
                            + "    #endif\n"
                            + "    #ifdef P2R_CLOUD_TINT\n"
                            + "        cloudAmbientColor *= P2R_CLOUD_TINT;\n"
                            + "        cloudLightColor *= P2R_CLOUD_TINT;\n"
                            + "    #endif\n"},
            {"lib/atmospherics/clouds/mainClouds.glsl",
                    "    #if !defined DOUBLE_REIM_CLOUDS || defined CLOUDS_UNBOUND\n",
                    "    #if !defined DOUBLE_REIM_CLOUDS && !defined P2R_TWO_LAYERS || defined CLOUDS_UNBOUND\n"},
            {"lib/atmospherics/clouds/reimaginedClouds.glsl",
                    "            colorSample = mix(cloudSkyColor, colorSample, cloudFogFactor * 0.707);\n",
                    "            #ifdef P2R_OWN_SKY\n"
                            + "                colorSample = p2rCloud(cloudShading, lTracePos);\n"
                            + "            #else\n"
                            + "            colorSample = mix(cloudSkyColor, colorSample, cloudFogFactor * 0.707);\n"
                            + "            #endif\n"},
            {"lib/atmospherics/clouds/unboundClouds.glsl",
                    "            colorSample = mix(cloudSkyColor, colorSample, cloudFogFactor * 0.69);\n",
                    "            #ifdef P2R_OWN_SKY\n"
                            + "                colorSample = p2rCloud(cloudShading, lTracePos);\n"
                            + "            #else\n"
                            + "            colorSample = mix(cloudSkyColor, colorSample, cloudFogFactor * 0.69);\n"
                            + "            #endif\n"},
            {"lib/atmospherics/clouds/unboundClouds.glsl",
                    "    noise *= noiseMult * CLOUD_UNBOUND_AMOUNT;\n",
                    "    noise *= noiseMult * CLOUD_UNBOUND_AMOUNT;\n"
                            + "    #ifdef P2R_CLOUD_AMOUNT\n"
                            + "        noise *= P2R_CLOUD_AMOUNT;\n"
                            + "    #endif\n"},
            {"lib/atmospherics/clouds/unboundClouds.glsl",
                    "    #if CLOUD_UNBOUND_SIZE_MULT != 100\n"
                            + "        tracePosM *= CLOUD_UNBOUND_SIZE_MULT_M;\n",
                    "    #ifdef P2R_CLOUD_WIND\n"
                            + "        wind *= P2R_CLOUD_WIND;\n"
                            + "    #endif\n"
                            + "    #if CLOUD_UNBOUND_SIZE_MULT != 100\n"
                            + "        tracePosM *= CLOUD_UNBOUND_SIZE_MULT_M;\n"},
            {"lib/atmospherics/clouds/cloudCoord.glsl",
                    "        tracePos.z -= wind;\n",
                    "        #ifdef P2R_CLOUD_WIND\n"
                            + "            wind *= P2R_CLOUD_WIND;\n"
                            + "        #endif\n"
                            + "        tracePos.z -= wind;\n"},
            // With the pack's cloud style "vanilla": the layers of clouds the planet's mod draws. Their colour sits in
            // a texture that shaders do not see, so it is written down in PlanetSky together with their fog. The edge of the cloud
            // field fades out.
            // See-through clouds mix with the sky in the pack's brightness, which made them pale. So the mix is done here in the
            // colours of the screen, and the cloud gets the colour that gives the same result over the sky.
            {"program/gbuffers_clouds.glsl",
                    "#include \"/lib/common.glsl\"\n",
                    "#include \"/lib/common.glsl\"\n"
                            + "\n"
                            + "#ifdef P2R_OWN_SKY\n"
                            + "    #ifdef FRAGMENT_SHADER\n"
                            + "        in vec2 texCoord;\n"
                            + "        in vec3 p2rPos;\n"
                            + "        in vec4 glColor;\n"
                            + "        flat in vec3 upVec, sunVec;\n"
                            + "\n"
                            + "        float SdotU = dot(sunVec, upVec);\n"
                            + "        float sunFactor = SdotU < 0.0 ? clamp(SdotU + 0.375, 0.0, 0.75) * 1.33333 : clamp(SdotU + 0.03125, 0.0, 0.0625) * 16.0;\n"
                            + "        float sunVisibility = clamp(SdotU + 0.0625, 0.0, 0.125) * 8.0;\n"
                            + "        float sunVisibility2 = sunVisibility * sunVisibility;\n"
                            + "\n"
                            + "        #include \"/lib/colors/skyColors.glsl\"\n"
                            + "\n"
                            + "        void main() {\n"
                            + "            vec4 color = texture2D(tex, texCoord) * glColor;\n"
                            + "            if (color.a < 0.1 || isEyeInWater != 0) discard;\n"
                            + "            float dist = length(p2rPos);\n"
                            + "            color.rgb = P2R_CLOUD_FOG(color.rgb * P2R_CLOUD_COLOR, dist);\n"
                            + "            vec3 sky = p2rSkyOnScreen(dot(p2rPos / dist, upVec));\n"
                            + "            sky *= min(1.0, 0.9 / max(max(sky.r, max(sky.g, sky.b)), 0.001));\n"
                            + "            vec3 both = p2rShow(mix(sky, color.rgb, color.a));\n"
                            + "            color.a = 0.5 + 0.5 * color.a;\n"
                            + "            color.rgb = max((both - (1.0 - color.a) * p2rShow(sky)) / color.a, vec3(0.0));\n"
                            + "            color.a *= 1.0 - smoothstep(2.0, 2.8, dist / far);\n"
                            + "\n"
                            + "            /* DRAWBUFFERS:063 */\n"
                            + "            gl_FragData[0] = color;\n"
                            + "            gl_FragData[1] = vec4(0.0, 0.0, 0.0, 1.0);\n"
                            + "            gl_FragData[2] = vec4(0.0, 0.0, 0.0, 1.0);\n"
                            + "        }\n"
                            + "        #undef FRAGMENT_SHADER\n"
                            + "    #endif\n"
                            + "\n"
                            + "    #ifdef VERTEX_SHADER\n"
                            + "        out vec2 texCoord;\n"
                            + "        out vec3 p2rPos;\n"
                            + "        out vec4 glColor;\n"
                            + "        flat out vec3 upVec, sunVec;\n"
                            + "\n"
                            + "        #ifdef TAA\n"
                            + "            #include \"/lib/antialiasing/jitter.glsl\"\n"
                            + "        #endif\n"
                            + "\n"
                            + "        void main() {\n"
                            + "            texCoord = (gl_TextureMatrix[0] * gl_MultiTexCoord0).xy;\n"
                            + "            glColor = gl_Color;\n"
                            + "            upVec = normalize(gbufferModelView[1].xyz);\n"
                            + "            sunVec = GetSunVector();\n"
                            + "            p2rPos = (gl_ModelViewMatrix * gl_Vertex).xyz;\n"
                            + "            gl_Position = ftransform();\n"
                            + "            #ifdef TAA\n"
                            + "                gl_Position.xy = TAAJitter(gl_Position.xy, gl_Position.w);\n"
                            + "            #endif\n"
                            + "        }\n"
                            + "        #undef VERTEX_SHADER\n"
                            + "    #endif\n"
                            + "#endif\n"},
            // the rain keeps the colour of its picture, yellow acid and brown methane, and is as dense as in the game (the pack
            // leaves a quarter of it, and the methane could not be seen)
            {"program/gbuffers_weather.glsl",
                    "#include \"/lib/colors/lightAndAmbientColors.glsl\"\n",
                    "#include \"/lib/colors/lightAndAmbientColors.glsl\"\n"
                            + "#if defined P2R_OWN_SKY || defined P2R_STORM_FOG\n"
                            + "    #include \"/lib/colors/skyColors.glsl\"\n"
                            + "#endif\n"},
            {"program/gbuffers_weather.glsl",
                    "    if (color.r + color.g < 1.5) color.a *= rainTexOpacity;\n"
                            + "    else color.a *= snowTexOpacity;\n",
                    "    #if !defined P2R_OWN_SKY && !defined P2R_STORM_FOG\n"
                            + "    if (color.r + color.g < 1.5) color.a *= rainTexOpacity;\n"
                            + "    else color.a *= snowTexOpacity;\n"
                            + "    #endif\n"},
            {"program/gbuffers_weather.glsl",
                    "        color.rgb = sqrt3(color.rgb) * (blocklightCol * 2.0 * lmCoord.x + (ambientColor + 0.2 * lightColor) * lmCoord.y * (0.6 + 0.3 * sunFactor));\n",
                    "        #if defined P2R_OWN_SKY || defined P2R_STORM_FOG\n"
                            + "            color.rgb = p2rShow(color.rgb * max(lmCoord.x, lmCoord.y * mix(0.5, 0.75, sunVisibility2)));\n"
                            + "        #else\n"
                            + "        color.rgb = sqrt3(color.rgb) * (blocklightCol * 2.0 * lmCoord.x + (ambientColor + 0.2 * lightColor) * lmCoord.y * (0.6 + 0.3 * sunFactor));\n"
                            + "        #endif\n"},
    };
}
