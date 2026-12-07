package org.cryptomator.webdav.core.servlet;

import org.apache.jackrabbit.webdav.io.OutputContext;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Optional;

public class DavFileTest {

	private static final String CONTENT = "hello world";

	@TempDir
	Path tmpDir;

	private DavFile file;
	private OutputContext outputContext;

	@BeforeEach
	public void setup() throws IOException {
		Path path = Files.writeString(tmpDir.resolve("file.txt"), CONTENT);
		BasicFileAttributes attr = Files.readAttributes(path, BasicFileAttributes.class);
		file = new DavFile(null, null, null, path, Optional.of(attr), null);
		outputContext = Mockito.mock(OutputContext.class);
	}

	@Test
	public void testSpoolWithStreamSetsHeadersAndWritesContent() throws IOException {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		Mockito.doReturn(true).when(outputContext).hasStream();
		Mockito.doReturn(out).when(outputContext).getOutputStream();

		file.spool(outputContext);

		verifyHeaders();
		Assertions.assertEquals(CONTENT, out.toString());
	}

	@Test
	public void testSpoolWithoutStreamSetsHeaders() throws IOException {
		Mockito.doReturn(false).when(outputContext).hasStream();

		file.spool(outputContext);

		verifyHeaders();
		Mockito.verify(outputContext, Mockito.never()).getOutputStream();
	}

	private void verifyHeaders() {
		Mockito.verify(outputContext).setContentType(DavFile.CONTENT_TYPE_VALUE);
		Mockito.verify(outputContext).setProperty(DavFile.CONTENT_DISPOSITION_HEADER, DavFile.CONTENT_DISPOSITION_VALUE);
		Mockito.verify(outputContext).setProperty(DavFile.X_CONTENT_TYPE_OPTIONS_HEADER, DavFile.X_CONTENT_TYPE_OPTIONS_VALUE);
		Mockito.verify(outputContext).setContentLength(CONTENT.length());
	}

}
