package net.coderbot.iris.gl.uniform;

public interface UniformHolder {

    UniformHolder uniform1f(UniformUpdateFrequency frequency, String name, FloatSupplier value);
}
