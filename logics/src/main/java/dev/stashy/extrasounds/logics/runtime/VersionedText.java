package dev.stashy.extrasounds.logics.runtime;

import dev.stashy.extrasounds.logics.ExtraSounds;
import me.lonefelidae16.groominglib.api.McVersionInterchange;
import net.minecraft.text.Text;

import java.lang.reflect.Constructor;
import java.util.Objects;

public abstract class VersionedText {
    public static final VersionedText INSTANCE;

    private static final Constructor<VersionedText> CTOR_WITH_TEXT;

    static {
        VersionedText instance = null;
        Constructor<VersionedText> ctorText = null;
        try {
            Class<VersionedText> clazz = McVersionInterchange.getCompatibleClass(ExtraSounds.BASE_PACKAGE, "runtime.TextImpl");
            Constructor<VersionedText> constructor = clazz.getConstructor();
            ctorText = clazz.getConstructor(Text.class);
            instance = constructor.newInstance();
        } catch (Exception ex) {
            ExtraSounds.LOGGER.error("Cannot instantiate 'TextImpl'", ex);
        }
        INSTANCE = Objects.requireNonNull(instance);
        CTOR_WITH_TEXT = Objects.requireNonNull(ctorText);
    }

    public static VersionedText newInstance(Text copyFrom) {
        VersionedText instance = null;
        try {
            instance = CTOR_WITH_TEXT.newInstance(copyFrom);
        } catch (Exception ex) {
            ExtraSounds.LOGGER.error("Cannot instantiate 'TextImpl'", ex);
        }
        return Objects.requireNonNull(instance);
    }

    public abstract Text empty();

    public abstract Text getDoneText();

    public abstract Text getCancelText();

    public abstract Text translatable(String key, Object... args);

    public abstract String asString();
}
