package com.finexcore.fcls.usc.utils;

import org.springframework.stereotype.Component;

@Component
public class UniqueIDGenerator {

	//private static final int ID1_LENGTH = 3;
	//private static final int ID2_LENGTH = 3;
	private static final int ID3_LENGTH = 8;
	//private static final int FUTURE_USE_LENGTH = 6;
	private static final int CHECKSUM_LENGTH = 5;

	public static String generateID(String BOCode, String BECode) {
		// Generate the individual parts
		String id1 = BOCode;
		String id2 = BECode;
		String id3 = generateRandomAlphanumeric(ID3_LENGTH);
		String futureUse = "000000";

		// Concatenate the parts
		String partialID = id1 + id2 + id3 + futureUse;

		// Calculate checksum
		String checksum = calculateChecksum(partialID);

		// Combine partial ID and checksum
		String completeID = partialID + checksum;

		return completeID;
	}

	/**
	 * @Description Function generates 8 character alphanumeric ID
	 * @return String
	 **/
	public String generateID() {
		/**** LOCAL VARIABLES ****/
		int intPref = 2;
		int intSuf = 6;
		String strPref = "";
		String strSuf = "";
		String strRid = "";
		UniqueIDGenerator classObj = new UniqueIDGenerator();

		// Get and display the alphanumeric string
		strPref = classObj.getPrefString(intPref);
		strSuf = classObj.getBodyString(intSuf);

		// log.info(strPref + " and " + strSuf);
		strRid = strPref + strSuf;

		return strRid;
	}

	/**
	 * @Description Function generates alphanumeric prefix of ID
	 * @param int n
	 * @return String
	 **/
	public String getPrefString(int n) {

		// chose a Character random from this String
		String strAlphaNumericString = "!#$()*+-.0123456789:;=?@ABCDEFGHIJKLMNOPQRSTUVWXYZ";

		StringBuilder sb = new StringBuilder(n); // create StringBuffer of size 'n'

		for (int i = 0; i < n; i++) {

			// generate a random number (index) between 0 to AlphaNumericString variable
			// length
			int intIndex = (int) (strAlphaNumericString.length() * Math.random());

			// append Character at index to sb
			sb.append(strAlphaNumericString.charAt(intIndex));
		}

		return sb.toString();
	}

	/**
	 * @Description Function generates alphanumeric body of ID
	 * @param int n
	 * @return String
	 **/
	public String getBodyString(int n) {

		// chose a Character random from this String
		String strAlphaNumericString = "!#$()*+-./0123456789:;=?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[]_{}";

		// create StringBuffer size of AlphaNumericString
		StringBuilder sb = new StringBuilder(n);

		for (int i = 0; i < n; i++) {

			// generate a random number (index) between 0 to AlphaNumericString variable length
			int intIndex = (int) (strAlphaNumericString.length() * Math.random());

			// append Character at index to sb
			sb.append(strAlphaNumericString.charAt(intIndex));
		}

		return sb.toString();
	}

	private static String generateRandomAlphanumeric(int length) {
		String characters = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < length; i++) {
			int index = (int) (Math.random() * characters.length());
			sb.append(characters.charAt(index));
		}
		return sb.toString();
	}

	private static String calculateChecksum(String input) {

		int sum = 0;
		for (char c : input.toCharArray()) {
			sum += c;
		}

		// Convert the sum to a 5-digit string, padding with '0's if needed
		String checksum = padWithZeros(Integer.toString(sum), CHECKSUM_LENGTH);

		return checksum;
	}

	private static String padWithZeros(String input, int length) {
		return String.format("%-" + length + "s", input).replace(' ', '0');
	}
}