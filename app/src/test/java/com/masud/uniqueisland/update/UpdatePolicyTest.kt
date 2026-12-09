package com.masud.uniqueisland.update

import org.junit.Assert.*
import org.junit.Test

class UpdatePolicyTest {
    private val repo = "https://github.com/masudur0411/unique-island/releases/download"

    @Test fun releaseIgnoresForeignAndDebugAssetsAndKeepsTheRealApk() {
        val result = UpdateChecker.parseRelease("""{
            "tag_name":"v2.0.0","body":"New version","assets":[
                {"name":"UniqueIsland.apk","browser_download_url":"https://evil.test/app.apk","size":100},
                {"name":"app-debug.apk","browser_download_url":"$repo/v2.0.0/app-debug.apk","size":100},
                {"name":"UniqueIsland.apk","browser_download_url":"$repo/v2.0.0/UniqueIsland.apk","size":100}
            ]}""")!!
        assertEquals("2.0.0", result.version)
        assertTrue(result.apkUrl!!.endsWith("/v2.0.0/UniqueIsland.apk"))
        assertEquals(100L, result.sizeBytes)
    }

    @Test fun releaseKeepsTheRealApkUnderTheCurrentRepositoryName() {
        val result = UpdateChecker.parseRelease("""{"tag_name":"v2.0.0","assets":[
            {"name":"UniqueIsland.apk","browser_download_url":"$repo/v2.0.0/UniqueIsland.apk","size":2822408}
        ]}""")!!
        assertEquals("2.0.0", result.version)
        assertEquals("$repo/v2.0.0/UniqueIsland.apk", result.apkUrl)
        assertEquals(2822408L, result.sizeBytes)
    }

    @Test fun oversizedReleaseCanBeShownButItsApkCannotBeDownloaded() {
        val result = UpdateChecker.parseRelease("""{"tag_name":"v2.0.0","assets":[
            {"name":"app.apk","browser_download_url":"$repo/v2.0.0/app.apk","size":999999999999}
        ]}""")!!
        assertNull(result.apkUrl)
    }
}
