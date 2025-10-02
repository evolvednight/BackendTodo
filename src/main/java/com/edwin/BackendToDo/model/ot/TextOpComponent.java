package com.edwin.BackendToDo.model.ot;

public class TextOpComponent {
    public enum Type { RETAIN, INSERT, DELETE }

    private Type type;
    private int count; // for RETAIN and DELETE
    private String text; // for INSERT

    public TextOpComponent() {}

    public static TextOpComponent retain(int n) {
        TextOpComponent c = new TextOpComponent();
        c.type = Type.RETAIN;
        c.count = n;
        return c;
    }

    public static TextOpComponent insert(String t) {
        TextOpComponent c = new TextOpComponent();
        c.type = Type.INSERT;
        c.text = t;
        return c;
    }

    public static TextOpComponent delete(int n) {
        TextOpComponent c = new TextOpComponent();
        c.type = Type.DELETE;
        c.count = n;
        return c;
    }

    public Type getType() { return type; }
    public void setType(Type type) { this.type = type; }
    public int getCount() { return count; }
    public void setCount(int count) { this.count = count; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
}


