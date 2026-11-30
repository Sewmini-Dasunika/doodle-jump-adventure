package com.adventureplatformer.engine;

import com.adventureplatformer.controller.InputState;
import com.adventureplatformer.model.GameConfig;
import com.adventureplatformer.model.GameModeState;
import com.adventureplatformer.model.SimulationState;
import com.adventureplatformer.view.GamePanel;
import java.awt.event.ActionEvent;
import java.util.Objects;
import javax.swing.Timer;

/**
 * Coordinates the EDT Swing {@link Timer} with {@link FixedStepLoop} and panel repaints.
 */
public final class SwingGameLoop {

    private static final double NANOS_PER_SECOND = 1_000_000_000.0;

    private final FixedStepLoop fixedStepLoop;
    private final SimulationState state;
    private final InputState inputState;
    private final GamePanel panel;
    private final ClassicGame game;
    private final Timer timer;
    private long lastNanos;
    private final com.adventureplatformer.audio.GameAudio audio = new com.adventureplatformer.audio.GameAudio();
    public com.adventureplatformer.audio.GameAudio audio(){return audio;}

    public SwingGameLoop(SimulationState state, InputState inputState, GamePanel panel, ClassicGame game) {
        this.state = Objects.requireNonNull(state, "state must not be null");
        this.inputState = Objects.requireNonNull(inputState, "inputState must not be null");
        this.panel = Objects.requireNonNull(panel, "panel must not be null");
        this.game = Objects.requireNonNull(game);
        this.fixedStepLoop = new FixedStepLoop(
                GameConfig.FIXED_DT_SECONDS,
                GameConfig.MAX_CATCHUP_UPDATES);
        this.timer = new Timer(GameConfig.TIMER_DELAY_MS, e -> { onTimerTick(e); audio.observe(game,state); });
        this.timer.setCoalesce(true);
    }

    /**
     * Transitions the simulation to RUNNING and starts the Swing timer.
     */
    public void start() {
        state.startRunning();
        fixedStepLoop.resetAccumulator();
        lastNanos = System.nanoTime();
        if (!timer.isRunning()) {
            timer.start();
        }
    }

    /**
     * Stops the Swing timer cleanly.
     */
    public void stop() {
        audio.suspend();
        if (timer.isRunning()) {
            timer.stop();
        }
    }

    public boolean isRunning() {
        return timer.isRunning();
    }

    private void onTimerTick(ActionEvent event) {
        long nowNanos = System.nanoTime();
        int selected=inputState.consumeWorldRequest();
        if(selected==5 || (game.menu() && selected>=0 && selected<5)){
            if(selected==5)game.openMenu();else {if(game.trySelectWorld(com.adventureplatformer.model.World.values()[selected]))state.restart();}
            // Keep the selection key held until its real release, suppressing repeat.
            inputState.clearHeldInputs();inputState.setWorldKey(selected,true);inputState.consumeWorldRequest();
            fixedStepLoop.resetAccumulator();lastNanos=nowNanos;panel.repaint();return;
        }
        if(game.menu() || game.completed()) {lastNanos=nowNanos;fixedStepLoop.resetAccumulator();return;}
        if(inputState.consumeRestartRequest() && game.gameOver()) {
            game.restart(); state.restart(); inputState.clearHeldInputs();
            fixedStepLoop.resetAccumulator(); lastNanos=nowNanos; panel.repaint(); return;
        }
        if (!inputState.isRewindHeld()) game.abilities().releaseRewind();
        // A held rewind can rescue the most recent falling state even after game over.
        if (game.gameOver() && inputState.isRewindHeld() && game.abilities().canRewind()) {
            game.step(0, GameConfig.FIXED_DT_SECONDS, false, true, false);
            if (!game.gameOver()) state.recoverFromGameOver();
            inputState.clearAbilityRequests(); inputState.consumePauseRequest();
            fixedStepLoop.resetAccumulator(); lastNanos = nowNanos; panel.repaint(); return;
        }
        boolean wasPaused = state.getMode() != GameModeState.RUNNING;

        if (inputState.consumePauseRequest()) {
            state.togglePause();
        }

        boolean isPaused = state.getMode() != GameModeState.RUNNING;
        if (isPaused || wasPaused) {
            // Do not advance during pause or carry paused wall-clock time across resume.
            inputState.clearAbilityRequests();
            fixedStepLoop.resetAccumulator();
            lastNanos = nowNanos;
        } else {
            double frameDeltaSeconds = (nowNanos - lastNanos) / NANOS_PER_SECOND;
            lastNanos = nowNanos;
            fixedStepLoop.stepFrame(frameDeltaSeconds, false, dt -> {
                if(state.getMode()!=GameModeState.RUNNING)return;
                int direction=(inputState.isRightHeld()?1:0)-(inputState.isLeftHeld()?1:0);
                game.step(direction, dt, inputState.consumeGravityRequest(),
                        inputState.isRewindHeld(), inputState.consumeCloneRequest());
                state.advanceTick(dt);
                if(game.gameOver())state.endGame();
            });
        }

        panel.repaint();
    }
}
