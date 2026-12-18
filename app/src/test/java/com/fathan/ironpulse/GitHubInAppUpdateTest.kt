package com.fathan.ironpulse

import android.app.Application
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.fathan.ironpulse.data.AppPreferences
import com.fathan.ironpulse.data.PreferencesStore
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.model.DayTimePhase
import com.fathan.ironpulse.model.PerformancePreferences
import com.fathan.ironpulse.model.StorageMode
import com.fathan.ironpulse.model.UiTheme
import com.fathan.ironpulse.ui.components.AppUpdateDialog
import com.fathan.ironpulse.ui.screens.SettingsCategory
import com.fathan.ironpulse.ui.screens.SettingsScreen
import com.fathan.ironpulse.ui.theme.IronPulseTheme
import com.fathan.ironpulse.ui.theme.LocalTabActive
import com.fathan.ironpulse.ui.viewmodel.AppUpdateState
import com.fathan.ironpulse.ui.viewmodel.GymViewModel
import com.fathan.ironpulse.update.AppUpdateInstaller
import com.fathan.ironpulse.update.AppUpdateReleaseInfo
import com.fathan.ironpulse.update.GitHubAppUpdater
import com.fathan.ironpulse.update.ReleaseFetchOutcome
import com.fathan.ironpulse.update.UpdateErrorKind
import com.google.firebase.FirebaseApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GitHubInAppUpdateTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun waitUntil(timeoutMs: Long = 5_000L, condition: () -> Boolean) {
        val deadline = System.nanoTime() + timeoutMs * 1_000_000L
        while (!condition()) {
            ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()
            if (condition() || System.nanoTime() >= deadline) break
            Thread.sleep(20)
        }
        ShadowLooper.idleMainLooper()
        composeRule.waitForIdle()
        assertTrue("Condition not met within $timeoutMs ms", condition())
    }

    @Test
    fun normalizeGitHubRepoSlug_parsesSlugsAndUrls_rejectsInvalid() {
        assertEquals("fathan/velolift", GitHubAppUpdater.normalizeGitHubRepoSlug("fathan/velolift"))
        assertEquals("fathan/velolift", GitHubAppUpdater.normalizeGitHubRepoSlug(" https://github.com/fathan/velolift/ "))
        assertEquals("fathan/velolift", GitHubAppUpdater.normalizeGitHubRepoSlug("http://github.com/fathan/velolift.git"))
        assertEquals("fathan/velolift", GitHubAppUpdater.normalizeGitHubRepoSlug("github.com/fathan/velolift/releases"))

        assertNull(GitHubAppUpdater.normalizeGitHubRepoSlug(""))
        assertNull(GitHubAppUpdater.normalizeGitHubRepoSlug("onlyowner"))
        assertNull(GitHubAppUpdater.normalizeGitHubRepoSlug("bad owner/repo"))
    }

    @Test
    fun semanticVersionComparison_handlesPrefixNumericAndPrereleaseCorrectly() {
        assertTrue(GitHubAppUpdater.isNewerVersion("v1.0.1", "1.0.0"))
        assertTrue(GitHubAppUpdater.isNewerVersion("v1.10.0", "1.2.0"))
        assertTrue(GitHubAppUpdater.isNewerVersion("v1.0.1", "1.0.1-rc.1"))
        assertTrue(GitHubAppUpdater.isNewerVersion("v1.0.1-rc.2", "1.0.1-beta.5"))

        assertFalse(GitHubAppUpdater.isNewerVersion("v1.0.0", "1.0.0"))
        assertFalse(GitHubAppUpdater.isNewerVersion("v0.9.9", "1.0.0"))
        assertFalse(GitHubAppUpdater.isNewerVersion("v1.0.0-beta.1", "1.0.0"))
    }

    @Test
    fun parseLatestReleaseJson_prefersReleaseApkOverDebug_andHandlesDraftOrMissingApk() {
        val sampleJson = """
            {
              "tag_name": "v1.2.0",
              "name": "Velolift v1.2.0 Matchday",
              "body": "- Added direct in-app updates\n- Sharp FC theme polish",
              "published_at": "2026-12-10T10:00:00Z",
              "html_url": "https://github.com/fathan/velolift/releases/tag/v1.2.0",
              "prerelease": false,
              "draft": false,
              "assets": [
                {
                  "name": "IronPulse-1.2.0-debug.apk",
                  "size": 19500000,
                  "browser_download_url": "https://github.com/fathan/velolift/releases/download/v1.2.0/IronPulse-1.2.0-debug.apk"
                },
                {
                  "name": "IronPulse-1.2.0-release.apk",
                  "size": 14200000,
                  "browser_download_url": "https://github.com/fathan/velolift/releases/download/v1.2.0/IronPulse-1.2.0-release.apk"
                }
              ]
            }
        """.trimIndent()

        val outcome = GitHubAppUpdater.parseLatestReleaseJson(sampleJson)
        assertTrue(outcome is ReleaseFetchOutcome.Success)
        val release = (outcome as ReleaseFetchOutcome.Success).release
        assertEquals("v1.2.0", release.tagName)
        assertEquals("1.2.0", release.versionName)
        assertEquals("IronPulse-1.2.0-release.apk", release.assetName)
        assertEquals(14_200_000L, release.assetSizeBytes)
        assertTrue(release.releaseNotes.contains("Sharp FC theme polish"))

        val noApkJson = """
            {
              "tag_name": "v1.2.0",
              "draft": false,
              "assets": [
                { "name": "source.zip", "size": 1200, "browser_download_url": "https://github.com/x/y/source.zip" }
              ]
            }
        """.trimIndent()
        val noApkOutcome = GitHubAppUpdater.parseLatestReleaseJson(noApkJson)
        assertEquals(
            ReleaseFetchOutcome.Failure(UpdateErrorKind.NO_APK_ASSET),
            noApkOutcome
        )

        val draftJson = """{ "tag_name": "v1.3.0", "draft": true, "assets": [] }"""
        assertEquals(
            ReleaseFetchOutcome.Failure(UpdateErrorKind.REPO_OR_RELEASE_NOT_FOUND),
            GitHubAppUpdater.parseLatestReleaseJson(draftJson)
        )
    }

    @Test
    fun zeroRateLimitSources_directManifestWebRedirectExpandedAssetsAndAtomParseCleanly() {
        val manifestJson = """
            {
              "tag_name": "v1.0.6",
              "version_name": "1.0.6",
              "version_code": 9,
              "release_title": "Velolift v1.0.6",
              "release_notes": "- Tanpa cooldown GitHub API\n- Lebih cepat",
              "published_at": "2026-12-13T05:00:00Z",
              "html_url": "https://github.com/fathan/velolift/releases/tag/v1.0.6",
              "asset_name": "IronPulse-1.0.6-release.apk",
              "download_url": "https://github.com/fathan/velolift/releases/download/v1.0.6/IronPulse-1.0.6-release.apk",
              "asset_size_bytes": 15400000,
              "prerelease": false
            }
        """.trimIndent()
        val manifestOutcome = GitHubAppUpdater.parseDirectManifestJson(manifestJson)
        assertTrue(manifestOutcome is ReleaseFetchOutcome.Success)
        val manifestRelease = (manifestOutcome as ReleaseFetchOutcome.Success).release
        assertEquals("v1.0.6", manifestRelease.tagName)
        assertEquals("1.0.6", manifestRelease.versionName)
        assertEquals(9L, manifestRelease.versionCode)
        assertEquals("IronPulse-1.0.6-release.apk", manifestRelease.assetName)
        assertEquals(15_400_000L, manifestRelease.assetSizeBytes)
        assertTrue(manifestRelease.releaseNotes.contains("Tanpa cooldown GitHub API"))
        assertTrue(GitHubAppUpdater.isUpdateAvailable(manifestRelease, "1.0.5", 8L))
        assertTrue(GitHubAppUpdater.isUpdateAvailable(manifestRelease, "1.0.6", 8L))
        assertFalse(GitHubAppUpdater.isUpdateAvailable(manifestRelease, "1.0.6", 9L))
        assertFalse(GitHubAppUpdater.isUpdateAvailable(manifestRelease, "1.0.7", 10L))

        assertEquals(
            "v1.0.3",
            GitHubAppUpdater.parseLatestReleaseTagFromLocation(
                "https://github.com/fathan/velolift/releases/tag/v1.0.3",
                "fathan/velolift"
            )
        )
        assertEquals(
            "v1.0.3+hotfix",
            GitHubAppUpdater.parseLatestReleaseTagFromLocation(
                "/fathan/velolift/releases/tag/v1.0.3%2Bhotfix",
                "fathan/velolift"
            )
        )
        assertNull(
            GitHubAppUpdater.parseLatestReleaseTagFromLocation(
                "https://github.com/fathan/velolift/releases",
                "fathan/velolift"
            )
        )

        val expandedHtml = """
            <ul data-view-component="true">
              <li class="Box-row">
                <a href="/fathan/velolift/releases/download/v1.0.3/IronPulse-1.0.3-debug.apk" rel="nofollow">IronPulse-1.0.3-debug.apk</a>
                <span class="color-fg-muted">19.5 MB</span>
              </li>
              <li class="Box-row">
                <a href="/fathan/velolift/releases/download/v1.0.3/IronPulse-1.0.3-release.apk" rel="nofollow">IronPulse-1.0.3-release.apk</a>
                <span class="color-fg-muted">14.2 MB</span>
              </li>
            </ul>
        """.trimIndent()
        val apkChoice = GitHubAppUpdater.parseExpandedAssetsHtml(expandedHtml, "fathan/velolift")
        assertNotNull(apkChoice)
        assertEquals("IronPulse-1.0.3-release.apk", apkChoice!!.name)
        assertEquals(
            "https://github.com/fathan/velolift/releases/download/v1.0.3/IronPulse-1.0.3-release.apk",
            apkChoice.downloadUrl
        )
        assertTrue(apkChoice.sizeBytes in 14_000_000L..15_500_000L)

        val atomXml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <feed xmlns="http://www.w3.org/2005/Atom">
              <entry>
                <id>tag:github.com,2008:Repository/99/v1.0.3</id>
                <updated>2026-12-13T05:10:00Z</updated>
                <link rel="alternate" type="text/html" href="https://github.com/fathan/velolift/releases/tag/v1.0.3"/>
                <title>Velolift v1.0.3</title>
                <content type="html">&lt;ul&gt;&lt;li&gt;Update tanpa limit API&lt;/li&gt;&lt;/ul&gt;</content>
              </entry>
            </feed>
        """.trimIndent()
        val atomMeta = GitHubAppUpdater.parseReleasesAtomMetadata(atomXml, "v1.0.3")
        assertNotNull(atomMeta)
        assertEquals("Velolift v1.0.3", atomMeta!!.title)
        assertEquals("2026-12-13T05:10:00Z", atomMeta.publishedAtIso)
        assertTrue(atomMeta.notes.contains("Update tanpa limit API"))
    }

    @Test
    fun preferencesStore_persistsUpdateSettings_andFileProviderCreatesUri() {
        val ctx = ApplicationProvider.getApplicationContext<Application>()
        val store = PreferencesStore(ctx)
        store.setUpdateRepoSlug("fathan/velolift")
        store.setAutoCheckUpdates(false)
        store.setLastUpdateCheckAtMs(1_733_900_000_000L)
        store.setSkippedUpdateTag("v1.1.0")

        val reloaded = PreferencesStore(ctx).state.value
        assertEquals("fathan/velolift", reloaded.updateRepoSlug)
        assertFalse(reloaded.autoCheckUpdates)
        assertEquals(1_733_900_000_000L, reloaded.lastUpdateCheckAtMs)
        assertEquals("v1.1.0", reloaded.skippedUpdateTag)

        val updatesDir = File(ctx.cacheDir, "updates").apply { mkdirs() }
        val dummyApk = File(updatesDir, "Velolift-test.apk").apply { writeText("apk") }
        val installIntent = AppUpdateInstaller.createInstallApkIntent(ctx, dummyApk)
        assertNotNull(installIntent.data)
        assertTrue(installIntent.data.toString().contains(ctx.packageName))
        assertEquals("application/vnd.android.package-archive", installIntent.type)
    }

    @Test
    fun viewModel_autoCheckCooldownSkipVersionAndManualUpdateModalAndSettingsRenderCleanly() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        if (FirebaseApp.getApps(app).isEmpty()) {
            FirebaseApp.initializeApp(app)
        }
        val prefsStore = PreferencesStore(app)
        prefsStore.setStorageMode(StorageMode.LOCAL)
        prefsStore.setLang(AppLanguage.ID)
        prefsStore.setUiTheme(UiTheme.STUDIO_SLATE)
        prefsStore.setUpdateRepoSlug("fathan/velolift")
        prefsStore.setAutoCheckUpdates(true)
        prefsStore.setLastUpdateCheckAtMs(0L)
        prefsStore.setSkippedUpdateTag(null)

        val vm = ViewModelProvider(
            ViewModelStore(),
            ViewModelProvider.AndroidViewModelFactory.getInstance(app)
        )[GymViewModel::class.java]

        var fetchCount = 0
        val sampleRelease = AppUpdateReleaseInfo(
            tagName = "v9.9.0",
            versionName = "9.9.0",
            releaseTitle = "Velolift Studio Update",
            releaseNotes = "Pembaruan langsung lewat aplikasi!",
            publishedAtIso = "2026-12-12T00:00:00Z",
            htmlUrl = "https://github.com/fathan/velolift/releases/tag/v9.9.0",
            assetName = "IronPulse-9.9.0-release.apk",
            downloadUrl = "https://github.com/fathan/velolift/releases/download/v9.9.0/IronPulse-9.9.0-release.apk",
            assetSizeBytes = 18_500_000L
        )
        vm.currentTimeMsProvider = { 10_000_000L }
        vm.releaseFetcherOverride = { _, _ ->
            fetchCount += 1
            ReleaseFetchOutcome.Success(sampleRelease)
        }

        // Offline guard prevents background auto-check at launch
        vm.setOfflineForTesting(true)
        vm.maybeAutoCheckUpdatesAtLaunch()
        ShadowLooper.idleMainLooper()
        assertEquals(0, fetchCount)
        assertEquals(AppUpdateState.Idle, vm.appUpdateStateFlow.value)

        // Online auto-check triggers once on launch
        vm.setOfflineForTesting(false)
        vm.maybeAutoCheckUpdatesAtLaunch()
        waitUntil { vm.appUpdateStateFlow.value is AppUpdateState.Available }
        assertEquals(1, fetchCount)
        assertTrue(vm.updateDialogVisibleFlow.value)

        // Skipping version hides modal and persists skipped tag
        vm.skipAvailableUpdateVersion()
        assertFalse(vm.updateDialogVisibleFlow.value)
        assertEquals("v9.9.0", PreferencesStore(app).state.value.skippedUpdateTag)

        // Manual check re-surfaces dialog even if skipped
        vm.checkForAppUpdates(manual = true)
        waitUntil { vm.appUpdateStateFlow.value is AppUpdateState.Available && vm.updateDialogVisibleFlow.value }
        assertEquals(2, fetchCount)

        // Render Settings SYSTEM card + Studio Slate themed AppUpdateDialog
        composeRule.setContent {
            val state = vm.uiState.collectAsStateWithLifecycle().value
            val updateState = vm.appUpdateStateFlow.collectAsStateWithLifecycle().value
            val showUpdateDialog = vm.updateDialogVisibleFlow.collectAsStateWithLifecycle().value
            IronPulseTheme(
                prefs = AppPreferences(
                    lang = AppLanguage.ID,
                    uiTheme = UiTheme.STUDIO_SLATE,
                    performance = PerformancePreferences(noAnimations = true, staticMascot = true)
                ),
                timePhase = DayTimePhase.NIGHT
            ) {
                CompositionLocalProvider(LocalTabActive provides true) {
                    SettingsScreen(
                        state = state,
                        viewModel = vm,
                        contentPadding = PaddingValues(0.dp),
                        onBack = {},
                        onRequestNotificationPermission = {},
                        onOpenExactAlarmSettings = {},
                        onPickCustomRingtone = {},
                        activeCategory = SettingsCategory.SYSTEM
                    )
                    if (showUpdateDialog) {
                        AppUpdateDialog(
                            updateState = updateState,
                            installedVersion = "1.0.0",
                            onStartDownload = {},
                            onCancelDownload = {},
                            onRetryCheckOrDownload = {},
                            onInstallNow = {},
                            onOpenInstallPermissionSettings = {},
                            onSkipVersion = { vm.skipAvailableUpdateVersion() },
                            onDismiss = { vm.dismissUpdateDialog() }
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithTag("app_update_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("update_dialog_download_button").assertIsDisplayed()
        composeRule.onNodeWithText("Pembaruan langsung lewat aplikasi!").assertIsDisplayed()

        // Close dialog and scroll Settings -> System to verify AppUpdateSettingsCard
        composeRule.onNodeWithTag("update_dialog_later_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_list")
            .performScrollToNode(hasTestTag("settings_app_update_card"))
        composeRule.onNodeWithTag("settings_app_update_card").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_update_repo_input").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_update_auto_check_switch").assertIsDisplayed()

        // Seed Downloading state to verify progress bar UI renders cleanly
        vm.seedAppUpdateStateForTesting(
            AppUpdateState.Downloading(
                release = sampleRelease,
                bytesDownloaded = 9_250_000L,
                totalBytes = 18_500_000L
            ),
            showDialog = true
        )
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("update_dialog_progress_box").assertIsDisplayed()
        composeRule.onNode(
            hasText("50%") and hasAnyAncestor(hasTestTag("update_dialog_progress_box"))
        ).assertIsDisplayed()
        composeRule.onNodeWithTag("update_dialog_cancel_download_button").assertIsDisplayed()

        // Confirm current codebase PackageInfo reflects bumped 1.1.0 / code 13
        assertEquals("1.1.0", vm.currentAppVersionName())
        assertEquals(13L, vm.currentAppVersionCode())
    }
}
