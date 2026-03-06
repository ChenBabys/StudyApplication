// Updated applyImmediate function to support both MOVE and COPY modes

fun applyImmediate(mode: SelectionMode) {
    if (mode == SelectionMode.COPY) {
        // Restore original pixels
        restoreOriginalPixels();
        // Apply selected pixels
        applySelectedPixels();
    } else if (mode == SelectionMode.MOVE) {
        // Apply selected pixels without restoring
        applySelectedPixels();
    }
}

// Updated startSelection and startDrag functions to save originalPixels only for MOVE mode

fun startSelection() {
    if (currentMode == SelectionMode.MOVE) {
        saveOriginalPixels();
    }
}

fun startDrag() {
    if (currentMode == SelectionMode.MOVE) {
        saveOriginalPixels();
    }
}

// Updated ActionListener interface
interface ActionListener {
    // Removed separate copy/paste callbacks
    fun onAction(action: Action);
}