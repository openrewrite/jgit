/*
 * Copyright (C) 2026, OpenRewrite and others
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Distribution License v. 1.0 which is available at
 * https://www.eclipse.org/org/documents/edl-v10.php.
 *
 * SPDX-License-Identifier: BSD-3-Clause
 */
package org.openrewrite.jgit.lib;

import org.junit.jupiter.api.Test;
import org.openrewrite.jgit.errors.ConfigInvalidException;
import org.openrewrite.jgit.lib.GpgConfig.GpgFormat;

import static org.assertj.core.api.Assertions.assertThat;

class GpgConfigTest {

	private static GpgConfig gpgConfig(String text)
			throws ConfigInvalidException {
		Config config = new Config();
		config.fromText(text);
		return new GpgConfig(config);
	}

	@Test
	void sshFormat() throws Exception {
		assertThat(gpgConfig("[gpg]\n\tformat = ssh\n").getKeyFormat())
				.isEqualTo(GpgFormat.SSH);
	}

	@Test
	void sshProgramComesFromItsOwnSubsection() throws Exception {
		GpgConfig config = gpgConfig("[gpg]\n\tformat = ssh\n"
				+ "\tprogram = /usr/bin/gpg\n"
				+ "[gpg \"ssh\"]\n\tprogram = /opt/bin/ssh-keygen\n");
		assertThat(config.getProgram()).isEqualTo("/opt/bin/ssh-keygen");
	}

	@Test
	void gpgProgramIsNotUsedForSsh() throws Exception {
		GpgConfig config = gpgConfig(
				"[gpg]\n\tformat = ssh\n\tprogram = /usr/bin/gpg\n");
		assertThat(config.getProgram()).isNull();
	}

	@Test
	void gpgProgramStillAppliesToOpenPgp() throws Exception {
		GpgConfig config = gpgConfig("[gpg]\n\tprogram = /usr/bin/gpg\n");
		assertThat(config.getProgram()).isEqualTo("/usr/bin/gpg");
	}

	@Test
	void sshDefaultKeyCommand() throws Exception {
		GpgConfig config = gpgConfig(
				"[gpg \"ssh\"]\n\tdefaultKeyCommand = ssh-add -L\n");
		assertThat(config.getSshDefaultKeyCommand()).isEqualTo("ssh-add -L");
	}
}
