// From Too Cruel Pixel Dungeon: Trials by juh9870 (GPLv3), based on Shattered Pixel Dungeon.
// Base58 as the fork uses it for its share codes (tcpd/utils/Base58.kt, taken there from KBase58, MIT, which is
// based on the bitcoinj implementation), and the fork's bit packing (tcpd/utils/PoorMansBitSet.kt).
package com.shatteredpixel.shatteredpixeldungeon.hacks.packs.toocruel.util;

import java.util.Arrays;

public final class Base58 {

	private static final String ALPHABET = "123456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz";
	private static final char ENCODED_ZERO = '1';
	private static final int[] INDEXES = new int[128];
	static {
		Arrays.fill(INDEXES, -1);
		for (int i = 0; i < ALPHABET.length(); i++) INDEXES[ALPHABET.charAt(i)] = i;
	}

	private Base58(){}

	public static String encode(byte[] data){
		if (data.length == 0) return "";
		byte[] input = Arrays.copyOf(data, data.length);
		int zeros = 0;
		while (zeros < input.length && input[zeros] == 0) ++zeros;
		char[] encoded = new char[input.length * 2];
		int outputStart = encoded.length;
		for (int inputStart = zeros; inputStart < input.length; ){
			encoded[--outputStart] = ALPHABET.charAt(divmod(input, inputStart, 256, 58));
			if (input[inputStart] == 0) ++inputStart;
		}
		while (outputStart < encoded.length && encoded[outputStart] == ENCODED_ZERO) ++outputStart;
		while (--zeros >= 0) encoded[--outputStart] = ENCODED_ZERO;
		return new String(encoded, outputStart, encoded.length - outputStart);
	}

	public static byte[] decode(String s){
		if (s.isEmpty()) return new byte[0];
		byte[] input58 = new byte[s.length()];
		for (int i = 0; i < s.length(); i++){
			char c = s.charAt(i);
			int digit = c < 128 ? INDEXES[c] : -1;
			if (digit < 0) throw new NumberFormatException("Illegal character " + c + " at position " + i);
			input58[i] = (byte) digit;
		}
		int zeros = 0;
		while (zeros < input58.length && input58[zeros] == 0) ++zeros;
		byte[] decoded = new byte[s.length()];
		int outputStart = decoded.length;
		for (int inputStart = zeros; inputStart < input58.length; ){
			decoded[--outputStart] = (byte) divmod(input58, inputStart, 58, 256);
			if (input58[inputStart] == 0) ++inputStart;
		}
		while (outputStart < decoded.length && decoded[outputStart] == 0) ++outputStart;
		return Arrays.copyOfRange(decoded, outputStart - zeros, decoded.length);
	}

	//long division of a number given as digits in base, in place; returns the remainder
	private static int divmod(byte[] number, int firstDigit, int base, int divisor){
		int remainder = 0;
		for (int i = firstDigit; i < number.length; i++){
			int digit = number[i] & 0xFF;
			int temp = remainder * base + digit;
			number[i] = (byte) (temp / divisor);
			remainder = temp % divisor;
		}
		return remainder;
	}

	// ------------------------------------------------------------------ the fork's share code

	//bits packed most significant bit first, trailing zero bytes dropped; all off is the empty string
	public static String encodeBits(boolean[] bits){
		byte[] bytes = new byte[(bits.length + 7) / 8];
		for (int i = 0; i < bits.length; i++) if (bits[i]) bytes[i / 8] |= (byte) (0x80 >> (i % 8));
		int end = bytes.length;
		while (end > 0 && bytes[end - 1] == 0) end--;
		//the fork keeps an all-zero array whole (and then returns "")
		String encoded = encode(end == 0 ? bytes : Arrays.copyOf(bytes, end));
		for (int i = 0; i < encoded.length(); i++) if (encoded.charAt(i) != ENCODED_ZERO) return encoded;
		return "";
	}

	//the bits of a share code, padded or cut to length; throws NumberFormatException for a bad code
	public static boolean[] decodeBits(String code, int length){
		byte[] bytes = decode(code.trim());
		boolean[] out = new boolean[length];
		for (int i = 0; i < bytes.length * 8 && i < length; i++){
			out[i] = (bytes[i / 8] & (0x80 >> (i % 8))) != 0;
		}
		return out;
	}
}
