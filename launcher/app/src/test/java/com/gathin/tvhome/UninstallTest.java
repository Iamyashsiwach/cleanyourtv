package com.gathin.tvhome;

import android.content.pm.ApplicationInfo;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class UninstallTest {
    @Test public void aPlainAppCanBeUninstalled() {
        assertTrue(Uninstall.allowed(0));
    }

    @Test public void aSystemAppCannot() {
        assertFalse(Uninstall.allowed(ApplicationInfo.FLAG_SYSTEM));
    }

    @Test public void anUpdatedSystemAppCan() {
        // Uninstalling rolls it back to the factory version, which the system uninstaller allows.
        assertTrue(Uninstall.allowed(ApplicationInfo.FLAG_SYSTEM | ApplicationInfo.FLAG_UPDATED_SYSTEM_APP));
    }
}
