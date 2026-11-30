
package com.adventureplatformer.controller;

import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.util.Objects;
import java.util.function.Consumer;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.KeyStroke;

/**
 * Registers Swing Key Bindings for movement and pause controls
 * on a Swing component.
 */
public final class InputBinder {

    private InputBinder() {
    }

    /**
     * Binds A/Left, D/Right, and Escape press/release events
     * to the input state.
     */
    public static void bind(JComponent target, InputState inputState) {
        Objects.requireNonNull(target, "target must not be null");
        Objects.requireNonNull(inputState, "inputState must not be null");

        InputMap inputMap =
                target.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);

        ActionMap actionMap = target.getActionMap();

        bindKey(inputMap, actionMap,
                "move.a.pressed", "pressed A",
                true, inputState::setAPressed);

        bindKey(inputMap, actionMap,
                "move.a.released", "released A",
                false, inputState::setAPressed);

        bindKey(inputMap, actionMap,
                "move.left.pressed", "pressed LEFT",
                true, inputState::setLeftArrowPressed);

        bindKey(inputMap, actionMap,
                "move.left.released", "released LEFT",
                false, inputState::setLeftArrowPressed);

        bindKey(inputMap, actionMap,
                "move.d.pressed", "pressed D",
                true, inputState::setDPressed);

        bindKey(inputMap, actionMap,
                "move.d.released", "released D",
                false, inputState::setDPressed);

        bindKey(inputMap, actionMap,
                "move.right.pressed", "pressed RIGHT",
                true, inputState::setRightArrowPressed);

        bindKey(inputMap, actionMap,
                "move.right.released", "released RIGHT",
                false, inputState::setRightArrowPressed);

        bindKey(inputMap, actionMap,
                "game.pause.pressed", "pressed ESCAPE",
                true, inputState::setPauseKeyDown);

        bindKey(inputMap, actionMap,
                "game.pause.released", "released ESCAPE",
                false, inputState::setPauseKeyDown);
        bindKey(inputMap, actionMap, "game.restart.pressed", "pressed ENTER", true, inputState::setRestartKeyDown);
        bindKey(inputMap, actionMap, "game.restart.released", "released ENTER", false, inputState::setRestartKeyDown);
        bindKey(inputMap, actionMap, "ability.gravity.pressed", "pressed G", true, inputState::setGravityKeyDown);
        bindKey(inputMap, actionMap, "ability.gravity.released", "released G", false, inputState::setGravityKeyDown);
        bindKey(inputMap, actionMap, "ability.rewind.pressed", "pressed R", true, inputState::setRewindHeld);
        bindKey(inputMap, actionMap, "ability.rewind.released", "released R", false, inputState::setRewindHeld);
        bindKey(inputMap, actionMap, "ability.clone.pressed", "pressed C", true, inputState::setCloneKeyDown);
        bindKey(inputMap, actionMap, "ability.clone.released", "released C", false, inputState::setCloneKeyDown);
        for(int i=0;i<6;i++){
            final int index=i;
            String key=i==5?"M":Integer.toString(i);
            bindKey(inputMap,actionMap,"world."+key+".pressed","pressed "+key,true,down->inputState.setWorldKey(index,down));
            bindKey(inputMap,actionMap,"world."+key+".released","released "+key,false,down->inputState.setWorldKey(index,down));
        }
    }

    private static void bindKey(
            InputMap inputMap,
            ActionMap actionMap,
            String actionKey,
            String keyStroke,
            boolean pressed,
            Consumer<Boolean> handler) {

        KeyStroke stroke = KeyStroke.getKeyStroke(keyStroke);

        inputMap.put(stroke, actionKey);

        // Register modifier-sensitive release events.
        if (!pressed) {

            int[] modifiers = {
                InputEvent.SHIFT_DOWN_MASK,
                InputEvent.CTRL_DOWN_MASK,
                InputEvent.ALT_DOWN_MASK,
                InputEvent.META_DOWN_MASK,
                InputEvent.ALT_GRAPH_DOWN_MASK
            };

            for (int combination = 1;
                    combination < (1 << modifiers.length);
                    combination++) {

                int mask = 0;

                for (int i = 0; i < modifiers.length; i++) {

                    if ((combination & (1 << i)) != 0) {
                        mask |= modifiers[i];
                    }
                }

                inputMap.put(
                        KeyStroke.getKeyStroke(
                                stroke.getKeyCode(),
                                mask,
                                true),
                        actionKey);
            }
        }

        actionMap.put(actionKey, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handler.accept(pressed);
            }
        });
    }
}
