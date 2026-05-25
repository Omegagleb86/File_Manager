package com.filemanager.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class IconRule {

    private final StringProperty kind = new SimpleStringProperty();
    private final StringProperty pattern = new SimpleStringProperty();
    private final StringProperty icon = new SimpleStringProperty();
    private final StringProperty source = new SimpleStringProperty();

    public IconRule() {
    }

    public IconRule(String kind, String pattern, String icon, String source) {
        setKind(kind);
        setPattern(pattern);
        setIcon(icon);
        setSource(source);
    }

    public String getKind() {
        return kind.get();
    }

    public void setKind(String kind) {
        this.kind.set(kind);
    }

    public StringProperty kindProperty() {
        return kind;
    }

    public String getPattern() {
        return pattern.get();
    }

    public void setPattern(String pattern) {
        this.pattern.set(pattern);
    }

    public StringProperty patternProperty() {
        return pattern;
    }

    public String getIcon() {
        return icon.get();
    }

    public void setIcon(String icon) {
        this.icon.set(icon);
    }

    public StringProperty iconProperty() {
        return icon;
    }

    public String getSource() {
        return source.get();
    }

    public void setSource(String source) {
        this.source.set(source);
    }

    public StringProperty sourceProperty() {
        return source;
    }
}
