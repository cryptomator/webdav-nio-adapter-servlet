package org.cryptomator.webdav.core.servlet;

import org.junit.jupiter.api.Assumptions;

import java.io.IOException;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.Path;

final class SymlinkTestUtil {

	private SymlinkTestUtil() {
	}

	// skips the calling test if the platform doesn't permit creating symbolic links (e.g. Windows without Developer Mode)
	static Path createSymlinkOrSkip(Path link, Path target) throws IOException {
		try {
			return Files.createSymbolicLink(link, target);
		} catch (UnsupportedOperationException | FileSystemException e) {
			return Assumptions.abort("Creating symbolic links not permitted: " + e.getMessage());
		}
	}

}
