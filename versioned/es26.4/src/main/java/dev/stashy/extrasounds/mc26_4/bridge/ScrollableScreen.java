package dev.stashy.extrasounds.mc26_4.bridge;

import dev.stashy.extrasounds.logics.impl.ScreenScrollHandler;

public interface ScrollableScreen {
    default void extrasounds$onScroll(ScreenScrollHandler handler, int amount) {
    }
}
