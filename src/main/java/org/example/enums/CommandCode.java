package org.example.enums;

public enum CommandCode {
    CONNECT((byte) 0x01),
    PUBLISH((byte) 0x02),
    CONSUME((byte) 0x03);

    CommandCode(byte b) {
    }
}
