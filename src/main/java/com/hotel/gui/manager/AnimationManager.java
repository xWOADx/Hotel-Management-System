package com.hotel.gui.manager;

import com.hotel.gui.state.SettingsState;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.control.ButtonBase;
import javafx.util.Duration;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Manages application animations and visual transitions.
 */
public final class AnimationManager {

    private final SettingsState settingsState;

    private final Map<Node, Animation> activeAnimations =
            new WeakHashMap<>();

    /**
     * Constructs the animation manager.
     *
     * @param settingsState the application settings state
     */
    public AnimationManager(SettingsState settingsState) {

        this.settingsState = settingsState;
    }

    /**
     * Returns whether animations are enabled.
     *
     * @return true if animations are enabled
     */
    public boolean isEnabled() {

        return settingsState.getSettings().animationsEnabled();
    }

    /**
     * Animates a node when entering a page.
     *
     * @param node the entering node
     */
    public void pageEnter(Node node) {

        stop(node);

        if (!isEnabled()) {
            return;
        }

        FadeTransition fade =
                new FadeTransition(Duration.millis(240), node);

        fade.setFromValue(0);
        fade.setToValue(1);

        TranslateTransition slide =
                new TranslateTransition(Duration.millis(260), node);

        slide.setFromY(12);
        slide.setToY(0);
        slide.setInterpolator(Interpolator.EASE_OUT);

        play(node, new ParallelTransition(fade, slide));
    }

    /**
     * Fades a node into view.
     *
     * @param node the target node
     */
    public void fadeIn(Node node) {

        stop(node);

        if (!isEnabled()) {
            return;
        }

        FadeTransition transition =
                new FadeTransition(Duration.millis(200), node);

        transition.setFromValue(0);
        transition.setToValue(1);

        play(node, transition);
    }

    /**
     * Fades a node out of view.
     *
     * @param node the target node
     * @param onFinished the completion action
     */
    public void fadeOut(Node node, Runnable onFinished) {

        stop(node);

        if (!isEnabled()) {

            node.setOpacity(0);
            onFinished.run();
            return;
        }

        FadeTransition transition =
                new FadeTransition(Duration.millis(180), node);

        transition.setFromValue(1);
        transition.setToValue(0);

        play(node, transition, onFinished);
    }

    /**
     * Animates a dialog entering the interface.
     *
     * @param node the dialog content
     */
    public void dialogEnter(Node node) {

        stop(node);

        if (!isEnabled()) {
            return;
        }

        FadeTransition fade =
                new FadeTransition(Duration.millis(200), node);

        fade.setFromValue(0);
        fade.setToValue(1);

        ScaleTransition scale =
                new ScaleTransition(Duration.millis(220), node);

        scale.setFromX(0.95);
        scale.setFromY(0.95);
        scale.setToX(1);
        scale.setToY(1);
        scale.setInterpolator(Interpolator.EASE_OUT);

        play(node, new ParallelTransition(fade, scale));
    }

    /**
     * Animates a notification entering the interface.
     *
     * @param node the notification node
     */
    public void notificationEnter(Node node) {

        stop(node);

        if (!isEnabled()) {
            return;
        }

        FadeTransition fade =
                new FadeTransition(Duration.millis(200), node);

        fade.setFromValue(0);
        fade.setToValue(1);

        TranslateTransition slide =
                new TranslateTransition(Duration.millis(250), node);

        slide.setFromX(30);
        slide.setToX(0);
        slide.setInterpolator(Interpolator.EASE_OUT);

        play(node, new ParallelTransition(fade, slide));
    }

    /**
     * Adds subtle press feedback to a button.
     *
     * @param button the target button
     */
    public void installButtonFeedback(ButtonBase button) {

        button.pressedProperty().addListener(
                (observable, oldValue, pressed) -> {

                    if (!isEnabled()) {

                        stop(button);
                        return;
                    }

                    scaleTo(button, pressed ? 0.97 : 1.0);
                });
    }

    /**
     * Animates a node to the specified scale.
     *
     * @param node the target node
     * @param value the target scale
     */
    private void scaleTo(Node node, double value) {

        Animation previous = activeAnimations.remove(node);

        if (previous != null) {

            previous.stop();
        }

        ScaleTransition transition =
                new ScaleTransition(Duration.millis(100), node);

        transition.setToX(value);
        transition.setToY(value);
        transition.setInterpolator(Interpolator.EASE_OUT);

        play(node, transition);
    }

    /**
     * Stops active animations and restores the node.
     *
     * @param node the target node
     */
    public void stop(Node node) {

        Animation animation = activeAnimations.remove(node);

        if (animation != null) {

            animation.stop();
        }

        node.setOpacity(1);
        node.setTranslateX(0);
        node.setTranslateY(0);
        node.setScaleX(1);
        node.setScaleY(1);
    }

    /**
     * Plays an animation.
     *
     * @param node the target node
     * @param animation the animation
     */
    private void play(Node node, Animation animation) {

        play(node, animation, () -> {});
    }

    /**
     * Plays an animation with a completion action.
     *
     * @param node the target node
     * @param animation the animation
     * @param onFinished the completion action
     */
    private void play(
            Node node,
            Animation animation,
            Runnable onFinished) {

        activeAnimations.put(node, animation);

        animation.setOnFinished(event -> {

            activeAnimations.remove(node, animation);
            onFinished.run();
        });

        animation.play();
    }
}