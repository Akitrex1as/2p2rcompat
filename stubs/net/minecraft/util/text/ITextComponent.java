package net.minecraft.util.text;

public interface ITextComponent extends java.lang.Iterable<net.minecraft.util.text.ITextComponent> {
    default java.lang.String getUnformattedText() { return null; }
}
