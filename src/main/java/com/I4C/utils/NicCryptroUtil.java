package com.I4C.utils;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class NicCryptroUtil {

//	private static final Logger log = LoggerFactory.getLogger(NicCryptroUtil.class);

	public String encryptWithKey(String plainText, String hexKey) {
		// log.debug("Encrypting plaintext...");
		try {
			// Convert hex key to bytes
			byte[] keyBytes = hexStringToByteArray(hexKey);
			SecretKeySpec keySpec = new SecretKeySpec(keyBytes, "AES");

			// Generate random IV
			byte[] iv = new byte[16];
			SecureRandom random = new SecureRandom();
			random.nextBytes(iv);
			IvParameterSpec ivSpec = new IvParameterSpec(iv);

			// Configure Cipher
			Cipher cipher;

			cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");

			cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);

			// Encrypt
			byte[] plainBytes = plainText.getBytes("UTF-8");
			byte[] cipherBytes = cipher.doFinal(plainBytes);

			// Combine IV + ciphertext
			byte[] finalEncrypted = new byte[iv.length + cipherBytes.length];
			System.arraycopy(iv, 0, finalEncrypted, 0, iv.length);
			System.arraycopy(cipherBytes, 0, finalEncrypted, iv.length, cipherBytes.length);

			// Encode to Base64
			String result = Base64.getEncoder().encodeToString(finalEncrypted);
			// log.info("Encryption successful.");
			return result;
		} catch (Exception e) {

			e.printStackTrace();
			throw new RuntimeException("failed t encrypting content");
		}
	}

	public String decryptWithKey(String base64CipherText, String hexKey) {
		// log.debug("Decrypting ciphertext...");
		try {
			// Convert hex key to bytes
			byte[] keyBytes = hexStringToByteArray(hexKey);
			SecretKeySpec keySpec = new SecretKeySpec(keyBytes, "AES");

			// Decode Base64
			byte[] allBytes = Base64.getDecoder().decode(base64CipherText);

			// Extract IV
			byte[] iv = new byte[16];
			System.arraycopy(allBytes, 0, iv, 0, 16);
			IvParameterSpec ivSpec = new IvParameterSpec(iv);

			// Extract ciphertext
			byte[] cipherBytes = new byte[allBytes.length - 16];
			System.arraycopy(allBytes, 16, cipherBytes, 0, cipherBytes.length);

			// Configure Cipher
			Cipher cipher;

			cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");

			cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);

			// Decrypt
			byte[] plainBytes = cipher.doFinal(cipherBytes);
			String result = new String(plainBytes, "UTF-8");
			// log.info("Decryption successful.");
			return result;
		} catch (Exception e) {
			e.printStackTrace();
			throw new RuntimeException("failed at decrypting the content");
		}
	}

	// Utility method for hex string → byte[]
	private static byte[] hexStringToByteArray(String s) {
		int len = s.length();
		byte[] data = new byte[len / 2];
		for (int i = 0; i < len; i += 2) {
			data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4) + Character.digit(s.charAt(i + 1), 16));
		}
		return data;
	}
}
