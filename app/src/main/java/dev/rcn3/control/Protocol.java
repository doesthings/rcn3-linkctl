package dev.rcn3.control;

/**
 * Shared constants for the flight-app link protocol.
 *
 * The region write is a five-frame burst over the flight application's own
 * link: arm, guard, region, region, arm.  Each frame is a standard DUML
 * packet (13-byte overhead) sent from node 0x82 with flag 0x20.
 */
final class Protocol {

    static final int SENDER = 0x82;
    static final int FLAGS = 0x20;
    static final int VERSION = 1;

    static final byte[] FCC_PAYLOAD = {
            0x41, 0x55, 0x00, 0x00, 0x41, 0x55, 0x00, 0x00, 0x01, 0x00,
    };

    static final byte[] CE_PAYLOAD = {
            0x44, 0x45, 0x00, 0x00, 0x44, 0x45, 0x00, 0x00, 0x01, 0x00,
    };

    static final byte[] ARM_PAYLOAD = {0x03, 0x01, 0x00};
    static final byte[] GUARD_PAYLOAD = {0x00, 0x00, 0x01};

    static final String LOOPBACK_HOST = "127.0.0.1";
    static final int LOOPBACK_PORT = 40009;
    static final String ABSTRACT_SOCKET = "/duss/mb/0x205";

    static final int[] CRC8_TABLE = buildCrc8Table();
    static final int[] CRC16_TABLE = buildCrc16Table();

    private Protocol() {
    }

    private static int[] buildCrc8Table() {
        int[] table = new int[256];
        for (int i = 0; i < 256; i++) {
            int c = i;
            for (int bit = 0; bit < 8; bit++) {
                c = (c & 1) != 0 ? (c >>> 1) ^ 0x8C : c >>> 1;
            }
            table[i] = c & 0xFF;
        }
        return table;
    }

    private static int[] buildCrc16Table() {
        int[] table = new int[256];
        for (int i = 0; i < 256; i++) {
            int c = i;
            for (int bit = 0; bit < 8; bit++) {
                c = (c & 1) != 0 ? (c >>> 1) ^ 0x8408 : c >>> 1;
            }
            table[i] = c & 0xFFFF;
        }
        return table;
    }

    static int crc8(byte[] data, int length) {
        int crc = 0x77;
        for (int i = 0; i < length; i++) {
            crc = CRC8_TABLE[(crc ^ data[i]) & 0xFF];
        }
        return crc & 0xFF;
    }

    static int crc16(byte[] data, int length) {
        int crc = 0x3692;
        for (int i = 0; i < length; i++) {
            crc = ((crc >>> 8) ^ CRC16_TABLE[(crc ^ data[i]) & 0xFF]) & 0xFFFF;
        }
        return crc;
    }

    static byte[] frame(int receiver, int cmdSet, int cmdId, byte[] payload, int sequence) {
        int length = payload.length + 13;
        byte[] out = new byte[length];
        out[0] = 0x55;
        out[1] = (byte) (length & 0xFF);
        out[2] = (byte) (((VERSION & 0x3F) << 2) | ((length >> 8) & 0x03));
        out[3] = (byte) crc8(out, 3);
        out[4] = (byte) SENDER;
        out[5] = (byte) receiver;
        out[6] = (byte) (sequence & 0xFF);
        out[7] = (byte) ((sequence >> 8) & 0xFF);
        out[8] = (byte) FLAGS;
        out[9] = (byte) cmdSet;
        out[10] = (byte) cmdId;
        System.arraycopy(payload, 0, out, 11, payload.length);
        int crc = crc16(out, length - 2);
        out[length - 2] = (byte) (crc & 0xFF);
        out[length - 1] = (byte) ((crc >> 8) & 0xFF);
        return out;
    }

    /** One burst: arm, guard, region, region, arm. */
    static byte[][] burst(byte[] regionPayload, int firstSequence) {
        int seq = firstSequence;
        byte[] armA = frame(0x12, 0x10, 0x58, ARM_PAYLOAD, seq++);
        byte[] guard = frame(0x1F, 0x00, 0x00, GUARD_PAYLOAD, seq++);
        byte[] regionA = frame(0x09, 0x07, 0x30, regionPayload, seq++);
        byte[] regionB = frame(0x09, 0x07, 0x30, regionPayload, seq++);
        byte[] armB = frame(0x12, 0x10, 0x58, ARM_PAYLOAD, seq++);
        return new byte[][]{armA, guard, regionA, regionB, armB};
    }
}
