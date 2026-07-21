private int chromaticShader;
private int uAberrationLoc;

public void initShader() {
    chromaticShader = ShaderLoader.loadShader("chromatic_effect.fsh");
    uAberrationLoc = GL20.glGetUniformLocation(chromaticShader, "u_aberration");
}

public void renderChromaticPass() {
    if (currentChromaticIntensity > 0.0001f) {
        GL20.glUseProgram(chromaticShader);
        GL20.glUniform1f(uAberrationLoc, currentChromaticIntensity);
        renderScreenQuad();
        GL20.glUseProgram(0);
    }
}