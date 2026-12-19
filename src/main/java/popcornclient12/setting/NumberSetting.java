package popcornclient12.setting;

public final class NumberSetting extends Setting<Double> {
    private final double min;
    private final double max;
    private final double step;

    public NumberSetting(String name, double value, double min, double max, double step) {
        super(name, value);
        this.min = min;
        this.max = max;
        this.step = step;
    }

    @Override protected Double normalize(Double value) {
        if (value == null || !Double.isFinite(value)) return defaultValue();
        double clamped = Math.max(min, Math.min(max, value));
        if (step <= 0.0 || !Double.isFinite(step)) return clamped;
        double snapped = min + Math.round((clamped - min) / step) * step;
        return Math.max(min, Math.min(max, snapped));
    }

    @Override public String type() { return "number"; }
    public double min() { return min; }
    public double max() { return max; }
    public double step() { return step; }
    public void increase() { set(get() + step); }
    public void decrease() { set(get() - step); }
}
