package com.hotel.gui.util;

import javafx.scene.SnapshotParameters;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;

/**
 * Provides the graphical branding assets for AUREL.
 */
public final class BrandAssets {

    public static final String APPLICATION_NAME = "AUREL";

    public static final String APPLICATION_TITLE =
            "AUREL — Hotel Management System";

    public static final String VERSION = "1.0";

    /**
     * Prevents utility class instantiation.
     */
    private BrandAssets() {
    }

    /**
     * Creates a scalable AUREL brand logo.
     *
     * @param size the requested logo size
     * @return the graphical logo
     */
    public static StackPane createLogo(double size) {

        Rectangle background = new Rectangle(64, 64);

        background.setArcWidth(16);
        background.setArcHeight(16);

        background.setFill(
                Color.web("#14253B"));

        SVGPath symbol = new SVGPath();

        symbol.setContent(
                "M 12 50 L 32 10 L 52 50 "
                        + "M 21 34 L 43 34 "
                        + "M 26 50 L 38 50");

        symbol.setFill(Color.TRANSPARENT);

        symbol.setStroke(
                Color.web("#D8B77A"));

        symbol.setStrokeWidth(4);

        symbol.setStrokeLineCap(
                javafx.scene.shape.StrokeLineCap.ROUND);

        symbol.setStrokeLineJoin(
                javafx.scene.shape.StrokeLineJoin.ROUND);

        StackPane artwork =
                new StackPane(background, symbol);

        artwork.setMinSize(64, 64);
        artwork.setPrefSize(64, 64);
        artwork.setMaxSize(64, 64);

        double scale = size / 64.0;

        artwork.setScaleX(scale);
        artwork.setScaleY(scale);

        StackPane logo = new StackPane(artwork);

        logo.setMinSize(size, size);
        logo.setPrefSize(size, size);
        logo.setMaxSize(size, size);

        logo.setAccessibleText("AUREL logo");

        return logo;
    }

    /**
     * Generates an application window icon.
     *
     * @param size the requested icon size
     * @return the rendered icon image
     */
    public static Image createWindowIcon(int size) {

        StackPane logo = createLogo(64);

        logo.resize(64, 64);

        logo.applyCss();
        logo.layout();

        SnapshotParameters parameters =
                new SnapshotParameters();

        parameters.setFill(Color.TRANSPARENT);

        parameters.setTransform(
                javafx.scene.transform.Transform.scale(
                        size / 64.0,
                        size / 64.0));

        return logo.snapshot(parameters, null);
    }
}