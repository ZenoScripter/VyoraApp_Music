package com.zenoscripter.vyora.nexus.update

import com.zenoscripter.vyora.nexus.core.VyoraFailureType
import com.zenoscripter.vyora.nexus.core.VyoraResult
import java.io.ByteArrayInputStream
import java.security.KeyPairGenerator
import java.security.MessageDigest
import java.security.Signature
import java.util.Base64
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VyoraUpdateCoreTest {
    @Test
    fun selectsNativeAbiBeforeUniversal() {
        val selected = VyoraUpdateSelector.selectArtifact(
            artifacts = listOf(
                VyoraUpdateArtifact("vyora-universal-release.apk", "https://a/u.apk", abi = "universal"),
                VyoraUpdateArtifact("vyora-arm64-v8a-release.apk", "https://a/a.apk", abi = "arm64-v8a")
            ),
            sdk = 35,
            supportedAbis = listOf("arm64-v8a", "armeabi-v7a")
        )
        assertEquals("vyora-arm64-v8a-release.apk", selected?.name)
    }

    @Test
    fun stableVersionBeatsPrereleaseWithSameNumbers() {
        assertTrue(VyoraVersionComparator.compare("2.3.16", "2.3.16-beta2") > 0)
        assertTrue(VyoraVersionComparator.compare("2.3.17-beta2", "2.3.16") > 0)
        assertTrue(VyoraVersionComparator.compare("2.3.16-beta2", "2.3.16-beta1") > 0)
        assertTrue(VyoraVersionComparator.compare("2.3.16-rc1", "2.3.16-beta9") > 0)
    }

    @Test
    fun infersAbiFromFilenameAndRejectsIncompatibleArtifacts() {
        val inferred = VyoraUpdateSelector.selectArtifact(
            artifacts = listOf(VyoraUpdateArtifact("vyora-arm64-v8a-release.apk", "https://a/a.apk")),
            sdk = 35,
            supportedAbis = listOf("arm64-v8a")
        )
        assertEquals("vyora-arm64-v8a-release.apk", inferred?.name)
        val incompatible = VyoraUpdateSelector.selectArtifact(
            artifacts = listOf(VyoraUpdateArtifact("vyora-arm64-v8a-release.apk", "https://a/a.apk")),
            sdk = 35,
            supportedAbis = listOf("x86_64")
        )
        assertEquals(null, incompatible)
    }

    @Test
    fun rolloutIsDeterministic() {
        val first = VyoraUpdateSelector.rolloutBucket("device-1")
        assertEquals(first, VyoraUpdateSelector.rolloutBucket("device-1"))
        assertFalse(VyoraUpdateSelector.isEligibleForRollout("device-1", 0))
        assertTrue(VyoraUpdateSelector.isEligibleForRollout("device-1", 100))
    }

    @Test
    fun rejectsArtifactWithoutDigestOrSignature() {
        val result = VyoraUpdateVerifier.verifyArtifact(
            input = ByteArrayInputStream("untrusted".toByteArray()),
            artifact = VyoraUpdateArtifact(
                name = "vyora-universal-release.apk",
                downloadUrl = "https://example.com/vyora.apk"
            ),
            inspection = VyoraArtifactInspection(
                packageName = "com.zenoscripter.vyora",
                signerSha256 = "signer",
                sdk = 35,
                abi = "arm64-v8a"
            ),
            expectedPackageName = "com.zenoscripter.vyora"
        )
        val failure = result as VyoraResult.Failure
        assertEquals(VyoraFailureType.SECURITY, failure.type)
        assertFalse(failure.retryable)
        assertTrue(failure.message.contains("SHA-256 or signature"))
    }

    @Test
    fun rejectsDetachedSignatureWithoutPublicKey() {
        val result = VyoraUpdateVerifier.verifyArtifact(
            input = ByteArrayInputStream("untrusted".toByteArray()),
            artifact = VyoraUpdateArtifact(
                name = "vyora-universal-release.apk",
                downloadUrl = "https://example.com/vyora.apk",
                signatureBase64 = Base64.getEncoder().encodeToString(byteArrayOf(1, 2, 3))
            ),
            inspection = VyoraArtifactInspection(
                packageName = "com.zenoscripter.vyora",
                signerSha256 = "signer",
                sdk = 35,
                abi = "arm64-v8a"
            ),
            expectedPackageName = "com.zenoscripter.vyora"
        )
        val failure = result as VyoraResult.Failure
        assertEquals(VyoraFailureType.SECURITY, failure.type)
        assertFalse(failure.retryable)
        assertTrue(failure.message.contains("public key"))
    }

    @Test
    fun verifiesManifestAndArtifact() {
        val keyPair = KeyPairGenerator.getInstance("EC").apply { initialize(256) }.generateKeyPair()
        val bytes = "vyora-apk".toByteArray()
        val hash = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
        val artifactSignature = Signature.getInstance("SHA256withECDSA").run {
            initSign(keyPair.private)
            update(bytes)
            Base64.getEncoder().encodeToString(sign())
        }
        val artifact = VyoraUpdateArtifact(
            name = "vyora-arm64-v8a-release.apk",
            downloadUrl = "https://example.com/vyora.apk",
            sizeBytes = bytes.size.toLong(),
            abi = "arm64-v8a",
            minSdk = 26,
            sha256 = hash,
            signatureBase64 = artifactSignature
        )
        val unsignedManifest = VyoraUpdateManifest(
            channel = VyoraUpdateChannel.STABLE,
            versionCode = 2_030_017L,
            versionName = "2.3.17",
            packageName = "com.zenoscripter.vyora",
            artifacts = listOf(artifact)
        )
        val manifestSignature = Signature.getInstance("SHA256withECDSA").run {
            initSign(keyPair.private)
            update(unsignedManifest.canonicalPayload())
            Base64.getEncoder().encodeToString(sign())
        }
        val manifest = unsignedManifest.copy(signatureBase64 = manifestSignature)
        val publicKey = Base64.getEncoder().encodeToString(keyPair.public.encoded)

        assertTrue(VyoraUpdateVerifier.verifyManifestSignature(manifest, publicKey) is VyoraResult.Success)
        val verified = VyoraUpdateVerifier.verifyArtifact(
            input = ByteArrayInputStream(bytes),
            artifact = artifact,
            inspection = VyoraArtifactInspection(
                packageName = "com.zenoscripter.vyora",
                signerSha256 = "signer",
                sdk = 35,
                abi = "arm64-v8a"
            ),
            expectedPackageName = "com.zenoscripter.vyora",
            publicKeyBase64 = publicKey
        )
        assertTrue(verified is VyoraResult.Success)
    }
}
