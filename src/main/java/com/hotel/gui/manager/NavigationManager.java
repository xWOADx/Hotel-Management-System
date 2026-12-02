package com.hotel.gui.manager;

import com.hotel.gui.Page;

import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Manages navigation between application pages.
 */
public final class NavigationManager {

    private final StackPane contentArea;

    private final AnimationManager animationManager;

    private final Map<Page, Supplier<Node>> pageFactories =
            new EnumMap<>(Page.class);

    private final Map<Page, Node> pageCache =
            new EnumMap<>(Page.class);

    private final ReadOnlyObjectWrapper<Page> currentPage =
            new ReadOnlyObjectWrapper<>();

    /**
     * Constructs the navigation manager.
     *
     * @param contentArea the page content container
     * @param animationManager the animation manager
     */
    public NavigationManager(
            StackPane contentArea,
            AnimationManager animationManager) {

        this.contentArea = contentArea;
        this.animationManager = animationManager;
    }

    /**
     * Registers a factory for an application page.
     *
     * @param page the application page
     * @param factory the page creation factory
     */
    public void register(
            Page page, Supplier<Node> factory) {

        pageFactories.put(
                Objects.requireNonNull(page),
                Objects.requireNonNull(factory));

        pageCache.remove(page);
    }

    /**
     * Navigates to the requested page.
     *
     * @param page the destination page
     */
    public void navigate(Page page) {

        Supplier<Node> factory = pageFactories.get(page);

        if (factory == null) {

            throw new IllegalArgumentException(
                    "Unregistered page: " + page);
        }

        Node content = pageCache.computeIfAbsent(
                page, key -> factory.get());

        if (getCurrentPage() == page
                && contentArea.getChildren().contains(content)) {

            return;
        }

        contentArea.getChildren().forEach(
                animationManager::stop);

        contentArea.getChildren().setAll(content);

        currentPage.set(page);

        animationManager.pageEnter(content);
    }

    /**
     * Returns the currently displayed page.
     *
     * @return the current page
     */
    public Page getCurrentPage() {

        return currentPage.get();
    }

    /**
     * Returns the observable current page property.
     *
     * @return the read-only page property
     */
    public ReadOnlyObjectProperty<Page> currentPageProperty() {

        return currentPage.getReadOnlyProperty();
    }

    /**
     * Recreates the currently displayed page.
     */
    public void reloadCurrentPage() {

        Page page = getCurrentPage();

        if (page != null) {

            pageCache.remove(page);

            navigate(page);
        }
    }
}