package com.hometutors.ui.console;

/**
 * Signals that console input has ended (e.g. Ctrl+Z / Ctrl+D or the end of a
 * piped script), so the application should shut down cleanly.
 */
final class InputClosedException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    InputClosedException() {
        super("Console input has ended");
    }
}
