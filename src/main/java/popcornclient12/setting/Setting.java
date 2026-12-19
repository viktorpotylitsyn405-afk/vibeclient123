package popcornclient12.setting;

public abstract class Setting<T> {
    private final String name;
    private final T defaultValue;
    private T value;

    protected Setting(String name, T defaultValue) {
        this.name = name;
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }

    public String name() { return name; }
    public T get() { return value; }
    public T defaultValue() { return defaultValue; }
    public void set(T value) { this.value = normalize(value); }
    protected abstract T normalize(T value);
    public abstract String type();
}
