// Ported from linuxdoom-1.10/i_video.c
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.platform;

import doom.app.Event;
import doom.video.Palette;
import doom.video.Screen;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.awt.image.DataBuffer;
import java.awt.image.DataBufferByte;
import java.awt.image.IndexColorModel;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

/**
 * A window that shows a {@link Screen} with a {@link Palette} and turns what the player does into {@link Event}s. Only
 * this package knows the window is made with Swing.
 */
public final class Window {

    /**
     * The monitors of 1993 stretched the 320x200 pixels to a 4:3 picture, so the art is drawn to be seen as 320x240.
     * The Linux version showed it without stretching.
     */
    private static final int SHOW_HEIGHT = 240;

    /** How many times larger than 320x240 the window is at the start. */
    private static final int SCALE = 3;

    private final JFrame frame = new JFrame();
    private final View view = new View();

    /** Swing adds to it in its thread and the game takes from it in its own, so it is a queue made for that. */
    private final Queue<Event> events = new ConcurrentLinkedQueue<>();

    private Window(String title) {
        frame.setTitle(title);

        // The game decides what closing the window means
        frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                events.add(Event.quit());
            }
        });
        // Otherwise Swing keeps Tab to move between the parts of the window, and the game never gets it
        frame.setFocusTraversalKeysEnabled(false);
        frame.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent event) {
                KeyCodes.toKey(event.getKeyCode()).ifPresent(key -> events.add(Event.keyDown(key)));
            }

            @Override
            public void keyReleased(KeyEvent event) {
                KeyCodes.toKey(event.getKeyCode()).ifPresent(key -> events.add(Event.keyUp(key)));
            }
        });
        frame.add(view);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    /** Opens a window. Swing wants its windows made in its own thread, the event dispatch thread, so it waits there. */
    public static Window open(String title) {
        AtomicReference<Window> window = new AtomicReference<>();

        try {
            EventQueue.invokeAndWait(() -> window.set(new Window(title)));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted while opening the window", e);
        } catch (InvocationTargetException e) {
            throw new IllegalStateException("cannot open the window", e.getCause());
        }

        return window.get();
    }

    /** What the player did since the last call, oldest first. */
    public List<Event> takeEvents() {
        List<Event> taken = new ArrayList<>();

        for (Event event = events.poll(); event != null; event = events.poll()) {
            taken.add(event);
        }

        return taken;
    }

    /** Uses the colors of a palette (I_SetPalette). */
    public void setPalette(Palette palette) {
        view.setPalette(palette);
        view.repaint();
    }

    /** Shows a screen (I_FinishUpdate): copies its pixels and asks Swing to draw them. */
    public void show(Screen screen) {
        view.copy(screen);
        view.repaint();
    }

    /** Closes the window. When there are no windows left, Swing's thread ends, and with it the program. */
    public void close() {
        EventQueue.invokeLater(frame::dispose);
    }

    /** The inside of the window: the screen, stretched to 4:3 and as large as it fits, with black bars around it. */
    private static final class View extends JPanel {

        // JPanel can be saved with Java serialization, from the days when that was done with windows; -Xlint:all asks
        // every serializable class for this number, and transient on the fields it cannot save
        private static final long serialVersionUID = 1L;

        /**
         * One byte per pixel, a position in the palette, like Screen. Both threads use it, always inside synchronized.
         */
        private transient BufferedImage image =
                new BufferedImage(Screen.WIDTH, Screen.HEIGHT, BufferedImage.TYPE_BYTE_INDEXED);

        View() {
            setBackground(Color.BLACK);
            setPreferredSize(new Dimension(Screen.WIDTH * SCALE, SHOW_HEIGHT * SCALE));
        }

        /** A color model is fixed once made, so a new palette is a new image over the same pixels. */
        synchronized void setPalette(Palette palette) {
            IndexColorModel colors =
                    new IndexColorModel(8, Palette.COLORS, palette.rgbs(), 0, false, -1, DataBuffer.TYPE_BYTE);
            image = new BufferedImage(colors, image.getRaster(), false, null);
        }

        synchronized void copy(Screen screen) {
            screen.copyTo(((DataBufferByte) image.getRaster().getDataBuffer()).getData());
        }

        @Override
        protected synchronized void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            int width = Math.min(getWidth(), getHeight() * Screen.WIDTH / SHOW_HEIGHT);
            int height = width * SHOW_HEIGHT / Screen.WIDTH;
            Graphics2D g = (Graphics2D) graphics;
            // Each pixel becomes a sharp square, without blurring it with its neighbors
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(image, (getWidth() - width) / 2, (getHeight() - height) / 2, width, height, null);
        }
    }
}
