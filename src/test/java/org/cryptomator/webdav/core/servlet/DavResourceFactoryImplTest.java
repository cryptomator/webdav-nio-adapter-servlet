package org.cryptomator.webdav.core.servlet;

import org.apache.jackrabbit.webdav.DavException;
import org.apache.jackrabbit.webdav.DavResource;
import org.apache.jackrabbit.webdav.DavServletResponse;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class DavResourceFactoryImplTest {

	private final DavLocatorFactoryImpl locatorFactory = new DavLocatorFactoryImpl();

	@TempDir
	Path tmpDir;

	private Path root;
	private Path outside;
	private DavResourceFactoryImpl factory;

	@BeforeEach
	public void setup() throws IOException {
		root = Files.createDirectory(tmpDir.resolve("root"));
		outside = Files.createDirectory(tmpDir.resolve("outside"));
		Files.createDirectory(root.resolve("dir"));
		Files.writeString(root.resolve("dir/file.txt"), "inside");
		Files.writeString(outside.resolve("file.txt"), "outside");
		factory = new DavResourceFactoryImpl(root::resolve);
	}

	private DavLocatorImpl locator(String resourcePath) {
		return locatorFactory.createResourceLocator("http://localhost/", null, resourcePath);
	}

	@ParameterizedTest
	@ValueSource(strings = {"", "dir/file.txt"})
	public void testPathWithinRootIsResolved(String resourcePath) throws DavException {
		DavResource resource = factory.createResource(locator(resourcePath), null);

		Assertions.assertTrue(resource.exists());
	}

	@ParameterizedTest
	@ValueSource(strings = {"dir/../dir/file.txt", "dir/./file.txt"})
	public void testDotSegmentsAreRejected(String resourcePath) {
		DavLocatorImpl locator = locator(resourcePath);

		DavException e = Assertions.assertThrows(DavException.class, () -> factory.createResource(locator, null));
		Assertions.assertEquals(DavServletResponse.SC_NOT_FOUND, e.getErrorCode());
	}

	@Test
	public void testEmptyRootContainsResolvedPaths() {
		Path emptyRoot = Path.of("");

		Assertions.assertTrue(DavResourceFactoryImpl.isWithinRoot(emptyRoot, emptyRoot.resolve("dir/file.txt")));
	}

	// e.g. an absolute Windows path like "C:\outside\file.txt", which root.resolve() returns as is
	@Test
	public void testPathResolvedOutsideRootIsRejected() {
		DavResourceFactoryImpl escapingFactory = new DavResourceFactoryImpl(url -> url.equals("escape") ? outside.resolve("file.txt") : root.resolve(url));
		DavLocatorImpl locator = locator("escape");

		DavException e = Assertions.assertThrows(DavException.class, () -> escapingFactory.createResource(locator, null));
		Assertions.assertEquals(DavServletResponse.SC_NOT_FOUND, e.getErrorCode());
	}

}
