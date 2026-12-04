/*******************************************************************************
 * Copyright (c) 2016 Sebastian Stenzel and others.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the accompanying LICENSE.txt.
 *
 * Contributors:
 *     Sebastian Stenzel - initial API and implementation
 *******************************************************************************/
package org.cryptomator.webdav.core.servlet;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Arrays;
import java.util.stream.Stream;

class CopyingFileVisitor extends SimpleFileVisitor<Path> {

	private static final Logger LOG = LoggerFactory.getLogger(CopyingFileVisitor.class);

	private final Path srcDir;
	private final Path dstDir;
	private final CopyOption[] options;

	public CopyingFileVisitor(Path srcDir, Path dstDir, CopyOption... options) {
		this.srcDir = srcDir;
		this.dstDir = dstDir;
		// symbolic links are copied as links, not their targets
		this.options = Stream.concat(Arrays.stream(options), Stream.of(LinkOption.NOFOLLOW_LINKS)).toArray(CopyOption[]::new);
	}

	@Override
	public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attrs) throws IOException {
		Path relativePath = srcDir.relativize(dir);
		Path resolvedPath = dstDir.resolve(relativePath);
		Files.copy(dir, resolvedPath, options);
		return FileVisitResult.CONTINUE;
	}

	@Override
	public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
		Path relativePath = srcDir.relativize(file);
		Path resolvedPath = dstDir.resolve(relativePath);
		try {
			Files.copy(file, resolvedPath, options);
		} catch (IOException e) {
			if (attrs.isRegularFile()) {
				throw e;
			}
			// symbolic links and other special files don't show up in folder listings, so failing to copy them doesn't fail the whole copy
			LOG.warn("Failed to copy unsupported node {}: {}", file, e.toString());
		}
		return FileVisitResult.CONTINUE;
	}

}
