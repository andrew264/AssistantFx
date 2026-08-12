package org.andrew264;

import com.sedmelluq.discord.lavaplayer.filter.FloatPcmAudioFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;

public class WobbleFilter implements FloatPcmAudioFilter {

    private static final Logger LOG =
            LoggerFactory.getLogger(WobbleFilter.class);

    private final FloatPcmAudioFilter downstream;

    private final int channelCount;
    private final int sampleRate;

    private final float rate;
    private final float depthMs;
    private final float depthSamples;

    private final float[][] buffer;
    private final int bufferSize;

    private int writeIndex = 0;
    private double phase = 0.0;

    public WobbleFilter(
            FloatPcmAudioFilter downstream,
            int sampleRate,
            int channelCount,
            float rate,
            float depthMs
    ) {
        this.downstream = downstream;
        this.sampleRate = sampleRate;
        this.channelCount = channelCount;
        this.rate = rate;
        this.depthMs = depthMs;

        this.depthSamples =
                depthMs * sampleRate / 1000.0f;

        this.bufferSize =
                (int) Math.ceil(depthSamples) + 2;

        this.buffer =
                new float[channelCount][bufferSize];

        LOG.info(
                "[AssistantFx] WobbleFilter created: " +
                        "sampleRate={}, channels={}, rate={}Hz, " +
                        "depth={}ms, depthSamples={}, bufferSize={}",
                sampleRate,
                channelCount,
                rate,
                depthMs,
                depthSamples,
                bufferSize
        );
    }

    @Override
    public void process(
            float[][] input,
            int offset,
            int length
    ) throws InterruptedException {

        if (input == null) {
            LOG.error(
                    "[AssistantFx] wobble.process(): input is null"
            );
            return;
        }

        if (input.length < channelCount) {
            LOG.error(
                    "[AssistantFx] wobble.process(): " +
                            "expected {} channels, got {}",
                    channelCount,
                    input.length
            );
            return;
        }

        float[][] output =
                new float[channelCount][length];

        final double phaseIncrement =
                2.0 * Math.PI * rate / sampleRate;

        for (int i = 0; i < length; i++) {

            /*
             * LFO:
             *
             * -1 -> 0ms delay
             *  0 -> depth/2 delay
             * +1 -> depth delay
             */
            float lfo =
                    (float) Math.sin(phase);

            phase += phaseIncrement;

            if (phase >= 2.0 * Math.PI) {
                phase -= 2.0 * Math.PI;
            }

            float delay =
                    ((lfo + 1.0f) * 0.5f)
                            * depthSamples;

            float readPosition =
                    writeIndex - delay;

            while (readPosition < 0) {
                readPosition += bufferSize;
            }

            int index1 =
                    (int) readPosition;

            int index2 =
                    index1 + 1;

            if (index2 >= bufferSize) {
                index2 = 0;
            }

            float fraction =
                    readPosition - index1;

            for (int channel = 0;
                 channel < channelCount;
                 channel++) {

                float sample =
                        input[channel][offset + i];

                /*
                 * Write current sample into delay buffer.
                 */
                buffer[channel][writeIndex] =
                        sample;

                /*
                 * Fractional delay interpolation.
                 */
                output[channel][i] =
                        buffer[channel][index1]
                                * (1.0f - fraction)
                                +
                                buffer[channel][index2]
                                        * fraction;
            }

            writeIndex++;

            if (writeIndex >= bufferSize) {
                writeIndex = 0;
            }
        }

        downstream.process(
                output,
                0,
                length
        );
    }

    @Override
    public void seekPerformed(
            long requestedTime,
            long providedTime
    ) {
        LOG.info(
                "[AssistantFx] wobble.seekPerformed(): " +
                        "requestedTime={}, providedTime={}",
                requestedTime,
                providedTime
        );

        clearBuffer();

        downstream.seekPerformed(
                requestedTime,
                providedTime
        );
    }

    @Override
    public void flush() throws InterruptedException {
        clearBuffer();

        downstream.flush();
    }

    @Override
    public void close() {
        downstream.close();
    }

    private void clearBuffer() {
        for (float[] channel : buffer) {
            Arrays.fill(channel, 0.0f);
        }

        writeIndex = 0;
        phase = 0.0;
    }
}