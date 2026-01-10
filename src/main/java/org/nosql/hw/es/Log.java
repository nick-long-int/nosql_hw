package org.nosql.hw.es;

import java.time.LocalDateTime;

public class Log {
    private String msg;

    public Log(String msg) {
        this.msg = msg;
    }

    public Log() {
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    @Override
    public String toString() {
        return "Log{" +
            "msg='" + msg + '\'' +
            '}';
    }
}
