package popcornclient12.module;

public enum Category {
    COMBAT("Combat"),
    MOVEMENT("Movement"),
    PLAYER("Player"),
    RENDER("Render"),
    WORLD("World"),
    MISC("Misc"),
    CLIENT("Client"),
    RAGECHEAT("RageCheat"),
    UI_UTILS("UI-Utils");

    private final String title;
    Category(String title) { this.title = title; }
    public String title() { return title; }
}
