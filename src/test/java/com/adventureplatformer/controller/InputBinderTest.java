
package com.adventureplatformer.controller;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

import javax.swing.Action;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

class InputBinderTest {

    @Test
    void releasesMovementKeyWhileShiftIsHeld() throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            InputState input = new InputState();
            JPanel panel = new JPanel();

            InputBinder.bind(panel, input);

            trigger(panel, KeyEvent.VK_A, 0, false);
            assertTrue(input.isLeftHeld());

            trigger(panel, KeyEvent.VK_A,
                    InputEvent.SHIFT_DOWN_MASK, true);

            assertFalse(input.isLeftHeld());
        });
    }

    @Test
    void releasesMovementKeyWithMultipleModifiers() throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            InputState input = new InputState();
            JPanel panel = new JPanel();

            InputBinder.bind(panel, input);

            trigger(panel, KeyEvent.VK_D, 0, false);
            assertTrue(input.isRightHeld());

            int modifiers = InputEvent.CTRL_DOWN_MASK
                    | InputEvent.SHIFT_DOWN_MASK;

            trigger(panel, KeyEvent.VK_D, modifiers, true);

            assertFalse(input.isRightHeld());
        });
    }

    @Test
    void preservesOverlappingMovementKeys() throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            InputState input = new InputState();
            JPanel panel = new JPanel();

            InputBinder.bind(panel, input);

            trigger(panel, KeyEvent.VK_A, 0, false);
            trigger(panel, KeyEvent.VK_LEFT, 0, false);

            trigger(panel, KeyEvent.VK_A,
                    InputEvent.SHIFT_DOWN_MASK, true);

            assertTrue(input.isLeftHeld());
            assertFalse(input.isAPressed());
            assertTrue(input.isLeftArrowPressed());

            trigger(panel, KeyEvent.VK_LEFT,
                    InputEvent.SHIFT_DOWN_MASK, true);

            assertFalse(input.isLeftHeld());
        });
    }

    @Test
    void releasesEscapeWithModifierAndRearmsPause() throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            InputState input = new InputState();
            JPanel panel = new JPanel();

            InputBinder.bind(panel, input);

            trigger(panel, KeyEvent.VK_ESCAPE, 0, false);

            assertTrue(input.consumePauseRequest());

            trigger(panel, KeyEvent.VK_ESCAPE,
                    InputEvent.SHIFT_DOWN_MASK, true);

            assertFalse(input.isPauseKeyDown());

            trigger(panel, KeyEvent.VK_ESCAPE, 0, false);

            assertTrue(input.consumePauseRequest());
        });
    }

    @Test
    void supportsAllModifierCombinationsForControlKeyReleases()
            throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            InputState input = new InputState();
            JPanel panel = new JPanel();

            InputBinder.bind(panel, input);

            int[] keys = {
                KeyEvent.VK_A,
                KeyEvent.VK_LEFT,
                KeyEvent.VK_D,
                KeyEvent.VK_RIGHT,
                KeyEvent.VK_ESCAPE
            };

            int[] modifiers = {
                InputEvent.SHIFT_DOWN_MASK,
                InputEvent.CTRL_DOWN_MASK,
                InputEvent.ALT_DOWN_MASK,
                InputEvent.META_DOWN_MASK,
                InputEvent.ALT_GRAPH_DOWN_MASK
            };

            for (int key : keys) {
                for (int combination = 0;
                        combination < (1 << modifiers.length);
                        combination++) {

                    int mask = 0;

                    for (int i = 0; i < modifiers.length; i++) {
                        if ((combination & (1 << i)) != 0) {
                            mask |= modifiers[i];
                        }
                    }

                    trigger(panel, key, 0, false);

                    trigger(panel, key, mask, true);

                    assertFalse(input.isLeftHeld());
                    assertFalse(input.isRightHeld());
                    assertFalse(input.isPauseKeyDown());

                    input.consumePauseRequest();
                }
            }
        });
    }

    private void trigger(
            JPanel panel,
            int keyCode,
            int modifiers,
            boolean released) {

        KeyStroke stroke = KeyStroke.getKeyStroke(
                keyCode, modifiers, released);

        Object actionKey = panel
                .getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .get(stroke);

        assertNotNull(actionKey,
                "Missing binding for " + stroke);

        Action action = panel.getActionMap().get(actionKey);

        assertNotNull(action,
                "Missing action for " + stroke);

        action.actionPerformed(
                new ActionEvent(
                        panel,
                        ActionEvent.ACTION_PERFORMED,
                        "test"));
    }
}

