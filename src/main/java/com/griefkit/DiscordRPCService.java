package com.griefkit;

import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.WinNT;
import com.sun.jna.ptr.IntByReference;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.events.game.GameLeftEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.SocketChannel;
import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Objects;
import java.util.UUID;

public final class DiscordRPCService {
    private static final String DEFAULT_APP_ID = "1578227688907350137";
    private static final String APP_ID_ENV = "RARA_DISCORD_APP_ID";
    private static final int OP_HANDSHAKE = 0;
    private static final int OP_FRAME = 1;
    private static final int MAX_FRAME_SIZE = 1_048_576;
    private static final MinecraftClient MC = MinecraftClient.getInstance();

    private static DiscordRPCService instance;

    private final Object stateLock = new Object();
    private Presence desiredPresence;
    private long sessionStartedAt;
    private int tickCounter;

    private DiscordRPCService() {
        MeteorClient.EVENT_BUS.subscribe(this);
        Thread worker = new Thread(this::runWorker, "GriefKit Discord RPC");
        worker.setDaemon(true);
        worker.start();
        Runtime.getRuntime().addShutdownHook(new Thread(this::clearPresence, "GriefKit Discord RPC shutdown"));
    }

    public static synchronized void init() {
        if (instance == null) instance = new DiscordRPCService();
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (MC.player == null || MC.world == null) {
            setPresence(null);
            sessionStartedAt = 0;
            return;
        }

        if (sessionStartedAt == 0) sessionStartedAt = System.currentTimeMillis();
        if (++tickCounter < 20) return;
        tickCounter = 0;

        String appId = applicationId();

        String server = "Singleplayer";
        ServerInfo serverInfo = MC.getCurrentServerEntry();
        if (serverInfo != null && serverInfo.address != null && !serverInfo.address.isBlank()) {
            server = sanitize(serverInfo.address, 128);
        }

        String playerName = sanitize(MC.player.getName().getString(), 32);
        setPresence(new Presence(appId, server, playerName, sessionStartedAt));
    }

    @EventHandler
    private void onGameLeft(GameLeftEvent event) {
        setPresence(null);
        sessionStartedAt = 0;
    }

    private void setPresence(Presence presence) {
        synchronized (stateLock) {
            if (Objects.equals(desiredPresence, presence)) return;
            desiredPresence = presence;
            stateLock.notifyAll();
        }
    }

    private void runWorker() {
        while (!Thread.currentThread().isInterrupted()) {
            try (IpcConnection connection = connect()) {
                if (connection == null) {
                    Thread.sleep(5_000L);
                    continue;
                }

                String appId = applicationId();
                connection.writeFrame(OP_HANDSHAKE,
                    "{\"v\":1,\"client_id\":\"" + jsonEscape(appId) + "\"}");
                connection.readFrame();

                Presence sent = null;
                while (!Thread.currentThread().isInterrupted()) {
                    Presence next = awaitPresenceChange(sent);
                    if (next == null && sent == null) continue;

                    String payload = next == null
                        ? "{\"cmd\":\"SET_ACTIVITY\",\"args\":{\"pid\":" + ProcessHandle.current().pid()
                            + ",\"activity\":null},\"nonce\":\"" + UUID.randomUUID() + "\"}"
                        : activityPayload(next);
                    connection.writeFrame(OP_FRAME, payload);
                    connection.readFrame();
                    sent = next;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                GriefKit.LOG.debug("Discord Rich Presence IPC disconnected; reconnecting.");
                try {
                    Thread.sleep(5_000L);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    private Presence awaitPresenceChange(Presence sent) throws InterruptedException {
        synchronized (stateLock) {
            while (Objects.equals(desiredPresence, sent) && !Thread.currentThread().isInterrupted()) {
                stateLock.wait();
            }
            return desiredPresence;
        }
    }

    private static String activityPayload(Presence presence) {
        long startSeconds = presence.startedAtMs() / 1000L;
        return "{\"cmd\":\"SET_ACTIVITY\",\"args\":{\"pid\":" + ProcessHandle.current().pid()
            + ",\"activity\":{\"details\":\"" + jsonEscape(presence.serverAddress())
            + "\",\"state\":\"" + jsonEscape(presence.playerName())
            + "\",\"timestamps\":{\"start\":" + startSeconds
            + "},\"instance\":false}},\"nonce\":\"" + UUID.randomUUID() + "\"}";
    }

    private static boolean isValidApplicationId(String value) {
        return value != null && value.matches("[0-9]{5,25}");
    }

    private static String applicationId() {
        String configuredAppId = System.getenv(APP_ID_ENV);
        return isValidApplicationId(configuredAppId) ? configuredAppId : DEFAULT_APP_ID;
    }

    private static String sanitize(String value, int maxLength) {
        StringBuilder safe = new StringBuilder();
        value.codePoints()
            .filter(codePoint -> !Character.isISOControl(codePoint))
            .limit(maxLength)
            .forEach(safe::appendCodePoint);
        return safe.toString();
    }

    private static String jsonEscape(String value) {
        StringBuilder escaped = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            switch (character) {
                case '"' -> escaped.append("\\\"");
                case '\\' -> escaped.append("\\\\");
                case '\b' -> escaped.append("\\b");
                case '\f' -> escaped.append("\\f");
                case '\n' -> escaped.append("\\n");
                case '\r' -> escaped.append("\\r");
                case '\t' -> escaped.append("\\t");
                default -> {
                    if (character < 0x20) escaped.append(String.format("\\u%04x", (int) character));
                    else escaped.append(character);
                }
            }
        }
        return escaped.toString();
    }

    private IpcConnection connect() throws IOException {
        if (System.getProperty("os.name", "").toLowerCase().contains("win")) {
            for (int i = 0; i < 10; i++) {
                String pipe = "\\\\.\\pipe\\discord-ipc-" + i;
                try {
                    return new WindowsPipeConnection(pipe);
                } catch (IOException ignored) {
                    // Discord may expose any one of the standard IPC pipe indices.
                }
            }
            return null;
        }

        for (int i = 0; i < 10; i++) {
            Path socketPath = Path.of("/tmp", "discord-ipc-" + i);
            SocketChannel channel = null;
            try {
                channel = SocketChannel.open(StandardProtocolFamily.UNIX);
                channel.connect(UnixDomainSocketAddress.of(socketPath));
                return new UnixSocketConnection(channel);
            } catch (IOException ignored) {
                if (channel != null) {
                    try {
                        channel.close();
                    } catch (IOException ignoredClose) {
                    }
                }
            }
        }
        return null;
    }

    private void clearPresence() {
        setPresence(null);
    }

    private record Presence(String applicationId, String serverAddress, String playerName, long startedAtMs) {}

    private interface IpcConnection extends AutoCloseable {
        void writeFrame(int opcode, String payload) throws IOException;
        String readFrame() throws IOException;
        @Override void close();
    }

    private static final class UnixSocketConnection implements IpcConnection {
        private final SocketChannel channel;

        private UnixSocketConnection(SocketChannel channel) {
            this.channel = channel;
        }

        @Override
        public void writeFrame(int opcode, String payload) throws IOException {
            byte[] body = payload.getBytes(StandardCharsets.UTF_8);
            ByteBuffer frame = ByteBuffer.allocate(8 + body.length).order(ByteOrder.LITTLE_ENDIAN);
            frame.putInt(opcode).putInt(body.length).put(body).flip();
            while (frame.hasRemaining()) channel.write(frame);
        }

        @Override
        public String readFrame() throws IOException {
            ByteBuffer header = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN);
            readFully(channel, header);
            header.flip();
            int opcode = header.getInt();
            int length = header.getInt();
            if (length < 0 || length > MAX_FRAME_SIZE) throw new IOException("Invalid Discord IPC frame length");

            ByteBuffer body = ByteBuffer.allocate(length);
            readFully(channel, body);
            String payload = StandardCharsets.UTF_8.decode((ByteBuffer) body.flip()).toString();
            if (opcode == 2) throw new IOException("Discord IPC closed");
            if (opcode == 3) {
                writeFrame(4, payload);
                return readFrame();
            }
            return payload;
        }

        @Override
        public void close() {
            try {
                channel.close();
            } catch (IOException ignored) {
            }
        }

        private static void readFully(SocketChannel channel, ByteBuffer buffer) throws IOException {
            while (buffer.hasRemaining()) {
                if (channel.read(buffer) < 0) throw new IOException("Discord IPC closed");
            }
        }
    }

    private static final class WindowsPipeConnection implements IpcConnection {
        private final WinNT.HANDLE handle;

        private WindowsPipeConnection(String name) throws IOException {
            handle = Kernel32.INSTANCE.CreateFile(name, 0x80000000 | 0x40000000, 0,
                null, 3, 0x80, null);
            if (Pointer.nativeValue(handle.getPointer()) == -1L) throw new IOException("Discord IPC pipe unavailable");
        }

        @Override
        public void writeFrame(int opcode, String payload) throws IOException {
            byte[] body = payload.getBytes(StandardCharsets.UTF_8);
            ByteBuffer frame = ByteBuffer.allocate(8 + body.length).order(ByteOrder.LITTLE_ENDIAN);
            frame.putInt(opcode).putInt(body.length).put(body);
            writeBytes(frame.array());
        }

        @Override
        public String readFrame() throws IOException {
            byte[] header = readBytes(8);
            ByteBuffer buffer = ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN);
            int opcode = buffer.getInt();
            int length = buffer.getInt();
            if (length < 0 || length > MAX_FRAME_SIZE) throw new IOException("Invalid Discord IPC frame length");
            String payload = new String(readBytes(length), StandardCharsets.UTF_8);
            if (opcode == 2) throw new IOException("Discord IPC closed");
            if (opcode == 3) {
                writeFrame(4, payload);
                return readFrame();
            }
            return payload;
        }

        @Override
        public void close() {
            Kernel32.INSTANCE.CloseHandle(handle);
        }

        private void writeBytes(byte[] bytes) throws IOException {
            int offset = 0;
            while (offset < bytes.length) {
                int count = Math.min(4096, bytes.length - offset);
                byte[] chunk = new byte[count];
                System.arraycopy(bytes, offset, chunk, 0, count);
                IntByReference written = new IntByReference();
                if (!Kernel32.INSTANCE.WriteFile(handle, chunk, count, written, null) || written.getValue() <= 0) {
                    throw new IOException("Failed to write Discord IPC frame");
                }
                offset += written.getValue();
            }
        }

        private byte[] readBytes(int length) throws IOException {
            ByteArrayOutputStream output = new ByteArrayOutputStream(length);
            while (output.size() < length) {
                int count = Math.min(4096, length - output.size());
                byte[] chunk = new byte[count];
                IntByReference read = new IntByReference();
                if (!Kernel32.INSTANCE.ReadFile(handle, chunk, count, read, null) || read.getValue() <= 0) {
                    throw new IOException("Discord IPC closed");
                }
                output.write(chunk, 0, read.getValue());
            }
            return output.toByteArray();
        }
    }
}
