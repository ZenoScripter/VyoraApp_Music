package com.zenoscripter.vyora.feature.recognition

object NoOpRecognitionProvider : RecognitionProvider {
    override val id: String = "noop"

    override suspend fun identify(fingerprint: AudioFingerprint): RecognitionOutcome =
        RecognitionOutcome.Error(RecognitionErrorKind.Unavailable)
}
