import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/** Actual subprocess lifecycle on Windows/Linux; no model or OCR accuracy claim. */
public final class LocalReceiptOcrLifecycleTest {
    private static int checks;
    private static void check(boolean ok, String label) {
        if (!ok) throw new AssertionError(label);
        checks++;
    }
    private static List<String> command(String mode, Path ready) {
        String exe=System.getProperty("os.name").toLowerCase().contains("win") ? "java.exe" : "java";
        return List.of(Path.of(System.getProperty("java.home"),"bin",exe).toString(), "-cp",
                System.getProperty("java.class.path"), LocalReceiptOcrLifecycleTest.class.getName(), mode, ready.toString());
    }
    public static void main(String[] args) throws Exception {
        if (args.length>0) {
            Files.writeString(Path.of(args[1]),Long.toString(ProcessHandle.current().pid()));
            switch(args[0]) {
                case "sleep" -> Thread.sleep(30000);
                case "overflow" -> System.out.write(new byte[3*1024*1024]);
                case "bad-protocol" -> System.out.print("not an OCR response");
                case "model-missing" -> { System.err.println("model unavailable"); System.exit(2); }
                default -> throw new IllegalArgumentException();
            }
            return;
        }
        var primary=LocalReceiptOcrTest.draft("Trà sen",18000,List.of("keep original warning"));
        Path dir=Files.createTempDirectory("ocr-lifecycle-");
        try {
            for (String mode:List.of("sleep","overflow","bad-protocol","model-missing")) {
                Path ready=dir.resolve(mode);
                var result=LocalReceiptOcr.run(primary,command(mode,ready),mode.equals("sleep")?1500:10000);
                check(result.getReceiptId().equals(primary.getReceiptId()) && result.getItems().equals(primary.getItems())
                        && result.getTotalVnd().equals(primary.getTotalVnd()),mode+" preserves draft identity and values");
                check(result.getWarnings().size()>primary.getWarnings().size(),mode+" adds warning");
                if(mode.equals("sleep")) check(result.getWarnings().stream().anyMatch(w->w.contains("quá thời gian")),"timeout classified");
                if(Files.exists(ready)) {
                    long pid=Long.parseLong(Files.readString(ready));
                    long end=System.nanoTime()+3_000_000_000L;
                    while(ProcessHandle.of(pid).map(ProcessHandle::isAlive).orElse(false) && System.nanoTime()<end) Thread.sleep(20);
                    check(ProcessHandle.of(pid).map(p->!p.isAlive()).orElse(true),mode+" process terminated");
                } else throw new AssertionError(mode+" child never started");
            }
            Path ready=dir.resolve("cancel");
            AtomicBoolean interrupted=new AtomicBoolean();
            Thread worker=new Thread(()->{
                try { LocalReceiptOcr.run(primary,command("sleep",ready),30000); }
                catch(InterruptedException expected) { interrupted.set(true); }
            });
            worker.start();
            long end=System.nanoTime()+10_000_000_000L;
            while(!Files.exists(ready) && System.nanoTime()<end) Thread.sleep(20);
            worker.interrupt(); worker.join(3000);
            check(!worker.isAlive() && interrupted.get(),"cancel propagates interrupt promptly");
            check(Files.exists(ready),"cancel tested after subprocess started");
            long pid=Long.parseLong(Files.readString(ready));
            end=System.nanoTime()+3_000_000_000L;
            while(ProcessHandle.of(pid).map(ProcessHandle::isAlive).orElse(false) && System.nanoTime()<end) Thread.sleep(20);
            check(ProcessHandle.of(pid).map(p->!p.isAlive()).orElse(true),"cancel kills subprocess");
        } finally {
            try(var paths=Files.list(dir)) { for(Path p:paths.toList()) Files.deleteIfExists(p); }
            Files.deleteIfExists(dir);
        }
        System.out.println("PASS: "+checks+" real subprocess lifecycle checks (not photo accuracy)");
    }
}
