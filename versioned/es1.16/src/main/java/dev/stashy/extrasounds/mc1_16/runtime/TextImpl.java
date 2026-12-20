package dev.stashy.extrasounds.mc1_16.runtime;

import dev.stashy.extrasounds.logics.runtime.VersionedText;
import net.minecraft.client.gui.screen.ScreenTexts;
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
        return Text.method_30163("");
    }

    @Override
    public Text getDoneText() {
        return ScreenTexts.DONE;
    }

    @Override
    public Text getCancelText() {
        return ScreenTexts.CANCEL;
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
