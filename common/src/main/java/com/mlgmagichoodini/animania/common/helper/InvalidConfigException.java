package com.mlgmagichoodini.animania.common.helper;

import com.mlgmagichoodini.animania.AnimaniaCommon;

public class InvalidConfigException extends Exception {

    public InvalidConfigException(String cause) {
        super(cause);
    }

    public void printException() {
        AnimaniaCommon.LOG.error(this.getMessage());
        StackTraceElement[] trace = this.getStackTrace();
        for (int i = 0; i < trace.length; i++) {
            AnimaniaCommon.LOG.error(trace[i].toString());
            if (i >= 10) {
                AnimaniaCommon.LOG.error((trace.length - 10) + " more...");
                break;
            }
        }
        AnimaniaCommon.LOG.info("");
    }
}