import { useState, useEffect, useCallback, useRef } from 'react';
import { useAuthStore } from '../store/authStore';
import { AudioPlaybackSpeed, useAudioSettingsStore } from '../store/audioSettingsStore';
import { AiStatusResponse } from '../types';

export interface UseSpeechReturn {
  speak: (text: string, rate?: number, voice?: string) => void;
  playAudioUrl: (audioUrl?: string, fallbackText?: string, rate?: number) => void;
  stop: () => void;
  isSpeaking: boolean;
  isSupported: boolean;
  neuralVoiceAvailable: boolean;
  playbackSpeed: AudioPlaybackSpeed;
  setPlaybackSpeed: (speed: AudioPlaybackSpeed) => void;
  // Speech Recognition (Voz para Texto)
  startListening: (onResult: (transcript: string) => void, onEnd?: () => void) => void;
  stopListening: () => void;
  isListening: boolean;
  isRecognitionSupported: boolean;
}

// Cache compartilhado no cliente (zero chamadas repetidas para o mesmo trecho)
const clientAudioBlobCache = new Map<string, string>();
const MAX_CLIENT_CACHE = 80;

let cachedAiStatusPromise: Promise<AiStatusResponse | null> | null = null;
let cachedNeuralAvailable: boolean | null = null;
let cachedForToken: string | null = null;

function fetchAiStatusOnce(token: string | null): Promise<AiStatusResponse | null> {
  if (!token) {
    return Promise.resolve(null);
  }
  if (!cachedAiStatusPromise || cachedForToken !== token) {
    cachedForToken = token;
    cachedAiStatusPromise = fetch('/api/v1/ai/status', {
      headers: {
        Authorization: `Bearer ${token}`,
      },
    })
      .then((res) => (res.ok ? res.json() : null))
      .then((data: AiStatusResponse | null) => {
        cachedNeuralAvailable = Boolean(data?.configured);
        return data;
      })
      .catch(() => {
        cachedNeuralAvailable = false;
        return null;
      });
  }
  return cachedAiStatusPromise;
}

function cacheBlobUrl(key: string, url: string) {
  if (clientAudioBlobCache.size >= MAX_CLIENT_CACHE) {
    const oldestKey = clientAudioBlobCache.keys().next().value;
    if (oldestKey) {
      const oldUrl = clientAudioBlobCache.get(oldestKey);
      if (oldUrl) URL.revokeObjectURL(oldUrl);
      clientAudioBlobCache.delete(oldestKey);
    }
  }
  clientAudioBlobCache.set(key, url);
}

export const useSpeech = (): UseSpeechReturn => {
  const token = useAuthStore((s) => s.token);
  const playbackSpeed = useAudioSettingsStore((s) => s.playbackSpeed);
  const setPlaybackSpeed = useAudioSettingsStore((s) => s.setPlaybackSpeed);
  const [isSpeaking, setIsSpeaking] = useState(false);
  const [isListening, setIsListening] = useState(false);
  const [neuralVoiceAvailable, setNeuralVoiceAvailable] = useState<boolean>(
    cachedNeuralAvailable ?? false
  );

  const selectedVoiceRef = useRef<SpeechSynthesisVoice | null>(null);
  const recognitionRef = useRef<any>(null);
  const activeAudioRef = useRef<HTMLAudioElement | null>(null);
  const playbackSequenceRef = useRef<number>(0);

  // Atualiza a velocidade em tempo real caso um áudio neural esteja tocando agora
  useEffect(() => {
    if (activeAudioRef.current) {
      activeAudioRef.current.playbackRate = Math.max(0.6, Math.min(1.5, playbackSpeed));
    }
  }, [playbackSpeed]);

  const browserSpeechSupported = typeof window !== 'undefined' && 'speechSynthesis' in window;
  const isSupported = browserSpeechSupported || neuralVoiceAvailable;
  const isRecognitionSupported =
    typeof window !== 'undefined' &&
    ('SpeechRecognition' in window || 'webkitSpeechRecognition' in window);

  // Detecta se Gemini Neural TTS está ativo no backend (somente quando autenticado)
  useEffect(() => {
    let mounted = true;
    fetchAiStatusOnce(token).then((status) => {
      if (mounted && status) {
        setNeuralVoiceAvailable(Boolean(status.configured));
      }
    });
    return () => {
      mounted = false;
    };
  }, [token]);

  // Carrega a melhor voz nativa em inglês para fallback gracioso
  useEffect(() => {
    if (!browserSpeechSupported) return;

    const updateVoices = () => {
      const voices = window.speechSynthesis.getVoices();
      if (!voices || voices.length === 0) return;

      const preferredVoice =
        voices.find(
          (v) =>
            v.lang.startsWith('en') &&
            (v.name.includes('Google') ||
              v.name.includes('Natural') ||
              v.name.includes('Samantha') ||
              v.name.includes('Daniel') ||
              v.name.includes('Karen'))
        ) ||
        voices.find((v) => v.lang.startsWith('en-US')) ||
        voices.find((v) => v.lang.startsWith('en'));

      if (preferredVoice) {
        selectedVoiceRef.current = preferredVoice;
      }
    };

    updateVoices();
    window.speechSynthesis.onvoiceschanged = updateVoices;

    return () => {
      if (browserSpeechSupported) {
        window.speechSynthesis.cancel();
      }
      if (activeAudioRef.current) {
        activeAudioRef.current.pause();
        activeAudioRef.current = null;
      }
    };
  }, [browserSpeechSupported]);

  const stop = useCallback(() => {
    playbackSequenceRef.current += 1;
    if (activeAudioRef.current) {
      activeAudioRef.current.pause();
      activeAudioRef.current.currentTime = 0;
      activeAudioRef.current = null;
    }
    if (browserSpeechSupported) {
      window.speechSynthesis.cancel();
    }
    setIsSpeaking(false);
  }, [browserSpeechSupported]);

  const speakWithBrowserFallback = useCallback(
    (text: string, rate: number = 0.95) => {
      if (!browserSpeechSupported || !text.trim()) {
        setIsSpeaking(false);
        return;
      }

      window.speechSynthesis.cancel();
      const utterance = new SpeechSynthesisUtterance(text);
      utterance.lang = 'en-US';
      utterance.rate = rate;
      utterance.pitch = 1.0;

      if (selectedVoiceRef.current) {
        utterance.voice = selectedVoiceRef.current;
      }

      utterance.onstart = () => setIsSpeaking(true);
      utterance.onend = () => setIsSpeaking(false);
      utterance.onerror = () => setIsSpeaking(false);

      window.speechSynthesis.speak(utterance);
    },
    [browserSpeechSupported]
  );

  const playBlobUrl = useCallback((objectUrl: string, rate: number, sequenceId: number, onFail?: () => void) => {
    if (playbackSequenceRef.current !== sequenceId) return;

    const audio = new Audio(objectUrl);
    if ('preservesPitch' in audio) {
      (audio as any).preservesPitch = true;
    }
    audio.playbackRate = Math.max(0.6, Math.min(1.5, rate));
    activeAudioRef.current = audio;

    audio.onplay = () => {
      if (playbackSequenceRef.current === sequenceId) setIsSpeaking(true);
    };
    audio.onended = () => {
      if (playbackSequenceRef.current === sequenceId) {
        setIsSpeaking(false);
        activeAudioRef.current = null;
      }
    };
    audio.onerror = () => {
      if (playbackSequenceRef.current === sequenceId) {
        setIsSpeaking(false);
        activeAudioRef.current = null;
        if (onFail) onFail();
      }
    };

    audio.play().catch(() => {
      if (playbackSequenceRef.current === sequenceId) {
        setIsSpeaking(false);
        activeAudioRef.current = null;
        if (onFail) onFail();
      }
    });
  }, []);

  const speak = useCallback(
    (text: string, rate?: number, voice?: string) => {
      const cleaned = text.trim();
      if (!cleaned) return;

      const effectiveRate = rate ?? useAudioSettingsStore.getState().playbackSpeed;
      stop();
      const seqId = playbackSequenceRef.current;
      // Cache independente da velocidade: o mesmo WAV 24kHz é reproduzido com playbackRate dinâmico
      const cacheKey = `${voice || 'default'}|${cleaned}`;

      // 1. Hit instantâneo no cache local de Blob WAV
      const cachedUrl = clientAudioBlobCache.get(cacheKey);
      if (cachedUrl) {
        playBlobUrl(cachedUrl, effectiveRate, seqId, () => speakWithBrowserFallback(cleaned, effectiveRate));
        return;
      }

      // 2. Se Gemini Neural TTS estiver ativo no backend, busca áudio neural (cacheado em 2 camadas no servidor)
      if (cachedNeuralAvailable) {
        setIsSpeaking(true);
        const token = useAuthStore.getState().token;
        const headers: Record<string, string> = { 'Content-Type': 'application/json' };
        if (token) {
          headers['Authorization'] = `Bearer ${token}`;
        }

        fetch('/api/v1/ai/tts', {
          method: 'POST',
          headers,
          body: JSON.stringify({ text: cleaned, voice, speed: 1.0 }),
        })
          .then(async (res) => {
            if (playbackSequenceRef.current !== seqId) return;
            if (res.status === 200) {
              const blob = await res.blob();
              if (blob.size > 44) {
                const url = URL.createObjectURL(blob);
                cacheBlobUrl(cacheKey, url);
                playBlobUrl(
                  url,
                  useAudioSettingsStore.getState().playbackSpeed,
                  seqId,
                  () => speakWithBrowserFallback(cleaned, effectiveRate)
                );
                return;
              }
            }
            speakWithBrowserFallback(cleaned, effectiveRate);
          })
          .catch(() => {
            if (playbackSequenceRef.current === seqId) {
              speakWithBrowserFallback(cleaned, effectiveRate);
            }
          });
        return;
      }

      // 3. Fallback gracioso para Web Speech API do navegador quando sem GEMINI_API_KEY
      speakWithBrowserFallback(cleaned, effectiveRate);
    },
    [stop, playBlobUrl, speakWithBrowserFallback]
  );

  const playAudioUrl = useCallback(
    (audioUrl?: string, fallbackText?: string, rate?: number) => {
      const effectiveRate = rate ?? useAudioSettingsStore.getState().playbackSpeed;
      if (!audioUrl || !cachedNeuralAvailable) {
        if (fallbackText) speak(fallbackText, effectiveRate);
        return;
      }

      stop();
      const seqId = playbackSequenceRef.current;
      const cached = clientAudioBlobCache.get(audioUrl);
      if (cached) {
        playBlobUrl(cached, effectiveRate, seqId, () => {
          if (fallbackText) speakWithBrowserFallback(fallbackText, effectiveRate);
        });
        return;
      }

      setIsSpeaking(true);
      fetch(audioUrl)
        .then(async (res) => {
          if (playbackSequenceRef.current !== seqId) return;
          if (res.status === 200) {
            const blob = await res.blob();
            if (blob.size > 44) {
              const objUrl = URL.createObjectURL(blob);
              cacheBlobUrl(audioUrl, objUrl);
              playBlobUrl(objUrl, useAudioSettingsStore.getState().playbackSpeed, seqId, () => {
                if (fallbackText) speakWithBrowserFallback(fallbackText, effectiveRate);
              });
              return;
            }
          }
          if (fallbackText) speak(fallbackText, effectiveRate);
          else setIsSpeaking(false);
        })
        .catch(() => {
          if (playbackSequenceRef.current === seqId && fallbackText) {
            speakWithBrowserFallback(fallbackText, effectiveRate);
          } else {
            setIsSpeaking(false);
          }
        });
    },
    [stop, playBlobUrl, speak, speakWithBrowserFallback]
  );

  const startListening = useCallback(
    (onResult: (transcript: string) => void, onEnd?: () => void) => {
      if (!isRecognitionSupported) {
        console.warn('Reconhecimento de fala do navegador indisponível.');
        return;
      }

      const SpeechRecognitionClass =
        (window as any).SpeechRecognition || (window as any).webkitSpeechRecognition;

      const recognition = new SpeechRecognitionClass();
      recognition.lang = 'en-US';
      recognition.continuous = false;
      recognition.interimResults = false;

      recognition.onstart = () => setIsListening(true);

      recognition.onresult = (event: any) => {
        if (event.results && event.results[0] && event.results[0][0]) {
          const transcript = event.results[0][0].transcript;
          onResult(transcript);
        }
      };

      recognition.onerror = (err: any) => {
        console.warn('Erro no reconhecimento de voz:', err);
        setIsListening(false);
      };

      recognition.onend = () => {
        setIsListening(false);
        if (onEnd) onEnd();
      };

      recognitionRef.current = recognition;
      try {
        recognition.start();
      } catch (e) {
        console.warn('Erro ao iniciar reconhecimento:', e);
      }
    },
    [isRecognitionSupported]
  );

  const stopListening = useCallback(() => {
    if (recognitionRef.current) {
      try {
        recognitionRef.current.stop();
      } catch {}
      setIsListening(false);
    }
  }, []);

  return {
    speak,
    playAudioUrl,
    stop,
    isSpeaking,
    isSupported,
    neuralVoiceAvailable,
    playbackSpeed,
    setPlaybackSpeed,
    startListening,
    stopListening,
    isListening,
    isRecognitionSupported,
  };
};
