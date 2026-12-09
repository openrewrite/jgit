/*
 * Copyright (C) 2026, OpenRewrite and others
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Distribution License v. 1.0 which is available at
 * https://www.eclipse.org/org/documents/edl-v10.php.
 *
 * SPDX-License-Identifier: BSD-3-Clause
 */
package org.openrewrite.jgit.api;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.openrewrite.jgit.lib.StoredConfig;
import org.openrewrite.jgit.revwalk.RevCommit;

import java.io.File;

import static org.assertj.core.api.Assertions.assertThat;

class CommitCommandTest {

	@TempDir
	File dir;

	@Test
	void commitsUnsignedWhenFormatIsSsh() throws Exception {
		try (Git git = Git.init().setDirectory(dir).call()) {
			StoredConfig config = git.getRepository().getConfig();
			config.setString("gpg", null, "format", "ssh");
			config.setBoolean("commit", null, "gpgsign", true);
			config.save();

			RevCommit commit = git.commit().setMessage("unsigned")
					.setAllowEmpty(true).setSign(false).call();

			assertThat(commit.getRawGpgSignature()).isNull();
		}
	}
}
