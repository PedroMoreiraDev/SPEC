package com.englishplatform.aitutor.service;

import com.englishplatform.aitutor.config.GeminiProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.*;

@Slf4j
@Service
public class TtsAudioCacheService {

    private final Map<String, byte[]> memoryCache;
    private final Path diskCacheDir;

    public TtsAudioCacheService(GeminiProperties properties) {
        int maxEntries = Math.max(20, properties.getTtsCacheMaxMemoryEntries());
        this.memoryCache = Collections.synchronizedMap(new LinkedHashMap<>(64, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, byte[]> eldest) {
                return size() > maxEntries;
            }
        });
        this.diskCacheDir = Paths.get(properties.getTtsCacheDir()).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.diskCacheDir);
        } catch (Exception ex) {
            log.warn("Não foi possível criar diretório de cache TTS ({}): {}", this.diskCacheDir, ex.getMessage());
        }
    }

    public String computeKey(String text, String voiceName, double speed) {
        String normalizedText = text == null ? "" : text.trim().replaceAll("\\s+", " ");
        String speedBucket = speed <= 0.85 ? "slow" : "normal";
        String raw = voiceName + "|" + speedBucket + "|" + normalizedText;
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return Integer.toHexString(raw.hashCode());
        }
    }

    public Optional<byte[]> get(String cacheKey) {
        if (cacheKey == null || !cacheKey.matches("[a-fA-F0-9]{8,64}")) {
            return Optional.empty();
        }
        byte[] inMem = memoryCache.get(cacheKey);
        if (inMem != null && inMem.length > 44) {
            return Optional.of(inMem);
        }

        Path diskFile = diskCacheDir.resolve(cacheKey + ".wav");
        if (Files.isRegularFile(diskFile)) {
            try {
                byte[] diskBytes = Files.readAllBytes(diskFile);
                if (diskBytes.length > 44) {
                    memoryCache.put(cacheKey, diskBytes);
                    return Optional.of(diskBytes);
                }
            } catch (Exception ex) {
                log.warn("Falha ao ler cache TTS em disco ({}): {}", cacheKey, ex.getMessage());
            }
        }
        return Optional.empty();
    }

    public void put(String cacheKey, byte[] wavBytes) {
        if (cacheKey == null || !cacheKey.matches("[a-fA-F0-9]{8,64}") || wavBytes == null || wavBytes.length <= 44) {
            return;
        }
        memoryCache.put(cacheKey, wavBytes);
        try {
            Files.createDirectories(diskCacheDir);
            Files.write(diskCacheDir.resolve(cacheKey + ".wav"), wavBytes);
        } catch (Exception ex) {
            log.warn("Falha ao gravar cache TTS em disco ({}): {}", cacheKey, ex.getMessage());
        }
    }

    public int getMemoryCachedCount() {
        return memoryCache.size();
    }
}
