package org.cryptomator.webdav.core.servlet;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;

import static org.cryptomator.webdav.core.servlet.SymlinkTestUtil.createSymlinkOrSkip;

public class CopyingFileVisitorTest {

	@TempDir
	Path tmpDir;

	private Path src;
	private Path dst;

	@BeforeEach
	public void setup() throws IOException {
		src = Files.createDirectory(tmpDir.resolve("src"));
		dst = tmpDir.resolve("dst");
	}

	private static BasicFileAttributes attrs(Path path) throws IOException {
		return Files.readAttributes(path, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
	}

	// TODO run on all OSs once the JDK used for building contains JDK-8389829 (copying a symbolic link fails on Windows in Developer Mode)
	@Test
	@EnabledOnOs(OS.LINUX)
	public void testCopyKeepsSymlinksAsLinks() throws IOException {
		Path target = Files.writeString(tmpDir.resolve("target.txt"), "foo");
		createSymlinkOrSkip(src.resolve("link"), target);

		Files.walkFileTree(src, new CopyingFileVisitor(src, dst));

		Assertions.assertTrue(Files.isSymbolicLink(dst.resolve("link")));
		Assertions.assertEquals(target, Files.readSymbolicLink(dst.resolve("link")));
	}

	// dst doesn't exist in the following tests, so copying into it fails

	@Test
	public void testFailingSymlinkIsIgnored() throws IOException {
		Path link = createSymlinkOrSkip(src.resolve("link"), tmpDir.resolve("target.txt"));
		CopyingFileVisitor visitor = new CopyingFileVisitor(src, dst);

		FileVisitResult result = visitor.visitFile(link, attrs(link));

		Assertions.assertEquals(FileVisitResult.CONTINUE, result);
	}

	@Test
	public void testFailingRegularFileIsRethrown() throws IOException {
		Path file = Files.writeString(src.resolve("file.txt"), "foo");
		BasicFileAttributes fileAttrs = attrs(file);
		CopyingFileVisitor visitor = new CopyingFileVisitor(src, dst);

		Assertions.assertThrows(NoSuchFileException.class, () -> visitor.visitFile(file, fileAttrs));
	}

}
