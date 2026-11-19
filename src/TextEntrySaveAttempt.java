/** Keep the exact snapshot for retry after an uncertain I/O result. */
public final class TextEntrySaveAttempt {
    private TextEntryDraft frozen;
    private boolean running, saved;
    public synchronized TextEntryDraft begin(TextEntryDraft draft) {
        if (running || saved) throw new IllegalStateException("Lần lưu đang chạy hoặc đã hoàn tất");
        if (frozen == null) {
            if (!draft.errors().isEmpty()) throw new IllegalArgumentException(String.join("; ", draft.errors()));
            frozen = draft;
        }
        running = true;
        return frozen;
    }
    public synchronized void success() { running = false; saved = true; }
    public synchronized void failure() { running = false; }
    public synchronized boolean locked() { return frozen != null; }
    public synchronized boolean saved() { return saved; }
}
