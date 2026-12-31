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
package com.dbeaver.osgi.dependency.processing.resolvers;

import com.dbeaver.osgi.dependency.processing.util.Version;
import com.dbeaver.osgi.dependency.processing.util.VersionRange;
import org.jkiss.utils.Pair;
import org.junit.jupiter.api.Test;

import java.util.jar.Attributes;

import static org.junit.jupiter.api.Assertions.*;

class ManifestParserTest {
    @Test
    void parseFragmentHostParsesBundleVersionRange() {
        Attributes attributes = new Attributes();
        attributes.putValue("Fragment-Host", "org.eclipse.core.runtime;bundle-version=\"[3.10.0,4.0.0)\"");

        Pair<String, VersionRange> host = ManifestParser.parseFragmentHost(attributes);

        assertNotNull(host);
        assertEquals("org.eclipse.core.runtime", host.getFirst());
        assertNotNull(host.getSecond());
        assertFalse(host.getSecond().versionIsSuitable(new Version("3.9.0")));
        assertTrue(host.getSecond().versionIsSuitable(new Version("3.10.0")));
        assertFalse(host.getSecond().versionIsSuitable(new Version("4.0.0")));
    }

    @Test
    void parseFragmentHostParsesBundleVersionWithTrailingDirective() {
        Attributes attributes = new Attributes();
        attributes.putValue("Fragment-Host", "org.eclipse.osgi;bundle-version=\"3.18.0\";extension:=framework");

        Pair<String, VersionRange> host = ManifestParser.parseFragmentHost(attributes);

        assertNotNull(host);
        assertEquals("org.eclipse.osgi", host.getFirst());
        assertNotNull(host.getSecond());
        assertFalse(host.getSecond().versionIsSuitable(new Version("3.17.0")));
        assertTrue(host.getSecond().versionIsSuitable(new Version("3.18.0")));
    }

    @Test
    void parseFragmentHostWithoutVersionReturnsNullRange() {
        Attributes attributes = new Attributes();
        attributes.putValue("Fragment-Host", "org.eclipse.core.runtime");

        Pair<String, VersionRange> host = ManifestParser.parseFragmentHost(attributes);

        assertNotNull(host);
        assertEquals("org.eclipse.core.runtime", host.getFirst());
        assertNull(host.getSecond());
    }

    @Test
    void parseFragmentHostReturnsNullWhenHeaderAbsent() {
        assertNull(ManifestParser.parseFragmentHost(new Attributes()));
    }
}
