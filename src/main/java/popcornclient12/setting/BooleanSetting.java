package popcornclient12.setting;

public final class BooleanSetting extends Setting<Boolean> {
    public BooleanSetting(String name, boolean value) { super(name, value); }
    @Override protected Boolean normalize(Boolean value) { return value == null ? defaultValue() : value; }
    @Override public String type() { return "boolean"; }
    public void toggle() { set(!get()); }
}
