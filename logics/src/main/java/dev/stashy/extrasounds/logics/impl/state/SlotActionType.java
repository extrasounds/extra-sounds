package dev.stashy.extrasounds.logics.impl.state;

public enum SlotActionType {
    /**
     * Default: {@code Q} key
     */
    THROW,
    /**
     * Default: {@code F} key
     */
    SWAP,
    PICKUP,
    /**
     * {@code Shift} + Mouse button (both Left and Right)
     */
    QUICK_MOVE,
    /**
     * Double click
     */
    PICKUP_ALL,
    /**
     * Middle click
     */
    CLONE,
    /**
     * Dragging
     */
    QUICK_CRAFT
}
