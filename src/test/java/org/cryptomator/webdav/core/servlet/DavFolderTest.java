package org.cryptomator.webdav.core.servlet;

import org.apache.jackrabbit.webdav.DavException;
import org.apache.jackrabbit.webdav.DavServletResponse;
import org.apache.jackrabbit.webdav.property.DavPropertyName;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class DavFolderTest {

	@TempDir
	Path tmpDir;

	private static DavFolder folder(Path path) {
		return new DavFolder(null, null, null, path, Optional.empty(), null);
	}

	@Test
	public void testGetPropertyNamesIncludesQuotaProperties() {
		DavFolder folder = folder(tmpDir);

		List<DavPropertyName> names = Arrays.asList(folder.getPropertyNames());

		Assertions.assertTrue(names.contains(DavPropertyName.RESOURCETYPE));
		Assertions.assertTrue(names.contains(DavPropertyName.create("quota-available-bytes")));
		Assertions.assertTrue(names.contains(DavPropertyName.create("quota-used-bytes")));
	}

	@Test
	public void testRemoveMemberDeletesRecursively() throws IOException, DavException {
		Path dir = tmpDir.resolve("dir");
		Files.createDirectories(dir.resolve("sub"));
		Files.writeString(dir.resolve("file.txt"), "foo");
		Files.writeString(dir.resolve("sub/file.txt"), "bar");

		folder(tmpDir).removeMemberInternal(folder(dir));

		Assertions.assertTrue(Files.notExists(dir));
	}

	@Test
	public void testRemoveMemberDoesNotFollowSymlinks() throws IOException, DavException {
		Path outside = Files.createDirectory(tmpDir.resolve("outside"));
		Path outsideFile = Files.writeString(outside.resolve("file.txt"), "foo");
		Path dir = Files.createDirectory(tmpDir.resolve("dir"));
		SymlinkTestUtil.createSymlinkOrSkip(dir.resolve("link"), outside);

		folder(tmpDir).removeMemberInternal(folder(dir));

		Assertions.assertTrue(Files.notExists(dir));
		Assertions.assertTrue(Files.exists(outsideFile));
	}

	@Test
	public void testRemoveNonExistingMember() {
		DavFolder parent = folder(tmpDir);
		DavFolder member = folder(tmpDir.resolve("missing"));

		DavException e = Assertions.assertThrows(DavException.class, () -> parent.removeMemberInternal(member));
		Assertions.assertEquals(DavServletResponse.SC_NOT_FOUND, e.getErrorCode());
	}

}
