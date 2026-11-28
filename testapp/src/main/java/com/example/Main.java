package com.example;

import com.github.mvysny.vaadinboot.VaadinBoot;

/**
 * Runs the app at {@code http://localhost:8080}.
 */
public class Main {
    /**
     * Blocks until Enter or Ctrl+C stops the app.
     * @param args ignored.
     * @throws Exception if the app fails to start.
     */
    public static void main(String[] args) throws Exception {
        new VaadinBoot().run();
    }
}
