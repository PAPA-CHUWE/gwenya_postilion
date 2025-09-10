package com.nmbz.gwenyaplus.utils;

/**
 * Created by IntelliJ IDEA.
 * User: arnoldm
 * Email: arnoldmanyere@gmail.com
 * Phone: +263 779 056 314
 * Date: 12/8/22
 * Time: 11:42 AM
 */
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

import com.nmbz.gwenyaplus.pojo.NMBApiResponse;
import org.apache.commons.codec.DecoderException;
import org.apache.commons.codec.binary.Hex;
import org.apache.commons.lang3.StringUtils;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;

import static com.nmbz.gwenyaplus.utils.EncryptCustomerPin.bytesToHex;

public class EncryptionUtil {

    private static final Logger logger = Logger.getLogger(EncryptionUtil.class.getName());
    public static String SESSION_KEY = "";

    public int traceLevel = 0;
    public String traceInfo = "";
    public static final int ROUNDS = 8,
            BLOCK_SIZE = 8,
            KEY_LENGTH = 8,
            NUM_SUBKEYS = 16;
    public byte[][] subkeys = new byte[NUM_SUBKEYS][8];

    public static final byte[] IP = {
            58, 50, 42, 34, 26, 18, 10, 2,
            60, 52, 44, 36, 28, 20, 12, 4,
            62, 54, 46, 38, 30, 22, 14, 6,
            64, 56, 48, 40, 32, 24, 16, 8,
            57, 49, 41, 33, 25, 17, 9, 1,
            59, 51, 43, 35, 27, 19, 11, 3,
            61, 53, 45, 37, 29, 21, 13, 5,
            63, 55, 47, 39, 31, 23, 15, 7};

    public static final byte[] FP = {
            40, 8, 48, 16, 56, 24, 64, 32,
            39, 7, 47, 15, 55, 23, 63, 31,
            38, 6, 46, 14, 54, 22, 62, 30,
            37, 5, 45, 13, 53, 21, 61, 29,
            36, 4, 44, 12, 52, 20, 60, 28,
            35, 3, 43, 11, 51, 19, 59, 27,
            34, 2, 42, 10, 50, 18, 58, 26,
            33, 1, 41, 9, 49, 17, 57, 25};

    public static final byte[] PC1 = {
            57, 49, 41, 33, 25, 17, 9,
            1, 58, 50, 42, 34, 26, 18,
            10, 2, 59, 51, 43, 35, 27,
            19, 11, 3, 60, 52, 44, 36,
            8, 16, 24, 32, // <- these are parity bits to ignore
            63, 55, 47, 39, 31, 23, 15,
            7, 62, 54, 46, 38, 30, 22,
            14, 6, 61, 53, 45, 37, 29,
            21, 13, 5, 28, 20, 12, 4,
            40, 48, 56, 64};		// <- these are parity bits to ignore

    public static final byte[] keyrot
            = //1  2  3  4  5  6  7  8  9 10 11 12 13 14 15 16 <- round number
            {1, 1, 2, 2, 2, 2, 2, 2, 1, 2, 2, 2, 2, 2, 2, 1};

    public static final byte[] PC2 = {
            14, 17, 11, 24, 1, 5,
            3, 28, 15, 6, 21, 10,
            23, 19, 12, 4, 26, 8,
            16, 7, 27, 20, 13, 2,
            41, 52, 31, 37, 47, 55,
            30, 40, 51, 45, 33, 48,
            44, 49, 39, 56, 34, 53,
            46, 42, 50, 36, 29, 32};

    public static final byte[] E = {
            32, 1, 2, 3, 4, 5,
            4, 5, 6, 7, 8, 9,
            8, 9, 10, 11, 12, 13,
            12, 13, 14, 15, 16, 17,
            16, 17, 18, 19, 20, 21,
            20, 21, 22, 23, 24, 25,
            24, 25, 26, 27, 28, 29,
            28, 29, 30, 31, 32, 1};

    public static final byte[][] Sbox = {
            // S[1]
            {14, 4, 13, 1, 2, 15, 11, 8, 3, 10, 6, 12, 5, 9, 0, 7,
                    0, 15, 7, 4, 14, 2, 13, 1, 10, 6, 12, 11, 9, 5, 3, 8,
                    4, 1, 14, 8, 13, 6, 2, 11, 15, 12, 9, 7, 3, 10, 5, 0,
                    15, 12, 8, 2, 4, 9, 1, 7, 5, 11, 3, 14, 10, 0, 6, 13},
            // S[2]
            {15, 1, 8, 14, 6, 11, 3, 4, 9, 7, 2, 13, 12, 0, 5, 10,
                    3, 13, 4, 7, 15, 2, 8, 14, 12, 0, 1, 10, 6, 9, 11, 5,
                    0, 14, 7, 11, 10, 4, 13, 1, 5, 8, 12, 6, 9, 3, 2, 15,
                    13, 8, 10, 1, 3, 15, 4, 2, 11, 6, 7, 12, 0, 5, 14, 9},
            // S[3]
            {10, 0, 9, 14, 6, 3, 15, 5, 1, 13, 12, 7, 11, 4, 2, 8,
                    13, 7, 0, 9, 3, 4, 6, 10, 2, 8, 5, 14, 12, 11, 15, 1,
                    13, 6, 4, 9, 8, 15, 3, 0, 11, 1, 2, 12, 5, 10, 14, 7,
                    1, 10, 13, 0, 6, 9, 8, 7, 4, 15, 14, 3, 11, 5, 2, 12},
            // S[4]
            {7, 13, 14, 3, 0, 6, 9, 10, 1, 2, 8, 5, 11, 12, 4, 15,
                    13, 8, 11, 5, 6, 15, 0, 3, 4, 7, 2, 12, 1, 10, 14, 9,
                    10, 6, 9, 0, 12, 11, 7, 13, 15, 1, 3, 14, 5, 2, 8, 4,
                    3, 15, 0, 6, 10, 1, 13, 8, 9, 4, 5, 11, 12, 7, 2, 14},
            // S[5]
            {2, 12, 4, 1, 7, 10, 11, 6, 8, 5, 3, 15, 13, 0, 14, 9,
                    14, 11, 2, 12, 4, 7, 13, 1, 5, 0, 15, 10, 3, 9, 8, 6,
                    4, 2, 1, 11, 10, 13, 7, 8, 15, 9, 12, 5, 6, 3, 0, 14,
                    11, 8, 12, 7, 1, 14, 2, 13, 6, 15, 0, 9, 10, 4, 5, 3},
            // S[6]
            {12, 1, 10, 15, 9, 2, 6, 8, 0, 13, 3, 4, 14, 7, 5, 11,
                    10, 15, 4, 2, 7, 12, 9, 5, 6, 1, 13, 14, 0, 11, 3, 8,
                    9, 14, 15, 5, 2, 8, 12, 3, 7, 0, 4, 10, 1, 13, 11, 6,
                    4, 3, 2, 12, 9, 5, 15, 10, 11, 14, 1, 7, 6, 0, 8, 13},
            // S[7]
            {4, 11, 2, 14, 15, 0, 8, 13, 3, 12, 9, 7, 5, 10, 6, 1,
                    13, 0, 11, 7, 4, 9, 1, 10, 14, 3, 5, 12, 2, 15, 8, 6,
                    1, 4, 11, 13, 12, 3, 7, 14, 10, 15, 6, 8, 0, 5, 9, 2,
                    6, 11, 13, 8, 1, 4, 10, 7, 9, 5, 0, 15, 14, 2, 3, 12},
            // S[8]
            {13, 2, 8, 4, 6, 15, 11, 1, 10, 9, 3, 14, 5, 0, 12, 7,
                    1, 15, 13, 8, 10, 3, 7, 4, 12, 5, 6, 11, 0, 14, 9, 2,
                    7, 11, 4, 1, 9, 12, 14, 2, 0, 6, 10, 13, 15, 3, 5, 8,
                    2, 1, 14, 7, 4, 10, 8, 13, 15, 12, 9, 0, 3, 5, 6, 11}
    };

    public static final byte[] P = {
            16, 7, 20, 21,
            29, 12, 28, 17,
            1, 15, 23, 26,
            5, 18, 31, 10,
            2, 8, 24, 14,
            32, 27, 3, 9,
            19, 13, 30, 6,
            22, 11, 4, 25};

    public EncryptionUtil() {
    }

    public byte[] encrypt(byte[] plain) {
        int t;

        if ((plain == null) || (plain.length != BLOCK_SIZE)) {
            return (plain);
        }

        if (traceLevel > 0) {
            traceInfo = "encryptDES(" + toHEX1(plain) + ")";
        }
        int[] data = byte2int(plain);
        data = perm64(data, IP);
        if (traceLevel > 1) {
            traceInfo += "\n  IP:\tL0=" + toHEX1(data[0])
                    + ", R0=" + toHEX1(data[1]);
        }
        for (int i = 0; i < 16; i++) {
            if (traceLevel > 1) {
                traceInfo += "\n  Rnd" + (i + 1)
                        + "\tf(R" + i + "=" + toHEX1(data[1])
                        + ", SK" + (i + 1) + "=" + toHEX(subkeys[i]) + ") ";
            }
            t = f(data[1], subkeys[i]);
            if (traceLevel > 1) {
                traceInfo += "= " + toHEX1(t);
            }
            t = data[0] ^ t;
            data[0] = data[1];
            data[1] = t;
        }
        t = data[0];
        data[0] = data[1];
        data[1] = t;
        data = perm64(data, FP);
        if (traceLevel > 1) {
            traceInfo += "\n  FP:\tL=" + toHEX1(data[0])
                    + ", R=" + toHEX1(data[1]);
        }

        byte[] res = int2byte(data);
        if (traceLevel > 1) {
            traceInfo += "\n";
        }
        if (traceLevel > 0) {
            traceInfo += " returns " + toHEX1(res) + "\n";
        }
        return (res);
    }

    public byte[] decrypt(byte[] cipher) {
        int t;

        if ((cipher == null) || (cipher.length != BLOCK_SIZE)) {
            return (cipher);
        }

        if (traceLevel > 0) {
            traceInfo = "decryptDES(" + toHEX1(cipher) + ")";
        }
        int[] data = byte2int(cipher);

        data = perm64(data, IP);
        if (traceLevel > 1) {
            traceInfo += "\n  IP:\tL0=" + toHEX1(data[0])
                    + ", R0=" + toHEX1(data[1]);
        }

        for (int i = 0; i < 16; i++) {
            if (traceLevel > 1) {
                traceInfo += "\n  Rnd" + (i + 1)
                        + "\tf(R" + i + "=" + toHEX1(data[1])
                        + ", SK" + (16 - i) + "=" + toHEX(subkeys[15 - i]) + ") ";
            }
            t = f(data[1], subkeys[15 - i]);		// Compute round fn
            if (traceLevel > 1) {
                traceInfo += "= " + toHEX1(t);
            }
            t = data[0] ^ t;			// and XOR with L
            data[0] = data[1];
            data[1] = t;
        }
        t = data[0];
        data[0] = data[1];
        data[1] = t;
        data = perm64(data, FP);
        if (traceLevel > 1) {
            traceInfo += "\n  FP:\tL=" + toHEX1(data[0])
                    + ", R=" + toHEX1(data[1]);
        }

        byte[] res = int2byte(data);
        if (traceLevel > 1) {
            traceInfo += "\n";
        }
        if (traceLevel > 0) {
            traceInfo += " returns " + toHEX1(res) + "\n";
        }
        return (res);
    }

    public void setKey(byte[] key) {
        final int MASK28 = 0xFFFFFFF0;	// Mask for DES key bits 1 to 28

        if ((key == null) || (key.length != KEY_LENGTH)) {
            return;
        }

        if (traceLevel > 0) {
            traceInfo = "setKey(" + toHEX1(key) + ")\n";
        }

        int[] cd = byte2int(key);	// convert key to int array

        cd = perm64(cd, PC1);			// Permute key with PC1
        cd[0] &= MASK28;	// form 28-bit value C dropping 4 parity bits
        cd[1] &= MASK28;	// form 28-bit value D dropping 4 parity bits
        if (traceLevel > 3) {
            traceInfo += "  PC1(Key)=" + toHEX(cd) + "\n";
        }

        for (int i = 0; i < 16; i++) {	// gen subkeys for all 16 rounds
            cd[0] = rotl28(cd[0], keyrot[i]);	// rotate CD by 1 or 2 bits
            cd[1] = rotl28(cd[1], keyrot[i]);	//   according to schedule
            keyperm(cd, i);         		// apply PC2 to form SKi

            // create trace info if needed
            if (traceLevel > 3) {
                traceInfo += "  KeyRnd" + (i + 1) + "\tCD=" + toHEX(cd)
                        + "\tPC2(CD)=" + toHEX(subkeys[i]) + "\n";
            }
        }
    }

    public int f(int R, byte[] SK) {
        int b = 0;			// 32 bit S-box output block
        int out = 0;		// 32-bit output value
        byte[] a;			// store E(R) as eight 6-bit values
        int[] e = new int[8];		// expansion results for trace
        byte[] s = new byte[8];	// S-box outputs
        int rc;     			// S-box row-col index

        a = expand(R);			//  expand input Ri to 48 bits

        for (int j = 0; j < 8; j++) {	// Lookup S-boxes to get B = S(A)
            rc = (a[j] ^ SK[j]) & 0xFF;	// A = E(R(i-1)) XOR K(i)
            e[j] = rc;			// save expanded value for trace
            rc = (rc & 0x20)
                    | // reorder S-box index so
                    ((rc << 4) & 0x10)
                    | //   bits 1,6 form the row
                    ((rc >>> 1) & 0x0F);	//   bits 2-5 form the col
            s[j] = Sbox[j][rc];		// S-box j output
            b = (b << 4) | (s[j] & 0x3F);	// Concatenate S-box output to b
        }

        out = perm32(b, P);		// Apply 32-bit permutation P to B

        if (traceLevel > 2) {
            traceInfo += "\n\tE=" + toHEX(a) + "  S=" + toHEX(s) + "  P";
        }

        return (out);
    }

    public void keyperm(int[] cd, int i) {
        byte KEYBIT1 = 0x20;			// bit 1 of a 6-bit value
        byte mask;				// mask used to set output bit
        int p = 0;				// index into PC2 array

        // Process both C and D halves
        for (int j = 0; j < 8; j++) {		// For each S-box input (S1-8)
            subkeys[i][j] = 0;			// Clear output word
            mask = KEYBIT1;			// Reset mask to bit 1
            for (int k = 0; k < 6; k++) {		// For each S-box input bit 1-6
                if (keybit(cd, PC2[p++]) == 1) // If input bit permuted
                {
                    subkeys[i][j] |= mask;	// to this loc is 1, set it
                }
                mask >>>= 1;			// Shift mask to next bit
            }
        }
    }

    public int keybit(int[] cd, int pos) {
        int d = (pos - 1) / 28;			// calculate half bit is in
        int o = 31 - ((pos - 1) % 28);		// calculate offset within half
        int b = ((cd[d] >>> o) & 01);		// shift this bit to LSB & mask
        return (b);				// and return wanted bit
    }

    public int rotl28(int b, int n) {
        final int MASK28 = 0xFFFFFFF0;	// Mask for DES key bits 1 to 28
        return (((b << n) | (b >>> (28 - n))) & MASK28);
    }

    public byte[] expand(int R) {
        final int MASK6 = 0x3f;			// mask out all bar lower 6-bits
        byte[] a = new byte[8];		// array to store result in
        int t;					// temporary storage for values

        t = (R << 5) | (R >>> 27);
        a[0] = (byte) (t & MASK6);  // bits 32  1  2  3  4  5
        t = R >>> 23;
        a[1] = (byte) (t & MASK6);  // bits  4  5  6  7  8  9
        t = R >>> 19;
        a[2] = (byte) (t & MASK6);  // bits  8  9 10 11 12 13
        t = R >>> 15;
        a[3] = (byte) (t & MASK6);  // bits 12 13 14 15 16 17
        t = R >>> 11;
        a[4] = (byte) (t & MASK6);  // bits 16 17 18 19 20 21
        t = R >>> 07;
        a[5] = (byte) (t & MASK6);  // bits 20 21 22 23 24 25
        t = R >>> 03;
        a[6] = (byte) (t & MASK6);  // bits 24 25 26 27 28 29
        t = (R << 1) | (R >>> 31);
        a[7] = (byte) (t & MASK6);  // bits 28 29 30 31 32  1
        return (a);
    }

    public int perm32(int in, byte[] perm) {
        final int DESBIT1 = 0x80000000;		// DES bit 1, MSB of 32-bit word
        int mask = DESBIT1;			// mask used to set output bit
        int out = 0;				// output value
        int off;				// offset to shift bit by
        int p = 0;				// index into perm array

        for (int i = 0; i < 32; i++) {		// For each bit position
            off = 31 - (perm[p++] - 1);		// compute offset to shift by
            if (((in >>> off) & 1) == 1) // if the input bit permuted
            {
                out |= mask;			//   to this loc is 1, set it
            }
            mask >>>= 1;			// Shift mask to next bit
        }
        return (out);
    }

    public int[] perm64(int[] in, byte[] perm) {
        final int DESBIT1 = 0x80000000;		// DES bit 1, MSB of 32-bit word
        int mask = DESBIT1;			// mask used to set output bit
        int[] out = new int[2];		// output values
        int p = 0;				// index into perm array

        // Process left half out[0]
        out[0] = 0;				// Clear output word
        for (int i = 0; i < 32; i++) {		// For each bit position
            if (bit(in, perm[p++]) == 1) // If the input bit permuted
            {
                out[0] |= mask;			// to this loc is 1, set it
            }
            mask >>>= 1;			// Shift mask to next bit
        }
        out[1] = 0;				// Clear output word
        mask = DESBIT1;
        for (int i = 0; i < 32; i++) {		// For each bit position
            if (bit(in, perm[p++]) == 1) // If the input bit permuted
            {
                out[1] |= mask;			// to this loc is 1, set it
            }
            mask >>>= 1;			// Shift mask to next bit
        }

        return (out);
    }

    public int bit(int[] n, int pos) {
        pos--;					// pos now has 0 offset
        int d = pos / 32;			// calculate half bit is in
        int o = 31 - (pos % 32);		// calculate offset within half
        int b = ((n[d] >>> o) & 01);		// shift bit to LSB, mask it
        return (b);				// and return it
    }

    public void self_test(String hkey, String hplain, String hcipher, int lev) {

        // convert string triple components to binary
        byte[] key = hex2byte(hkey);
        byte[] plain = hex2byte(hplain);
        byte[] cipher = hex2byte(hcipher);
        byte[] result;
        logger.info("");
        traceLevel = lev;
        setKey(key);
        System.out.print(traceInfo);

        result = encrypt(plain);	// test encryption
        System.out.print(traceInfo);
        if (Arrays.equals(result, cipher)) {
            System.out.print("Test OK\n");
        } else {
            System.out.print("Test Failed. Result was " + toHEX(result) + "\n");
        }

        result = decrypt(cipher);	// test decryption
        System.out.print(traceInfo);
        if (Arrays.equals(result, plain)) {
            System.out.print("Test OK\n");
        } else {
            System.out.print("Test Failed. Result was " + toHEX(result) + "\n");
        }
    }

    public String format0Encode(String pin, String pan) {
        try {
            final String pinLenHead = StringUtils.leftPad(Integer.toString(pin.length()), 2, '0') + pin;
            final String pinData = StringUtils.rightPad(pinLenHead, 16, 'F');
            final byte[] bPin = Hex.decodeHex(pinData.toCharArray());
            final String panPart = extractPanAccountNumberPart(pan);
            final String panData = StringUtils.leftPad(panPart, 16, '0');
            final byte[] bPan = Hex.decodeHex(panData.toCharArray());

            final byte[] pinblock = new byte[8];
            for (int i = 0; i < 8; i++) {
                pinblock[i] = (byte) (bPin[i] ^ bPan[i]);
            }

            return Hex.encodeHexString(pinblock).toUpperCase();
        } catch (DecoderException e) {
            throw new RuntimeException("Hex decoder failed!", e);
        }
    }

    public String extractPanAccountNumberPart(String accountNumber) {
        String accountNumberPart = null;
        if (accountNumber.length() > 12) {
            accountNumberPart = accountNumber.substring(accountNumber.length() - 13, accountNumber.length() - 1);
        } else {
            accountNumberPart = accountNumber;
        }
        return accountNumberPart;
    }

    public String format0decode(String pinblock, String pan) {
        try {
            final String panPart = extractPanAccountNumberPart(pan);
            final String panData = StringUtils.leftPad(panPart, 16, '0');
            final byte[] bPan = Hex.decodeHex(panData.toCharArray());

            final byte[] bPinBlock = Hex.decodeHex(pinblock.toCharArray());

            final byte[] bPin = new byte[8];
            for (int i = 0; i < 8; i++) {
                bPin[i] = (byte) (bPinBlock[i] ^ bPan[i]);
            }

            final String pinData = Hex.encodeHexString(bPin);
            final int pinLen = Integer.parseInt(pinData.substring(0, 2));
            return pinData.substring(2, 2 + pinLen);
        } catch (NumberFormatException e) {
            throw new RuntimeException("Invalid pinblock format!");
        } catch (DecoderException e) {
            throw new RuntimeException("Hex decoder failed!", e);
        }
    }

    public NMBApiResponse generateEncryptedPinBlockOG(String decryptedPinString, String decryptedPanString, String hexdata) {
        logger.info("Its here");
        logger.info("Its here"+decryptedPinString+"*");
        logger.info("Its here"+decryptedPanString+"*");
        logger.info("Its here"+hexdata+"*");
        try {
            byte[] data;
            byte[] key;
            byte[] result;
            String hexkey;
            String info = "";

            hexkey = "0123456789ABCDEF";
            if ((hexkey.length() != (2 * KEY_LENGTH))
                    || (!isHex(hexkey))) {
                logger.info("DES key [" + hexkey + "] must be strictly " + (2 * KEY_LENGTH) + " hex digits long.");
                return new NMBApiResponse("500", "FAILED", null);
            }
            key = hex2byte(hexkey);
//            hexdata = "B1EF4AAD31A8305E";
            if ((hexdata.length() != (2 * BLOCK_SIZE))
                    || (!isHex(hexdata))) {
                logger.info("DES data [" + hexdata + "] must be strictly " + (2 * BLOCK_SIZE) + " hex digits long.");
                return new NMBApiResponse("500", "FAILED", null);
            }
            data = hex2byte(hexdata);
            setKey(key);
            result = decrypt(data);
            String kwp = toHEX1(result).toUpperCase();
            SESSION_KEY = kwp;

            logger.info("DecryptedValue = " + kwp);
            //Generate Pin Block
            String pinBlock = format0Encode(decryptedPinString, decryptedPanString);
            logger.info("Pin Block value before Encryption " + pinBlock);
            //Encrypt PinBlock Under KWP Key
            hexkey = kwp;
            if ((hexkey.length() != (2 * KEY_LENGTH))
                    || (!isHex(hexkey))) {
                logger.info("DES key [" + hexkey + "] must be strictly " + (2 * KEY_LENGTH) + " hex digits long.");
                return new NMBApiResponse("500", "FAILED", null);
            }
            key = hex2byte(hexkey);
            hexdata = pinBlock;
            if ((hexdata.length() != (2 * BLOCK_SIZE))
                    || (!isHex(hexdata))) {
                logger.info("DES data [" + hexdata + "] must be strictly " + (2 * BLOCK_SIZE) + " hex digits long.");
                return new NMBApiResponse("500", "FAILED", null);
            }
            data = hex2byte(hexdata);
            setKey(key);
            result = encrypt(data);
            String encrptedPinBlock = toHEX1(result).toUpperCase();
            Map<Object, Object> map = new HashMap<>();
            map.put("pinBlock", encrptedPinBlock);
            return new NMBApiResponse("200", "SUCCESS", map);
        } catch (Exception ex) {
            logger.info(ex.getCause().toString() + ex.getMessage().toString() + ex.getStackTrace().toString());
            return new NMBApiResponse("500", "FAILED", null);
        }
    }



    public NMBApiResponse tests(String pinBlock, String hexdata) {
        logger.info("Its here");
        try {
            byte[] data;
            byte[] key;
            byte[] result;
            String hexkey;
            String info = "";

            hexkey = "0123456789ABCDEF";
            if ((hexkey.length() != (2 * KEY_LENGTH))
                    || (!isHex(hexkey))) {
                logger.info("DES key [" + hexkey + "] must be strictly " + (2 * KEY_LENGTH) + " hex digits long.");
                return new NMBApiResponse("500", "FAILED", null);
            }
            key = hex2byte(hexkey);
//            hexdata = "B1EF4AAD31A8305E";
            if ((hexdata.length() != (2 * BLOCK_SIZE))
                    || (!isHex(hexdata))) {
                logger.info("DES data [" + hexdata + "] must be strictly " + (2 * BLOCK_SIZE) + " hex digits long.");
                return new NMBApiResponse("500", "FAILED", null);
            }
            data = hex2byte(hexdata);
            setKey(key);
            result = decrypt(data);
            String kwp = toHEX1(result).toUpperCase();
            SESSION_KEY = kwp;

            logger.info("DecryptedValue = " + kwp);
            //Generate Pin Block

            logger.info("Pin Block value before Encryption " + pinBlock);
            //Encrypt PinBlock Under KWP Key
            hexkey = kwp;
            if ((hexkey.length() != (2 * KEY_LENGTH))
                    || (!isHex(hexkey))) {
                logger.info("DES key [" + hexkey + "] must be strictly " + (2 * KEY_LENGTH) + " hex digits long.");
                return new NMBApiResponse("500", "FAILED", null);
            }
            key = hex2byte(hexkey);
            hexdata = pinBlock;
            if ((hexdata.length() != (2 * BLOCK_SIZE))
                    || (!isHex(hexdata))) {
                logger.info("DES data [" + hexdata + "] must be strictly " + (2 * BLOCK_SIZE) + " hex digits long.");
                return new NMBApiResponse("500", "FAILED", null);
            }
            data = hex2byte(hexdata);
            setKey(key);
            result = encrypt(data);
            String encrptedPinBlock = toHEX1(result).toUpperCase();
            Map<Object, Object> map = new HashMap<>();
            map.put("pinBlock", encrptedPinBlock);
            return new NMBApiResponse("200", "SUCCESS", map);
        } catch (Exception ex) {
            logger.info(ex.getCause().toString() + ex.getMessage().toString() + ex.getStackTrace().toString());
            return new NMBApiResponse("500", "FAILED", null);
        }
    }


//    public NMBApiResponse generateEncryptedPinBlockWithPinBlock(String pinBlock, String hexdata) {
//        logger.info("Its here");
//        try {
//            byte[] data;
//            byte[] key;
//            byte[] result;
//            String hexkey;
//            String info = "";
//
//            hexkey = "0123456789ABCDEF";
//            if ((hexkey.length() != (2 * KEY_LENGTH))
//                    || (!isHex(hexkey))) {
//                logger.info("DES key [" + hexkey + "] must be strictly " + (2 * KEY_LENGTH) + " hex digits long.");
//                return new NMBApiResponse("500", "FAILED", null);
//            }
//            key = hex2byte(hexkey);
////            hexdata = "B1EF4AAD31A8305E";
//            if ((hexdata.length() != (2 * BLOCK_SIZE))
//                    || (!isHex(hexdata))) {
//                logger.info("DES data [" + hexdata + "] must be strictly " + (2 * BLOCK_SIZE) + " hex digits long.");
//                return new NMBApiResponse("500", "FAILED", null);
//            }
//            data = hex2byte(hexdata);
//            setKey(key);
//            result = decrypt(data);
//            String kwp = toHEX1(result).toUpperCase();
//            SESSION_KEY = kwp;
//
//            logger.info("DecryptedValue = " + kwp);
//            //Generate Pin Block
////            String pinBlock = format0Encode(decryptedPinString, decryptedPanString);
//            logger.info("Pin Block value before Encryption " + pinBlock);
//            //Encrypt PinBlock Under KWP Key
//            hexkey = kwp;
//            if ((hexkey.length() != (2 * KEY_LENGTH))
//                    || (!isHex(hexkey))) {
//                logger.info("DES key [" + hexkey + "] must be strictly " + (2 * KEY_LENGTH) + " hex digits long.");
//                return new NMBApiResponse("500", "FAILED", null);
//            }
//            key = hex2byte(hexkey);
//            hexdata = pinBlock;
//            if ((hexdata.length() != (2 * BLOCK_SIZE))
//                    || (!isHex(hexdata))) {
//                logger.info("DES data [" + hexdata + "] must be strictly " + (2 * BLOCK_SIZE) + " hex digits long.");
//                return new NMBApiResponse("500", "FAILED", null);
//            }
//            data = hex2byte(hexdata);
//            setKey(key);
//            result = encrypt(data);
//            String encrptedPinBlock = toHEX1(result).toUpperCase();
//            Map<Object, Object> map = new HashMap<>();
//            map.put("pinBlock", encrptedPinBlock);
//            return new NMBApiResponse("200", "SUCCESS", map);
//        } catch (Exception ex) {
//            logger.info(ex.getCause().toString() + ex.getMessage().toString() + ex.getStackTrace().toString());
//            return new NMBApiResponse("500", "FAILED", null);
//        }
//    }

//
//    public NMBApiResponse generateEncryptedPinBlockOG(String decryptedPinString, String decryptedPanString, String hexdata) {
//    logger.info("Its here");
//    try {
//        byte[] data;
//        byte[] key;
//        byte[] result;
//        String hexkey;
//        String info = "";
//
//        hexkey = "0123456789ABCDEF";
//        if ((hexkey.length() != (2 * KEY_LENGTH))
//                || (!isHex(hexkey))) {
//            logger.info("DES key [" + hexkey + "] must be strictly " + (2 * KEY_LENGTH) + " hex digits long.");
//            return new NMBApiResponse("500", "FAILED", null);
//        }
//        key = hex2byte(hexkey);
////            hexdata = "B1EF4AAD31A8305E";
//        if ((hexdata.length() != (2 * BLOCK_SIZE))
//                || (!isHex(hexdata))) {
//            logger.info("DES data [" + hexdata + "] must be strictly " + (2 * BLOCK_SIZE) + " hex digits long.");
//            return new NMBApiResponse("500", "FAILED", null);
//        }
//        data = hex2byte(hexdata);
//        setKey(key);
//        result = decrypt(data);
//        String kwp = toHEX1(result).toUpperCase();
//        SESSION_KEY = kwp;
//
//        logger.info("DecryptedValue = " + kwp);
//        //Generate Pin Block
//        String pinBlock = format0Encode(decryptedPinString, decryptedPanString);
//        logger.info("Pin Block value before Encryption " + pinBlock);
//        //Encrypt PinBlock Under KWP Key
//        hexkey = kwp;
//        if ((hexkey.length() != (2 * KEY_LENGTH))
//                || (!isHex(hexkey))) {
//            logger.info("DES key [" + hexkey + "] must be strictly " + (2 * KEY_LENGTH) + " hex digits long.");
//            return new NMBApiResponse("500", "FAILED", null);
//        }
//        key = hex2byte(hexkey);
//        hexdata = pinBlock;
//        if ((hexdata.length() != (2 * BLOCK_SIZE))
//                || (!isHex(hexdata))) {
//            logger.info("DES data [" + hexdata + "] must be strictly " + (2 * BLOCK_SIZE) + " hex digits long.");
//            return new NMBApiResponse("500", "FAILED", null);
//        }
//        data = hex2byte(hexdata);
//        setKey(key);
//        result = encrypt(data);
//        String encrptedPinBlock = toHEX1(result).toUpperCase();
//        Map<Object, Object> map = new HashMap<>();
//        map.put("pinBlock", encrptedPinBlock);
//        return new NMBApiResponse("200", "SUCCESS", map);
//    } catch (Exception ex) {
//        logger.info(ex.getCause().toString() + ex.getMessage().toString() + ex.getStackTrace().toString());
//        return new NMBApiResponse("500", "FAILED", null);
//    }
//}
public NMBApiResponse generateEncryptedPinBlockWithPinBlock(String pinBlock, String hexdata) {
    logger.info("Starting generation of encrypted PIN block with provided pinBlock and hexdata");
    try {
        byte[] data;
        byte[] key;
        byte[] result;
        String hexkey = "0123456789ABCDEF";

        // Validate the DES key
        if ((hexkey.length() != (2 * KEY_LENGTH)) || (!isHex(hexkey))) {
            logger.info("DES key [" + hexkey + "] must be strictly " + (2 * KEY_LENGTH) + " hex digits long.");
            return new NMBApiResponse("500", "FAILED", null);
        }
        key = hex2byte(hexkey);

        // Validate the hexdata
        if ((hexdata.length() != (2 * BLOCK_SIZE)) || (!isHex(hexdata))) {
            logger.info("DES data [" + hexdata + "] must be strictly " + (2 * BLOCK_SIZE) + " hex digits long.");
            return new NMBApiResponse("500", "FAILED", null);
        }
        data = hex2byte(hexdata);
        setKey(key);
        result = decrypt(data);
        String kwp = toHEX1(result).toUpperCase();
        SESSION_KEY = kwp;

        logger.info("Decrypted KWP = " + kwp);

        // Validate the pinBlock
        if ((pinBlock.length() != (2 * BLOCK_SIZE)) || (!isHex(pinBlock))) {
            logger.info("PIN block [" + pinBlock + "] must be strictly " + (2 * BLOCK_SIZE) + " hex digits long.");
            return new NMBApiResponse("500", "FAILED", null);
        }

        // Encrypt the pinBlock using the derived KWP key
        hexkey = kwp;
        if ((hexkey.length() != (2 * KEY_LENGTH)) || (!isHex(hexkey))) {
            logger.info("DES key [" + hexkey + "] must be strictly " + (2 * KEY_LENGTH) + " hex digits long.");
            return new NMBApiResponse("500", "FAILED", null);
        }
        key = hex2byte(hexkey);
        data = hex2byte(pinBlock);
        setKey(key);
        result = encrypt(data);
        String encryptedPinBlock = toHEX1(result).toUpperCase();

        Map<Object, Object> map = new HashMap<>();
        map.put("pinBlock", encryptedPinBlock);
        logger.info("Generated Encrypted PIN Block: " + encryptedPinBlock);
        return new NMBApiResponse("200", "SUCCESS", map);
    } catch (Exception ex) {
        logger.info("Exception occurred: " + ex.getMessage());
        return new NMBApiResponse("500", "FAILED", null);
    }
}


    public NMBApiResponse generateEncryptedPinBlock(String pinBlock, String hexkey) {
        logger.info("Encrypting received pin block...");
        try {
            byte[] data;
            byte[] key;
            byte[] result;

            // Validate the provided hex key
            if ((hexkey.length() != (2 * KEY_LENGTH)) || (!isHex(hexkey))) {
                logger.info("DES key [" + hexkey + "] must be strictly " + (2 * KEY_LENGTH) + " hex digits long.");
                return new NMBApiResponse("500", "FAILED", null);
            }
            key = hex2byte(hexkey);

            // Validate the provided pin block
            if ((pinBlock.length() != (2 * BLOCK_SIZE)) || (!isHex(pinBlock))) {
                logger.info("Invalid pin block received: [" + pinBlock + "], length: " + pinBlock.length());
                logger.info("Pin block must be strictly " + (2 * BLOCK_SIZE) + " hex digits long.");
                return new NMBApiResponse("500", "FAILED", null);
            }
            data = hex2byte(pinBlock);

            // Encrypt the pin block
            setKey(key);
            result = encrypt(data);
            String encryptedPinBlock = toHEX1(result).toUpperCase();

            // Return the encrypted pin block
            Map<Object, Object> map = new HashMap<>();
            map.put("pinBlock", encryptedPinBlock);
            return new NMBApiResponse("200", "SUCCESS", map);
        } catch (Exception ex) {
            logger.info("Error during pin block encryption: " + ex.getMessage());
            return new NMBApiResponse("500", "FAILED", null);
        }
    }

    public NMBApiResponse generateEncryptedPinBlockFromMobileOG(String decryptedPinString, String hexdata) {
        logger.info("Its here");
        try {
            byte[] data;
            byte[] key;
            byte[] result;
            String hexkey;
            String info = "";

            hexkey = "0123456789ABCDEF";
            if ((hexkey.length() != (2 * KEY_LENGTH))
                    || (!isHex(hexkey))) {
                logger.info("DES key [" + hexkey + "] must be strictly " + (2 * KEY_LENGTH) + " hex digits long.");
                return new NMBApiResponse("500", "FAILED", null);
            }
            key = hex2byte(hexkey);
//            hexdata = "B1EF4AAD31A8305E";
            if ((hexdata.length() != (2 * BLOCK_SIZE))
                    || (!isHex(hexdata))) {
                logger.info("DES data [" + hexdata + "] must be strictly " + (2 * BLOCK_SIZE) + " hex digits long.");
                return new NMBApiResponse("500", "FAILED", null);
            }
            data = hex2byte(hexdata);
            setKey(key);
            result = decrypt(data);
            String kwp = toHEX1(result).toUpperCase();
            SESSION_KEY = kwp;

            logger.info("DecryptedValue = " + kwp);
            //Generate Pin Block
//            String pinBlock = format0Encode(decryptedPinString, decryptedPanString);
            String pinBlock=decryptedPinString;
            logger.info("Pin Block value before Encryption " + pinBlock);
            //Encrypt PinBlock Under KWP Key
            hexkey = kwp;
            if ((hexkey.length() != (2 * KEY_LENGTH))
                    || (!isHex(hexkey))) {
                logger.info("DES key [" + hexkey + "] must be strictly " + (2 * KEY_LENGTH) + " hex digits long.");
                return new NMBApiResponse("500", "FAILED", null);
            }



            key = hex2byte(hexkey);

            hexdata = pinBlock;
            if ((hexdata.length() != (2 * BLOCK_SIZE))
                    || (!isHex(hexdata))) {

                logger.info("DES data [" + hexdata + "] must be strictly " + (2 * BLOCK_SIZE) + " hex digits long.");
                return new NMBApiResponse("500", "FAILED", null);
            }
            data = hex2byte(hexdata);
            setKey(key);
            result = encrypt(data);
            String encrptedPinBlock = toHEX1(result).toUpperCase();
            Map<Object, Object> map = new HashMap<>();
            map.put("pinBlock", encrptedPinBlock);
            return new NMBApiResponse("200", "SUCCESS", map);
        } catch (Exception ex) {
            logger.info(ex.getCause().toString() + ex.getMessage().toString() + ex.getStackTrace().toString());
            return new NMBApiResponse("500", "FAILED", null);
        }
    }

    public NMBApiResponse generateEncryptedPinBlockFromMobile(String pinblock, String hexdata) {
        logger.info("Starting encryption process with directly received pinblock.");
        try {
            byte[] data;
            byte[] key;
            byte[] result;
            String hexkey;

            // Default key (replace with your actual key if required)
            hexkey = "0123456789ABCDEF";
            if ((hexkey.length() != (2 * KEY_LENGTH)) || (!isHex(hexkey))) {
                logger.info("DES key [" + hexkey + "] must be strictly " + (2 * KEY_LENGTH) + " hex digits long.");
                return new NMBApiResponse("500", "FAILED", null);
            }

            key = hex2byte(hexkey);

            // Validate hexdata as decryption input data
            if ((hexdata.length() != (2 * BLOCK_SIZE)) || (!isHex(hexdata))) {
                logger.info("DES data [" + hexdata + "] must be strictly " + (2 * BLOCK_SIZE) + " hex digits long.");
                return new NMBApiResponse("500", "FAILED", null);
            }
            data = hex2byte(hexdata);

            // Decrypt data using key to obtain SESSION_KEY
            setKey(key);
            result = decrypt(data);
            String kwp = toHEX1(result).toUpperCase();
            SESSION_KEY = kwp;

            logger.info("Decrypted session key (kwp) = " + kwp);

            // Encrypt the provided pin block using the session key
            hexkey = kwp; // Session key as new encryption key
            if ((hexkey.length() != (2 * KEY_LENGTH)) || (!isHex(hexkey))) {
                logger.info("Session key [" + hexkey + "] must be strictly " + (2 * KEY_LENGTH) + " hex digits long.");
                return new NMBApiResponse("500", "FAILED", null);
            }

            key = hex2byte(hexkey);

            // Validate that the pinblock is in the correct format before encryption
            if ((pinblock.length() != (2 * BLOCK_SIZE)) || (!isHex(pinblock))) {
                logger.info("Received pin block [" + pinblock + "] must be strictly " + (2 * BLOCK_SIZE) + " hex digits long.");
                return new NMBApiResponse("500", "FAILED", null);
            }
            data = hex2byte(pinblock);

            // Encrypt pin block under session key
            setKey(key);
            result = encrypt(data);
            String encryptedPinBlock = toHEX1(result).toUpperCase();

            // Return encrypted pin block in response
            Map<Object, Object> map = new HashMap<>();
            map.put("pinBlock", encryptedPinBlock);
            return new NMBApiResponse("200", "SUCCESS", map);

        } catch (Exception ex) {
            logger.info("Exception occurred: " + ex.getMessage());
            return new NMBApiResponse("500", "FAILED", null);
        }
    }

    public static byte[] short2byte(short[] sa) {
        int length = sa.length;
        byte[] ba = new byte[length * 2];
        for (int i = 0, j = 0, k; i < length;) {
            k = sa[i++];
            ba[j++] = (byte) ((k >>> 8) & 0xFF);
            ba[j++] = (byte) (k & 0xFF);
        }
        return (ba);
    }

    public static short[] byte2short(byte[] ba) {
        int length = ba.length;
        short[] sa = new short[length / 2];
        for (int i = 0, j = 0; j < length / 2;) {
            sa[j++] = (short) (((ba[i++] & 0xFF) << 8)
                    | ((ba[i++] & 0xFF)));
        }
        return (sa);
    }

    public static byte[] int2byte(int[] ia) {
        int length = ia.length;
        byte[] ba = new byte[length * 4];
        for (int i = 0, j = 0, k; i < length;) {
            k = ia[i++];
            ba[j++] = (byte) ((k >>> 24) & 0xFF);
            ba[j++] = (byte) ((k >>> 16) & 0xFF);
            ba[j++] = (byte) ((k >>> 8) & 0xFF);
            ba[j++] = (byte) (k & 0xFF);
        }
        return (ba);
    }

    public static int[] byte2int(byte[] ba) {
        int length = ba.length;
        int[] ia = new int[length / 4];
        for (int i = 0, j = 0; j < length / 4;) {
            ia[j++] = (((ba[i++] & 0xFF) << 24)
                    | ((ba[i++] & 0xFF) << 16)
                    | ((ba[i++] & 0xFF) << 8)
                    | ((ba[i++] & 0xFF)));
        }
        return (ia);
    }

    public static final char[] HEX_DIGITS = {
            '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'
    };

    public static String toHEX(byte[] ba) {
        int length = ba.length;
        char[] buf = new char[length * 3];
        for (int i = 0, j = 0, k; i < length;) {
            k = ba[i++];
            buf[j++] = HEX_DIGITS[(k >>> 4) & 0x0F];
            buf[j++] = HEX_DIGITS[k & 0x0F];
            buf[j++] = ' ';
        }
        return new String(buf);
    }

    public static String toHEX(short[] ia) {
        int length = ia.length;
        char[] buf = new char[length * 5];
        for (int i = 0, j = 0, k; i < length;) {
            k = ia[i++];
            buf[j++] = HEX_DIGITS[(k >>> 12) & 0x0F];
            buf[j++] = HEX_DIGITS[(k >>> 8) & 0x0F];
            buf[j++] = HEX_DIGITS[(k >>> 4) & 0x0F];
            buf[j++] = HEX_DIGITS[k & 0x0F];
            buf[j++] = ' ';
        }
        return new String(buf);
    }

    public static String toHEX(int[] ia) {
        int length = ia.length;
        char[] buf = new char[length * 10];
        for (int i = 0, j = 0, k; i < length;) {
            k = ia[i++];
            buf[j++] = HEX_DIGITS[(k >>> 28) & 0x0F];
            buf[j++] = HEX_DIGITS[(k >>> 24) & 0x0F];
            buf[j++] = HEX_DIGITS[(k >>> 20) & 0x0F];
            buf[j++] = HEX_DIGITS[(k >>> 16) & 0x0F];
            buf[j++] = ' ';
            buf[j++] = HEX_DIGITS[(k >>> 12) & 0x0F];
            buf[j++] = HEX_DIGITS[(k >>> 8) & 0x0F];
            buf[j++] = HEX_DIGITS[(k >>> 4) & 0x0F];
            buf[j++] = HEX_DIGITS[k & 0x0F];
            buf[j++] = ' ';
        }
        return new String(buf);
    }

    public static String toHEX1(byte b) {
        char[] buf = new char[2];
        int j = 0;
        buf[j++] = HEX_DIGITS[(b >>> 4) & 0x0F];
        buf[j++] = HEX_DIGITS[b & 0x0F];
        return new String(buf);
    }

    public static String toHEX1(byte[] ba) {
        int length = ba.length;
        char[] buf = new char[length * 2];
        for (int i = 0, j = 0, k; i < length;) {
            k = ba[i++];
            buf[j++] = HEX_DIGITS[(k >>> 4) & 0x0F];
            buf[j++] = HEX_DIGITS[k & 0x0F];
        }
        return new String(buf);
    }

    public static String toHEX1(short[] ia) {
        int length = ia.length;
        char[] buf = new char[length * 4];
        for (int i = 0, j = 0, k; i < length;) {
            k = ia[i++];
            buf[j++] = HEX_DIGITS[(k >>> 12) & 0x0F];
            buf[j++] = HEX_DIGITS[(k >>> 8) & 0x0F];
            buf[j++] = HEX_DIGITS[(k >>> 4) & 0x0F];
            buf[j++] = HEX_DIGITS[k & 0x0F];
        }
        return new String(buf);
    }

    public static String toHEX1(int i) {
        char[] buf = new char[8];
        int j = 0;
        buf[j++] = HEX_DIGITS[(i >>> 28) & 0x0F];
        buf[j++] = HEX_DIGITS[(i >>> 24) & 0x0F];
        buf[j++] = HEX_DIGITS[(i >>> 20) & 0x0F];
        buf[j++] = HEX_DIGITS[(i >>> 16) & 0x0F];
        buf[j++] = HEX_DIGITS[(i >>> 12) & 0x0F];
        buf[j++] = HEX_DIGITS[(i >>> 8) & 0x0F];
        buf[j++] = HEX_DIGITS[(i >>> 4) & 0x0F];
        buf[j++] = HEX_DIGITS[i & 0x0F];
        return new String(buf);
    }

    public static String toHEX1(int[] ia) {
        int length = ia.length;
        char[] buf = new char[length * 8];
        for (int i = 0, j = 0, k; i < length;) {
            k = ia[i++];
            buf[j++] = HEX_DIGITS[(k >>> 28) & 0x0F];
            buf[j++] = HEX_DIGITS[(k >>> 24) & 0x0F];
            buf[j++] = HEX_DIGITS[(k >>> 20) & 0x0F];
            buf[j++] = HEX_DIGITS[(k >>> 16) & 0x0F];
            buf[j++] = HEX_DIGITS[(k >>> 12) & 0x0F];
            buf[j++] = HEX_DIGITS[(k >>> 8) & 0x0F];
            buf[j++] = HEX_DIGITS[(k >>> 4) & 0x0F];
            buf[j++] = HEX_DIGITS[k & 0x0F];
        }
        return new String(buf);
    }

    public static byte[] hex2byte(String hex) {
        int len = hex.length();
        byte[] buf = new byte[((len + 1) / 2)];

        int i = 0, j = 0;
        if ((len % 2) == 1) {
            buf[j++] = (byte) hexDigit(hex.charAt(i++));
        }

        while (i < len) {
            buf[j++] = (byte) ((hexDigit(hex.charAt(i++)) << 4)
                    | hexDigit(hex.charAt(i++)));
        }
        return buf;
    }

    public static boolean isHex(String hex) {
        int len = hex.length();
        int i = 0;
        char ch;

        while (i < len) {
            ch = hex.charAt(i++);
            if (!((ch >= '0' && ch <= '9') || (ch >= 'A' && ch <= 'F')
                    || (ch >= 'a' && ch <= 'f'))) {
                return false;
            }
        }
        return true;
    }

    public static int hexDigit(char ch) {
        if (ch >= '0' && ch <= '9') {
            return ch - '0';
        }
        if (ch >= 'A' && ch <= 'F') {
            return ch - 'A' + 10;
        }
        if (ch >= 'a' && ch <= 'f') {
            return ch - 'a' + 10;
        }
        return (0);
    }

}
