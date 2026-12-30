package uno.skkk.oasis.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class OasisUpdateInstallerTest {
    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun sanitizesUpdateVersionForCacheFileName() {
        assertTrue(OasisUpdateInstaller.safeVersion("v3.1.0-rc 1/测试").startsWith("v3.1.0-rc_1"))
        assertFalse(OasisUpdateInstaller.safeVersion("v3.1.0").contains("/"))
        assertTrue(OasisUpdateInstaller.safeVersion("  ").isNotBlank())
    }

    @Test
    fun validatesDownloadedApkZipHeader() {
        val valid = File(temp.root, "valid.apk").apply {
            writeBytes(ByteArray(2048).also { it[0] = 'P'.code.toByte(); it[1] = 'K'.code.toByte() })
        }
        val invalid = File(temp.root, "invalid.apk").apply {
            writeText("<html>login required</html>".repeat(100))
        }
        val tiny = File(temp.root, "tiny.apk").apply {
            writeBytes(byteArrayOf('P'.code.toByte(), 'K'.code.toByte()))
        }
        assertTrue(OasisUpdateInstaller.isApkFile(valid))
        assertFalse(OasisUpdateInstaller.isApkFile(invalid))
        assertFalse(OasisUpdateInstaller.isApkFile(tiny))
    }

    @Test
    fun reconcilesPendingInstallWithRunningVersion() {
        assertTrue(OasisUpdateInstaller.isPendingVersionInstalled("3.1.0", "3.1.0"))
        assertTrue(OasisUpdateInstaller.isPendingVersionInstalled("3.0.9", "3.1.0"))
        assertFalse(OasisUpdateInstaller.isPendingVersionInstalled("3.1.1", "3.1.0"))
        assertFalse(OasisUpdateInstaller.isPendingVersionInstalled("v3.1.0", "3.0.0-compose"))
    }
}
