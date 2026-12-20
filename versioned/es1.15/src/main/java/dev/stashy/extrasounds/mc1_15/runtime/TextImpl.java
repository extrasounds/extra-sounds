package dev.stashy.extrasounds.mc1_15.runtime;

import dev.stashy.extrasounds.logics.runtime.VersionedText;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public class TextImpl extends VersionedText {
    private final Text instance;

    public TextImpl() {
        this.instance = empty();
    }

    public TextImpl(Text copyFrom) {
        this.instance = copyFrom;
    }

    @Override
    public Text empty() {
        return new LiteralText("");
    }

    @Override
    public Text getDoneText() {
        return new TranslatableText("gui.done");
    }

    @Override
    public Text getCancelText() {
        return new TranslatableText("gui.cancel");
    }

    @Override
    public Text translatable(String key, Object... args) {
        return new TranslatableText(key, args);
    }

    @Override
    public String asString() {
        return this.instance.asString();
    }
}
