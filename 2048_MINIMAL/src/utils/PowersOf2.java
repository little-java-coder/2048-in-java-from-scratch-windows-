package utils;

import java.math.BigInteger;

public final class PowersOf2 {
    // powers of 2 (up to power 127)
    public final static BigInteger[] POWERS_OF_2 = new BigInteger[128];
    
    static {
        BigInteger start = BigInteger.ONE;
        for (int i = 0; i < POWERS_OF_2.length; i++) {
            POWERS_OF_2[i] = start;
            start = start.add(start);
        }
    }
}