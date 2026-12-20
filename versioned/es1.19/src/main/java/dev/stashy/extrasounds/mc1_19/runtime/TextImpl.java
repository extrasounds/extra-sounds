package dev.stashy.extrasounds.mc1_19.runtime;

import dev.stashy.extrasounds.logics.runtime.VersionedText;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;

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
        return Text.empty();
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
        return Text.translatable(key, args);
    }

    @Override
    public String asString() {
        return this.instance.getString();
    }
}
