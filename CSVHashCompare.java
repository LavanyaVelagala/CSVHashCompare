package leetcode;

import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;

public class CSVHashCompare {

	public static void main(String[] args) throws Exception {
		// File paths
		Path previousFile = Paths.get("C:\\Users\\nagar\\Desktop\\Code\\previousfile.csv"); // old file
		Path newFile = Paths.get("C:\\Users\\nagar\\Desktop\\Code\\newfile.csv"); // new incoming file
		Path masterFile = Paths.get("C:\\Users\\nagar\\Desktop\\Code\\masterfile.csv"); // cumulative file

		// Load hashes of previous file
		Set<String> existingHashes = loadHashes(previousFile);

		// Read new file and filter unique rows
		List<String> uniqueRows = filterUniqueRows(newFile, existingHashes);

		// Append unique rows to master file
		appendToMasterFile(masterFile, uniqueRows);
	}

	// Load hashes from previous file
	private static Set<String> loadHashes(Path file) throws Exception {
		Set<String> hashes = new HashSet<>();
		if (!Files.exists(file))
			return hashes;

		try (BufferedReader br = Files.newBufferedReader(file)) {
			String line;
			boolean firstLine = true;

			while ((line = br.readLine()) != null) {
				if (firstLine) {
					firstLine = false;
					continue;
				}
				String hash = computeRowHash(line);
				hashes.add(hash);
			}
		}
		return hashes;
	}

	// Filter new rows using hashing
	private static List<String> filterUniqueRows(Path newFile, Set<String> existingHashes) throws Exception {
		List<String> uniqueRows = new ArrayList<>();
		try (BufferedReader br = Files.newBufferedReader(newFile)) {
			String line;
			boolean firstLine = true;

			while ((line = br.readLine()) != null) {
				if (firstLine) {
					firstLine = false;
					continue;
				}

				String hash = computeRowHash(line);

				if (!existingHashes.contains(hash)) {
					existingHashes.add(hash);
					uniqueRows.add(line);
				} else {

				}
			}
		}
		return uniqueRows;
	}

	// Compute SHA-256 hash for a row
	private static String computeRowHash(String csvLine) throws Exception {
		String[] cols = csvLine.split("\\|");
		String key = cols[0] + "|" + cols[1] + "|" + cols[2] + "|" + cols[3] + "|" + cols[6] + "|" + cols[7];

		MessageDigest md = MessageDigest.getInstance("SHA-256");
		byte[] digest = md.digest(key.getBytes("UTF-8"));

		StringBuilder hex = new StringBuilder();
		for (byte b : digest)
			hex.append(String.format("%02x", b));
		return hex.toString();
	}

	// Append unique rows to master file
	// ========================================
	private static void appendToMasterFile(Path masterFile, List<String> rows) throws Exception {
		boolean fileExists = Files.exists(masterFile);
		try (BufferedWriter bw = Files.newBufferedWriter(masterFile, StandardOpenOption.CREATE,
				StandardOpenOption.APPEND)) {
			if (!fileExists && !rows.isEmpty()) {
				bw.write("EMAIL|COURSEID|CLASSID|ACCOUNTID|CREATEDATE|UPDATEDDATE|EMPLOYEEID|STATUS");
				bw.newLine();
			}

			for (String row : rows) {
				bw.write(row);
				bw.newLine();
			}
		}
	}
}
