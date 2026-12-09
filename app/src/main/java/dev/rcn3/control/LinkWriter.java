package dev.rcn3.control;

import android.net.LocalSocket;
import android.net.LocalSocketAddress;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Sends region bursts to the flight application's own link endpoints.
 *
 * No serial numbers, no servers: the burst is computed locally from the
 * constants in {@link Protocol} and written to the loopback port (or the
 * abstract socket when the port is not listening).
 */
final class LinkWriter {

    private static final AtomicInteger SEQUENCE =
            new AtomicInteger((((int) System.nanoTime()) & 0x0FFF) + 0x1000);

    private LinkWriter() {
    }

    static int nextSequence() {
        return SEQUENCE.getAndIncrement() & 0xFFFF;
    }

    /** Sends one burst (two rounds). Returns frames delivered, or -1. */
    static int applyRegion(boolean worldwide) {
        byte[] payload = worldwide ? Protocol.FCC_PAYLOAD : Protocol.CE_PAYLOAD;
        int sent = 0;
        for (int round = 0; round < 2; round++) {
            for (byte[] frame : Protocol.burst(payload, nextSequence())) {
                if (send(frame)) {
                    sent++;
                }
                sleep(30);
            }
            if (round == 0) {
                sleep(200);
            }
        }
        return sent;
    }

    private static boolean send(byte[] frame) {
        return sendTcp(frame) || sendAbstract(frame);
    }

    private static boolean sendTcp(byte[] frame) {
        Socket socket = new Socket();
        try {
            socket.setTcpNoDelay(true);
            socket.connect(new InetSocketAddress(Protocol.LOOPBACK_HOST, Protocol.LOOPBACK_PORT), 2000);
            OutputStream out = socket.getOutputStream();
            out.write(frame);
            out.flush();
            return true;
        } catch (Throwable ignored) {
            return false;
        } finally {
            try {
                socket.close();
            } catch (Throwable ignored) {
            }
        }
    }

    private static boolean sendAbstract(byte[] frame) {
        if (android.os.Build.VERSION.SDK_INT < 29) {
            return false;
        }
        LocalSocket socket = new LocalSocket(LocalSocket.SOCKET_STREAM);
        try {
            socket.connect(new LocalSocketAddress(Protocol.ABSTRACT_SOCKET,
                    LocalSocketAddress.Namespace.ABSTRACT));
            OutputStream out = socket.getOutputStream();
            out.write(frame);
            out.flush();
            return true;
        } catch (Throwable ignored) {
            return false;
        } finally {
            try {
                socket.close();
            } catch (Throwable ignored) {
            }
        }
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }
}
