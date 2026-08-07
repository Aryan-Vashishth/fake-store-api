package com.fakestoreapi.mock;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.testng.ISuite;
import org.testng.ISuiteListener;

public class WireMockLifecycle implements ISuiteListener {

    private WireMockServer server;

    @Override
    public void onStart(ISuite suite) {
        if (!Boolean.getBoolean("use.mock")) return;
        server = new WireMockServer(WireMockConfiguration.options()
                .port(8089)
                .usingFilesUnderClasspath("wiremock"));
        server.start();
    }

    @Override
    public void onFinish(ISuite suite) {
        if (server != null && server.isRunning()) {
            server.stop();
        }
    }
}
