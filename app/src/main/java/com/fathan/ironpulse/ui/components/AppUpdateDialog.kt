package com.fathan.ironpulse.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fathan.ironpulse.model.AppLanguage
import com.fathan.ironpulse.ui.theme.IronPulseButton
import com.fathan.ironpulse.ui.theme.IronPulseOutlinedButton
import com.fathan.ironpulse.ui.theme.IronPulseTonalSurface
import com.fathan.ironpulse.ui.theme.LocalIronPulseTokens
import com.fathan.ironpulse.ui.viewmodel.AppUpdateState
import com.fathan.ironpulse.update.GitHubAppUpdater
import com.fathan.ironpulse.update.UpdateErrorKind

@Composable
fun AppUpdateDialog(
    updateState: AppUpdateState,
    installedVersion: String,
    onStartDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onRetryCheckOrDownload: () -> Unit,
    onInstallNow: () -> Unit,
    onOpenInstallPermissionSettings: () -> Unit,
    onSkipVersion: () -> Unit,
    onDismiss: () -> Unit
) {
    if (updateState is AppUpdateState.Idle || updateState is AppUpdateState.UpToDate || updateState is AppUpdateState.Checking) {
        return
    }
    val tokens = LocalIronPulseTokens.current
    val lang = tokens.lang
    val noAnim = tokens.performance.noAnimations

    val headerColor = when (updateState) {
        is AppUpdateState.Error -> tokens.dangerColor
        is AppUpdateState.NeedsInstallPermission -> tokens.warningColor
        else -> tokens.accentColor
    }
    val headerIcon = when (updateState) {
        is AppUpdateState.Error -> IronPulseIcon.WARNING
        is AppUpdateState.NeedsInstallPermission -> IronPulseIcon.LOCK
        is AppUpdateState.ReadyToInstall -> IronPulseIcon.CHECK_CIRCLE
        else -> IronPulseIcon.UPDATE_DOWNLOAD
    }
    val headerTitle = when (updateState) {
        is AppUpdateState.Available -> lang.t("Pembaruan Tersedia", "Update Available")
        is AppUpdateState.Downloading -> lang.t("Mengunduh Pembaruan", "Downloading Update")
        is AppUpdateState.ReadyToInstall -> lang.t("Siap Dipasang", "Ready to Install")
        is AppUpdateState.NeedsInstallPermission -> lang.t("Izin Pemasangan Diperlukan", "Install Permission Needed")
        is AppUpdateState.Error -> lang.t("Pembaruan Gagal", "Update Failed")
        else -> lang.t("Pembaruan Aplikasi", "App Update")
    }
    val headerSubtitle = when (updateState) {
        is AppUpdateState.Available ->
            "v${GitHubAppUpdater.normalizeVersionLabel(installedVersion)} → v${updateState.release.versionName}"
        is AppUpdateState.Downloading ->
            "${updateState.release.assetName} · v${updateState.release.versionName}"
        is AppUpdateState.ReadyToInstall ->
            "Velolift v${updateState.release.versionName}"
        is AppUpdateState.NeedsInstallPermission ->
            "Velolift v${updateState.release.versionName}"
        is AppUpdateState.Error ->
            lang.t("Sumber: GitHub Releases", "Source: GitHub Releases")
        else -> ""
    }

    ThemedIronDialog(
        onDismissRequest = onDismiss,
        maxWidth = 440.dp,
        borderOverride = headerColor.copy(alpha = 0.55f),
        modifier = Modifier.testTag("app_update_dialog"),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(tokens.adaptiveCircleOrBoxShape())
                        .background(headerColor.copy(alpha = 0.16f))
                        .border(1.dp, headerColor.copy(alpha = 0.42f), tokens.adaptiveCircleOrBoxShape()),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        icon = headerIcon,
                        contentDescription = null,
                        tint = headerColor,
                        size = 20.dp
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = headerTitle,
                        fontFamily = tokens.fontPack.displayFont,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = tokens.palette.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (headerSubtitle.isNotEmpty()) {
                        Text(
                            text = headerSubtitle,
                            fontFamily = tokens.fontPack.monoFont,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = headerColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        },
        actions = {
            AnimatedContent(
                targetState = updateState,
                contentKey = { it::class },
                transitionSpec = {
                    if (noAnim) {
                        EnterTransition.None togetherWith ExitTransition.None
                    } else {
                        fadeIn(tween(180)) togetherWith fadeOut(tween(130))
                    }
                },
                label = "updateDialogActions"
            ) { animState ->
            when (animState) {
                is AppUpdateState.Available -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IronPulseButton(
                            onClick = onStartDownload,
                            shape = tokens.buttonShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = tokens.accentColor,
                                contentColor = tokens.onAccentColor
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("update_dialog_download_button")
                        ) {
                            ThemedIcon(
                                icon = IronPulseIcon.UPDATE_DOWNLOAD,
                                contentDescription = null,
                                tint = tokens.onAccentColor,
                                size = 18.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = lang.t("Unduh & Pasang", "Download & Install"),
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IronPulseOutlinedButton(
                                onClick = onDismiss,
                                shape = tokens.buttonShape,
                                border = BorderStroke(1.dp, tokens.surfaceBorderColor),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("update_dialog_later_button")
                            ) {
                                Text(
                                    text = lang.t("Nanti", "Later"),
                                    fontWeight = FontWeight.SemiBold,
                                    color = tokens.palette.onSurface
                                )
                            }
                            TextButton(
                                onClick = onSkipVersion,
                                shape = tokens.buttonShape,
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("update_dialog_skip_button")
                            ) {
                                Text(
                                    text = lang.t("Lewati Versi Ini", "Skip Version"),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = tokens.mutedTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                is AppUpdateState.Downloading -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IronPulseOutlinedButton(
                            onClick = onCancelDownload,
                            shape = tokens.buttonShape,
                            border = BorderStroke(1.dp, tokens.dangerColor.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("update_dialog_cancel_download_button")
                        ) {
                            Text(
                                text = lang.t("Batalkan", "Cancel"),
                                fontWeight = FontWeight.Bold,
                                color = tokens.dangerColor
                            )
                        }
                        IronPulseButton(
                            onClick = onDismiss,
                            shape = tokens.buttonShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = tokens.controlBg,
                                contentColor = tokens.palette.onSurface
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("update_dialog_minimize_button")
                        ) {
                            Text(
                                text = lang.t("Minimalkan", "Minimize"),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                is AppUpdateState.NeedsInstallPermission -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IronPulseOutlinedButton(
                            onClick = onDismiss,
                            shape = tokens.buttonShape,
                            border = BorderStroke(1.dp, tokens.surfaceBorderColor),
                            modifier = Modifier
                                .weight(0.9f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("update_dialog_dismiss_button")
                        ) {
                            Text(
                                text = lang.t("Tutup", "Close"),
                                fontWeight = FontWeight.SemiBold,
                                color = tokens.palette.onSurface
                            )
                        }
                        IronPulseButton(
                            onClick = onOpenInstallPermissionSettings,
                            shape = tokens.buttonShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = tokens.accentColor,
                                contentColor = tokens.onAccentColor
                            ),
                            modifier = Modifier
                                .weight(1.4f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("update_dialog_open_permission_button")
                        ) {
                            Text(
                                text = lang.t("Izinkan Pemasangan", "Allow Installs"),
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                is AppUpdateState.ReadyToInstall -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IronPulseOutlinedButton(
                            onClick = onDismiss,
                            shape = tokens.buttonShape,
                            border = BorderStroke(1.dp, tokens.surfaceBorderColor),
                            modifier = Modifier
                                .weight(0.9f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("update_dialog_dismiss_button")
                        ) {
                            Text(
                                text = lang.t("Nanti", "Later"),
                                fontWeight = FontWeight.SemiBold,
                                color = tokens.palette.onSurface
                            )
                        }
                        IronPulseButton(
                            onClick = onInstallNow,
                            shape = tokens.buttonShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = tokens.accentColor,
                                contentColor = tokens.onAccentColor
                            ),
                            modifier = Modifier
                                .weight(1.4f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("update_dialog_install_now_button")
                        ) {
                            Text(
                                text = lang.t("Pasang Sekarang", "Install Now"),
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                is AppUpdateState.Error -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IronPulseOutlinedButton(
                            onClick = onDismiss,
                            shape = tokens.buttonShape,
                            border = BorderStroke(1.dp, tokens.surfaceBorderColor),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("update_dialog_dismiss_button")
                        ) {
                            Text(
                                text = lang.t("Tutup", "Close"),
                                fontWeight = FontWeight.SemiBold,
                                color = tokens.palette.onSurface
                            )
                        }
                        if (animState.kind != UpdateErrorKind.REPO_NOT_CONFIGURED) {
                            IronPulseButton(
                                onClick = onRetryCheckOrDownload,
                                shape = tokens.buttonShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = tokens.accentColor,
                                    contentColor = tokens.onAccentColor
                                ),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("update_dialog_retry_button")
                            ) {
                                Text(
                                    text = lang.t("Coba Lagi", "Retry"),
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                else -> Unit
            }
            }
        }
    ) {
        AnimatedContent(
            targetState = updateState,
            contentKey = { it::class },
            transitionSpec = {
                if (noAnim) {
                    EnterTransition.None togetherWith ExitTransition.None
                } else {
                    fadeIn(tween(200)) togetherWith fadeOut(tween(140))
                }
            },
            label = "updateDialogBody"
        ) { bodyState ->
        when (bodyState) {
            is AppUpdateState.Available -> {
                val release = bodyState.release
                val sizeLabel = remember(release.assetSizeBytes) {
                    GitHubAppUpdater.formatSizeMb(release.assetSizeBytes)
                }
                val dateLabel = remember(release.publishedAtIso) {
                    release.publishedAtIso.take(10).ifBlank { "—" }
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(tokens.adaptiveShape(10.dp))
                            .background(tokens.wellBg)
                            .border(1.dp, tokens.subtleBorderColor, tokens.adaptiveShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = release.releaseTitle,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = tokens.palette.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$dateLabel · $sizeLabel",
                                fontFamily = tokens.fontPack.monoFont,
                                fontSize = 11.sp,
                                color = tokens.mutedTextColor
                            )
                        }
                        if (release.isPrerelease) {
                            IronPulseTonalSurface(
                                shape = tokens.buttonShape,
                                baseColor = tokens.warningColor.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, tokens.warningColor.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = "PRE",
                                    fontFamily = tokens.fontPack.monoFont,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = tokens.warningColor,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 72.dp, max = 210.dp)
                            .clip(tokens.adaptiveShape(10.dp))
                            .background(tokens.wellBg.copy(alpha = 0.72f))
                            .border(1.dp, tokens.subtleBorderColor, tokens.adaptiveShape(10.dp))
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = lang.t("CATATAN RILIS", "RELEASE NOTES"),
                            fontFamily = tokens.fontPack.monoFont,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = tokens.accentTextColor
                        )
                        Text(
                            text = release.releaseNotes.ifBlank {
                                lang.t(
                                    "Peningkatan performa, kestabilan, dan pembaruan terbaru untuk Velolift.",
                                    "Performance improvements, stability fixes, and latest Velolift updates."
                                )
                            },
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp,
                            color = tokens.palette.onSurfaceVariant
                        )
                    }
                }
            }

            is AppUpdateState.Downloading -> {
                val total = bodyState.totalBytes
                val downloaded = bodyState.bytesDownloaded
                val rawProgress = if (total > 0L) (downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
                val animatedProgress by animateFloatAsState(
                    targetValue = rawProgress,
                    animationSpec = tween(durationMillis = if (noAnim) 0 else 140),
                    label = "apkDownloadProgress"
                )
                val pct = (rawProgress * 100f).toInt().coerceIn(0, 100)
                val barShape = tokens.adaptiveShape(999.dp)

                Column(
                    modifier = Modifier.testTag("update_dialog_progress_box"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (total > 0L) {
                                "${GitHubAppUpdater.formatSizeMb(downloaded)} / ${GitHubAppUpdater.formatSizeMb(total)}"
                            } else {
                                GitHubAppUpdater.formatSizeMb(downloaded)
                            },
                            fontFamily = tokens.fontPack.monoFont,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.palette.onSurface
                        )
                        AnimatedMetricText(
                            text = if (total > 0L) "$pct%" else "...",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = tokens.accentTextColor
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(barShape)
                            .background(tokens.wellBg)
                            .border(1.dp, tokens.subtleBorderColor, barShape)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(fraction = if (total > 0L) animatedProgress else 0.35f)
                                .background(tokens.accentColor)
                        )
                    }

                    Text(
                        text = lang.t(
                            "Mengunduh paket APK langsung dari GitHub Releases. Jangan tutup paksa aplikasi.",
                            "Downloading APK directly from GitHub Releases. Keep the app open."
                        ),
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        color = tokens.mutedTextColor
                    )
                }
            }

            is AppUpdateState.NeedsInstallPermission -> {
                Surface(
                    shape = tokens.adaptiveShape(10.dp),
                    color = tokens.warningColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, tokens.warningColor.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = lang.t(
                            "APK v${bodyState.release.versionName} sudah selesai diunduh! Aktifkan izin \"Izinkan dari sumber ini\" untuk Velolift agar Android bisa langsung memasang pembaruan.",
                            "APK v${bodyState.release.versionName} is downloaded! Enable \"Allow from this source\" for Velolift so Android can install the update."
                        ),
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        color = tokens.palette.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            is AppUpdateState.ReadyToInstall -> {
                Surface(
                    shape = tokens.adaptiveShape(10.dp),
                    color = tokens.successColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, tokens.successColor.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = lang.t(
                            "Paket pembaruan v${bodyState.release.versionName} (${GitHubAppUpdater.formatSizeMb(bodyState.release.assetSizeBytes)}) siap dipasang. Ketuk Pasang Sekarang jika layar instalasi belum terbuka.",
                            "Update package v${bodyState.release.versionName} (${GitHubAppUpdater.formatSizeMb(bodyState.release.assetSizeBytes)}) is ready. Tap Install Now if the installer prompt didn't open."
                        ),
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        color = tokens.palette.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            is AppUpdateState.Error -> {
                val msg = localizedUpdateErrorMessage(
                    kind = bodyState.kind,
                    detail = bodyState.detailMessage,
                    lang = lang
                )
                Surface(
                    shape = tokens.adaptiveShape(10.dp),
                    color = tokens.dangerColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, tokens.dangerColor.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = msg,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        color = tokens.palette.onSurface,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            else -> Unit
        }
        }
    }
}

fun localizedUpdateErrorMessage(
    kind: UpdateErrorKind,
    detail: String?,
    lang: AppLanguage
): String = when (kind) {
    UpdateErrorKind.REPO_NOT_CONFIGURED -> lang.t(
        "Repositori GitHub belum diatur. Masukkan nama repositori (pemilik/nama-repo) di Pengaturan → Sistem.",
        "GitHub repository is not configured. Enter owner/repo in Settings → System."
    )
    UpdateErrorKind.REPO_OR_RELEASE_NOT_FOUND -> lang.t(
        "Repositori publik atau rilis terbaru tidak ditemukan di GitHub. Pastikan repo bersifat publik dan sudah memiliki Release.",
        "Public repository or latest release was not found on GitHub. Make sure the repo is public and has a published Release."
    )
    UpdateErrorKind.NO_APK_ASSET -> lang.t(
        "Rilis terbaru ditemukan, tetapi tidak ada file .apk di daftar aset GitHub Release tersebut.",
        "Latest release was found, but it does not contain any .apk asset."
    )
    UpdateErrorKind.RATE_LIMITED -> lang.t(
        "Batas akses GitHub API sementara tercapai. Coba lagi beberapa saat nanti.",
        "GitHub API rate limit reached. Please try again in a few minutes."
    )
    UpdateErrorKind.NETWORK_ERROR -> lang.t(
        "Gagal terhubung ke GitHub. Periksa koneksi internet Anda lalu coba lagi.",
        "Could not connect to GitHub. Check your internet connection and try again."
    )
    UpdateErrorKind.HTTP_ERROR -> lang.t(
        "Terjadi kesalahan saat membaca rilis GitHub${detail?.let { " ($it)" } ?: ""}.",
        "Error reading GitHub release${detail?.let { " ($it)" } ?: ""}."
    )
    UpdateErrorKind.DOWNLOAD_FAILED -> lang.t(
        "Gagal mengunduh file APK${detail?.let { ": $it" } ?: "."}",
        "Failed to download APK${detail?.let { ": $it" } ?: "."}"
    )
    UpdateErrorKind.INSTALL_FAILED -> lang.t(
        "Tidak dapat membuka pemasang APK sistem${detail?.let { ": $it" } ?: "."}",
        "Could not launch the Android package installer${detail?.let { ": $it" } ?: "."}"
    )
}
