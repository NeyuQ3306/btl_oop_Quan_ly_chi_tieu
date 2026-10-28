/** Keeps an uncertain save retry on exactly the same immutable snapshot/id. */
public final class ReceiptSaveAttempt {
    private ReceiptEditorState snapshot;
    private boolean running;
    private boolean saved;

    public ReceiptEditorState begin(ReceiptEditorState candidate) {
        if (running || saved) throw new IllegalStateException("Yêu cầu đang lưu hoặc đã lưu.");
        if (snapshot == null) {
            candidate.validate();
            snapshot = candidate;
        }
        running = true;
        return snapshot;
    }

    public void fail() { running = false; }
    public void succeed() { running = false; saved = true; }
    public boolean hasAttempt() { return snapshot != null; }
    public boolean isSaved() { return saved; }
    public ReceiptEditorState snapshot() { return snapshot; }
}

