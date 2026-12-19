package doom;

import doom.app.Version;

/** Starts the port. It grows lesson by lesson, as d_main.c and i_main.c are ported (docs/ROADMAP.md). */
public final class Main {

    private Main() {}

    public static void main(String[] args) {
        System.out.println("DOOM v" + Version.versionText() + " (Java port)");
    }
}
