package com.ingker.blogvue.util;


import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.security.SecureRandom;

public class SerialNumber {
    private static final char[] REQUEST_ID_CHARS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz".toCharArray();
    private static final SecureRandom RANDOM = new SecureRandom();
    private static HashMap<String, SerialNumber> map = new HashMap();
    private static final byte[] lock = new byte[0];
    private String prefix = null;
    private int num = 0;
    private int padnum = 0;
    private long maxnum = 0L;

    public static String generateRequestId() {
        char[] requestId = new char[12];
        for (int i = 0; i < requestId.length; i++) {
            requestId[i] = REQUEST_ID_CHARS[RANDOM.nextInt(REQUEST_ID_CHARS.length)];
        }
        return new String(requestId);
    }

    private SerialNumber(String prefix, int length) {
        this.prefix = prefix;
        this.padnum = length - (prefix.length() + 12);
        this.maxnum = this.getMaxnum();
    }

    public static String getSerialNumber(String prefix, int length) throws Exception {
        String ret = null;
        synchronized(lock) {
            SerialNumber sn = null;
            prefix = prefix == null ? "" : prefix.trim();
            String key = prefix + length;
            sn = (SerialNumber)map.get(key);
            if (sn == null) {
                sn = new SerialNumber(prefix, length);
            }

            map.put(key, sn);
            ret = sn.generateSerialNumber();
            return ret;
        }
    }

    public static String getSerialNumber(String prefix) throws Exception {
        return getSerialNumber(prefix, 20);
    }

    public static String getSerialNumber(int length) throws Exception {
        return getSerialNumber((String)null, length);
    }

    public static String getSerialNumber() throws Exception {
        return getSerialNumber((String)null, 20);
    }

    private long getMaxnum() {
        long maxnum = 0L;
        String t = "1";

        for(int i = 0; i < this.padnum; ++i) {
            t = t + "0";
        }

        try {
            maxnum = Long.parseLong(t) - 1L;
        } catch (Exception var5) {
            maxnum = Long.MAX_VALUE;
        }

        return maxnum;
    }

    private String generateSerialNumber() throws Exception {
        String serialNumber = this.prefix;
        Date date = new Date();
        serialNumber = serialNumber + ("" + date.getTime()).substring(1);
        String numstr = null;
        if (this.padnum > 0) {
            this.num = (long)this.num > this.maxnum ? 0 : this.num;
            numstr = padLeft(String.valueOf(this.num), this.padnum, '0');
            ++this.num;
            serialNumber = serialNumber + numstr;
            return serialNumber;
        } else {
            throw new Exception("流水号设定长度过短，不能生成流水号！");
        }
    }

    public static String padLeft(String value, int length, char c) {
        if (value.length() >= length) {
            return value;
        } else {
            int count = length - value.length();
            char[] charArray = new char[count];
            Arrays.fill(charArray, c);
            return new String(charArray) + value;
        }
    }
}


