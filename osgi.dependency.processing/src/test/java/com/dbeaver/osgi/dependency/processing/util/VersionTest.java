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

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.*;

class VersionTest {
    @Test
    void newerEclipseBuildsSortAfterInstalledBuilds() {
        String[][] builds = {
            {"0.18.200.v20261109-1757", "0.18.200.v20261117-1210"},
            {"2.44.0.v20260909-1318", "2.44.0.v20261120-1128"},
            {"1.5.1100.v20261023-0643", "1.5.1100.v20261114-0556"},
            {"3.32.0.v20261112-1407", "3.32.0.v20261121-1804"},
            {"4.42.0.v20261112-2300", "4.42.0.v20261125-2300"},
            {"3.136.0.v20261112-0911", "3.136.0.v20261118-0924"},
            {"1.3.100.v20261009-0603", "1.3.100.v20261116-1541"}
        };
        for (String[] build : builds) {
            Version installed = new Version(build[0]);
            Version available = new Version(build[1]);
            assertTrue(available.compareTo(installed) > 0, build[1] + " must upgrade " + build[0]);
            assertTrue(installed.compareTo(available) < 0);
        }
    }

    @Test
    void numericComponentsTakePrecedenceOverQualifier() {
        assertTrue(new Version("2.0.0.a").compareTo(new Version("1.99.99.z")) > 0);
        assertTrue(new Version("1.10.0.a").compareTo(new Version("1.9.99.z")) > 0);
        assertTrue(new Version("1.0.10.a").compareTo(new Version("1.0.9.z")) > 0);
    }

    @Test
    void absentQualifierSortsBeforeNonemptyQualifier() {
        assertTrue(new Version("1.0.0").compareTo(new Version("1.0.0.v20261118")) < 0);
        assertTrue(new Version("1.0.0.v20261118").compareTo(new Version("1.0.0")) > 0);
        assertEquals(0, new Version("1").compareTo(new Version("1.0.0")));
    }

    @Test
    void qualifiersUseCaseSensitiveLexicalOrdering() {
        assertTrue(new Version("1.0.0.a").compareTo(new Version("1.0.0.A")) > 0);
        assertTrue(new Version("1.0.0.z").compareTo(new Version("1.0.0.aa")) > 0);
    }

    @Test
    void equalVersionsCompareAsEqual() {
        assertEquals(0, new Version("1.0.0").compareTo(new Version("1.0.0")));
        assertEquals(0, new Version("1.0.0.v20261118").compareTo(new Version("1.0.0.v20261118")));
    }

    @Test
    void sortedCollectionsRetainDifferentBuilds() {
        Version older = new Version("3.136.0.v20261112-0911");
        Version newer = new Version("3.136.0.v20261118-0924");
        TreeSet<Version> versions = new TreeSet<>(List.of(newer, older));

        assertEquals(2, versions.size());
        assertEquals(newer, versions.last());
    }

    @Test
    void versionRangesRespectQualifierBounds() {
        VersionRange range = VersionRange.fromString("[3.136.0.v20261112-0911,3.136.0.v20261118-0924)");
        assertNotNull(range);
        assertFalse(range.versionIsSuitable(new Version("3.136.0.v20261111-0911")));
        assertTrue(range.versionIsSuitable(new Version("3.136.0.v20261112-0911")));
        assertTrue(range.versionIsSuitable(new Version("3.136.0.v20261117-0911")));
        assertFalse(range.versionIsSuitable(new Version("3.136.0.v20261118-0924")));
    }
}
