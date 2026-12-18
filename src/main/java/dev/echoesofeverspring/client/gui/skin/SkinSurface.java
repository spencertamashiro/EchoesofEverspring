package dev.echoesofeverspring.client.gui.skin;

/**
 * Every vanilla GUI/HUD surface that the theme may re-skin. A surface is a path prefix inside the
 * {@code minecraft} namespace plus the context in which the swap is allowed.
 *
 * <p>To theme a new kind of vanilla art later (e.g. {@code "boss_bar/"} or {@code "toast/"}), add one
 * constant here and drop matching PNGs into each theme folder; see docs/ARCHITECTURE.md.
 */
public enum SkinSurface {
    /** Full panel textures blitted from {@code textures/gui/container/...png}. */
    CONTAINER_PANELS(Kind.TEXTURE, "textures/gui/container/", Scope.CONTAINER_SCREEN),
    /** GUI-atlas sprites such as {@code container/slot}, furnace flames, villager arrows. */
    CONTAINER_SPRITES(Kind.SPRITE, "container/", Scope.CONTAINER_SCREEN),
    RECIPE_BOOK_SPRITES(Kind.SPRITE, "recipe_book/", Scope.CONTAINER_SCREEN),
    /** In-game HUD sprites: hotbar, selection, offhand, experience bar, hearts, food... */
    HUD_SPRITES(Kind.SPRITE, "hud/", Scope.IN_WORLD);

    public enum Kind { TEXTURE, SPRITE }

    public enum Scope {
        /** Only while an {@code AbstractContainerScreen} is open, so menus elsewhere are untouched. */
        CONTAINER_SCREEN,
        /** Whenever a level is loaded, with or without a screen on top. */
        IN_WORLD
    }

    public static final String NAMESPACE = "minecraft";

    private final Kind kind;
    private final String prefix;
    private final Scope scope;

    SkinSurface(Kind kind, String prefix, Scope scope) {
        this.kind = kind;
        this.prefix = prefix;
        this.scope = scope;
    }

    public Kind kind() {
        return kind;
    }

    public String prefix() {
        return prefix;
    }

    public Scope scope() {
        return scope;
    }

    /** The surface owning a vanilla path, or {@code null} if that path is never themed. */
    public static SkinSurface match(Kind kind, String namespace, String path) {
        if (!NAMESPACE.equals(namespace)) return null;
        for (SkinSurface surface : values()) {
            if (surface.kind == kind && path.startsWith(surface.prefix)) return surface;
        }
        return null;
    }
}
