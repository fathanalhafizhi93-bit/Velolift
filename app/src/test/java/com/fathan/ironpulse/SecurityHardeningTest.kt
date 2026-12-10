package com.fathan.ironpulse

import android.app.Application
import android.util.Base64
import androidx.test.core.app.ApplicationProvider
import com.fathan.ironpulse.data.AppDataCipher
import com.fathan.ironpulse.data.GymCachedSnapshot
import com.fathan.ironpulse.data.LocalGymCacheStore
import com.fathan.ironpulse.model.UserProfile
import com.fathan.ironpulse.util.GoogleSignInNonceHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SecurityHardeningTest {

    @Test
    fun googleSignInNonce_generatesUniqueSha256AndVerifiesJwtClaim() {
        val nonce1 = GoogleSignInNonceHelper.generateHashedNonce()
        val nonce2 = GoogleSignInNonceHelper.generateHashedNonce()
        assertEquals(64, nonce1.length)
        assertTrue(Regex("^[0-9a-f]{64}$").matches(nonce1))
        assertNotEquals(nonce1, nonce2)

        fun fakeJwt(payloadJson: String): String {
            val header = Base64.encodeToString(
                """{"alg":"RS256","typ":"JWT"}""".toByteArray(),
                Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
            )
            val payload = Base64.encodeToString(
                payloadJson.toByteArray(),
                Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
            )
            return "$header.$payload.sig"
        }

        assertTrue(
            GoogleSignInNonceHelper.verifyIdTokenNonce(
                fakeJwt("""{"sub":"123","nonce":"$nonce1"}"""),
                nonce1
            )
        )
        assertFalse(
            GoogleSignInNonceHelper.verifyIdTokenNonce(
                fakeJwt("""{"sub":"123","nonce":"$nonce2"}"""),
                nonce1
            )
        )
        assertFalse(
            GoogleSignInNonceHelper.verifyIdTokenNonce(
                fakeJwt("""{"sub":"123"}"""),
                nonce1
            )
        )
        assertFalse(GoogleSignInNonceHelper.verifyIdTokenNonce("malformed", nonce1))
    }

    @Test
    fun appDataCipher_encryptsDecryptsRejectsTamperingAndMigratesLegacyJson() {
        val sample = """{"profile":{"email":"user@example.com","displayName":"Fathan"}}"""
        val encrypted = AppDataCipher.encrypt(sample)
        assertTrue(encrypted.startsWith("VLP1:"))
        assertFalse(encrypted.contains("user@example.com"))

        assertEquals(sample, AppDataCipher.decryptOrMigrateLegacy(encrypted))
        assertEquals(sample, AppDataCipher.decryptOrMigrateLegacy(sample))

        val tampered = encrypted.dropLast(4) + "AAAA"
        assertNull(AppDataCipher.decryptOrMigrateLegacy(tampered))
    }

    @Test
    fun localGymCacheStore_writesEncryptedCiphertextToDiskAndHydratesCleanly() {
        val ctx = ApplicationProvider.getApplicationContext<Application>()
        val store = LocalGymCacheStore(ctx)
        val uid = "security_cipher_test_uid"
        store.clearUser(uid)

        val snap = GymCachedSnapshot(
            userInitialized = true,
            profile = UserProfile(
                userId = uid,
                displayName = "Fathan Secret",
                email = "private-athlete@example.com"
            ),
            weeklyStreak = 5
        )
        store.saveSnapshot(uid, snap)

        val rawFile = File(ctx.filesDir, "ironpulse_cache_v1_$uid.json")
        assertTrue(rawFile.exists())
        val rawDiskText = rawFile.readText(Charsets.UTF_8)
        assertTrue(rawDiskText.startsWith("VLP1:"))
        assertFalse(rawDiskText.contains("private-athlete@example.com"))
        assertFalse(rawDiskText.contains("Fathan Secret"))

        val loaded = store.loadSnapshot(uid)
        assertNotNull(loaded)
        assertEquals("private-athlete@example.com", loaded?.profile?.email)
        assertEquals("Fathan Secret", loaded?.profile?.displayName)
        assertEquals(5, loaded?.weeklyStreak)

        store.clearUser(uid)
    }
}
