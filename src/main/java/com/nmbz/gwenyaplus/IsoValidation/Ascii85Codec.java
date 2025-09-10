package com.nmbz.gwenyaplus.IsoValidation;

/**
 * Created by IntelliJ IDEA.
 * User: arnoldm
 * Email: arnoldmanyere@gmail.com
 * Phone: +263 779 056 314
 * Date: 11/21/23
 * Time: 11:14 AM
 */
import java.io.ByteArrayOutputStream;
import postilion.realtime.sdk.util.convert.Transform;

public class Ascii85Codec {
    private static final String PREFIX_MARKS = "<~";
    private static final String SUFFIX_MARKS = "~>";
    private static final int ASCII_OFFSET = 33;
    private static final int LINE_LENGTH = 75;
    private static final int[] pow85 = new int[]{52200625, 614125, 7225, 85, 1};
    private byte[] encoded_block = new byte[5];
    private byte[] decoded_block = new byte[4];
    private boolean enforce_marks = true;
    private long tuple = 0L;
    private int line_pos = 0;

    public static void main(String[] args) {
        try {
            String encStrHex = "3545424546413641454336433238464243424135464532443933324433443038";
            String encStrBin = Transform.fromHexToBin(encStrHex);
            System.out.println("Hex to Bin: " + encStrBin);
            byte[] encBytesHex = encStrBin.getBytes();
            byte[] encBytesBin = Transform.fromHexDataToBinData(encBytesHex);
            System.out.println("Encrypted string: " + new String(encBytesBin));
            Ascii85Codec codec = new Ascii85Codec(false);
            String enc_str = codec.encode(encBytesBin);
            System.out.println("ASCII85 encoded string: " + enc_str);
            byte[] decoded = codec.decode(enc_str);
            System.out.println("Decoded string: " + new String(decoded));
        } catch (Exception var8) {
            var8.printStackTrace();
        }

    }

    public Ascii85Codec(boolean enforce_marks) {
        this.enforce_marks = enforce_marks;
    }

    private void appendChar(StringBuffer string_buffer, char c) {
        string_buffer.append(c);
        ++this.line_pos;
        if (this.line_pos >= 75) {
            this.line_pos = 0;
            string_buffer.append('\n');
        }

    }

    private void appendString(StringBuffer string_buffer, String s) {
        if (this.line_pos + s.length() > 75) {
            this.line_pos = 0;
            string_buffer.append('\n');
        } else {
            this.line_pos += s.length();
        }

        string_buffer.append(s);
    }

    public byte[] decode(String s) throws XAscii85DecodingException {
        if (this.enforce_marks && !s.startsWith("<~") | !s.endsWith("~>")) {
            throw new XAscii85DecodingException("ASCII85 encoded data should begin with '<~' and end with '~>'");
        } else {
            if (s.startsWith("<~")) {
                s = s.substring("<~".length());
            }

            if (s.endsWith("~>")) {
                s = s.substring(0, s.length() - "~>".length());
            }

            char[] chars = s.toCharArray();
            ByteArrayOutputStream out_stream = new ByteArrayOutputStream();
            int count = 0;
            boolean process_char = false;

            int i;
            for(i = 0; i < s.length(); ++i) {
                System.out.println("Tuple: " + this.tuple);
                switch(chars[i]) {
                    case '\u0000':
                    case '\b':
                    case '\t':
                    case '\n':
                    case '\f':
                    case '\r':
                        process_char = false;
                        break;
                    case 'z':
                        if (count != 0) {
                            throw new XAscii85DecodingException("The character 'z' is invalid inside an ASCII85 block.");
                        }

                        this.decoded_block[0] = 0;
                        this.decoded_block[1] = 0;
                        this.decoded_block[2] = 0;
                        this.decoded_block[3] = 0;
                        out_stream.write(this.decoded_block, 0, this.decoded_block.length);
                        process_char = false;
                        break;
                    default:
                        if (chars[i] < '!' || chars[i] > 'u') {
                            throw new XAscii85DecodingException("Bad character '" + chars[i] + "' found. ASCII85 only allows characters '!' to 'u'.");
                        }

                        process_char = true;
                }

                if (process_char) {
                    this.tuple += (long)((chars[i] - 33) * pow85[count]);
                    ++count;
                    if (count == this.encoded_block.length) {
                        this.decodeBlock();
                        out_stream.write(this.decoded_block, 0, this.decoded_block.length);
                        this.tuple = 0L;
                        count = 0;
                    }
                }
            }

            if (count != 0) {
                if (count == 1) {
                    throw new XAscii85DecodingException("The last block of ASCII85 data cannot be a single byte.");
                }

                --count;
                this.tuple += (long)pow85[count];
                this.decodeBlock(count);

                for(i = 0; i < count; ++i) {
                    out_stream.write(this.decoded_block[i]);
                }
            }

            return out_stream.toByteArray();
        }
    }

    private void decodeBlock() {
        this.decodeBlock(this.decoded_block.length);
    }

    private void decodeBlock(int bytes) {
        for(int i = 0; i < bytes; ++i) {
            this.decoded_block[i] = (byte)((int)(this.tuple >> 24 - i * 8));
        }

    }

    public String encode(byte[] ba) {
        int array_length = ba.length;
        int encode_length = array_length * (this.encoded_block.length / this.decoded_block.length);
        StringBuffer buff = new StringBuffer(encode_length);
        if (this.enforce_marks) {
            this.appendString(buff, "<~");
        }

        this.line_pos = 0;
        int count = 0;
        this.tuple = 0L;

        for(int i = 0; i < array_length; ++i) {
            if (count >= this.decoded_block.length - 1) {
                this.tuple |= (long)ba[i] & 255L;
                if (this.tuple == 0L) {
                    this.appendChar(buff, 'z');
                } else {
                    this.encodeBlock(buff);
                }

                this.tuple = 0L;
                count = 0;
            } else {
                if (count == 0) {
                    this.tuple |= (long)(ba[i] << 24) & 4278190080L;
                } else if (count == 1) {
                    this.tuple |= (long)(ba[i] << 16) & 16711680L;
                } else if (count == 2) {
                    this.tuple |= (long)(ba[i] << 8) & 65280L;
                }

                ++count;
            }
        }

        if (count > 0) {
            this.encodeBlock(count + 1, buff);
        }

        if (this.enforce_marks) {
            this.appendString(buff, "~>");
        }

        return buff.toString();
    }

    private void encodeBlock(int count, StringBuffer buff) {
        int i;
        for(i = this.encoded_block.length - 1; i >= 0; --i) {
            this.encoded_block[i] = (byte)((int)(this.tuple % 85L + 33L));
            this.tuple /= 85L;
        }

        for(i = 0; i < count; ++i) {
            char c = (char)this.encoded_block[i];
            this.appendChar(buff, c);
        }

    }

    private void encodeBlock(StringBuffer buff) {
        this.encodeBlock(this.encoded_block.length, buff);
    }
}
