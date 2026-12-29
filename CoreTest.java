import java.nio.file.*;
import java.util.*;
import shuden.core.*;

public class CoreTest {
    static int checks;
    static void check(boolean ok, String what) { checks++; if (!ok) throw new AssertionError(what); }

    public static void main(String[] args) throws Exception {
        Set<String> known = new HashSet<>();
        for (String l : Files.readAllLines(Path.of("src/main/resources/shuden_blocks.txt"))) known.add(l.split(" ")[0]);
        for (Pose.Part p : Pose.PARTS) check(known.contains(p.name()), p.name());
        check(Scene.ANOMALIES.size() >= 30, "count");

        List<String> all = new ArrayList<>(Scene.ANOMALIES);
        all.add(null);
        for (String a : all) {
            boolean differs = false;
            for (int floor = 0; floor < Scene.FLOORS; floor++)
                for (int tick = 0; tick <= 1200; tick += 6)
                    for (double px : new double[]{5.5, 11, 19, 25, 33, 38}) {
                        Scene s = Scene.render(a, floor, tick, px, 3.5), n = Scene.render(null, floor, tick, px, 3.5);
                        for (String b : s.blocks.values()) check(known.contains(b), "missing block " + b);
                        differs |= !s.blocks.equals(n.blocks) || !s.actors.equals(n.actors);
                        // Nothing may block the walking space between the two ends (no softlocks).
                        for (int x = 1; x <= s.length; x++) {
                            String body = s.blocks.get(new Scene.Pos(x, 1, 3)), head = s.blocks.get(new Scene.Pos(x, 2, 3));
                            check(body == null && head == null, a + " blocks the path at " + x);
                        }
                    }
            if (a != null) check(differs, a + " is invisible");
            else check(!differs, "normal differs from normal");
        }

        for (long seed = 0; seed < 200; seed++) {
            Run r = new Run(new Random(seed));
            check(r.anomaly == null, "first corridor normal");
            while (!r.won()) check(r.decide(r.anomaly != null), "perfect play");
            check(r.floor == 7, "seven correct wins");
            Run w = new Run(new Random(seed));
            w.decide(false); w.decide(w.anomaly != null);
            check(!w.decide(w.anomaly == null) && w.floor == 0, "mistake resets");
        }

        for (double yaw : new double[]{0, 90, 180, 270})
            for (Pose.Part p : Pose.PARTS) {
                // The joint (model centre) must stay put however the limb swings.
                Scene.Actor a = new Scene.Actor("t", 0, 0, yaw, 30, 1, true), b = new Scene.Actor("t", 0, 0, yaw, -30, 1, true);
                for (Scene.Actor actor : new Scene.Actor[]{a, b}) {
                    double[] t = Pose.transform(p, actor);
                    double[] c = Pose.rotate(new double[]{t[3], t[4], t[5], t[6]}, .5, .5, .5);
                    check(Math.abs(t[1] + c[1] - p.up()) < 1e-9, "joint height " + p.name());
                    check(Math.abs(Math.hypot(t[0] + c[0], t[2] + c[2]) - Math.abs(p.side())) < 1e-9, "joint offset " + p.name());
                }
            }
        System.out.println("PASS: " + checks + " checks, " + Scene.ANOMALIES.size() + " anomalies");
    }
}
