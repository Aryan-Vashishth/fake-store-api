package com.fakestoreapi.mock;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.testng.ISuite;
import org.testng.ISuiteListener;

/**
 * TestNG suite listener that manages the WireMock server lifecycle for CI runs.
 *
 * <h3>Why this exists</h3>
 * <p>FakeStoreAPI blocks requests originating from GitHub Actions datacenter IP ranges,
 * so the full test suite cannot hit the real API in CI. This listener starts a local
 * WireMock server before any tests execute and stops it cleanly after the suite finishes,
 * giving every test a stable, offline-capable stub target.
 *
 * <h3>Activation</h3>
 * <p>The server only starts when the JVM system property {@code use.mock} is {@code true}:
 * <pre>
 *   mvn test -Duse.mock=true -Dbase.url=http://localhost:8089
 * </pre>
 * Running without {@code -Duse.mock=true} (the local dev default) leaves the listener
 * as a no-op, so tests hit the real FakeStoreAPI unchanged.
 *
 * <h3>Stub loading</h3>
 * <p>Stub mappings are loaded from {@code src/test/resources/wiremock/mappings/} via
 * {@code usingFilesUnderClasspath("wiremock")}. WireMock reads all {@code .json} files
 * in that directory automatically on startup -- no explicit registration needed.
 *
 * <h3>Registration</h3>
 * <p>This class is declared as a listener in {@code testng.xml} rather than via
 * ServiceLoader so it is always wired to the suite rather than auto-applied globally.
 */
public class WireMockLifecycle implements ISuiteListener {

    private WireMockServer server;

    /**
     * Starts the WireMock server on port 8089 before the test suite begins,
     * but only when {@code -Duse.mock=true} is set.
     *
     * <p>Port 8089 is chosen to avoid clashing with common local services on 8080/8443.
     * It must match the {@code -Dbase.url=http://localhost:8089} passed in CI.
     *
     * @param suite the TestNG suite that is about to run (unused, required by interface)
     */
    @Override
    public void onStart(ISuite suite) {
        if (!Boolean.getBoolean("use.mock")) return;
        server = new WireMockServer(WireMockConfiguration.options()
                .port(8089)
                .usingFilesUnderClasspath("wiremock"));
        server.start();
    }

    /**
     * Stops the WireMock server after all tests in the suite have finished.
     *
     * <p>The {@code isRunning()} guard prevents a double-stop exception if
     * {@code onStart} exited early (mock mode was not enabled).
     *
     * @param suite the TestNG suite that just finished (unused, required by interface)
     */
    @Override
    public void onFinish(ISuite suite) {
        if (server != null && server.isRunning()) {
            server.stop();
        }
    }
}
