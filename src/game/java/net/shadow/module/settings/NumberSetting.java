package net.shadow.module.settings;

public class NumberSetting extends Setting<Double> {
    private final double min, max, step;
    public NumberSetting(String name, String description, double defaultValue, double min, double max, double step) {
        super(name, description, defaultValue);
        this.min = min; this.max = max; this.step = step;
    }
    public NumberSetting(String name, double defaultValue, double min, double max, double step) {
        this(name, "", defaultValue, min, max, step);
    }
    public double getMin() { return min; }
    public double getMax() { return max; }
    public double getStep() { return step; }
    public int getInt() { return getValue().intValue(); }
    public float getFloat() { return getValue().floatValue(); }
    @Override public void setValue(Double value) {
        if (value == null) return;
        double v = Math.max(min, Math.min(max, value));
        if (step > 0) v = Math.round(v / step) * step;
        super.setValue(v);
    }
    @Override public String serialize() { return Double.toString(getValue()); }
    @Override public void deserialize(String raw) {
        try { setValue(Double.parseDouble(raw)); } catch (NumberFormatException ignored) {}
    }
}
