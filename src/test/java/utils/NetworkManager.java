package utils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class NetworkManager implements AutoCloseable {

    private final String deviceId;
    private final NetworkState originalState;

    public NetworkManager(String deviceId) throws IOException {
        if (deviceId == null || deviceId.isBlank()) {
            throw new IllegalArgumentException("ADB device ID must not be blank");
        }
        this.deviceId = deviceId;
        this.originalState = captureState();
    }

    private NetworkState captureState() throws IOException {
        return new NetworkState(readRadioState("wifi_on"), readRadioState("mobile_data"));
    }

    public boolean isInternetAvailable() throws IOException {
        NetworkState state = captureState();
        return (state.wifiEnabled() || state.mobileDataEnabled()) && hasValidatedConnection();
    }

    public void disableWifiAndMobileData() throws IOException {
        setRadioStates(false, false);
    }

    public boolean isNetworkDisabled() throws IOException {
        NetworkState state = captureState();
        return !state.wifiEnabled()
                && !state.mobileDataEnabled()
                && runAdbShell("cmd", "wifi", "status").toLowerCase().contains("wifi is disabled");
    }

    @Override
    public void close() throws IOException {
        setRadioStates(originalState.wifiEnabled(), originalState.mobileDataEnabled());
    }

    private boolean readRadioState(String setting) throws IOException {
        return switch (runAdbShell("settings", "get", "global", setting)) {
            case "1" -> true;
            case "0" -> false;
            default -> throw new IOException("Unexpected Android setting value for " + setting);
        };
    }

    private void setRadioStates(boolean wifiEnabled, boolean mobileDataEnabled) throws IOException {
        String[][] radios = {
                {"wifi", wifiEnabled ? "enable" : "disable"},
                {"data", mobileDataEnabled ? "enable" : "disable"}
        };
        IOException failure = null;
        boolean interrupted = false;

        for (String[] radio : radios) {
            try {
                runAdbShell("svc", radio[0], radio[1]);
            } catch (IOException exception) {
                if (failure == null) {
                    failure = exception;
                } else {
                    failure.addSuppressed(exception);
                }
                interrupted |= Thread.interrupted();
            }
        }

        if (interrupted) {
            Thread.currentThread().interrupt();
        }
        if (failure != null) {
            throw failure;
        }
    }

    private boolean hasValidatedConnection() throws IOException {
        String dump = runAdbShell("dumpsys", "connectivity");
        for (String network : dump.split("NetworkAgentInfo\\s*\\{")) {
            if (network.contains("state: CONNECTED/CONNECTED") && network.contains("VALIDATED")) {
                return true;
            }
        }
        return false;
    }

    private String runAdbShell(String... arguments) throws IOException {
        String[] command = new String[arguments.length + 4];
        command[0] = "adb";
        command[1] = "-s";
        command[2] = deviceId;
        command[3] = "shell";
        System.arraycopy(arguments, 0, command, 4, arguments.length);

        Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
        try (InputStream stream = process.getInputStream()) {
            String output = new String(stream.readAllBytes(), StandardCharsets.UTF_8).trim();
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw new IOException("ADB command failed: " + String.join(" ", command) + ": " + output);
            }
            return output;
        } catch (InterruptedException exception) {
            process.destroyForcibly();
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted while running ADB command: " + String.join(" ", command), exception);
        }
    }

    private record NetworkState(boolean wifiEnabled, boolean mobileDataEnabled) {
    }
}
