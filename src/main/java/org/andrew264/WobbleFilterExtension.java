package org.andrew264;

import com.sedmelluq.discord.lavaplayer.filter.FloatPcmAudioFilter;
import com.sedmelluq.discord.lavaplayer.format.AudioDataFormat;
import dev.arbjerg.lavalink.api.AudioFilterExtension;
import kotlinx.serialization.json.JsonElement;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class WobbleFilterExtension implements AudioFilterExtension {

    private static final Logger LOG =
            LoggerFactory.getLogger(WobbleFilterExtension.class);

    public WobbleFilterExtension() {
        LOG.info("[AssistantFx] Loaded filter extension: wobble");
    }

    @NotNull
    @Override
    public String getName() {
        return "wobble";
    }

    @Nullable
    @Override
    public FloatPcmAudioFilter build(
            @NotNull JsonElement data,
            @Nullable AudioDataFormat format,
            @Nullable FloatPcmAudioFilter output
    ) {
        LOG.info(
                "[AssistantFx] wobble.build() called: data={}, format={}, output={}",
                data,
                format,
                output
        );

        if (format == null) {
            LOG.warn("[AssistantFx] wobble: AudioDataFormat is null");
            return null;
        }

        if (output == null) {
            LOG.warn("[AssistantFx] wobble: downstream filter is null");
            return null;
        }

        Float rate = JsonUtils.getFloat(data, "wobbleRate");
        Float depth = JsonUtils.getFloat(data, "wobbleDepth");

        LOG.info(
                "[AssistantFx] wobble parameters: rate={}, depth={}",
                rate,
                depth
        );

        if (rate == null || rate <= 0f) {
            LOG.warn(
                    "[AssistantFx] wobble disabled: invalid wobbleRate={}",
                    rate
            );
            return null;
        }

        if (depth == null || depth <= 0f) {
            LOG.warn(
                    "[AssistantFx] wobble disabled: invalid wobbleDepth={}",
                    depth
            );
            return null;
        }

        LOG.info(
                "[AssistantFx] Creating WobbleFilter: " +
                        "sampleRate={}, channels={}, rate={}Hz, depth={}ms",
                format.sampleRate,
                format.channelCount,
                rate,
                depth
        );

        return new WobbleFilter(
                output,
                format.sampleRate,
                format.channelCount,
                rate,
                depth
        );
    }

    @Override
    public boolean isEnabled(@NotNull JsonElement data) {
        Float rate = JsonUtils.getFloat(data, "wobbleRate");
        Float depth = JsonUtils.getFloat(data, "wobbleDepth");

        boolean enabled =
                rate != null &&
                        rate > 0f &&
                        depth != null &&
                        depth > 0f;

        LOG.debug(
                "[AssistantFx] wobble.isEnabled(): data={}, rate={}, depth={}, enabled={}",
                data,
                rate,
                depth,
                enabled
        );

        return enabled;
    }
}