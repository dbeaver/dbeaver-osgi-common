/*
 * DBeaver - Universal Database Manager
 * Copyright (C) 2010-2026 DBeaver Corp and others
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.dbeaver.osgi.dependency.processing.util;

import com.dbeaver.osgi.dependency.processing.PathsManager;
import com.dbeaver.osgi.dependency.processing.p2.P2BundleLookupCache;
import com.dbeaver.osgi.dependency.processing.p2.RemoteP2Feature;
import com.dbeaver.osgi.dependency.processing.p2.repository.RemoteP2BundleInfo;
import com.dbeaver.osgi.dependency.processing.p2.repository.RemoteP2Repository;
import org.jkiss.code.NotNull;
import org.jkiss.utils.Pair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class BundleVersionSelectionTest {
    private static final String BUNDLE_NAME = "org.eclipse.ui.themes";
    private static final String OLDER_VERSION = "1.3.100.v20261009-0603";
    private static final String NEWER_VERSION = "1.3.100.v20261116-1541";

    @TempDir
    Path tempDir;

    private RemoteP2Repository repository;

    @BeforeEach
    void initializePaths() throws IOException {
        Properties settings = new Properties();
        settings.setProperty("workspaceName", "workspace");
        settings.setProperty("featuresPaths", "");
        settings.setProperty("bundlesPaths", "");
        settings.setProperty("productsPaths", "");
        PathsManager.INSTANCE.init(settings, tempDir, tempDir.resolve("dependencies"));
        repository = new RemoteP2Repository(tempDir.resolve("repository").toUri().toURL());
    }

    @Test
    void selectsLatestRemoteBundleRegardlessOfIndexOrder() {
        RemoteP2BundleInfo older = bundle(OLDER_VERSION);
        RemoteP2BundleInfo newer = bundle(NEWER_VERSION);
        for (boolean olderFirst : new boolean[] {true, false}) {
            P2BundleLookupCache cache = new P2BundleLookupCache();
            cache.addRemoteBundle(olderFirst ? older : newer);
            cache.addRemoteBundle(olderFirst ? newer : older);

            assertSame(newer, BundleUtils.getMaxVersionRemoteBundle(new Pair<>(BUNDLE_NAME, null), cache).orElseThrow());
        }
        assertTrue(BundleUtils.isRemoteBundleVersionGreater(newer, older));
        assertFalse(BundleUtils.isRemoteBundleVersionGreater(older, newer));
    }

    @Test
    void selectsLatestRemoteFeature() {
        RemoteP2Feature older = new RemoteP2Feature(BUNDLE_NAME, OLDER_VERSION, repository);
        RemoteP2Feature newer = new RemoteP2Feature(BUNDLE_NAME, NEWER_VERSION, repository);
        P2BundleLookupCache cache = new P2BundleLookupCache();
        cache.addRemoteFeature(older);
        cache.addRemoteFeature(newer);

        assertSame(newer, BundleUtils.getMaxVersionRemoteFeature(BUNDLE_NAME, cache).orElseThrow());
        assertTrue(BundleUtils.isRemoteFeatureVersionGreater(newer, new Version(OLDER_VERSION)));
    }

    @Test
    void selectsLatestInstalledBundleBuild() throws IOException {
        Path plugins = PathsManager.INSTANCE.getEclipsePluginsPath();
        Files.createFile(plugins.resolve(BUNDLE_NAME + "_" + OLDER_VERSION + ".jar"));
        Path newer = Files.createFile(plugins.resolve(BUNDLE_NAME + "_" + NEWER_VERSION + ".jar"));

        assertEquals(newer.toFile(), FileUtils.findFirstChildByPackageName(plugins, BUNDLE_NAME));
    }

    @NotNull
    private RemoteP2BundleInfo bundle(@NotNull String version) {
        return new RemoteP2BundleInfo.RemoteBundleInfoBuilder()
            .repositoryURL(repository)
            .bundleName(BUNDLE_NAME)
            .version(version)
            .build();
    }
}
