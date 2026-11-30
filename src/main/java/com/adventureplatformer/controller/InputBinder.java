package com.adventureplatformer.controller;

import java.awt.event.ActionEvent;
import java.util.Objects;
import java.util.function.Consumer;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.KeyStroke;

/**
 * Registers Swing Key Bindings for movement and pause controls on a Swing component.
 */
public final class InputBinder {

    private InputBinder() {
    }

    /**
     * Binds A/Left, D/Right, and Escape press/release events to {@code inputState}.
     */
    public static void bind(JComponent target, InputState inputState) {
        Objects.requireNonNull(target, "target must not be null");
        Objects.requireNonNull(inputState, "inputState must not be null");

        InputMap inputMap = target.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = target.getActionMap();

        bindKey(inputMap, actionMap, "move.a.pressed", "pressed A", true, inputState::setAPressed);
        bindKey(inputMap, actionMap, "move.a.released", "released A", false, inputState::setAPressed);
        bindKey(inputMap, actionMap, "move.left.pressed", "pressed LEFT", true, inputState::setLeftArrowPressed);
        bindKey(inputMap, actionMap, "move.left.released", "released LEFT", false, inputState::setLeftArrowPressed);

        bindKey(inputMap, actionMap, "move.d.pressed", "pressed D", true, inputState::setDPressed);
        bindKey(inputMap, actionMap, "move.d.released", "released D", false, inputState::setDPressed);
        bindKey(inputMap, actionMap, "move.right.pressed", "pressed RIGHT", true, inputState::setRightArrowPressed);
        bindKey(inputMap, actionMap, "move.right.released", "released RIGHT", false, inputState::setRightArrowPressed);

        bindKey(inputMap, actionMap, "game.pause.pressed", "pressed ESCAPE", true, inputState::setPauseKeyDown);
        bindKey(inputMap, actionMap, "game.pause.released", "released ESCAPE", false, inputState::setPauseKeyDown);
    }

    private static void bindKey(
            InputMap inputMap,
            ActionMap actionMap,
            String actionKey,
            String keyStroke,
            boolean pressed,
            Consumer<Boolean> handler) {
        inputMap.put(KeyStroke.getKeyStroke(keyStroke), actionKey);
        actionMap.put(actionKey, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handler.accept(pressed);
            }
        });
    }
}
