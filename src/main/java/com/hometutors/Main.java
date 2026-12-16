package com.hometutors;

import com.hometutors.ui.console.ConsoleApp;

/**
 * Composition root: builds the object graph (repositories, then services, then UI)
 * and starts the console application. No other class creates its own dependencies.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        new ConsoleApp(System.out).run();
    }
}
