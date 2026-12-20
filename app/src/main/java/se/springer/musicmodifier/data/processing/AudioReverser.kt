package se.springer.musicmodifier.data.processing

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.UUID

class AudioReverser(
    context: Context
) {
    private val appContext = context.applicationContext

    suspend fun createReversedVersion(sourceUri: Uri) : File =
        withContext(Dispatchers.IO) {
            val outputDirectory = File(appContext.cacheDir, "reversed")

            if (!outputDirectory.exists()) {
                outputDirectory.mkdirs()
            }

            val id = UUID.randomUUID().toString()
            val rawFile = File(outputDirectory, "$id.pcm")
            val reversedFile = File(outputDirectory, "$id.wav")

            try {
                decodeToPcm(sourceUri, rawFile)
                writeReversedWav(rawFile, reversedFile)
                reversedFile
            } catch (e: Exception) {
                reversedFile.delete()
                throw e
            } finally {
                rawFile.delete()
            }
        }
    private fun decodeToPcm(sourceUri: Uri, outputFile: File) {
        val extractor = MediaExtractor()
        var decoder: MediaCodec? = null

        try {
            extractor.setDataSource(appContext, sourceUri, null)

            var audioTrackIndex = -1
            var audioFormat: MediaFormat? = null

            for (i in 0 until extractor.trackCount)
            {
                val format = extractor.getTrackFormat(i)
                val mime = format.getString(MediaFormat.KEY_MIME) ?: continue

                if (mime.startsWith("audio/")) {
                    audioTrackIndex = i;
                    audioFormat = format
                    break
                }
            }

            require(audioTrackIndex >= 0 && audioFormat != null) {
                "No audio track was found in the selected file."
            }

            extractor.selectTrack(audioTrackIndex)

            val mime = audioFormat.getString(MediaFormat.KEY_MIME)!!
            decoder = MediaCodec.createDecoderByType(mime)
            decoder.configure(audioFormat, null, null, 0)
            decoder.start()

            var inputEnded = false
            var outputEnded = false
            var sampleRate = 0
            var channelCount = 0
            var pcmEncoding = 2 // PCM 16-bit

            FileOutputStream(outputFile).use { output ->
                val bufferInfo = MediaCodec.BufferInfo()

                while(!outputEnded) {
                    if (!inputEnded) {
                        val inputIndex = decoder.dequeueInputBuffer(10_000)
                        if (inputIndex >= 0) {
                            val inputBuffer = decoder.getInputBuffer(inputIndex)!!

                            val sampleSize = extractor.readSampleData(inputBuffer, 0)

                            if (sampleSize < 0) {
                                decoder.queueInputBuffer(
                                    inputIndex,
                                    0,
                                    0,
                                    0L,
                                    MediaCodec.BUFFER_FLAG_END_OF_STREAM
                                )
                                inputEnded = true
                            } else {
                                decoder.queueInputBuffer(
                                    inputIndex,
                                    0,
                                    sampleSize,
                                    extractor.sampleTime,
                                    0
                                )
                                extractor.advance()
                            }
                        }
                    }

                    val outputIndex = decoder.dequeueOutputBuffer(
                        bufferInfo,
                        10_000
                    )

                    when {
                        outputIndex >= 0 -> {
                            if (bufferInfo.size > 0) {
                                val outputFormat = decoder.outputFormat

                                sampleRate = outputFormat.getInteger(
                                    MediaFormat.KEY_SAMPLE_RATE
                                )
                                channelCount = outputFormat.getInteger(
                                    MediaFormat.KEY_CHANNEL_COUNT
                                )

                                if (outputFormat.containsKey(
                                        MediaFormat.KEY_PCM_ENCODING
                                    )
                                ) {
                                    pcmEncoding = outputFormat.getInteger(
                                        MediaFormat.KEY_PCM_ENCODING
                                    )
                                }

                                require(pcmEncoding == 2) {
                                    "This audio decoder produced an unsupported PCM format. " +
                                            "Only 16-bit PCM is currently supported."
                                }

                                val buffer = decoder.getOutputBuffer(outputIndex)!!

                                val chunk = ByteArray(bufferInfo.size)
                                buffer.position(bufferInfo.offset)
                                buffer.limit(bufferInfo.offset + bufferInfo.size)
                                buffer.get(chunk)

                                output.write(chunk)
                            }

                            if (bufferInfo.flags and
                                MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0
                            ) {
                                outputEnded = true
                            }

                            decoder.releaseOutputBuffer(outputIndex, false)
                        }

                        outputIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            val outputFormat = decoder.outputFormat

                            sampleRate = outputFormat.getInteger(
                                MediaFormat.KEY_SAMPLE_RATE
                            )
                            channelCount = outputFormat.getInteger(
                                MediaFormat.KEY_CHANNEL_COUNT
                            )

                            if (outputFormat.containsKey(
                                    MediaFormat.KEY_PCM_ENCODING
                                )
                            ) {
                                pcmEncoding = outputFormat.getInteger(
                                    MediaFormat.KEY_PCM_ENCODING
                                )
                            }
                        }
                    }
                }
            }

            require(sampleRate > 0 && channelCount > 0) {
                "Could not determine the decoded audio format."
            }

            require(pcmEncoding == 2) {
                "Only 16-bit PCM output is currently supported."
            }

            require(outputFile.length() > 0L) {
                "The audio file did not produce any decoded samples."
            }

            // Store the decoded format for WAV creation.
            decodedSampleRate = sampleRate
            decodedChannelCount = channelCount

        } finally {
            try {
                decoder?.stop()
            } catch (_: Exception) {
                // Decoder may not have reached the started state.
            }

            decoder?.release()
            extractor.release()
        }
    }

    private var decodedSampleRate: Int = 0
    private var decodedChannelCount: Int = 0

    private fun writeReversedWav(
        rawFile: File,
        outputFile: File
    ) {
        val sampleRate = decodedSampleRate
        val channels = decodedChannelCount
        val bitsPerSample = 16

        val bytesPerSample = bitsPerSample / 8
        val frameSize = channels * bytesPerSample
        val dataSize = rawFile.length().toInt()

        require(dataSize % frameSize == 0) {
            "Decoded audio contains an incomplete sample frame."
        }

        require(dataSize <= Int.MAX_VALUE - 36) {
            "The decoded audio is too large for a standard WAV file."
        }

        FileOutputStream(outputFile).use { output ->
            writeWavHeader(
                output = output,
                dataSize = dataSize,
                sampleRate = sampleRate,
                channels = channels,
                bitsPerSample = bitsPerSample
            )

            RandomAccessFile(rawFile, "r").use { input ->
                val framesPerBlock = 4096

                var remainingFrames = dataSize / frameSize

                while (remainingFrames > 0) {
                    val framesToRead = minOf(
                        framesPerBlock,
                        remainingFrames
                    )

                    val bytesToRead = framesToRead * frameSize
                    val blockStart = (remainingFrames - framesToRead) * frameSize

                    input.seek(blockStart.toLong())

                    val block = ByteArray(bytesToRead)
                    input.readFully(block)

                    val reversedBlock = ByteArray(bytesToRead)

                    for (frame in 0 until framesToRead) {
                        val sourceOffset = frame * frameSize
                        val targetOffset =
                            (framesToRead - 1 - frame) * frameSize

                        System.arraycopy(
                            block,
                            sourceOffset,
                            reversedBlock,
                            targetOffset,
                            frameSize
                        )
                    }

                    output.write(reversedBlock)
                    remainingFrames -= framesToRead
                }
            }
        }
    }

    private fun writeWavHeader(
        output: FileOutputStream,
        dataSize: Int,
        sampleRate: Int,
        channels: Int,
        bitsPerSample: Int
    ) {
        val header = ByteBuffer.allocate(44)
            .order(ByteOrder.LITTLE_ENDIAN)

        val byteRate = sampleRate * channels * bitsPerSample / 8
        val blockAlign = channels * bitsPerSample / 8

        header.put("RIFF".toByteArray())
        header.putInt(36 + dataSize)
        header.put("WAVE".toByteArray())
        header.put("fmt ".toByteArray())
        header.putInt(16)
        header.putShort(1) // PCM format
        header.putShort(channels.toShort())
        header.putInt(sampleRate)
        header.putInt(byteRate)
        header.putShort(blockAlign.toShort())
        header.putShort(bitsPerSample.toShort())
        header.put("data".toByteArray())
        header.putInt(dataSize)

        output.write(header.array())
    }
}