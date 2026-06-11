package io.github.crruley.signal.core;

import static java.lang.Thread.*;

public abstract class Event {

    private final Thread thread;

    private boolean handled;

    protected Event() {
        thread = currentThread();
    }

    public final Thread getThread() {
        return thread;
    }

    public final boolean isHandled() {
        return handled;
    }

    public final void setHandled() {
        this.handled = true;
    }

    @Override
    public final String toString() {
        return "Event " + getClass().getSimpleName() + " created on Thread " + thread.getName();
    }

}